
package com.dellivery.ndrrescue.tms.client;

import com.dellivery.ndrrescue.tms.dto.TmsNdrPageResponse;
import com.dellivery.ndrrescue.tms.dto.TmsPincodeResponse;
import com.dellivery.ndrrescue.tms.dto.TmsShipmentResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TmsApiClient {

    private final RestClient restClient;

    private final TmsRequestExecutor requestExecutor;

    public TmsApiClient(
            RestClient tmsRestClient,
            TmsRequestExecutor requestExecutor
    ) {

        this.restClient = tmsRestClient;
        this.requestExecutor = requestExecutor;
    }

    /**
     * Fetches one page of NDR records from the TMS.
     */
    public TmsNdrPageResponse getNdrPage(
            String status,
            int page,
            int perPage
    ) {

        return requestExecutor.execute(() ->
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/v1/ndr")
                                .queryParam("status", status)
                                .queryParam("page", page)
                                .queryParam("per_page", perPage)
                                .build())
                        .retrieve()
                        .body(TmsNdrPageResponse.class)
        );
    }

    /**
     * Fetches shipment details using its AWB number.
     */
    public TmsShipmentResponse getShipment(String awb) {

        return requestExecutor.execute(() ->
                restClient.get()
                        .uri("/v1/shipments/{awb}", awb)
                        .retrieve()
                        .body(TmsShipmentResponse.class)
        );
    }

    /**
     * Checks whether a pincode is valid and serviceable.
     */
    public TmsPincodeResponse checkPincode(String pincode) {

        return requestExecutor.execute(() ->
                restClient.get()
                        .uri("/v1/pincodes/{pincode}", pincode)
                        .retrieve()
                        .body(TmsPincodeResponse.class)
        );
    }
}
