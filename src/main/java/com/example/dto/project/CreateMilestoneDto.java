package com.example.dto.project;

public record CreateMilestoneDto(
        String name,
        String startDate,
        String endDate
) {
}
