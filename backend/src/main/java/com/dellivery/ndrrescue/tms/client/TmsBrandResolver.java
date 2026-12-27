
package com.dellivery.ndrrescue.tms.client;

import com.dellivery.ndrrescue.brand.entity.Brand;
import com.dellivery.ndrrescue.brand.repository.BrandRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class TmsBrandResolver {

    private final BrandRepository brandRepository;

    public TmsBrandResolver(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @Transactional
    public Brand resolve(String tmsBrandName) {

        if (tmsBrandName == null || tmsBrandName.isBlank()) {
            throw new IllegalArgumentException(
                    "TMS record does not contain a valid brand name"
            );
        }

        String brandName = tmsBrandName.trim();

        String generatedCode = brandName
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (generatedCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Unable to generate a valid brand code for: " + brandName
            );
        }

        final String brandCode = generatedCode.length() > 60
                ? generatedCode.substring(0, 60)
                : generatedCode;

        return brandRepository.findByCode(brandCode)
                .orElseGet(() ->
                        brandRepository.save(
                                new Brand(brandName, brandCode)
                        )
                );
    }
}
