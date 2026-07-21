package com.shopsphere.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * Builds the S3 client. Credentials are resolved by the AWS default provider
 * chain — on EC2 that means the instance IAM role, so NO static keys live in
 * the app or its config.
 */
@Configuration
public class S3Config {

    @Bean
    public S3Client s3Client(AppProperties props) {
        return S3Client.builder()
                .region(Region.of(props.storage().s3().region()))
                .build();
    }
}
