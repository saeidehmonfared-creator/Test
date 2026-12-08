/// <reference types="cypress" />

import { SELECTORS, URLS } from '../support/constants';

describe('Authentication', () => {
  describe('Unauthenticated Access', () => {
    it('should redirect to login page when accessing protected routes', () => {
      // Try to access the menu page directly without authentication
      cy.visit(URLS.menu);

      // Should be redirected to login page (client-side redirect)
      cy.url().should('include', URLS.login);

      // Verify login form is visible
      cy.get(SELECTORS.login.usernameInput).should('be.visible');
      cy.get(SELECTORS.login.passwordInput).should('be.visible');
    });
  });

  describe('Login Flow', () => {
    it('should allow login with valid credentials', () => {
      // Intercept the authentication API call with a successful response
      cy.intercept('GET', '**/api/v1/authenticate', {
        statusCode: 200,
        body: { authenticated: true }
      }).as('authenticateRequest');

      // Login using the custom command
      cy.login();

      // Verify the API returned 200 OK
      cy.wait('@authenticateRequest').its('response.statusCode').should('eq', 200);

      // Verify credentials were stored in localStorage
      cy.window().its('localStorage').invoke('getItem', 'username').should('exist');
      cy.window().its('localStorage').invoke('getItem', 'authToken').should('exist');

      // Verify we're on the menu page
      cy.url().should('include', URLS.menu);
      cy.get(SELECTORS.menu.title).should('be.visible');
    });

    it('should redirect authenticated users from home to menu', () => {
      // Login first
      cy.login();

      // Navigate to the home page
      cy.visit(URLS.home);

      // Should be redirected to the menu page (client-side redirect)
      cy.url().should('include', URLS.menu);

      // Verify menu page elements are visible
      cy.get(SELECTORS.menu.title).should('be.visible');
      cy.get(SELECTORS.menu.container).should('be.visible');
    });
  });
});
