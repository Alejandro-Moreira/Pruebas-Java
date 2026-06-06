package com.prueba.pruebajava.ParteA.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @InjectMocks
    private CommissionService commissionService;

    @Test
    void testTier1_BelowLimit() {
        BigDecimal result = commissionService.calculateCommission(new BigDecimal("500.00"));
        assertEquals(new BigDecimal("25.00"), result);
    }

    @Test
    void testLimit_Exactly1000() {
        BigDecimal result = commissionService.calculateCommission(new BigDecimal("1000.00"));
        assertEquals(new BigDecimal("50.00"), result);
    }

    @Test
    void testTier2_AboveLimit() {
        BigDecimal result = commissionService.calculateCommission(new BigDecimal("1500.00"));
        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void testRounding_HalfUp() {
        BigDecimal result = commissionService.calculateCommission(new BigDecimal("10.555"));
        assertEquals(new BigDecimal("0.53"), result);
    }

    @Test
    void testNegativeAmount_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> commissionService.calculateCommission(new BigDecimal("-100.00")));
    }
}
