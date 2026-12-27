
package com.dellivery.ndrrescue.outbox.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.outbox.entity.OutboxEvent;
import com.dellivery.ndrrescue.outbox.entity.OutboxStatus;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, UUID> {

    Optional<OutboxEvent> findByBrand_IdAndDeduplicationKey(
            UUID brandId,
            String deduplicationKey
    );

    List<OutboxEvent>
    findAllByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAscCreatedAtAsc(
            OutboxStatus status,
            Instant currentTime
    );

    List<OutboxEvent>
    findAllByConversation_IdOrderByCreatedAtDesc(
            UUID conversationId
    );

    List<OutboxEvent>
    findAllByBrand_IdAndStatusOrderByCreatedAtDesc(
            UUID brandId,
            OutboxStatus status
    );

    long countByBrand_IdAndStatus(
            UUID brandId,
            OutboxStatus status
    );
}
