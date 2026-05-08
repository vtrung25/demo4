package com.smartcinema.service;

import com.smartcinema.dto.BookingDTO;
import com.smartcinema.entity.Booking;
import com.smartcinema.entity.BookingStatus;
import com.smartcinema.entity.Seat;
import com.smartcinema.entity.SeatStatus;
import com.smartcinema.entity.Showtime;
import com.smartcinema.entity.ShowtimeStatus;
import com.smartcinema.entity.Ticket;
import com.smartcinema.entity.TicketStatus;
import com.smartcinema.entity.User;
import com.smartcinema.repository.BookingRepository;
import com.smartcinema.repository.SeatRepository;
import com.smartcinema.repository.ShowtimeRepository;
import com.smartcinema.repository.TicketRepository;
import com.smartcinema.repository.UserRepository;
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
public class BookingService {

    private static final int MAX_SEATS_PER_BOOKING = 10;
    private static final int PAYMENT_HOLD_MINUTES = 10;

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketService ticketService;

    public List<BookingDTO> getUserBookings(Long userId) {
        releaseExpiredPendingBookings();
        return bookingRepository.findByUserId(userId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<BookingDTO> getAllBookings() {
        releaseExpiredPendingBookings();
        return bookingRepository.findAll().stream()
            .sorted(Comparator.comparing(Booking::getCreatedAt).reversed())
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public BookingDTO getBookingById(Long id) {
        releaseExpiredPendingBookings();
        Booking booking = bookingRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay don dat ve."));
        return toDTO(booking);
    }

    public BookingDTO createBooking(Long userId, Long showtimeId, Set<Long> seatIds) {
        releaseExpiredPendingBookings();

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay nguoi dung."));
        validateSeatSelection(seatIds);

        Showtime showtime = showtimeRepository.findByIdForUpdate(showtimeId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay suat chieu."));
        validateShowtimeBookable(showtime, seatIds.size());

        List<Long> orderedSeatIds = seatIds.stream().sorted().collect(Collectors.toList());
        List<Seat> seats = new ArrayList<>();
        for (Long seatId : orderedSeatIds) {
            Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ghe voi ID: " + seatId));

            if (!seat.getShowtime().getId().equals(showtimeId)) {
                throw new IllegalArgumentException("Ghe khong thuoc suat chieu nay.");
            }
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new IllegalArgumentException("Ghe " + buildSeatLabel(seat) + " vua duoc nguoi khac chon. Vui long chon ghe khac.");
            }

            seats.add(seat);
        }

        Booking booking = Booking.builder()
            .user(user)
            .showtime(showtime)
            .totalPrice(showtime.getPrice() * seats.size())
            .status(BookingStatus.PENDING)
            .createdAt(LocalDateTime.now())
            .tickets(new LinkedHashSet<>())
            .build();

        Booking savedBooking = bookingRepository.save(booking);

        List<Ticket> tickets = new ArrayList<>();
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.BOOKED);
            seatRepository.save(seat);

            Ticket ticket = Ticket.builder()
                .booking(savedBooking)
                .seat(seat)
                .price(showtime.getPrice())
                .ticketCode(generateTicketCode())
                .status(TicketStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .build();
            tickets.add(ticketRepository.save(ticket));
        }

        savedBooking.setTickets(new LinkedHashSet<>(tickets));
        refreshSeatCounters(showtime);
        showtimeRepository.save(showtime);

        return toDTO(savedBooking);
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

    public BookingDTO confirmBooking(Long bookingId) {
        releaseExpiredPendingBookings();

        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay don dat ve."));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Chi co the xac nhan don dang cho thanh toan.");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        return toDTO(bookingRepository.save(booking));
    }

    public void cancelBooking(Long bookingId, String reason) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay don dat ve."));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Don dat ve nay da bi huy.");
        }

