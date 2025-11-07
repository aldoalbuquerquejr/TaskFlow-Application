package com.taskflow.security;

import com.taskflow.controller.AuthController;
import com.taskflow.model.User;
import com.taskflow.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecureSessionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String validJwt;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();
        User user = new User();
        user.setUsername("secureuser");
        user.setEmail("secure@example.com");
        user.setPassword(passwordEncoder.encode("securepassword"));
        userRepository.save(user);

        Map<String, String> loginRequest = Map.of("email", "secure@example.com", "password", "securepassword");
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
        validJwt = responseMap.get("token");
    }

    @Test
    void testAccessProtectedEndpointWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testAccessProtectedEndpointWithInvalidJwt() throws Exception {
        mockMvc.perform(get("/api/projects")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testAccessProtectedEndpointWithValidJwt() throws Exception {
        mockMvc.perform(get("/api/projects")
                        .header("Authorization", "Bearer " + validJwt))
                .andExpect(status().isOk());
    }
}
