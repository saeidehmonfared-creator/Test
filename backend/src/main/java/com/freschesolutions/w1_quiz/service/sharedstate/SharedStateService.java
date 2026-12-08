package com.freschesolutions.w1_quiz.service.sharedstate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateEntity;
import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateFieldEntity;
import com.freschesolutions.w1_quiz.exception.sharedstate.SharedStateFieldNotFoundException;
import com.freschesolutions.w1_quiz.exception.sharedstate.SharedStateLockedException;
import com.freschesolutions.w1_quiz.exception.sharedstate.SharedStateNotFoundException;
import com.freschesolutions.w1_quiz.repository.sharedstate.SharedStateFieldRepository;
import com.freschesolutions.w1_quiz.repository.sharedstate.SharedStateRepository;
import com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateFieldDefinition;
import com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateTypeHelper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Service class for shared state operations.
 * Provides a unified API (currently limited to SIMPLE shared states only).
 *
 * Core operations that map to RPG commands:
 * - retrieve (rtv): findSharedState, retrieveSharedState
 * - create (crt): createSharedState - A unified method that handles all shared state types
 * - change (chg): updateSharedState
 * - delete (dlt): deleteSharedState
 *
 * This service uses a single unified createSharedState method that handles all data types
 * (*CHAR, *DEC, *LGL) instead of having separate type-specific methods. The method accepts
 * an Object value parameter and automatically handles the appropriate conversions based on
 * the specified shared state type.
 *
 * Usage examples:
 * - For character data: createSharedState(name, library, "*CHAR", length, null, stringValue, user)
 * - For decimal data: createSharedState(name, library, "*DEC", length, 2, new BigDecimal("123.45"), user)
 * - For logical data: createSharedState(name, library, "*LGL", 1, null, true, user)
 *
 * Note: The decimals parameter is stored at the FIELD level, not at the SHARED_STATE level.
 * This allows structured shared states to have different decimal precision for each field.
 */
@Service
@Slf4j
public class SharedStateService {

    @Autowired
    private SharedStateRepository sharedStateRepository;

    @Autowired
    private SharedStateFieldRepository fieldRepository;

    @Autowired
    private SharedStateTypeHelper typeHelper;

    @Autowired
    private com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateValidationHelper validationHelper;

    @Getter
    @Value("${application.metrics.instance-id:SYSTEM}")
    private String instanceId;

    /**
     * Find a shared state by name and library (rtv).
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @return The shared state if found
     * @throws SharedStateNotFoundException if the shared state is not found
     */
    public SharedStateEntity findSharedState(String name, String libraryName) {
        return sharedStateRepository
                .findByNameAndLibraryNameAndInstanceId(name, libraryName, instanceId)
                .orElseThrow(
                        () -> new SharedStateNotFoundException("Shared state not found: " + libraryName + "/" + name));
    }

    /**
     * Check if a shared state exists (rtv).
     * Works for both simple and multi-field shared states.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @return true if the shared state exists, false otherwise
     */
    public boolean sharedStateExists(String name, String libraryName) {
        return sharedStateRepository
                .findByNameAndLibraryNameAndInstanceId(name, libraryName, instanceId)
                .isPresent();
    }

    /**
     * Get the value of a shared state (rtv).
     * For simple shared states, returns the value of the VALUE field.
     * For multi-field shared states, returns a Map of field name -> field value.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @return The value of the shared state (Object for simple)
     * @throws SharedStateNotFoundException if the shared state is not found
     */
    public Object retrieveSharedState(String name, String libraryName) {
        SharedStateEntity sharedState = findSharedState(name, libraryName);

        List<SharedStateFieldEntity> fields =
                fieldRepository.findBySharedState_SharedStateId(sharedState.getSharedStateId());
        validateIsSimpleSharedState(fields);

        SharedStateFieldEntity valueField = fields.get(0);
        String rawValue = valueField.getFieldValue();

        return typeHelper.convertStringToValue(rawValue, sharedState.getType());
    }

