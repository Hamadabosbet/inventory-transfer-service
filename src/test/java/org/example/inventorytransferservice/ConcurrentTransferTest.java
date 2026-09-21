package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class ConcurrentTransferTest extends AbstractIntegrationTest {

    @Test
    void onlyOneOfTwoConcurrentTransfersOfTheSameItemSucceeds() throws Exception {
        String owner = createCharacter("Owner");
        String bidderA = createCharacter("BidderA");
        String bidderB = createCharacter("BidderB");
        String itemId = addItem(owner, "One Ring");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {
            // Both threads block on the latch until released together, so the two
            // HTTP requests hit the server at essentially the same instant.
            Future<ResponseEntity<String>> futureA = pool.submit(() -> {
                startLatch.await();
                return restTemplate.postForEntity("/transfers",
                        new TransferRequestDto(owner, bidderA, itemId), String.class);
            });
            Future<ResponseEntity<String>> futureB = pool.submit(() -> {
                startLatch.await();
                return restTemplate.postForEntity("/transfers",
                        new TransferRequestDto(owner, bidderB, itemId), String.class);
            });

            startLatch.countDown();

            List<ResponseEntity<String>> results = List.of(
                    futureA.get(10, TimeUnit.SECONDS),
                    futureB.get(10, TimeUnit.SECONDS)
            );

            long successCount = results.stream().filter(r -> r.getStatusCode() == HttpStatus.CREATED).count();
            long conflictCount = results.stream().filter(r -> r.getStatusCode() == HttpStatus.CONFLICT).count();

            // Exactly one transfer succeeds, the other is correctly rejected -
            // never both succeeding (the item duplicated) and never both failing.
            assertThat(successCount).isEqualTo(1);
            assertThat(conflictCount).isEqualTo(1);

            // The item ends up owned by exactly one of the two bidders - never both, never neither.
            int totalCopies = inventoryOf(bidderA).length + inventoryOf(bidderB).length;
            assertThat(totalCopies).isEqualTo(1);
        } finally {
            pool.shutdown();
        }
    }
}