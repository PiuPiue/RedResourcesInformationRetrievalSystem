package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiModelConfigRequest {

    @NotBlank(message = "配置名称不能为空")
    private String name;

    @NotBlank(message = "供应商不能为空")
    private String provider;

    @NotBlank(message = "模型类型不能为空（EMBEDDING / CHAT）")
    private String modelType;

    @NotBlank(message = "模型名称不能为空")
    private String modelName;

    @NotBlank(message = "Base URL 不能为空")
    private String baseUrl;

    /**
     * 更新时留空表示不修改原密钥
     */
    private String apiKey;

    private Integer dimension;

    private String remark;
}
