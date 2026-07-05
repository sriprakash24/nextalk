package com.nextalk.userservice.controller;

import com.nextalk.userservice.dto.UpdateProfileRequest;
import com.nextalk.userservice.dto.UserResponse;
import com.nextalk.userservice.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * X-User-Id arrives on every request already — the Gateway put it there after
 * validating the caller's JWT. This service trusts that header and never
 * re-validates the token itself.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService userProfileService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(userProfileService.getProfile(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(@RequestHeader("X-User-Id") Long userId,
                                                  @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userProfileService.updateProfile(userId, request));
    }

    @GetMapping("/online")
    public ResponseEntity<List<UserResponse>> getOnlineUsers() {
        return ResponseEntity.ok(userProfileService.getOnlineUsers());
    }
}
