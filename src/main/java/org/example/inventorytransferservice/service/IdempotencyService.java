package org.example.inventorytransferservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.inventorytransferservice.domain.IdempotencyRecord;
import org.example.inventorytransferservice.repository.IdempotencyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Stores and replays responses for previously-completed transfers, keyed by a
 * client-supplied Idempotency-Key header. Every method runs inside the caller's
 * transaction (see TransferService), so a response is recorded if and only if
 * the transfer it belongs to committed.
 */
@Service
public class IdempotencyService {

    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyRepository idempotencyRepository, ObjectMapper objectMapper) {
        this.idempotencyRepository = idempotencyRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Makes concurrent requests that share a key run one after another. MANDATORY because the
     * lock is released when the transaction ends - outside one it would release immediately.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock(String key) {
        idempotencyRepository.lockKey(key);
    }

    @Transactional
    public Optional<IdempotencyRecord> find(String key) {
        return idempotencyRepository.findById(key);
    }

    @Transactional
    public <T> void store(String key, String requestHash, T response) {
        try {
            String body = objectMapper.writeValueAsString(response);
            idempotencyRepository.save(new IdempotencyRecord(key, requestHash, body));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize idempotent response for key " + key, e);
        }
    }

    public <T> T deserialize(String body, Class<T> type) {
        try {
            return objectMapper.readValue(body, type);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize cached idempotent response", e);
        }
    }
}
