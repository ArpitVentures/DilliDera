CREATE TABLE otp_rate_limit_events (
                                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                       user_id UUID NOT NULL
                                           REFERENCES users(id) ON DELETE CASCADE,

                                       purpose VARCHAR(50) NOT NULL,

                                       channel VARCHAR(10) NOT NULL,

                                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_otp_rate_limit_user_purpose_time
    ON otp_rate_limit_events (user_id, purpose, created_at);

CREATE INDEX idx_otp_rate_limit_user_purpose_channel_time
    ON otp_rate_limit_events (user_id, purpose, channel, created_at);
