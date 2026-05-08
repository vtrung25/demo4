package com.smartcinema.repository;

import com.smartcinema.entity.Transaction;
import com.smartcinema.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionCode(String transactionCode);

    @Query("SELECT t FROM Transaction t WHERE t.booking.id = :bookingId ORDER BY t.createdAt DESC")
    List<Transaction> findByBookingId(@Param("bookingId") Long bookingId);

    @Query("SELECT t FROM Transaction t WHERE t.status = :status ORDER BY t.createdAt DESC")
    List<Transaction> findByStatus(@Param("status") TransactionStatus status);
}

