CREATE TABLE email_verification_otps (
                                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                         user_id UUID NOT NULL,

                                         purpose VARCHAR(50) NOT NULL,

                                         otp_hash VARCHAR(255) NOT NULL,

                                         expires_at TIMESTAMPTZ NOT NULL,

                                         attempts INTEGER NOT NULL DEFAULT 0,

                                         max_attempts INTEGER NOT NULL DEFAULT 5,

                                         consumed_at TIMESTAMPTZ,

                                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                         CONSTRAINT fk_email_otp_user
                                             FOREIGN KEY (user_id)
                                                 REFERENCES users(id)
                                                 ON DELETE CASCADE,

                                         CONSTRAINT chk_email_otp_attempts
                                             CHECK (attempts >= 0 AND attempts <= max_attempts),

                                         CONSTRAINT chk_email_otp_max_attempts
                                             CHECK (max_attempts > 0)
);

CREATE INDEX idx_email_otp_user_purpose
    ON email_verification_otps(user_id, purpose);

CREATE INDEX idx_email_otp_expiry
    ON email_verification_otps(expires_at);
