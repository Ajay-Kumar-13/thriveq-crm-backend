package com.thriveq.crm.notifications_templates_api.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.thriveq.crm.notifications_templates_api.dto.CreateTemplateRequest;
import com.thriveq.crm.notifications_templates_api.dto.TemplateResponse;
import com.thriveq.crm.notifications_templates_api.model.Template;
import com.thriveq.crm.notifications_templates_api.model.TemplateVersion;
import com.thriveq.crm.notifications_templates_api.repository.TemplateRepository;
import com.thriveq.crm.notifications_templates_api.repository.TemplateVersionRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class TemplateService {

    private final TemplateRepository templateRepository;
    private final TemplateVersionRepository templateVersionRepository;
    
    public Mono<Void> createTemplate(CreateTemplateRequest templateRequest) {
        Template template = new Template();

        template.setName(templateRequest.name());
        template.setCurrent_version(templateRequest.version());

        return templateRepository.save(template)
            .flatMap(savedTemplated -> {
                TemplateVersion templateVersion = new TemplateVersion();

                templateVersion.setTemplateId(savedTemplated.getId());
                templateVersion.setVersion(savedTemplated.getCurrent_version());
                templateVersion.setChannel(templateRequest.channel());
                templateVersion.setContent(templateRequest.content());

                return templateVersionRepository.save(templateVersion).then();
            });
    }

    public Mono<TemplateResponse> getTemplateByIdAndVersionId(UUID templateId, Integer version) {

        return templateRepository.findById(templateId)
            .flatMap(template -> {
                return templateVersionRepository.findTemplateByIdAndVersionId(templateId, version)
                        .map(templateVersion -> Mono.just(new TemplateResponse(template.getId(), template.getName(), templateVersion.getChannel(), templateVersion.getContent(), templateVersion.getVersion())));
            });
    }
}
