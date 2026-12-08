package com.freschesolutions.w1_quiz.sharedstate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateEntity;
import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateFieldEntity;
import com.freschesolutions.w1_quiz.exception.sharedstate.SharedStateLockedException;
import com.freschesolutions.w1_quiz.exception.sharedstate.SharedStateNotFoundException;
import com.freschesolutions.w1_quiz.repository.sharedstate.SharedStateFieldRepository;
import com.freschesolutions.w1_quiz.repository.sharedstate.SharedStateRepository;
import com.freschesolutions.w1_quiz.service.sharedstate.SharedStateService;
import com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateFieldDefinition;
import com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateTypeHelper;
import com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateValidationHelper;

@ExtendWith(MockitoExtension.class)
@DisplayName("SharedStateService Tests (Cleaned)")
class SharedStateServiceTest {

    @Mock
    private SharedStateRepository sharedStateRepository;

    @Mock
    private SharedStateFieldRepository fieldRepository;

    @Mock
    private SharedStateTypeHelper typeHelper;

    @Mock
    private SharedStateValidationHelper validationHelper;

    @InjectMocks
    private SharedStateService sharedStateService;

    private SharedStateEntity testSharedState;
    private SharedStateFieldEntity testField;
    private String instanceId = "SYSTEM";

    @BeforeEach
    void setUp() {
        // Set instanceId field using Spring's ReflectionTestUtils since @Value doesn't work with @InjectMocks
        ReflectionTestUtils.setField(sharedStateService, "instanceId", instanceId);

        testSharedState = new SharedStateEntity();
        testSharedState.setSharedStateId(1);
        testSharedState.setName("TESTDA");
        testSharedState.setLibraryName("TESTLIB");
        testSharedState.setType("*CHAR");
        testSharedState.setLength(50);
        testSharedState.setLocked(false);
        testSharedState.setInstanceId(instanceId);

        testField = new SharedStateFieldEntity();
        testField.setFieldId(1);
        testField.setSharedState(testSharedState);
        testField.setFieldName("VALUE");
        testField.setFieldType("*CHAR");
        testField.setFieldLength(50);
        testField.setFieldValue("TestValue");
    }

    // ---------------------------------------------------------
    // FIND
    // ---------------------------------------------------------

    @Test
    @DisplayName("Should find shared state or throw exception")
    void shouldFindSharedState() {
        when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                .thenReturn(Optional.of(testSharedState));

        SharedStateEntity result = sharedStateService.findSharedState("TESTDA", "TESTLIB");

        assertEquals("TESTDA", result.getName());
        assertEquals("TESTLIB", result.getLibraryName());
    }

    @Test
    @DisplayName("Should throw when shared state not found")
    void shouldThrowSharedStateNotFound() {
        when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("X", "TESTLIB", instanceId))
                .thenReturn(Optional.empty());

