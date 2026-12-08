package com.freschesolutions.w1_quiz.config;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.freschesolutions.w1_quiz.arrays.ArrayExecutionContext;
import com.freschesolutions.w1_quiz.tool.UserRequestContext;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestContextCleanupFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            // Process the request
            chain.doFilter(request, response);
        } finally {
            // The thread is reused, so a job name kept for a thread without a request context must not outlive the call
            UserRequestContext.clearJobName();
            // Clean up the request context
            if (UserRequestContext.isRequestContextAvailable()) {
                UserRequestContext.clearLibraries();
                UserRequestContext.clearUsername();
            }
            // Clean up any non-interactive (batch) Synon arrays obtained during this request —
            // see ArrayExecutionContext for why these are job/request-scoped rather than @SessionScope.
            ArrayExecutionContext.clear();
        }
    }
}
