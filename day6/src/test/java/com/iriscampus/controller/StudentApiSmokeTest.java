package com.iriscampus.controller;
import org.junit.jupiter.api.Test;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;import org.springframework.boot.test.context.SpringBootTest;import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc class StudentApiSmokeTest {
 @Autowired MockMvc mvc;
 @Test void swaggerDocsEndpointIsAvailable() throws Exception {mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.openapi").exists());}
 @Test void studentListEndpointReturnsOk() throws Exception {mvc.perform(get("/api/students")).andExpect(status().isOk());}
}