    /**
     * Get the value of a specific field in a shared state (rtv).
     * This method retrieves a named field from a multi-field shared state.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param fieldName The name of the field to retrieve
     * @return The value of the field (String, BigDecimal, or Boolean based on field type)
     * @throws SharedStateNotFoundException if the shared state is not found
     * @throws SharedStateFieldNotFoundException if the field is not found
     */
    public Object retrieveSharedState(String name, String libraryName, String fieldName) {
        // Validate inputs
        validationHelper.validateBasicParameters(name, libraryName, null);
        validationHelper.validateFieldName(fieldName);

        // Find the shared state
        SharedStateEntity sharedState = findSharedState(name, libraryName);

        // Find all fields
        List<SharedStateFieldEntity> fields =
                fieldRepository.findBySharedState_SharedStateId(sharedState.getSharedStateId());

        // Find the specific field
        SharedStateFieldEntity field = fields.stream()
                .filter(f -> fieldName.equalsIgnoreCase(f.getFieldName()))
                .findFirst()
                .orElseThrow(() -> new SharedStateFieldNotFoundException(
                        "Field not found: " + fieldName + " in shared state: " + libraryName + "/" + name));

        // Get and convert the field value based on its type
        String rawValue = field.getFieldValue();

        return typeHelper.convertStringToValue(rawValue, field.getFieldType());
    }

    /**
     * Create a new shared state (crt).
     * This unified method handles all shared state types (*CHAR, *DEC, *LGL).
     * It automatically handles the appropriate conversions based on the value parameter and shared state type.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param type The type of the shared state (*CHAR, *DEC, *LGL)
     * @param length The length of the shared state
     * @param decimals The number of decimal places (for *DEC type)
     * @param value The initial value of the shared state (String, BigDecimal, Boolean, or Number)
     * @param userName The user creating the shared state
     * @return The created shared state
     * @throws IllegalArgumentException if the parameters are invalid
     *
     * Examples:
     * - createSharedState("MYCHAR", "MYLIB", "*CHAR", 10, null, "Hello", "USER")
     * - createSharedState("MYDEC", "MYLIB", "*DEC", 10, 2, new BigDecimal("123.45"), "USER")
     * - createSharedState("MYLGL", "MYLIB", "*LGL", 1, null, true, "USER")
     */
    @Transactional
    public SharedStateEntity createSharedState(
            String name,
            String libraryName,
            String type,
            Integer length,
            Integer decimals,
            Object value,
            String userName) {

        // --- Basic safety validations ---
        validationHelper.validateBasicParameters(name, libraryName, userName);
        validationHelper.validateType(type);
        validationHelper.validateLength(length);

        // Type-specific validations
        if (SharedStateTypeHelper.TYPE_DEC.equals(type)) {
            validationHelper.validateDecimals(decimals);
        }

        if (SharedStateTypeHelper.TYPE_LGL.equals(type)) {
            validationHelper.validateLogicalLength(length);
        }

        if (sharedStateExists(name, libraryName)) {
            log.warn("Shared state already exists: {}/{}", libraryName, name);
            return findSharedState(name, libraryName);
        }

        // Convert value to appropriate string representation based on type
        String stringValue = typeHelper.convertValueToString(value, type);

        SharedStateEntity sharedState = SharedStateEntity.builder()
                .name(name)
                .libraryName(libraryName)
                .type(type)
                .length(length)
                .creationDate(LocalDateTime.now())
                .creationUser(userName)
                .lastModified(LocalDateTime.now())
                .lastModifiedUser(userName)
                .isLocked(false)
                .isShared(true)
                .instanceId(instanceId)
                .build();

        sharedState = sharedStateRepository.save(sharedState);

        // Enforce integrity at service layer (no FK in DB):
        // Ensure parent exists before inserting child rows.
        ensureSharedStateExists(sharedState.getSharedStateId());

        // TODO: For multi-field support, check total field lengths <= shared state capacity
        String formattedValue = formatValueByType(type, stringValue, length, decimals);

        SharedStateFieldEntity valueField = new SharedStateFieldEntity();
        valueField.setSharedState(sharedState);
        valueField.setFieldName("VALUE");
        valueField.setFieldType(type);
        valueField.setFieldLength(length);
        valueField.setFieldDecimals(decimals);
        valueField.setFieldValue(formattedValue);
        valueField.setLastModified(LocalDateTime.now());
        valueField.setLastModifiedUser(userName);

        fieldRepository.save(valueField);

        return sharedState;
    }

