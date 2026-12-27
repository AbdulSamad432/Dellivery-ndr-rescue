
package com.dellivery.ndrrescue.tms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmsPincodeResponse(

        String pincode,

        Boolean valid,

        Boolean serviceable

) {}
