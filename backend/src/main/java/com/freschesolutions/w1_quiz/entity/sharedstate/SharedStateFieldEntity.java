package com.freschesolutions.w1_quiz.entity.sharedstate;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Entity class representing a field within a multi-field Shared State.
 * This entity maps to the APP_SHARED_STATE_FIELD table in the database.
 */
@Entity
@Table(name = "APP_SHARED_STATE_FIELD")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SharedStateFieldEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FIELD_ID")
    private Integer fieldId;

    @Column(name = "FIELD_NAME", nullable = false, length = 50)
    private String fieldName;

    @Column(name = "FIELD_VALUE", length = 4000)
    private String fieldValue;

    @Column(name = "FIELD_TYPE", nullable = false, length = 10)
    private String fieldType;

    @Column(name = "FIELD_LENGTH", nullable = false)
    private Integer fieldLength;

    @Column(name = "FIELD_DECIMALS")
    private Integer fieldDecimals;

    @Column(name = "FIELD_OFFSET")
    private Integer fieldOffset;

    @Column(name = "LAST_MODIFIED")
    private LocalDateTime lastModified;

    @Column(name = "LAST_MODIFIED_USER", length = 50)
    private String lastModifiedUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SHARED_STATE_ID", nullable = false)
    @ToString.Exclude
    private SharedStateEntity sharedState;

    /**
     * Gets the shared state ID
     *
     * @return The shared state ID
     */
    public Integer getSharedStateId() {
        return sharedState != null ? sharedState.getSharedStateId() : null;
    }

    /**
     * Updates the field value and sets the last modified timestamp.
     *
     * @param fieldValue The new field value
     * @param userName The user making the change
     */
    public void updateValue(String fieldValue, String userName) {
        this.fieldValue = fieldValue;
        this.lastModified = LocalDateTime.now();
        this.lastModifiedUser = userName;
    }
}
