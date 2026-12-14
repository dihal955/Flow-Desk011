package com.jira.demo.dto;

import java.util.List;

public record BoardResponse(
        List<TaskResponse> todo,
        List<TaskResponse> inProgress,
        List<TaskResponse> completed
) {}