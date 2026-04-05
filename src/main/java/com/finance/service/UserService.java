package com.finance.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.finance.dto.AdminCreateUserDTO;
import com.finance.dto.UpdateUserDTO;
import com.finance.model.User;
import com.finance.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Map<String, Object> createUser(AdminCreateUserDTO dto) {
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
        user.setRole(dto.getRole());
        user.setActive(true);

        userRepository.save(user);

        response.put("success", true);
        response.put("message", "User created successfully");
        response.put("data", toMap(user));
        return response;
    }

    public Map<String, Object> getAllUsers() {
        List<User> users = userRepository.findAllByDeletedAtIsNull();
        List<Map<String, Object>> list = users.stream().map(this::toMap).toList();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", list);
        return response;
    }

    public Map<String, Object> getUserById(Long id) {
        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        response.put("success", true);
        response.put("data", toMap(user));
        return response;
    }

    public Map<String, Object> updateUser(Long id, UpdateUserDTO dto) {
        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        if (dto.getName() != null) user.setName(dto.getName());
        if (dto.getRole() != null) user.setRole(dto.getRole());
        if (dto.getActive() != null) user.setActive(dto.getActive());

        userRepository.save(user);

        response.put("success", true);
        response.put("message", "User updated successfully");
        response.put("data", toMap(user));
        return response;
    }

    public Map<String, Object> deleteUser(Long id) {
        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        user.setEmail(user.getEmail() + "#deleted#" + user.getId());
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        response.put("success", true);
        response.put("message", "User deleted successfully");
        return response;
    }

    private Map<String, Object> toMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole());
        map.put("active", user.isActive());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }
}
