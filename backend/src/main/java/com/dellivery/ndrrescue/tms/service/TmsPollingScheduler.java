package com.dellivery.ndrrescue.tms.service;

import com.dellivery.ndrrescue.tms.dto.TmsSyncResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TmsPollingScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(TmsPollingScheduler.class);

    private final TmsNdrSyncService syncService;

    public TmsPollingScheduler(TmsNdrSyncService syncService) {
        this.syncService = syncService;
    }

    @Scheduled(
            initialDelayString = "${tms.polling.initial-delay-ms:60000}",
            fixedDelayString = "${tms.polling.fixed-delay-ms:300000}"
    )
    public void pollTmsForNewNdrEvents() {

        log.info("Scheduled TMS polling started.");

        try {
            TmsSyncResult result = syncService.syncOpenNdrs();

            log.info(
                    "Scheduled TMS polling completed. Pages: {}, Records: {}, New: {}, Updated: {}, Failed: {}",
                    result.pagesFetched(),
                    result.recordsSeen(),
                    result.newEvents(),
                    result.updatedEvents(),
                    result.failedRecords()
            );

        } catch (Exception exception) {

            log.error(
                    "Scheduled TMS polling failed. Exception type: {}",
                    exception.getClass().getSimpleName()
            );
        }
    }
}