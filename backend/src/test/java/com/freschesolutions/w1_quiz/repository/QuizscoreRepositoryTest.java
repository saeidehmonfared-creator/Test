package com.freschesolutions.w1_quiz.repository;

/*
 * Method inventory for QuizscoreRepository:
 *   1. findByScoreUser(String scoreUser, Pageable pageable)  [CUSTOM-JPQL]
 *
 * CUSTOM METHOD COUNT: 1
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.freschesolutions.w1_quiz.config.TestJpaConfig;
import com.freschesolutions.w1_quiz.entity.QuizscoreEntity;
import com.freschesolutions.w1_quiz.entity.QuizscoreEntityId;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class QuizscoreRepositoryTest {
    @Autowired
    TestEntityManager testEntityManager;

    @Autowired
    QuizscoreRepository repository;

    // ---------------------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------------------

    private QuizscoreEntity buildEntity(LocalDateTime scoreTime, String scoreUser, int score) {
        QuizscoreEntity entity = new QuizscoreEntity();
        entity.setScoreTime(scoreTime);
        entity.setScoreUser(scoreUser);
        entity.setScore(score);
        return entity;
    }

    // ---------------------------------------------------------------------------
    // Step 1: Entity Persistence Smoke Test
    // ---------------------------------------------------------------------------

    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveEntity_whenAllFieldsAreValid")
        void shouldPersistAndRetrieveEntity_whenAllFieldsAreValid() {
            LocalDateTime scoreTime = LocalDateTime.of(2024, 6, 1, 9, 0, 0);
            String scoreUser = "USER1";
            int score = 5;

            QuizscoreEntity entity = buildEntity(scoreTime, scoreUser, score);
            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            QuizscoreEntityId id = new QuizscoreEntityId();
            id.setScoreTime(scoreTime);
            id.setScoreUser(scoreUser);

            QuizscoreEntity found = testEntityManager.find(QuizscoreEntity.class, id);

            assertNotNull(found, "Entity should be found after persist");
            assertEquals(scoreTime, found.getScoreTime(), "scoreTime should match");
            assertEquals(scoreUser, found.getScoreUser(), "scoreUser should match");
            assertEquals(score, found.getScore(), "score should match");
        }
    }

    // ---------------------------------------------------------------------------
    // Step 2: Custom Method Tests — findByScoreUser [CUSTOM-JPQL]
    // ---------------------------------------------------------------------------

    @Nested
    @DisplayName("FindByScoreUserTest")
    class FindByScoreUserTest {
        @Test
        @DisplayName("shouldReturnMatchingPage_whenScoreUserMatchesExistingRecord")
        void shouldReturnMatchingPage_whenScoreUserMatchesExistingRecord() {
            LocalDateTime time1 = LocalDateTime.of(2024, 1, 10, 8, 0, 0);
            LocalDateTime time2 = LocalDateTime.of(2024, 1, 10, 9, 0, 0);

            testEntityManager.persist(buildEntity(time1, "USER1", 3));
            testEntityManager.persist(buildEntity(time2, "USER2", 7));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<QuizscoreEntity> result = repository.findByScoreUser("USER1", PageRequest.of(0, 10));

            assertEquals(1, result.getTotalElements(), "Should return exactly one matching record");
            assertEquals("USER1", result.getContent().get(0).getScoreUser());
        }

        @Test
        @DisplayName("shouldReturnAllRecords_whenScoreUserIsNull")
        void shouldReturnAllRecords_whenScoreUserIsNull() {
            LocalDateTime time1 = LocalDateTime.of(2024, 2, 15, 10, 0, 0);
            LocalDateTime time2 = LocalDateTime.of(2024, 2, 15, 11, 0, 0);

            testEntityManager.persist(buildEntity(time1, "USER1", 1));
            testEntityManager.persist(buildEntity(time2, "USER2", 2));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<QuizscoreEntity> result = repository.findByScoreUser(null, PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements(), "Should return all records when scoreUser is null");
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenNoRecordMatchesScoreUser")
        void shouldReturnEmptyPage_whenNoRecordMatchesScoreUser() {
            LocalDateTime time1 = LocalDateTime.of(2024, 3, 20, 14, 0, 0);

            testEntityManager.persist(buildEntity(time1, "USER1", 4));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<QuizscoreEntity> result = repository.findByScoreUser("USER2", PageRequest.of(0, 10));

            assertTrue(result.isEmpty(), "Should return empty page when no record matches the given scoreUser");
        }

        @Test
        @DisplayName("shouldRespectPageSize_whenMultipleMatchingRecordsExist")
        void shouldRespectPageSize_whenMultipleMatchingRecordsExist() {
            LocalDateTime time1 = LocalDateTime.of(2024, 4, 5, 8, 0, 0);
            LocalDateTime time2 = LocalDateTime.of(2024, 4, 5, 9, 0, 0);
            LocalDateTime time3 = LocalDateTime.of(2024, 4, 5, 10, 0, 0);

            testEntityManager.persist(buildEntity(time1, "USER1", 1));
            testEntityManager.persist(buildEntity(time2, "USER1", 2));
            testEntityManager.persist(buildEntity(time3, "USER1", 3));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<QuizscoreEntity> resultPage0 = repository.findByScoreUser("USER1", PageRequest.of(0, 2));

            assertEquals(3, resultPage0.getTotalElements(), "Total elements should be 3");
            assertEquals(2, resultPage0.getContent().size(), "Page 0 should contain 2 records");
        }
    }

    // ---------------------------------------------------------------------------
    // Step 3: Verification — @Nested count (excluding EntityPersistenceTest) = 1
    //         Matches CUSTOM METHOD COUNT: 1  ✓
    // ---------------------------------------------------------------------------
}
