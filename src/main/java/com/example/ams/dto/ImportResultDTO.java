package com.example.ams.dto;

import java.util.List;

public record ImportResultDTO(int successCount, List<ImportErrorRow> failedRows) {
    public int getSuccessCount() { return successCount; }
    public List<ImportErrorRow> getFailedRows() { return failedRows; }
}
