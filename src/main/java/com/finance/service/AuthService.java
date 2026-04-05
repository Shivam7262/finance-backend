package com.finance.service;

import com.finance.dto.LoginDTO;
import com.finance.dto.RegisterDTO;
import com.finance.enums.Role;
import com.finance.model.User;
import com.finance.repository.UserRepository;
import com.finance.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public Map<String, Object> register(RegisterDTO dto) {
        Map<String, Object> response = new HashMap<>();
        String normalizedEmail = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailAndDeletedAtIsNull(normalizedEmail)) {
            response.put("success", false);
            response.put("message", "Email already exists");
            return response;
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.VIEWER);
        user.setActive(true);

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());

        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("token", token);
        response.put("role", user.getRole());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        return response;
    }

    public Map<String, Object> login(LoginDTO dto) {
        Map<String, Object> response = new HashMap<>();
        String normalizedEmail = dto.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmailAndDeletedAtIsNull(normalizedEmail).orElse(null);

        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }

        if (!user.isActive()) {
            response.put("success", false);
            response.put("message", "Account is disabled");
            return response;
        }

        String token = jwtUtil.generateToken(user.getEmail());

        response.put("success", true);
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("role", user.getRole());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        return response;
    }
}
