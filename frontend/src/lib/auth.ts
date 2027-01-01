import { apiRequest } from "./api";

export type AccountType = "HOME_SEEKER" | "PROPERTY_OWNER";

export interface RegisterRequest {
    fullName: string;
    phoneNumber: string;
    email?: string;
    accountTypes: AccountType[];
}

export interface RegistrationResponse {
    userId: string;
    verificationId: string;
    phoneNumber: string;
    expiresInSeconds: number;
    accountStatus: "PENDING_VERIFICATION";
}

export interface VerifyPhoneRequest {
    verificationId: string;
    otp: string;
}

export interface ResendOtpResponse {
    message: string;
    verificationId: string;
    phoneNumber: string;
    expiresInSeconds: number;
}

export interface PhoneVerificationResponse {
    message: string;
    accountStatus: "ACTIVE" | "PENDING_VERIFICATION";
}

export function registerUser(data: RegisterRequest) {
    return apiRequest<RegistrationResponse>("/api/v1/users/register", {
        method: "POST",
        body: JSON.stringify(data),
    });
}

export function verifyPhone(data: VerifyPhoneRequest) {
    return apiRequest<PhoneVerificationResponse>(
        "/api/v1/users/verify-phone",
        {
            method: "POST",
            body: JSON.stringify(data),
        },
    );
}

export function resendRegistrationOtp(verificationId: string) {
    return apiRequest<ResendOtpResponse>("/api/v1/users/resend-otp", {
        method: "POST",
        body: JSON.stringify({ verificationId }),
    });
}
