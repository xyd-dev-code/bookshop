package com.bookshop.module.system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResp {
    private Long id;
    private String email;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer vipLevel;
    private Integer points;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private String role;
}
