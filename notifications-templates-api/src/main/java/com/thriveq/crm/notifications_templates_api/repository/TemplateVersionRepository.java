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
        SELECT current_version FROM crm.notification_templates nt
        JOIN crm.notifications_template_versions ntv ON ntv.template_id = nt.id
        WHERE nt.version = :version
        """)
    Mono<TemplateVersion> findTemplateByIdAndVersionId(UUID templateId, Integer version);
}