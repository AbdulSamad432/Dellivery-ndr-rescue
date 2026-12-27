
package com.dellivery.ndrrescue.timeline.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.timeline.entity.TimelineEvent;

public interface TimelineEventRepository
        extends JpaRepository<TimelineEvent, UUID> {

    List<TimelineEvent> findAllByShipment_IdOrderByCreatedAtAsc(
            UUID shipmentId
    );

    List<TimelineEvent> findAllByBrand_IdAndEventTypeOrderByCreatedAtDesc(
            UUID brandId,
            String eventType
    );

    List<TimelineEvent> findAllByBrand_IdOrderByCreatedAtDesc(
            UUID brandId
    );
}
