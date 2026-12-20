package com.example.taskmanager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private long createTask(String json) throws Exception {
        String body = mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = mapper.readTree(body);
        return node.get("id").asLong();
    }

    @Test
    void fullCrudFlow() throws Exception {
        // CREATE
        long id = createTask("""
                {"title":"Prepare interview","description":"Spring + JPA","priority":"HIGH","dueDate":"2026-12-20"}""");

        // READ ONE
        mvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Prepare interview"))
                .andExpect(jsonPath("$.status").value("TODO"));

        // UPDATE
        mvc.perform(put("/api/tasks/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Prepare interview (updated)","status":"IN_PROGRESS","priority":"HIGH"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // PATCH status
        mvc.perform(patch("/api/tasks/" + id + "/status").param("value", "DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        // DELETE then 404
        mvc.perform(delete("/api/tasks/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void todoListExcludesDoneTasks() throws Exception {
        createTask("{\"title\":\"todo-one\"}");
        long done = createTask("{\"title\":\"finished\",\"status\":\"DONE\"}");

        mvc.perform(get("/api/tasks/todo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id==" + done + ")]", hasSize(0)));
    }

    @Test
    void validationRejectsBlankTitle() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.title").exists());
    }
}
