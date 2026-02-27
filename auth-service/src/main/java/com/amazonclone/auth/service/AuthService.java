package com.amazonclone.auth.service;

import com.amazonclone.auth.dto.*;
import com.amazonclone.auth.model.Role;
import com.amazonclone.auth.model.User;
import com.amazonclone.auth.model.VendorProfile;
import com.amazonclone.auth.repository.UserRepository;
import com.amazonclone.auth.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already in use");
        }
        User user = User.builder()
                .name(req.getName().trim())
                .email(req.getEmail().toLowerCase())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.CUSTOMER)
                .build();
        user = userRepository.save(user);
        String token = jwtService.generateToken(user.getId(), user.getRole());
        return AuthResponse.builder().token(token).user(toUserResponse(user)).build();
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        String token = jwtService.generateToken(user.getId(), user.getRole());
        return AuthResponse.builder().token(token).user(toUserResponse(user)).build();
    }

    public AuthResponse vendorRegister(VendorRegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already in use");
        }
        String slug = SlugUtil.toSlug(req.getCompanyName());
        if (userRepository.existsByVendorProfileSlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }
        VendorProfile vendorProfile = VendorProfile.builder()
                .companyName(req.getCompanyName())
                .slug(slug)
                .description(req.getDescription() != null ? req.getDescription() : "")
                .phone(req.getPhone() != null ? req.getPhone() : "")
                .isApproved(false)
                .isActive(true)
                .build();
        User user = User.builder()
                .name(req.getName().trim())
                .email(req.getEmail().toLowerCase())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.VENDOR)
                .vendorProfile(vendorProfile)
                .build();
        user = userRepository.save(user);
        String token = jwtService.generateToken(user.getId(), user.getRole());
        return AuthResponse.builder().token(token).user(toUserResponse(user)).build();
    }

    public UserResponse getMe(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toUserResponse(user);
    }

    public static UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole() != null ? user.getRole().name().toLowerCase() : "customer")
                .avatar(user.getAvatar() != null ? user.getAvatar() : "")
                .vendorProfile(user.getVendorProfile())
                .build();
    }
}
