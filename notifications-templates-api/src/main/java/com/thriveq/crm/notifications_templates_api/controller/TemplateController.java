package com.thriveq.crm.notifications_templates_api.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.thriveq.crm.notifications_templates_api.dto.CreateTemplateRequest;
import com.thriveq.crm.notifications_templates_api.dto.TemplateResponse;
import com.thriveq.crm.notifications_templates_api.service.TemplateService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController 
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor 
public class TemplateController {

    private final TemplateService templateService;
    
    @PostMapping()
    public Mono<Void> createTemplate(@RequestBody CreateTemplateRequest template) {
        return templateService.createTemplate(template);
    }

    @GetMapping("/{templateId}/{version}")
    public Mono<TemplateResponse> getTemplate(@PathVariable UUID templateId, @PathVariable Integer version){
        return templateService.getTemplateByIdAndVersionId(templateId, version);
    }
}
