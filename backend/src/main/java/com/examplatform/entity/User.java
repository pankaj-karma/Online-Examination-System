package com.examplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus;

    @Column(name = "organization_name")
    private String organizationName;

    @Column(name = "roll_number", unique = true)
    private String rollNumber;

    @Column(name = "must_change_password")
    private boolean mustChangePassword;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (verificationStatus == null) {
            // Students and regular users default to approved; Org Admins must be explicitly
            // set to PENDING on register
            verificationStatus = VerificationStatus.APPROVED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public enum Role {
        SUPER_ADMIN, ORG_ADMIN, EXAMINER, STUDENT
    }

    public enum VerificationStatus {
        PENDING, APPROVED, REJECTED, SUSPENDED
    }
}