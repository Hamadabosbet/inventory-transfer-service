package org.example.inventorytransferservice.service;

import org.example.inventorytransferservice.domain.IdempotencyRecord;
import org.example.inventorytransferservice.exception.IdempotencyConflictException;
import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /**
     * One transaction covers the key lookup, the transfer and the stored response, so they
     * commit together or not at all: a crash can't leave a moved item without its recorded
     * response. Failed transfers roll back and record nothing, so retrying them is safe.
     */
    @Transactional
    public TransferResponse transfer(TransferRequestDto request, String idempotencyKey) {
        boolean useIdempotency = idempotencyKey != null && !idempotencyKey.isBlank();
        String requestHash = useIdempotency ? hash(request) : null;

        if (useIdempotency) {
            // Requests sharing a key queue up here. A retry that arrives while the original is
            // still in flight waits for it to commit, then finds its stored response below
            // instead of trying to transfer the item a second time.
            idempotencyService.lock(idempotencyKey);
            Optional<IdempotencyRecord> existing = idempotencyService.find(idempotencyKey);
            if (existing.isPresent()) {
                IdempotencyRecord record = existing.get();
                if (!record.getRequestHash().equals(requestHash)) {
                    throw new IdempotencyConflictException(idempotencyKey);
                }
                return idempotencyService.deserialize(record.getResponseBody(), TransferResponse.class);
            }
        }

        TransferResponse response = transferExecutor.execute(request);

        if (useIdempotency) {
            idempotencyService.store(idempotencyKey, requestHash, response);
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