package com.innowise.demo.authservice.controller;

import com.innowise.demo.authservice.dto.LoginRequest;
import com.innowise.demo.authservice.dto.RegisterRequest;
import com.innowise.demo.authservice.dto.TokenResponse;
import com.innowise.demo.authservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request, Authentication auth) {
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            userService.saveUser(request.login(), request.password(), request.roles());
            return ResponseEntity.ok("User registered");
        }
        return ResponseEntity.status(403).body("Admin access required");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        String tokenUrl = "http://localhost:8080/realms/user-service-realm/protocol/openid-connect/token";
        Map<String, String> body = Map.of(
                "grant_type", "password",
                "client_id", "user-service-client",
                "client_secret", "your-client-secret-here",
                "username", request.login(),
                "password", request.password()
        );
        try {
            Map response = restTemplate.postForObject(tokenUrl, body, Map.class);
            String accessToken = (String) response.get("access_token");
            String refreshToken = (String) response.get("refresh_token");
            return ResponseEntity.ok(new TokenResponse(accessToken, refreshToken));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(null);
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<String> validate(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return ResponseEntity.ok("Token valid for: " + auth.getName());
        }
        return ResponseEntity.status(401).body("Invalid token");
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        String tokenUrl = "http://localhost:8080/realms/user-service-realm/protocol/openid-connect/token";
        Map<String, String> requestBody = Map.of(
                "grant_type", "refresh_token",
                "client_id", "user-service-client",
                "client_secret", "your-client-secret-here",
                "refresh_token", refreshToken
        );
        try {
            Map response = restTemplate.postForObject(tokenUrl, requestBody, Map.class);
            String accessToken = (String) response.get("access_token");
            String newRefreshToken = (String) response.get("refresh_token");
            return ResponseEntity.ok(new TokenResponse(accessToken, newRefreshToken));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(null);
        }
    }
}