package com.smartcity.management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry registry) {
        // Profile uploads
        String profilePath = new java.io.File("uploads/profiles/").getAbsolutePath();
        if (!profilePath.endsWith("/") && !profilePath.endsWith("\\")) profilePath += "/";
        registry.addResourceHandler("/api/admin/uploads/profiles/**")
                .addResourceLocations("file:///" + profilePath.replace("\\", "/"));

        // Complaint uploads
        String complaintPath = new java.io.File("uploads/complaints/").getAbsolutePath();
        if (!complaintPath.endsWith("/") && !complaintPath.endsWith("\\")) complaintPath += "/";
        registry.addResourceHandler("/api/admin/uploads/complaints/**")
                .addResourceLocations("file:///" + complaintPath.replace("\\", "/"));

        // Resolution proofs
        String proofPath = new java.io.File("uploads/proofs/").getAbsolutePath();
        if (!proofPath.endsWith("/") && !proofPath.endsWith("\\")) proofPath += "/";
        registry.addResourceHandler("/api/admin/uploads/proofs/**")
                .addResourceLocations("file:///" + proofPath.replace("\\", "/"));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
    }
}

