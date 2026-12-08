package com.freschesolutions.w1_quiz.sharedstate;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateEntity;
import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateFieldEntity;

@DisplayName("SharedStateEntity Tests")
class SharedStateEntityTest {

    private SharedStateEntity sharedState;

    @BeforeEach
    void setUp() {
        sharedState = new SharedStateEntity();
    }

    @Test
    @DisplayName("Should initialize an empty shared state (unlocked, null fields)")
    void shouldCreateEmptySharedState() {
        assertNotNull(sharedState);
        assertFalse(sharedState.isLocked());
        assertNull(sharedState.getName());
        assertNull(sharedState.getLibraryName());
    }

    // -----------------------
    // Locking / Unlocking
    // -----------------------

    @Test
    @DisplayName("Should lock shared state when unlocked")
    void shouldLockSharedState() {
        boolean result = sharedState.lock("JOB001", "USER1");

        assertTrue(result);
        assertTrue(sharedState.isLocked());
        assertEquals("JOB001", sharedState.getLockingJob());
        assertEquals("USER1", sharedState.getLockingUser());
    }

    @Test
    @DisplayName("Should not lock when already locked")
    void shouldNotLockWhenAlreadyLocked() {
        sharedState.lock("JOB001", "USER1");
        boolean result = sharedState.lock("JOB002", "USER2");

        assertFalse(result);
        assertEquals("JOB001", sharedState.getLockingJob()); // remains unchanged
    }

    @Test
    @DisplayName("Should unlock when locked by same job/user")
    void shouldUnlockBySameJobUser() {
        sharedState.lock("JOB001", "USER1");

        boolean result = sharedState.unlock("JOB001", "USER1");

        assertTrue(result);
        assertFalse(sharedState.isLocked());
        assertNull(sharedState.getLockingJob());
        assertNull(sharedState.getLockingUser());
    }

    @Test
    @DisplayName("Should not unlock when job or user is different")
    void shouldNotUnlockWhenDifferentJobOrUser() {
        sharedState.lock("JOB001", "USER1");

        assertFalse(sharedState.unlock("JOB002", "USER1"));
        assertFalse(sharedState.unlock("JOB001", "USER2"));
        assertTrue(sharedState.isLocked());
    }

    @Test
    @DisplayName("Unlock on already-unlocked shared state should succeed and remain unlocked")
    void shouldUnlockGracefullyWhenAlreadyUnlocked() {
        boolean result = sharedState.unlock("ANYJOB", "ANYUSER");

        assertTrue(result);
        assertFalse(sharedState.isLocked());
    }

    // -----------------------
    // Fields (UDS / multi-field)
    // -----------------------

    @Test
    @DisplayName("Should set and get fields list")
    void shouldSetAndGetFields() {
        SharedStateFieldEntity field = new SharedStateFieldEntity();
        field.setFieldName("FIELD1");

        sharedState.setFields(List.of(field));

        assertEquals(1, sharedState.getFields().size());
        assertEquals("FIELD1", sharedState.getFields().get(0).getFieldName());
    }
}
