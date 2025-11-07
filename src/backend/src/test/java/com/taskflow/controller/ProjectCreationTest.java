package com.taskflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.model.Project;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
public class ProjectCreationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String userToken;
    private User testUser;

    @BeforeEach
    void setUp() throws Exception {
        projectRepository.deleteAll();
        userRepository.deleteAll();

        // Register a user
        testUser = new User();
        testUser.setUsername("projectuser");
        testUser.setEmail("project@example.com");
        testUser.setPassword("projectpassword");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isCreated());

        // Login to get JWT
        Map<String, String> loginRequest = Map.of("email", "project@example.com", "password", "projectpassword");
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
        userToken = responseMap.get("token");

        // Retrieve the actual user from the database after registration
        testUser = userRepository.findByEmail("project@example.com").orElseThrow();
    }

    @Test
    void testCreateProjectSuccess() throws Exception {
        Project newProject = new Project();
        newProject.setName("My New Project");
        newProject.setDescription("Description for my new project");

        mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("My New Project"))
                .andExpect(jsonPath("$.description").value("Description for my new project"))
                .andExpect(jsonPath("$.owner.id").value(testUser.getId()));

        // Verify project is saved in the database and associated with the user
        Project createdProject = projectRepository.findByName("My New Project").orElse(null);
        assertNotNull(createdProject);
        assertEquals(testUser.getId(), createdProject.getOwner().getId());
    }

    @Test
    void testCreateProjectUnauthorized() throws Exception {
        Project newProject = new Project();
        newProject.setName("Unauthorized Project");
        newProject.setDescription("Should not be created");

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isUnauthorized());
    }
}
