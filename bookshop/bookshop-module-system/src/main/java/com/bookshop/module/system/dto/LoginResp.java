package com.bookshop.module.system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResp {
    private String accessToken;
    private String refreshToken;
    private long accessTtlSec;
    private UserInfoResp user;
    /** 该用户的角色编码列表,如 ["ROLE_USER"]。 */
    private List<String> roles;
}
