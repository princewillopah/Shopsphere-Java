package com.shopsphere.storage;

import com.shopsphere.config.AppProperties;
import com.shopsphere.common.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

/**
 * Stores images in AWS S3 and returns their public URL. If a public base URL
 * (e.g. a CloudFront domain) is configured it is used to build the URL,
 * otherwise the standard S3 virtual-hosted URL is used.
 */
@Service
public class S3StorageService implements StorageService {

    private final S3Client s3;
    private final AppProperties.Storage.S3 config;
    private final String publicBaseUrl;

    public S3StorageService(S3Client s3, AppProperties props) {
        this.s3 = s3;
        this.config = props.storage().s3();
        this.publicBaseUrl = props.storage().s3().publicBaseUrl();
    }

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("No image file provided");
        }
        if (config.bucket() == null || config.bucket().isBlank()) {
            throw new IllegalStateException("S3_BUCKET is not configured");
        }

        String key = buildKey(file.getOriginalFilename());
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(config.bucket())
                    .key(key)
                    .contentType(file.getContentType())
                    .build();
            s3.putObject(request, RequestBody.fromBytes(file.getBytes()));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read uploaded file", e);
        }
        return buildUrl(key);
    }

    private String buildKey(String originalFilename) {
        String cleaned = StringUtils.cleanPath(
                originalFilename == null ? "image" : originalFilename)
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        String prefix = config.keyPrefix() == null ? "" : config.keyPrefix();
        return prefix + UUID.randomUUID() + "-" + cleaned;
    }

    private String buildUrl(String key) {
        if (publicBaseUrl != null && !publicBaseUrl.isBlank()) {
            return trimTrailingSlash(publicBaseUrl) + "/" + key;
        }
        return "https://" + config.bucket() + ".s3." + config.region() + ".amazonaws.com/" + key;
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
