package edu.hrbeu.redresources.vo.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadVO {

    private String filePath;
    private String fileName;
    private String fileType;
    private long fileSize;
    private String url;
}
