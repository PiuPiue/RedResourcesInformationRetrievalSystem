package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ResourceCreateRequest {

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
    private Boolean isRecommended = Boolean.FALSE;
    private Integer status = 0;

    private List<Long> tagIds;
    private Map<String, Object> extInfo;

    @Valid
    private List<ResourceFileRequest> files;
}
