package com.jira.demo.controller;

import com.jira.demo.Service.SprintService;
import com.jira.demo.dto.SprintRequest;
import com.jira.demo.dto.SprintResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/sprints")
@RequiredArgsConstructor
public class SprintController {

    private final SprintService sprintService;

    @PostMapping
    @PreAuthorize("@projectSecurity.isProjectAdmin(#projectId, authentication.name)")
    public ResponseEntity<SprintResponse> create(@PathVariable Long projectId,
                                                 @Valid @RequestBody SprintRequest request,
                                                 Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sprintService.create(projectId, request, auth.getName()));
    }

    @GetMapping
    @PreAuthorize("@projectSecurity.isMember(#projectId, authentication.name)")
    public List<SprintResponse> list(@PathVariable Long projectId) {
        return sprintService.list(projectId);
    }
}