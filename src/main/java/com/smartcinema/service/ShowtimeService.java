package com.smartcinema.service;

import com.smartcinema.dto.ShowtimeDTO;
import com.smartcinema.entity.Movie;
import com.smartcinema.entity.Seat;
import com.smartcinema.entity.SeatStatus;
import com.smartcinema.entity.Showtime;
import com.smartcinema.entity.ShowtimeStatus;
import com.smartcinema.entity.Theater;
import com.smartcinema.repository.BookingRepository;
import com.smartcinema.repository.MovieRepository;
import com.smartcinema.repository.SeatRepository;
import com.smartcinema.repository.ShowtimeRepository;
import com.smartcinema.repository.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public List<ShowtimeDTO> getAllShowtimes() {
        synchronizeRuntimeState();
        return showtimeRepository.findAll().stream()
            .sorted(Comparator.comparing(Showtime::getStartTime))
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<ShowtimeDTO> getAvailableShowtimes() {
        synchronizeRuntimeState();
        LocalDateTime now = LocalDateTime.now();
        return showtimeRepository.findAvailableShowtimes(now).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<ShowtimeDTO> getShowtimesByMovieId(Long movieId) {
        synchronizeRuntimeState();
        LocalDateTime now = LocalDateTime.now();
        return showtimeRepository.findPublicShowtimesByMovieId(movieId, now).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public ShowtimeDTO getShowtimeById(Long id) {
        synchronizeRuntimeState();
        Showtime showtime = showtimeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay suat chieu voi ID: " + id));
        return toDTO(showtime);
    }

    public ShowtimeDTO createShowtime(ShowtimeDTO showtimeDTO) {
        synchronizeRuntimeState();

        Movie movie = movieRepository.findById(showtimeDTO.getMovieId())
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phim."));
        Theater theater = theaterRepository.findById(showtimeDTO.getTheaterId())
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phong."));

        validateShowtimeInput(movie, showtimeDTO, true);
        validateTheaterConflict(theater.getId(), showtimeDTO.getStartTime(), showtimeDTO.getEndTime(), null);

        int totalSeats = theater.getNumRows() * theater.getSeatsPerRow();
        Showtime showtime = Showtime.builder()
            .movie(movie)
            .theater(theater)
            .startTime(showtimeDTO.getStartTime())
            .endTime(showtimeDTO.getEndTime())
            .price(showtimeDTO.getPrice())
            .status(resolveStatus(showtimeDTO.getStartTime(), showtimeDTO.getEndTime()))
            .totalSeats(totalSeats)
            .availableSeats(totalSeats)
            .bookedSeats(0)
            .build();

        Showtime savedShowtime = showtimeRepository.save(showtime);
        recreateSeats(savedShowtime);
        return toDTO(savedShowtime);
    }

    public ShowtimeDTO updateShowtime(Long id, ShowtimeDTO showtimeDTO) {
        synchronizeRuntimeState();

        Showtime showtime = showtimeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay suat chieu voi ID: " + id));
        Movie movie = movieRepository.findById(showtimeDTO.getMovieId())
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phim."));
        Theater theater = theaterRepository.findById(showtimeDTO.getTheaterId())
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phong."));

        validateShowtimeInput(movie, showtimeDTO, false);
        validateTheaterConflict(theater.getId(), showtimeDTO.getStartTime(), showtimeDTO.getEndTime(), id);

        boolean hasBookings = bookingRepository.existsByShowtimeId(id);
        boolean structuralChange = !Objects.equals(showtime.getMovie().getId(), showtimeDTO.getMovieId())
            || !Objects.equals(showtime.getTheater().getId(), showtimeDTO.getTheaterId())
            || !Objects.equals(showtime.getStartTime(), showtimeDTO.getStartTime())
            || !Objects.equals(showtime.getEndTime(), showtimeDTO.getEndTime())
            || !Objects.equals(showtime.getPrice(), showtimeDTO.getPrice());

        if (hasBookings && structuralChange) {
            throw new IllegalArgumentException("Khong the sua lich chieu da co booking. Hay tao suat chieu moi.");
        }

        Long oldTheaterId = showtime.getTheater().getId();
        int totalSeats = theater.getNumRows() * theater.getSeatsPerRow();
        boolean seatLayoutChanged = !Objects.equals(oldTheaterId, theater.getId())
            || !Objects.equals(showtime.getTotalSeats(), totalSeats);

        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setStartTime(showtimeDTO.getStartTime());
        showtime.setEndTime(showtimeDTO.getEndTime());
        showtime.setPrice(showtimeDTO.getPrice());
        showtime.setStatus(resolveStatus(showtimeDTO.getStartTime(), showtimeDTO.getEndTime()));

        if (!hasBookings) {
            showtime.setTotalSeats(totalSeats);
            showtime.setBookedSeats(0);
            showtime.setAvailableSeats(totalSeats);
        }

        Showtime updatedShowtime = showtimeRepository.save(showtime);

        if (!hasBookings && seatLayoutChanged) {
            recreateSeats(updatedShowtime);
        }

        return toDTO(updatedShowtime);
    }

    public void deleteShowtime(Long id) {
        synchronizeRuntimeState();

        if (!showtimeRepository.existsById(id)) {
            throw new IllegalArgumentException("Khong tim thay suat chieu voi ID: " + id);
        }
        if (bookingRepository.existsByShowtimeId(id)) {
            throw new IllegalArgumentException("Khong the xoa suat chieu da co booking.");
        }

        seatRepository.deleteByShowtimeId(id);
        showtimeRepository.deleteById(id);
    }

    public void updateShowtimeStatus() {
        refreshShowtimeStatuses();
    }

    public void validateTheaterConflict(Long theaterId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Thoi gian bat dau va ket thuc khong duoc de trong.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Thoi gian ket thuc phai sau thoi gian bat dau.");
        }

        Theater theater = theaterRepository.findById(theaterId)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phong."));
        LocalDateTime requestStartWithCleaning = startTime.minusMinutes(theater.getCleaningTimeMinutes());
        LocalDateTime requestEndWithCleaning = endTime.plusMinutes(theater.getCleaningTimeMinutes());

        List<Showtime> conflicts = showtimeRepository.findConflictingShowtimes(
            theaterId,
            requestStartWithCleaning,
            requestEndWithCleaning,
            excludeId
        );

        if (!conflicts.isEmpty()) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
            Showtime existing = conflicts.get(0);
            LocalDateTime existingReadyAt = existing.getEndTime().plusMinutes(theater.getCleaningTimeMinutes());
            throw new IllegalArgumentException(
                "Phòng \"" + existing.getTheater().getName() + "\" đang có lịch từ "
                    + existing.getStartTime().format(fmt)
                    + " đến " + existingReadyAt.format(fmt)
                    + " (đã tính thời gian dọn phòng " + theater.getCleaningTimeMinutes() + " phút)."
            );
        }
    }

    private void validateShowtimeInput(Movie movie, ShowtimeDTO showtimeDTO, boolean creating) {
        if (showtimeDTO.getStartTime() == null || showtimeDTO.getEndTime() == null) {
            throw new IllegalArgumentException("Thoi gian bat dau va ket thuc khong duoc de trong.");
        }
        if (!showtimeDTO.getEndTime().isAfter(showtimeDTO.getStartTime())) {
            throw new IllegalArgumentException("Thoi gian ket thuc phai sau thoi gian bat dau.");
        }
        if (creating && !showtimeDTO.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Chi co the tao suat chieu trong tuong lai.");
        }
        if (showtimeDTO.getPrice() == null || showtimeDTO.getPrice() <= 0) {
            throw new IllegalArgumentException("Gia ve phai lon hon 0.");
        }

        long movieMinutes = java.time.Duration.between(showtimeDTO.getStartTime(), showtimeDTO.getEndTime()).toMinutes();
        if (movieMinutes < movie.getDurationMinutes()) {
            throw new IllegalArgumentException("Thoi gian chieu khong du cho thoi luong phim.");
        }
    }

    private void recreateSeats(Showtime showtime) {
        seatRepository.deleteByShowtimeId(showtime.getId());
        Theater theater = showtime.getTheater();
        for (int row = 1; row <= theater.getNumRows(); row++) {
            for (int seatNum = 1; seatNum <= theater.getSeatsPerRow(); seatNum++) {
                Seat seat = Seat.builder()
                    .showtime(showtime)
                    .rowNum(row)
                    .seatNumber(seatNum)
                    .status(SeatStatus.AVAILABLE)
                    .seatType(String.valueOf((char) ('A' + row - 1)))
                    .build();
                seatRepository.save(seat);
            }
        }
    }

    private void synchronizeRuntimeState() {
        bookingService.releaseExpiredPendingBookings();
        refreshShowtimeStatuses();
    }

    private void refreshShowtimeStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<Showtime> showtimes = showtimeRepository.findAll();
        for (Showtime showtime : showtimes) {
            ShowtimeStatus nextStatus = resolveStatus(showtime.getStartTime(), showtime.getEndTime(), now);
            if (showtime.getStatus() != nextStatus) {
                showtime.setStatus(nextStatus);
                showtimeRepository.save(showtime);
            }
        }
    }

    private ShowtimeStatus resolveStatus(LocalDateTime startTime, LocalDateTime endTime) {
        return resolveStatus(startTime, endTime, LocalDateTime.now());
    }

    private ShowtimeStatus resolveStatus(LocalDateTime startTime, LocalDateTime endTime, LocalDateTime now) {
        if (!now.isBefore(endTime)) {
            return ShowtimeStatus.ENDED;
        }
        if (!now.isBefore(startTime)) {
            return ShowtimeStatus.ONGOING;
        }
        return ShowtimeStatus.UPCOMING;
    }

    private ShowtimeDTO toDTO(Showtime showtime) {
        return ShowtimeDTO.builder()
            .id(showtime.getId())
            .movieId(showtime.getMovie().getId())
            .movieTitle(showtime.getMovie().getTitle())
            .theaterId(showtime.getTheater().getId())
            .theaterName(showtime.getTheater().getName())
            .startTime(showtime.getStartTime())
            .endTime(showtime.getEndTime())
            .price(showtime.getPrice())
            .status(showtime.getStatus().name())
            .totalSeats(showtime.getTotalSeats())
            .availableSeats(showtime.getAvailableSeats())
            .bookedSeats(showtime.getBookedSeats())
            .build();
    }
}
