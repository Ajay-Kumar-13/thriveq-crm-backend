package com.thriveq.crm.notifications_templates_api.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.thriveq.crm.notifications_templates_api.model.Template;

@Repository 
public interface TemplateRepository extends R2dbcRepository<Template, UUID>{
    
}
