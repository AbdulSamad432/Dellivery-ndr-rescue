package com.dellivery.ndrrescue.tms.service;

import com.dellivery.ndrrescue.tms.client.TmsApiClient;
import com.dellivery.ndrrescue.tms.client.TmsNdrRecordProcessor;
import com.dellivery.ndrrescue.tms.dto.TmsNdrPageResponse;
import com.dellivery.ndrrescue.tms.dto.TmsSyncResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class TmsNdrSyncService {

    private static final Logger log =
            LoggerFactory.getLogger(TmsNdrSyncService.class);

    private static final String NDR_STATUS = "open";
    private static final int PAGE_SIZE = 50;
    private static final int FIRST_PAGE = 1;

    private final TmsApiClient tmsApiClient;
    private final TmsNdrRecordProcessor recordProcessor;

    public TmsNdrSyncService(
            TmsApiClient tmsApiClient,
            TmsNdrRecordProcessor recordProcessor
    ) {
        this.tmsApiClient = tmsApiClient;
        this.recordProcessor = recordProcessor;
    }

    public synchronized TmsSyncResult syncOpenNdrs() {

        int currentPage = FIRST_PAGE;

        int pagesFetched = 0;
        int recordsSeen = 0;
        int newEvents = 0;
        int updatedEvents = 0;
        int failedRecords = 0;

        Set<Integer> visitedPages = new HashSet<>();

        log.info("Starting TMS open NDR synchronization");

        while (true) {

            // Prevent an unexpected pagination loop.
            if (!visitedPages.add(currentPage)) {
                throw new IllegalStateException(
                        "TMS pagination returned a previously visited page: "
                                + currentPage
                );
            }

            log.info("Fetching TMS NDR page {}", currentPage);

            // Fetch the current page from the TMS API.
            TmsNdrPageResponse response = tmsApiClient.getNdrPage(
                    NDR_STATUS,
                    currentPage,
                    PAGE_SIZE
            );

            // Validate the response before processing its records.
            if (response == null || response.data() == null) {
                throw new IllegalStateException(
                        "TMS returned an invalid NDR page response"
                );
            }

            pagesFetched++;

            // Process each record independently.
            for (var record : response.data()) {

                recordsSeen++;

                try {

                    boolean isNewEvent = recordProcessor.process(record);

                    if (isNewEvent) {
                        newEvents++;
                    } else {
                        updatedEvents++;
                    }

                } catch (RuntimeException exception) {

                    failedRecords++;

                    // Avoid logging customer information or API credentials.
                    String ndrId = record == null
                            ? "unknown"
                            : String.valueOf(record.ndrId());

                    log.warn(
                            "Failed to process NDR record {}. Error type: {}",
                            ndrId,
                            exception.getClass().getSimpleName()
                    );
                }
            }

            // TMS controls pagination through next_page.
            Integer nextPage = response.nextPage();

            if (nextPage == null) {
                break;
            }

            if (nextPage <= 0 || visitedPages.contains(nextPage)) {
                throw new IllegalStateException(
                        "TMS returned an invalid next_page value: " + nextPage
                );
            }

            currentPage = nextPage;
        }

        TmsSyncResult result = new TmsSyncResult(
                pagesFetched,
                recordsSeen,
                newEvents,
                updatedEvents,
                failedRecords
        );

        log.info(
                "TMS synchronization completed. Pages: {}, Records: {}, "
                        + "New: {}, Updated: {}, Failed: {}",
                result.pagesFetched(),
                result.recordsSeen(),
                result.newEvents(),
                result.updatedEvents(),
                result.failedRecords()
        );

        return result;
    }
}