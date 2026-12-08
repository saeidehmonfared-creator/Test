package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreAnswerOption;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * A single answer entry submitted by the user for one question in the round
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreAnswerEntryDto {

  @NotNull 
  @JsonProperty("questionNumber")

  private Integer questionNumber;

  @NotNull @Valid 
  @JsonProperty("userAnswer")

  private QuizScoreAnswerOption userAnswer;

  public QuizScoreAnswerEntryDto() {
    super();
  }

}

