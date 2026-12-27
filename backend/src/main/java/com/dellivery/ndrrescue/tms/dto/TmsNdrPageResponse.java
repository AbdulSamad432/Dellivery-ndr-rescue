
package com.dellivery.ndrrescue.tms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmsNdrPageResponse(

        List<TmsNdrRecord> data,

        @JsonProperty("next_page")
        Integer nextPage

) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TmsNdrRecord(

            @JsonProperty("ndr_id")
            String ndrId,

            String awb,

            String brand,

            @JsonProperty("reason_code")
            String reasonCode,

            @JsonProperty("courier_remark")
            String courierRemark,

            @JsonProperty("attempt_no")
            Integer attemptNo,

            @JsonProperty("attempted_at")
            String attemptedAt,

            @JsonProperty("payment_mode")
            String paymentMode,

            @JsonProperty("cod_amount")
            BigDecimal codAmount,

            @JsonProperty("customer_name")
            String customerName,

            @JsonProperty("customer_phone")
            String customerPhone,

            @JsonProperty("preferred_language")
            String preferredLanguage,

            TmsAddressDto address

    ) {}
}
