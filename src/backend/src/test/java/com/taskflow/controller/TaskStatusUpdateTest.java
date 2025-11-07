package com.taskflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@AutoConfigureMockMvc
public class TaskStatusUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String userToken;
    private User testUser;
    private Project testProject;
    private Task initialTask;

    @BeforeEach
    void setUp() throws Exception {
        taskRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        // Register a user
        testUser = new User();
        testUser.setUsername("statusupdater");
        testUser.setEmail("statusupdater@example.com");
        testUser.setPassword("updaterpassword");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isCreated());

        // Login to get JWT
        Map<String, String> loginRequest = Map.of("email", "statusupdater@example.com", "password", "updaterpassword");
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
        userToken = responseMap.get("token");

        // Retrieve the actual user from the database
        testUser = userRepository.findByEmail("statusupdater@example.com").orElseThrow();

        // Create a project
        Project newProject = new Project();
        newProject.setName("Status Update Project");
        newProject.setDescription("Project for status updates");
        newProject.setOwner(testUser);
        testProject = projectRepository.save(newProject);

        // Create an initial task
        initialTask = new Task();
        initialTask.setTitle("Task to Update Status");
        initialTask.setDescription("Initial status is To Do");
        initialTask.setStatus("To Do");
        initialTask.setProject(testProject);
        initialTask = taskRepository.save(initialTask);
    }

    @Test
    void testUpdateTaskStatusSuccess() throws Exception {
        initialTask.setStatus("In Progress");

        mockMvc.perform(put("/api/tasks/{taskId}", initialTask.getId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("In Progress"));

        // Verify status is updated in the database
        Task updatedTask = taskRepository.findById(initialTask.getId()).orElse(null);
        assertNotNull(updatedTask);
        assertEquals("In Progress", updatedTask.getStatus());
    }

    @Test
    void testUpdateTaskStatusToDone() throws Exception {
        initialTask.setStatus("Done");

        mockMvc.perform(put("/api/tasks/{taskId}", initialTask.getId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Done"));
    }

    @Test
    void testUpdateTaskStatusUnauthorized() throws Exception {
        initialTask.setStatus("In Progress");

        mockMvc.perform(put("/api/tasks/{taskId}", initialTask.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialTask)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUpdateNonExistentTask() throws Exception {
        initialTask.setId(999L); // Non-existent task ID
        initialTask.setStatus("Done");

        mockMvc.perform(put("/api/tasks/{taskId}", initialTask.getId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialTask)))
                .andExpect(status().isNotFound());
    }
}
