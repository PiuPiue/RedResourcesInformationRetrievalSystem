package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "学工号/账号不能为空")
    private String number;

    @NotBlank(message = "初始密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需为 6~64 位")
    private String password;

    private String dept;

    @NotBlank(message = "角色不能为空")
    private String role;
}
