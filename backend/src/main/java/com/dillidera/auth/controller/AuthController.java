package com.dillidera.auth.controller;

import com.dillidera.auth.dto.AuthTokenResponse;
import com.dillidera.auth.dto.LoginOtpRequest;
import com.dillidera.auth.dto.LoginOtpResponse;
import com.dillidera.auth.dto.VerifyLoginOtpRequest;
import com.dillidera.auth.service.AuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login/request-otp")
    public ResponseEntity<LoginOtpResponse> requestLoginOtp(
            @Valid @RequestBody LoginOtpRequest request
    ) {
        LoginOtpResponse response =
                authenticationService.requestLoginOtp(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login/verify-otp")
    public ResponseEntity<AuthTokenResponse> verifyLoginOtp(
            @Valid @RequestBody VerifyLoginOtpRequest request
    ) {
        AuthTokenResponse response =
                authenticationService.verifyLoginOtp(request);

        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        return ResponseEntity.ok(response);
    }
}
