ALTER TABLE email_verification_otps
    RENAME TO verification_otps;

ALTER TABLE verification_otps
    RENAME CONSTRAINT fk_email_otp_user
    TO fk_verification_otp_user;

ALTER INDEX idx_email_otp_user_purpose
RENAME TO idx_verification_otp_user_purpose;

ALTER INDEX idx_email_otp_expiry
RENAME TO idx_verification_otp_expiry;