    /**
     * Create a new multi-field shared state (crt).
     * This method allows creating a shared state with multiple named fields, each with its own type, length, and value.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param fields List of field definitions for the shared state
     * @param userName The user creating the shared state
     * @return The created shared state
     * @throws IllegalArgumentException if the parameters are invalid
     *
     * Example:
     * <pre>
     * List&lt;SharedStateFieldDefinition&gt; fields = Arrays.asList(
     *     new SharedStateFieldDefinition("CUSTNO", "*DEC", 10, 0, new BigDecimal("12345")),
     *     new SharedStateFieldDefinition("CUSTNAME", "*CHAR", 30, null, "John Doe"),
     *     new SharedStateFieldDefinition("ACTIVE", "*LGL", 1, null, true)
     * );
     * createSharedState("CUSTDATA", "MYLIB", fields, "USER");
     * </pre>
     */
    @Transactional
    public SharedStateEntity createSharedState(
            String name, String libraryName, List<SharedStateFieldDefinition> fields, String userName) {
        // Validate inputs
        validationHelper.validateBasicParameters(name, libraryName, userName);

        if (fields == null || fields.isEmpty()) {
            throw new IllegalArgumentException("Field definitions cannot be null or empty");
        }

        if (sharedStateExists(name, libraryName)) {
            log.warn("Shared state already exists: {}/{}", libraryName, name);
            return findSharedState(name, libraryName);
        }

        // Calculate total length from all fields
        int totalLength = fields.stream()
                .mapToInt(f -> f.getFieldLength() != null ? f.getFieldLength() : 0)
                .sum();

        // Create the shared state entity
        SharedStateEntity sharedState = SharedStateEntity.builder()
                .name(name)
                .libraryName(libraryName)
                .type("*CHAR") // Multi-field shared states use CHAR as container type
                .length(totalLength)
                .creationDate(LocalDateTime.now())
                .creationUser(userName)
                .lastModified(LocalDateTime.now())
                .lastModifiedUser(userName)
                .isLocked(false)
                .isShared(true)
                .instanceId(instanceId)
                .build();

        sharedState = sharedStateRepository.save(sharedState);

        // Enforce integrity at service layer (no FK in DB):
        // Ensure parent exists before inserting child rows.
        ensureSharedStateExists(sharedState.getSharedStateId());

        // Create all field entities
        int offset = 0;
        for (SharedStateFieldDefinition fieldDef : fields) {
            // Validate field definition
            validationHelper.validateFieldName(fieldDef.getFieldName());
            validationHelper.validateType(fieldDef.getFieldType());
            validationHelper.validateLength(fieldDef.getFieldLength());

            if (SharedStateTypeHelper.TYPE_DEC.equals(fieldDef.getFieldType())) {
                validationHelper.validateDecimals(fieldDef.getFieldDecimals());
            }

            if (SharedStateTypeHelper.TYPE_LGL.equals(fieldDef.getFieldType())) {
                validationHelper.validateLogicalLength(fieldDef.getFieldLength());
            }

            // Convert and format the field value
            String stringValue = typeHelper.convertValueToString(fieldDef.getValue(), fieldDef.getFieldType());
            String formattedValue = formatValueByType(
                    fieldDef.getFieldType(), stringValue, fieldDef.getFieldLength(), fieldDef.getFieldDecimals());

            // Create and save the field entity
            SharedStateFieldEntity fieldEntity = new SharedStateFieldEntity();
            fieldEntity.setSharedState(sharedState);
            fieldEntity.setFieldName(fieldDef.getFieldName());
            fieldEntity.setFieldType(fieldDef.getFieldType());
            fieldEntity.setFieldLength(fieldDef.getFieldLength());
            fieldEntity.setFieldDecimals(fieldDef.getFieldDecimals());
            fieldEntity.setFieldOffset(offset);
            fieldEntity.setFieldValue(formattedValue);
            fieldEntity.setLastModified(LocalDateTime.now());
            fieldEntity.setLastModifiedUser(userName);

            fieldRepository.save(fieldEntity);

            offset += fieldDef.getFieldLength();
        }

        return sharedState;
    }

    /**
     * Validates that the user can modify the shared state.
     * Checks if the shared state is locked and if so, whether the user is the one who locked it.
     *
     * @param sharedState The shared state to validate
     * @param userName The user attempting the modification
     * @throws SharedStateLockedException if the shared state is locked by another user/job
     */
    private void validateUserCanModify(SharedStateEntity sharedState, String userName) {
        if (sharedState.isLocked()) {
            String lockingUser = sharedState.getLockingUser();
            if (!Objects.equals(userName, lockingUser)) {
                throw new SharedStateLockedException("Shared state is locked by " + lockingUser);
            }
        }
    }

