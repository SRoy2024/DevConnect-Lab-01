package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.skills skill
            LEFT JOIN p.techStack tech
            WHERE LOWER(skill) = LOWER(:skillName)
               OR LOWER(tech.name) = LOWER(:skillName)
            """)
    List<Project> findBySkillName(@Param("skillName") String skillName);

    @Query("""
            SELECT p FROM Project p
            WHERE p.projectOwner.id = :developerId
               OR EXISTS (SELECT m.id FROM ProjectMember m
                          WHERE m.project = p AND m.developer.id = :developerId)
            """)
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
