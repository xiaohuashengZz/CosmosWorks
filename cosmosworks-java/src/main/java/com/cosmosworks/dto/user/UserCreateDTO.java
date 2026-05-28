package com.cosmosworks.dto.user;

import jakarta.validation.constraints.Email;
import lombok.Data;
import java.util.List;

@Data
public class UserCreateDTO {
    private String username;
    private String password;
    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;
    private String avatar;
    private Integer status;
    private List<Long> roleIds;
}