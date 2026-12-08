/// <reference types="cypress" />
import { SELECTORS, URLS } from '../../support/quizscore-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /quiz-score/quiz-screen verified in App.tsx line 32 (routeConfigs, id: 'QUIZPGM')

API Endpoints Validated:
- POST /api/v1/quizscore/quiz-rounds/actions/start verified in quiz-score-api.ts line 57
- POST /api/v1/quizscore/quiz-rounds/actions/check-answers verified in quiz-score-api.ts line 30

Selectors Validated:
- [data-testid="page-layout"]          verified in PageLayout.tsx line 73
- [data-testid="page-header"]          verified in PageLayout.tsx line 75
- [data-testid="page-title"]           verified in PageLayout.tsx line 78
- [data-testid="page-content"]         verified in PageLayout.tsx line 106 (sibling of page-layout, NOT nested)
- [data-testid="action-btn-check"]     verified in GlobalActionsToolbar.tsx line 62 (key='check', QuizScreen.tsx line 202)
- [data-testid="action-btn-new-questions"] verified in GlobalActionsToolbar.tsx line 62 (key='new-questions', QuizScreen.tsx line 210)
- [data-testid="action-btn-back"]      verified in GlobalActionsToolbar.tsx line 62 (key='back', QuizScreen.tsx line 218)

Validation Date: 2026-11-20
All data verified through static code analysis
*/

