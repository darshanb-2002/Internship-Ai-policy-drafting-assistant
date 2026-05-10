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
            // 🔥 DEBUG START
            System.out.println("🔥 SAVING TO DB...");

            System.out.println("📝 Saving audit log -> entityType: "
                    + log.getEntityType()
                    + ", action: "
                    + log.getAction()
                    + ", user: "
                    + log.getChangedBy());

            // 🔥 COUNT BEFORE SAVE
            System.out.println("📊 Existing audit count: " + auditLogRepository.count());

            // SAVE TO DB
            AuditLog saved = auditLogRepository.save(log);

            // SUCCESS LOG
            System.out.println("✅ Audit saved with ID: " + saved.getId());

            // 🔥 COUNT AFTER SAVE
            System.out.println("📊 New audit count: " + auditLogRepository.count());

            return saved;

        } catch (Exception e) {

            System.out.println("❌ Audit save failed: " + e.getMessage());
            e.printStackTrace();

            throw e;
        }
    }
}