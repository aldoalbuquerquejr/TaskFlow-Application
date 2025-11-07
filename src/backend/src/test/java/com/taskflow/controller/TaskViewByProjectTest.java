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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@AutoConfigureMockMvc
public class TaskViewByProjectTest {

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
    private Project testProject1;
    private Project testProject2;

    @BeforeEach
    void setUp() throws Exception {
        taskRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        // Register a user
        testUser = new User();
        testUser.setUsername("taskviewer");
        testUser.setEmail("taskviewer@example.com");
        testUser.setPassword("viewerpassword");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isCreated());

        // Login to get JWT
        Map<String, String> loginRequest = Map.of("email", "taskviewer@example.com", "password", "viewerpassword");
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
        userToken = responseMap.get("token");

        // Retrieve the actual user from the database
        testUser = userRepository.findByEmail("taskviewer@example.com").orElseThrow();

        // Create projects
        Project project1 = new Project();
        project1.setName("Project One");
        project1.setDescription("First project for tasks");
        project1.setOwner(testUser);
        testProject1 = projectRepository.save(project1);

        Project project2 = new Project();
        project2.setName("Project Two");
        project2.setDescription("Second project for tasks");
        project2.setOwner(testUser);
        testProject2 = projectRepository.save(project2);

        // Create tasks for Project One
        Task task1 = new Task();
        task1.setTitle("Task 1 for Project One");
        task1.setDescription("Desc 1");
        task1.setStatus("To Do");
        task1.setProject(testProject1);
        taskRepository.save(task1);

        Task task2 = new Task();
        task2.setTitle("Task 2 for Project One");
        task2.setDescription("Desc 2");
        task2.setStatus("In Progress");
        task2.setProject(testProject1);
        taskRepository.save(task2);

        // Create a task for Project Two
        Task task3 = new Task();
        task3.setTitle("Task 1 for Project Two");
        task3.setDescription("Desc 3");
        task3.setStatus("Done");
        task3.setProject(testProject2);
        taskRepository.save(task3);
    }

    @Test
    void testGetTasksByProjectSuccess() throws Exception {
        mockMvc.perform(get("/api/projects/{projectId}/tasks", testProject1.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Task 1 for Project One"))
                .andExpect(jsonPath("$[1].title").value("Task 2 for Project One"));
    }

    @Test
    void testGetTasksByProjectUnauthorized() throws Exception {
        mockMvc.perform(get("/api/projects/{projectId}/tasks", testProject1.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetTasksForNonExistentProject() throws Exception {
        mockMvc.perform(get("/api/projects/{projectId}/tasks", 999L)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
