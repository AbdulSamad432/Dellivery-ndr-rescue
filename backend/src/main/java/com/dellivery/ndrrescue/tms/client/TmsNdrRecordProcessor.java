
package com.dellivery.ndrrescue.tms.client;

import com.dellivery.ndrrescue.brand.entity.Brand;
import com.dellivery.ndrrescue.ndr.entity.NdrEvent;
import com.dellivery.ndrrescue.ndr.entity.NdrSource;
import com.dellivery.ndrrescue.ndr.repository.NdrEventRepository;
import com.dellivery.ndrrescue.shipment.entity.Shipment;
import com.dellivery.ndrrescue.shipment.repository.ShipmentRepository;
import com.dellivery.ndrrescue.tms.dto.TmsAddressDto;
import com.dellivery.ndrrescue.tms.dto.TmsNdrPageResponse.TmsNdrRecord;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

@Service
public class TmsNdrRecordProcessor {

    private final TmsBrandResolver brandResolver;
    private final ShipmentRepository shipmentRepository;
    private final NdrEventRepository ndrEventRepository;

    public TmsNdrRecordProcessor(
            TmsBrandResolver brandResolver,
            ShipmentRepository shipmentRepository,
            NdrEventRepository ndrEventRepository
    ) {
        this.brandResolver = brandResolver;
        this.shipmentRepository = shipmentRepository;
        this.ndrEventRepository = ndrEventRepository;
    }

    @Transactional
    public boolean process(TmsNdrRecord record) {

        validateRecord(record);

        // 1. Resolve the brand.
        Brand brand = brandResolver.resolve(record.brand());

        // 2. Find the shipment using brand ID and AWB.
        Shipment shipment = shipmentRepository
                .findByBrand_IdAndAwb(brand.getId(), record.awb())
                .orElseGet(() ->
                        shipmentRepository.save(
                                new Shipment(brand, record.awb())
                        )
                );

        // 3. Update shipment fields supplied by the TMS.
        updateShipment(shipment, record);

        shipment.setLastSyncedAt(Instant.now());

        shipmentRepository.save(shipment);

        // 4. Look for an existing NDR event.
        NdrEvent event = ndrEventRepository
                .findByBrand_IdAndTmsNdrId(
                        brand.getId(),
                        record.ndrId()
                )
                .orElse(null);

        boolean isNewEvent = event == null;

        // 5. Insert a new event if it does not exist.
        if (isNewEvent) {

            event = new NdrEvent(
                    brand,
                    shipment,
                    record.ndrId(),
                    record.reasonCode(),
                    record.attemptNo(),
                    NdrSource.POLLING
            );
        }

        // 6. Refresh mutable event details.

        if (record.courierRemark() != null) {
            event.setCourierRemark(record.courierRemark());
        }

        if (record.attemptedAt() != null && !record.attemptedAt().isBlank()) {
            event.setAttemptedAt(parseAttemptedAt(record.attemptedAt()));
        }
        ndrEventRepository.save(event);

        return isNewEvent;
    }

    private void validateRecord(TmsNdrRecord record) {

        if (record == null) {
            throw new IllegalArgumentException(
                    "TMS returned a null NDR record"
            );
        }

        requireText(record.ndrId(), "NDR ID");
        requireText(record.awb(), "AWB");
        requireText(record.brand(), "Brand");
        requireText(record.reasonCode(), "Reason code");

        if (record.attemptNo() == null || record.attemptNo() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid attempt number for NDR: " + record.ndrId()
            );
        }
    }

    private void requireText(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required TMS field: " + fieldName
            );
        }
    }

    private void updateShipment(
            Shipment shipment,
            TmsNdrRecord record
    ) {

        if (record.customerName() != null) {
            shipment.setCustomerName(record.customerName());
        }

        // Never persist the raw customer phone number.
        // Encryption will be implemented separately.

        if (record.preferredLanguage() != null) {
            shipment.setPreferredLanguage(record.preferredLanguage());
        }

        if (record.paymentMode() != null) {
            shipment.setPaymentMode(record.paymentMode());
        }

        if (record.codAmount() != null) {
            shipment.setCodAmount(record.codAmount());
        }

        TmsAddressDto address = record.address();

        if (address != null) {

            if (address.line1() != null) {
                shipment.setAddressLine1(address.line1());
            }

            if (address.landmark() != null) {
                shipment.setLandmark(address.landmark());
            }

            if (address.city() != null) {
                shipment.setCity(address.city());
            }

            if (address.pincode() != null) {
                shipment.setPincode(address.pincode());
            }
        }
    }

    private Instant parseAttemptedAt(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Instant.parse(value);

        } catch (DateTimeParseException ignored) {

            try {
                return OffsetDateTime.parse(value).toInstant();

            } catch (DateTimeParseException exception) {

                throw new IllegalArgumentException(
                        "Invalid TMS attempted_at timestamp: " + value,
                        exception
                );
            }
        }
    }
}
