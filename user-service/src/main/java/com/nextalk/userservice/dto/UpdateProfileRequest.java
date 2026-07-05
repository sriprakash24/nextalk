package com.nextalk.userservice.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String profilePicUrl;
    private String statusMessage;
}
