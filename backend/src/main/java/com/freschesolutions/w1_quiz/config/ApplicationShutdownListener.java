package com.freschesolutions.w1_quiz.config;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import com.freschesolutions.w1_quiz.tool.UserRequestContext;

import lombok.extern.slf4j.Slf4j;

/**
 * Listener that cleans up application resources when the Spring context is closed.
 * This ensures that resources like datasources are properly closed when the application shuts down.
 */
@Slf4j
@Component
public class ApplicationShutdownListener implements ApplicationListener<ContextClosedEvent> {

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        log.info("Application shutting down, cleaning up resources...");

        // Clear all datasources when the application shuts down
        UserRequestContext.clearDatasources();

        log.info("Resources cleanup completed");
    }
}
