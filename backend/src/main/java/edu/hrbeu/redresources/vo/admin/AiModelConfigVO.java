package edu.hrbeu.redresources.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiModelConfigVO {

    private Long id;
    private String name;
    private String provider;
    private String modelType;
    private String modelName;
    private String baseUrl;
    private String apiKeyMasked;
    private Integer dimension;
    private Boolean isActive;
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;
}
