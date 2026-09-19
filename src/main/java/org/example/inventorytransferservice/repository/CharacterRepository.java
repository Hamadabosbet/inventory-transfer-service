package org.example.inventorytransferservice.repository;


import org.example.inventorytransferservice.domain.GameCharacter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CharacterRepository extends JpaRepository<GameCharacter, String> {
}