package com.tetriax.custom;

import com.tetriax.core.domain.item.ItemImportService;
import com.tetriax.core.domain.item.dto.ItemImportResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ItemImportOrchestrator {

    private final ImportFormatService       formatService;
    private final ItemCustomImportProcessor customProcessor;
    private final ItemImportService         defaultService;

    public List<ItemImportResult> importForCurrentTenant() {
        Optional<ImportFormat> format = formatService.findForCurrentTenant("ITEM");
        if (format.isPresent()) {
            return customProcessor.importForCurrentTenant(format.get());
        }
        return defaultService.importForCurrentTenant();
    }
}
