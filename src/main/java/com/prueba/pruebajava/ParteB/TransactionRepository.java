package com.prueba.pruebajava.ParteB;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Consulta nativa de Spring Data JPA por rango de fechas
    List<Transaction> findByTransactionDateBetween(LocalDate startDate, LocalDate endDate);
}