        assertThrows(SharedStateNotFoundException.class, () -> sharedStateService.findSharedState("X", "TESTLIB"));
    }

    // ---------------------------------------------------------
    // RETRIEVE
    // ---------------------------------------------------------

    @Nested
    @DisplayName("Retrieve")
    class Retrieve {

        @Test
        @DisplayName("Should retrieve CHAR value")
        void retrieveChar() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(fieldRepository.findBySharedState_SharedStateId(1)).thenReturn(List.of(testField));
            when(typeHelper.convertStringToValue("TestValue", "*CHAR")).thenReturn("TestValue");

            Object result = sharedStateService.retrieveSharedState("TESTDA", "TESTLIB");

            assertEquals("TestValue", result);
        }

        @Test
        @DisplayName("Should retrieve DEC value")
        void retrieveDec() {
            testSharedState.setType("*DEC");
            testField.setFieldType("*DEC");
            testField.setFieldValue("0000123.45");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(fieldRepository.findBySharedState_SharedStateId(1)).thenReturn(List.of(testField));
            when(typeHelper.convertStringToValue("0000123.45", "*DEC")).thenReturn(new BigDecimal("123.45"));

            Object result = sharedStateService.retrieveSharedState("TESTDA", "TESTLIB");

            assertEquals(new BigDecimal("123.45"), result);
        }

        @Test
        @DisplayName("Should retrieve specific field in multi-field shared state")
        void retrieveSpecificField() {
            SharedStateFieldEntity custom = new SharedStateFieldEntity();
            custom.setFieldName("CUSTOM");
            custom.setFieldType("*CHAR");
            custom.setFieldValue("ABC");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(fieldRepository.findBySharedState_SharedStateId(1)).thenReturn(List.of(custom));
            when(typeHelper.convertStringToValue("ABC", "*CHAR")).thenReturn("ABC");

            Object result = sharedStateService.retrieveSharedState("TESTDA", "TESTLIB", "CUSTOM");

            assertEquals("ABC", result);
        }
    }

    // ---------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------

    @Nested
    @DisplayName("Create")
    class Create {

        @Test
        @DisplayName("Should create CHAR shared state")
        void createChar() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("NEWDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.empty());
            when(sharedStateRepository.existsById(1)).thenReturn(true);
            when(typeHelper.convertValueToString("Hello", "*CHAR")).thenReturn("Hello");
            when(typeHelper.setStringValue("Hello", 50))
                    .thenReturn("Hello                                             ");
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);
            when(fieldRepository.save(any())).thenReturn(testField);

            SharedStateEntity result =
                    sharedStateService.createSharedState("NEWDA", "TESTLIB", "*CHAR", 50, null, "Hello", "USER1");

            assertNotNull(result);
            verify(typeHelper).setStringValue("Hello", 50);
        }

        @Test
        @DisplayName("Should create DEC shared state")
        void createDec() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("NEWDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.empty());
            when(sharedStateRepository.existsById(1)).thenReturn(true);
            when(typeHelper.convertValueToString(new BigDecimal("123.45"), "*DEC"))
                    .thenReturn("123.45");
            when(typeHelper.setDecimalValue(new BigDecimal("123.45"), 10, 2)).thenReturn("0000123.45");
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);
            when(fieldRepository.save(any())).thenReturn(testField);

            SharedStateEntity result = sharedStateService.createSharedState(
                    "NEWDA", "TESTLIB", "*DEC", 10, 2, new BigDecimal("123.45"), "USER1");

            verify(typeHelper).setDecimalValue(new BigDecimal("123.45"), 10, 2);
            assertNotNull(result);
        }

        @Test
        @DisplayName("Should return existing shared state")
        void returnExisting() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));

            SharedStateEntity result =
                    sharedStateService.createSharedState("TESTDA", "TESTLIB", "*CHAR", 50, null, "X", "USER1");

            assertEquals("TESTDA", result.getName());
            verify(sharedStateRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create multi-field shared state")
        void createMultiField() {
            List<SharedStateFieldDefinition> fields = List.of(
                    new SharedStateFieldDefinition("F1", "*CHAR", 10, null, "A"),
                    new SharedStateFieldDefinition("F2", "*DEC", 10, 2, new BigDecimal("10")));

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("NEWDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.empty());
            when(sharedStateRepository.existsById(1)).thenReturn(true);
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);
            when(fieldRepository.save(any())).thenReturn(testField);
            when(typeHelper.convertValueToString(any(), anyString())).thenReturn("X");
            when(typeHelper.setStringValue(anyString(), anyInt())).thenReturn("XXXXXXXXXX");
            when(typeHelper.setDecimalValue(any(), anyInt(), anyInt())).thenReturn("00000010.00");

            SharedStateEntity result = sharedStateService.createSharedState("NEWDA", "TESTLIB", fields, "USER1");

            assertNotNull(result);
            verify(fieldRepository, times(2)).save(any());
        }
    }

    // ---------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------

    @Nested
    @DisplayName("Update")
    class Update {

        @Test
        @DisplayName("Should update simple shared state value")
        void updateSimple() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(sharedStateRepository.existsById(1)).thenReturn(true);
            when(fieldRepository.findBySharedState_SharedStateId(1)).thenReturn(List.of(testField));

            when(typeHelper.convertValueToString("New", "*CHAR")).thenReturn("New");
            when(typeHelper.setStringValue("New", 50)).thenReturn("New                                              ");
            when(fieldRepository.save(any())).thenReturn(testField);
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);

            SharedStateEntity result = sharedStateService.updateSharedState("TESTDA", "TESTLIB", "New", "USER1");

            assertNotNull(result);
            verify(fieldRepository).save(any());
        }

        @Test
        @DisplayName("Should not update when locked by another user")
        void shouldNotUpdateLocked() {
            testSharedState.setLocked(true);
            testSharedState.setLockingUser("OTHER");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));

            assertThrows(
                    SharedStateLockedException.class,
                    () -> sharedStateService.updateSharedState("TESTDA", "TESTLIB", "X", "USER1"));

            verify(fieldRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should update specific field in multi field shared state")
        void updateSpecificField() {
            SharedStateFieldEntity custom = new SharedStateFieldEntity();
            custom.setFieldName("CUSTOM");
            custom.setFieldType("*CHAR");
            custom.setFieldLength(20);
            custom.setFieldValue("OLD");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(fieldRepository.findBySharedState_SharedStateId(1)).thenReturn(List.of(custom));
            when(typeHelper.convertValueToString("NEW", "*CHAR")).thenReturn("NEW");
            when(typeHelper.setStringValue("NEW", 20)).thenReturn("NEW                 ");
            when(fieldRepository.save(any())).thenReturn(custom);
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);

            SharedStateEntity result = sharedStateService.updateField("TESTDA", "TESTLIB", "CUSTOM", "NEW", "USER1");

            assertNotNull(result);
            verify(fieldRepository).save(any());
        }
    }

    // ---------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------

    @Nested
    @DisplayName("Delete")
    class Delete {

        @Test
        @DisplayName("Should delete unlocked shared state")
        void deleteUnlocked() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));

            sharedStateService.deleteSharedState("TESTDA", "TESTLIB", "USER1");

            verify(fieldRepository).deleteBySharedState_SharedStateId(1);
            verify(sharedStateRepository).delete(testSharedState);
        }

        @Test
        @DisplayName("Should not delete when locked by another user")
        void deleteLockedByOther() {
            testSharedState.setLocked(true);
            testSharedState.setLockingUser("X");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));

            assertThrows(
                    SharedStateLockedException.class,
                    () -> sharedStateService.deleteSharedState("TESTDA", "TESTLIB", "USER1"));

            verify(sharedStateRepository, never()).delete(any());
        }
    }

    // ---------------------------------------------------------
    // LOCK / UNLOCK
    // ---------------------------------------------------------

    @Nested
    @DisplayName("Lock")
    class Lock {

        @Test
        @DisplayName("Should lock unlocked shared state")
        void lock() {
            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);

            SharedStateEntity result = sharedStateService.lockSharedState("TESTDA", "TESTLIB", "JOB1", "USER1");

            assertNotNull(result);
        }

        @Test
        @DisplayName("Should reject lock when already locked")
        void rejectLock() {
            testSharedState.setLocked(true);
            testSharedState.setLockingUser("OTHER");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));

            assertThrows(
                    SharedStateLockedException.class,
                    () -> sharedStateService.lockSharedState("TESTDA", "TESTLIB", "JOB1", "USER1"));
        }

        @Test
        @DisplayName("Should unlock when same user/job")
        void unlock() {
            testSharedState.setLocked(true);
            testSharedState.setLockingJob("JOB1");
            testSharedState.setLockingUser("USER1");

            when(sharedStateRepository.findByNameAndLibraryNameAndInstanceId("TESTDA", "TESTLIB", instanceId))
                    .thenReturn(Optional.of(testSharedState));
            when(sharedStateRepository.save(any())).thenReturn(testSharedState);

            SharedStateEntity result = sharedStateService.unlockSharedState("TESTDA", "TESTLIB", "JOB1", "USER1");

            assertNotNull(result);
        }
    }
}
