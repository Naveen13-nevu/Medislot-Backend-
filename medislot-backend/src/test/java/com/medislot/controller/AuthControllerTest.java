package com.medislot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medislot.dto.request.RegisterRequest;
import com.medislot.entity.Role;
import com.medislot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;

    @Test
    void register_thenLogin_succeeds() throws Exception {
        userRepository.deleteAll();

        RegisterRequest request = new RegisterRequest();
        request.setFirstName("Test");
        request.setLastName("Patient");
        request.setEmail("test.patient@medislot.com");
        request.setPassword("Password123");
        request.setPhone("+1-202-555-0199");
        request.setRole(Role.PATIENT);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.email").value("test.patient@medislot.com"))
                .andExpect(jsonPath("$.user.password").doesNotExist());
    }

    @Test
    void register_withDuplicateEmail_returnsBadRequest() throws Exception {
        userRepository.deleteAll();

        RegisterRequest request = new RegisterRequest();
        request.setFirstName("Dup");
        request.setLastName("User");
        request.setEmail("dup@medislot.com");
        request.setPassword("Password123");
        request.setPhone("+1-202-555-0198");
        request.setRole(Role.PATIENT);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
