package com.jira.demo.Service;

import com.jira.demo.dto.ProjectRequest;
import com.jira.demo.dto.ProjectResponse;
import com.jira.demo.entity.Project;
import com.jira.demo.entity.ProjectMember;
import com.jira.demo.entity.ProjectRole;
import com.jira.demo.entity.Role;
import com.jira.demo.entity.User;
import com.jira.demo.exception.DuplicateResourceException;
import com.jira.demo.exception.ResourceNotFoundException;
import com.jira.demo.repository.ProjectMemberRepository;
import com.jira.demo.repository.ProjectRepository;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProjectResponse create(ProjectRequest request, String creatorEmail) {
        if (projectRepository.existsByProjectKey(request.projectKey())) {
            throw new DuplicateResourceException(
                    "Project key already exists: " + request.projectKey());
        }
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        Project project = new Project();
        project.setName(request.name());
        project.setProjectKey(request.projectKey());
        project.setCreatedBy(creator);
        project = projectRepository.save(project);

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(creator);
        member.setRole(ProjectRole.ADMIN);   // creator becomes project admin
        projectMemberRepository.save(member);

        return ProjectResponse.from(project, ProjectRole.ADMIN);
    }

    /**
     * Visibility rules:
     *   - Real global ADMIN  → every project EXCEPT ones owned by demo users
     *   - Demo ADMIN         → only projects they are a member of
     *   - Regular USER       → only projects they are a member of
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> findAllForUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        if (user.getRole() == Role.SUPER_ADMIN && !user.isDemo()) {
            return projectRepository.findAll().stream()
                    .filter(p -> p.getCreatedBy() == null || !p.getCreatedBy().isDemo())
                    .map(p -> ProjectResponse.from(p, null))
                    .toList();
        }

        return projectMemberRepository.findByUserId(user.getId()).stream()
                .map(m -> ProjectResponse.from(m.getProject(), m.getRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findByIdForUser(Long id, String email) {
        Project project = getOrThrow(id);
        ProjectRole myRole = projectMemberRepository
                .findByProjectIdAndUserEmail(id, email)
                .map(ProjectMember::getRole)
                .orElse(null);
        return ProjectResponse.from(project, myRole);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = getOrThrow(id);
        boolean keyChanged = !project.getProjectKey().equals(request.projectKey());
        if (keyChanged && projectRepository.existsByProjectKey(request.projectKey())) {
            throw new DuplicateResourceException(
                    "Project key already exists: " + request.projectKey());
        }
        project.setName(request.name());
        project.setProjectKey(request.projectKey());
        return ProjectResponse.from(project, null);
    }

    @Transactional
    public void delete(Long id) {
        projectRepository.delete(getOrThrow(id));
    }

    private Project getOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }
}