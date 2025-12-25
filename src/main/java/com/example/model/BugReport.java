package com.example.model;

import com.example.model.enums.BugReportStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bug_reports")
@Getter
@Setter
@NoArgsConstructor
public class BugReport {

    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "description")
    private String description;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private BugReportStatus status;

    public BugReport(String description, Project project) {
        this.description = description;
        this.project = project;
        this.status = BugReportStatus.OPEN;
    }
}
