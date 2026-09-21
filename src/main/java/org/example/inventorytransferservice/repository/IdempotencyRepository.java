package org.example.inventorytransferservice.repository;

import org.example.inventorytransferservice.domain.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, String> {

    /**
     * Takes a Postgres advisory lock derived from the key and holds it until the surrounding
     * transaction commits or rolls back. A second transaction asking for the same key blocks here
     * until the first has finished, so it can then see the first one's stored response.
     * Different keys hash to different locks and do not block each other (a hash collision only
     * causes some harmless extra waiting).
     */
    @Query(value = "SELECT 1 FROM (SELECT pg_advisory_xact_lock(hashtext(:key))) AS locked", nativeQuery = true)
    int lockKey(@Param("key") String key);
}
