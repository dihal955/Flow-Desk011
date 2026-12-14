package com.jira.demo.repository;

import com.jira.demo.entity.Role;
import com.jira.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Boolean existsByEmail(String email);
    long countByRole(Role role);
    long countByRoleAndDemoFalse(Role role);
    List<User> findByDemoTrueAndCreatedAtBefore(Instant cutoff);
}