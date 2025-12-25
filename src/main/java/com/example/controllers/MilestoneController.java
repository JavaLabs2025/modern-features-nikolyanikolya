package com.example.controllers;

import com.example.dto.project.StatusDto;
import com.example.dto.ticket.CreateTicketDto;
import com.example.dto.ticket.TicketIdDto;
import com.example.model.enums.MilestoneStatus;
import com.example.services.ProjectService;
import com.example.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

@RestController
@RequestMapping("/milestones")
@RequiredArgsConstructor
public class MilestoneController {

    private final TicketService ticketService;
    private final ProjectService projectService;

    @PostMapping("/{milestoneId}/tickets")
    public ResponseEntity<TicketIdDto> createTicket(@RequestBody CreateTicketDto createTicketDto, @PathVariable Long milestoneId) {
        var ticket = ticketService.createTicket(createTicketDto, milestoneId);
        return new ResponseEntity<>(new TicketIdDto(ticket.getId().toString()), HttpStatus.CREATED);
    }

    @PutMapping("/{milestoneId}/status")
    public void updateStatus(@PathVariable Long milestoneId, @RequestBody StatusDto statusDto) {
        projectService.updateMilestoneStatus(milestoneId, toMilestoneStatus(statusDto));
    }

    private MilestoneStatus toMilestoneStatus(StatusDto statusDto) {
        return Arrays.stream(MilestoneStatus.values())
                .filter(it -> it.getValue().equals(statusDto.status()))
                .findAny()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "status not found"));
    }
}
