package com.example.controllers;

import com.example.dto.project.*;
import com.example.services.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public List<ProjectDto> getAllProjects(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return projectService.findProjectsForUser(userDetails.getUsername()).stream()
                .map(entity ->
                        new ProjectDto(entity.getId(), entity.getProjectName(), entity.getDescription())
                )
                .toList();
    }

    @PostMapping
    public ResponseEntity<ProjectIdDto> createProject(
            @RequestBody CreateProjectDto projectDto,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        var project = projectService.create(projectDto, userDetails.getUsername());
        return new ResponseEntity<>(new ProjectIdDto(project.getId().toString()), HttpStatus.CREATED);
    }

    @PostMapping("/{projectId}/teamleader")
    public ResponseEntity setTeamLeader(@RequestBody UserIdDto userIdDto, @PathVariable Long projectId) {
        projectService.setTeamleader(projectId, userIdDto.userId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{projectId}/developers")
    public ResponseEntity addDeveloper(@RequestBody UserIdDto userIdDto, @PathVariable Long projectId) {
        projectService.addDeveloper(projectId, userIdDto.userId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{projectId}/testers")
    public ResponseEntity addTester(@RequestBody UserIdDto userIdDto, @PathVariable Long projectId) {
        projectService.addTester(projectId, userIdDto.userId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{projectId}/milestones")
    public ResponseEntity addMilestone(
            @RequestBody CreateMilestoneDto milestoneDto,
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        var milestone = projectService.addMilestone(projectId, milestoneDto, userDetails.getUsername());
        return new ResponseEntity<>(new MilestoneIdDto(milestone.getId().toString()), HttpStatus.CREATED);
    }

    @PostMapping("/{projectId}/test")
    public void testProject(
            @PathVariable String projectId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        var projectIdLong = parseLongOrNull(projectId);
        if (projectIdLong == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found");
        projectService.testProject(projectIdLong, userDetails.getUsername());
    }

    @PostMapping("/{projectId}/bugreports")
    public ResponseEntity<BugReportIdDto> addBugReport(@RequestBody CreateBugReportDto createBugReportDto, @PathVariable Long projectId) {
        var bugReport = projectService.addBugReport(projectId, createBugReportDto);
        return new ResponseEntity<>(new BugReportIdDto(bugReport.getId().toString()), HttpStatus.CREATED);
    }

    private Long parseLongOrNull(String number) {
        try {
            return Long.parseLong(number);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
