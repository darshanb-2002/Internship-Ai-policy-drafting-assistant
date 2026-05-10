package com.internship.tool.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.internship.tool.config.JwtAuthFilter;
import com.internship.tool.config.JwtUtil;
import com.internship.tool.config.TestSecurityConfig;
import com.internship.tool.entity.Policy;
import com.internship.tool.service.PolicyService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PolicyController.class)
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Policy Controller Tests")
class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyService policyService;

    // REQUIRED for JWT/security dependency
    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private Policy policy1;

    @BeforeEach
    void setUp() {

        objectMapper.findAndRegisterModules();

        policy1 = new Policy();
        policy1.setId(1L);
        policy1.setTitle("Test Policy");
        policy1.setDescription("Desc");
        policy1.setCategory("IT");
        policy1.setStatus("ACTIVE");
        policy1.setCreatedBy("admin");
        policy1.setCreatedAt(LocalDateTime.now());
        policy1.setUpdatedAt(LocalDateTime.now());
        policy1.setDeleted(false);
        policy1.setDueDate(LocalDateTime.now().plusDays(10));
    }

    // =========================
    // CREATE POLICY TEST
    // =========================

    @Test
    void testCreatePolicy() throws Exception {

        when(policyService.createPolicy(any(Policy.class)))
                .thenReturn(policy1);

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(policy1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Policy"));
    }

    // =========================
    // GET ALL POLICIES TEST
    // =========================

    @Test
    void testGetAllPolicies() throws Exception {

        when(policyService.getAllPolicies(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(org.springframework.data.domain.Page.empty());

        mockMvc.perform(get("/api/policies/all"))
                .andExpect(status().isOk());
    }

    // =========================
    // DELETE POLICY TEST
    // =========================

    @Test
    void testDeletePolicy() throws Exception {

        doNothing().when(policyService).deletePolicy(1L);

        mockMvc.perform(delete("/api/policies/1"))
                .andExpect(status().isOk());
    }
}