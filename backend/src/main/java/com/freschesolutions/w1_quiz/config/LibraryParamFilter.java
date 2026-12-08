package com.freschesolutions.w1_quiz.config;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.freschesolutions.w1_quiz.tool.UserRequestContext;

@Component
public class LibraryParamFilter implements Filter {

    @Value("${application.library.http-param-name}")
    private String libraryHttpParamName;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String libraryParam = httpRequest.getParameter(libraryHttpParamName);
        if (libraryParam != null) {
            // We don't need to check the return value here since we're in a web request context
            // and setLibrary should always succeed
            UserRequestContext.setLibrary(libraryParam);
        }
        chain.doFilter(request, response);
    }
}
