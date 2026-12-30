package edu.hrbeu.redresources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resource_content")
public class ResourceContent {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long resourceId;
    private Long fileId;
    private String content;
    private Integer chunkIndex;
    private String embeddingVector;
    private String modelName;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
