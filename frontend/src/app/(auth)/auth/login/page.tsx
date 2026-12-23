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
} from "lucide-react";

export default function LoginPage() {
    const [showPassword, setShowPassword] = useState(false);
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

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
                        YOUR NEXT CHAPTER STARTS HERE
                    </span>

                    <h1 className="text-5xl font-semibold leading-[1.15] tracking-tight">
                        A place to belong.
                        <span className="mt-1 block text-orange-300">
                            People to connect with.
                        </span>
                    </h1>

                    <p className="mt-6 max-w-md text-base leading-8 text-white/70">
                        Finding a home in a new city should feel exciting,
                        not overwhelming. Discover spaces and people that
                        feel right.
                    </p>

                    <div className="mt-12 flex items-center gap-4 border-t border-white/10 pt-7">
                        <ShieldCheck
                            className="shrink-0 text-orange-300"
                            size={24}
                        />
                        <p className="text-sm text-white/70">
                            Built around transparency, trust and better living.
                        </p>
                    </div>
                </div>

                <p className="text-xs tracking-wide text-white/45">
                    MADE FOR DELHI NCR · © {new Date().getFullYear()} DILLIDERA
                </p>
            </section>

            <header className="flex items-center justify-between px-4 py-2 text-white sm:px-5 sm:pb-6 sm:pt-5 lg:hidden">
                <Link
                    href="/"
                    className="inline-flex min-h-9 items-center gap-1.5 text-xs font-medium text-white/80 transition hover:text-white sm:min-h-10 sm:gap-2 sm:text-sm"
                >
                    <ArrowLeft size={15} />
                    Back to home
                </Link>

                <div className="flex items-center gap-2">
                    <div className="flex size-8 items-center justify-center rounded-lg bg-brand text-sm font-bold text-brand-foreground sm:size-9 sm:rounded-xl sm:text-base">
                        डे
                    </div>
                    <div className="text-left">
                        <p className="text-xs font-bold leading-tight sm:text-sm">
                            DilliDera
                        </p>
                        <p lang="hi" className="text-[9px] text-white/60 sm:text-[10px]">
                            दिल्ली डेरा
                        </p>
                    </div>
                </div>
            </header>

            <section className="relative z-10 flex flex-1 flex-col justify-center rounded-t-3xl bg-background px-4 py-3.5 shadow-2xl sm:rounded-t-[32px] sm:px-8 sm:py-8 lg:min-h-dvh lg:w-[52%] lg:rounded-none lg:px-12 lg:py-8 lg:shadow-none">

                <div className="absolute left-12 top-8 hidden lg:block">
                    <Link
                        href="/"
                        className="inline-flex min-h-10 items-center gap-2 text-sm font-medium text-muted-foreground transition hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                    >
                        <ArrowLeft size={16} />
                        Back to home
                    </Link>
                </div>

                <div className="mx-auto my-auto w-full max-w-[420px]">
                    <div>
                        <div className="mb-3 sm:mb-6">
                            <span className="text-[10px] font-bold uppercase tracking-[0.18em] text-brand sm:text-[11px]">
                                Welcome to DilliDera
                            </span>

                            <h2 className="mt-1 text-2xl font-semibold tracking-tight sm:mt-1.5 sm:text-4xl">
                                Welcome home.
                            </h2>

                            <p className="mt-1 text-xs leading-5 text-muted-foreground sm:mt-1.5 sm:text-sm sm:leading-6">
                                Sign in to discover your space and find your people.
                            </p>
                        </div>

                        <button
                            type="button"
                            className="flex min-h-11 w-full items-center justify-center gap-2.5 rounded-xl border border-border bg-card px-4 py-2.5 text-xs font-semibold text-foreground shadow-xs transition hover:border-brand/40 hover:bg-muted/60 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:scale-[0.99] sm:min-h-12 sm:gap-3 sm:px-5 sm:py-3 sm:text-sm"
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
                            Continue with Google
                        </button>

                        <div className="my-3 flex items-center gap-3 sm:my-5">
                            <div className="h-px flex-1 bg-border" />
                            <span className="font-mono text-[9.5px] font-medium text-muted-foreground sm:text-[10.5px]">
                                OR CONTINUE WITH EMAIL
                            </span>
                            <div className="h-px flex-1 bg-border" />
                        </div>

                        <form
                            className="space-y-2.5 sm:space-y-4"
                            onSubmit={(event) => event.preventDefault()}
                        >
                            <div>
                                <label
                                    htmlFor="email"
                                    className="mb-1 block text-xs font-medium sm:mb-1.5 sm:text-sm"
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
                                        className="min-h-11 w-full rounded-xl border border-border bg-card py-2.5 pl-10 pr-3.5 text-xs outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:min-h-12 sm:py-3 sm:pl-11 sm:pr-4 sm:text-sm"
                                    />
                                </div>
                            </div>

                            <div>
                                <div className="mb-1 flex items-center justify-between sm:mb-1.5">
                                    <label
                                        htmlFor="password"
                                        className="text-xs font-medium sm:text-sm"
                                    >
                                        Password
                                    </label>

                                    <Link
                                        href="/auth/forgot-password"
                                        className="text-[11px] font-medium text-brand hover:underline sm:text-xs"
                                    >
                                        Forgot password?
                                    </Link>
                                </div>

                                <div className="relative">
                                    <LockKeyhole
                                        className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-muted-foreground sm:left-4"
                                        size={16}
                                    />
                                    <input
                                        id="password"
                                        type={showPassword ? "text" : "password"}
                                        autoComplete="current-password"
                                        required
                                        placeholder="Enter your password"
                                        value={password}
                                        onChange={(event) =>
                                            setPassword(event.target.value)
                                        }
                                        className="min-h-11 w-full rounded-xl border border-border bg-card py-2.5 pl-10 pr-11 text-xs outline-none transition placeholder:text-muted-foreground/60 focus:border-brand focus:ring-4 focus:ring-brand/10 sm:min-h-12 sm:py-3 sm:pl-11 sm:pr-12 sm:text-sm"
                                    />

                                    <button
                                        type="button"
                                        aria-label={
                                            showPassword
                                                ? "Hide password"
                                                : "Show password"
                                        }
                                        onClick={() =>
                                            setShowPassword((prev) => !prev)
                                        }
                                        className="absolute right-1.5 top-1/2 flex size-9 -translate-y-1/2 items-center justify-center rounded-lg text-muted-foreground transition hover:bg-muted hover:text-brand focus-visible:outline-2 focus-visible:outline-brand sm:right-2"
                                    >
                                        {showPassword ? (
                                            <EyeOff size={16} />
                                        ) : (
                                            <Eye size={16} />
                                        )}
                                    </button>
                                </div>
                            </div>

                            <button
                                type="submit"
                                className="group flex min-h-11 w-full items-center justify-center gap-2 rounded-xl bg-brand py-2.5 text-xs font-semibold text-brand-foreground shadow-sm transition hover:-translate-y-0.5 hover:bg-brand-dark focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:translate-y-0 active:scale-[0.99] sm:min-h-12 sm:py-3 sm:text-sm"
                            >
                                Sign in
                                <ArrowRight
                                    size={16}
                                    className="transition-transform group-hover:translate-x-1"
                                />
                            </button>
                        </form>

                        <p className="mt-3 text-center text-xs text-muted-foreground sm:mt-5 sm:text-sm">
                            New to DilliDera?{" "}
                            <Link
                                href="/auth/register"
                                className="font-semibold text-brand hover:underline"
                            >
                                Create an account
                            </Link>
                        </p>
                    </div>

                    <div className="mt-3.5 border-t border-border/70 pt-2.5 text-center sm:mt-8 sm:pt-4">
                        <p className="text-[10px] font-medium text-muted-foreground sm:text-[11px]">
                            Zero brokerage · Transparent house rules · Delhi-NCR
                        </p>

                        <p className="mt-0.5 text-[10px] leading-4 text-muted-foreground/75 sm:mt-1 sm:text-[11px] sm:leading-5">
                            By continuing, you agree to our{" "}
                            <Link
                                href="/terms"
                                className="underline underline-offset-2 hover:text-foreground"
                            >
                                Terms
                            </Link>{" "}
                            and{" "}
                            <Link
                                href="/privacy"
                                className="underline underline-offset-2 hover:text-foreground"
                            >
                                Privacy Policy
                            </Link>
                            .
                        </p>
                    </div>
                </div>
            </section>
        </main>
    );
}