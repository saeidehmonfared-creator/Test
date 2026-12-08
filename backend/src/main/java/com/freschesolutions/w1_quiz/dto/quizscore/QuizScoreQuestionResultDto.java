package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreAnswerOption;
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
 * Per-question scoring feedback returned after a successful answer check
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreQuestionResultDto {

  @NotNull 
  @JsonProperty("questionNumber")

  private Integer questionNumber;

  @NotNull @Valid 
  @JsonProperty("userAnswer")

  private QuizScoreAnswerOption userAnswer;

  @NotNull @Valid 
  @JsonProperty("correctAnswerKey")

  private QuizScoreAnswerOption correctAnswerKey;

  @NotNull 
  @JsonProperty("correct")

  private Boolean correct;

  @NotNull @Size(max = 12) 
  @JsonProperty("answerResultMark")

  private String answerResultMark;

  
  @JsonProperty("displayLines")

  private List<@Valid QuizScoreDisplayLineDto> displayLines = new ArrayList<>();

  @NotNull @Size(max = 6) 
  @JsonProperty("lineOptionTags")

  private String lineOptionTags;

  public QuizScoreQuestionResultDto() {
    super();
  }

}

