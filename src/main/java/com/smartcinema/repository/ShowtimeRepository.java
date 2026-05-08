package com.smartcinema.repository;

import com.smartcinema.entity.Showtime;
import com.smartcinema.entity.ShowtimeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    List<Showtime> findByStatus(ShowtimeStatus status);

    @Query("SELECT s FROM Showtime s WHERE s.movie.id = :movieId ORDER BY s.startTime ASC")
    List<Showtime> findByMovieId(@Param("movieId") Long movieId);

    @Query("""
        SELECT s
        FROM Showtime s
        WHERE s.theater.id = :theaterId
          AND (:excludeId IS NULL OR s.id <> :excludeId)
          AND s.startTime < :requestEndWithCleaning
          AND s.endTime > :requestStartWithCleaning
        ORDER BY s.startTime ASC
        """)
    List<Showtime> findConflictingShowtimes(
        @Param("theaterId") Long theaterId,
        @Param("requestStartWithCleaning") LocalDateTime requestStartWithCleaning,
        @Param("requestEndWithCleaning") LocalDateTime requestEndWithCleaning,
        @Param("excludeId") Long excludeId
    );

    @Query("SELECT s FROM Showtime s WHERE s.startTime > :now ORDER BY s.startTime ASC")
    List<Showtime> findAvailableShowtimes(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM Showtime s WHERE s.movie.id = :movieId AND s.startTime > :now ORDER BY s.startTime ASC")
    List<Showtime> findPublicShowtimesByMovieId(@Param("movieId") Long movieId, @Param("now") LocalDateTime now);

    boolean existsByMovieId(Long movieId);

    boolean existsByTheaterId(Long theaterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Showtime s WHERE s.id = :id")
    Optional<Showtime> findByIdForUpdate(@Param("id") Long id);
}
