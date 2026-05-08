package com.smartcinema.service;

import com.smartcinema.dto.TheaterDTO;
import com.smartcinema.entity.Theater;
import com.smartcinema.repository.ShowtimeRepository;
import com.smartcinema.repository.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TheaterService {

    private final TheaterRepository theaterRepository;
    private final ShowtimeRepository showtimeRepository;

    public List<TheaterDTO> getAllTheaters() {
        return theaterRepository.findAll().stream()
            .sorted(Comparator.comparing(Theater::getName, String.CASE_INSENSITIVE_ORDER))
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public TheaterDTO getTheaterById(Long id) {
        Theater theater = theaterRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phong voi ID: " + id));
        return toDTO(theater);
    }

    public TheaterDTO createTheater(TheaterDTO theaterDTO) {
        String name = normalizeRequired(theaterDTO.getName(), "Ten phong");
        if (theaterRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Phong nay da ton tai.");
        }

        Theater theater = Theater.builder()
            .name(name)
            .numRows(validatePositive(theaterDTO.getNumRows(), "So hang"))
            .seatsPerRow(validatePositive(theaterDTO.getSeatsPerRow(), "So ghe moi hang"))
            .description(normalizeOptional(theaterDTO.getDescription()))
            .cleaningTimeMinutes(validatePositive(defaultCleaningMinutes(theaterDTO.getCleaningTimeMinutes()), "Thoi gian don phong"))
            .build();

        return toDTO(theaterRepository.save(theater));
    }

    public TheaterDTO updateTheater(Long id, TheaterDTO theaterDTO) {
        Theater theater = theaterRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phong voi ID: " + id));

        String name = normalizeRequired(theaterDTO.getName(), "Ten phong");
        if (!theater.getName().equalsIgnoreCase(name) && theaterRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Ten phong da ton tai.");
        }

        Integer numRows = validatePositive(theaterDTO.getNumRows(), "So hang");
        Integer seatsPerRow = validatePositive(theaterDTO.getSeatsPerRow(), "So ghe moi hang");
        boolean hasShowtimes = showtimeRepository.existsByTheaterId(id);
        boolean seatLayoutChanged = !Objects.equals(theater.getNumRows(), numRows)
            || !Objects.equals(theater.getSeatsPerRow(), seatsPerRow);

        if (hasShowtimes && seatLayoutChanged) {
            throw new IllegalArgumentException("Khong the doi so hang/so ghe cua phong da co suat chieu.");
        }

        theater.setName(name);
        theater.setNumRows(numRows);
        theater.setSeatsPerRow(seatsPerRow);
        theater.setDescription(normalizeOptional(theaterDTO.getDescription()));
        theater.setCleaningTimeMinutes(validatePositive(defaultCleaningMinutes(theaterDTO.getCleaningTimeMinutes()), "Thoi gian don phong"));

        return toDTO(theaterRepository.save(theater));
    }

    public void deleteTheater(Long id) {
        Theater theater = theaterRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phong voi ID: " + id));

        if (showtimeRepository.existsByTheaterId(id)) {
            throw new IllegalArgumentException("Khong the xoa phong da co suat chieu.");
        }

        theaterRepository.delete(theater);
    }

    private TheaterDTO toDTO(Theater theater) {
        return TheaterDTO.builder()
            .id(theater.getId())
            .name(theater.getName())
            .numRows(theater.getNumRows())
            .seatsPerRow(theater.getSeatsPerRow())
            .description(theater.getDescription())
            .cleaningTimeMinutes(theater.getCleaningTimeMinutes())
            .build();
    }

    private Integer defaultCleaningMinutes(Integer value) {
        return value == null ? 15 : value;
    }

    private Integer validatePositive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(fieldName + " phai lon hon 0.");
        }
        return value;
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
