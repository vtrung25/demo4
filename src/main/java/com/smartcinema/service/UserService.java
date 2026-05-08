package com.smartcinema.service;

import com.smartcinema.dto.RegisterRequest;
import com.smartcinema.entity.Role;
import com.smartcinema.entity.User;
import com.smartcinema.entity.UserProfile;
import com.smartcinema.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{5,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("(0[3|5|7|8|9])+([0-9]{8})\\b");

    @Transactional
    public void register(RegisterRequest req) {
        // Validate fields
        validateRegisterInput(req);

        // Check username existence
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập '" + req.getUsername() + "' đã tồn tại!");
        }

        // Check email existence
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email '" + req.getEmail() + "' đã được đăng ký!");
        }

        // Check phone existence
        if (req.getPhone() != null && !req.getPhone().trim().isEmpty()) {
            if (userRepository.existsByProfilePhone(req.getPhone().trim())) {
                throw new IllegalArgumentException("Số điện thoại '" + req.getPhone() + "' đã được đăng ký!");
            }
        }

        // Create new user
        User user = new User();
        user.setUsername(req.getUsername().trim());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);

        // Create user profile
        UserProfile profile = new UserProfile();
        profile.setFullName(req.getFullName().trim());
        profile.setPhone(req.getPhone() != null ? req.getPhone().trim() : null);
        profile.setUser(user);

        user.setProfile(profile);
        userRepository.save(user);
    }

    private void validateRegisterInput(RegisterRequest req) {
        // Username validation
        if (req.getUsername() == null || req.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống");
        }
        if (req.getUsername().length() < 5 || req.getUsername().length() > 50) {
            throw new IllegalArgumentException("Tên đăng nhập phải từ 5-50 ký tự");
        }
        if (!USERNAME_PATTERN.matcher(req.getUsername()).matches()) {
            throw new IllegalArgumentException("Tên đăng nhập chỉ chứa chữ, số và dấu gạch dưới");
        }

        // Email validation
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống");
        }
        if (!EMAIL_PATTERN.matcher(req.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }

        // Full name validation
        if (req.getFullName() == null || req.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống");
        }
        if (req.getFullName().length() > 100) {
            throw new IllegalArgumentException("Họ tên không được vượt quá 100 ký tự");
        }

        // Phone validation (optional)
        if (req.getPhone() != null && !req.getPhone().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(req.getPhone().trim()).matches()) {
                throw new IllegalArgumentException("Số điện thoại không hợp lệ");
            }
        }

        // Password validation
        if (req.getPassword() == null || req.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }
        if (req.getPassword().length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải ít nhất 6 ký tự");
        }
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
    }

    @Transactional
    public void updateProfile(String username, com.smartcinema.dto.ProfileUpdateRequest req) {
        User user = getUserByUsername(username);

        // Validate email
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống");
        }
        if (!EMAIL_PATTERN.matcher(req.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }

        // Check email existence if changed
        if (!user.getEmail().equalsIgnoreCase(req.getEmail().trim())) {
            if (userRepository.existsByEmail(req.getEmail().trim())) {
                throw new IllegalArgumentException("Email '" + req.getEmail() + "' đã được sử dụng bởi người dùng khác!");
            }
        }

        // Validate Full name
        if (req.getFullName() == null || req.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống");
        }

        // Validate phone
        if (req.getPhone() != null && !req.getPhone().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(req.getPhone().trim()).matches()) {
                throw new IllegalArgumentException("Số điện thoại không hợp lệ");
            }
            // Check phone existence if changed
            if (user.getProfile() != null && (user.getProfile().getPhone() == null || !user.getProfile().getPhone().equals(req.getPhone().trim()))) {
                if (userRepository.existsByProfilePhone(req.getPhone().trim())) {
                    throw new IllegalArgumentException("Số điện thoại '" + req.getPhone() + "' đã được sử dụng bởi người dùng khác!");
                }
            }
        }

        user.setEmail(req.getEmail().trim().toLowerCase());
        if (user.getProfile() == null) {
            UserProfile profile = new UserProfile();
            profile.setUser(user);
            user.setProfile(profile);
        }
        user.getProfile().setFullName(req.getFullName().trim());
        user.getProfile().setPhone(req.getPhone() != null ? req.getPhone().trim() : null);

        userRepository.save(user);
    }

    @Transactional
    public void changePassword(String username, com.smartcinema.dto.PasswordChangeRequest req) {
        User user = getUserByUsername(username);

        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu cũ không chính xác");
        }

        if (req.getNewPassword() == null || req.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải ít nhất 6 ký tự");
        }

        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Xác nhận mật khẩu mới không khớp");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }
}