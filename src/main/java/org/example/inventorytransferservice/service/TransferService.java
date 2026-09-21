package org.example.inventorytransferservice.service;

import org.example.inventorytransferservice.domain.IdempotencyRecord;
import org.example.inventorytransferservice.exception.IdempotencyConflictException;
import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class TransferService {

    private final TransferExecutor transferExecutor;
    private final IdempotencyService idempotencyService;

    public TransferService(TransferExecutor transferExecutor, IdempotencyService idempotencyService) {
        this.transferExecutor = transferExecutor;
        this.idempotencyService = idempotencyService;
    }

    public TransferResponse transfer(TransferRequestDto request, String idempotencyKey) {
        boolean useIdempotency = idempotencyKey != null && !idempotencyKey.isBlank();
        String requestHash = useIdempotency ? hash(request) : null;

        if (useIdempotency) {
            Optional<IdempotencyRecord> existing = idempotencyService.find(idempotencyKey);
            if (existing.isPresent()) {
                IdempotencyRecord record = existing.get();
                if (!record.getRequestHash().equals(requestHash)) {
                    throw new IdempotencyConflictException(idempotencyKey);
                }
                return idempotencyService.deserialize(record.getResponseBody(), TransferResponse.class);
            }
        }

        // The transfer itself commits (or fails) independently of idempotency
        // bookkeeping - see TransferExecutor.
        TransferResponse response = transferExecutor.execute(request);

        if (useIdempotency) {
            idempotencyService.tryStore(idempotencyKey, requestHash, response);
        }

        return response;
    }

    private String hash(TransferRequestDto request) {
        String raw = request.getFromCharacterId() + "|" + request.getToCharacterId() + "|" + request.getItemId();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}