package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RecommendUpdateRequest {

    @NotNull(message = "isRecommended 不能为空")
    private Boolean isRecommended;
}
