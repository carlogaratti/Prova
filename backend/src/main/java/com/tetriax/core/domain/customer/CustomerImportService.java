package com.tetriax.core.domain.customer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import com.tetriax.core.domain.customer.dto.CustomerImportResult;
import com.tetriax.core.domain.tenant.TenantRepository;
import com.tetriax.core.exception.ResourceNotFoundException;
import com.tetriax.core.multitenancy.TenantContext;
import com.tetriax.custom.CustomerCustomAttributeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class CustomerImportService {

    private final CustomerRepository            customerRepository;
    private final TenantRepository              tenantRepository;
    private final ObjectMapper                  objectMapper;
    private final CustomerCustomAttributeService customerCustomAttributeService;

    private static final Set<String> CORE_FIELDS = Set.of("code", "name", "address", "contacts", "customer_type");

    @Value("${app.integration.base-path:/app/integration}")
    private String basePath;

    private static final DateTimeFormatter LOG_FMT  = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT  = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Transactional
    public List<CustomerImportResult> importForCurrentTenant() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("No tenant in context");

        String tenantCode = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalStateException("Tenant not found: " + tenantId))
                .getCode();

        String today  = LocalDate.now().format(DATE_FMT);
        Path   folder = Paths.get(basePath, "in", tenantCode, "customers");

        if (!Files.exists(folder)) {
            throw new ResourceNotFoundException("Integration folder not found: " + folder);
        }

        List<Path> csvFiles;
        try {
            csvFiles = Files.list(folder)
                    .filter(p -> {
                        String n = p.getFileName().toString();
                        return n.startsWith("customer") && n.contains(today) && n.endsWith(".csv");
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
            addLog(logLines, "INFO", "Import started  : tenant=" + tenantCode + ", date=" + today);
            addLog(logLines, "WARN", "Nothing to import — no files matching 'customer*" + today + "*.csv' found in " + folder);
            writeLog(logFile, logLines);
            throw new ResourceNotFoundException("Nothing to import. For more detail check log files");
        }

        List<CustomerImportResult> results = new ArrayList<>();
        for (Path csv : csvFiles) {
            results.add(processFile(csv, tenantId));
        }
        return results;
    }

    private CustomerImportResult processFile(Path csvFile, UUID tenantId) {
        String fileName  = csvFile.getFileName().toString();
        Path   backupDir = csvFile.getParent().resolve("backup");
        try { Files.createDirectories(backupDir); } catch (IOException ignored) {}
        Path   logFile   = backupDir.resolve("log_" + LocalDate.now().format(DATE_FMT) + ".log");

        List<String> logLines = new ArrayList<>();
        int created = 0, updated = 0, skipped = 0, failed = 0, rowNum = 0;

        addLog(logLines, "INFO", "Import started  : " + fileName);
        addLog(logLines, "INFO", "Tenant ID       : " + tenantId);

        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvFile.toFile()))
                .withCSVParser(new CSVParserBuilder().withSeparator(',').build())
                .build()) {

            // ── Header row ────────────────────────────────────────────────────
            String[] headers = reader.readNext();
            if (headers == null) {
                addLog(logLines, "WARN", "File is empty — nothing to import");
                writeLog(logFile, logLines);
                return buildResult(fileName, 0, 0, 0, 0, 0, logLines);
            }
            Map<String, Integer> idx = new LinkedHashMap<>();
            for (int i = 0; i < headers.length; i++) idx.put(headers[i].trim().toLowerCase(), i);
            addLog(logLines, "INFO", "Columns         : " + String.join(", ", idx.keySet()));

            // ── Data rows ─────────────────────────────────────────────────────
            String[] row;
            while ((row = reader.readNext()) != null) {
                rowNum++;
                try {
                    String code = col(row, idx, "code");
                    if (code == null) {
                        addLog(logLines, "WARN", "Row " + rowNum + " | SKIPPED | reason: code missing");
                        skipped++;
                        continue;
                    }

                    String name = col(row, idx, "name");
                    if (name == null) {
                        name = "Customer " + code;
                        addLog(logLines, "INFO", "Row " + rowNum + " | code: " + code + " | name missing → defaulted to: " + name);
                    }

                    String   address      = col(row, idx, "address");
                    JsonNode contacts     = parseContacts(col(row, idx, "contacts"), code, rowNum, logLines);
                    String type          = parseType(col(row, idx, "customer_type"), code, rowNum, logLines);

                    Optional<Customer> existing = customerRepository.findByTenantIdAndCodeAndDeletedAtIsNull(tenantId, code);
                    if (existing.isPresent()) {
                        Customer c = existing.get();
                        c.setName(name);
                        c.setAddress(address);
                        c.setContacts(contacts);
                        c.setCustomerType(type);
                        Customer saved = customerRepository.save(c);
                        addLog(logLines, "INFO", "Row " + rowNum + " | code: " + code + " | UPDATED | name: " + name);
                        updated++;
                        Map<String, String> customAttrs = new LinkedHashMap<>();
                        for (Map.Entry<String, Integer> e : idx.entrySet()) {
                            if (!CORE_FIELDS.contains(e.getKey())) {
                                String val = col(row, idx, e.getKey());
                                if (val != null) customAttrs.put(e.getKey(), val);
                            }
                        }
                        if (!customAttrs.isEmpty()) {
                            customerCustomAttributeService.replaceAttributes(saved.getId(), tenantId, customAttrs);
                            addLog(logLines, "INFO", "Row " + rowNum + " | code: " + code + " | custom attrs: " + customAttrs.keySet());
                        }
                    } else {
                        Customer saved = customerRepository.save(Customer.builder()
                                .tenantId(tenantId)
                                .code(code)
                                .name(name)
                                .address(address)
                                .contacts(contacts)
                                .customerType(type)
                                .build());
                        addLog(logLines, "INFO", "Row " + rowNum + " | code: " + code + " | CREATED | name: " + name);
                        created++;
                        Map<String, String> customAttrs = new LinkedHashMap<>();
                        for (Map.Entry<String, Integer> e : idx.entrySet()) {
                            if (!CORE_FIELDS.contains(e.getKey())) {
                                String val = col(row, idx, e.getKey());
                                if (val != null) customAttrs.put(e.getKey(), val);
                            }
                        }
                        if (!customAttrs.isEmpty()) {
                            customerCustomAttributeService.replaceAttributes(saved.getId(), tenantId, customAttrs);
                            addLog(logLines, "INFO", "Row " + rowNum + " | code: " + code + " | custom attrs: " + customAttrs.keySet());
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

            // ── Backup ────────────────────────────────────────────────────────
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

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String col(String[] row, Map<String, Integer> idx, String name) {
        Integer i = idx.get(name);
        if (i == null || i >= row.length) return null;
        String v = row[i];
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    private JsonNode parseContacts(String raw, String code, int rowNum, List<String> logLines) {
        if (raw == null) return null;
        try {
            return objectMapper.readTree(raw);
        } catch (Exception e) {
            addLog(logLines, "WARN", "Row " + rowNum + " | code: " + code + " | contacts is not valid JSON — ignored");
            return null;
        }
    }

    private String parseType(String raw, String code, int rowNum, List<String> logLines) {
        if (raw == null) return "b2b";
        return raw.trim().toLowerCase();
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

    private CustomerImportResult buildResult(String fileName, int total, int created,
                                              int updated, int skipped, int failed, List<String> logLines) {
        return CustomerImportResult.builder()
                .fileName(fileName).totalRows(total)
                .created(created).updated(updated)
                .skipped(skipped).failed(failed)
                .logLines(logLines)
                .build();
    }
}
