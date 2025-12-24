package com.jobportal.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CvResponse {
    private Long id;
    private String cvName;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String summary;
    private String education;
    private String experience;
    private String skills;
    private String certifications;
    private String languages;
    private String fileName;
    private String originalFileName;
    private String fileType;
    private Long fileSize;
    private String filePath;
    private Boolean isUploadedCv;
    private Boolean isDefault;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long userId;
}