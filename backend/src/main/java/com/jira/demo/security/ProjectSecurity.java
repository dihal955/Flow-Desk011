package com.jira.demo.security;

import com.jira.demo.entity.ProjectRole;
import com.jira.demo.entity.Role;
import com.jira.demo.repository.CommentRepository;
import com.jira.demo.repository.ProjectMemberRepository;
import com.jira.demo.repository.TaskRepository;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("projectSecurity")
@RequiredArgsConstructor
public class ProjectSecurity {

    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;



    public boolean isSuperAdmin(String email) {
        return userRepository.findByEmail(email)
                .map(u -> u.getRole() == Role.SUPER_ADMIN && !u.isDemo())
                .orElse(false);
    }



    public boolean isMember(Long projectId, String email) {
        return isSuperAdmin(email)
                || projectMemberRepository.existsByProjectIdAndUserEmail(projectId, email);
    }

    public boolean isProjectAdmin(Long projectId, String email) {
        if (isSuperAdmin(email)) return true;
        return projectMemberRepository.findByProjectIdAndUserEmail(projectId, email)
                .map(m -> m.getRole() == ProjectRole.ADMIN)
                .orElse(false);
    }



    public boolean isMemberOfTaskProject(Long taskId, String email) {
        return taskRepository.findById(taskId)
                .map(t -> isMember(t.getProject().getId(), email))
                .orElse(false);
    }

    public boolean canManageTasks(Long projectId, String email) {
        if (isSuperAdmin(email)) return true;
        return projectMemberRepository.findByProjectIdAndUserEmail(projectId, email)
                .map(m -> m.getRole() == ProjectRole.ADMIN || m.getRole() == ProjectRole.MEMBER)
                .orElse(false);
    }

    public boolean canMoveTask(Long taskId, String email) {
        return taskRepository.findById(taskId)
                .map(t -> canManageTasks(t.getProject().getId(), email))
                .orElse(false);
    }

    public boolean canDeleteTask(Long taskId, String email) {
        if (isSuperAdmin(email)) return true;
        return taskRepository.findById(taskId).map(t -> {
            Long projectId = t.getProject().getId();
            if (isProjectAdmin(projectId, email)) return true;
            return t.getCreatedBy() != null
                    && t.getCreatedBy().getEmail().equals(email);
        }).orElse(false);
    }


    public boolean canAddMember(Long projectId, ProjectRole targetRole, String email) {
        if (isSuperAdmin(email)) return true;
        if (!isProjectAdmin(projectId, email)) return false;
        return targetRole == ProjectRole.MEMBER || targetRole == ProjectRole.VIEWER;
    }

    public boolean canUpdateMemberRole(Long projectId, ProjectRole targetRole, String email) {
        return canAddMember(projectId, targetRole, email);
    }

    public boolean canRemoveMember(Long projectId, String email) {
        return isSuperAdmin(email) || isProjectAdmin(projectId, email);
    }

    public boolean canDeleteComment(Long commentId, String email) {
        if (isSuperAdmin(email)) return true;
        return commentRepository.findById(commentId).map(c -> {
            Long projectId = c.getTask().getProject().getId();
            if (isProjectAdmin(projectId, email)) return true;
            return c.getAuthor().getEmail().equals(email);
        }).orElse(false);
    }
    public boolean canManageTask(Long taskId, String email) {
        return taskRepository.findById(taskId)
                .map(t -> canManageTasks(t.getProject().getId(), email))
                .orElse(false);
    }
}
