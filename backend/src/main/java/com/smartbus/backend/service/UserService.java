package com.smartbus.backend.service;

import com.smartbus.backend.entity.User;
import com.smartbus.backend.repository.UserRepository;
import com.smartbus.backend.security.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(String username, String password, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("User already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); 
        user.setRole(role);

        return userRepository.save(user);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public User ensureUserCredentials(String username, String password, Role role) {
        User existing = findByUsername(username);

        if (existing == null) {
            return createUser(username, password, role);
        }

        boolean needsPasswordUpdate = !checkPassword(password, existing.getPassword());
        boolean needsRoleUpdate = existing.getRole() != role;

        if (needsPasswordUpdate) {
            existing.setPassword(passwordEncoder.encode(password));
        }

        if (needsRoleUpdate) {
            existing.setRole(role);
        }

        if (needsPasswordUpdate || needsRoleUpdate) {
            return userRepository.save(existing);
        }

        return existing;
    }
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
