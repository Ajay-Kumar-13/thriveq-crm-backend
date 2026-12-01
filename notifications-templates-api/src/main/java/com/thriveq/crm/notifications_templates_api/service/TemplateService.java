package com.thriveq.crm.notifications_templates_api.service;

import java.util.UUID;

import io.r2dbc.postgresql.codec.Json;
import org.springframework.stereotype.Service;

import com.thriveq.crm.notifications_templates_api.dto.CreateTemplateRequest;
import com.thriveq.crm.notifications_templates_api.dto.TemplateResponse;
import com.thriveq.crm.notifications_templates_api.model.Template;
import com.thriveq.crm.notifications_templates_api.model.TemplateVersion;
import com.thriveq.crm.notifications_templates_api.repository.TemplateRepository;
import com.thriveq.crm.notifications_templates_api.repository.TemplateVersionRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Service 
@RequiredArgsConstructor 
public class TemplateService {

    private final TemplateRepository templateRepository;
    private final TemplateVersionRepository templateVersionRepository;
    private final JsonMapper jsonMapper;
    
    public Mono<Void> createTemplate(CreateTemplateRequest templateRequest) {
        Template template = new Template();

        template.setName(templateRequest.name());
        template.setCurrent_version(templateRequest.version());

        return templateRepository.save(template)
            .flatMap(savedTemplated -> {
                TemplateVersion templateVersion = new TemplateVersion();

                templateVersion.setTemplateId(savedTemplated.getId());
                templateVersion.setVersion(savedTemplated.getCurrent_version());
                templateVersion.setChannel(Json.of(jsonMapper.writeValueAsString(templateRequest.channel())));
                templateVersion.setContent(templateRequest.content());

                return templateVersionRepository.save(templateVersion).then();
            });
    }

    public Mono<TemplateResponse> getTemplateByIdAndVersionId(UUID templateId, Integer version) {

        return templateVersionRepository.findTemplateByIdAndVersionId(templateId, version)
            .map(template -> {
                TemplateResponse.Channel channel = jsonMapper.readValue(
                    template.getChannel().asString(),
                    TemplateResponse.Channel.class
                );
                return new TemplateResponse(
                    template.getTemplateId(),
                    "",
                    channel,
                    template.getContent(),
                    template.getVersion()
                );
            });
    }
}
