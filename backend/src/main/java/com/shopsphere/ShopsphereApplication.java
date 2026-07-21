package com.shopsphere;

import com.shopsphere.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class ShopsphereApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopsphereApplication.class, args);
    }
}
