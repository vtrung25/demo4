package com.smartcinema.service;

import com.smartcinema.dto.SeatDTO;
import com.smartcinema.entity.Seat;
import com.smartcinema.entity.SeatStatus;
import com.smartcinema.repository.SeatRepository;
import com.smartcinema.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SeatService {

    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingService bookingService;

    public List<SeatDTO> getSeatsForShowtime(Long showtimeId) {
        bookingService.releaseExpiredPendingBookings();
        ensureShowtimeExists(showtimeId);
        return seatRepository.findByShowtimeId(showtimeId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<SeatDTO> getAvailableSeats(Long showtimeId) {
        bookingService.releaseExpiredPendingBookings();
        ensureShowtimeExists(showtimeId);
        return seatRepository.findByShowtimeIdAndStatus(showtimeId, SeatStatus.AVAILABLE).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public SeatDTO getSeatById(Long seatId) {
        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ghe."));
        return toDTO(seat);
    }

    public boolean isSeatAvailable(Long seatId) {
        bookingService.releaseExpiredPendingBookings();
        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ghe."));
        return seat.getStatus() == SeatStatus.AVAILABLE;
    }

    public void updateSeatStatus(Long seatId, SeatStatus status) {
        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ghe."));
        seat.setStatus(status);
        seatRepository.save(seat);
    }

    private void ensureShowtimeExists(Long showtimeId) {
        if (!showtimeRepository.existsById(showtimeId)) {
            throw new IllegalArgumentException("Khong tim thay suat chieu.");
        }
    }

    private SeatDTO toDTO(Seat seat) {
        return SeatDTO.builder()
            .id(seat.getId())
            .showtimeId(seat.getShowtime().getId())
            .rowNum(seat.getRowNum())
            .seatNumber(seat.getSeatNumber())
            .status(seat.getStatus().name())
            .seatType(seat.getSeatType())
            .build();
    }
}
