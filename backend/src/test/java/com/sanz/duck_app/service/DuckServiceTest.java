
package com.sanz.duck_app.service;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.dto.DuckRequest;
import com.sanz.duck_app.dto.DuckResponse;
import com.sanz.duck_app.dto.DuckUpdateRequest;
import com.sanz.duck_app.entity.Duck;
import com.sanz.duck_app.exception.DuckNotFoundException;
import com.sanz.duck_app.repository.DuckRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DuckServiceTest {

    @Mock
    private DuckRepository duckRepository;

    @InjectMocks
    private DuckService duckService;

    private Duck duck;

    @BeforeEach
    void setUp() {
        duck = new Duck();
        duck.setColor(DuckColor.RED);
        duck.setSize(DuckSize.XLARGE);
        duck.setPrice(new BigDecimal("10.50"));
        duck.setQuantity(20);
        duck.setDeleted(false);
    }

    @Test
    void shouldReturnActiveDucksSortedByQuantity() {

        when(duckRepository.findByDeletedFalseOrderByQuantityAsc())
                .thenReturn(List.of(duck));

        List<DuckResponse> response = duckService.getAllDucks();

        assertEquals(1, response.size());
        assertEquals(DuckColor.RED, response.get(0).color());
        assertEquals(20, response.get(0).quantity());

        verify(duckRepository).findByDeletedFalseOrderByQuantityAsc();
    }

    @Test
    void shouldAddDuckAndReturnResponse() {

        DuckRequest request = new DuckRequest(
                DuckColor.RED,
                DuckSize.XLARGE,
                new BigDecimal("10.50"),
                20
        );

        when(duckRepository.findByColorAndSizeAndPrice(
                DuckColor.RED,
                DuckSize.XLARGE,
                new BigDecimal("10.50")
        )).thenReturn(Optional.of(duck));

        DuckResponse response = duckService.addDuck(request);

        verify(duckRepository).addOrMergeDuck(
                "RED",
                "XLARGE",
                new BigDecimal("10.50"),
                20
        );

        assertEquals(DuckColor.RED, response.color());
        assertEquals(DuckSize.XLARGE, response.size());
        assertEquals(20, response.quantity());
    }

    @Test
    void shouldUpdatePriceAndQuantityWithoutChangingColorAndSize() {

        when(duckRepository.findByIdAndDeletedFalse(1)).thenReturn(Optional.of(duck));

        when(duckRepository.save(any(Duck.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DuckUpdateRequest request = new DuckUpdateRequest(new BigDecimal("15.50"), 40);

        DuckResponse response = duckService.updateDuck(1, request);

        assertEquals(new BigDecimal("15.50"), response.price());
        assertEquals(40, response.quantity());

        assertEquals(DuckColor.RED, response.color());
        assertEquals(DuckSize.XLARGE, response.size());

        verify(duckRepository).save(duck);
    }

    @Test
    void shouldSoftDeleteDuck() {

        when(duckRepository.findByIdAndDeletedFalse(1))
                .thenReturn(Optional.of(duck));

        when(duckRepository.save(any(Duck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        duckService.deleteDuck(1);

        assertTrue(duck.getDeleted());

        verify(duckRepository).save(duck);
        verify(duckRepository, never()).deleteById(anyInt());
    }

    @Test
    void shouldThrowExceptionWhenDuckDoesNotExist() {

        when(duckRepository.findByIdAndDeletedFalse(999))
                .thenReturn(Optional.empty());

        assertThrows(
                DuckNotFoundException.class,
                () -> duckService.getDuckById(999)
        );
    }

    @Test
    void shouldNotUpdateDeletedDuck() {

        when(duckRepository.findByIdAndDeletedFalse(1))
                .thenReturn(Optional.empty());

        DuckUpdateRequest request = new DuckUpdateRequest(
                new BigDecimal("15.50"),
                40
        );

        assertThrows(
                DuckNotFoundException.class,
                () -> duckService.updateDuck(1, request)
        );

        verify(duckRepository, never()).save(any(Duck.class));
    }
}
