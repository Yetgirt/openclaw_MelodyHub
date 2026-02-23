package com.melodyhub.dto;

import lombok.Data;

/**
 * 认证响应DTO
 */
@Data
public class AuthResponse {
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String token;
}
