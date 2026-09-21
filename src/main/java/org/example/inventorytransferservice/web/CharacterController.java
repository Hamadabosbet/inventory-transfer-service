package org.example.inventorytransferservice.web;

import jakarta.validation.Valid;
import org.example.inventorytransferservice.domain.GameCharacter;
import org.example.inventorytransferservice.service.CharacterService;
import org.example.inventorytransferservice.web.dto.CharacterResponse;
import org.example.inventorytransferservice.web.dto.CreateCharacterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/characters")
public class CharacterController {

    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @PostMapping
    public ResponseEntity<CharacterResponse> create(@Valid @RequestBody CreateCharacterRequest request) {
        GameCharacter character = characterService.create(request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(CharacterResponse.from(character));
    }
}