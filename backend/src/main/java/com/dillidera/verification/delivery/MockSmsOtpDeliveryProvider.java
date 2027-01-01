package com.dillidera.verification.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class MockSmsOtpDeliveryProvider implements OtpDeliveryProvider {

    private static final Logger log =
            LoggerFactory.getLogger(MockSmsOtpDeliveryProvider.class);

    @Override
    public OtpChannel getChannel() {
        return OtpChannel.SMS;
    }

    @Override
    public void sendOtp(
            String destination,
            String otp,
            String purpose
    ) {
        log.info(
                "[DEV ONLY] Mock SMS | Destination: {} | Purpose: {} | OTP: {}",
                destination,
                purpose,
                otp
        );
    }
}