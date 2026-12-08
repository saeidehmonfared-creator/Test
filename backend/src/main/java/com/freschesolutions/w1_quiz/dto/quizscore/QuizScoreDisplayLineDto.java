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
 * A single word-wrapped display line within a question block, with its line-type tag
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class QuizScoreDisplayLineDto {

  @NotNull 
  @JsonProperty("lineIndex")

  private Integer lineIndex;

  @NotNull @Size(max = 78) 
  @JsonProperty("text")

  private String text;

  @NotNull @Size(max = 1) 
  @JsonProperty("lineTag")

  private String lineTag;

  public QuizScoreDisplayLineDto() {
    super();
  }

}

