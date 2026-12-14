package com.jira.demo.config;

import com.jira.demo.entity.User;
import com.jira.demo.repository.ProjectRepository;
import com.jira.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DemoCleanupScheduler {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    @Value("${app.demo.ttl-minutes:120}")
    private long ttlMinutes;

    @Scheduled(fixedDelay = 15 * 60 * 1000L)
    @Transactional
    public void purge() {
        Instant cutoff = Instant.now().minus(Duration.ofMinutes(ttlMinutes));
        List<User> expired = userRepository.findByDemoTrueAndCreatedAtBefore(cutoff);
        if (expired.isEmpty()) return;

        List<Long> ids = expired.stream().map(User::getId).toList();
        projectRepository.deleteAll(projectRepository.findByCreatedByIdIn(ids));
        userRepository.deleteAll(expired);
        log.info("Purged {} demo users", expired.size());
    }
}