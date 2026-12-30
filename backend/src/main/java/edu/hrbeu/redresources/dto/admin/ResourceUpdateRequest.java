package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ResourceUpdateRequest {

    @NotBlank(message = "资源编号不能为空")
    private String resourceCode;

    @NotBlank(message = "资源名称不能为空")
    private String name;

    private String description;
    private String resourceTime;
    private Integer yearStart;
    private Integer yearEnd;

    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    private String coverUrl;
    private Boolean isRecommended;
    private Integer status;

    private List<Long> tagIds;
    private Map<String, Object> extInfo;
}
