/**
 * Centralized selectors, URLs, and constants for QUIZPGM (Quiz Screen) Cypress E2E tests.
 * Do NOT add quizscore selectors to cypress/support/constants.ts.
 *
 * Selectors validated through static code analysis:
 * - [data-testid="page-layout"]          PageLayout.tsx:73  — header card wrapper
 * - [data-testid="page-header"]          PageLayout.tsx:75  — card-header div
 * - [data-testid="page-title"]           PageLayout.tsx:78  — h1 title element
 * - [data-testid="page-content"]         PageLayout.tsx:106 — body card (sibling of page-layout, NOT nested)
 * - [data-testid="action-btn-check"]     GlobalActionsToolbar.tsx:62 (key: 'check')
 * - [data-testid="action-btn-new-questions"] GlobalActionsToolbar.tsx:62 (key: 'new-questions')
 * - [data-testid="action-btn-back"]      GlobalActionsToolbar.tsx:62 (key: 'back')
 * - [data-testid="global-actions-toolbar"] GlobalActionsToolbar.tsx:48
 */

export const SELECTORS = {
  quizScreen: {
    /** Header card — contains title and action buttons. NOT a parent of pageContent. */
    pageLayout: '[data-testid="page-layout"]',
    /** Card-header div inside the header card */
    pageHeader: '[data-testid="page-header"]',
    /** h1 page title: "X-MODERNIZE AI DEMO" */
    pageTitle: '[data-testid="page-title"]',
    /** Body card with question content. Sibling of pageLayout — query independently. */
    pageContent: '[data-testid="page-content"]',
    /** Global actions toolbar wrapper */
    globalActionsToolbar: '[data-testid="global-actions-toolbar"]',
    /** "Check" button — disabled after scoring or during loading */
    actionBtnCheck: '[data-testid="action-btn-check"]',
    /** "New Questions" button — disabled during loading */
    actionBtnNewQuestions: '[data-testid="action-btn-new-questions"]',
    /** "Back" button — navigates to /menu */
    actionBtnBack: '[data-testid="action-btn-back"]',
  },
} as const;

export const URLS = {
  quizScreen: '/quiz-score/quiz-screen',
  menu: '/menu',
} as const;
