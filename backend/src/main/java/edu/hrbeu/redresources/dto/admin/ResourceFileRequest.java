package edu.hrbeu.redresources.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResourceFileRequest {

    @NotBlank(message = "附件标题不能为空")
    private String title;

    private String originalName;

    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    private Long fileSize;

    private String filePath;

    /**
     * LOCAL / EXTERNAL，默认 LOCAL
     */
    private String linkType = "LOCAL";

    private String externalUrl;

    private Boolean isDownloadable = Boolean.TRUE;

    private Integer sortOrder = 0;
}
