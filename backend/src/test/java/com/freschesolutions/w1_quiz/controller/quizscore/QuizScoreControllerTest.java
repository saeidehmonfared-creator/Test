package com.freschesolutions.w1_quiz.controller.quizscore;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;

import com.freschesolutions.w1_quiz.service.quizscore.QuizScoreService;

/**
 * HTTP-behavior tests for QuizScoreController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(QuizScoreController.class)
@AutoConfigureMockMvc(addFilters = false)
class QuizScoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuizScoreService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("GET /scores -> 200 and forwards to listScores")
    void listScores_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/quizscore/scores"))
                .andExpect(status().is(200));

        Mockito.verify(service).listScores(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /scores with 'page' below its minimum (0) -> 400")
    void listScores_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/quizscore/scores").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listScores(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /scores with 'size' below its minimum (1) -> 400")
    void listScores_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/quizscore/scores").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listScores(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /scores with 'scoreUser' longer than 10 -> 400")
    void listScores_scoreUserTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("scoreUser", "x".repeat(10 + 1));

        mockMvc.perform(get("/api/v1/quizscore/scores").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listScores(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /scores -> 5xx when the service throws")
    void listScores_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listScores(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/quizscore/scores"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("POST /quiz-rounds/actions/start -> 200 and forwards to startQuizRound")
    void startQuizRound_happyPath() throws Exception {
        mockMvc.perform(post("/api/v1/quizscore/quiz-rounds/actions/start"))
                .andExpect(status().is(200));

        Mockito.verify(service).startQuizRound();
    }

    @Test
    @DisplayName("POST /quiz-rounds/actions/start -> 5xx when the service throws")
    void startQuizRound_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.startQuizRound())
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(post("/api/v1/quizscore/quiz-rounds/actions/start"))
                .andExpect(status().is5xxServerError());
    }
}
