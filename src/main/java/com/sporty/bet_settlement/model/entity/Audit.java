package com.sporty.bet_settlement.model.entity;

import com.sporty.bet_settlement.model.enums.MessageSource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Audit record of a message published to a messaging system.
 *
 * <p>Mapped to the {@code audits} table; the partition column is named {@code partition_id}
 * because {@code partition} is a reserved word in H2.
 */
@Entity
@Table(name = "audits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private MessageSource source;

    @Column(length = 200, nullable = false)
    private String topic;

    @Column(name = "partition_id")
    private Integer partition;

    @Lob
    private String details;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
