package com.tetriax.core.domain.item.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ItemImportResult {
    private String fileName;
    private int totalRows;
    private int created;
    private int updated;
    private int skipped;
    private int failed;
    private List<String> logLines;
}
