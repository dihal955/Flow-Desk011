package com.jira.demo.controller;

import com.jira.demo.Service.UserService;
import com.jira.demo.dto.RoleUpdateRequest;
import com.jira.demo.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {

    private final UserService userService;

    @PatchMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id,
                                   @Valid @RequestBody RoleUpdateRequest request) {
        return userService.updateRole(id, request);
    }
}