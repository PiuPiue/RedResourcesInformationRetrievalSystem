package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TagRequest {

    @NotBlank(message = "标签名称不能为空")
    @Size(max = 64, message = "标签名称不能超过 64 字")
    private String name;

    @Size(max = 255, message = "标签描述不能超过 255 字")
    private String description;
}
