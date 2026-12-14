package com.jira.demo.dto;

import com.jira.demo.entity.Role;

public record AuthResponse(String token, Long userId, String name, String email, Role role) {
}
