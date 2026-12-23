"use client";

import { useState } from "react";
import Link from "next/link";
import {
    ArrowLeft,
    ArrowRight,
    Eye,
    EyeOff,
    Home,
    LockKeyhole,
    Mail,
    ShieldCheck,
    UserRound,
    Check,
} from "lucide-react";

export default function RegisterPage() {
    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [acceptedTerms, setAcceptedTerms] = useState(false);

    const passwordRequirements = [
        {
            label: "At least 8 characters",
            valid: password.length >= 8,
        },
        {
            label: "One uppercase letter",
            valid: /[A-Z]/.test(password),
        },
        {
            label: "One number",
            valid: /\d/.test(password),
        },
    ];

    const passwordsMatch =
        confirmPassword.length > 0 && password === confirmPassword;

    const isPasswordValid = passwordRequirements.every(
        (requirement) => requirement.valid
    );

    const isFormValid =
        fullName.trim().length > 0 &&
        email.trim().length > 0 &&
        isPasswordValid &&
        passwordsMatch &&
        acceptedTerms;

    return (
        <main className="relative flex min-h-dvh flex-col overflow-x-hidden bg-[#29231F] text-foreground lg:flex-row lg:bg-background">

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
                        A BETTER WAY TO FIND YOUR PLACE
                    </span>

                    <h1 className="text-5xl font-semibold leading-[1.15] tracking-tight">
                        Your next chapter.
                        <span className="mt-1 block text-orange-300">
                            Starts right here.
                        </span>
                    </h1>

                    <p className="mt-6 max-w-md text-base leading-8 text-white/70">
                        A new city brings new possibilities. Find a place
                        that fits your lifestyle and people who make it
                        feel like home.
                    </p>

                    <div className="mt-12 flex items-center gap-4 border-t border-white/10 pt-7">
                        <ShieldCheck
                            className="shrink-0 text-orange-300"
                            size={24}
                        />
                        <p className="text-sm text-white/70">
                            More transparency. Better connections. A place to belong.
                        </p>
                    </div>
                </div>

                <p className="text-xs tracking-wide text-white/45">
                    MADE FOR DELHI NCR · © {new Date().getFullYear()} DILLIDERA
                </p>
            </section>

            <header className="flex items-center justify-between px-4 py-2.5 text-white sm:px-6 sm:py-4 lg:hidden">
                <Link
                    href="/"
                    className="inline-flex min-h-9 items-center gap-1.5 text-xs font-medium text-white/80 transition hover:text-white sm:text-sm"
                >
                    <ArrowLeft size={15} />
                    Back to home
                </Link>

                <div className="flex items-center gap-2">
                    <div className="flex size-8 items-center justify-center rounded-lg bg-brand text-sm font-bold text-brand-foreground sm:size-9 sm:rounded-xl sm:text-base">
                        डे
                    </div>
                    <div>
                        <p className="text-xs font-bold leading-tight sm:text-sm">
                            DilliDera
                        </p>
                        <p lang="hi" className="text-[9px] text-white/60 sm:text-[10px]">
                            दिल्ली डेरा
                        </p>
                    </div>
                </div>
            </header>

            <section className="relative z-10 flex flex-1 flex-col justify-start rounded-t-3xl bg-background px-4 py-4 shadow-2xl sm:rounded-t-[32px] sm:px-8 sm:py-6 lg:min-h-dvh lg:w-[52%] lg:justify-center lg:rounded-none lg:px-10 lg:py-6 lg:shadow-none">
                <div className="mx-auto w-full max-w-[420px]">

                    <div className="mb-4 hidden lg:block">
                        <Link
                            href="/"
                            className="inline-flex items-center gap-2 text-sm font-medium text-muted-foreground transition hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                        >
                            <ArrowLeft size={16} />
                            Back to home
                        </Link>
                    </div>

                    <div className="mb-3 sm:mb-4">
                        <span className="text-[10px] font-bold uppercase tracking-[0.18em] text-brand sm:text-[11px]">
                            Join DilliDera
                        </span>

                        <h2 className="mt-0.5 text-2xl font-semibold tracking-tight sm:mt-1 sm:text-3xl">
                            Find your place.
                        </h2>

                        <p className="mt-0.5 text-xs leading-5 text-muted-foreground sm:text-sm">
                            Create an account and start your next chapter.
                        </p>
                    </div>

                    <button
                        type="button"
                        className="flex min-h-11 w-full items-center justify-center gap-2.5 rounded-xl border border-border bg-card px-4 py-2 text-xs font-semibold text-foreground shadow-xs transition hover:border-brand/40 hover:bg-muted/60 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:scale-[0.99] sm:min-h-12 sm:gap-3 sm:px-5 sm:py-2.5 sm:text-sm"
                    >
                        <svg
                            viewBox="0 0 48 48"
                            className="size-4 shrink-0 sm:size-5"
                            aria-hidden="true"
                        >
                            <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5Z"/>
                            <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.72 7.18l7.2 5.58c4.2-3.88 7.56-9.6 7.56-17.23Z"/>
                            <path fill="#FBBC05" d="M10.53 28.59A14.4 14.4 0 0 1 9.75 24c0-1.59.27-3.12.75-4.59l-7.98-6.19A23.9 23.9 0 0 0 0 24c0 3.86.93 7.5 2.52 10.78l8.01-6.19Z"/>
                            <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.9-5.79l-7.2-5.58c-2 1.35-4.56 2.15-8.7 2.15-6.26 0-11.57-4.22-13.47-9.97l-8.01 6.19C6.51 43.62 14.62 48 24 48Z"/>
                        </svg>
                        Continue with Google
                    </button>

                    <div className="my-2.5 flex items-center gap-3 sm:my-3.5">
                        <div className="h-px flex-1 bg-border" />
                        <span className="font-mono text-[9.5px] font-medium text-muted-foreground sm:text-[10.5px]">
                            OR CONTINUE WITH EMAIL
                        </span>
                        <div className="h-px flex-1 bg-border" />
                    </div>

                    <form
                        className="space-y-2.5 sm:space-y-3"
                        onSubmit={(event) => event.preventDefault()}
                    >
                        <div>
                            <label
                                htmlFor="fullName"
                                className="mb-1 block text-xs font-medium sm:text-sm"
                            >
                                Full name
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
                                    maxLength={100}
                                    placeholder="Your full name"
                                    value={fullName}
                                    onChange={(event) =>
                                        setFullName(event.target.value)
                                    }
                                    className="min-h-11 w-full rounded-xl border border-border bg-card py-2 pl-10 pr-3.5 text-xs outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:min-h-12 sm:py-2.5 sm:pl-11 sm:pr-4 sm:text-sm"
                                />
                            </div>
                        </div>

                        <div>
                            <label
                                htmlFor="email"
                                className="mb-1 block text-xs font-medium sm:text-sm"
                            >
                                Email address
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
                                    required
                                    placeholder="you@example.com"
                                    value={email}
                                    onChange={(event) =>
                                        setEmail(event.target.value)
                                    }
                                    className="min-h-11 w-full rounded-xl border border-border bg-card py-2 pl-10 pr-3.5 text-xs outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:min-h-12 sm:py-2.5 sm:pl-11 sm:pr-4 sm:text-sm"
                                />
                            </div>
                        </div>

                        <div>
                            <label
                                htmlFor="password"
                                className="mb-1 block text-xs font-medium sm:text-sm"
                            >
                                Password
                            </label>

                            <div className="relative">
                                <LockKeyhole
                                    className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-muted-foreground sm:left-4"
                                    size={16}
                                />
                                <input
                                    id="password"
                                    type={showPassword ? "text" : "password"}
                                    autoComplete="new-password"
                                    required
                                    placeholder="Create a password"
                                    value={password}
                                    onChange={(event) =>
                                        setPassword(event.target.value)
                                    }
                                    className="min-h-11 w-full rounded-xl border border-border bg-card py-2 pl-10 pr-11 text-xs outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:min-h-12 sm:py-2.5 sm:pl-11 sm:pr-12 sm:text-sm"
                                />

                                <button
                                    type="button"
                                    aria-label={showPassword ? "Hide password" : "Show password"}
                                    onClick={() =>
                                        setShowPassword((prev) => !prev)
                                    }
                                    className="absolute right-1.5 top-1/2 flex size-8 -translate-y-1/2 items-center justify-center rounded-lg text-muted-foreground transition hover:bg-muted hover:text-brand focus-visible:outline-2 focus-visible:outline-brand sm:right-2 sm:size-9"
                                >
                                    {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                                </button>
                            </div>

                            <div className="mt-1.5 flex flex-wrap gap-x-3 gap-y-1">
                                {passwordRequirements.map((requirement) => (
                                    <span
                                        key={requirement.label}
                                        className={`inline-flex items-center gap-1 text-[10px] ${
                                            requirement.valid
                                                ? "text-green-600"
                                                : "text-muted-foreground"
                                        }`}
                                    >
                                        <Check size={11} />
                                        {requirement.label}
                                    </span>
                                ))}
                            </div>
                        </div>

                        <div>
                            <label
                                htmlFor="confirmPassword"
                                className="mb-1 block text-xs font-medium sm:text-sm"
                            >
                                Confirm password
                            </label>

                            <div className="relative">
                                <LockKeyhole
                                    className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-muted-foreground sm:left-4"
                                    size={16}
                                />
                                <input
                                    id="confirmPassword"
                                    type={showConfirmPassword ? "text" : "password"}
                                    autoComplete="new-password"
                                    required
                                    placeholder="Re-enter your password"
                                    value={confirmPassword}
                                    onChange={(event) =>
                                        setConfirmPassword(event.target.value)
                                    }
                                    className="min-h-11 w-full rounded-xl border border-border bg-card py-2 pl-10 pr-11 text-xs outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:min-h-12 sm:py-2.5 sm:pl-11 sm:pr-12 sm:text-sm"
                                />

                                <button
                                    type="button"
                                    aria-label={showConfirmPassword ? "Hide password" : "Show password"}
                                    onClick={() =>
                                        setShowConfirmPassword((prev) => !prev)
                                    }
                                    className="absolute right-1.5 top-1/2 flex size-8 -translate-y-1/2 items-center justify-center rounded-lg text-muted-foreground transition hover:bg-muted hover:text-brand focus-visible:outline-2 focus-visible:outline-brand sm:right-2 sm:size-9"
                                >
                                    {showConfirmPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                                </button>
                            </div>

                            {confirmPassword.length > 0 && (
                                <p
                                    className={`mt-1 text-[10px] ${
                                        passwordsMatch
                                            ? "text-green-600"
                                            : "text-red-500"
                                    }`}
                                >
                                    {passwordsMatch
                                        ? "Passwords match"
                                        : "Passwords do not match"}
                                </p>
                            )}
                        </div>

                        <label className="flex cursor-pointer items-start gap-2.5 pt-0.5 text-[11px] leading-5 text-muted-foreground">
                            <input
                                type="checkbox"
                                checked={acceptedTerms}
                                onChange={(event) =>
                                    setAcceptedTerms(event.target.checked)
                                }
                                className="mt-1 size-3.5 shrink-0 accent-brand"
                            />
                            <span>
                                I agree to the{" "}
                                <Link
                                    href="/terms"
                                    className="font-medium text-brand underline underline-offset-2"
                                >
                                    Terms
                                </Link>{" "}
                                and{" "}
                                <Link
                                    href="/privacy"
                                    className="font-medium text-brand underline underline-offset-2"
                                >
                                    Privacy Policy
                                </Link>.
                            </span>
                        </label>

                        <button
                            type="submit"
                            disabled={!isFormValid}
                            className="group flex min-h-11 w-full items-center justify-center gap-2 rounded-xl bg-brand py-2.5 text-xs font-semibold text-brand-foreground shadow-sm transition hover:-translate-y-0.5 hover:bg-brand-dark focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:translate-y-0 active:scale-[0.99] disabled:cursor-not-allowed disabled:opacity-50 disabled:hover:translate-y-0 sm:min-h-12 sm:py-3 sm:text-sm"
                        >
                            Create account
                            <ArrowRight
                                size={16}
                                className="transition-transform group-hover:translate-x-1"
                            />
                        </button>
                    </form>

                    <p className="mt-3 text-center text-xs text-muted-foreground sm:mt-4 sm:text-sm">
                        Already have an account?{" "}
                        <Link
                            href="/auth/login"
                            className="font-semibold text-brand hover:underline"
                        >
                            Sign in
                        </Link>
                    </p>
                </div>
            </section>
        </main>
    );
}