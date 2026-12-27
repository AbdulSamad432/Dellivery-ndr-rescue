
package com.dellivery.ndrrescue.notification.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dellivery.ndrrescue.notification.entity.CustomerOptOut;

public interface CustomerOptOutRepository
        extends JpaRepository<CustomerOptOut, UUID> {

    Optional<CustomerOptOut> findByBrand_IdAndCustomerPhoneHash(
            UUID brandId,
            String customerPhoneHash
    );

    boolean existsByBrand_IdAndCustomerPhoneHash(
            UUID brandId,
            String customerPhoneHash
    );

    void deleteByBrand_IdAndCustomerPhoneHash(
            UUID brandId,
            String customerPhoneHash
    );
}
