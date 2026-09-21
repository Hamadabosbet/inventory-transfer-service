package org.example.inventorytransferservice.service;

import org.example.inventorytransferservice.domain.Item;
import org.example.inventorytransferservice.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CharacterService characterService;

    public ItemService(ItemRepository itemRepository, CharacterService characterService) {
        this.itemRepository = itemRepository;
        this.characterService = characterService;
    }

    @Transactional
    public Item addItem(String characterId, String name) {
        // Throws CharacterNotFoundException if the owning character doesn't exist.
        characterService.getOrThrow(characterId);
        Item item = new Item(UUID.randomUUID().toString(), name, characterId);
        return itemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<Item> listInventory(String characterId) {
        characterService.getOrThrow(characterId);
        return itemRepository.findByOwnerId(characterId);
    }
}