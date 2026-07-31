package com.bookshop.module.system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterReq {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 32, message = "密码长度需在 6~32 之间")
    private String password;

    @NotBlank
    @Size(max = 64)
    private String nickname;
}
