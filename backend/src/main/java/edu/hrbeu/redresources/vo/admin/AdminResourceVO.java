package edu.hrbeu.redresources.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import edu.hrbeu.redresources.vo.portal.ResourceFileVO;
import edu.hrbeu.redresources.vo.portal.TagSimpleVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class AdminResourceVO {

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
    private String coverObjectKey;
    private Long viewCount;
    private Long downloadCount;
    private Boolean isRecommended;
    private String vectorStatus;
    private Integer status;
    private List<TagSimpleVO> tags;
    private List<Long> tagIds;
    private Map<String, Object> extInfo;
    private List<ResourceFileVO> files;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;
}
