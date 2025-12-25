package com.example.dto.project;


import com.example.model.enums.TicketStatus;

public record TicketDto(
        Long id,
        String title,
        String description,
        TicketStatus status
) {
}
