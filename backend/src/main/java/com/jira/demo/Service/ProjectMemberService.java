package com.jira.demo.Service;

import com.jira.demo.dto.AddProjectMemberRequest;
import com.jira.demo.dto.InviteMemberRequest;
import com.jira.demo.dto.ProjectMemberResponse;
import com.jira.demo.dto.UpdateProjectMemberRoleRequest;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> list(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        return projectMemberRepository.findByProjectId(projectId).stream()
                .map(ProjectMemberResponse::from)
                .toList();
    }

    @Transactional
    public ProjectMemberResponse add(Long projectId, AddProjectMemberRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));

        if (projectMemberRepository.existsByProjectIdAndUserEmail(projectId, user.getEmail())) {
            throw new DuplicateResourceException("User is already a member of this project");
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member.setRole(request.role());
        return ProjectMemberResponse.from(projectMemberRepository.save(member));
    }

    @Transactional
    public ProjectMemberResponse updateRole(Long projectId, Long userId,
                                            UpdateProjectMemberRoleRequest request,
                                            String callerEmail) {
        ProjectMember target = getOrThrow(projectId, userId);
        boolean callerSuper = isSuperAdmin(callerEmail);

        if (!callerSuper && request.role() == ProjectRole.ADMIN) {
            throw new AccessDeniedException("Only a super admin can assign the project ADMIN role");
        }
        if (!callerSuper && target.getRole() == ProjectRole.ADMIN) {
            throw new AccessDeniedException("Project admins can only be modified by a super admin");
        }

        target.setRole(request.role());
        return ProjectMemberResponse.from(target);
    }

    @Transactional
    public void remove(Long projectId, Long userId, String callerEmail) {
        ProjectMember target = getOrThrow(projectId, userId);

        if (target.getRole() == ProjectRole.ADMIN && !isSuperAdmin(callerEmail)) {
            throw new AccessDeniedException(
                    "Project admins cannot be removed; delete the project instead");
        }
        projectMemberRepository.delete(target);
    }

    @Transactional
    public void leave(Long projectId, String email) {
        ProjectMember me = projectMemberRepository.findByProjectIdAndUserEmail(projectId, email)
                .orElseThrow(() -> new ResourceNotFoundException("Not a member of this project"));

        if (me.getRole() == ProjectRole.ADMIN) {
            throw new AccessDeniedException(
                    "Project admins cannot leave; delete the project instead");
        }
        projectMemberRepository.delete(me);
    }

    private boolean isSuperAdmin(String email) {
        return userRepository.findByEmail(email)
                .map(u -> u.getRole() == Role.SUPER_ADMIN)
                .orElse(false);
    }

    private ProjectMember getOrThrow(Long projectId, Long userId) {
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User " + userId + " is not a member of project " + projectId));
    }
    @Transactional
    public ProjectMemberResponse addByEmail(Long projectId, InviteMemberRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account with email " + request.email() +
                                ". Ask them to register first."));

        if (user.isDemo()) {
            throw new AccessDeniedException(
                    "Demo users cannot be added to real projects");
        }

        if (projectMemberRepository.existsByProjectIdAndUserEmail(projectId, user.getEmail())) {
            throw new DuplicateResourceException(
                    "This user is already a member of the project");
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member.setRole(request.role());
        return ProjectMemberResponse.from(projectMemberRepository.save(member));
    }
}