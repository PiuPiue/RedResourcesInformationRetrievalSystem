package edu.hrbeu.redresources.vo.portal;

import edu.hrbeu.redresources.entity.ResourceFile;
import lombok.Data;

@Data
public class ResourceFileVO {

    private Long id;
    private String title;
    private String originalName;
    private String fileType;
    private Long fileSize;
    private String filePath;
    private String previewStatus;
    private String linkType;
    private String externalUrl;
    private Boolean isDownloadable;
    private Integer sortOrder;

    public static ResourceFileVO from(ResourceFile file) {
        ResourceFileVO vo = new ResourceFileVO();
        vo.setId(file.getId());
        vo.setTitle(file.getTitle());
        vo.setOriginalName(file.getOriginalName());
        vo.setFileType(file.getFileType());
        vo.setFileSize(file.getFileSize());
        vo.setFilePath(file.getFilePath());
        vo.setPreviewStatus(file.getPreviewStatus());
        vo.setLinkType(file.getLinkType());
        vo.setExternalUrl(file.getExternalUrl());
        vo.setIsDownloadable(file.getIsDownloadable());
        vo.setSortOrder(file.getSortOrder());
        return vo;
    }
}
