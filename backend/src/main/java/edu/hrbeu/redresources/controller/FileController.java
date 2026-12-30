package edu.hrbeu.redresources.controller;

import cn.dev33.satoken.stp.StpUtil;
import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.entity.ResourceFile;
import edu.hrbeu.redresources.mapper.ResourceMapper;
import edu.hrbeu.redresources.service.AuditLogService;
import edu.hrbeu.redresources.service.FileAccessService;
import edu.hrbeu.redresources.service.MinioStorageService;
import edu.hrbeu.redresources.vo.file.FilePreviewVO;
import edu.hrbeu.redresources.vo.file.FileUploadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Tag(name = "文件上传、预览与下载")
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileAccessService fileAccessService;
    private final MinioStorageService minioStorageService;
    private final ResourceMapper resourceMapper;
    private final AuditLogService auditLogService;

    @Operation(summary = "文件上传（后台使用）")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<FileUploadVO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "bizType", defaultValue = "RESOURCE") String bizType) {
        return Result.ok(fileAccessService.upload(file, bizType));
    }

    @Operation(summary = "获取在线预览短时效地址")
    @GetMapping("/{fileId}/preview")
    public Result<FilePreviewVO> preview(@PathVariable Long fileId) {
        return Result.ok(fileAccessService.getPreview(fileId));
    }

    @Operation(summary = "文件下载（P1 阶段接入 PDFBox/Graphics2D 动态水印）")
    @GetMapping("/{fileId}/download")
    public void download(@PathVariable Long fileId, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        ResourceFile file = fileAccessService.requireDownloadableLocalFile(fileId);
        String downloadName = StringUtils.hasText(file.getOriginalName()) ? file.getOriginalName() : file.getTitle();
        String encodedName = URLEncoder.encode(downloadName, StandardCharsets.UTF_8).replace("+", "%20");

        resourceMapper.incrementDownloadCount(file.getResourceId());
        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.DOWNLOAD, file.getResourceId(), null,
                Map.of("fileId", file.getId(), "fileName", downloadName), IpUtil.getClientIp(request));

        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedName);
        if (file.getFileSize() != null && file.getFileSize() > 0) {
            response.setContentLengthLong(file.getFileSize());
        }
        try (InputStream is = minioStorageService.getObjectStream(file.getFilePath())) {
            StreamUtils.copy(is, response.getOutputStream());
            response.flushBuffer();
        }
    }

    @Operation(summary = "外链跳转埋点")
    @PostMapping("/{fileId}/jump")
    public Result<Map<String, String>> jump(@PathVariable Long fileId, HttpServletRequest request) {
        return Result.ok(fileAccessService.jumpExternal(fileId, IpUtil.getClientIp(request)));
    }
}
