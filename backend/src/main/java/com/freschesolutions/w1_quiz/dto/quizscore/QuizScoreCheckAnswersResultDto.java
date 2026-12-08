package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreAnswerValidationErrorDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreQuestionResultDto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Result of the check-answers action. When validationErrors is present and non-empty, one or more answers were invalid and no score was recorded — the caller should highlight the offending questions and prompt the user to correct them. When questionResults is present, all answers were valid, each question has been marked, and the score has been recorded; scoreDisplay carries the formatted result string. Discriminate on the presence of validationErrors vs. questionResults. 
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreCheckAnswersResultDto {

  
  @JsonProperty("validationErrors")

  private List<@Valid QuizScoreAnswerValidationErrorDto> validationErrors = new ArrayList<>();

  
  @JsonProperty("firstInvalidQuestionNumber")

  private @Nullable Integer firstInvalidQuestionNumber;

  
  @JsonProperty("questionResults")

  private List<@Valid QuizScoreQuestionResultDto> questionResults = new ArrayList<>();

  
  @JsonProperty("totalCorrect")

  private @Nullable Integer totalCorrect;

  @Size(max = 13) 
  @JsonProperty("scoreDisplay")

  private @Nullable String scoreDisplay;

  @Size(max = 38) 
  @JsonProperty("instructionMessage")

  private @Nullable String instructionMessage;

}

