package com.freschesolutions.w1_quiz.entity.sharedstate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing shared state, used to communicate data between programs.
 * This entity maps to the APP_SHARED_STATE table in the database.
 */
@Entity
@Table(name = "APP_SHARED_STATE")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SharedStateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SHARED_STATE_ID")
    private Integer sharedStateId;

    @Column(name = "NAME", nullable = false, length = 50)
    private String name;

    @Column(name = "LIBRARY_NAME", nullable = false, length = 50)
    private String libraryName;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @Column(name = "TYPE", nullable = false, length = 10)
    private String type; // *CHAR, *DEC, *LGL, *STRUCT

    @Column(name = "LENGTH", nullable = false)
    private Integer length;

    @Column(name = "CREATION_DATE")
    private LocalDateTime creationDate;

    @Column(name = "CREATION_USER", length = 50)
    private String creationUser;

    @Column(name = "LAST_MODIFIED")
    private LocalDateTime lastModified;

    @Column(name = "LAST_MODIFIED_USER", length = 50)
    private String lastModifiedUser;

    @Column(name = "IS_LOCKED")
    @Builder.Default
    private boolean isLocked = false;

    @Column(name = "IS_SHARED")
    @Builder.Default
    private boolean isShared = false;

    @Column(name = "LOCKING_JOB", length = 50)
    private String lockingJob;

    @Column(name = "LOCKING_USER", length = 50)
    private String lockingUser;

    @Column(name = "INSTANCE_ID", nullable = false, length = 50)
    private String instanceId;

    @OneToMany(mappedBy = "sharedState", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SharedStateFieldEntity> fields = new ArrayList<>();

    /**
     * Adds a field to this shared state
     *
     * @param field The field to add
     */
    public void addField(SharedStateFieldEntity field) {
        fields.add(field);
        field.setSharedState(this);
    }

    /**
     * Removes a field from this shared state
     *
     * @param field The field to remove
     */
    public void removeField(SharedStateFieldEntity field) {
        fields.remove(field);
        field.setSharedState(null);
    }

    /**
     * Locks the shared state for exclusive access.
     *
     * @param jobName The name of the job locking the shared state
     * @param userName The name of the user locking the shared state
     * @return true if the lock was acquired, false if already locked
     */
    public boolean lock(String jobName, String userName) {
        if (this.isLocked) {
            return false;
        }

        this.isLocked = true;
        this.lockingJob = jobName;
        this.lockingUser = userName;
        return true;
    }

    /**
     * Unlocks the shared state.
     *
     * @param jobName The name of the job unlocking the shared state
     * @param userName The name of the user unlocking the shared state
     * @return true if the unlock was successful, false if locked by another job/user
     */
    public boolean unlock(String jobName, String userName) {
        if (!this.isLocked) {
            return true;
        }

        if (Objects.equals(this.lockingJob, jobName) && Objects.equals(this.lockingUser, userName)) {

            this.isLocked = false;
            this.lockingJob = null;
            this.lockingUser = null;
            return true;
        }
        return false;
    }
}
