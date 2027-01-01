"use client";

import {
    Suspense,
    useEffect,
    useRef,
    useState,
    type ClipboardEvent,
    type KeyboardEvent,
    type SubmitEvent,
} from "react";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import {
    ArrowLeft,
    ArrowRight,
    CheckCircle2,
    Languages,
    LoaderCircle,
    LockKeyhole,
    RefreshCw,
    ShieldCheck,
} from "lucide-react";
import { resendRegistrationOtp, verifyPhone } from "@/lib/auth";

type Locale = "en" | "hi";

const LOCALE_STORAGE_KEY = "dillidera-locale";
const RESEND_COOLDOWN_SECONDS = 60;

const COPY = {
    en: {
        loading: "Loading verification...",
        badge: "A SECURE START",
        heroTitle1: "One small step.",
        heroTitle2: "Closer to home.",
        heroDesc:
            "Verifying your number helps us build a more trusted community for everyone.",
        copyright: (year: number) => `MADE FOR DELHI NCR · © ${year} DILLIDERA`,
        unavailableTitle: "Verification unavailable",
        unavailableDesc: "Please start registration again.",
        eyebrow: "PHONE VERIFICATION",
        title: "Verify your number.",
        subtitle: "We've sent a verification code to",
        instruction: "Enter the 6-digit verification code",
        verify: "Verify & continue",
        verifying: "Verifying...",
        resend: "Resend code",
        resendIn: "Resend code in",
        change: "Wrong number?",
        back: "Back to registration",
        successTitle: "You're verified!",
        successDescription: "Your DilliDera account is now active.",
        continue: "Continue to sign in",
        invalid: "Please enter all 6 digits.",
        expired: "Invalid or expired verification code. Please try again.",
        resendError: "Unable to resend the code. Please try again.",
        genericError: "Something went wrong. Please try again.",
        security:
            "Your verification code is private. Never share it with anyone.",
        langSwitch: "हिन्दी",
    },
    hi: {
        loading: "सत्यापन लोड हो रहा है...",
        badge: "एक सुरक्षित शुरुआत",
        heroTitle1: "एक छोटा कदम।",
        heroTitle2: "अपने ठिकाने के और करीब।",
        heroDesc:
            "आपका नंबर सत्यापित करने से हमें सभी के लिए एक ज्यादा भरोसेमंद समुदाय बनाने में मदद मिलती है।",
        copyright: (year: number) =>
            `दिल्ली NCR के लिए निर्मित · © ${year} दिल्ली डेरा`,
        unavailableTitle: "सत्यापन उपलब्ध नहीं है",
        unavailableDesc: "कृपया रजिस्ट्रेशन दोबारा शुरू करें।",
        eyebrow: "मोबाइल सत्यापन",
        title: "अपना नंबर सत्यापित करें।",
        subtitle: "हमने एक वेरिफिकेशन कोड भेजा है",
        instruction: "6 अंकों का वेरिफिकेशन कोड दर्ज करें",
        verify: "सत्यापित करें और आगे बढ़ें",
        verifying: "सत्यापन हो रहा है...",
        resend: "कोड दोबारा भेजें",
        resendIn: "कोड दोबारा भेजें",
        change: "गलत नंबर है?",
        back: "रजिस्ट्रेशन पर वापस जाएं",
        successTitle: "सत्यापन पूरा हुआ!",
        successDescription: "आपका दिल्ली डेरा अकाउंट अब सक्रिय है।",
        continue: "साइन इन करें",
        invalid: "कृपया सभी 6 अंक दर्ज करें।",
        expired: "कोड गलत है या समाप्त हो गया है। दोबारा कोशिश करें।",
        resendError: "कोड दोबारा नहीं भेजा जा सका। कृपया पुनः प्रयास करें।",
        genericError: "कुछ गलत हुआ। कृपया दोबारा कोशिश करें।",
        security: "आपका वेरिफिकेशन कोड निजी है। इसे किसी के साथ साझा न करें।",
        langSwitch: "English",
    },
} as const;

