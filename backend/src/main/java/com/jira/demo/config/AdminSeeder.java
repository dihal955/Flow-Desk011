package com.jira.demo.config;

import com.jira.demo.entity.Role;
import com.jira.demo.entity.User;
import com.jira.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component

public class AdminSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String AdminPassword;
    private final String AdminEmail;
    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       @Value("${app.admin.email:}") String AdminEmail,
                       @Value("${app.admin.password:}") String AdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.AdminPassword = AdminPassword;
        this.AdminEmail = AdminEmail;

    }
    @Override
    public void run(String... args) throws Exception {
        if(AdminPassword.isBlank() || AdminEmail.isBlank()) {return;}
        if(userRepository.existsByEmail(AdminEmail) )return;
        User user = new User();
        user.setEmail(AdminEmail);
        user.setName("Admin");
        user.setPasswordHash(passwordEncoder.encode(AdminPassword));
        user.setRole(Role.ADMIN);
        userRepository.save(user);

    }

}
