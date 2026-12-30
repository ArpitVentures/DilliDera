package com.dillidera.verification.delivery;

import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class OtpDeliveryService {

    private final Map<OtpChannel, OtpDeliveryProvider> providers =
            new EnumMap<>(OtpChannel.class);

    public OtpDeliveryService(List<OtpDeliveryProvider> deliveryProviders) {

        for (OtpDeliveryProvider provider : deliveryProviders) {

            OtpChannel channel = provider.getChannel();

            if (providers.containsKey(channel)) {
                throw new IllegalStateException(
                        "Multiple OTP providers registered for channel: " + channel
                );
            }

            providers.put(channel, provider);
        }
    }

    public void deliverOtp(
            OtpChannel channel,
            String destination,
            String otp,
            String purpose
    ) {

        OtpDeliveryProvider provider = providers.get(channel);

        if (provider == null) {
            throw new IllegalStateException(
                    "No OTP delivery provider configured for channel: " + channel
            );
        }

        provider.sendOtp(destination, otp, purpose);
    }
}