    /**
     * Update the value of a shared state (chg).
     * For simple shared states, updates the VALUE field.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param value The new value
     * @param userName The user making the change
     * @return The updated shared state
     * @throws SharedStateNotFoundException if the shared state is not found
     * @throws SharedStateLockedException if the shared state is locked by another user/job
     */
    @Transactional
    public SharedStateEntity updateSharedState(String name, String libraryName, Object value, String userName) {
        SharedStateEntity sharedState = findSharedState(name, libraryName);

        validateUserCanModify(sharedState, userName);

        List<SharedStateFieldEntity> fields =
                fieldRepository.findBySharedState_SharedStateId(sharedState.getSharedStateId());
        validateIsSimpleSharedState(fields);

        SharedStateFieldEntity valueField = fields.get(0);

        // Convert value to appropriate string representation based on type
        String stringValue = typeHelper.convertValueToString(value, sharedState.getType());

        String formattedValue = formatValueByType(
                sharedState.getType(), stringValue, valueField.getFieldLength(), valueField.getFieldDecimals());

        // Enforce integrity at service layer (no FK in DB):
        // Ensure parent still exists before updating child row.
        ensureSharedStateExists(sharedState.getSharedStateId());

        valueField.updateValue(formattedValue, userName);
        fieldRepository.save(valueField);

        sharedState.setLastModified(LocalDateTime.now());
        sharedState.setLastModifiedUser(userName);

        return sharedStateRepository.save(sharedState);
    }

    /**
     * Delete a shared state (dlt).
     * Works for both simple and multi-field shared states.
     * Validates that the shared state is not locked by another user before deletion.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param userName The user attempting to delete the shared state
     * @throws SharedStateNotFoundException if the shared state is not found
     * @throws SharedStateLockedException if the shared state is locked by another user
     */
    @Transactional
    public void deleteSharedState(String name, String libraryName, String userName) {
        validationHelper.validateBasicParameters(name, libraryName, userName);

        SharedStateEntity sharedState = findSharedState(name, libraryName);

        // Validate user can delete (check if locked by another user)
        validateUserCanModify(sharedState, userName);

        // Enforce integrity at service layer (no FK/cascade in DB):
        // Delete children first, then parent.
        fieldRepository.deleteBySharedState_SharedStateId(sharedState.getSharedStateId());
        sharedStateRepository.delete(sharedState);
    }

    /**
     * Helper method to format values based on shared state type.
     */
    private String formatValueByType(String type, String value, Integer length, Integer decimals) {
        if (value == null) {
            value = "";
        }

        switch (type) {
            case "*CHAR":
                return typeHelper.setStringValue(value, length);
            case "*DEC":
                int dec = (decimals == null ? 0 : decimals);
                try {
                    BigDecimal decValue = new BigDecimal(value);
                    return typeHelper.setDecimalValue(decValue, length, dec);
                } catch (NumberFormatException e) {
                    return typeHelper.setDecimalValue(BigDecimal.ZERO, length, dec);
                }
            case "*LGL":
                boolean boolValue = "1".equals(value) || "true".equalsIgnoreCase(value);
                return typeHelper.setBooleanValue(boolValue);
            default:
                return value;
        }
    }

    /**
     * Lock a shared state for exclusive access.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param jobName The name of the job locking the shared state
     * @param userName The name of the user locking the shared state
     * @return The locked shared state
     * @throws SharedStateNotFoundException if the shared state is not found
     * @throws SharedStateLockedException if the shared state is already locked
     */
    @Transactional
    public SharedStateEntity lockSharedState(String name, String libraryName, String jobName, String userName) {
        SharedStateEntity sharedState = findSharedState(name, libraryName);

        if (!sharedState.lock(jobName, userName)) {
            throw new SharedStateLockedException("Shared state is already locked by " + sharedState.getLockingUser());
        }

        return sharedStateRepository.save(sharedState);
    }

