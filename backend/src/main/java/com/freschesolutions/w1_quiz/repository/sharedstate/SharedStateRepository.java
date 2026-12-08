package com.freschesolutions.w1_quiz.repository.sharedstate;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateEntity;

/**
 * Repository interface for SharedStateEntity.
 * Provides CRUD operations and custom query methods for shared states.
 */
@Repository
public interface SharedStateRepository extends JpaRepository<SharedStateEntity, Integer> {

    /**
     * Find a shared state by name, library name, and instance ID.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param instanceId The instance ID
     * @return An Optional containing the shared state if found
     */
    Optional<SharedStateEntity> findByNameAndLibraryNameAndInstanceId(
            String name, String libraryName, String instanceId);

    /**
     * Find all shared states in a specific library.
     *
     * @param libraryName The library name
     * @param instanceId The instance ID
     * @return A list of shared states in the specified library
     */
    List<SharedStateEntity> findByLibraryNameAndInstanceId(String libraryName, String instanceId);

    /**
     * Find all shared states of a specific type.
     *
     * @param type The shared state type (*CHAR, *DEC, *LGL)
     * @param instanceId The instance ID
     * @return A list of shared states of the specified type
     */
    List<SharedStateEntity> findByTypeAndInstanceId(String type, String instanceId);

    /**
     * Find all locked shared states.
     *
     * @param instanceId The instance ID
     * @return A list of locked shared states
     */
    List<SharedStateEntity> findByIsLockedTrueAndInstanceId(String instanceId);
}
