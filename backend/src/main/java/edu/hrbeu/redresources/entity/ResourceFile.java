package edu.hrbeu.redresources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resource_file")
public class ResourceFile {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long resourceId;
    private String title;
    private String originalName;
    private String fileType;
    private Long fileSize;
    private String filePath;
    private String previewPath;
    private String previewStatus;
    private Integer sortOrder;
    private Boolean isDownloadable;
    private String linkType;
    private String externalUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
