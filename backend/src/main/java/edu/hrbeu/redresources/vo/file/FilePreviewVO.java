package edu.hrbeu.redresources.vo.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilePreviewVO {

    private Long fileId;
    private String fileType;
    private String previewStatus;
    private String previewUrl;
    private int expireSeconds;
}
