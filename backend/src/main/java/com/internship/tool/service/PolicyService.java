package com.internship.tool.service;

import com.internship.tool.entity.Policy;
import com.internship.tool.repository.PolicyRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final EmailService emailService; // ✅ FIXED

    // ================= CONSTRUCTOR INJECTION =================
    public PolicyService(PolicyRepository policyRepository,
                         EmailService emailService) {
        this.policyRepository = policyRepository;
        this.emailService = emailService;
    }

    // ================= CREATE =================
    public Policy createPolicy(Policy policy) {

        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());

        return policyRepository.save(policy);
    }

    // ================= GET BY ID =================
    public Policy getPolicyById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with id: " + id));
    }

    // ================= LIST =================
    public List<Policy> getAllPoliciesList() {
        return policyRepository.findAll();
    }

    // ================= UPDATE =================
    public Policy updatePolicy(Long id, Policy updated) {

        Policy existing = getPolicyById(id);

        if (updated.getTitle() != null)
            existing.setTitle(updated.getTitle());

        if (updated.getDescription() != null)
            existing.setDescription(updated.getDescription());

        if (updated.getCategory() != null)
            existing.setCategory(updated.getCategory());

        if (updated.getStatus() != null)
            existing.setStatus(updated.getStatus());

        if (updated.getDueDate() != null)
            existing.setDueDate(updated.getDueDate());

        if (updated.getCreatedBy() != null)
            existing.setCreatedBy(updated.getCreatedBy());

        existing.setUpdatedAt(LocalDateTime.now());

        return policyRepository.save(existing);
    }

    // ================= STATUS UPDATE + EMAIL =================
    public Policy updateStatus(Long id, String status) {

        Policy policy = getPolicyById(id);

        policy.setStatus(status);
        policy.setUpdatedAt(LocalDateTime.now());

        Policy saved = policyRepository.save(policy);

        // ✅ EMAIL TRIGGER
        emailService.sendPolicyCreatedEmail(
                "user@test.com",   // replace with real user email later
                saved.getTitle()
        );

        return saved;
    }

    // ================= SOFT DELETE =================
    public void deletePolicy(Long id) {
        Policy policy = getPolicyById(id);
        policy.setDeleted(true);
        policyRepository.save(policy);
    }

    // ================= PAGINATION =================
    public Page<Policy> getAllPolicies(int page, int size, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return policyRepository.findByDeletedFalse(pageable);
    }

    // ================= SEARCH =================
    public List<Policy> searchPolicies(String q) {
        return policyRepository.searchPolicies(q);
    }

    // ================= FILTER =================
    public List<Policy> filterPolicies(String status, String category) {

        if (status != null && category != null) {
            return policyRepository.findByDeletedFalseAndStatusAndCategory(status, category);
        }

        if (status != null) {
            return policyRepository.findByDeletedFalseAndStatus(status);
        }

        if (category != null) {
            return policyRepository.findByDeletedFalseAndCategory(category);
        }

        return policyRepository.findByDeletedFalse();
    }

    // ================= DASHBOARD STATS =================
    public Map<String, Object> getDashboardStats() {

        Map<String, Object> stats = new HashMap<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(7);

        long totalPolicies = policyRepository.count();
        long overduePolicies = policyRepository.countOverdue(now);
        long upcomingPolicies = policyRepository.countUpcoming(now, end);

        stats.put("totalPolicies", totalPolicies);
        stats.put("overduePolicies", overduePolicies);
        stats.put("upcomingPolicies", upcomingPolicies);

        stats.put("complianceScore",
                totalPolicies == 0
                        ? 100
                        : Math.max(0, 100 - (overduePolicies * 10))
        );

        return stats;
    }

    // ================= OVERDUE =================
    public List<Policy> getOverduePolicies() {
        return policyRepository.findByDueDateBeforeAndDeletedFalse(LocalDateTime.now());
    }

    // ================= UPCOMING =================
    public List<Policy> getUpcomingPolicies() {
        return policyRepository.findByDueDateBetweenAndDeletedFalse(
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(7)
        );
    }

    // ================= OPTIMIZED =================
    public List<Policy> getOptimizedPolicies() {
        return policyRepository.findPoliciesWithLogs();
    }
}