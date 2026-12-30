package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotNull(message = "状态不能为空")
    private Integer status;
}
