package com.dillidera.verification.delivery;

public interface OtpDeliveryProvider {

    OtpChannel getChannel();

    void sendOtp(
            String destination,
            String otp,
            String purpose
    );
}