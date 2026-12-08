package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreAnswerEntryDto;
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
 * The set of answers submitted by the user for all 5 questions in the current round
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreCheckAnswersRequestDto {

  
  @JsonProperty("answers")

  private List<@Valid QuizScoreAnswerEntryDto> answers = new ArrayList<>();

  public QuizScoreCheckAnswersRequestDto() {
    super();
  }

}

