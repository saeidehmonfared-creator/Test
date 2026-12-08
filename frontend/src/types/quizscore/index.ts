export * from './quiz-score-answer-entry-dto';
export * from './quiz-score-answer-option';
export * from './quiz-score-answer-validation-error-dto';
export * from './quiz-score-check-answers-request-dto';
export * from './quiz-score-check-answers-result-dto';
export * from './quiz-score-display-line-dto';
export * from './quiz-score-dto';
export * from './quiz-score-paged-list-dto';
export * from './quiz-score-question-dto';
export * from './quiz-score-question-result-dto';
export * from './quiz-score-round-dto';
// Framework-owned error shapes shared by every program contract (docs/api/common-components.yaml).
// They are never generated per program: the contract's ValidationErrorResponse, ValidationErrorDto
// and ErrorMessageDto schemas map onto the skeleton's types/common definitions — the same ones the
// apiService interceptor is coded against — and are re-exported here (under the contract's schema
// names) so the generated API clients import them like any other model of this program.
export type { ErrorMessageDto } from '../common/ErrorMessageDto';
export type { ValidationErrorDto } from '../common/ValidationErrorDto';
export type {
  ValidationErrorResponseDto,
  ValidationErrorResponseDto as ValidationErrorResponse,
} from '../common/ValidationErrorResponseDto';
