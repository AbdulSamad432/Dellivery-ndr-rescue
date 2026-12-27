
package com.dellivery.ndrrescue.shipment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.shipment.entity.Shipment;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByBrand_IdAndAwb(UUID brandId, String awb);

    boolean existsByBrand_IdAndAwb(UUID brandId, String awb);
}
