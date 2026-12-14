package com.jira.demo.controller;

import com.jira.demo.Service.CommentService;
import com.jira.demo.dto.CommentRequest;
import com.jira.demo.dto.CommentResponse;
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
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/api/tasks/{taskId}/comments")
    @PreAuthorize("@projectSecurity.isMemberOfTaskProject(#taskId, authentication.name)")
    public ResponseEntity<CommentResponse> create(@PathVariable Long taskId,
                                                  @Valid @RequestBody CommentRequest request,
                                                  Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.create(taskId, request, auth.getName()));
    }

    @GetMapping("/api/tasks/{taskId}/comments")
    @PreAuthorize("@projectSecurity.isMemberOfTaskProject(#taskId, authentication.name)")
    public List<CommentResponse> list(@PathVariable Long taskId) {
        return commentService.listByTask(taskId);
    }

    @DeleteMapping("/api/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@projectSecurity.canDeleteComment(#commentId, authentication.name)")
    public void delete(@PathVariable Long commentId) {
        commentService.delete(commentId);
    }
}