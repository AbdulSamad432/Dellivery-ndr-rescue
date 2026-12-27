
package com.dellivery.ndrrescue.brand.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.brand.entity.BrandConfig;

public interface BrandConfigRepository
        extends JpaRepository<BrandConfig, UUID> {

    List<BrandConfig> findAllByBrand_IdOrderByConfigVersionDesc(UUID brandId);

    Optional<BrandConfig> findFirstByBrand_IdOrderByConfigVersionDesc(UUID brandId);
}
