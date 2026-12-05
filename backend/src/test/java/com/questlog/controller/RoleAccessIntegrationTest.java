package com.questlog.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Logged in is not enough: every API endpoint (except login) needs the ADMIN or MEMBER role. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoleAccessIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void userWithoutAdminOrMemberRole_isForbiddenEverywhere() throws Exception {
        String taskJson = """
                {"title": "Test", "description": null, "dueDate": "%s", "assigneeId": 2}
                """.formatted(LocalDate.now().plusDays(1));

        List<MockHttpServletRequestBuilder> requests = List.of(
                get("/api/auth/me"),
                get("/api/users/members"),
                get("/api/tasks"),
                get("/api/tasks/summary"),
                get("/api/tasks/1"),
                get("/api/tasks/1/history"),
                post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(taskJson),
                put("/api/tasks/1").contentType(MediaType.APPLICATION_JSON).content(taskJson),
                patch("/api/tasks/1/status").contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"IN_PROGRESS\"}"),
                delete("/api/tasks/1"));

        for (MockHttpServletRequestBuilder request : requests) {
            mockMvc.perform(request.with(user("guest").roles("GUEST")).with(csrf()))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403));
        }
    }
}
