"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import {
    ArrowLeft,
    ArrowRight,
    Home,
    ShieldCheck,
    UserRound,
    Mail,
    Phone,
    KeyRound,
    LoaderCircle,
    Languages,
} from "lucide-react";
import { registerUser, type AccountType } from "@/lib/auth";

type Locale = "en" | "hi";

const LOCALE_STORAGE_KEY = "dillidera-locale";

const COPY = {
    en: {
        backHome: "Back to home",
        badge: "A BETTER WAY TO FIND YOUR PLACE",
        heroTitle1: "Your next chapter.",
        heroTitle2: "Starts right here.",
        heroDesc:
            "A new city brings new possibilities. Find a place that fits your lifestyle and people who make it feel like home.",
        trustNote:
            "More transparency. Better connections. A place to belong.",
        copyright: (year: number) => `MADE FOR DELHI NCR · © ${year} DILLIDERA`,
        joinLabel: "Join DilliDera",
        heading: "Find your place.",
        subheading: "Create an account and start your next chapter.",
        googleBtn: "Continue with Google",
        googleTitle: "Google sign-in is coming soon",
        divider: "OR CONTINUE WITH MOBILE",
        fullNameLabel: "Full name",
        fullNamePlaceholder: "Your full name",
        phoneLabel: "Mobile number",
        phonePlaceholder: "10-digit mobile number",
        phoneError: "Enter a valid Indian mobile number.",
        emailLabel: "Email address",
        optional: "(Optional)",
        emailError: "Enter a valid email address.",
        usageLabel: "How will you use DilliDera?",
        usageHint: "Select one or both.",
        homeSeeker: "Home Seeker",
        homeSeekerSub: "Find a place or roommate",
        propertyOwner: "Property Owner",
        propertyOwnerSub: "List a property",
        roleError: "Please select at least one role to continue.",
        switchNote: "You can select both and switch workspaces later.",
        agreePrefix: "I agree to the",
        terms: "Terms",
        and: "and",
        privacy: "Privacy Policy",
        submitting: "Creating account...",
        submit: "Create account",
        alreadyAccount: "Already have an account?",
        signIn: "Sign in",
        footerTagline: "Zero brokerage · Transparent house rules · Delhi-NCR",
        langSwitch: "हिन्दी",
    },
    hi: {
        backHome: "होम पर वापस जाएं",
        badge: "अपना ठिकाना ढूंढने का बेहतर तरीका",
        heroTitle1: "आपका नया अध्याय।",
        heroTitle2: "यहीं से शुरू होता है।",
        heroDesc:
            "नया शहर नई संभावनाएं लाता है। ऐसी जगह ढूंढें जो आपकी लाइफस्टाइल से मेल खाए और ऐसे लोग जो इसे घर जैसा बनाएं।",
        trustNote: "ज्यादा पारदर्शिता। बेहतर जुड़ाव। अपनापन।",
        copyright: (year: number) =>
            `दिल्ली NCR के लिए निर्मित · © ${year} दिल्ली डेरा`,
        joinLabel: "दिल्ली डेरा से जुड़ें",
        heading: "अपना ठिकाना ढूंढें।",
        subheading: "अकाउंट बनाएं और अपना नया सफर शुरू करें।",
        googleBtn: "Google के साथ जारी रखें",
        googleTitle: "Google साइन-इन जल्द आ रहा है",
        divider: "या मोबाइल से जारी रखें",
        fullNameLabel: "पूरा नाम",
        fullNamePlaceholder: "आपका पूरा नाम",
        phoneLabel: "मोबाइल नंबर",
        phonePlaceholder: "10-अंकों का मोबाइल नंबर",
        phoneError: "सही भारतीय मोबाइल नंबर दर्ज करें।",
        emailLabel: "ईमेल पता",
        optional: "(वैकल्पिक)",
        emailError: "सही ईमेल पता दर्ज करें।",
        usageLabel: "आप दिल्ली डेरा का उपयोग कैसे करेंगे?",
        usageHint: "एक या दोनों चुनें।",
        homeSeeker: "रूम / घर तलाशने वाले",
        homeSeekerSub: "जगह या रूममेट ढूंढें",
        propertyOwner: "प्रॉपर्टी मालिक",
        propertyOwnerSub: "प्रॉपर्टी लिस्ट करें",
        roleError: "आगे बढ़ने के लिए कम से कम एक विकल्प चुनें।",
        switchNote: "आप दोनों चुन सकते हैं और बाद में स्विच कर सकते हैं।",
        agreePrefix: "मैं सहमत हूं",
        terms: "नियम एवं शर्तों",
        and: "और",
        privacy: "गोपनीयता नीति से",
        submitting: "अकाउंट बन रहा है...",
        submit: "अकाउंट बनाएं",
        alreadyAccount: "पहले से अकाउंट है?",
        signIn: "साइन इन करें",
        footerTagline: "ज़ीरो ब्रोकरेज · पारदर्शी नियम · दिल्ली-NCR",
        langSwitch: "English",
    },
} as const;

