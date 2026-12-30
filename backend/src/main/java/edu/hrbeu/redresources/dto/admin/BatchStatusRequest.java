package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BatchStatusRequest {

    @NotEmpty(message = "资源 ID 列表不能为空")
    private List<Long> ids;

    @NotNull(message = "目标状态不能为空")
    private Integer status;
}
