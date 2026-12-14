package com.jira.demo.controller;

import com.jira.demo.Service.ProjectMemberService;
import com.jira.demo.dto.AddProjectMemberRequest;
import com.jira.demo.dto.InviteMemberRequest;
import com.jira.demo.dto.ProjectMemberResponse;
import com.jira.demo.dto.UpdateProjectMemberRoleRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    @GetMapping
    @PreAuthorize("@projectSecurity.isMember(#projectId, authentication.name)")
    public List<ProjectMemberResponse> list(@PathVariable Long projectId) {
        return projectMemberService.list(projectId);
    }

    @PostMapping
    @PreAuthorize("@projectSecurity.canAddMember(#projectId, #request.role(), authentication.name)")
    public ResponseEntity<ProjectMemberResponse> add(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectMemberService.add(projectId, request));
    }

    @PatchMapping("/{userId}")
    @PreAuthorize("@projectSecurity.canUpdateMemberRole(#projectId, #request.role(), authentication.name)")
    public ProjectMemberResponse updateRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @Valid @RequestBody UpdateProjectMemberRoleRequest request,
            Authentication auth) {
        return projectMemberService.updateRole(projectId, userId, request, auth.getName());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@projectSecurity.canRemoveMember(#projectId, authentication.name)")
    public void remove(@PathVariable Long projectId,
                       @PathVariable Long userId,
                       Authentication auth) {
        projectMemberService.remove(projectId, userId, auth.getName());
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@projectSecurity.isMember(#projectId, authentication.name)")
    public void leave(@PathVariable Long projectId, Authentication auth) {
        projectMemberService.leave(projectId, auth.getName());
    }
    @PostMapping("/by-email")
    @PreAuthorize("@projectSecurity.isProjectAdmin(#projectId, authentication.name)")
    public ResponseEntity<ProjectMemberResponse> addByEmail(
            @PathVariable Long projectId,
            @Valid @RequestBody InviteMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectMemberService.addByEmail(projectId, request));
    }
}