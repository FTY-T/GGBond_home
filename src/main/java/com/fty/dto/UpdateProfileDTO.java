package com.fty.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Size;

@Data
public class UpdateProfileDTO {

    @Size(max = 32, message = "昵称不能超过 32 个字符")
    private String nickname;

    @Size(max = 255)
    private String avatar;

    @Email(message = "邮箱格式不正确")
    private String email;

    /** 前端带上当前版本号，用于乐观锁 */
    private Integer version;
}
