package com.questlog.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.questlog.model.User;
import com.questlog.repository.UserRepository;
import com.questlog.security.CurrentUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs the real controllers, services and database (H2) together.
 * Uses the demo data from DataSeeder; each test is rolled back afterwards.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    void member_cannotCreateTask() throws Exception {
        mockMvc.perform(post("/api/tasks").with(as("amar@questlog.local")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Sneaky task", userId("amar@questlog.local"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void member_cannotListTeamMembers() throws Exception {
        mockMvc.perform(get("/api/users/members").with(as("amar@questlog.local")))
                .andExpect(status().isForbidden());
    }

    @Test
    void member_onlySeesOwnTasks_evenWhenAskingForSomeoneElses() throws Exception {
        Long omarId = userId("omar@questlog.local");

        mockMvc.perform(get("/api/tasks").param("assigneeId", omarId.toString()).with(as("amar@questlog.local")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[*].assigneeName", everyItem(is("Amar Sayed"))));
    }

    @Test
    void member_cannotChangeAnotherMembersTask() throws Exception {
        Long omarsTaskId = createTask("Omar's task", userId("omar@questlog.local"));

        mockMvc.perform(patch("/api/tasks/{id}/status", omarsTaskId).with(as("amar@questlog.local")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson("IN_PROGRESS")))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_canFilterTasksByStatus() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "DONE").with(as("yousef@questlog.local")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].status", everyItem(is("DONE"))));
    }

    @Test
    void createTask_withBlankTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/tasks").with(as("yousef@questlog.local")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("", userId("amar@questlog.local"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void skippingAStatus_returns400() throws Exception {
        Long taskId = createTask("Skip test", userId("amar@questlog.local"));

        mockMvc.perform(patch("/api/tasks/{id}/status", taskId).with(as("amar@questlog.local")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson("DONE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot move a task from TODO to DONE"));
    }

    @Test
    void fullFlow_adminAssigns_memberCompletes_adminSeesHistoryAndCounts() throws Exception {
        long doneBefore = summary().get("done").asLong();

        Long taskId = createTask("Write the test plan", userId("amar@questlog.local"));

        changeStatusAs("amar@questlog.local", taskId, "IN_PROGRESS");
        changeStatusAs("amar@questlog.local", taskId, "DONE");

        mockMvc.perform(get("/api/tasks/{id}/history", taskId).with(as("yousef@questlog.local")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].oldStatus").value("TODO"))
                .andExpect(jsonPath("$[0].newStatus").value("IN_PROGRESS"))
                .andExpect(jsonPath("$[1].newStatus").value("DONE"))
                .andExpect(jsonPath("$[1].changedByName").value("Amar Sayed"));

        assertThat(summary().get("done").asLong()).isEqualTo(doneBefore + 1);
    }

    @Test
    void deleteTask_removesTaskAndItsHistory() throws Exception {
        Long taskId = createTask("To be deleted", userId("omar@questlog.local"));
        changeStatusAs("omar@questlog.local", taskId, "IN_PROGRESS");

        mockMvc.perform(delete("/api/tasks/{id}", taskId).with(as("yousef@questlog.local")).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/{id}", taskId).with(as("yousef@questlog.local")))
                .andExpect(status().isNotFound());
    }

    // --- helpers -----------------------------------------------------------

    private RequestPostProcessor as(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return user(CurrentUser.from(user));
    }

    private Long userId(String email) {
        return userRepository.findByEmail(email).orElseThrow().getId();
    }

    private Long createTask(String title, Long assigneeId) throws Exception {
        String body = mockMvc.perform(post("/api/tasks").with(as("yousef@questlog.local")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson(title, assigneeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("TODO"))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private void changeStatusAs(String email, Long taskId, String newStatus) throws Exception {
        mockMvc.perform(patch("/api/tasks/{id}/status", taskId).with(as(email)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson(newStatus)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(newStatus));
    }

    private JsonNode summary() throws Exception {
        String body = mockMvc.perform(get("/api/tasks/summary").with(as("yousef@questlog.local")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    private static String taskJson(String title, Long assigneeId) {
        return """
                {"title": "%s", "description": "Created by a test", "dueDate": "%s", "assigneeId": %d}
                """.formatted(title, LocalDate.now().plusDays(3), assigneeId);
    }

    private static String statusJson(String status) {
        return """
                {"status": "%s"}
                """.formatted(status);
    }
}
