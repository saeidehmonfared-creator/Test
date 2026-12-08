package com.freschesolutions.w1_quiz.repository.sharedstate;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateEntity;
import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateFieldEntity;

/**
 * Repository interface for SharedStateFieldEntity.
 * Provides CRUD operations and custom query methods for shared state fields.
 */
@Repository
public interface SharedStateFieldRepository extends JpaRepository<SharedStateFieldEntity, Integer> {

    /**
     * Find all fields for a specific shared state.
     *
     * @param sharedState The shared state entity
     * @return A list of fields for the shared state
     */
    List<SharedStateFieldEntity> findBySharedState(SharedStateEntity sharedState);

    /**
     * Find all fields for a specific shared state ID.
     *
     * @param sharedStateId The ID of the shared state
     * @return A list of fields for the shared state
     */
    List<SharedStateFieldEntity> findBySharedState_SharedStateId(Integer sharedStateId);

    /**
     * Find a specific field in a shared state.
     *
     * @param sharedState The shared state entity
     * @param fieldName The name of the field
     * @return An Optional containing the field if found
     */
    Optional<SharedStateFieldEntity> findBySharedStateAndFieldName(SharedStateEntity sharedState, String fieldName);

    /**
     * Find a specific field in a shared state by ID.
     *
     * @param sharedStateId The ID of the shared state
     * @param fieldName The name of the field
     * @return An Optional containing the field if found
     */
    Optional<SharedStateFieldEntity> findBySharedState_SharedStateIdAndFieldName(
            Integer sharedStateId, String fieldName);

    /**
     * Delete all fields for a specific shared state.
     *
     * @param sharedState The shared state entity
     */
    void deleteBySharedState(SharedStateEntity sharedState);

    /**
     * Delete all fields for a specific shared state ID.
     *
     * @param sharedStateId The ID of the shared state
     */
    void deleteBySharedState_SharedStateId(Integer sharedStateId);
}
