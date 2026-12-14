package com.jira.demo.security;

import com.jira.demo.dto.AuthResponse;
import com.jira.demo.entity.*;
import com.jira.demo.exception.DemoDisabledException;
import com.jira.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DemoAuthService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.demo.enabled:true}")
    private boolean enabled;

    @Value("${app.demo.ttl-minutes:120}")
    private long ttlMinutes;

    @Transactional
    public AuthResponse loginAsDemoAdmin() {
        if (!enabled) {
            throw new DemoDisabledException("Demo login is disabled");
        }

        User demo = new User();
        demo.setName("Demo Admin");
        demo.setEmail("demo-" + UUID.randomUUID().toString().substring(0, 8) + "@demo.local");
        demo.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
        demo.setRole(Role.SUPER_ADMIN);
        demo.setDemo(true);
        userRepository.save(demo);

        seedSampleData(demo);

        String token = jwtService.generateToken(
                demo.getEmail(), ttlMinutes * 60_000L);
        return new AuthResponse(token, demo.getId(), demo.getName(), demo.getEmail(),demo.getRole());
    }

    private void seedSampleData(User owner) {
        Project p = new Project();
        p.setName("Demo Project " + UUID.randomUUID().toString().substring(0, 4));
        p.setProjectKey(randomKey());
        p.setCreatedBy(owner);
        projectRepository.save(p);

        ProjectMember m = new ProjectMember();
        m.setProject(p);
        m.setUser(owner);
        m.setRole(ProjectRole.ADMIN);
        projectMemberRepository.save(m);

        String[][] seed = {
                {"Design login page",     "HIGH"},
                {"Set up CI pipeline",    "MEDIUM"},
                {"Write onboarding docs", "LOW"},
        };
        int position = 0;
        for (String[] t : seed) {
            Task task = new Task();
            task.setTitle(t[0]);
            task.setPriority(TaskPriority.valueOf(t[1]));
            task.setProject(p);
            task.setCreatedBy(owner);
            task.setPosition(position++);
            taskRepository.save(task);
        }
    }

    private String randomKey() {
        Random r = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append((char) ('A' + r.nextInt(26)));
        }
        return sb.toString();
    }
}