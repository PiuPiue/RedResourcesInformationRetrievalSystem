package edu.hrbeu.redresources.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class SysLogVO {

    private Long id;
    private Long userId;
    private String userName;
    private String userNumber;
    private String actionType;
    private Long resourceId;
    private String keyword;
    private Map<String, Object> detail;
    private String ip;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;
}
