package com.freschesolutions.w1_quiz.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class QuizscoreEntityId implements Serializable {

    private LocalDateTime scoreTime;
    private String scoreUser;
}
