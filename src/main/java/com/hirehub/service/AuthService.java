package com.hirehub.service;

import com.hirehub.dto.auth.AuthResult;
import com.hirehub.dto.auth.LoginRequest;
import com.hirehub.dto.auth.RegisterCandidateRequest;
import com.hirehub.dto.auth.ResetPasswordRequest;

public interface AuthService {
    AuthResult login(LoginRequest request);
    void logout(String token);
    void registerCandidate(RegisterCandidateRequest request);
    void initiatePasswordReset(String email);
    void resetPassword(ResetPasswordRequest request);
}
