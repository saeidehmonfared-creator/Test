# Items for Review

## Missing Tests

### No controller test coverage for `checkAnswers` endpoint

|  |  |
|---|---|
| Severity | Low |
| Scope | method-level |
| Location | `backend/src/test/java/com/freschesolutions/w1_quiz/controller/quizscore/` |
| What's Missing | The generated `QuizScoreControllerTest.java` covers `listScores` and `startQuizRound` but contains no tests for `POST /quiz-rounds/actions/check-answers`. Because the generated file is read-only, this endpoint has no controller-layer test coverage, leaving request-shape validation (400), business-rule rejection (422), and success (200) paths unexercised at the controller tier. |
| What To Do | Create a hand-written supplementary integration test class — for example `QuizScoreCheckAnswersControllerIT.java` — in the same package `controller/quizscore`. The class must cover at minimum: missing request body (400), invalid `userAnswer` values (400), a valid payload returning 200, and the service throwing `BusinessRuleException` returning 422. |

## Excluded as Out of Scope

### `SharedStateService` multi-field length validation TODO

|  |  |
|---|---|
| Severity | Low |
| Scope | method-level |
| Location | `backend/src/main/java/com/freschesolutions/w1_quiz/service/sharedstate/SharedStateService.java:228` |
| What's Missing | The `TODO` at line 228 notes that total field-length validation for multi-field data areas is not yet implemented in the shared-state infrastructure service. |
| What To Do | Implement cumulative field-length validation in `SharedStateService` before the shared-state feature is used in production with multi-field data areas. |
| Exclusion Reason | `SharedStateService` is a cross-program infrastructure component that is not part of the QUIZPGM modernization scope. QUIZPGM's call hierarchy records `"calledPrograms": []` and the program makes no use of multi-field data areas; the TODO pre-exists this session and is unrelated to any QUIZPGM business rule. |
