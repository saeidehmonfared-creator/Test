package com.freschesolutions.w1_quiz.mapper.quizscore;

import java.time.ZoneOffset;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScorePagedListDto;
import com.freschesolutions.w1_quiz.entity.QuizscoreEntity;

@Component
public class QuizScoreMapper {

    private static final Logger log = LoggerFactory.getLogger(QuizScoreMapper.class);

    public QuizScoreDto toDto(QuizscoreEntity entity) {
        if (entity == null) {
            return null;
        }
        QuizScoreDto dto = new QuizScoreDto();

        // scoreTime: temporal field — defensive null check
        if (entity.getScoreTime() != null) {
            dto.setScoreTime(entity.getScoreTime().atOffset(ZoneOffset.UTC));
        } else {
            dto.setScoreTime(null);
        }

        // scoreUser: String, nullable = false — set directly
        dto.setScoreUser(entity.getScoreUser());

        // score: Integer, nullable = false — set directly
        dto.setScore(entity.getScore());

        return dto;
    }

    public QuizScorePagedListDto toPagedListDto(Page<QuizscoreEntity> page) {
        QuizScorePagedListDto dto = new QuizScorePagedListDto();
        dto.setItems(page.getContent().stream().map(this::toDto).collect(Collectors.toList()));
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        dto.setPage(page.getNumber());
        dto.setSize(page.getSize());
        return dto;
    }
}
