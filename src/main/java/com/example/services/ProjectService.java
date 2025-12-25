package com.example.services;

import com.example.dto.project.CreateBugReportDto;
import com.example.dto.project.CreateMilestoneDto;
import com.example.dto.project.CreateProjectDto;
import com.example.model.BugReport;
import com.example.model.Milestone;
import com.example.model.Project;
import com.example.model.enums.BugReportStatus;
import com.example.model.enums.MilestoneStatus;
import com.example.repo.BugReportRepository;
import com.example.repo.MilestoneRepository;
import com.example.repo.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;

import static com.example.model.enums.BugReportStatus.*;
import static com.example.model.enums.TicketStatus.COMPLETED;

@Service
@RequiredArgsConstructor
public class ProjectService {

  private final ProjectRepository projectRepository;
  private final MilestoneRepository milestoneRepository;
  private final BugReportRepository bugReportRepository;
  private final UserService userService;

  public Project create(CreateProjectDto dto, String creatorUsername) {
    var creator = userService.getByUsername(creatorUsername);
    return projectRepository.save(
      new Project(
        dto.projectName(),
        dto.description(),
        creator
      )
    );
  }

  public List<Project> findProjectsForUser(String username) {
    return projectRepository.findAll().stream()
      .filter(project ->
        isManager(username, project) || isTeamleader(username, project) || isDeveloper(username, project) || isTester(username, project)
      )
      .toList();
  }

  public List<BugReport> findBugReportsForUser(String username) {
    return bugReportRepository.findAll();
  }

  @SuppressWarnings("preview")
  @Transactional
  public void setTeamleader(Long projectId, String username) {
    try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
      var project = scope.fork(() -> projectRepository.findById(projectId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"))
      );
      var user = scope.fork(() -> userService.getByUsername(username));
      scope.join();
      scope.throwIfFailed();
      projectRepository.setTeamleader(project.get().getId(), user.get());
    } catch (ExecutionException | InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  @Transactional
  public void addDeveloper(Long projectId, String username) {
    var project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
    var user = userService.getByUsername(username);
    project.getDevelopers().add(user);
    projectRepository.save(project);
  }

  @Transactional
  public void addTester(Long projectId, String username) {
    var project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
    var user = userService.getByUsername(username);
    project.getTesters().add(user);
    projectRepository.save(project);
  }

  @Transactional
  public Milestone addMilestone(Long projectId, CreateMilestoneDto milestoneDto, String requesterUsername) {
    var project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
    if (!project.getManager().getUsername().equals(requesterUsername))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    return milestoneRepository.save(new Milestone(
      milestoneDto.name(),
      milestoneDto.startDate(),
      milestoneDto.endDate(),
      project
    ));
  }

  public Milestone getMilestone(Long milestoneId) {
    return milestoneRepository.findById(milestoneId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "milestone not found"));
  }

  @Transactional
  public BugReport addBugReport(Long projectId, CreateBugReportDto dto) {
    var project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
    return bugReportRepository.save(new BugReport(
      dto.description(),
      project
    ));
  }

  @Transactional
  public void updateBugReportStatus(Long bugReportId, BugReportStatus status, String username) {
    var bugReport = bugReportRepository.findById(bugReportId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "bug report not found"));

    var project = bugReport.getProject();

    if (!isTester(username, project) && !isDeveloper(username, project))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);

    if (isTester(username, project) && !List.of(OPEN, TESTED, CLOSED).contains(status)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tester can either open or test a bugreport");
    }

    if (isDeveloper(username, project) && status != FIXED)  {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tester can only fix a bugreport");
    }

    bugReport.setStatus(status);
    bugReportRepository.save(bugReport);
  }

  @Transactional
  public void updateMilestoneStatus(Long milestoneId, MilestoneStatus status) {
    var milestone = milestoneRepository.findById(milestoneId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "milestone not found"));

    if (Objects.requireNonNull(status) == MilestoneStatus.CLOSED) {
      var allTicketsCompleted =
        milestone.getTickets().stream().allMatch(ticket -> ticket.getStatus() == COMPLETED);

      if (!allTicketsCompleted) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "All milestone tickets should be completed");
      }
    }
    milestone.setStatus(status);
    milestoneRepository.save(milestone);
  }

  public void testProject(Long projectId, String username) {
    var project = projectRepository.findById(projectId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
    project.getTesters().stream()
      .filter(tester -> tester.getUsername().equals(username))
      .findAny()
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
  }

  private boolean isTester(String username, Project project) {
    return project.getTesters().stream()
      .anyMatch(tester -> tester.getUsername().equals(username));
  }

  private boolean isDeveloper(String username, Project project) {
    return project.getDevelopers().stream()
      .anyMatch(dev -> dev.getUsername().equals(username));
  }

  private boolean isTeamleader(String username, Project project) {
    return project.getTeamleader().getUsername().equals(username);
  }

  private boolean isManager(String username, Project project) {
    return project.getManager().getUsername().equals(username);
  }
}
