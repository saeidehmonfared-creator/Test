package com.freschesolutions.w1_quiz.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.context.request.RequestContextListener;
import org.springframework.web.filter.RequestContextFilter;

/**
 * Web configuration for the application.
 * This configuration adds both a RequestContextListener and a RequestContextFilter to ensure
 * that the request context is properly propagated throughout the application.
 */
@Configuration
public class WebConfig {

    /**
     * Creates a RequestContextListener bean.
     * This listener makes the request context available to all threads involved in request processing.
     *
     * @return a new RequestContextListener
     */
    @Bean
    public RequestContextListener requestContextListener() {
        return new RequestContextListener();
    }

    /**
     * Creates a RequestContextFilter bean.
     * This filter ensures that the request context is available to all threads,
     * even those that might not be covered by the RequestContextListener.
     *
     * @return a FilterRegistrationBean for the RequestContextFilter
     */
    @Bean
    public FilterRegistrationBean<RequestContextFilter> requestContextFilter() {
        FilterRegistrationBean<RequestContextFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestContextFilter());
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
