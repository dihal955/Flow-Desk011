package com.jira.demo.controller;

import com.jira.demo.dto.AuthResponse;
import com.jira.demo.security.DemoAuthService;
import com.jira.demo.security.DemoRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class DemoAuthController {

    private final DemoAuthService demoAuthService;
    private final DemoRateLimiter rateLimiter;

    @PostMapping("/demo")
    public ResponseEntity<AuthResponse> demoLogin(HttpServletRequest req) {
        if (!rateLimiter.tryAcquire(req.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        return ResponseEntity.ok(demoAuthService.loginAsDemoAdmin());
    }
}