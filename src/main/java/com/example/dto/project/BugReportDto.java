package com.example.dto.project;

import com.example.model.enums.BugReportStatus;

public record BugReportDto(
        Long id,
        String description,
        BugReportStatus status
) {
}
