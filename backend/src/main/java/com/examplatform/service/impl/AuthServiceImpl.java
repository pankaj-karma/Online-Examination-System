package com.examplatform.service.impl;

import com.examplatform.dto.request.LoginRequest;
import com.examplatform.dto.request.ChangePasswordRequest;
import com.examplatform.dto.response.LoginResponse;
import com.examplatform.dto.response.ProfileResponse;
import com.examplatform.entity.User;
import com.examplatform.repository.UserRepository;
import com.examplatform.security.jwt.JwtUtil;
import com.examplatform.service.interfaces.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Manual Injection Constructor (Bypassing broken Lombok)
    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 1. Validate Email
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        // 2. Validate Password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Incorrect Password");
        }

        // 3. Validate Role (Case-insensitive conversion to match entity enum values like EXAMINER, STUDENT)
        String requestRole = loginRequest.getRole().toUpperCase();
        // Handle "faculty" mapping down to "EXAMINER" if that's how your system defines it
        if (requestRole.equals("FACULTY")) {
            requestRole = "EXAMINER";
        }

        if (!user.getRole().name().equals(requestRole)) {
            throw new RuntimeException("Invalid Role");
        }

        // 4. Generate JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        // 5. Build presentation-layer payload
        LoginResponse.UserDetailsDto userDetails = new LoginResponse.UserDetailsDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                loginRequest.getRole(), // Keep input role name for your front-end layer expectation
                user.isMustChangePassword()
        );

        return new LoginResponse(token, jwtUtil.getExpirationInSeconds(), userDetails);
    }

    @Override
    public void changePassword(String email, ChangePasswordRequest changePasswordRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Incorrect current password");
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
    }

    @Override
    public ProfileResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        // Normalizing the role naming strategy for front-end parsing matching specification rules
        String displayRole = user.getRole().name().toLowerCase();
        if (displayRole.equals("examiner")) {
            displayRole = "faculty";
        }

        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                displayRole
        );
    }
}