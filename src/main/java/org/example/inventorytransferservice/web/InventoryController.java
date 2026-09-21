package org.example.inventorytransferservice.web;

import jakarta.validation.Valid;
import org.example.inventorytransferservice.domain.Item;
import org.example.inventorytransferservice.service.ItemService;
import org.example.inventorytransferservice.web.dto.CreateItemRequest;
import org.example.inventorytransferservice.web.dto.ItemResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/characters/{characterId}")
public class InventoryController {

    private final ItemService itemService;

    public InventoryController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping("/items")
    public ResponseEntity<ItemResponse> addItem(@PathVariable String characterId,
                                                @Valid @RequestBody CreateItemRequest request) {
        Item item = itemService.addItem(characterId, request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ItemResponse.from(item));
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<ItemResponse>> listInventory(@PathVariable String characterId) {
        List<ItemResponse> items = itemService.listInventory(characterId)
                .stream()
                .map(ItemResponse::from)
                .toList();
        return ResponseEntity.ok(items);
    }
}