package com.dellivery.ndrrescue.tms.controller;

import com.dellivery.ndrrescue.tms.dto.TmsSyncResult;
import com.dellivery.ndrrescue.tms.service.TmsNdrSyncService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/internal/tms")
public class TmsSyncController {

    private final TmsNdrSyncService syncService;
    private final String internalToken;

    public TmsSyncController(
            TmsNdrSyncService syncService,
            @Value("${app.internal-token:}") String internalToken
    ) {
        this.syncService = syncService;
        this.internalToken = internalToken;
    }

    @PostMapping("/sync")
    public ResponseEntity<?> synchronize(
            @RequestHeader(
                    name = "X-Internal-Token",
                    required = false
            ) String suppliedToken
    ) {

        // Never allow synchronization without a configured secret.
        if (internalToken == null || internalToken.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "error",
                            "Internal synchronization token is not configured"
                    ));
        }

        // Reject missing or incorrect tokens.
        if (!isValidToken(suppliedToken)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error",
                            "Invalid or missing internal token"
                    ));
        }

        // Trigger the actual TMS synchronization.
        TmsSyncResult result = syncService.syncOpenNdrs();

        return ResponseEntity.ok(result);
    }

    private boolean isValidToken(String suppliedToken) {

        if (suppliedToken == null || suppliedToken.isBlank()) {
            return false;
        }

        byte[] expected = internalToken.getBytes(StandardCharsets.UTF_8);
        byte[] supplied = suppliedToken.getBytes(StandardCharsets.UTF_8);

        return MessageDigest.isEqual(expected, supplied);
    }
}