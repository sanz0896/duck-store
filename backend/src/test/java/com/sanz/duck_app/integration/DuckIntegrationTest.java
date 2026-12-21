
package com.sanz.duck_app.integration;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.dto.DuckRequest;
import com.sanz.duck_app.dto.DuckResponse;
import com.sanz.duck_app.entity.Duck;
import com.sanz.duck_app.repository.DuckRepository;
import com.sanz.duck_app.service.DuckService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;



import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class DuckIntegrationTest {


    @Autowired
    private DuckService duckService;

    @Autowired
    private DuckRepository duckRepository;

    @BeforeEach
    void cleanDatabase() {
        duckRepository.deleteAllInBatch();
    }

    @Test
    void shouldPersistNewDuck() {

        DuckRequest request = new DuckRequest(DuckColor.RED, DuckSize.XLARGE, new BigDecimal("10.50"), 20);

        DuckResponse response = duckService.addDuck(request);
        assertNotNull(response.id());

        Duck savedDuck = duckRepository.findById(response.id()) .orElseThrow();

        assertEquals(DuckColor.RED, savedDuck.getColor());
        assertEquals(DuckSize.XLARGE, savedDuck.getSize());
        assertEquals(new BigDecimal("10.50"), savedDuck.getPrice());
        assertEquals(20, savedDuck.getQuantity());
    }

    @Test
    void shouldMergeQuantityForExistingDuck() {

        DuckRequest firstRequest = new DuckRequest(DuckColor.RED, DuckSize.XLARGE, new BigDecimal("10.50"), 20);
        DuckRequest secondRequest = new DuckRequest(DuckColor.RED, DuckSize.XLARGE, new BigDecimal("10.50"), 15);

        DuckResponse first = duckService.addDuck(firstRequest);
        DuckResponse second = duckService.addDuck(secondRequest);

        assertEquals(first.id(), second.id());

        assertEquals(1, duckRepository.count());
        assertEquals(35, second.quantity());
    }

    @Test
    void shouldNotLoseQuantityDuringConcurrentAdditions()
            throws Exception {

        int numberOfRequests = 10;
        int quantityPerRequest = 10;

        ExecutorService executor = Executors.newFixedThreadPool(numberOfRequests);

        CountDownLatch ready = new CountDownLatch(numberOfRequests);
        CountDownLatch start = new CountDownLatch(1);

        try {
            List<Future<?>> futures = new java.util.ArrayList<>();

            for (int i = 0; i < numberOfRequests; i++) {

                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    duckService.addDuck(new DuckRequest(DuckColor.GREEN, DuckSize.MEDIUM, new BigDecimal("12.50"), quantityPerRequest));
                    return null;
                }));
            }

            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();

            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }

        } finally {
            executor.shutdownNow();
        }

        List<Duck> ducks = duckRepository
                .findByColorAndSizeAndPrice(DuckColor.GREEN, DuckSize.MEDIUM, new BigDecimal("12.50"))
                .stream()
                .toList();

        assertEquals(1, ducks.size());
        assertEquals(100, ducks.get(0).getQuantity());
    }

    @Test
    void shouldSoftDeleteDuckAndExcludeItFromListing() {

        DuckResponse created = duckService.addDuck(new DuckRequest(DuckColor.YELLOW, DuckSize.SMALL, new BigDecimal("8.50"), 10));
        duckService.deleteDuck(created.id());

        Duck deletedDuck = duckRepository.findById(created.id()).orElseThrow();
        assertTrue(deletedDuck.getDeleted());
        List<DuckResponse> activeDucks = duckService.getAllDucks();
        assertTrue(activeDucks.isEmpty());
    }
}
