package com.freschesolutions.w1_quiz.mapper.quizscore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScorePagedListDto;
import com.freschesolutions.w1_quiz.entity.QuizscoreEntity;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuizScoreMapper")
class QuizScoreMapperTest {
    private QuizScoreMapper mapper;

    @Mock
    private Page<QuizscoreEntity> mockPage;

    @BeforeEach
    void setUp() {
        mapper = new QuizScoreMapper();
    }

    // -------------------------------------------------------------------------
    // toDto
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("toDto(QuizscoreEntity)")
    class ToDtoTests {
        @Test
        @DisplayName("returns null when entity is null")
        void returnsNullForNullEntity() {
            QuizScoreDto result = mapper.toDto(null);

            assertNull(result);
        }

        @Test
        @DisplayName("maps all fields correctly when entity is fully populated")
        void mapsAllFieldsCorrectly() {
            LocalDateTime scoreTime = LocalDateTime.of(2024, 6, 15, 10, 30, 45);
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(scoreTime);
            entity.setScoreUser("JDOE");
            entity.setScore(4);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals(scoreTime.atOffset(ZoneOffset.UTC), result.getScoreTime());
            assertEquals("JDOE", result.getScoreUser());
            assertEquals(4, result.getScore());
        }

        @Test
        @DisplayName("maps scoreTime to OffsetDateTime at UTC offset")
        void mapsScoreTimeToUtcOffsetDateTime() {
            LocalDateTime scoreTime = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(scoreTime);
            entity.setScoreUser("USER1");
            entity.setScore(5);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            OffsetDateTime expected = scoreTime.atOffset(ZoneOffset.UTC);
            assertEquals(expected, result.getScoreTime());
            assertEquals(ZoneOffset.UTC, result.getScoreTime().getOffset());
        }

        @Test
        @DisplayName("sets scoreTime to null when entity scoreTime is null")
        void setsScoreTimeNullWhenEntityScoreTimeIsNull() {
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(null);
            entity.setScoreUser("USER1");
            entity.setScore(3);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertNull(result.getScoreTime());
            assertEquals("USER1", result.getScoreUser());
            assertEquals(3, result.getScore());
        }

        @Test
        @DisplayName("maps scoreUser correctly when set to null")
        void mapsScoreUserWhenNull() {
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(LocalDateTime.of(2024, 1, 1, 12, 0, 0));
            entity.setScoreUser(null);
            entity.setScore(2);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertNull(result.getScoreUser());
        }

        @Test
        @DisplayName("maps score = 0 (minimum boundary value)")
        void mapsScoreZero() {
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(LocalDateTime.of(2024, 3, 10, 8, 0, 0));
            entity.setScoreUser("TESTUSER");
            entity.setScore(0);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals(0, result.getScore());
        }

        @Test
        @DisplayName("maps score = 5 (maximum boundary value)")
        void mapsScoreFive() {
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(LocalDateTime.of(2024, 3, 10, 8, 0, 0));
            entity.setScoreUser("TESTUSER");
            entity.setScore(5);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals(5, result.getScore());
        }

        @Test
        @DisplayName("does not cross-map scoreUser into scoreTime or score into scoreUser")
        void doesNotCrossMapFields() {
            LocalDateTime scoreTime = LocalDateTime.of(2025, 11, 20, 14, 55, 0);
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(scoreTime);
            entity.setScoreUser("ALICE");
            entity.setScore(3);

            QuizScoreDto result = mapper.toDto(entity);

            assertNotNull(result);
            // scoreUser must NOT end up in score or scoreTime
            assertEquals("ALICE", result.getScoreUser());
            assertEquals(3, result.getScore());
            assertEquals(scoreTime.atOffset(ZoneOffset.UTC), result.getScoreTime());
        }
    }

    // -------------------------------------------------------------------------
    // toPagedListDto
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("toPagedListDto(Page<QuizscoreEntity>)")
    class ToPagedListDtoTests {
        @Test
        @DisplayName("throws NullPointerException when page is null")
        void throwsNpeForNullPage() {
            assertThrows(NullPointerException.class, () -> mapper.toPagedListDto(null));
        }

        @Test
        @DisplayName("maps pagination metadata correctly")
        void mapsPaginationMetadata() {
            when(mockPage.getContent()).thenReturn(Collections.emptyList());
            when(mockPage.getTotalElements()).thenReturn(42L);
            when(mockPage.getTotalPages()).thenReturn(3);
            when(mockPage.getNumber()).thenReturn(1);
            when(mockPage.getSize()).thenReturn(20);

            QuizScorePagedListDto result = mapper.toPagedListDto(mockPage);

            assertNotNull(result);
            assertEquals(42L, result.getTotalElements());
            assertEquals(3, result.getTotalPages());
            assertEquals(1, result.getPage());
            assertEquals(20, result.getSize());
        }

