package edu.hrbeu.redresources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import edu.hrbeu.redresources.config.PgJsonbTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName(value = "resource", autoResultMap = true)
public class ResourceEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String resourceCode;
    private String name;
    private String description;
    private String resourceTime;
    private Integer yearStart;
    private Integer yearEnd;
    private String resourceType;
    private String coverUrl;
    private Long viewCount;
    private Long downloadCount;
    private Boolean isRecommended;

    @TableField(typeHandler = PgJsonbTypeHandler.class)
    private Map<String, Object> extInfo;

    private String vectorStatus;
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private Long createBy;
    private Long updateBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
