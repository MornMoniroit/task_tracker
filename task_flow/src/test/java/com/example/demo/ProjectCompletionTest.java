package com.example.demo;

import com.example.demo.model.enums.ProjectStatus;
import com.example.demo.model.enums.TaskLevel;
import com.example.demo.model.enums.TaskStatus;
import com.example.demo.model.request.AuthRequest;
import com.example.demo.model.request.ProjectRequest;
import com.example.demo.model.request.RegisterRequest;
import com.example.demo.model.request.TaskRequest;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ProjectCompletionTest {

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

    private String token;

    @BeforeEach
    void setup() throws Exception {
        userRepository.deleteAll();
        projectRepository.deleteAll();
        taskRepository.deleteAll();

        // register and login user once per test
        RegisterRequest register = new RegisterRequest("testuser","test@example.com", "secret");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk());

        AuthRequest login = new AuthRequest("testuser", "secret");
        MockHttpServletResponse loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        String body = loginResponse.getContentAsString();
        // extract token from JSON using Jackson
        com.fasterxml.jackson.databind.JsonNode loginJson = objectMapper.readTree(body);
        token = loginJson.get("payload").get("token").asText();
    }

    @Test
    void projectCompletion_shouldReflectTaskProgress() throws Exception {
        // create project
        ProjectRequest projectReq = new ProjectRequest("p1", "desc", LocalDate.now(), ProjectStatus.ACTIVE);
        MockHttpServletResponse projResp = mockMvc.perform(post("/api/projects/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projectReq)))
                .andExpect(status().isOk())
                .andReturn().getResponse();

        com.fasterxml.jackson.databind.JsonNode projectJson = objectMapper.readTree(projResp.getContentAsString());
        Long projectId = projectJson.get("payload").get("id").asLong();

        // first task IN_PROGRESS (50)
        TaskRequest t1 = new TaskRequest("t1", TaskLevel.LOW, projectId, TaskStatus.IN_PROGRESS);
        mockMvc.perform(post("/api/tasks/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(t1)))
                .andExpect(status().isOk());

        // second task DONE (100)
        TaskRequest t2 = new TaskRequest("t2", TaskLevel.MEDIUM, projectId, TaskStatus.DONE);
        mockMvc.perform(post("/api/tasks/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(t2)))
                .andExpect(status().isOk());

        // fetch project and verify completePercentage = (50 + 100) / 2 = 75
        MockHttpServletResponse getResp = mockMvc.perform(get("/api/projects/get/" + projectId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse();

        com.fasterxml.jackson.databind.JsonNode resultJson = objectMapper.readTree(getResp.getContentAsString());
        int percent = resultJson.get("payload").get("completePercentage").asInt();
        org.junit.jupiter.api.Assertions.assertEquals(75, percent);
    }
}