package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.ErrorResponse;
import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class TransferEdgeCasesTest extends AbstractIntegrationTest {

    @Test
    void rejectsTransferOfUnownedItem() {
        String alice = createCharacter("Alice2");
        String bob = createCharacter("Bob2");
        String carol = createCharacter("Carol2");
        String itemId = addItem(alice, "Bow");

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/transfers", new TransferRequestDto(bob, carol, itemId), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getError()).isEqualTo("ITEM_NOT_OWNED");
    }

    @Test
    void rejectsTransferOfUnknownItem() {
        String alice = createCharacter("Alice3");
        String bob = createCharacter("Bob3");

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/transfers", new TransferRequestDto(alice, bob, "does-not-exist"), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getError()).isEqualTo("ITEM_NOT_FOUND");
    }

    @Test
    void rejectsTransferToUnknownDestination() {
        String alice = createCharacter("Alice4");
        String itemId = addItem(alice, "Potion");

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/transfers", new TransferRequestDto(alice, "does-not-exist", itemId), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getError()).isEqualTo("CHARACTER_NOT_FOUND");
    }

    @Test
    void rejectsSelfTransfer() {
        String alice = createCharacter("Alice5");
        String itemId = addItem(alice, "Ring");

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/transfers", new TransferRequestDto(alice, alice, itemId), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getError()).isEqualTo("SELF_TRANSFER_NOT_ALLOWED");
    }

    @Test
    void rejectedTransfersLeaveOwnershipUntouched() {
        String alice = createCharacter("Alice7");
        String bob = createCharacter("Bob7");
        String itemId = addItem(alice, "Shield");

        // Three different ways to fail: wrong source, unknown destination, self-transfer.
        restTemplate.postForEntity("/transfers", new TransferRequestDto(bob, alice, itemId), ErrorResponse.class);
        restTemplate.postForEntity("/transfers", new TransferRequestDto(alice, "does-not-exist", itemId), ErrorResponse.class);
        restTemplate.postForEntity("/transfers", new TransferRequestDto(alice, alice, itemId), ErrorResponse.class);

        // Nothing was created, destroyed or moved.
        assertThat(inventoryOf(alice)).extracting("id").containsExactly(itemId);
        assertThat(inventoryOf(bob)).isEmpty();
    }

    @Test
    void retryingASuccessfulTransferWithoutIdempotencyKeyFailsSafelyInsteadOfDuplicating() {
        String alice = createCharacter("Alice6");
        String bob = createCharacter("Bob6");
        String itemId = addItem(alice, "Amulet");
        TransferRequestDto request = new TransferRequestDto(alice, bob, itemId);

        ResponseEntity<TransferResponse> first = restTemplate.postForEntity("/transfers", request, TransferResponse.class);
        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Client retries after e.g. a timeout, with no idempotency key this time.
        ResponseEntity<ErrorResponse> retry = restTemplate.postForEntity("/transfers", request, ErrorResponse.class);

        // The item already moved - the retry fails safely, it does NOT transfer it twice.
        assertThat(retry.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(retry.getBody().getError()).isEqualTo("ITEM_NOT_OWNED");
        assertThat(inventoryOf(bob)).hasSize(1); // exactly one copy - not zero, not two
    }
}