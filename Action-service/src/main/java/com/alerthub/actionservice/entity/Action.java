package com.alerthub.actionservice.entity;

import com.alerthub.actionservice.enums.ActionType;
import com.alerthub.actionservice.enums.RunDay;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "action")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Action {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 36, nullable = false, updatable = false)
    private UUID id;

    // manager / owner of the action
    @Column(nullable = false)
    private String ownerId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate createDate;

    /**
     * Condition matrix stored as JSON
     * Example: [[1,2],[3]]
     */
    @Column(name = "condition_json", columnDefinition = "TEXT", nullable = false)
    private String condition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionType actionType;

    @Column(nullable = false)
    private LocalTime runOnTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RunDay runOnDay;

    // email or phone
    @Column(name = "target", nullable = false)
    private String to;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private boolean isEnabled;

    @Column(nullable = false)
    private boolean isDeleted;

    private LocalDateTime lastUpdate;
    private LocalDateTime lastRun;
}

