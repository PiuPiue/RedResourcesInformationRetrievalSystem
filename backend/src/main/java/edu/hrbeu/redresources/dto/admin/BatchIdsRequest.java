package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchIdsRequest {

    @NotEmpty(message = "ID 列表不能为空")
    private List<Long> ids;
}
