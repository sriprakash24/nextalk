package com.nextalk.userservice.service;

import com.nextalk.userservice.dto.UpdateProfileRequest;
import com.nextalk.userservice.dto.UserResponse;
import com.nextalk.userservice.model.User;
import com.nextalk.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository userRepository;

    public UserResponse getProfile(Long userId) {
        User user = findUserOrThrow(userId);
        return UserResponse.fromEntity(user);
    }

    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserOrThrow(userId);

        if (request.getProfilePicUrl() != null) {
            user.setProfilePicUrl(request.getProfilePicUrl());
        }
        if (request.getStatusMessage() != null) {
            user.setStatusMessage(request.getStatusMessage());
        }

        User saved = userRepository.save(user);
        return UserResponse.fromEntity(saved);
    }

    public List<UserResponse> getOnlineUsers() {
        return userRepository.findByOnlineTrue()
                .stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }
}
