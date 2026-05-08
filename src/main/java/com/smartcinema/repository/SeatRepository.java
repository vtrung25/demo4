package com.smartcinema.repository;

import com.smartcinema.entity.Seat;
import com.smartcinema.entity.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    @Query("SELECT s FROM Seat s WHERE s.showtime.id = :showtimeId ORDER BY s.rowNum, s.seatNumber")
    List<Seat> findByShowtimeId(@Param("showtimeId") Long showtimeId);

    @Query("SELECT s FROM Seat s WHERE s.showtime.id = :showtimeId AND s.status = :status")
    List<Seat> findByShowtimeIdAndStatus(@Param("showtimeId") Long showtimeId, @Param("status") SeatStatus status);

    @Query("SELECT COUNT(s) FROM Seat s WHERE s.showtime.id = :showtimeId AND s.status = 'BOOKED'")
    Integer countBookedSeats(@Param("showtimeId") Long showtimeId);

    @Query("SELECT s FROM Seat s WHERE s.showtime.id = :showtimeId AND s.rowNum = :row AND s.seatNumber = :seat")
    Optional<Seat> findByShowtimeAndPosition(@Param("showtimeId") Long showtimeId, @Param("row") Integer row, @Param("seat") Integer seat);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :id")
    Optional<Seat> findByIdForUpdate(@Param("id") Long id);

    void deleteByShowtimeId(Long showtimeId);
}
