package com.freschesolutions.w1_quiz.dto.quizscore;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.OffsetDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * A recorded quiz score entry from the QUIZSCORE file
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreDto {

  @NotNull @Valid 
  @JsonProperty("scoreTime")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime scoreTime;

  @NotNull @Size(max = 10) 
  @JsonProperty("scoreUser")

  private String scoreUser;

  @NotNull @Min(value = 0) @Max(value = 5) 
  @JsonProperty("score")

  private Integer score;

  public QuizScoreDto() {
    super();
  }

}

