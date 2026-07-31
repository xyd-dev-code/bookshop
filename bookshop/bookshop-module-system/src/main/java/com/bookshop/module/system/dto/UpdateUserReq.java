package com.bookshop.module.system.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserReq {

    @Size(max = 64)
    private String nickname;

    @Size(max = 255)
    private String avatar;

    @Size(max = 32)
    private String phone;
}
