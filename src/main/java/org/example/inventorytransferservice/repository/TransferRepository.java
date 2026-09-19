package org.example.inventorytransferservice.repository;

import org.example.inventorytransferservice.domain.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, String> {
}