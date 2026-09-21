package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.ErrorResponse;
import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class IdempotencyTest extends AbstractIntegrationTest {

    private ResponseEntity<TransferResponse> postTransfer(TransferRequestDto body, String idempotencyKey) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Idempotency-Key", idempotencyKey);
        return restTemplate.postForEntity("/transfers", new HttpEntity<>(body, headers), TransferResponse.class);
    }

    @Test
    void retryingWithTheSameIdempotencyKeyReplaysTheOriginalResult() {
        String alice = createCharacter("Alice");
        String bob = createCharacter("Bob");
        String itemId = addItem(alice, "Cloak");
        TransferRequestDto request = new TransferRequestDto(alice, bob, itemId);
        String key = UUID.randomUUID().toString();

        ResponseEntity<TransferResponse> first = postTransfer(request, key);
        ResponseEntity<TransferResponse> retry = postTransfer(request, key);

        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(retry.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(retry.getBody().getTransferId()).isEqualTo(first.getBody().getTransferId());
        assertThat(inventoryOf(bob)).hasSize(1); // only one real transfer happened
    }

    @Test
    void reusingAnIdempotencyKeyWithADifferentPayloadIsRejected() {
        String alice = createCharacter("Alice2");
        String bob = createCharacter("Bob2");
        String carol = createCharacter("Carol2");
        String item1 = addItem(alice, "Helmet");
        String item2 = addItem(alice, "Boots");
        String key = UUID.randomUUID().toString();

        postTransfer(new TransferRequestDto(alice, bob, item1), key);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Idempotency-Key", key);
        ResponseEntity<ErrorResponse> conflicting = restTemplate.postForEntity(
                "/transfers",
                new HttpEntity<>(new TransferRequestDto(alice, carol, item2), headers),
                ErrorResponse.class);

        assertThat(conflicting.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(conflicting.getBody().getError()).isEqualTo("IDEMPOTENCY_KEY_CONFLICT");
    }
}