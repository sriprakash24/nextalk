package com.nextalk.userservice.dto;

import com.nextalk.userservice.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String role;
    private String profilePicUrl;
    private String statusMessage;
    private boolean online;

    public static UserResponse fromEntity(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .profilePicUrl(user.getProfilePicUrl())
                .statusMessage(user.getStatusMessage())
                .online(user.isOnline())
                .build();
    }
}