        cancelBookingInternal(booking, normalizeReason(reason));
    }

    public boolean isShowtimeFull(Long showtimeId) {
        releaseExpiredPendingBookings();
        Showtime showtime = showtimeRepository.findById(showtimeId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay suat chieu."));
        return showtime.getAvailableSeats() <= 0;
    }

    public Integer getAvailableSeatsCount(Long showtimeId) {
        releaseExpiredPendingBookings();
        Showtime showtime = showtimeRepository.findById(showtimeId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay suat chieu."));
        return showtime.getAvailableSeats();
    }

    public boolean isOwnedByUser(Long bookingId, Long userId) {
        return bookingRepository.findById(bookingId)
            .map(booking -> booking.getUser().getId().equals(userId))
            .orElse(false);
    }

    public void releaseExpiredPendingBookings() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(PAYMENT_HOLD_MINUTES);
        List<Booking> expiredBookings = bookingRepository.findExpiredBookings(BookingStatus.PENDING, cutoff);
        for (Booking booking : expiredBookings) {
            cancelBookingInternal(booking, "Het thoi gian thanh toan");
        }
    }

    private void cancelBookingInternal(Booking booking, String reason) {
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return;
        }

        Showtime showtime = showtimeRepository.findByIdForUpdate(booking.getShowtime().getId())
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay suat chieu."));

        for (Ticket ticket : booking.getTickets()) {
            Seat seat = seatRepository.findByIdForUpdate(ticket.getSeat().getId())
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ghe."));

            if (seat.getStatus() == SeatStatus.BOOKED) {
                seat.setStatus(SeatStatus.AVAILABLE);
                seatRepository.save(seat);
            }

            if (ticket.getStatus() != TicketStatus.CANCELLED) {
                ticket.setStatus(TicketStatus.CANCELLED);
                ticketRepository.save(ticket);
            }
        }

        refreshSeatCounters(showtime);
        showtimeRepository.save(showtime);

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(reason);
        bookingRepository.save(booking);
    }

    private void validateShowtimeBookable(Showtime showtime, int selectedSeatCount) {
        LocalDateTime now = LocalDateTime.now();
        if (showtime.getStatus() != ShowtimeStatus.UPCOMING || !showtime.getStartTime().isAfter(now)) {
            throw new IllegalArgumentException("Suat chieu nay da qua gio dat ve.");
        }
        if (showtime.getAvailableSeats() < selectedSeatCount) {
            throw new IllegalArgumentException("So ghe con trong khong du.");
        }
    }

    private void validateSeatSelection(Set<Long> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Phai chon it nhat mot ghe.");
        }
        if (seatIds.size() > MAX_SEATS_PER_BOOKING) {
            throw new IllegalArgumentException("Khong the dat qua " + MAX_SEATS_PER_BOOKING + " ghe trong mot lan.");
        }
    }

    private void refreshSeatCounters(Showtime showtime) {
        int bookedSeats = seatRepository.countBookedSeats(showtime.getId());
        showtime.setBookedSeats(bookedSeats);
        showtime.setAvailableSeats(Math.max(showtime.getTotalSeats() - bookedSeats, 0));
    }

    private BookingDTO toDTO(Booking booking) {
        Set<Ticket> tickets = booking.getTickets();
        if (tickets == null) tickets = new LinkedHashSet<>();

        List<Ticket> orderedTickets = tickets.stream()
            .sorted(Comparator
                .comparing((Ticket ticket) -> ticket.getSeat().getRowNum())
                .thenComparing(ticket -> ticket.getSeat().getSeatNumber()))
            .collect(Collectors.toList());

        Set<Long> seatIds = orderedTickets.stream()
            .map(ticket -> ticket.getSeat().getId())
            .collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> seatLabels = orderedTickets.stream()
            .map(ticket -> buildSeatLabel(ticket.getSeat()))
            .collect(Collectors.toCollection(LinkedHashSet::new));

        return BookingDTO.builder()
            .id(booking.getId())
            .userId(booking.getUser().getId())
            .showtimeId(booking.getShowtime().getId())
            .movieTitle(booking.getShowtime().getMovie().getTitle())
            .movieImageUrl(booking.getShowtime().getMovie().getPosterImageUrl())
            .theaterName(booking.getShowtime().getTheater().getName())
            .startTime(booking.getShowtime().getStartTime())
            .totalPrice(booking.getTotalPrice())
            .status(booking.getStatus().name())
            .seatIds(seatIds)
            .seatLabels(seatLabels)
            .createdAt(booking.getCreatedAt())
            .build();
    }

    private String buildSeatLabel(Seat seat) {
        return "" + (char) ('A' + seat.getRowNum() - 1) + seat.getSeatNumber();
    }

    private String normalizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "Khong co ly do";
        }
        return reason.trim();
    }
}
