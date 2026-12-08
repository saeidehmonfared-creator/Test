# Frontend Compilation Report

**Date:** 2026-11-20
**Result:** ✅ BUILD SUCCESS

## Summary

One TypeScript compilation error was found and fixed. The build now succeeds cleanly.

---

## Error Patterns Found

### 1. Property Access on Incorrect DTO Type (1 occurrence)

**File:** `frontend/src/components/quizscore/QuizScreen.tsx:253`

**Error:**
```
error TS2339: Property 'correctAnswerKey' does not exist on type 'QuizScoreQuestionDto'.
```

**Root Cause:**  
The component used `question.correctAnswerKey` as a fallback when no question result was available (pre-scoring state). However, `correctAnswerKey` only exists on [`QuizScoreQuestionResultDto`](../../frontend/src/types/quizscore/quiz-score-question-result-dto.ts), not on [`QuizScoreQuestionDto`](../../frontend/src/types/quizscore/quiz-score-question-dto.ts). The question DTO intentionally omits the correct answer key (it is only revealed after scoring).

**Fix:**  
Replaced the invalid fallback `question.correctAnswerKey` with `''` (empty string). Before scoring, `isScored` is `false`, so `correctKey` is never compared against `lineTag` inside [`getLineClassName`](../../frontend/src/components/quizscore/QuizScreen.tsx:30) — the empty string fallback is semantically safe and type-correct.

**Before:**
```typescript
const correctKey = qResult
  ? qResult.correctAnswerKey
  : question.correctAnswerKey;
```

**After:**
```typescript
const correctKey = qResult
  ? qResult.correctAnswerKey
  : '';
```

---

## Patterns / Recurring Issues

| Pattern | Count |
|---|---|
| Property access on wrong DTO type (pre/post-scoring state split) | 1 |

**Note:** The pre-scoring vs. post-scoring data split is a recurring design pattern in this codebase — `QuizScoreQuestionDto` carries display data only, while `QuizScoreQuestionResultDto` carries scoring feedback (including `correctAnswerKey`, `userAnswer`, `correct`, `answerResultMark`). Code that handles both states must guard against accessing result-only fields on the question DTO.
