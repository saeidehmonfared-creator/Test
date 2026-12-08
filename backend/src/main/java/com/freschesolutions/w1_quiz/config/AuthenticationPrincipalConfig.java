package com.freschesolutions.w1_quiz.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration for @AuthenticationPrincipal annotation support.
 * This configuration ensures that when @AuthenticationPrincipal String username is used,
 * it properly extracts the username from the authenticated principal.
 */
@Configuration
public class AuthenticationPrincipalConfig implements WebMvcConfigurer {

    /**
     * Configure the argument resolver for @AuthenticationPrincipal annotation.
     * This allows direct injection of the username string in controller methods.
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new AuthenticationPrincipalArgumentResolver());
    }

    /**
     * Custom authentication principal expression handler.
     * This bean ensures that @AuthenticationPrincipal properly extracts
     * the username when used with String type in controller methods.
     *
     * The Spring Security authentication process (via IbmiAuthenticationProvider)
     * already sets the username as the principal name, so @AuthenticationPrincipal String
     * will automatically extract it.
     */
    @Bean
    public AuthenticationPrincipalArgumentResolver authenticationPrincipalArgumentResolver() {
        return new AuthenticationPrincipalArgumentResolver();
    }
}
