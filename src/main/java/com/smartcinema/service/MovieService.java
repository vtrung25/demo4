package com.smartcinema.service;

import com.smartcinema.dto.MovieDTO;
import com.smartcinema.entity.Genre;
import com.smartcinema.entity.Movie;
import com.smartcinema.entity.MovieStatus;
import com.smartcinema.repository.GenreRepository;
import com.smartcinema.repository.MovieRepository;
import com.smartcinema.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final ShowtimeRepository showtimeRepository;

    public List<MovieDTO> getAllMovies() {
        return movieRepository.findAll().stream()
            .sorted(Comparator.comparing(Movie::getId).reversed())
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<MovieDTO> getMoviesByStatus(String status) {
        MovieStatus movieStatus = parseStatus(status);
        return movieRepository.findByStatus(movieStatus).stream()
            .sorted(Comparator.comparing(Movie::getReleaseDate, Comparator.nullsLast(LocalDate::compareTo)).reversed())
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public List<MovieDTO> getAvailableMovies() {
        return movieRepository.findAvailableMovies().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public MovieDTO getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phim voi ID: " + id));
        return toDTO(movie);
    }

    public MovieDTO createMovie(MovieDTO movieDTO) {
        String title = normalizeRequired(movieDTO.getTitle(), "Ten phim");
        if (movieRepository.existsByTitleIgnoreCase(title)) {
            throw new IllegalArgumentException("Phim nay da ton tai.");
        }

        Set<Genre> genres = resolveGenres(movieDTO.getGenreIds());
        MovieStatus status = parseStatus(movieDTO.getStatus());
        Movie movie = Movie.builder()
            .title(title)
            .originalTitle(defaultIfBlank(movieDTO.getOriginalTitle(), title))
            .description(normalizeOptional(movieDTO.getDescription()))
            .posterImageUrl(normalizeOptional(movieDTO.getPosterImageUrl()))
            .trailerUrl(normalizeOptional(movieDTO.getTrailerUrl()))
            .releaseDate(validateReleaseDate(movieDTO.getReleaseDate()))
            .durationMinutes(validateDuration(movieDTO.getDurationMinutes()))
            .director(normalizeOptional(movieDTO.getDirector()))
            .cast(normalizeOptional(movieDTO.getCast()))
            .rated(normalizeOptional(movieDTO.getRated()))
            .status(status)
            .rating(validateRating(movieDTO.getRating()))
            .genres(genres)
            .build();

        return toDTO(movieRepository.save(movie));
    }

    public MovieDTO updateMovie(Long id, MovieDTO movieDTO) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phim voi ID: " + id));

        String title = normalizeRequired(movieDTO.getTitle(), "Ten phim");
        if (!movie.getTitle().equalsIgnoreCase(title) && movieRepository.existsByIdNotAndTitleIgnoreCase(id, title)) {
            throw new IllegalArgumentException("Ten phim da ton tai.");
        }

        movie.setTitle(title);
        movie.setOriginalTitle(defaultIfBlank(movieDTO.getOriginalTitle(), title));
        movie.setDescription(normalizeOptional(movieDTO.getDescription()));
        movie.setPosterImageUrl(normalizeOptional(movieDTO.getPosterImageUrl()));
        movie.setTrailerUrl(normalizeOptional(movieDTO.getTrailerUrl()));
        movie.setReleaseDate(validateReleaseDate(movieDTO.getReleaseDate()));
        movie.setDurationMinutes(validateDuration(movieDTO.getDurationMinutes()));
        movie.setDirector(normalizeOptional(movieDTO.getDirector()));
        movie.setCast(normalizeOptional(movieDTO.getCast()));
        movie.setRated(normalizeOptional(movieDTO.getRated()));
        movie.setStatus(parseStatus(movieDTO.getStatus()));
        movie.setRating(validateRating(movieDTO.getRating()));
        movie.setGenres(resolveGenres(movieDTO.getGenreIds()));

        return toDTO(movieRepository.save(movie));
    }

    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phim voi ID: " + id));

        if (showtimeRepository.existsByMovieId(id)) {
            throw new IllegalArgumentException("Khong the xoa phim da co suat chieu.");
        }

        movieRepository.delete(movie);
    }

    private MovieDTO toDTO(Movie movie) {
        Set<Long> genreIds = movie.getGenres().stream()
            .map(Genre::getId)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> genreNames = movie.getGenres().stream()
            .map(Genre::getName)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .collect(Collectors.toCollection(LinkedHashSet::new));

        return MovieDTO.builder()
            .id(movie.getId())
            .title(movie.getTitle())
            .originalTitle(movie.getOriginalTitle())
            .description(movie.getDescription())
            .posterImageUrl(movie.getPosterImageUrl())
            .trailerUrl(movie.getTrailerUrl())
            .releaseDate(movie.getReleaseDate())
            .durationMinutes(movie.getDurationMinutes())
            .director(movie.getDirector())
            .cast(movie.getCast())
            .rated(movie.getRated())
            .status(movie.getStatus().name())
            .rating(movie.getRating())
            .genreIds(genreIds)
            .genreNames(genreNames)
            .build();
    }

    private Set<Genre> resolveGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new LinkedHashSet<>();
        }

        return genreIds.stream()
            .map(id -> genreRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay the loai voi ID: " + id)))
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private MovieStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Trang thai phim khong duoc de trong.");
        }

        try {
            return MovieStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Trang thai phim khong hop le.");
        }
    }

    private Integer validateDuration(Integer duration) {
        if (duration == null || duration <= 0) {
            throw new IllegalArgumentException("Thoi luong phim phai lon hon 0.");
        }
        return duration;
    }

    private LocalDate validateReleaseDate(LocalDate releaseDate) {
        if (releaseDate == null) {
            throw new IllegalArgumentException("Ngay khoi chieu khong duoc de trong.");
        }
        return releaseDate;
    }

    private Double validateRating(Double rating) {
        if (rating == null) {
            return 0.0;
        }
        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Danh gia phai nam trong khoang 0-10.");
        }
        return rating;
    }

    private String normalizeRequired(String value, String fieldName) {
        String normalized = normalizeOptional(value);
        if (normalized == null) {
            throw new IllegalArgumentException(fieldName + " khong duoc de trong.");
        }
        return normalized;
    }

    private String defaultIfBlank(String value, String defaultValue) {
        String normalized = normalizeOptional(value);
        return normalized != null ? normalized : defaultValue;
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
