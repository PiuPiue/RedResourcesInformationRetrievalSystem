package edu.hrbeu.redresources.service;

import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.FileType;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.config.MinioProperties;
import edu.hrbeu.redresources.vo.file.FileUploadVO;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioStorageService {

    private static final DateTimeFormatter PATH_DATE = DateTimeFormatter.ofPattern("yyyy/MM");

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(properties.getBucket()).build()
            );
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(properties.getBucket()).build());
                log.info("已自动创建 MinIO Bucket: {}", properties.getBucket());
            }
        } catch (Exception e) {
            throw new IllegalStateException("检查或创建 MinIO Bucket 失败: " + e.getMessage(), e);
        }
    }

    public FileUploadVO upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "上传文件不能为空");
        }
        ensureBucketExists();

        String folder = "COVER".equalsIgnoreCase(bizType) ? "cover" : "resource";
        String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename().trim()
                : "unnamed";
        String ext = extractExtension(originalFilename);
        String objectKey = folder + "/" + LocalDate.now().format(PATH_DATE) + "/"
                + UUID.randomUUID().toString().replace("-", "")
                + (ext.isEmpty() ? "" : "." + ext);

        String contentType = StringUtils.hasText(file.getContentType())
                ? file.getContentType()
                : "application/octet-stream";

        try (InputStream is = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .stream(is, file.getSize(), -1)
                    .contentType(contentType)
                    .build());
        } catch (Exception e) {
            log.error("上传文件至 MinIO 失败: objectKey={}", objectKey, e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "文件上传失败: " + e.getMessage());
        }

        FileType detectedType = FileType.detectByFilename(originalFilename);
        String previewUrl = getPresignedGetUrl(objectKey, properties.getPresignExpireSeconds());
        return new FileUploadVO(objectKey, originalFilename, detectedType.getCode(), file.getSize(), previewUrl);
    }

    public String getPresignedGetUrl(String objectKey, int expireSeconds) {
        if (!StringUtils.hasText(objectKey)) {
            return null;
        }
        if (objectKey.startsWith("http://") || objectKey.startsWith("https://")) {
            return objectKey;
        }
        try {
            String url = minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .expiry(expireSeconds, TimeUnit.SECONDS)
                    .build());
            if (StringUtils.hasText(properties.getPublicEndpoint())
                    && !properties.getPublicEndpoint().equals(properties.getEndpoint())
                    && url.startsWith(properties.getEndpoint())) {
                return properties.getPublicEndpoint() + url.substring(properties.getEndpoint().length());
            }
            return url;
        } catch (Exception e) {
            log.warn("生成 MinIO 预签名 URL 失败: objectKey={}, err={}", objectKey, e.getMessage());
            return null;
        }
    }

    public String resolveAccessUrl(String objectKey) {
        return getPresignedGetUrl(objectKey, properties.getPresignExpireSeconds());
    }

    public InputStream getObjectStream(String objectKey) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
        } catch (Exception e) {
            throw new BusinessException(ResultCode.NOT_FOUND, "存储文件不存在或读取失败");
        }
    }

    public void removeObject(String objectKey) {
        if (!StringUtils.hasText(objectKey) || objectKey.startsWith("http://") || objectKey.startsWith("https://")) {
            return;
        }
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
        } catch (Exception e) {
            log.warn("删除 MinIO 对象失败: objectKey={}, err={}", objectKey, e.getMessage());
        }
    }

    public int getPresignExpireSeconds() {
        return properties.getPresignExpireSeconds();
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        String ext = filename.substring(idx + 1).toLowerCase(Locale.ROOT);
        return ext.replaceAll("[^a-z0-9]", "");
    }
}
