package com.tetriax.custom;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import com.tetriax.core.domain.item.Item;
import com.tetriax.core.domain.item.ItemRepository;
import com.tetriax.core.domain.item.ItemStatus;
import com.tetriax.core.domain.item.dto.ItemImportResult;
import com.tetriax.core.domain.tenant.TenantRepository;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemCustomImportProcessor {

    private final ItemRepository             itemRepository;
    private final TenantRepository           tenantRepository;
    private final ItemCustomAttributeService customAttributeService;

    private static final Set<String> STANDARD_FIELDS = Set.of("sku", "name", "description", "categories", "status");

    @Value("${app.integration.base-path:/app/integration}")
    private String basePath;

    private static final DateTimeFormatter LOG_FMT  = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Transactional
    public List<ItemImportResult> importForCurrentTenant(ImportFormat format) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("No tenant in context");

        String tenantCode = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalStateException("Tenant not found: " + tenantId))
                .getCode();

        String today  = LocalDate.now().format(DATE_FMT);
        Path   folder = Paths.get(basePath, "in", tenantCode, "items");

        if (!Files.exists(folder)) {
            throw new com.tetriax.core.exception.ResourceNotFoundException("Integration folder not found: " + folder);
        }

        List<Path> csvFiles;
        try {
            csvFiles = Files.list(folder)
                    .filter(p -> {
                        String n = p.getFileName().toString();
                        return n.startsWith("item") && n.contains(today) && n.endsWith(".csv");
                    })
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Cannot read integration folder: " + folder, e);
        }

        if (csvFiles.isEmpty()) {
            Path backupDir = folder.resolve("backup");
            Path logFile   = backupDir.resolve("log_" + today + ".log");
            List<String> logLines = new ArrayList<>();
            addLog(logLines, "INFO", "Import started  : tenant=" + tenantCode + ", date=" + today + ", format=" + format.getFormatName());
            addLog(logLines, "WARN", "Nothing to import — no files matching 'item*" + today + "*.csv' found in " + folder);
            writeLog(logFile, logLines);
            throw new com.tetriax.core.exception.ResourceNotFoundException("Nothing to import. For more detail check log files");
        }

        // Build mapping: target_field → source_column index will be resolved per file header
        Map<String, String> targetToSource = new LinkedHashMap<>();
        for (ImportFieldMapping m : format.getFieldMappings()) {
            targetToSource.put(m.getTargetField(), m.getSourceColumn());
        }

        List<ItemImportResult> results = new ArrayList<>();
        for (Path csv : csvFiles) {
            boolean useCustom = isCustomFormatFile(csv, format.getSeparator(), targetToSource);
            results.add(processFile(csv, tenantId, format, targetToSource, useCustom));
        }
        return results;
    }

    /**
     * Returns true if the file's header contains at least one of the custom format's
     * source columns when split by the custom separator — meaning it is a custom-format file.
     * Returns false if the file looks like a standard comma-separated file.
     */
    private boolean isCustomFormatFile(Path csvFile, String customSeparator,
                                        Map<String, String> targetToSource) {
        try (BufferedReader br = Files.newBufferedReader(csvFile)) {
            String firstLine = br.readLine();
            if (firstLine == null) return false;
            char sep = customSeparator.charAt(0);
            Set<String> sourceCols = targetToSource.values().stream()
                    .map(String::toLowerCase).collect(Collectors.toSet());
            return Arrays.stream(firstLine.split(java.util.regex.Pattern.quote(String.valueOf(sep))))
                    .map(s -> s.trim().toLowerCase())
                    .anyMatch(sourceCols::contains);
        } catch (IOException e) {
            return false;
        }
    }

    private ItemImportResult processFile(Path csvFile, UUID tenantId, ImportFormat format,
                                         Map<String, String> targetToSource, boolean useCustomFormat) {
        String fileName  = csvFile.getFileName().toString();
        Path   backupDir = csvFile.getParent().resolve("backup");
        try { Files.createDirectories(backupDir); } catch (IOException ignored) {}
        Path   logFile   = backupDir.resolve("log_" + LocalDate.now().format(DATE_FMT) + ".log");

        List<String> logLines = new ArrayList<>();
        int created = 0, updated = 0, skipped = 0, failed = 0, rowNum = 0;

        char sep = useCustomFormat ? format.getSeparator().charAt(0) : ',';
        String formatLabel = useCustomFormat ? format.getFormatName() : "DEFAULT";

        addLog(logLines, "INFO", "Import started  : " + fileName);
        addLog(logLines, "INFO", "Format detected : " + formatLabel + " (separator='" + sep + "')");
        addLog(logLines, "INFO", "Tenant ID       : " + tenantId);

        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvFile.toFile()))
                .withCSVParser(new CSVParserBuilder().withSeparator(sep).build())
                .build()) {

            String[] headers = reader.readNext();
            if (headers == null) {
                addLog(logLines, "WARN", "File is empty — nothing to import");
                writeLog(logFile, logLines);
                return buildResult(fileName, 0, 0, 0, 0, 0, logLines);
            }

            // Map source column name → index in this file
            Map<String, Integer> colIdx = new LinkedHashMap<>();
            for (int i = 0; i < headers.length; i++) colIdx.put(headers[i].trim().toLowerCase(), i);
            addLog(logLines, "INFO", "Columns         : " + String.join(", ", colIdx.keySet()));

            // Resolve target_field → column index
            // Custom format: use DB mappings (codice→sku, short→name, …)
            // Default format: header column name IS the target field name
            Map<String, Integer> fieldIdx = new LinkedHashMap<>();
            if (useCustomFormat) {
                for (Map.Entry<String, String> e : targetToSource.entrySet()) {
                    Integer idx = colIdx.get(e.getValue().toLowerCase());
                    if (idx != null) fieldIdx.put(e.getKey(), idx);
                }
                addLog(logLines, "INFO", "Field mapping   : " + fieldIdx.entrySet().stream()
                        .map(e -> targetToSource.get(e.getKey()) + "→" + e.getKey())
                        .collect(Collectors.joining(", ")));
            } else {
                fieldIdx.putAll(colIdx);
                addLog(logLines, "INFO", "Field mapping   : direct (header columns = field names)");
            }

            String[] row;
            while ((row = reader.readNext()) != null) {
                rowNum++;
                try {
                    String sku = colByTarget(row, fieldIdx, "sku");
                    if (sku == null) {
                        addLog(logLines, "WARN", "Row " + rowNum + " | SKIPPED | reason: SKU missing");
                        skipped++;
                        continue;
                    }

                    String name = colByTarget(row, fieldIdx, "name");
                    if (name == null) {
                        name = "Item " + sku;
                        addLog(logLines, "INFO", "Row " + rowNum + " | SKU: " + sku + " | name missing → defaulted to: " + name);
                    }

                    String       description = colByTarget(row, fieldIdx, "description");
                    List<String> categories  = parseCategories(colByTarget(row, fieldIdx, "categories"));
                    ItemStatus   status      = parseStatus(colByTarget(row, fieldIdx, "status"), sku, rowNum, logLines);

                    Optional<Item> existing = itemRepository.findByTenantIdAndSkuAndDeletedAtIsNull(tenantId, sku);
                    if (existing.isPresent()) {
                        Item item = existing.get();
                        item.setName(name);
                        item.setDescription(description);
                        item.setCategories(categories.isEmpty() ? null : categories);
                        item.setStatus(status);
                        Item savedItem = itemRepository.save(item);
                        addLog(logLines, "INFO", "Row " + rowNum + " | SKU: " + sku + " | UPDATED | name: " + name);
                        updated++;
                        // Save custom attributes for non-standard fields
                        Map<String, String> customAttrs = new LinkedHashMap<>();
                        for (Map.Entry<String, Integer> e : fieldIdx.entrySet()) {
                            if (!STANDARD_FIELDS.contains(e.getKey())) {
                                String val = colByTarget(row, fieldIdx, e.getKey());
                                if (val != null) customAttrs.put(e.getKey(), val);
                            }
                        }
                        if (!customAttrs.isEmpty()) {
                            customAttributeService.replaceAttributes(savedItem.getId(), tenantId, customAttrs);
                        }
                    } else {
                        Item savedItem = itemRepository.save(Item.builder()
                                .tenantId(tenantId).sku(sku).name(name)
                                .description(description)
                                .categories(categories.isEmpty() ? null : categories)
                                .status(status).build());
                        addLog(logLines, "INFO", "Row " + rowNum + " | SKU: " + sku + " | CREATED | name: " + name);
                        created++;
                        // Save custom attributes for non-standard fields
                        Map<String, String> customAttrs = new LinkedHashMap<>();
                        for (Map.Entry<String, Integer> e : fieldIdx.entrySet()) {
                            if (!STANDARD_FIELDS.contains(e.getKey())) {
                                String val = colByTarget(row, fieldIdx, e.getKey());
                                if (val != null) customAttrs.put(e.getKey(), val);
                            }
                        }
                        if (!customAttrs.isEmpty()) {
                            customAttributeService.replaceAttributes(savedItem.getId(), tenantId, customAttrs);
                        }
                    }

                } catch (Exception e) {
                    addLog(logLines, "ERROR", "Row " + rowNum + " | FAILED | reason: " + e.getMessage());
                    failed++;
                }
            }

            addLog(logLines, "INFO", String.format(
                    "Import completed: total=%d  created=%d  updated=%d  skipped=%d  failed=%d",
                    rowNum, created, updated, skipped, failed));

            if (failed == 0) {
                Files.move(csvFile, backupDir.resolve(csvFile.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                addLog(logLines, "INFO", "File backed up  : backup/" + fileName);
            } else {
                addLog(logLines, "WARN", "File NOT backed up — " + failed + " row(s) failed");
            }

        } catch (IOException | CsvValidationException e) {
            addLog(logLines, "ERROR", "Fatal read error: " + e.getMessage());
            failed++;
        }

        writeLog(logFile, logLines);
        return buildResult(fileName, rowNum, created, updated, skipped, failed, logLines);
    }

    private String colByTarget(String[] row, Map<String, Integer> fieldIdx, String targetField) {
        Integer i = fieldIdx.get(targetField);
        if (i == null || i >= row.length) return null;
        String v = row[i];
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    private List<String> parseCategories(String raw) {
        if (raw == null) return Collections.emptyList();
        return Arrays.stream(raw.split("\\|"))
                .map(String::trim).filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private ItemStatus parseStatus(String raw, String sku, int rowNum, List<String> logLines) {
        if (raw == null) return ItemStatus.active;
        try {
            return ItemStatus.valueOf(raw.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            addLog(logLines, "WARN", "Row " + rowNum + " | SKU: " + sku + " | unknown status '" + raw + "' → defaulted to active");
            return ItemStatus.active;
        }
    }

    private void addLog(List<String> lines, String level, String msg) {
        String line = LocalDateTime.now().format(LOG_FMT) + " [" + String.format("%-5s", level) + "] " + msg;
        lines.add(line);
        log.info(line);
    }

    private void writeLog(Path logFile, List<String> lines) {
        try {
            Files.createDirectories(logFile.getParent());
            List<String> existing = Files.exists(logFile) ? Files.readAllLines(logFile) : Collections.emptyList();
            List<String> combined = new ArrayList<>(lines);
            if (!existing.isEmpty()) {
                combined.add("─────────────────────────────────────────────────────────");
                combined.addAll(existing);
            }
            Files.write(logFile, combined, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to write log file: {}", logFile, e);
        }
    }

    private ItemImportResult buildResult(String fileName, int total, int created,
                                          int updated, int skipped, int failed, List<String> logLines) {
        return ItemImportResult.builder()
                .fileName(fileName).totalRows(total)
                .created(created).updated(updated)
                .skipped(skipped).failed(failed)
                .logLines(logLines).build();
    }
}
