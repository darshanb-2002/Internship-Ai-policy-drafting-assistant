package com.internship.tool.service;

import com.internship.tool.entity.AuditLog;
import com.internship.tool.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public AuditLog save(AuditLog log) {

        try {
            System.out.println("🔥 SAVING TO DB...");
            System.out.println("Before Save Count: " + auditLogRepository.count());

            AuditLog saved = auditLogRepository.save(log);

            System.out.println("✅ Audit saved with ID: " + saved.getId());
            System.out.println("After Save Count: " + auditLogRepository.count());

            return saved;

        } catch (Exception e) {
            System.out.println("❌ Audit save failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}