function VerifyPhoneContent() {
    const router = useRouter();
    const searchParams = useSearchParams();

    const [locale, setLocale] = useState<Locale>("en");
    const [currentYear, setCurrentYear] = useState<number | null>(null);
    const [verificationId, setVerificationId] = useState(
        searchParams.get("verificationId") ?? ""
    );
    const [phoneNumber, setPhoneNumber] = useState(
        searchParams.get("phoneNumber") ?? ""
    );
    const [resendSecondsLeft, setResendSecondsLeft] = useState(
        RESEND_COOLDOWN_SECONDS
    );

    const [otp, setOtp] = useState<string[]>(Array(6).fill(""));
    const [isVerifying, setIsVerifying] = useState(false);
    const [isResending, setIsResending] = useState(false);
    const [error, setError] = useState("");
    const [verified, setVerified] = useState(false);

    const inputs = useRef<Array<HTMLInputElement | null>>([]);

    const t = COPY[locale];
    const isHi = locale === "hi";

    useEffect(() => {
        setCurrentYear(new Date().getFullYear());

        const saved = window.localStorage.getItem(LOCALE_STORAGE_KEY);
        if (saved === "en" || saved === "hi") {
            setLocale(saved);
        }
    }, []);

    useEffect(() => {
        const newVerificationId =
            searchParams.get("verificationId") ?? "";

        const newPhoneNumber =
            searchParams.get("phoneNumber") ?? "";

        setVerificationId(newVerificationId);
        setPhoneNumber(newPhoneNumber);

        setOtp(Array(6).fill(""));
        setError("");
        setVerified(false);
        setResendSecondsLeft(RESEND_COOLDOWN_SECONDS);
    }, [searchParams]);

    function handleToggleLocale() {
        setLocale((prev) => {
            const next: Locale = prev === "en" ? "hi" : "en";
            window.localStorage.setItem(LOCALE_STORAGE_KEY, next);
            return next;
        });
    }

    useEffect(() => {
        if (resendSecondsLeft <= 0) return;

        const timer = window.setInterval(() => {
            setResendSecondsLeft((current) => Math.max(0, current - 1));
        }, 1000);

        return () => window.clearInterval(timer);
    }, [resendSecondsLeft]);

    const handleOtpChange = (index: number, value: string) => {
        const digits = value.replace(/\D/g, "");

        if (digits.length > 1) {
            const slice = digits.slice(0, 6 - index);
            setOtp((current) => {
                const next = [...current];
                for (let i = 0; i < slice.length; i++) {
                    next[index + i] = slice[i];
                }
                return next;
            });

            setError("");
            const nextFocus = Math.min(index + slice.length, 5);
            inputs.current[nextFocus]?.focus();
            return;
        }

        const digit = digits.slice(-1);

        setOtp((current) => {
            const next = [...current];
            next[index] = digit;
            return next;
        });

        setError("");

        if (digit && index < 5) {
            inputs.current[index + 1]?.focus();
        }
    };

    const handleKeyDown = (
        index: number,
        event: KeyboardEvent<HTMLInputElement>
    ) => {
        if (event.key === "Backspace" && !otp[index] && index > 0) {
            inputs.current[index - 1]?.focus();
        }

        if (event.key === "ArrowLeft" && index > 0) {
            inputs.current[index - 1]?.focus();
        }

        if (event.key === "ArrowRight" && index < 5) {
            inputs.current[index + 1]?.focus();
        }
    };

    const handlePaste = (event: ClipboardEvent<HTMLInputElement>) => {
        const pasted = event.clipboardData
            .getData("text")
            .replace(/\D/g, "")
            .slice(0, 6);

        if (!pasted) return;

        event.preventDefault();

        setOtp(Array.from({ length: 6 }, (_, index) => pasted[index] ?? ""));

        inputs.current[Math.min(pasted.length, 5)]?.focus();
        setError("");
    };

    const handleVerify = async (event: SubmitEvent<HTMLFormElement>) => {
        event.preventDefault();
        setError("");

        if (!verificationId || otp.some((digit) => !digit)) {
            setError(t.invalid);
            return;
        }

        setIsVerifying(true);

        try {
            const response = await verifyPhone({
                verificationId,
                otp: otp.join(""),
            });

            if (response.accountStatus !== "ACTIVE") {
                setError(t.expired);
                return;
            }

            setVerified(true);
        } catch (err) {
            setError(err instanceof Error ? err.message : t.genericError);
        } finally {
            setIsVerifying(false);
        }
    };

    const handleResend = async () => {
        if (!verificationId || isResending || resendSecondsLeft > 0) return;

        setError("");
        setIsResending(true);

        try {
            const response = await resendRegistrationOtp(verificationId);

            setVerificationId(response.verificationId);
            setPhoneNumber(response.phoneNumber);
            setResendSecondsLeft(RESEND_COOLDOWN_SECONDS);
            setOtp(Array(6).fill(""));
            inputs.current[0]?.focus();
        } catch (err) {
            setError(err instanceof Error ? err.message : t.resendError);
        } finally {
            setIsResending(false);
        }
    };

    const formatTime = (seconds: number) =>
        `${Math.floor(seconds / 60)
            .toString()
            .padStart(2, "0")}:${(seconds % 60)
            .toString()
            .padStart(2, "0")}`;

    if (!verificationId) {
        return (
            <main className="flex min-h-dvh items-center justify-center bg-background p-6 text-foreground">
                <div className="max-w-sm text-center">
                    <h1 className="text-xl font-semibold">
                        {t.unavailableTitle}
                    </h1>
                    <p
                        className={`mt-2 text-muted-foreground ${
                            isHi ? "text-[15px]" : "text-sm"
                        }`}
                    >
                        {t.unavailableDesc}
                    </p>
                    <Link
                        href="/auth/register"
                        className={`mt-5 inline-flex items-center gap-2 font-semibold text-brand hover:underline ${
                            isHi ? "text-[15px]" : "text-sm"
                        }`}
                    >
                        <ArrowLeft size={16} />
                        {t.back}
                    </Link>
                </div>
            </main>
        );
    }

    return (
        <main className="relative flex min-h-dvh flex-col overflow-x-hidden bg-background text-foreground lg:flex-row">
            <section className="relative hidden w-[48%] flex-col justify-between overflow-hidden bg-[#29231F] p-12 text-white lg:flex">
                <Link
                    href="/"
                    aria-label="DilliDera home"
                    className="inline-flex w-fit items-center gap-3"
                >
                    <div className="flex size-11 items-center justify-center rounded-xl bg-brand text-xl font-bold text-brand-foreground">
                        डे
                    </div>
                    <div>
                        <p className="text-xl font-bold leading-tight tracking-tight">
                            DilliDera
                        </p>
                        <p lang="hi" className="text-xs text-white/55">
                            दिल्ली डेरा
                        </p>
                    </div>
                </Link>

                <div className="max-w-lg">
                    <span className="inline-flex items-center gap-2 rounded-full border border-orange-300/20 bg-orange-300/10 px-4 py-2 text-xs font-medium text-orange-200">
                        <ShieldCheck size={14} />
                        {t.badge}
                    </span>
                    <h1 className="mt-7 text-5xl font-semibold leading-[1.18] tracking-tight">
                        {t.heroTitle1}
                        <span className="mt-1 block text-orange-300">
                            {t.heroTitle2}
                        </span>
                    </h1>
                    <p className="mt-6 max-w-md text-base leading-8 text-white/70">
                        {t.heroDesc}
                    </p>
                </div>

                <p className="text-xs tracking-wide text-white/45">
                    {t.copyright(currentYear ?? 2027)}
                </p>
            </section>

            <header className="flex items-center justify-between border-b border-border/60 bg-background px-4 py-2.5 text-foreground sm:px-6 sm:py-4 lg:hidden">
                <Link
                    href="/auth/register"
                    className={`inline-flex min-h-9 items-center gap-1.5 font-medium text-muted-foreground transition hover:text-brand ${
                        isHi ? "text-sm" : "text-xs sm:text-sm"
                    }`}
                >
                    <ArrowLeft size={16} />
                    {t.back}
                </Link>

                <div className="flex items-center gap-2.5">
                    <button
                        type="button"
                        onClick={handleToggleLocale}
                        aria-label="Switch language"
                        className="inline-flex items-center gap-1.5 rounded-lg border border-border bg-card px-2.5 py-1.5 text-xs font-semibold text-foreground transition hover:border-brand/50 hover:text-brand"
                    >
                        <Languages size={14} />
                        {t.langSwitch}
                    </button>

                    <div className="flex items-center gap-2">
                        <div className="flex size-8 items-center justify-center rounded-lg bg-brand text-sm font-bold text-brand-foreground sm:size-9 sm:rounded-xl sm:text-base">
                            डे
                        </div>
                        <div>
                            <p className="text-xs font-bold leading-tight sm:text-sm">
                                DilliDera
                            </p>
                            <p
                                lang="hi"
                                className="text-[10px] text-muted-foreground sm:text-[11px]"
                            >
                                दिल्ली डेरा
                            </p>
                        </div>
                    </div>
                </div>
            </header>

            <section className="relative z-10 flex flex-1 flex-col justify-start bg-background px-4 py-5 sm:px-8 sm:py-8 lg:min-h-dvh lg:w-[52%] lg:justify-center lg:px-12">
                <div className="mx-auto w-full max-w-[430px]">
                    <div className="mb-6 hidden items-center justify-between lg:flex">
                        <Link
                            href="/auth/register"
                            className="inline-flex items-center gap-2 text-sm font-medium text-muted-foreground transition hover:text-brand"
                        >
                            <ArrowLeft size={16} />
                            {t.back}
                        </Link>

                        <button
                            type="button"
                            onClick={handleToggleLocale}
                            aria-label="Switch language"
                            className="inline-flex items-center gap-1.5 rounded-lg border border-border bg-card px-3 py-1.5 text-xs font-semibold text-foreground transition hover:border-brand/50 hover:text-brand"
                        >
                            <Languages size={14} />
                            {t.langSwitch}
                        </button>
                    </div>

                    {verified ? (
                        <div className="relative py-8 text-center">

                            <div className="pointer-events-none absolute left-1/2 top-12 -z-10 size-64 -translate-x-1/2 rounded-full bg-orange-200/30 blur-3xl" />

                            <div className="relative mx-auto flex size-24 items-center justify-center rounded-full bg-orange-100">
                                <div className="flex size-16 items-center justify-center rounded-full bg-brand text-white shadow-lg shadow-brand/25">
                                    <CheckCircle2 size={36} strokeWidth={2.5} />
                                </div>

                                <span className="absolute -right-1 top-2 flex size-8 items-center justify-center rounded-full bg-green-100 text-green-700">
                <ShieldCheck size={18} />
            </span>
                            </div>

                            <div className="mt-8">
            <span className="text-[10px] font-bold tracking-[0.2em] text-brand">
                ACCOUNT ACTIVATED
            </span>

                                <h1 className="mt-3 text-3xl font-bold tracking-tight">
                                    {t.successTitle}
                                </h1>

                                <p className="mt-2 text-lg font-semibold text-brand">
                                    {locale === "en"
                                        ? "Welcome to DilliDera!"
                                        : "दिल्ली डेरा में आपका स्वागत है!"}
                                </p>

                                <p className="mx-auto mt-3 max-w-xs text-sm leading-6 text-muted-foreground">
                                    {t.successDescription}
                                </p>
                            </div>

                            <div className="mt-8 rounded-2xl border border-border bg-card p-5 text-left shadow-sm">
                                <h2 className="mb-4 text-sm font-semibold">
                                    {locale === "en"
                                        ? "Your account is ready"
                                        : "आपका अकाउंट तैयार है"}
                                </h2>

                                <div className="space-y-4">
                                    {[
                                        locale === "en"
                                            ? "Mobile number verified"
                                            : "मोबाइल नंबर सत्यापित",
                                        locale === "en"
                                            ? "Account successfully activated"
                                            : "अकाउंट सफलतापूर्वक सक्रिय",
                                        locale === "en"
                                            ? "Ready for your next step"
                                            : "अगले कदम के लिए तैयार",
                                    ].map((item) => (
                                        <div key={item} className="flex items-center gap-3">
                                            <CheckCircle2
                                                size={19}
                                                className="shrink-0 text-green-600"
                                            />
                                            <span className="text-sm">{item}</span>
                                        </div>
                                    ))}
                                </div>
                            </div>

                            <div className="mt-5 rounded-xl bg-brand/10 p-4 text-left">
                                <p className="text-xs font-bold text-brand">
                                    {locale === "en" ? "WHAT'S NEXT?" : "आगे क्या होगा?"}
                                </p>
                                <p className="mt-1 text-sm leading-6 text-muted-foreground">
                                    {locale === "en"
                                        ? "Sign in to explore your DilliDera workspace."
                                        : "अपने DilliDera वर्कस्पेस को एक्सप्लोर करने के लिए साइन इन करें।"}
                                </p>
                            </div>

                            <button
                                type="button"
                                onClick={() => router.push("/auth/login")}
                                className="mt-7 flex min-h-14 w-full items-center justify-center gap-3 rounded-xl bg-brand px-5 text-sm font-bold text-brand-foreground shadow-lg shadow-brand/20 transition hover:-translate-y-0.5 hover:bg-brand-dark active:translate-y-0"
                            >
                                {t.continue}
                                <ArrowRight size={18} />
                            </button>

                            <p className="mt-5 text-xs text-muted-foreground">
                                {locale === "en"
                                    ? "A better way to find your place."
                                    : "अपना ठिकाना ढूँढने का एक बेहतर तरीका।"}
                            </p>
                        </div>
                    ) : (

                        <>
                            <span
                                className={`font-bold uppercase text-brand ${
                                    isHi
                                        ? "text-xs tracking-wide"
                                        : "text-[11px] tracking-[0.18em] sm:text-xs"
                                }`}
                            >
                                {t.eyebrow}
                            </span>

                            <h1
                                className={`mt-1.5 font-semibold tracking-tight ${
                                    isHi
                                        ? "text-[28px] leading-snug sm:text-[32px]"
                                        : "text-2xl sm:text-3xl"
                                }`}
                            >
                                {t.title}
                            </h1>

                            <p
                                className={`mt-1.5 text-muted-foreground ${
                                    isHi
                                        ? "text-sm leading-6 sm:text-[15px]"
                                        : "text-xs leading-5 sm:text-sm"
                                }`}
                            >
                                {t.subtitle}
                            </p>

                            <p className="mt-1 text-base font-semibold tracking-wide">
                                {phoneNumber}
                            </p>

                            <form onSubmit={handleVerify} className="mt-6 sm:mt-8">
                                <label
                                    className={`mb-2.5 block font-medium ${
                                        isHi
                                            ? "text-sm sm:text-[15px]"
                                            : "text-xs sm:text-sm"
                                    }`}
                                >
                                    {t.instruction}
                                </label>

                                <div className="flex justify-between gap-2">
                                    {otp.map((digit, index) => (
                                        <input
                                            key={index}
                                            ref={(element) => {
                                                inputs.current[index] = element;
                                            }}
                                            type="text"
                                            inputMode="numeric"
                                            autoComplete={
                                                index === 0
                                                    ? "one-time-code"
                                                    : "off"
                                            }
                                            aria-label={`OTP digit ${index + 1}`}
                                            value={digit}
                                            onChange={(event) =>
                                                handleOtpChange(
                                                    index,
                                                    event.target.value
                                                )
                                            }
                                            onKeyDown={(event) =>
                                                handleKeyDown(index, event)
                                            }
                                            onPaste={handlePaste}
                                            className="h-12 min-w-0 flex-1 rounded-xl border border-border bg-card text-center text-lg font-semibold outline-none transition focus:border-brand focus:ring-4 focus:ring-brand/10 sm:h-14"
                                        />
                                    ))}
                                </div>

                                {error && (
                                    <p
                                        role="alert"
                                        className={`mt-3 rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-red-700 ${
                                            isHi ? "text-[13px]" : "text-xs"
                                        }`}
                                    >
                                        {error}
                                    </p>
                                )}

                                <button
                                    type="submit"
                                    disabled={
                                        isVerifying || otp.some((digit) => !digit)
                                    }
                                    className={`mt-6 flex min-h-11 w-full items-center justify-center gap-2 rounded-xl bg-brand px-4 font-semibold text-brand-foreground shadow-sm transition hover:-translate-y-0.5 hover:bg-brand-dark focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:translate-y-0 active:scale-[0.99] disabled:cursor-not-allowed disabled:opacity-50 disabled:hover:translate-y-0 sm:min-h-12 ${
                                        isHi ? "text-[15px]" : "text-sm"
                                    }`}
                                >
                                    {isVerifying ? (
                                        <>
                                            <LoaderCircle
                                                size={17}
                                                className="animate-spin"
                                            />
                                            {t.verifying}
                                        </>
                                    ) : (
                                        <>
                                            {t.verify}
                                            <ArrowRight size={17} />
                                        </>
                                    )}
                                </button>
                            </form>

                            <div className="mt-5 text-center sm:mt-6">
                                {resendSecondsLeft > 0 ? (
                                    <p
                                        className={`text-muted-foreground ${
                                            isHi ? "text-sm" : "text-xs sm:text-sm"
                                        }`}
                                    >
                                        {t.resendIn}{" "}
                                        <span className="font-mono font-semibold text-foreground">
                                            {formatTime(resendSecondsLeft)}
                                        </span>
                                    </p>
                                ) : (
                                    <button
                                        type="button"
                                        onClick={handleResend}
                                        disabled={isResending}
                                        className={`inline-flex items-center gap-2 font-semibold text-brand hover:underline disabled:opacity-50 ${
                                            isHi ? "text-sm" : "text-xs sm:text-sm"
                                        }`}
                                    >
                                        {isResending ? (
                                            <LoaderCircle
                                                size={14}
                                                className="animate-spin"
                                            />
                                        ) : (
                                            <RefreshCw size={14} />
                                        )}
                                        {t.resend}
                                    </button>
                                )}
                            </div>

                            <p
                                className={`mt-5 text-center text-muted-foreground sm:mt-6 ${
                                    isHi ? "text-sm" : "text-xs sm:text-sm"
                                }`}
                            >
                                {t.change}{" "}
                                <Link
                                    href="/auth/register"
                                    className="font-semibold text-brand hover:underline"
                                >
                                    {t.back}
                                </Link>
                            </p>

                            <div
                                className={`mt-6 flex items-start gap-2 border-t border-border/70 pt-4 text-muted-foreground sm:mt-8 ${
                                    isHi
                                        ? "text-xs leading-5"
                                        : "text-[11px] leading-5"
                                }`}
                            >
                                <LockKeyhole
                                    size={14}
                                    className="mt-0.5 shrink-0"
                                />
                                {t.security}
                            </div>
                        </>
                    )}
                </div>
            </section>
        </main>
    );
}

function VerifyFallback() {
    const [locale, setLocale] = useState<Locale>("en");

    useEffect(() => {
        const saved = window.localStorage.getItem(LOCALE_STORAGE_KEY);
        if (saved === "en" || saved === "hi") {
            setLocale(saved);
        }
    }, []);

    return (
        <main className="flex min-h-dvh items-center justify-center bg-background text-foreground">
            <div className="flex items-center gap-2 text-sm text-muted-foreground">
                <LoaderCircle size={18} className="animate-spin" />
                {COPY[locale].loading}
            </div>
        </main>
    );
}

export default function VerifyPhonePage() {
    return (
        <Suspense fallback={<VerifyFallback />}>
            <VerifyPhoneContent />
        </Suspense>
    );
}