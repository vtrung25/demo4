package com.smartcinema.service;

import com.smartcinema.dto.TicketDTO;
import com.smartcinema.entity.Booking;
import com.smartcinema.entity.Seat;
import com.smartcinema.entity.Ticket;
import com.smartcinema.entity.TicketStatus;
import com.smartcinema.repository.BookingRepository;
import com.smartcinema.repository.SeatRepository;
import com.smartcinema.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    public List<TicketDTO> createTicketsForBooking(Long bookingId, Set<Long> seatIds) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay don dat ve."));

        List<Ticket> existingTickets = ticketRepository.findByBookingId(bookingId);
        if (!existingTickets.isEmpty()) {
            return existingTickets.stream()
                .sorted(ticketComparator())
                .map(this::toDTO)
                .collect(Collectors.toList());
        }

        List<Long> orderedSeatIds = seatIds.stream().sorted().collect(Collectors.toList());
        List<Ticket> tickets = new ArrayList<>();

        for (Long seatId : orderedSeatIds) {
            Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ghe."));

            Ticket ticket = Ticket.builder()
                .booking(booking)
                .seat(seat)
                .price(booking.getShowtime().getPrice())
                .ticketCode(generateTicketCode())
                .status(TicketStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .build();

            tickets.add(ticketRepository.save(ticket));
        }

        booking.setTickets(new LinkedHashSet<>(tickets));
        bookingRepository.save(booking);

        return tickets.stream()
            .sorted(ticketComparator())
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<TicketDTO> activateTicketsForBooking(Long bookingId) {
        List<Ticket> tickets = ticketRepository.findByBookingId(bookingId);
        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.RESERVED) {
                ticket.setStatus(TicketStatus.VALID);
                ticketRepository.save(ticket);
            }
        }
        return ticketRepository.findByBookingId(bookingId).stream()
            .sorted(ticketComparator())
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<TicketDTO> getTicketsByBookingId(Long bookingId) {
        return ticketRepository.findByBookingId(bookingId).stream()
            .sorted(ticketComparator())
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public TicketDTO getTicketByCode(String ticketCode) {
        Ticket ticket = ticketRepository.findByTicketCode(ticketCode)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ve."));
        return toDTO(ticket);
    }

    public TicketDTO validateAndUseTicket(String ticketCode) {
        Ticket ticket = ticketRepository.findByTicketCode(ticketCode)
            .orElseThrow(() -> new IllegalArgumentException("Ma ve khong hop le."));

        if (ticket.getStatus() == TicketStatus.RESERVED) {
            throw new IllegalArgumentException("Ve nay chua duoc xac nhan thanh toan.");
        }
        if (ticket.getStatus() == TicketStatus.USED) {
            throw new IllegalArgumentException("Ve nay da duoc su dung.");
        }
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new IllegalArgumentException("Ve nay da bi huy.");
        }
        if (LocalDateTime.now().isAfter(ticket.getBooking().getShowtime().getEndTime())) {
            throw new IllegalArgumentException("Suat chieu nay da ket thuc.");
        }

        ticket.setStatus(TicketStatus.USED);
        ticket.setUsedAt(LocalDateTime.now());
        return toDTO(ticketRepository.save(ticket));
    }

    private String generateTicketCode() {
        Random random = new Random();
        String ticketCode;
        do {
            long timestamp = System.currentTimeMillis();
            int suffix = random.nextInt(10000);
            ticketCode = "SCT-" + timestamp + "-" + String.format("%04d", suffix);
        } while (ticketRepository.existsByTicketCode(ticketCode));
        return ticketCode;
    }

    private Comparator<Ticket> ticketComparator() {
        return Comparator
            .comparing((Ticket ticket) -> ticket.getSeat().getRowNum())
            .thenComparing(ticket -> ticket.getSeat().getSeatNumber());
    }

    private TicketDTO toDTO(Ticket ticket) {
        Seat seat = ticket.getSeat();
        String seatLabel = "Hang " + (char) ('A' + seat.getRowNum() - 1) + seat.getSeatNumber();

        return TicketDTO.builder()
            .id(ticket.getId())
            .bookingId(ticket.getBooking().getId())
            .seatId(ticket.getSeat().getId())
            .seatLabel(seatLabel)
            .price(ticket.getPrice())
            .ticketCode(ticket.getTicketCode())
            .status(ticket.getStatus().name())
            .build();
    }
}
