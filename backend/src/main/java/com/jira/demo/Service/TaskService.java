package com.jira.demo.Service;

import com.jira.demo.dto.*;
import com.jira.demo.entity.Project;
import com.jira.demo.entity.Task;
import com.jira.demo.entity.TaskStatus;
import com.jira.demo.entity.User;
import com.jira.demo.exception.ResourceNotFoundException;
import com.jira.demo.repository.ProjectRepository;
import com.jira.demo.repository.TaskRepository;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public TaskResponse create(Long projectId, TaskRequest request, String creatorEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setProject(project);
        task.setCreatedBy(creator);

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        return taskRepository.findByProjectId(projectId).stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long id) {
        return TaskResponse.from(getOrThrow(id));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = getOrThrow(id);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatusUpdateRequest request) {
        Task task = getOrThrow(id);
        task.setStatus(request.status());
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long id) {
        taskRepository.delete(getOrThrow(id));
    }

    private Task getOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
    }
    @Transactional(readOnly = true)
    public BoardResponse getBoard(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        return new BoardResponse(
                taskRepository.findByProjectIdAndStatusOrderByPositionAscIdAsc(projectId, TaskStatus.TODO)
                        .stream().map(TaskResponse::from).toList(),
                taskRepository.findByProjectIdAndStatusOrderByPositionAscIdAsc(projectId, TaskStatus.IN_PROGRESS)
                        .stream().map(TaskResponse::from).toList(),
                taskRepository.findByProjectIdAndStatusOrderByPositionAscIdAsc(projectId, TaskStatus.COMPLETED)
                        .stream().map(TaskResponse::from).toList()
        );
    }

    @Transactional
    public TaskResponse moveTask(Long id, TaskPositionRequest request) {
        Task task = getOrThrow(id);
        TaskStatus oldStatus = task.getStatus();
        TaskStatus newStatus = request.status();
        Long projectId = task.getProject().getId();
        int targetPosition = request.position();

        List<Task> targetTasks = new ArrayList<>(taskRepository
                .findByProjectIdAndStatusOrderByPositionAscIdAsc(projectId, newStatus)
                .stream()
                .filter(t -> t.getId() != id)
                .toList());

        int insertAt = Math.min(targetPosition, targetTasks.size());
        task.setStatus(newStatus);
        targetTasks.add(insertAt, task);

        for (int i = 0; i < targetTasks.size(); i++) {
            targetTasks.get(i).setPosition(i);
        }
        taskRepository.saveAll(targetTasks);

        if (oldStatus != newStatus) {
            List<Task> oldTasks = taskRepository
                    .findByProjectIdAndStatusOrderByPositionAscIdAsc(projectId, oldStatus)
                    .stream()
                    .filter(t -> t.getId() != id)
                    .collect(java.util.stream.Collectors.toList());
            for (int i = 0; i < oldTasks.size(); i++) {
                oldTasks.get(i).setPosition(i);
            }
            taskRepository.saveAll(oldTasks);
        }

        return TaskResponse.from(task);
    }
}