        @Test
        @DisplayName("returns empty items list when page content is empty")
        void returnsEmptyItemsForEmptyPage() {
            when(mockPage.getContent()).thenReturn(Collections.emptyList());
            when(mockPage.getTotalElements()).thenReturn(0L);
            when(mockPage.getTotalPages()).thenReturn(0);
            when(mockPage.getNumber()).thenReturn(0);
            when(mockPage.getSize()).thenReturn(20);

            QuizScorePagedListDto result = mapper.toPagedListDto(mockPage);

            assertNotNull(result);
            assertNotNull(result.getItems());
            assertEquals(0, result.getItems().size());
        }

        @Test
        @DisplayName("maps single-element page content to items list")
        void mapsSingleElementContent() {
            LocalDateTime scoreTime = LocalDateTime.of(2024, 7, 4, 9, 0, 0);
            QuizscoreEntity entity = new QuizscoreEntity();
            entity.setScoreTime(scoreTime);
            entity.setScoreUser("SOLO");
            entity.setScore(1);

            when(mockPage.getContent()).thenReturn(List.of(entity));
            when(mockPage.getTotalElements()).thenReturn(1L);
            when(mockPage.getTotalPages()).thenReturn(1);
            when(mockPage.getNumber()).thenReturn(0);
            when(mockPage.getSize()).thenReturn(20);

            QuizScorePagedListDto result = mapper.toPagedListDto(mockPage);

            assertNotNull(result);
            assertEquals(1, result.getItems().size());
            QuizScoreDto item = result.getItems().get(0);
            assertEquals(scoreTime.atOffset(ZoneOffset.UTC), item.getScoreTime());
            assertEquals("SOLO", item.getScoreUser());
            assertEquals(1, item.getScore());
        }

        @Test
        @DisplayName("maps multi-element page content preserving order and field values")
        void mapsMultipleElementsPreservingOrder() {
            LocalDateTime t1 = LocalDateTime.of(2024, 1, 10, 8, 0, 0);
            LocalDateTime t2 = LocalDateTime.of(2024, 2, 20, 9, 0, 0);
            LocalDateTime t3 = LocalDateTime.of(2024, 3, 30, 10, 0, 0);

            QuizscoreEntity e1 = new QuizscoreEntity();
            e1.setScoreTime(t1);
            e1.setScoreUser("USER_A");
            e1.setScore(5);

            QuizscoreEntity e2 = new QuizscoreEntity();
            e2.setScoreTime(t2);
            e2.setScoreUser("USER_B");
            e2.setScore(3);

            QuizscoreEntity e3 = new QuizscoreEntity();
            e3.setScoreTime(t3);
            e3.setScoreUser("USER_C");
            e3.setScore(0);

            when(mockPage.getContent()).thenReturn(List.of(e1, e2, e3));
            when(mockPage.getTotalElements()).thenReturn(3L);
            when(mockPage.getTotalPages()).thenReturn(1);
            when(mockPage.getNumber()).thenReturn(0);
            when(mockPage.getSize()).thenReturn(20);

            QuizScorePagedListDto result = mapper.toPagedListDto(mockPage);

            assertNotNull(result);
            assertEquals(3, result.getItems().size());

            assertEquals(t1.atOffset(ZoneOffset.UTC), result.getItems().get(0).getScoreTime());
            assertEquals("USER_A", result.getItems().get(0).getScoreUser());
            assertEquals(5, result.getItems().get(0).getScore());

            assertEquals(t2.atOffset(ZoneOffset.UTC), result.getItems().get(1).getScoreTime());
            assertEquals("USER_B", result.getItems().get(1).getScoreUser());
            assertEquals(3, result.getItems().get(1).getScore());

            assertEquals(t3.atOffset(ZoneOffset.UTC), result.getItems().get(2).getScoreTime());
            assertEquals("USER_C", result.getItems().get(2).getScoreUser());
            assertEquals(0, result.getItems().get(2).getScore());
        }

        @Test
        @DisplayName("does not cross-map pagination fields (page number not into size, etc.)")
        void doesNotCrossMapPaginationFields() {
            when(mockPage.getContent()).thenReturn(Collections.emptyList());
            when(mockPage.getTotalElements()).thenReturn(100L);
            when(mockPage.getTotalPages()).thenReturn(5);
            when(mockPage.getNumber()).thenReturn(2);
            when(mockPage.getSize()).thenReturn(20);

            QuizScorePagedListDto result = mapper.toPagedListDto(mockPage);

            // Verify no cross-mapping between page, size, totalPages, totalElements
            assertEquals(2, result.getPage());
            assertEquals(20, result.getSize());
            assertEquals(5, result.getTotalPages());
            assertEquals(100L, result.getTotalElements());
        }
    }
}
