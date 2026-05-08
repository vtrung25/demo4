package com.smartcinema;

import com.smartcinema.entity.Movie;
import com.smartcinema.entity.MovieStatus;
import com.smartcinema.entity.Theater;
import com.smartcinema.repository.MovieRepository;
import com.smartcinema.repository.TheaterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AdminPageSmokeTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheaterRepository theaterRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void movieCreatePageRenders() throws Exception {
        mockMvc.perform(get("/admin/movies/create"))
            .andExpect(status().isOk());
    }

    @Test
    void showtimeCreatePageRenders() throws Exception {
        mockMvc.perform(get("/admin/showtimes/create"))
            .andExpect(status().isOk());
    }

    @Test
    @Transactional
    void showtimeCanBeCreatedFromAdminForm() throws Exception {
        Movie movie = movieRepository.save(Movie.builder()
            .title("Admin Showtime Test " + System.nanoTime())
            .originalTitle("Admin Showtime Test")
            .releaseDate(LocalDate.now().plusDays(1))
            .durationMinutes(100)
            .status(MovieStatus.UPCOMING)
            .rating(0.0)
            .build());
        Theater theater = theaterRepository.findAll().get(0);
        LocalDateTime startTime = LocalDateTime.now().plusDays(30).withSecond(0).withNano(0);
        LocalDateTime endTime = startTime.plusMinutes(120);
        DateTimeFormatter formFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        mockMvc.perform(post("/admin/showtimes")
                .param("movieId", movie.getId().toString())
                .param("theaterId", theater.getId().toString())
                .param("startTime", startTime.format(formFormat))
                .param("endTime", endTime.format(formFormat))
                .param("price", "90000"))
            .andExpect(status().is3xxRedirection());
    }
}
