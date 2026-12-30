package edu.hrbeu.redresources.vo.portal;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class PortalResourceVO {

    private Long id;
    private String resourceCode;
    private String name;
    private String description;
    private String resourceTime;
    private Integer yearStart;
    private Integer yearEnd;
    private String resourceType;
    private List<String> fileTypes;
    private String coverUrl;
    private Long viewCount;
    private Long downloadCount;
    private Boolean isRecommended;
    private List<TagSimpleVO> tags;
    private Map<String, Object> extInfo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;
}
