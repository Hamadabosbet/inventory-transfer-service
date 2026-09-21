package org.example.inventorytransferservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.inventorytransferservice.domain.IdempotencyRecord;
import org.example.inventorytransferservice.repository.IdempotencyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Stores and replays responses for previously-completed transfers, keyed by a
 * client-supplied Idempotency-Key header. Kept as its own transactional unit so
 * that a (rare) failure to record a key can never roll back an already-committed
 * transfer - see the note in Step 7 of the build log for why.
 */
@Service
public class IdempotencyService {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);

    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyRepository idempotencyRepository, ObjectMapper objectMapper) {
        this.idempotencyRepository = idempotencyRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public Optional<IdempotencyRecord> find(String key) {
        return idempotencyRepository.findById(key);
    }

    @Transactional
    public <T> void tryStore(String key, String requestHash, T response) {
        try {
            String body = objectMapper.writeValueAsString(response);
            idempotencyRepository.save(new IdempotencyRecord(key, requestHash, body));
        } catch (DataIntegrityViolationException e) {
            // A concurrent request with the identical key won the race to persist
            // first. The transfer this call belongs to has already committed
            // independently, so there's nothing to undo - we just skip caching
            // our own copy.
            log.warn("Idempotency key '{}' was already recorded by a concurrent request", key);
        } catch (Exception e) {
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