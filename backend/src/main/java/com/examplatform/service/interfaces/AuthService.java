package com.examplatform.service.interfaces;

import com.examplatform.dto.request.LoginRequest;
import com.examplatform.dto.request.ChangePasswordRequest;
import com.examplatform.dto.response.LoginResponse;
import com.examplatform.dto.response.ProfileResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    void changePassword(String email, ChangePasswordRequest changePasswordRequest);
    ProfileResponse getProfile(String email);
}