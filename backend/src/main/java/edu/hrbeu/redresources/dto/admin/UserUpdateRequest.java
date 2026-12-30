package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String dept;

    @NotBlank(message = "角色不能为空")
    private String role;
}
