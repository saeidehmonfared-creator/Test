/// <reference types="cypress" />

import { getCredentials, SELECTORS, URLS } from './constants';

/**
 * Custom command to login using credentials from environment variables.
 * This uses cy.session() to cache authentication state across tests,
 * dramatically improving test performance by avoiding redundant logins.
 *
 * The session is validated before reuse and cached across all spec files.
 *
 * @example
 * // Login with default credentials from environment variables
 * cy.login()
 *
 * // Login with custom credentials
 * cy.login('customUser', 'customPass')
 *
 * @param username - Optional username to override environment variable
 * @param password - Optional password to override environment variable
 */
Cypress.Commands.add('login', (username?: string, password?: string) => {
  // Get credentials from parameters or environment variables
  const credentials = username && password
    ? { username, password }
    : getCredentials();

  // Validate credentials are available
  if (!credentials.username || !credentials.password) {
    throw new Error(
      'Login credentials not found. Ensure APP_IBMI_USERNAME and APP_IBMI_PASSWORD ' +
      'environment variables are set.'
    );
  }

  // Use cy.session() to cache authentication state across tests
  // This prevents re-logging in for every test, improving performance and reliability
  cy.session(
    [credentials.username, credentials.password], // Session ID based on credentials
    () => {
      // Setup: Perform login (only runs once per session)
      cy.visit(URLS.login);

      // Wait for the login form to be visible
      cy.get(SELECTORS.login.usernameInput, { timeout: 5000 }).should('be.visible');

      // Fill in login credentials
      cy.get(SELECTORS.login.usernameInput).type(credentials.username);
      cy.get(SELECTORS.login.passwordInput).type(credentials.password);

      // Click the login button
      cy.get(SELECTORS.login.loginButton).click();

      // Wait for the page to settle: either navigate to menu or show a login error.
      // Retries until one of the two conditions is true.
      cy.get('body').should(($body) => {
        const pathname = $body[0].ownerDocument.defaultView?.location.pathname ?? '';
        const onMenu = pathname.includes(URLS.menu);
        const hasError = $body.find(SELECTORS.login.loginError).length > 0;
        assert.isTrue(onMenu || hasError, 'Expected login to succeed or show an error');
      });

      // If an error element is present, credentials are wrong — stop the entire run
      // immediately to prevent further IBM i signon attempts and profile lockout (QMAXSIGN).
      cy.get('body').then(($body) => {
        if ($body.find(SELECTORS.login.loginError).length > 0) {
          const errorMsg = $body.find(SELECTORS.login.loginError).text().trim();
          Cypress.runner.stop();
          throw new Error(
            `IBM i authentication failed: "${errorMsg}". ` +
            `Cypress run stopped to prevent IBM i profile lockout (QMAXSIGN). ` +
            `Verify APP_IBMI_USERNAME and APP_IBMI_PASSWORD before re-running.`
          );
        }
      });

      // Verify we're on the menu page
      cy.url().should('include', URLS.menu);
      cy.get(SELECTORS.menu.title, { timeout: 5000 }).should('be.visible');
    },
    {
      // Validate: Check if session is still valid before reusing
      validate() {
        // Visit menu page to check if we're still authenticated
        // If session is invalid, we'll be redirected to login
        cy.visit(URLS.menu);
        cy.url().should('not.include', URLS.login);
      },
      // Cache session across spec files for maximum performance
      cacheAcrossSpecs: true,
    }
  );

  // After session is restored, navigate to menu page if not already there
  cy.url().then((url) => {
    if (!url.includes(URLS.menu)) {
      cy.visit(URLS.menu);
    }
  });
});

/**
 * Custom command to logout and clear all authentication state.
 * This clears cookies, localStorage, and sessionStorage.
 *
 * @example
 * cy.logout()
 */
Cypress.Commands.add('logout', () => {
  cy.clearCookies();
  cy.clearLocalStorage();
  cy.clearAllSessionStorage();
});

// TypeScript declaration for the custom commands
// Note: Using 'declare global' with namespace is the official Cypress pattern for type augmentation
// This is NOT a regular namespace - it's TypeScript's declaration merging for global type augmentation
/* eslint-disable @typescript-eslint/no-namespace */
declare global {
  namespace Cypress {
    interface Chainable {
      /**
       * Custom command to login using credentials from environment variables.
       * Uses cy.session() to cache authentication across tests for better performance.
       *
       * @example
       * // Login with default credentials from environment variables
       * cy.login()
       *
       * // Login with custom credentials
       * cy.login('customUser', 'customPass')
       *
       * @param username - Optional username to override environment variable
       * @param password - Optional password to override environment variable
       */
      login(username?: string, password?: string): Chainable<void>;

      /**
       * Custom command to logout and clear authentication state.
       * Clears cookies, localStorage, and sessionStorage.
       *
       * @example
       * cy.logout()
       */
      logout(): Chainable<void>;
    }
  }
}
/* eslint-enable @typescript-eslint/no-namespace */

// Required for TypeScript to treat this as a module
export {};