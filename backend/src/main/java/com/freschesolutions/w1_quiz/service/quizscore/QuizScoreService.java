package com.freschesolutions.w1_quiz.service.quizscore;

import com.freschesolutions.w1_quiz.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreCheckAnswersRequestDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreCheckAnswersResultDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScorePagedListDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreRoundDto;
import com.freschesolutions.w1_quiz.exception.dto.ValidationErrorResponseDto;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the quizScore endpoints (/api/v1/quizscore), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated QuizScoreController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface QuizScoreService {

    /**
     * Validate and score a set of answers, then record the result (legacy Check Answers function)
     * Performs two passes over the submitted answers. Pass 1 (validation): each answer must be exactly one of A, B, C, or D; a blank or any other character is invalid. If any answer is invalid the response carries validation error details and no score is written. Pass 2 (scoring, reached only when all answers are valid): each answer is compared to the stored correct answer key, per-question feedback is produced, the total correct count is computed, and a score record is appended to the QUIZSCORE file with the current timestamp and the authenticated job user profile. After a successful scoring pass the round is locked — re-submitting the same answers is not permitted; the caller must start a new round. 
     * @param quizScoreCheckAnswersRequestDto  (required)
     * @return Answer check result — either a validation-error payload (when one or more answers are invalid) or a scored result payload (when all answers are valid and the score has been recorded). Discriminate on the structure: a validationError property present indicates a validation failure; a questionResults array present indicates a successfully scored round. 
     */
    QuizScoreCheckAnswersResultDto checkAnswers(QuizScoreCheckAnswersRequestDto quizScoreCheckAnswersRequestDto);

    /**
     * List recorded quiz scores with pagination (legacy QUIZSCORE output file read function)
     * Returns a paginated list of score records from the QUIZSCORE file. Supports optional filtering by user profile name.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param scoreUser Filter scores by job user profile name (optional)
     * @return One page of score records
     */
    QuizScorePagedListDto listScores(Integer page, Integer size, String sort, String scoreUser);

    /**
     * Start a new quiz round with 5 randomly selected questions (legacy New Questions function)
     * Selects 5 questions at random from the 20-question bank using a Fisher-Yates partial shuffle driven by the CEERAN0 random-number API, and returns the question set ready for answer entry. Corresponds to the newRound() procedure executed on program startup and when the user requests new questions.
     * @return A new quiz round with 5 questions
     */
    QuizScoreRoundDto startQuizRound();
}
