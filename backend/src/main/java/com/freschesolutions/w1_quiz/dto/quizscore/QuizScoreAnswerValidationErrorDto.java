package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Validation error detail for a single question whose answer was invalid
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreAnswerValidationErrorDto {

  @NotNull 
  @JsonProperty("questionNumber")

  private Integer questionNumber;

  @NotNull @Size(max = 38) 
  @JsonProperty("errorMessage")

  private String errorMessage;

  public QuizScoreAnswerValidationErrorDto() {
    super();
  }

}

