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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
public class TaskCreationTest {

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

    @BeforeEach
    void setUp() throws Exception {
        taskRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        // Register a user
        testUser = new User();
        testUser.setUsername("taskcreator");
        testUser.setEmail("taskcreator@example.com");
        testUser.setPassword("taskpassword");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isCreated());

        // Login to get JWT
        Map<String, String> loginRequest = Map.of("email", "taskcreator@example.com", "password", "taskpassword");
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
        userToken = responseMap.get("token");

        // Retrieve the actual user from the database after registration
        testUser = userRepository.findByEmail("taskcreator@example.com").orElseThrow();

        // Create a project for the user
        Project newProject = new Project();
        newProject.setName("Task Project");
        newProject.setDescription("Project for tasks");
        newProject.setOwner(testUser);
        testProject = projectRepository.save(newProject);
    }

    @Test
    void testCreateTaskSuccess() throws Exception {
        Task newTask = new Task();
        newTask.setTitle("My First Task");
        newTask.setDescription("Description for my first task");
        newTask.setProject(testProject);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("My First Task"))
                .andExpect(jsonPath("$.description").value("Description for my first task"))
                .andExpect(jsonPath("$.status").value("To Do"))
                .andExpect(jsonPath("$.project.id").value(testProject.getId()));

        // Verify task is saved in the database with default status
        Task createdTask = taskRepository.findByTitle("My First Task").orElse(null);
        assertNotNull(createdTask);
        assertEquals("To Do", createdTask.getStatus());
        assertEquals(testProject.getId(), createdTask.getProject().getId());
    }

    @Test
    void testCreateTaskWithProvidedStatus() throws Exception {
        Task newTask = new Task();
        newTask.setTitle("Task with Custom Status");
        newTask.setDescription("This task has a custom status");
        newTask.setStatus("In Progress");
        newTask.setProject(testProject);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("In Progress"));
    }

    @Test
    void testCreateTaskProjectNotFound() throws Exception {
        Task newTask = new Task();
        newTask.setTitle("Task for Nonexistent Project");
        newTask.setDescription("Should fail");
        Project nonexistentProject = new Project();
        nonexistentProject.setId(999L); // Non-existent project ID
        newTask.setProject(nonexistentProject);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isInternalServerError()); // RuntimeException will result in 500
    }

    @Test
    void testCreateTaskUnauthorized() throws Exception {
        Task newTask = new Task();
        newTask.setTitle("Unauthorized Task");
        newTask.setDescription("Should not be created");
        newTask.setProject(testProject);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isUnauthorized());
    }
}
