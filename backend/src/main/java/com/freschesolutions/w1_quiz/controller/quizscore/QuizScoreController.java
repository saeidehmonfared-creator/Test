package com.freschesolutions.w1_quiz.controller.quizscore;

import com.freschesolutions.w1_quiz.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreCheckAnswersRequestDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreCheckAnswersResultDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScorePagedListDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreRoundDto;
import com.freschesolutions.w1_quiz.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.w1_quiz.service.quizscore.QuizScoreService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
@RestController
@RequestMapping("/api/v1/quizscore")
@Tag(name = "quizScore", description = "Quiz round and score operations")
public class QuizScoreController {

    private final QuizScoreService service;

    public QuizScoreController(QuizScoreService service) {
        this.service = service;
    }

    /**
     * POST /quiz-rounds/actions/check-answers : Validate and score a set of answers, then record the result (legacy Check Answers function)
     */
    @Operation(operationId = "checkAnswers", summary = "Validate and score a set of answers, then record the result (legacy Check Answers function)", description = "Performs two passes over the submitted answers. Pass 1 (validation): each answer must be exactly one of A, B, C, or D; a blank or any other character is invalid. If any answer is invalid the response carries validation error details and no score is written. Pass 2 (scoring, reached only when all answers are valid): each answer is compared to the stored correct answer key, per-question feedback is produced, the total correct count is computed, and a score record is appended to the QUIZSCORE file with the current timestamp and the authenticated job user profile. After a successful scoring pass the round is locked — re-submitting the same answers is not permitted; the caller must start a new round. ")
    @PostMapping("/quiz-rounds/actions/check-answers")
    @ResponseStatus(HttpStatus.OK)
    public QuizScoreCheckAnswersResultDto checkAnswers(
            @Valid @RequestBody QuizScoreCheckAnswersRequestDto quizScoreCheckAnswersRequestDto) {
        return service.checkAnswers(quizScoreCheckAnswersRequestDto);
    }

    /**
     * GET /scores : List recorded quiz scores with pagination (legacy QUIZSCORE output file read function)
     */
    @Operation(operationId = "listScores", summary = "List recorded quiz scores with pagination (legacy QUIZSCORE output file read function)", description = "Returns a paginated list of score records from the QUIZSCORE file. Supports optional filtering by user profile name.")
    @GetMapping("/scores")
    @ResponseStatus(HttpStatus.OK)
    public QuizScorePagedListDto listScores(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Size(max = 10) @RequestParam(value = "scoreUser", required = false) String scoreUser) {
        return service.listScores(page, size, sort, scoreUser);
    }

    /**
     * POST /quiz-rounds/actions/start : Start a new quiz round with 5 randomly selected questions (legacy New Questions function)
     */
    @Operation(operationId = "startQuizRound", summary = "Start a new quiz round with 5 randomly selected questions (legacy New Questions function)", description = "Selects 5 questions at random from the 20-question bank using a Fisher-Yates partial shuffle driven by the CEERAN0 random-number API, and returns the question set ready for answer entry. Corresponds to the newRound() procedure executed on program startup and when the user requests new questions.")
    @PostMapping("/quiz-rounds/actions/start")
    @ResponseStatus(HttpStatus.OK)
    public QuizScoreRoundDto startQuizRound() {
        return service.startQuizRound();
    }
}
