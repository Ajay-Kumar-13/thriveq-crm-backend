package com.thriveq.crm.notifications_templates_api.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.thriveq.crm.notifications_templates_api.model.TemplateVersion;

import reactor.core.publisher.Mono;

@Repository 
public interface TemplateVersionRepository extends R2dbcRepository<TemplateVersion, UUID>{
    @Query (""" 
        SELECT * FROM crm.notifications_template_versions 
        WHERE version = :version AND template_id = :templateId
        """)
    Mono<TemplateVersion> findTemplateByIdAndVersionId(UUID templateId, Integer version);
}