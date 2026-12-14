package com.jira.demo.config;

import com.jira.demo.entity.Role;
import com.jira.demo.entity.User;
import com.jira.demo.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class SuperAdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String superAdminEmail;
    private final String superAdminPassword;

    public SuperAdminSeeder(UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.super-admin.email:}") String superAdminEmail,
                            @Value("${app.super-admin.password:}") String superAdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.superAdminEmail = superAdminEmail;
        this.superAdminPassword = superAdminPassword;
    }

    @Override
    public void run(String... args) {
        if (superAdminEmail.isBlank() || superAdminPassword.isBlank()) {
            log.info("Super admin seeder skipped: app.super-admin.email/password not set");
            return;
        }

        Optional<User> existing = userRepository.findByEmail(superAdminEmail);
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.SUPER_ADMIN) {
                log.warn("Super admin email {} already exists with role {}. " +
                                "Seeder skipped — change app.super-admin.email to seed a different account.",
                        superAdminEmail, existing.get().getRole());
            }
            return;
        }

        User user = new User();
        user.setEmail(superAdminEmail);
        user.setName("Super Admin");
        user.setPasswordHash(passwordEncoder.encode(superAdminPassword));
        user.setRole(Role.SUPER_ADMIN);
        userRepository.save(user);
        log.info("Seeded super admin: {}", superAdminEmail);
    }
}
