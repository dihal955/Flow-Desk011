package com.jira.demo.Service;

import com.jira.demo.dto.SprintRequest;
import com.jira.demo.dto.SprintResponse;
import com.jira.demo.entity.Project;
import com.jira.demo.entity.Sprint;
import com.jira.demo.entity.User;
import com.jira.demo.exception.ResourceNotFoundException;
import com.jira.demo.repository.ProjectRepository;
import com.jira.demo.repository.SprintRepository;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public SprintResponse create(Long projectId, SprintRequest request, String creatorEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        Sprint sprint = new Sprint();
        sprint.setProject(project);
        sprint.setName(request.name());
        sprint.setStartDate(request.startDate());
        sprint.setEndDate(request.endDate());
        sprint.setCreatedBy(creator);
        return SprintResponse.from(sprintRepository.save(sprint));
    }

    @Transactional(readOnly = true)
    public List<SprintResponse> list(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        return sprintRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(SprintResponse::from)
                .toList();
    }
}