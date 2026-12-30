package edu.hrbeu.redresources.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SsoExchangeRequest {

    @NotBlank(message = "SSO ticket 不能为空")
    private String ticket;

    private String redirectUri;
}
