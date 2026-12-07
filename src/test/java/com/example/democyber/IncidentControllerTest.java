package com.example.democyber;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void addsListsAndClosesAnIncident() throws Exception {
        mvc.perform(post("/api/incidents").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Phishing\",\"severity\":\"HIGH\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.closed").value(false));

        mvc.perform(get("/api/incidents"))
                .andExpect(jsonPath("$[0].title").value("Phishing"));

        mvc.perform(patch("/api/incidents/1/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closed").value(true));
    }

    @Test
    void rejectsAnEmptyTitle() throws Exception {
        mvc.perform(post("/api/incidents").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \",\"severity\":\"LOW\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForAnUnknownIncident() throws Exception {
        mvc.perform(patch("/api/incidents/999/close"))
                .andExpect(status().isNotFound());
    }
}
