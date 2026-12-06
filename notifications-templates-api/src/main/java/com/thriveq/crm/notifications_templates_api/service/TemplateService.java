package com.thriveq.crm.notifications_templates_api.service;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import io.r2dbc.postgresql.codec.Json;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.thriveq.crm.notifications_templates_api.dto.CreateTemplateRequest;
import com.thriveq.crm.notifications_templates_api.dto.EmailTemplate;
import com.thriveq.crm.notifications_templates_api.dto.TemplateResponse;
import com.thriveq.crm.notifications_templates_api.model.Template;
import com.thriveq.crm.notifications_templates_api.model.TemplateVersion;
import com.thriveq.crm.notifications_templates_api.repository.TemplateRepository;
import com.thriveq.crm.notifications_templates_api.repository.TemplateVersionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Service 
@RequiredArgsConstructor 
@Slf4j 
public class TemplateService {

    private final TemplateRepository templateRepository;
    private final TemplateVersionRepository templateVersionRepository;
    private final JsonMapper jsonMapper;
    private final Validator validator;
    
    public Mono<Void> createTemplate(CreateTemplateRequest templateRequest) {
        Template template = new Template();

        template.setName(templateRequest.name());
        template.setCurrent_version(templateRequest.version());
        validateContent(templateRequest);
        return templateRepository.save(template)
            .flatMap(savedTemplated -> {
                TemplateVersion templateVersion = new TemplateVersion();

                templateVersion.setTemplateId(savedTemplated.getId());
                templateVersion.setVersion(savedTemplated.getCurrent_version());
                templateVersion.setChannel(Json.of(jsonMapper.writeValueAsString(templateRequest.channel())));
                templateVersion.setContent(Json.of(jsonMapper.writeValueAsString(templateRequest.content())));
                templateVersion.setVariables(templateRequest.variables());

                return templateVersionRepository.save(templateVersion).then();
            });
    }

    public void validateContent(CreateTemplateRequest templateRequest) {
        CreateTemplateRequest.Channel channel = templateRequest.channel();

        if (channel.email()){
            validate(templateRequest.content().get("email"), EmailTemplate.class);
        }
    }

    public void validate(Object content, Class<?> contentClass) {
        Object convertedContent;
        try {
            convertedContent = jsonMapper.convertValue(content, contentClass);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid content structure for the specified channel",
                e
            );
        }

        String violations = validator.validate(convertedContent).stream()
            .map(ConstraintViolation::getPropertyPath)
            .map(Object::toString)
            .sorted()
            .collect(Collectors.joining(", "));

        if (!violations.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Missing or invalid required content fields: " + violations
            );
        }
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
                    jsonMapper.readValue(template.getContent().asString(), Object.class),
                    template.getVariables(),
                    template.getVersion()
                );
            });
    }
}
