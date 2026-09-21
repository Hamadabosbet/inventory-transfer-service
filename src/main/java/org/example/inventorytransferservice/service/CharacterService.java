package org.example.inventorytransferservice.service;

import org.example.inventorytransferservice.domain.GameCharacter;
import org.example.inventorytransferservice.exception.CharacterNotFoundException;
import org.example.inventorytransferservice.repository.CharacterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CharacterService {

    private final CharacterRepository characterRepository;

    public CharacterService(CharacterRepository characterRepository) {
        this.characterRepository = characterRepository;
    }

    @Transactional
    public GameCharacter create(String name) {
        GameCharacter character = new GameCharacter(UUID.randomUUID().toString(), name);
        return characterRepository.save(character);
    }

    @Transactional(readOnly = true)
    public GameCharacter getOrThrow(String characterId) {
        return characterRepository.findById(characterId)
                .orElseThrow(() -> new CharacterNotFoundException(characterId));
    }
}