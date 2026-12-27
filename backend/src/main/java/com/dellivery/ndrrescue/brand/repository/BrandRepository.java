
package com.dellivery.ndrrescue.brand.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.brand.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand, UUID> {

    Optional<Brand> findByCode(String code);

    boolean existsByCode(String code);
}
