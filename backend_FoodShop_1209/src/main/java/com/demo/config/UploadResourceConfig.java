package com.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/** 將 uploads/products 實體檔案提供成 /uploads/products/** 網址。 */
@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {
    private final String uploadDirectory;

    public UploadResourceConfig(@Value("${app.upload-dir:uploads/products}") String uploadDirectory) {
        this.uploadDirectory = uploadDirectory;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(uploadDirectory).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) location += "/";
        registry.addResourceHandler("/uploads/products/**").addResourceLocations(location);
    }
}
