package edu.hrbeu.redresources.service;

import cn.dev33.satoken.stp.StpUtil;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.enums.LinkType;
import edu.hrbeu.redresources.common.enums.PreviewStatus;
import edu.hrbeu.redresources.common.enums.ResourceStatus;
import edu.hrbeu.redresources.common.enums.UserRole;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.entity.ResourceEntity;
import edu.hrbeu.redresources.entity.ResourceFile;
import edu.hrbeu.redresources.mapper.ResourceFileMapper;
import edu.hrbeu.redresources.mapper.ResourceMapper;
import edu.hrbeu.redresources.vo.file.FilePreviewVO;
import edu.hrbeu.redresources.vo.file.FileUploadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FileAccessService {

    private final ResourceFileMapper resourceFileMapper;
    private final ResourceMapper resourceMapper;
    private final MinioStorageService minioStorageService;
    private final AuditLogService auditLogService;

    public FileUploadVO upload(MultipartFile file, String bizType) {
        return minioStorageService.upload(file, bizType);
    }

    public FilePreviewVO getPreview(Long fileId) {
        ResourceFile file = requireAccessibleFile(fileId);
        if (LinkType.EXTERNAL.getCode().equalsIgnoreCase(file.getLinkType())) {
            return new FilePreviewVO(file.getId(), file.getFileType(), PreviewStatus.READY.getCode(),
                    file.getExternalUrl(), 0);
        }

        if (PreviewStatus.CONVERTING.getCode().equalsIgnoreCase(file.getPreviewStatus())) {
            return new FilePreviewVO(file.getId(), file.getFileType(), PreviewStatus.CONVERTING.getCode(),
                    null, 0);
        }
        if (PreviewStatus.FAILED.getCode().equalsIgnoreCase(file.getPreviewStatus())) {
            return new FilePreviewVO(file.getId(), file.getFileType(), PreviewStatus.FAILED.getCode(),
                    null, 0);
        }

        String targetObjectKey = StringUtils.hasText(file.getPreviewPath())
                ? file.getPreviewPath()
                : file.getFilePath();
        if (!StringUtils.hasText(targetObjectKey)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该附件未关联可预览的文件");
        }
        int expire = minioStorageService.getPresignExpireSeconds();
        String previewUrl = minioStorageService.getPresignedGetUrl(targetObjectKey, expire);
        String resolvedType = StringUtils.hasText(file.getPreviewPath()) ? "PDF" : file.getFileType();
        return new FilePreviewVO(file.getId(), resolvedType, PreviewStatus.READY.getCode(), previewUrl, expire);
    }

    public Map<String, String> jumpExternal(Long fileId, String ip) {
        ResourceFile file = requireAccessibleFile(fileId);
        if (!LinkType.EXTERNAL.getCode().equalsIgnoreCase(file.getLinkType())
                || !StringUtils.hasText(file.getExternalUrl())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该附件不是外部链接");
        }

        resourceMapper.incrementViewCount(file.getResourceId());
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        auditLogService.record(userId, ActionType.EXTERNAL_JUMP, file.getResourceId(), null,
                Map.of("fileId", file.getId(), "externalUrl", file.getExternalUrl()), ip);

        return Map.of("externalUrl", file.getExternalUrl());
    }

    public ResourceFile requireDownloadableLocalFile(Long fileId) {
        ResourceFile file = requireAccessibleFile(fileId);
        if (!LinkType.LOCAL.getCode().equalsIgnoreCase(file.getLinkType())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "外链资源不支持站内下载，请使用外部跳转");
        }
        if (!Boolean.TRUE.equals(file.getIsDownloadable())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "该文件禁止下载，仅支持在线预览");
        }
        if (!StringUtils.hasText(file.getFilePath())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "源文件路径缺失");
        }
        return file;
    }

    private ResourceFile requireAccessibleFile(Long fileId) {
        ResourceFile file = resourceFileMapper.selectById(fileId);
        if (file == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "附件不存在");
        }
        ResourceEntity resource = resourceMapper.selectById(file.getResourceId());
        if (resource == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "关联资源不存在");
        }
        boolean isAdmin = StpUtil.hasRole(UserRole.ADMIN.getCode())
                || StpUtil.hasRole(UserRole.SUPER_ADMIN.getCode());
        if (!isAdmin && !Objects.equals(resource.getStatus(), ResourceStatus.PUBLISHED.getCode())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "资源未发布，无法访问");
        }
        return file;
    }
}
