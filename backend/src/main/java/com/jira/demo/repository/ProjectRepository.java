package com.jira.demo.repository;

import com.jira.demo.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
          boolean existsByProjectKey(String projectKey);
          List<Project> findByCreatedByIdIn(Collection<Long> userIds);



}
