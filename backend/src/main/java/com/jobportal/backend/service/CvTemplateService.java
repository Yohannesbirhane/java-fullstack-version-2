package com.jobportal.backend.service;

import com.jobportal.backend.dto.CvTemplateRequest;
import com.jobportal.backend.dto.CvTemplateResponse;
import com.jobportal.backend.entity.CvTemplate;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.repository.CvTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CvTemplateService {
    
    private final CvTemplateRepository cvTemplateRepository;
    private final UserService userService;
    
    @Transactional
    public CvTemplateResponse createTemplate(CvTemplateRequest request) {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isAdmin()) {
            throw new RuntimeException("Only admins can create CV templates");
        }
        
        CvTemplate template = CvTemplate.builder()
                .name(request.getName())
                .description(request.getDescription())
                .thumbnailUrl(request.getThumbnailUrl())
                .htmlContent(request.getHtmlContent())
                .cssContent(request.getCssContent())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .isPremium(request.getIsPremium() != null ? request.getIsPremium() : false)
                .category(request.getCategory())
                .fieldsConfig(request.getFieldsConfig())
                .createdBy(currentUser)
                .createdAt(LocalDateTime.now())
                .build();
        
        template = cvTemplateRepository.save(template);
        return mapTemplateToResponse(template);
    }
    
    @Transactional
    public CvTemplateResponse updateTemplate(Long templateId, CvTemplateRequest request) {
        CvTemplate template = cvTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        
        User currentUser = userService.getCurrentUser();
        if (!currentUser.isAdmin()) {
            throw new RuntimeException("Only admins can update CV templates");
        }
        
        if (request.getName() != null) template.setName(request.getName());
        if (request.getDescription() != null) template.setDescription(request.getDescription());
        if (request.getThumbnailUrl() != null) template.setThumbnailUrl(request.getThumbnailUrl());
        if (request.getHtmlContent() != null) template.setHtmlContent(request.getHtmlContent());
        if (request.getCssContent() != null) template.setCssContent(request.getCssContent());
        if (request.getIsActive() != null) template.setIsActive(request.getIsActive());
        if (request.getIsPremium() != null) template.setIsPremium(request.getIsPremium());
        if (request.getCategory() != null) template.setCategory(request.getCategory());
        if (request.getFieldsConfig() != null) template.setFieldsConfig(request.getFieldsConfig());
        
        template = cvTemplateRepository.save(template);
        return mapTemplateToResponse(template);
    }
    
    @Transactional
    public void deleteTemplate(Long templateId) {
        CvTemplate template = cvTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        
        User currentUser = userService.getCurrentUser();
        if (!currentUser.isAdmin()) {
            throw new RuntimeException("Only admins can delete CV templates");
        }
        
        cvTemplateRepository.delete(template);
    }
    
    @Transactional
    public void toggleTemplateStatus(Long templateId, Boolean isActive) {
        CvTemplate template = cvTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        
        User currentUser = userService.getCurrentUser();
        if (!currentUser.isAdmin()) {
            throw new RuntimeException("Only admins can update template status");
        }
        
        template.setIsActive(isActive);
        cvTemplateRepository.save(template);
    }
    
    public List<CvTemplateResponse> getAllTemplates() {
        return cvTemplateRepository.findAll().stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CvTemplateResponse> getActiveTemplates() {
        return cvTemplateRepository.findByIsActive(true).stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CvTemplateResponse> getTemplatesByCategory(String category) {
        return cvTemplateRepository.findByCategory(category).stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CvTemplateResponse> getFreeTemplates() {
        return cvTemplateRepository.findByIsActiveAndIsPremium(true, false).stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CvTemplateResponse> getPremiumTemplates() {
        return cvTemplateRepository.findByIsActiveAndIsPremium(true, true).stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CvTemplateResponse> searchTemplates(String keyword) {
        return cvTemplateRepository.searchTemplates(keyword).stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }
    
    public List<String> getAllCategories() {
        return cvTemplateRepository.findAllCategories();
    }
    
    public CvTemplateResponse getTemplateById(Long templateId) {
        CvTemplate template = cvTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        return mapTemplateToResponse(template);
    }
    
    private CvTemplateResponse mapTemplateToResponse(CvTemplate template) {
        CvTemplateResponse response = new CvTemplateResponse();
        response.setId(template.getId());
        response.setName(template.getName());
        response.setDescription(template.getDescription());
        response.setThumbnailUrl(template.getThumbnailUrl());
        response.setHtmlContent(template.getHtmlContent());
        response.setCssContent(template.getCssContent());
        response.setIsActive(template.getIsActive());
        response.setIsPremium(template.getIsPremium());
        response.setCategory(template.getCategory());
        response.setFieldsConfig(template.getFieldsConfig());
        response.setCreatedAt(template.getCreatedAt());
        response.setUpdatedAt(template.getUpdatedAt());
        
        if (template.getCreatedBy() != null) {
            response.setCreatedById(template.getCreatedBy().getId());
            response.setCreatedByName(template.getCreatedBy().getFullName());
        }
        
        return response;
    }
}