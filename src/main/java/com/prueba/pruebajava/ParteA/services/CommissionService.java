package com.prueba.pruebajava.ParteA.services;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CommissionService {

    private static final BigDecimal TIER_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal RATE_TIER_1 = new BigDecimal("0.05");
    private static final BigDecimal RATE_TIER_2 = new BigDecimal("0.10");

    public BigDecimal calculateCommission(BigDecimal salesAmount) {
        if (salesAmount == null || salesAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto de ventas no puede ser nulo o negativo");
        }

        BigDecimal commission;

        if (salesAmount.compareTo(TIER_LIMIT) <= 0) {
            // Hasta $1000: 5%
            commission = salesAmount.multiply(RATE_TIER_1);
        } else {
            // Más de $1000: 5% de los primeros $1000 + 10% del excedente
            BigDecimal tier1Commission = TIER_LIMIT.multiply(RATE_TIER_1);
            BigDecimal excessAmount = salesAmount.subtract(TIER_LIMIT);
            BigDecimal tier2Commission = excessAmount.multiply(RATE_TIER_2);
            
            commission = tier1Commission.add(tier2Commission);
        }

        return commission.setScale(2, RoundingMode.HALF_UP);
    }
}