package com.example.aiconcierge.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class PromptLoggingService {

    private final JdbcTemplate jdbcTemplate;

    public PromptLoggingService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void savePrompt(String prompt, long tenantId) {
        String sql = "INSERT INTO questions (prompt, tenant_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, prompt, tenantId);
    }
}