export default function RegisterPage() {
    const router = useRouter();

    const [locale, setLocale] = useState<Locale>("en");
    const t = COPY[locale];
    const isHi = locale === "hi";
    const [currentYear, setCurrentYear] = useState<number | null>(null);

    useEffect(() => {
        setCurrentYear(new Date().getFullYear());

        const savedLocale = window.localStorage.getItem(LOCALE_STORAGE_KEY);
        if (savedLocale === "en" || savedLocale === "hi") {
            setLocale(savedLocale);
        }
    }, []);

    function handleToggleLocale() {
        setLocale((prev) => {
            const next: Locale = prev === "en" ? "hi" : "en";
            window.localStorage.setItem(LOCALE_STORAGE_KEY, next);
            return next;
        });
    }

    const [fullName, setFullName] = useState("");
    const [phoneNumber, setPhoneNumber] = useState("");
    const [email, setEmail] = useState("");
    const [accountTypes, setAccountTypes] = useState<AccountType[]>([
        "HOME_SEEKER",
    ]);
    const [acceptedTerms, setAcceptedTerms] = useState(false);

    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState("");

    const isPhoneValid = /^[6-9]\d{9}$/.test(phoneNumber);
    const isEmailValid =
        email.trim() === "" ||
        /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());

    const isFormValid =
        fullName.trim().length > 0 &&
        fullName.trim().length <= 150 &&
        isPhoneValid &&
        isEmailValid &&
        accountTypes.length > 0 &&
        acceptedTerms;

    function toggleAccountType(type: AccountType) {
        setAccountTypes((current) =>
            current.includes(type)
                ? current.filter((item) => item !== type)
                : [...current, type]
        );
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setError("");

        if (!isFormValid || isSubmitting) return;

        setIsSubmitting(true);

        try {
            const response = await registerUser({
                fullName: fullName.trim(),
                phoneNumber,
                ...(email.trim() ? { email: email.trim() } : {}),
                accountTypes,
            });

            const params = new URLSearchParams({
                verificationId: response.verificationId,
                phoneNumber: response.phoneNumber,
                expiresInSeconds: String(response.expiresInSeconds),
            });

            router.push(`/auth/verify-phone?${params.toString()}`);
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Registration failed. Please try again."
            );
        } finally {
            setIsSubmitting(false);
        }
    }

    const inputClass = `min-h-11 sm:min-h-12 w-full rounded-xl border border-border bg-card py-2.5 sm:py-3 pl-10 pr-3.5 outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:pl-11 sm:pr-4 ${
        isHi ? "text-[15px]" : "text-sm"
    }`;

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

                <div className="relative z-10 max-w-lg">
                    <span className="mb-6 inline-flex items-center gap-2 rounded-full border border-orange-300/20 bg-orange-300/10 px-4 py-2 text-xs font-medium text-orange-200">
                        <Home size={14} />
                        {t.badge}
                    </span>

                    <h1 className="text-5xl font-semibold leading-[1.18] tracking-tight">
                        {t.heroTitle1}
                        <span className="mt-1 block text-orange-300">
                            {t.heroTitle2}
                        </span>
                    </h1>

                    <p className="mt-6 max-w-md text-base leading-8 text-white/70">
                        {t.heroDesc}
                    </p>

                    <div className="mt-12 flex items-center gap-4 border-t border-white/10 pt-7">
                        <ShieldCheck
                            className="shrink-0 text-orange-300"
                            size={24}
                        />
                        <p className="text-sm text-white/70">{t.trustNote}</p>
                    </div>
                </div>

                <p className="text-xs tracking-wide text-white/45">
                    {t.copyright(currentYear ?? 2027)}
                </p>
            </section>

            <header className="flex items-center justify-between border-b border-border/60 bg-background px-4 py-2.5 text-foreground sm:px-6 sm:py-4 lg:hidden">
                <Link
                    href="/"
                    className={`inline-flex min-h-9 items-center gap-1.5 font-medium text-muted-foreground transition hover:text-brand ${
                        isHi ? "text-sm" : "text-xs sm:text-sm"
                    }`}
                >
                    <ArrowLeft size={16} />
                    {t.backHome}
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

            <section className="relative z-10 flex flex-1 flex-col justify-start bg-background px-4 py-3 sm:px-8 sm:py-7 lg:min-h-dvh lg:w-[52%] lg:justify-center lg:px-10 lg:py-6">
                <div className="mx-auto w-full max-w-[430px]">
                    <div className="mb-4 hidden items-center justify-between lg:flex">
                        <Link
                            href="/"
                            className="inline-flex items-center gap-2 text-sm font-medium text-muted-foreground transition hover:text-brand"
                        >
                            <ArrowLeft size={16} />
                            {t.backHome}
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

                    <div className="mb-3 sm:mb-5">
                        <span
                            className={`font-bold uppercase text-brand ${
                                isHi
                                    ? "text-xs tracking-wide"
                                    : "text-[11px] tracking-[0.18em] sm:text-xs"
                            }`}
                        >
                            {t.joinLabel}
                        </span>

                        <h2
                            className={`mt-1 font-semibold tracking-tight ${
                                isHi
                                    ? "text-[28px] leading-snug sm:text-[32px]"
                                    : "text-2xl sm:text-3xl"
                            }`}
                        >
                            {t.heading}
                        </h2>

                        <p
                            className={`mt-1 text-muted-foreground ${
                                isHi
                                    ? "text-sm leading-6 sm:text-[15px]"
                                    : "text-xs leading-5 sm:text-sm"
                            }`}
                        >
                            {t.subheading}
                        </p>
                    </div>

                    <button
                        type="button"
                        disabled
                        title={t.googleTitle}
                        className={`flex min-h-11 sm:min-h-12 w-full cursor-not-allowed items-center justify-center gap-2.5 rounded-xl border border-border bg-card px-4 py-2 sm:py-2.5 font-semibold text-muted-foreground opacity-75 sm:gap-3 sm:px-5 ${
                            isHi ? "text-sm sm:text-[15px]" : "text-xs sm:text-sm"
                        }`}
                    >
                        <svg
                            viewBox="0 0 48 48"
                            className="size-4 shrink-0 sm:size-5"
                            aria-hidden="true"
                        >
                            <path
                                fill="#EA4335"
                                d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5Z"
                            />
                            <path
                                fill="#4285F4"
                                d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.72 7.18l7.2 5.58c4.2-3.88 7.56-9.6 7.56-17.23Z"
                            />
                            <path
                                fill="#FBBC05"
                                d="M10.53 28.59A14.4 14.4 0 0 1 9.75 24c0-1.59.27-3.12.75-4.59l-7.98-6.19A23.9 23.9 0 0 0 0 24c0 3.86.93 7.5 2.52 10.78l8.01-6.19Z"
                            />
                            <path
                                fill="#34A853"
                                d="M24 48c6.48 0 11.93-2.13 15.9-5.79l-7.2-5.58c-2 1.35-4.56 2.15-8.7 2.15-6.26 0-11.57-4.22-13.47-9.97l-8.01 6.19C6.51 43.62 14.62 48 24 48Z"
                            />
                        </svg>
                        {t.googleBtn}
                    </button>

                    <div className="my-2.5 flex items-center gap-3 sm:my-4">
                        <div className="h-px flex-1 bg-border" />
                        <span
                            className={`font-medium text-muted-foreground ${
                                isHi
                                    ? "text-xs"
                                    : "font-mono text-[10px] sm:text-[11px]"
                            }`}
                        >
                            {t.divider}
                        </span>
                        <div className="h-px flex-1 bg-border" />
                    </div>

                    <form
                        className="space-y-2.5 sm:space-y-3.5"
                        onSubmit={handleSubmit}
                    >

                        <div>
                            <label
                                htmlFor="fullName"
                                className={`mb-1 sm:mb-1.5 block font-medium ${
                                    isHi ? "text-sm sm:text-[15px]" : "text-xs sm:text-sm"
                                }`}
                            >
                                {t.fullNameLabel}
                            </label>

                            <div className="relative">
                                <UserRound
                                    className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-muted-foreground sm:left-4"
                                    size={16}
                                />
                                <input
                                    id="fullName"
                                    type="text"
                                    autoComplete="name"
                                    required
                                    maxLength={150}
                                    placeholder={t.fullNamePlaceholder}
                                    value={fullName}
                                    onChange={(event) =>
                                        setFullName(event.target.value)
                                    }
                                    onBlur={() =>
                                        setFullName((value) => value.trim())
                                    }
                                    className={inputClass}
                                />
                            </div>
                        </div>

                        <div>
                            <label
                                htmlFor="phoneNumber"
                                className={`mb-1 sm:mb-1.5 block font-medium ${
                                    isHi ? "text-sm sm:text-[15px]" : "text-xs sm:text-sm"
                                }`}
                            >
                                {t.phoneLabel}
                            </label>

                            <div className="relative flex">
                                <div className="flex min-h-11 sm:min-h-12 shrink-0 items-center gap-1 rounded-l-xl border border-r-0 border-border bg-card px-3 text-sm font-medium sm:px-3.5">
                                    <span>🇮🇳</span>
                                    <span>+91</span>
                                </div>

                                <div className="relative flex-1">
                                    <Phone
                                        className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground"
                                        size={15}
                                    />
                                    <input
                                        id="phoneNumber"
                                        type="tel"
                                        inputMode="numeric"
                                        autoComplete="tel-national"
                                        required
                                        maxLength={10}
                                        placeholder={t.phonePlaceholder}
                                        value={phoneNumber}
                                        onChange={(event) => {
                                            setPhoneNumber(
                                                event.target.value
                                                    .replace(/\D/g, "")
                                                    .slice(0, 10)
                                            );
                                        }}
                                        className={`min-h-11 sm:min-h-12 w-full rounded-r-xl border border-border bg-card py-2.5 sm:py-3 pl-9 pr-3 outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 ${
                                            isHi ? "text-[15px]" : "text-sm"
                                        }`}
                                    />
                                </div>
                            </div>

                            {phoneNumber.length === 10 && !isPhoneValid && (
                                <p className="mt-1 text-xs text-red-500">
                                    {t.phoneError}
                                </p>
                            )}
                        </div>

                        <div>
                            <label
                                htmlFor="email"
                                className={`mb-1 sm:mb-1.5 block font-medium ${
                                    isHi ? "text-sm sm:text-[15px]" : "text-xs sm:text-sm"
                                }`}
                            >
                                {t.emailLabel}{" "}
                                <span className="font-normal text-muted-foreground">
                                    {t.optional}
                                </span>
                            </label>

                            <div className="relative">
                                <Mail
                                    className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-muted-foreground sm:left-4"
                                    size={16}
                                />
                                <input
                                    id="email"
                                    type="email"
                                    autoComplete="email"
                                    placeholder="you@example.com"
                                    value={email}
                                    onChange={(event) =>
                                        setEmail(event.target.value)
                                    }
                                    className={inputClass}
                                />
                            </div>

                            {email.trim() !== "" && !isEmailValid && (
                                <p className="mt-1 text-xs text-red-500">
                                    {t.emailError}
                                </p>
                            )}
                        </div>

                        <div>
                            <label
                                className={`mb-1 block font-medium ${
                                    isHi ? "text-sm sm:text-[15px]" : "text-xs sm:text-sm"
                                }`}
                            >
                                {t.usageLabel}
                            </label>

                            <p
                                className={`mb-2 text-muted-foreground ${
                                    isHi ? "text-xs" : "text-[11px]"
                                }`}
                            >
                                {t.usageHint}
                            </p>

                            <div className="grid grid-cols-2 gap-2.5">
                                <button
                                    type="button"
                                    aria-pressed={accountTypes.includes(
                                        "HOME_SEEKER"
                                    )}
                                    onClick={() =>
                                        toggleAccountType("HOME_SEEKER")
                                    }
                                    className={`flex min-h-[76px] sm:min-h-[84px] flex-col items-start justify-center gap-1 rounded-xl border p-3 sm:p-3.5 text-left transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand ${
                                        accountTypes.includes("HOME_SEEKER")
                                            ? "border-brand bg-brand/5 ring-1 ring-brand/20"
                                            : "border-border bg-card hover:border-brand/40"
                                    }`}
                                >
                                    <Home
                                        size={19}
                                        className={
                                            accountTypes.includes("HOME_SEEKER")
                                                ? "text-brand"
                                                : "text-muted-foreground"
                                        }
                                    />
                                    <span
                                        className={`font-semibold leading-snug ${
                                            isHi ? "text-[13.5px]" : "text-xs sm:text-[13px]"
                                        }`}
                                    >
                                        {t.homeSeeker}
                                    </span>
                                    <span
                                        className={`leading-snug text-muted-foreground ${
                                            isHi ? "text-xs" : "text-[10.5px]"
                                        }`}
                                    >
                                        {t.homeSeekerSub}
                                    </span>
                                </button>

                                <button
                                    type="button"
                                    aria-pressed={accountTypes.includes(
                                        "PROPERTY_OWNER"
                                    )}
                                    onClick={() =>
                                        toggleAccountType("PROPERTY_OWNER")
                                    }
                                    className={`flex min-h-[76px] sm:min-h-[84px] flex-col items-start justify-center gap-1 rounded-xl border p-3 sm:p-3.5 text-left transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand ${
                                        accountTypes.includes(
                                            "PROPERTY_OWNER"
                                        )
                                            ? "border-brand bg-brand/5 ring-1 ring-brand/20"
                                            : "border-border bg-card hover:border-brand/40"
                                    }`}
                                >
                                    <KeyRound
                                        size={19}
                                        className={
                                            accountTypes.includes(
                                                "PROPERTY_OWNER"
                                            )
                                                ? "text-brand"
                                                : "text-muted-foreground"
                                        }
                                    />
                                    <span
                                        className={`font-semibold leading-snug ${
                                            isHi ? "text-[13.5px]" : "text-xs sm:text-[13px]"
                                        }`}
                                    >
                                        {t.propertyOwner}
                                    </span>
                                    <span
                                        className={`leading-snug text-muted-foreground ${
                                            isHi ? "text-xs" : "text-[10.5px]"
                                        }`}
                                    >
                                        {t.propertyOwnerSub}
                                    </span>
                                </button>
                            </div>

                            {accountTypes.length === 0 ? (
                                <p className="mt-1.5 text-xs text-red-500">
                                    {t.roleError}
                                </p>
                            ) : (
                                <p
                                    className={`mt-1.5 text-muted-foreground ${
                                        isHi ? "text-xs" : "text-[11px]"
                                    }`}
                                >
                                    {t.switchNote}
                                </p>
                            )}
                        </div>

                        <label
                            className={`flex cursor-pointer items-start gap-2.5 pt-0.5 text-muted-foreground ${
                                isHi ? "text-[13px] leading-5" : "text-xs leading-5"
                            }`}
                        >
                            <input
                                type="checkbox"
                                checked={acceptedTerms}
                                onChange={(event) =>
                                    setAcceptedTerms(event.target.checked)
                                }
                                className="mt-1 size-4 shrink-0 accent-brand"
                            />
                            <span>
                                {t.agreePrefix}{" "}
                                <Link
                                    href="/terms"
                                    target="_blank"
                                    rel="noopener noreferrer"
                                    className="font-medium text-brand underline underline-offset-2"
                                >
                                    {t.terms}
                                </Link>{" "}
                                {t.and}{" "}
                                <Link
                                    href="/privacy"
                                    target="_blank"
                                    rel="noopener noreferrer"
                                    className="font-medium text-brand underline underline-offset-2"
                                >
                                    {t.privacy}
                                </Link>
                                .
                            </span>
                        </label>

                        {error && (
                            <div
                                role="alert"
                                className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-xs text-red-700"
                            >
                                {error}
                            </div>
                        )}

                        <button
                            type="submit"
                            disabled={!isFormValid || isSubmitting}
                            className={`group flex min-h-11 sm:min-h-12 w-full items-center justify-center gap-2 rounded-xl bg-brand py-2.5 sm:py-3 font-semibold text-brand-foreground shadow-sm transition hover:-translate-y-0.5 hover:bg-brand-dark focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:translate-y-0 active:scale-[0.99] disabled:cursor-not-allowed disabled:opacity-50 disabled:hover:translate-y-0 ${
                                isHi ? "text-[15px]" : "text-sm"
                            }`}
                        >
                            {isSubmitting ? (
                                <>
                                    <LoaderCircle
                                        size={17}
                                        className="animate-spin"
                                    />
                                    {t.submitting}
                                </>
                            ) : (
                                <>
                                    {t.submit}
                                    <ArrowRight
                                        size={17}
                                        className="transition-transform group-hover:translate-x-1"
                                    />
                                </>
                            )}
                        </button>
                    </form>

                    <p
                        className={`mt-3 sm:mt-4 text-center text-muted-foreground ${
                            isHi ? "text-sm" : "text-xs sm:text-sm"
                        }`}
                    >
                        {t.alreadyAccount}{" "}
                        <Link
                            href="/auth/login"
                            className="font-semibold text-brand hover:underline"
                        >
                            {t.signIn}
                        </Link>
                    </p>

                    <div className="mt-3 hidden border-t border-border/70 pt-3 text-center sm:block">
                        <p
                            className={`font-medium text-muted-foreground ${
                                isHi ? "text-xs" : "text-[11px]"
                            }`}
                        >
                            {t.footerTagline}
                        </p>
                    </div>
                </div>
            </section>
        </main>
    );
}