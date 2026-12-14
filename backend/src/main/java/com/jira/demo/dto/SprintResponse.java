package com.jira.demo.dto;

import com.jira.demo.entity.Sprint;

import java.time.LocalDate;

public record SprintResponse(
        Long id,
        Long projectId,
        String name,
        LocalDate startDate,
        LocalDate endDate
) {
    public static SprintResponse from(Sprint s) {
        return new SprintResponse(
                s.getId(),
                s.getProject().getId(),
                s.getName(),
                s.getStartDate(),
                s.getEndDate()
        );
    }
}