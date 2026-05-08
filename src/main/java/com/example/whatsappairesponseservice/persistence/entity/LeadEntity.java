package com.example.whatsappairesponseservice.persistence.entity;

import com.example.whatsappairesponseservice.lead.state.LeadStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "LEADS",
        uniqueConstraints = {
                @UniqueConstraint(name = "UQ_LEADS_SESSION_ID", columnNames = "SESSION_ID")
        },
        indexes = {
                @Index(name = "IDX_LEADS_PHONE", columnList = "PHONE_NUMBER"),
                @Index(name = "IDX_LEADS_SESSION", columnList = "SESSION_ID"),
                @Index(name = "IDX_LEADS_STATUS_UPDATED_AT", columnList = "STATUS,UPDATED_AT")
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SESSION_ID", nullable = false)
    private Long sessionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "SESSION_ID",
            referencedColumnName = "ID",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "FK_LEADS_SESSION")
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ConversationSessionEntity session;

    @Column(name = "PHONE_NUMBER", nullable = false, length = 32)
    private String phoneNumber;

    @Column(name = "CUSTOMER_NAME", length = 120)
    private String customerName;

    @Column(name = "TREATMENT_INTEREST", length = 120)
    private String treatmentInterest;

    @Column(name = "FIRST_TIME")
    private Boolean firstTime;

    @Column(name = "PREFERRED_TIME", length = 120)
    private String preferredTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 32)
    private LeadStatus status;

    @Column(name = "SUMMARY", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;
}


