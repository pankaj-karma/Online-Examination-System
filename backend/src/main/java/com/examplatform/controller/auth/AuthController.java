package com.examplatform.controller.auth;

import com.examplatform.dto.ApiResponse;
import com.examplatform.dto.request.ChangePasswordRequest;
import com.examplatform.dto.request.LoginRequest;
import com.examplatform.dto.response.LoginResponse;
import com.examplatform.dto.response.ProfileResponse;
import com.examplatform.service.interfaces.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = authService.login(loginRequest);
        ApiResponse<LoginResponse> response = new ApiResponse<>(true, "Login Successful", loginResponse);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Object>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        String currentPrincipalEmail = getAuthenticatedUserEmail();
        authService.changePassword(currentPrincipalEmail, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Password Changed Successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Object>> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new ApiResponse<>(true, "Logout Successful"));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile() {
        String currentPrincipalEmail = getAuthenticatedUserEmail();
        ProfileResponse profileResponse = authService.getProfile(currentPrincipalEmail);
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile Fetched Successfully", profileResponse));
    }

    private String getAuthenticatedUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}