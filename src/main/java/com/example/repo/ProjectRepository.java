package com.example.repo;

import com.example.model.Project;
import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query(value = "update Project p set p.teamleader = ?2 where p.id = ?1")
    @Modifying
    void setTeamleader(Long projectId, User teamleader);
}
