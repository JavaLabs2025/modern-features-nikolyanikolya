package com.example.services;

import com.example.dto.ticket.CreateTicketDto;
import com.example.model.Ticket;
import com.example.model.enums.TicketStatus;
import com.example.repo.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.example.model.enums.MilestoneStatus.CLOSED;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserService userService;
    private final ProjectService projectService;

    public List<Ticket> getAllTicketsForUser(String username) {
        return ticketRepository.findAllByAssignedUser_Username(username);
    }

    @Transactional
    public Ticket createTicket(CreateTicketDto ticketDto, Long milestoneId) {
        var milestone = projectService.getMilestone(milestoneId);
        if (milestone.getStatus().equals(CLOSED)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Milestone is closed");
        return ticketRepository.save(new Ticket(
                ticketDto.title(),
                ticketDto.description(),
                milestone
        ));
    }

    @Transactional
    public void assignTicketToUser(Long ticketId, String username, String requesterUsername) {
        var ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket not found"));
        if (!ticket.getMilestone().getProject().getTeamleader().getUsername().equals(requesterUsername))
          throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only team leader can assign the ticket");
        var user = userService.getByUsername(username);
        ticket.setAssignedUser(user);
        ticketRepository.save(ticket);
    }

    @Transactional
    public void changeStatus(Long ticketId, TicketStatus status) {
        var ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket not found"));

        ticket.setStatus(status);
        ticketRepository.save(ticket);
    }

    public TicketStatus getStatus(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket not found"))
                .getStatus();
    }
}
