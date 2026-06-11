package com.codebattle.service;

import com.codebattle.dto.UserProfileResponse;
import com.codebattle.entity.User;
import com.codebattle.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserProfileResponse getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .rating(user.getRating())
                .wins(user.getWins())
                .losses(user.getLosses())
                .role(user.getRole() != null ? user.getRole().name() : "ROLE_USER")
                .build();
    }

    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> UserProfileResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .rating(user.getRating())
                        .wins(user.getWins())
                        .losses(user.getLosses())
                        .role(user.getRole() != null ? user.getRole().name() : "ROLE_USER")
                        .build())
                .collect(Collectors.toList());
    }
}