    /**
     * Unlock a shared state.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param jobName The name of the job unlocking the shared state
     * @param userName The name of the user unlocking the shared state
     * @return The unlocked shared state
     * @throws SharedStateNotFoundException if the shared state is not found
     * @throws SharedStateLockedException if the shared state is locked by another user/job
     */
    @Transactional
    public SharedStateEntity unlockSharedState(String name, String libraryName, String jobName, String userName) {
        SharedStateEntity sharedState = findSharedState(name, libraryName);

        if (!sharedState.unlock(jobName, userName)) {
            throw new SharedStateLockedException("Shared state is locked by " + sharedState.getLockingUser());
        }

        return sharedStateRepository.save(sharedState);
    }

    /**
     * Find all shared states.
     *
     * @return A list of all shared states
     */
    public List<SharedStateEntity> findAllSharedStates() {
        return sharedStateRepository.findAll();
    }

    /**
     * Validation helper for simple shared states.
     *
     * @param fields The list of fields to validate
     * @throws IllegalStateException if the shared state is not a simple shared state
     */
    public void validateIsSimpleSharedState(List<SharedStateFieldEntity> fields) {
        if (fields.size() != 1 || !"VALUE".equalsIgnoreCase(fields.get(0).getFieldName())) {
            throw new IllegalStateException("Operation supports only simple shared states (one field named 'VALUE').");
        }
    }

    /**
     * Get the VALUE field from a simple shared state.
     *
     * @param sharedStateId The ID of the shared state
     * @return The VALUE field
     * @throws IllegalStateException if the shared state is not a simple shared state
     */
    public SharedStateFieldEntity getValueField(Integer sharedStateId) {
        List<SharedStateFieldEntity> fields = fieldRepository.findBySharedState_SharedStateId(sharedStateId);
        validateIsSimpleSharedState(fields);
        return fields.get(0);
    }

    /**
     * Update a specific field in a shared state.
     * This method is designed for shared states with named fields, not simple shared states.
     * For simple shared states (with only a VALUE field), use updateSharedState instead.
     *
     * @param sharedStateName The name of the shared state
     * @param libraryName The library name of the shared state
     * @param fieldName The name of the field to update
     * @param fieldValue The new value (can be String, BigDecimal, Boolean, or Number)
     * @param userName The user making the change
     * @return The updated shared state
     * @throws SharedStateNotFoundException if the shared state is not found
     * @throws SharedStateFieldNotFoundException if the field is not found
     * @throws SharedStateLockedException if the shared state is locked by another user/job
     */
    @Transactional
    public SharedStateEntity updateField(
            String sharedStateName, String libraryName, String fieldName, Object fieldValue, String userName) {
        // 1. Validate inputs
        validationHelper.validateBasicParameters(sharedStateName, libraryName, userName);
        validationHelper.validateFieldName(fieldName);

        // 2. Find the shared state
        SharedStateEntity sharedState = findSharedState(sharedStateName, libraryName);

        // 3. Check if the shared state is locked
        validateUserCanModify(sharedState, userName);

        // 4. Find the field to update
        List<SharedStateFieldEntity> fields =
                fieldRepository.findBySharedState_SharedStateId(sharedState.getSharedStateId());
        SharedStateFieldEntity fieldToUpdate = fields.stream()
                .filter(f -> fieldName.equalsIgnoreCase(f.getFieldName()))
                .findFirst()
                .orElseThrow(() -> new SharedStateFieldNotFoundException(
                        "Field not found: " + fieldName + " in shared state: " + libraryName + "/" + sharedStateName));

        // 5. Convert value to appropriate string representation based on field type
        String stringValue = typeHelper.convertValueToString(fieldValue, fieldToUpdate.getFieldType());

        // 6. Format the value according to the field type
        String formattedValue = formatValueByType(
                fieldToUpdate.getFieldType(),
                stringValue,
                fieldToUpdate.getFieldLength(),
                fieldToUpdate.getFieldDecimals());

        // 7. Update the field
        fieldToUpdate.updateValue(formattedValue, userName);
        fieldRepository.save(fieldToUpdate);

        // 8. Update the shared state's last modified information
        sharedState.setLastModified(LocalDateTime.now());
        sharedState.setLastModifiedUser(userName);

        return sharedStateRepository.save(sharedState);
    }

    private void ensureSharedStateExists(Integer sharedStateId) {
        if (sharedStateId == null || !sharedStateRepository.existsById(sharedStateId)) {
            throw new SharedStateNotFoundException("Shared state not found (missing parent): id=" + sharedStateId);
        }
    }
}
