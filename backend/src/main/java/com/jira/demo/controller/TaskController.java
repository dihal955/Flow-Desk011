package com.jira.demo.controller;

import com.jira.demo.Service.TaskService;
import com.jira.demo.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/api/projects/{projectId}/tasks")
    @PreAuthorize("@projectSecurity.canManageTasks(#projectId, authentication.name)")
    public ResponseEntity<TaskResponse> create(@PathVariable Long projectId,
                                               @Valid @RequestBody TaskRequest request,
                                               Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.create(projectId, request, auth.getName()));
    }

    @GetMapping("/api/projects/{projectId}/tasks")
    @PreAuthorize("@projectSecurity.isMember(#projectId, authentication.name)")
    public List<TaskResponse> getByProject(@PathVariable Long projectId) {
        return taskService.findByProject(projectId);
    }

    @GetMapping("/api/tasks/{id}")
    @PreAuthorize("@projectSecurity.isMemberOfTaskProject(#id, authentication.name)")
    public TaskResponse getById(@PathVariable Long id) {
        return taskService.findById(id);
    }

    @PutMapping("/api/tasks/{id}")
    @PreAuthorize("@projectSecurity.canManageTask(#id, authentication.name)")
    public TaskResponse update(@PathVariable Long id,
                               @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, request);
    }

    @PatchMapping("/api/tasks/{id}/status")
    @PreAuthorize("@projectSecurity.canMoveTask(#id, authentication.name)")
    public TaskResponse updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody TaskStatusUpdateRequest request) {
        return taskService.updateStatus(id, request);
    }

    @DeleteMapping("/api/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@projectSecurity.canDeleteTask(#id, authentication.name)")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }
    @GetMapping("/api/projects/{projectId}/board")
    @PreAuthorize("@projectSecurity.isMember(#projectId, authentication.name)")
    public BoardResponse getBoard(@PathVariable Long projectId) {
        return taskService.getBoard(projectId);
    }

    @PatchMapping("/api/tasks/{id}/position")
    @PreAuthorize("@projectSecurity.canMoveTask(#id, authentication.name)")
    public TaskResponse moveTask(@PathVariable Long id,
                                 @Valid @RequestBody TaskPositionRequest request) {
        return taskService.moveTask(id, request);
    }
}
