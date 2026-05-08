package com.smartcinema.repository;

import com.smartcinema.entity.Movie;
import com.smartcinema.entity.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatus(MovieStatus status);

    Optional<Movie> findByTitle(String title);

    Optional<Movie> findByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByIdNotAndTitleIgnoreCase(Long id, String title);

    boolean existsByGenres_Id(Long genreId);

    @Query("SELECT m FROM Movie m WHERE m.status = 'NOW_SHOWING' OR m.status = 'UPCOMING' ORDER BY m.releaseDate ASC")
    List<Movie> findAvailableMovies();
}
