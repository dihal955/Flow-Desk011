package com.jira.demo.Service;

import com.jira.demo.dto.RoleUpdateRequest;
import com.jira.demo.dto.UserResponse;
import com.jira.demo.entity.Role;
import com.jira.demo.entity.User;
import com.jira.demo.exception.LastAdminException;
import com.jira.demo.exception.ResourceNotFoundException;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse updateRole(Long id, RoleUpdateRequest request) {
        String callerEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        User caller = userRepository.findByEmail(callerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Caller not found: " + callerEmail));

        // Demo callers cannot use the admin panel (they pass hasRole('SUPER_ADMIN') otherwise)
        if (caller.isDemo()) {
            throw new AccessDeniedException("Demo users cannot change roles");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found " + id));

        if (user.isDemo()) {
            throw new AccessDeniedException("Cannot change role of a demo user");
        }

        // Demo admins are excluded from the "last admin" count — they get purged
        if (user.getRole() == Role.SUPER_ADMIN && request.role() != Role.SUPER_ADMIN
                && userRepository.countByRoleAndDemoFalse(Role.SUPER_ADMIN) <= 1) {
            throw new LastAdminException("Cannot demote the last super admin");
        }

        user.setRole(request.role());
        return UserResponse.from(userRepository.save(user));
    }
}