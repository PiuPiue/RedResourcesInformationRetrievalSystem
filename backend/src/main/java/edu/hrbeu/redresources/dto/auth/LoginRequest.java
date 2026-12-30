package edu.hrbeu.redresources.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "学工号/账号不能为空")
    private String number;

    @NotBlank(message = "密码不能为空")
    private String password;
}
