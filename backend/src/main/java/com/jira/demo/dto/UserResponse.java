package com.jira.demo.dto;

import com.jira.demo.entity.Role;
import com.jira.demo.entity.User;

public record UserResponse(Role role, Long userId, String name, String email) {
    public static  UserResponse from(User user){
        return new UserResponse(user.getRole(), user.getId(), user.getName(), user.getEmail());
    }
}
