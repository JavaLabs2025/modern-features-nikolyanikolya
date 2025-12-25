package com.example.controllers;

import com.example.dto.project.TicketDto;
import com.example.dto.project.UserIdDto;
import com.example.dto.ticket.TicketStatusDto;
import com.example.model.enums.TicketStatus;
import com.example.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public List<TicketDto> getAllTickets(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ticketService.getAllTicketsForUser(userDetails.getUsername()).stream()
                .map(ticket ->
                        new TicketDto(
                                ticket.getId(),
                                ticket.getTitle(),
                                ticket.getDescription(),
                                ticket.getStatus()
                        )
                )
                .toList();
    }

    @PostMapping("/{ticketId}/assign")
    public void assignTicket(
            @RequestBody UserIdDto userIdDto,
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ticketService.assignTicketToUser(ticketId, userIdDto.userId(), userDetails.getUsername());
    }

    @PutMapping("/{ticketId}/status")
    public void changeStatus(@RequestBody TicketStatusDto statusDto, @PathVariable Long ticketId) {
        ticketService.changeStatus(ticketId, toTicketStatus(statusDto));
    }

    @GetMapping("/{ticketId}/status")
    public TicketStatusDto getStatus(@PathVariable Long ticketId) {
        var status = ticketService.getStatus(ticketId);
        return new TicketStatusDto(status.getValue());
    }

    private TicketStatus toTicketStatus(TicketStatusDto statusDto) {
        return Arrays.stream(TicketStatus.values())
                .filter(it -> it.getValue().equals(statusDto.status()))
                .findAny()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "status not found"));
    }
}
