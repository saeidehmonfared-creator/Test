/// <reference types="cypress" />

import { SELECTORS, URLS } from '../support/constants';

describe('Menu Page', () => {
  beforeEach(() => {
    // Login before each test to access the menu page
    cy.login();
  });

  it('should display all menu components correctly', () => {
    // Navigate to the menu page
    cy.visit(URLS.menu);

    // Verify the menu title is visible
    cy.get(SELECTORS.menu.title).should('be.visible');

    // Verify the menu container is visible
    cy.get(SELECTORS.menu.container).should('be.visible');
  });
});
