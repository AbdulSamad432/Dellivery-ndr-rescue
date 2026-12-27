
package com.dellivery.ndrrescue.resolution.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.resolution.entity.OutcomeStatus;
import com.dellivery.ndrrescue.resolution.entity.OutcomeType;
import com.dellivery.ndrrescue.resolution.entity.ShipmentOutcome;

public interface ShipmentOutcomeRepository
        extends JpaRepository<ShipmentOutcome, UUID> {

    List<ShipmentOutcome> findAllByConversation_IdOrderByCreatedAtDesc(
            UUID conversationId
    );

    List<ShipmentOutcome> findAllByShipmentIdOrderByCreatedAtDesc(
            UUID shipmentId
    );

    Optional<ShipmentOutcome> findFirstByConversation_IdAndStatusOrderByCreatedAtDesc(
            UUID conversationId,
            OutcomeStatus status
    );

    boolean existsByConversation_IdAndOutcomeTypeAndStatus(
            UUID conversationId,
            OutcomeType outcomeType,
            OutcomeStatus status
    );
}
