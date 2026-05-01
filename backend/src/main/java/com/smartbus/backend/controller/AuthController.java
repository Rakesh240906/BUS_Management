package com.smartbus.backend.controller;

import com.smartbus.backend.entity.User;
import com.smartbus.backend.security.JwtUtil;
import com.smartbus.backend.security.Role;
import com.smartbus.backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role) {

        try {
            Role parsedRole = parseRole(role);
            userService.createUser(username.trim(), password, parsedRole);
            return ResponseEntity.ok("User created");
        } catch (IllegalStateException existsError) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("User already exists");
        } catch (IllegalArgumentException badRole) {
            return ResponseEntity.badRequest()
                    .body("Invalid role. Use PASSENGER, CONDUCTOR or ADMIN.");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestParam String username,
            @RequestParam String password) {

        User user = userService.findByUsername(username.trim());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        if (!userService.checkPassword(password, user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password");
        }

        return ResponseEntity.ok(
                jwtUtil.generateToken(user.getUsername(), user.getRole().name())
        );
    }

    private Role parseRole(String roleValue) {
        String normalized = roleValue == null ? "" : roleValue.trim().toUpperCase();
        if ("PASSENGER".equals(normalized)) {
            return Role.PASSENGER;
        }
        return Role.valueOf(normalized);
    }
}