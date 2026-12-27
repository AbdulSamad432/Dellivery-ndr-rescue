
package com.dellivery.ndrrescue.tms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmsShipmentResponse(

        String awb,

        String brand,

        String status,

        @JsonProperty("payment_mode")
        String paymentMode,

        @JsonProperty("cod_amount")
        BigDecimal codAmount,

        TmsAddressDto address,

        @JsonProperty("next_attempt")
        String nextAttempt,

        @JsonProperty("opted_out")
        Boolean optedOut

) {}
