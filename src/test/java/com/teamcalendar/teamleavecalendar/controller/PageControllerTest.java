package com.teamcalendar.teamleavecalendar.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void leaveListPageLoads() throws Exception {
        mockMvc.perform(get("/leaves"))
                .andExpect(status().isOk());
    }

    @Test
    void leaveListPageLoadsWithFilters() throws Exception {
        mockMvc.perform(get("/leaves")
                        .param("teamMemberId", "1")
                        .param("status", "APPROVED"))
                .andExpect(status().isOk());
    }

    @Test
    void onCallPageLoads() throws Exception {
        mockMvc.perform(get("/on-call"))
                .andExpect(status().isOk());
    }
}
