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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
public class TaskAssignmentTest {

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

    private String creatorToken;
    private User creatorUser;
    private User assigneeUser;
    private Project testProject;

    @BeforeEach
    void setUp() throws Exception {
        taskRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        // Register creator user
        creatorUser = new User();
        creatorUser.setUsername("taskcreatorassign");
        creatorUser.setEmail("taskcreatorassign@example.com");
        creatorUser.setPassword("creatorpassword");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creatorUser)))
                .andExpect(status().isCreated());

        // Login creator to get JWT
        Map<String, String> loginRequest = Map.of("email", "taskcreatorassign@example.com", "password", "creatorpassword");
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
        creatorToken = responseMap.get("token");

        // Retrieve the actual creator user from the database
        creatorUser = userRepository.findByEmail("taskcreatorassign@example.com").orElseThrow();

        // Register assignee user
        assigneeUser = new User();
        assigneeUser.setUsername("taskassignee");
        assigneeUser.setEmail("taskassignee@example.com");
        assigneeUser.setPassword("assigneepassword");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assigneeUser)))
                .andExpect(status().isCreated());

        // Retrieve the actual assignee user from the database
        assigneeUser = userRepository.findByEmail("taskassignee@example.com").orElseThrow();

        // Create a project for the creator user
        Project newProject = new Project();
        newProject.setName("Assignment Project");
        newProject.setDescription("Project for task assignments");
        newProject.setOwner(creatorUser);
        testProject = projectRepository.save(newProject);
    }

    @Test
    void testCreateTaskWithAssigneeSuccess() throws Exception {
        Task newTask = new Task();
        newTask.setTitle("Task with Assignee");
        newTask.setDescription("This task is assigned");
        newTask.setProject(testProject);
        newTask.setAssignee(assigneeUser);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + creatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Task with Assignee"))
                .andExpect(jsonPath("$.assignee.id").value(assigneeUser.getId()));

        // Verify task is saved in the database with assignee
        Task createdTask = taskRepository.findByTitle("Task with Assignee").orElse(null);
        assertNotNull(createdTask);
        assertEquals(assigneeUser.getId(), createdTask.getAssignee().getId());
    }

    @Test
    void testUpdateTaskAssigneeSuccess() throws Exception {
        // Create a task without an assignee first
        Task initialTask = new Task();
        initialTask.setTitle("Task to be Assigned");
        initialTask.setDescription("Initially unassigned");
        initialTask.setProject(testProject);
        initialTask.setStatus("To Do");
        initialTask = taskRepository.save(initialTask);

        // Update the task with an assignee
        initialTask.setAssignee(assigneeUser);

        mockMvc.perform(put("/api/tasks/{taskId}", initialTask.getId())
                        .header("Authorization", "Bearer " + creatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee.id").value(assigneeUser.getId()));

        // Verify task is updated in the database with assignee
        Task updatedTask = taskRepository.findById(initialTask.getId()).orElse(null);
        assertNotNull(updatedTask);
        assertEquals(assigneeUser.getId(), updatedTask.getAssignee().getId());
    }
}
