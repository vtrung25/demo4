package com.smartcinema.service;

import com.smartcinema.dto.TransactionDTO;
import com.smartcinema.entity.Booking;
import com.smartcinema.entity.BookingStatus;
import com.smartcinema.entity.Transaction;
import com.smartcinema.entity.TransactionStatus;
import com.smartcinema.repository.BookingRepository;
import com.smartcinema.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BookingRepository bookingRepository;
    private final TicketService ticketService;
    private final BookingService bookingService;

    public TransactionDTO createTransaction(Long bookingId, String paymentMethod) {
        bookingService.releaseExpiredPendingBookings();

        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay don dat ve."));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Chi co the thanh toan cho don dang cho xu ly.");
        }

        Transaction transaction = Transaction.builder()
            .booking(booking)
            .amount(booking.getTotalPrice())
            .status(TransactionStatus.PENDING)
            .paymentMethod(paymentMethod)
            .transactionCode(generateTransactionCode())
            .createdAt(LocalDateTime.now())
            .build();

        return toDTO(transactionRepository.save(transaction));
    }

    public TransactionDTO processPayment(Long transactionId, boolean success, String failureReason) {
        bookingService.releaseExpiredPendingBookings();

        Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay giao dich."));

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalArgumentException("Giao dich nay da duoc xu ly.");
        }

        Booking booking = transaction.getBooking();

        if (success) {
            if (booking.getStatus() != BookingStatus.PENDING) {
                throw new IllegalArgumentException("Don dat ve khong con hop le de thanh toan.");
            }

            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setCompletedAt(LocalDateTime.now());
            transactionRepository.save(transaction);

            bookingService.confirmBooking(booking.getId());
            ticketService.activateTicketsForBooking(booking.getId());
        } else {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason(failureReason);
            transaction.setCompletedAt(LocalDateTime.now());
            transactionRepository.save(transaction);

            if (booking.getStatus() == BookingStatus.PENDING) {
                bookingService.cancelBooking(booking.getId(), "Thanh toan that bai: " + safeReason(failureReason));
            }
        }

        return toDTO(transaction);
    }

    public List<TransactionDTO> getTransactionsByBookingId(Long bookingId) {
        return transactionRepository.findByBookingId(bookingId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public TransactionDTO getTransactionByCode(String transactionCode) {
        Transaction transaction = transactionRepository.findByTransactionCode(transactionCode)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay giao dich."));
        return toDTO(transaction);
    }

    public List<TransactionDTO> getTransactionsByStatus(String status) {
        TransactionStatus transactionStatus = TransactionStatus.valueOf(status);
        return transactionRepository.findByStatus(transactionStatus).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private String generateTransactionCode() {
        long timestamp = System.currentTimeMillis();
        int random = new Random().nextInt(100000);
        return "TRX-" + timestamp + "-" + String.format("%05d", random);
    }

    private TransactionDTO toDTO(Transaction transaction) {
        return TransactionDTO.builder()
            .id(transaction.getId())
            .bookingId(transaction.getBooking().getId())
            .amount(transaction.getAmount())
            .status(transaction.getStatus().name())
            .paymentMethod(transaction.getPaymentMethod())
            .transactionCode(transaction.getTransactionCode())
            .createdAt(transaction.getCreatedAt())
            .failureReason(transaction.getFailureReason())
            .build();
    }

    private String safeReason(String reason) {
        return (reason == null || reason.isBlank()) ? "Khong ro ly do" : reason.trim();
    }
}
