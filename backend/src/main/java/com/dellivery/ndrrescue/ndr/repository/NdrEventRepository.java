
package com.dellivery.ndrrescue.ndr.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.ndr.entity.NdrEvent;

public interface NdrEventRepository extends JpaRepository<NdrEvent, UUID> {

    Optional<NdrEvent> findByBrand_IdAndTmsNdrId(UUID brandId, String tmsNdrId);

    List<NdrEvent> findAllByShipment_IdOrderByAttemptedAtDesc(UUID shipmentId);

    boolean existsByBrand_IdAndTmsNdrId(UUID brandId, String tmsNdrId);
}
