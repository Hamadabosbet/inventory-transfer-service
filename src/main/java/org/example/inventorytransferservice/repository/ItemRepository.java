package org.example.inventorytransferservice.repository;


import org.example.inventorytransferservice.domain.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, String> {

    List<Item> findByOwnerId(String ownerId);

    /**
     * Locks the item's database row for the rest of the current transaction
     * (SELECT ... FOR UPDATE under the hood). Any other transaction that tries to
     * read this same row with a lock will BLOCK until this transaction commits or
     * rolls back. This is what makes two simultaneous transfer requests for the
     * same item safe: whichever request gets here first "wins" the row, finishes
     * its transfer, and only then does the second request proceed - at which point
     * it will see the item's new owner and correctly fail with "not owned".
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Item i where i.id = :id")
    Optional<Item> findByIdForUpdate(@Param("id") String id);
}