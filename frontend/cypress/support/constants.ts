/**
 * Centralized configuration for Cypress E2E tests
 * This file contains all the selectors, URLs, and timeouts used across tests
 */

// Selectors organized by page/component
export const SELECTORS = {
  login: {
    usernameInput: '#username-input',
    passwordInput: '#password-input',
    loginButton: '#login-button',
    loginError: '#login-error',
  },
  menu: {
    title: '#menu-title',
    container: '#menu-container',
  },
} as const;

// URL paths (relative to baseUrl configured in cypress.config.ts)
export const URLS = {
  login: '/login',
  menu: '/menu',
  home: '/',
} as const;

// Timeouts (in milliseconds)
// Note: Cypress has automatic waiting built-in. Only use explicit timeouts for special cases.
export const TIMEOUTS = {
  navigation: 5000, // 5 seconds - for page loads
  animation: 500,   // 0.5 seconds - for UI animations
  api: 10000,       // 10 seconds - for slow API calls
} as const;

/**
 * Get authentication credentials from environment variables
 * These must be set before running Cypress tests
 */
export const getCredentials = () => {
  const username = Cypress.env('APP_IBMI_USERNAME');
  const password = Cypress.env('APP_IBMI_PASSWORD');

  // Debug logging to see what values we're getting
  console.log('getCredentials() called');
  console.log('Username from Cypress.env:', username ? `[${username.length} chars]` : 'undefined/null');
  console.log('Password from Cypress.env:', password ? `[${password.length} chars]` : 'undefined/null');

  if (!username || !password) {
    // Log all available env vars for debugging
    console.log('All Cypress env vars:', Object.keys(Cypress.env()));
    throw new Error(
      'Environment variables APP_IBMI_USERNAME and APP_IBMI_PASSWORD must be set for e2e tests. ' +
      'Set them in cypress.config.ts using env: {} or via cypress.env.json file. ' +
      'These should not be stored in any frontend code.'
    );
  }

  return { username, password };
};
