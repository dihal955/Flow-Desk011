package com.jira.demo.controller;

import com.jira.demo.Service.ProjectService;
import com.jira.demo.dto.ProjectRequest;
import com.jira.demo.dto.ProjectResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request,
                                                  Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.create(request, auth.getName()));
    }

    @GetMapping
    public List<ProjectResponse> getAll(Authentication auth) {
        return projectService.findAllForUser(auth.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@projectSecurity.isMember(#id, authentication.name)")
    public ProjectResponse getById(@PathVariable Long id, Authentication auth) {
        return projectService.findByIdForUser(id, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@projectSecurity.isProjectAdmin(#id, authentication.name)")
    public ProjectResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ProjectRequest request) {
        return projectService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@projectSecurity.isProjectAdmin(#id, authentication.name)")
    public void delete(@PathVariable Long id) {
        projectService.delete(id);
    }
}
