package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.TransferRequestDto;
import org.example.inventorytransferservice.web.dto.TransferResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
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

    @Test
    void concurrentRequestsWithTheSameIdempotencyKeyTransferOnceAndAllGetTheSameResult() throws Exception {
        String owner = createCharacter("KeyOwner");
        String bidder = createCharacter("KeyBidder");
        String itemId = addItem(owner, "Crown");
        TransferRequestDto request = new TransferRequestDto(owner, bidder, itemId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Idempotency-Key", UUID.randomUUID().toString());

        int clients = 6;
        ExecutorService pool = Executors.newFixedThreadPool(clients);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {
            // A client that times out and retries while its first request is still in flight
            // looks exactly like this: several requests, same key, all arriving together.
            List<Future<ResponseEntity<TransferResponse>>> futures = new ArrayList<>();
            for (int i = 0; i < clients; i++) {
                futures.add(pool.submit(() -> {
                    startLatch.await();
                    return restTemplate.postForEntity("/transfers", new HttpEntity<>(request, headers),
                            TransferResponse.class);
                }));
            }
            startLatch.countDown();

            Set<String> transferIds = new HashSet<>();
            for (Future<ResponseEntity<TransferResponse>> future : futures) {
                ResponseEntity<TransferResponse> response = future.get(30, TimeUnit.SECONDS);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                transferIds.add(response.getBody().getTransferId());
            }

            // Every caller is told about the same single transfer, and the item moved exactly once.
            assertThat(transferIds).hasSize(1);
            assertThat(inventoryOf(bidder)).hasSize(1);
            assertThat(inventoryOf(owner)).isEmpty();
        } finally {
            pool.shutdown();
        }
    }
}