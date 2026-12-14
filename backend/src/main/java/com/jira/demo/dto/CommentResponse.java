package com.jira.demo.dto;

import com.jira.demo.entity.Comment;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long taskId,
        Long authorId,
        String authorName,
        String body,
        Instant createdAt
) {
    public static CommentResponse from(Comment c) {
        return new CommentResponse(
                c.getId(),
                c.getTask().getId(),
                c.getAuthor().getId(),
                c.getAuthor().getName(),
                c.getBody(),
                c.getCreatedAt()
        );
    }
}