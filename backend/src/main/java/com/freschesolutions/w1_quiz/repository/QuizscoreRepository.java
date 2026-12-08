package com.freschesolutions.w1_quiz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.w1_quiz.entity.QuizscoreEntity;
import com.freschesolutions.w1_quiz.entity.QuizscoreEntityId;

@Repository
public interface QuizscoreRepository extends JpaRepository<QuizscoreEntity, QuizscoreEntityId> {

    @Query("SELECT e FROM QuizscoreEntity e WHERE (:scoreUser IS NULL OR e.scoreUser = :scoreUser)")
    Page<QuizscoreEntity> findByScoreUser(@Param("scoreUser") String scoreUser, Pageable pageable);
}
