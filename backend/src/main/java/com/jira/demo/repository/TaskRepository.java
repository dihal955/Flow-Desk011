package com.jira.demo.repository;

import com.jira.demo.entity.Task;
import com.jira.demo.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
      List<Task> findByProjectId(Long projectId);
      List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);
      List<Task> findByProjectIdAndStatusOrderByPositionAscIdAsc(Long projectId, TaskStatus status);
}

