package org.example.inventorytransferservice.service;

import org.example.inventorytransferservice.domain.GameCharacter;
import org.example.inventorytransferservice.domain.Item;
import org.example.inventorytransferservice.domain.Transfer;
import org.example.inventorytransferservice.domain.TransferStatus;
import org.example.inventorytransferservice.exception.ItemNotFoundException;
import org.example.inventorytransferservice.exception.ItemNotOwnedException;
import org.example.inventorytransferservice.exception.SelfTransferException;
import org.example.inventorytransferservice.repository.ItemRepository;
import org.example.inventorytransferservice.repository.TransferRepository;
import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Owns the atomic core of a transfer: validate, lock the item row, move ownership,
 * and record the transfer - all inside a single database transaction.
 */
@Service
public class TransferExecutor {

    private final ItemRepository itemRepository;
    private final CharacterService characterService;
    private final TransferRepository transferRepository;

    public TransferExecutor(ItemRepository itemRepository,
                            CharacterService characterService,
                            TransferRepository transferRepository) {
        this.itemRepository = itemRepository;
        this.characterService = characterService;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse execute(TransferRequestDto request) {
        if (request.getFromCharacterId().equals(request.getToCharacterId())) {
            throw new SelfTransferException(request.getFromCharacterId());
        }

        GameCharacter from = characterService.getOrThrow(request.getFromCharacterId());
        GameCharacter to = characterService.getOrThrow(request.getToCharacterId());

        // SELECT ... FOR UPDATE: any other transaction trying to touch this same
        // item blocks here until this transaction commits or rolls back. This is
        // what makes two concurrent transfers of the same item safe.
        Item item = itemRepository.findByIdForUpdate(request.getItemId())
                .orElseThrow(() -> new ItemNotFoundException(request.getItemId()));

        if (!item.getOwnerId().equals(from.getId())) {
            throw new ItemNotOwnedException(item.getId(), from.getId());
        }

        item.setOwnerId(to.getId());
        itemRepository.save(item);

        Transfer transfer = new Transfer(
                UUID.randomUUID().toString(),
                item.getId(),
                from.getId(),
                to.getId(),
                TransferStatus.COMPLETED
        );
        transferRepository.save(transfer);

        return TransferResponse.from(transfer);
    }
}