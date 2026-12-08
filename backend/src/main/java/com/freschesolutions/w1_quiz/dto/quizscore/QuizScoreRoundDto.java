package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreQuestionDto;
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
 * A quiz round containing 5 randomly selected questions ready for answer entry
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreRoundDto {

  
  @JsonProperty("questions")

  private List<@Valid QuizScoreQuestionDto> questions = new ArrayList<>();

  @NotNull @Size(max = 38) 
  @JsonProperty("instructionMessage")

  private String instructionMessage;

  @Size(max = 13) 
  @JsonProperty("scoreDisplay")

  private @Nullable String scoreDisplay;

  public QuizScoreRoundDto() {
    super();
  }

}

