package com.jira.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SprintRequest(
        @NotBlank(message = "Sprint name is required")
        @Size(max = 150, message = "Sprint name must be at most 150 characters")
        String name,

        LocalDate startDate,

        LocalDate endDate
) {
}