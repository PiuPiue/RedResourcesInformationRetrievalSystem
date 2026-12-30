package edu.hrbeu.redresources.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.minio")
public class MinioProperties {

    private String endpoint = "http://localhost:9000";
    private String publicEndpoint = "http://localhost:9000";
    private String accessKey = "admin";
    private String secretKey = "password123";
    private String bucket = "red-resources";
    private int presignExpireSeconds = 600;
}
