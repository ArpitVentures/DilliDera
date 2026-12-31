package com.dillidera.identity.controller;

import com.dillidera.identity.dto.PhoneVerificationResponse;
import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.dto.RegistrationResponse;
import com.dillidera.identity.dto.ResendOtpRequest;
import com.dillidera.identity.dto.ResendOtpResponse;
import com.dillidera.identity.dto.VerifyPhoneRequest;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.service.OtpResendService;
import com.dillidera.identity.service.PhoneVerificationService;
import com.dillidera.identity.service.RegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final RegistrationService registrationService;
    private final PhoneVerificationService phoneVerificationService;
    private final OtpResendService otpResendService;

    public UserController(
            RegistrationService registrationService,
            PhoneVerificationService phoneVerificationService,
            OtpResendService otpResendService
    ) {
        this.registrationService = registrationService;
        this.phoneVerificationService = phoneVerificationService;
        this.otpResendService = otpResendService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> registerUser(
            @Valid @RequestBody RegisterUserRequest request
    ) {

        RegistrationResponse response =
                registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/verify-phone")
    public ResponseEntity<PhoneVerificationResponse> verifyPhone(
            @Valid @RequestBody VerifyPhoneRequest request
    ) {

        boolean verified = phoneVerificationService.verifyPhone(
                request.verificationId(),
                request.otp()
        );

        if (!verified) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new PhoneVerificationResponse(
                            "Invalid or expired verification code",
                            AccountStatus.PENDING_VERIFICATION
                    ));
        }

        return ResponseEntity.ok(
                new PhoneVerificationResponse(
                        "Phone number verified successfully",
                        AccountStatus.ACTIVE
                )
        );
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ResendOtpResponse> resendOtp(
            @Valid @RequestBody ResendOtpRequest request
    ) {

        ResendOtpResponse response =
                otpResendService.resendOtp(request.verificationId());

        return ResponseEntity.ok(response);
    }
}