describe('Quiz Screen (QUIZPGM)', () => {
  /**
   * Shared intercept aliases used across tests.
   * - startRound: POST /api/v1/quizscore/quiz-rounds/actions/start
   * - checkAnswers: POST /api/v1/quizscore/quiz-rounds/actions/check-answers
   */

  beforeEach(() => {
    cy.login();
  });

  // ---------------------------------------------------------------------------
  // Page Load
  // ---------------------------------------------------------------------------
  describe('Page Load', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');

      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');
    });

    it('should display the page title "X-MODERNIZE AI DEMO"', () => {
      cy.get(SELECTORS.quizScreen.pageTitle).should('be.visible').and('contain.text', 'X-MODERNIZE AI DEMO');
    });

    it('should display the header card (page-layout)', () => {
      cy.get(SELECTORS.quizScreen.pageLayout).should('be.visible');
    });

    it('should display the page content card (sibling of header, not nested)', () => {
      // page-content is a sibling div outside page-layout — query independently
      cy.get(SELECTORS.quizScreen.pageContent).should('be.visible');
    });

    it('should display the Check, New Questions, and Back action buttons', () => {
      cy.get(SELECTORS.quizScreen.actionBtnCheck).should('be.visible');
      cy.get(SELECTORS.quizScreen.actionBtnNewQuestions).should('be.visible');
      cy.get(SELECTORS.quizScreen.actionBtnBack).should('be.visible');
    });

    it('should start a new round automatically on load and display 5 questions', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        // 5 answer text inputs — one per question (QuizScreen.tsx line 303)
        cy.get('input[type="text"]').should('have.length', 5);
      });
    });

    it('should display the initial instruction message in the footer', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('Type A, B, C or D for each question.').should('be.visible');
      });
    });

    it('should display question text from the fixture', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('What is the capital of France?').should('be.visible');
      });
    });

    it('should display answer options as green text before scoring', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        // Options rendered with class text-green-600 before scoring (QuizScreen.tsx line 40)
        cy.contains('A. Berlin').should('have.class', 'text-green-600');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Check Button State
  // ---------------------------------------------------------------------------
  describe('Check button state', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');
      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');
    });

    it('should have the Check button enabled before scoring', () => {
      cy.get(SELECTORS.quizScreen.actionBtnCheck).should('not.be.disabled');
    });

    it('should have the New Questions button enabled before scoring', () => {
      cy.get(SELECTORS.quizScreen.actionBtnNewQuestions).should('not.be.disabled');
    });

    it('should have the Back button enabled', () => {
      cy.get(SELECTORS.quizScreen.actionBtnBack).should('not.be.disabled');
    });
  });

  // ---------------------------------------------------------------------------
  // Answer Entry
  // ---------------------------------------------------------------------------
  describe('Answer entry', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');
      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');
    });

    it('should allow typing an answer into an answer input', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').eq(0).type('B');
        cy.get('input[type="text"]').eq(0).should('have.value', 'B');
      });
    });

    it('should uppercase a lowercase answer character', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').eq(0).type('b');
        cy.get('input[type="text"]').eq(0).should('have.value', 'B');
      });
    });

    it('should limit the answer input to one character', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').eq(0).should('have.attr', 'maxlength', '1');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Check Answers — Validation Error
  // ---------------------------------------------------------------------------
  describe('Check answers — validation error', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/check-answers', {
        fixture: 'quizscore/check-answers-validation-error.json',
      }).as('checkAnswers');

      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');
    });

    it('should display the validation error message in red when answers are invalid', () => {
      // Leave all answers blank and click Check
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');

      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        // Error message rendered with text-red-600 (QuizScreen.tsx line 358)
        cy.contains('Question 1: type A, B, C or D.').should('be.visible').and('have.class', 'text-red-600');
      });
    });

    it('should mark the invalid answer input with red ring styling', () => {
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');

      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        // First input flagged as invalid gets border-red-500 ring (QuizScreen.tsx line 320)
        cy.get('input[type="text"]').eq(0)
          .should('have.attr', 'aria-invalid', 'true')
          .and('have.class', 'border-red-500');
      });
    });

    it('should keep the Check button enabled after a validation error', () => {
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');

      cy.get(SELECTORS.quizScreen.actionBtnCheck).should('not.be.disabled');
    });

    it('should not display a score after a validation error', () => {
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');

      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('Score:').should('not.exist');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Check Answers — Success (scoring pass)
  // ---------------------------------------------------------------------------
  describe('Check answers — success (scoring pass)', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/check-answers', {
        fixture: 'quizscore/check-answers-success.json',
      }).as('checkAnswers');

      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');

      // Fill all 5 answers then click Check
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').eq(0).type('B');
        cy.get('input[type="text"]').eq(1).type('A');
        cy.get('input[type="text"]').eq(2).type('B');
        cy.get('input[type="text"]').eq(3).type('C');
        cy.get('input[type="text"]').eq(4).type('A');
      });
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');
    });

    it('should display the score "Score: 3 of 5" in blue after a successful scoring pass', () => {
      // Score displayed in blue (QuizScreen.tsx line 239, text-blue-600)
      cy.contains('Score: 3 of 5').should('be.visible').and('have.class', 'text-blue-600');
    });

    it('should display the post-scoring instruction message', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('Press the New Questions button for new questions.').should('be.visible');
      });
    });

    it('should disable the Check button after scoring (round locked)', () => {
      // RPG: marked = *on prevents re-submission (QuizScreen.tsx line 126)
      cy.get(SELECTORS.quizScreen.actionBtnCheck).should('be.disabled');
    });

    it('should disable all answer inputs after scoring', () => {
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').each(($input) => {
          cy.wrap($input).should('be.disabled');
        });
      });
    });

    it('should display "OK" mark for a correct answer', () => {
      // Q1 correct (B matches B) → answerResultMark "OK" in green (QuizScreen.tsx line 333)
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('OK').first().should('be.visible').and('have.class', 'text-green-600');
      });
    });

    it('should display "X  Answer: C" mark for an incorrect answer', () => {
      // Q2 incorrect (A, correct C) → answerResultMark in red (QuizScreen.tsx line 335)
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('X  Answer: C').first().should('be.visible').and('have.class', 'text-red-600');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // New Questions
  // ---------------------------------------------------------------------------
  describe('New Questions button', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/check-answers', {
        fixture: 'quizscore/check-answers-success.json',
      }).as('checkAnswers');

      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');
    });

    it('should call the start endpoint again when New Questions is clicked', () => {
      cy.get(SELECTORS.quizScreen.actionBtnNewQuestions).click();
      cy.wait('@startRound');
    });

    it('should re-enable the Check button after clicking New Questions post-scoring', () => {
      // Complete a round first
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').eq(0).type('B');
        cy.get('input[type="text"]').eq(1).type('A');
        cy.get('input[type="text"]').eq(2).type('B');
        cy.get('input[type="text"]').eq(3).type('C');
        cy.get('input[type="text"]').eq(4).type('A');
      });
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');

      // Check button disabled after scoring
      cy.get(SELECTORS.quizScreen.actionBtnCheck).should('be.disabled');

      // Start a new round
      cy.get(SELECTORS.quizScreen.actionBtnNewQuestions).click();
      cy.wait('@startRound');

      // Check button re-enabled
      cy.get(SELECTORS.quizScreen.actionBtnCheck).should('not.be.disabled');
    });

    it('should clear the score display after clicking New Questions', () => {
      // Complete a round
      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.get('input[type="text"]').eq(0).type('B');
        cy.get('input[type="text"]').eq(1).type('A');
        cy.get('input[type="text"]').eq(2).type('B');
        cy.get('input[type="text"]').eq(3).type('C');
        cy.get('input[type="text"]').eq(4).type('A');
      });
      cy.get(SELECTORS.quizScreen.actionBtnCheck).click();
      cy.wait('@checkAnswers');

      cy.contains('Score: 3 of 5').should('be.visible');

      // Start new round
      cy.get(SELECTORS.quizScreen.actionBtnNewQuestions).click();
      cy.wait('@startRound');

      // Score should no longer be visible
      cy.contains('Score: 3 of 5').should('not.exist');
    });

    it('should restore the initial instruction message after a new round starts', () => {
      cy.get(SELECTORS.quizScreen.actionBtnNewQuestions).click();
      cy.wait('@startRound');

      cy.get(SELECTORS.quizScreen.pageContent).within(() => {
        cy.contains('Type A, B, C or D for each question.').should('be.visible');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Back Navigation
  // ---------------------------------------------------------------------------
  describe('Back button navigation', () => {
    beforeEach(() => {
      cy.intercept('POST', '**/api/v1/quizscore/quiz-rounds/actions/start', {
        fixture: 'quizscore/quiz-round.json',
      }).as('startRound');
      cy.visit(URLS.quizScreen);
      cy.wait('@startRound');
    });

    it('should navigate to the menu page when Back is clicked', () => {
      // RPG: F3 / handleBack() navigates to ROUTES.MENU (QuizScreen.tsx line 181)
      cy.get(SELECTORS.quizScreen.actionBtnBack).click();
      cy.url().should('include', URLS.menu);
    });
  });
});
