package com.smartcinema.service;

import com.smartcinema.dto.GenreDTO;
import com.smartcinema.entity.Genre;
import com.smartcinema.repository.GenreRepository;
import com.smartcinema.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GenreService {

    private final GenreRepository genreRepository;
    private final MovieRepository movieRepository;

    public List<GenreDTO> getAllGenres() {
        return genreRepository.findAll().stream()
            .sorted(Comparator.comparing(Genre::getName, String.CASE_INSENSITIVE_ORDER))
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public GenreDTO getGenreById(Long id) {
        Genre genre = genreRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay the loai voi ID: " + id));
        return toDTO(genre);
    }

    public GenreDTO createGenre(GenreDTO genreDTO) {
        String name = normalizeRequired(genreDTO.getName(), "Ten the loai");
        if (genreRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("The loai nay da ton tai.");
        }

        Genre genre = Genre.builder()
            .name(name)
            .description(normalizeOptional(genreDTO.getDescription()))
            .build();

        return toDTO(genreRepository.save(genre));
    }

    public GenreDTO updateGenre(Long id, GenreDTO genreDTO) {
        Genre genre = genreRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay the loai voi ID: " + id));

        String name = normalizeRequired(genreDTO.getName(), "Ten the loai");
        if (!genre.getName().equalsIgnoreCase(name) && genreRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Ten the loai da ton tai.");
        }

        genre.setName(name);
        genre.setDescription(normalizeOptional(genreDTO.getDescription()));
        return toDTO(genreRepository.save(genre));
    }

    public void deleteGenre(Long id) {
        Genre genre = genreRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay the loai voi ID: " + id));

        if (movieRepository.existsByGenres_Id(id)) {
            throw new IllegalArgumentException("Khong the xoa the loai dang duoc su dung trong phim.");
        }

        genreRepository.delete(genre);
    }

    private GenreDTO toDTO(Genre genre) {
        return GenreDTO.builder()
            .id(genre.getId())
            .name(genre.getName())
            .description(genre.getDescription())
            .build();
    }

    private String normalizeRequired(String value, String fieldName) {
        String normalized = normalizeOptional(value);
        if (normalized == null) {
            throw new IllegalArgumentException(fieldName + " khong duoc de trong.");
        }
        return normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
