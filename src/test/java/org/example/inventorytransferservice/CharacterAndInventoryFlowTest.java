package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.ItemResponse;
import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class CharacterAndInventoryFlowTest extends AbstractIntegrationTest {

    @Test
    void createsCharacterAddsItemAndListsInventory() {
        String characterId = createCharacter("Aragorn");
        String itemId = addItem(characterId, "Sword of Narsil");

        ItemResponse[] inventory = inventoryOf(characterId);

        assertThat(inventory).hasSize(1);
        assertThat(inventory[0].getId()).isEqualTo(itemId);
        assertThat(inventory[0].getOwnerId()).isEqualTo(characterId);
    }

    @Test
    void transfersItemBetweenCharacters() {
        String alice = createCharacter("Alice");
        String bob = createCharacter("Bob");
        String itemId = addItem(alice, "Shield");

        ResponseEntity<TransferResponse> response = restTemplate.postForEntity(
                "/transfers", new TransferRequestDto(alice, bob, itemId), TransferResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(inventoryOf(alice)).isEmpty();
        assertThat(inventoryOf(bob)).hasSize(1);
        assertThat(inventoryOf(bob)[0].getId()).isEqualTo(itemId);
    }
}