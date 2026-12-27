
package com.dellivery.ndrrescue.tms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmsAddressDto(

        String line1,

        String landmark,

        String city,

        String pincode

) {}
