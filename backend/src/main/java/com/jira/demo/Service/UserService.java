package com.jira.demo.Service;

import com.jira.demo.dto.RoleUpdateRequest;
import com.jira.demo.dto.UserResponse;
import com.jira.demo.entity.User;
import com.jira.demo.exception.ResourceNotFoundException;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    public UserResponse UpdateRole(Long id, RoleUpdateRequest roleUpdateRequest){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found "+ id));
        return UserResponse.from(user);
    }

}
