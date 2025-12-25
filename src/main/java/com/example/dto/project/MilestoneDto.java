package com.example.dto.project;

import com.example.model.Project;

public record MilestoneDto(
        Long id,
        String name,
        String startDate,
        String endDate,
        Project project
) {
}
