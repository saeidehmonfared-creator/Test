package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreDisplayLineDto;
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
 * A single multiple-choice question as presented to the user during a quiz round
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreQuestionDto {

  @NotNull 
  @JsonProperty("questionNumber")

  private Integer questionNumber;

  
  @JsonProperty("displayLines")

  private List<@Valid QuizScoreDisplayLineDto> displayLines = new ArrayList<>();

  @NotNull @Size(max = 6) 
  @JsonProperty("lineOptionTags")

  private String lineOptionTags;

  public QuizScoreQuestionDto() {
    super();
  }

}

