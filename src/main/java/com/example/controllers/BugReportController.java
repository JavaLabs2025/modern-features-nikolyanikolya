package com.example.controllers;

import com.example.dto.project.BugReportDto;
import com.example.dto.project.StatusDto;
import com.example.model.enums.BugReportStatus;
import com.example.services.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/bugreports")
@RequiredArgsConstructor
public class BugReportController {

    private final ProjectService projectService;

    @GetMapping
    public List<BugReportDto> getBugReports(@AuthenticationPrincipal UserDetails user) {
        return projectService.findBugReportsForUser(user.getUsername()).stream()
                .map(br ->
                        new BugReportDto(
                                br.getId(),
                                br.getDescription(),
                                br.getStatus()
                        )
                )
                .toList();
    }

    @PutMapping("/{bugReportId}/status")
    public void updateStatus(
            @PathVariable("bugReportId") Long bugReportId,
            @RequestBody StatusDto statusDto,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        projectService.updateBugReportStatus(bugReportId, toBugReportStatus(statusDto), userDetails.getUsername());
    }

    private BugReportStatus toBugReportStatus(StatusDto statusDto) {
        return Arrays.stream(BugReportStatus.values())
                .filter(it -> it.getValue().equals(statusDto.status()))
                .findAny()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "status not found"));
    }
}
