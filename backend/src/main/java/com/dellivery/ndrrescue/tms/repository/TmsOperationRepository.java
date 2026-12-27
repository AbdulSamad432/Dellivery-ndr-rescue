
package com.dellivery.ndrrescue.tms.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.tms.entity.TmsOperation;
import com.dellivery.ndrrescue.tms.entity.TmsOperationStatus;

public interface TmsOperationRepository
        extends JpaRepository<TmsOperation, UUID> {

    Optional<TmsOperation> findByBrand_IdAndIdempotencyKey(
            UUID brandId,
            String idempotencyKey
    );

    List<TmsOperation> findAllByShipment_IdOrderByCreatedAtDesc(
            UUID shipmentId
    );

    List<TmsOperation> findAllByStatusOrderByUpdatedAtAsc(
            TmsOperationStatus status
    );

    List<TmsOperation> findAllByConversation_IdOrderByCreatedAtDesc(
            UUID conversationId
    );

    boolean existsByBrand_IdAndIdempotencyKey(
            UUID brandId,
            String idempotencyKey
    );
}
