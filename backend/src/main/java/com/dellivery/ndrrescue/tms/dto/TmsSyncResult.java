package com.dellivery.ndrrescue.tms.dto;

public record TmsSyncResult(
        int pagesFetched,
        int recordsSeen,
        int newEvents,
        int updatedEvents,
        int failedRecords
) {
}