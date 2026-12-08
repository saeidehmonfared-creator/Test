package com.freschesolutions.w1_quiz.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for authentication validation.
 * This controller provides an endpoint to validate user credentials.
 */
@RestController
@RequestMapping("/api/v1")
public class AuthenticationController {

    /**
     * Endpoint to validate user authentication.
     * This endpoint doesn't require any request parameters or body.
     * It will return a success response if the user is properly authenticated,
     * otherwise Spring Security will handle the unauthorized response.
     *
     * @return ResponseEntity containing authentication status
     */
    @GetMapping("/authenticate")
    public ResponseEntity<?> validateAuthentication() {
        // If this endpoint is reached, it means the user is already authenticated
        // because Spring Security has already processed the authentication
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("authenticated", true);
        response.put("message", "User is authenticated");

        return ResponseEntity.ok(response);
    }
}
