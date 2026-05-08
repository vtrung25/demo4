package com.smartcinema.repository;

import com.smartcinema.entity.Booking;
import com.smartcinema.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.createdAt DESC")
    List<Booking> findByUserId(@Param("userId") Long userId);

    @Query("SELECT b FROM Booking b WHERE b.status = :status ORDER BY b.createdAt DESC")
    List<Booking> findByStatus(@Param("status") BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.showtime.id = :showtimeId ORDER BY b.createdAt DESC")
    List<Booking> findByShowtimeId(@Param("showtimeId") Long showtimeId);

    boolean existsByShowtimeId(Long showtimeId);

    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.createdAt <= :cutoff ORDER BY b.createdAt ASC")
    List<Booking> findExpiredBookings(@Param("status") BookingStatus status, @Param("cutoff") LocalDateTime cutoff);
}
