package com.smartcinema.service;

import com.smartcinema.entity.Genre;
import com.smartcinema.entity.Role;
import com.smartcinema.entity.Theater;
import com.smartcinema.entity.User;
import com.smartcinema.entity.UserProfile;
import com.smartcinema.repository.GenreRepository;
import com.smartcinema.repository.TheaterRepository;
import com.smartcinema.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DataInitializer implements CommandLineRunner {

    private final GenreRepository genreRepository;
    private final TheaterRepository theaterRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:Admin@123}")
    private String adminPassword;

    @Value("${app.admin.email:admin@smartcinema.local}")
    private String adminEmail;

    @Value("${app.admin.full-name:Smart Cinema Admin}")
    private String adminFullName;

    @Value("${app.admin.phone:0900000000}")
    private String adminPhone;

    @Override
    public void run(String... args) {
        seedAdminAccount();
        seedGenres();
        seedTheaters();
    }

    private void seedAdminAccount() {
        User adminUser = userRepository.findByUsername(adminUsername).orElseGet(User::new);

        adminUser.setUsername(adminUsername);
        adminUser.setEmail(adminEmail);
        adminUser.setRole(Role.ADMIN);
        adminUser.setEnabled(true);

        if (adminUser.getPassword() == null || !passwordEncoder.matches(adminPassword, adminUser.getPassword())) {
            adminUser.setPassword(passwordEncoder.encode(adminPassword));
        }

        UserProfile profile = adminUser.getProfile();
        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(adminUser);
            adminUser.setProfile(profile);
        }

        profile.setFullName(adminFullName);
        profile.setPhone(adminPhone);

        userRepository.save(adminUser);
    }

    private void seedGenres() {
        if (genreRepository.count() > 0) {
            return;
        }

        String[] genres = {
            "H\u00e0nh \u0110\u1ed9ng",
            "H\u00e0i H\u01b0\u1edbc",
            "T\u00ecnh C\u1ea3m",
            "Kinh D\u1ecb",
            "Khoa H\u1ecdc Vi\u1ec5n T\u01b0\u1edfng",
            "Phi\u00eau L\u01b0u",
            "Th\u1ea7n Tho\u1ea1i",
            "T\u1ed9i Ph\u1ea1m",
            "B\u00ed \u1ea8n",
            "T\u00e2m L\u00fd"
        };

        for (String genreName : genres) {
            Genre genre = Genre.builder()
                .name(genreName)
                .description("Th\u1ec3 lo\u1ea1i: " + genreName)
                .build();
            genreRepository.save(genre);
        }
    }

    private void seedTheaters() {
        if (theaterRepository.count() > 0) {
            return;
        }

        int[][] theaterConfigs = {
            {8, 10},
            {10, 12},
            {12, 14},
            {10, 10},
            {8, 8}
        };

        for (int i = 1; i <= theaterConfigs.length; i++) {
            Theater theater = Theater.builder()
                .name("Ph\u00f2ng " + i)
                .numRows(theaterConfigs[i - 1][0])
                .seatsPerRow(theaterConfigs[i - 1][1])
                .description(
                    "Ph\u00f2ng chi\u1ebfu s\u1ed1 " + i + " v\u1edbi "
                        + (theaterConfigs[i - 1][0] * theaterConfigs[i - 1][1]) + " gh\u1ebf"
                )
                .cleaningTimeMinutes(15)
                .build();
            theaterRepository.save(theater);
        }
    }
}
