package com.freschesolutions.w1_quiz.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DynamicUpdate
@Table(name = "QUIZSCORE")
@Getter
@Setter
@NoArgsConstructor
@IdClass(QuizscoreEntityId.class)
public class QuizscoreEntity {

    @Id
    @Column(name = "SCTIME", nullable = false)
    private LocalDateTime scoreTime;

    @Id
    @Column(name = "SCUSER", length = 10, nullable = false)
    private String scoreUser;

    @Column(name = "SCSCORE", precision = 1, scale = 0, nullable = false)
    private Integer score = 0;
}
