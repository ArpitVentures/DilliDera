import Link from "next/link";
import { Mail, MapPin } from "lucide-react";

const SUPPORT_EMAIL = "dillidera.team@gmail.com";

const footerLinks = {
    explore: [
        { label: "Find a home", href: "#discover" },
        { label: "Private rooms", href: "#discover" },
        { label: "Shared rooms", href: "#discover" },
        { label: "Explore neighbourhoods", href: "#discover" },
    ],
    platform: [
        { label: "Why DilliDera", href: "#why-dillidera" },
        { label: "How it works", href: "#how-it-works" },
    ],
};

export default function MarketingFooter() {
    return (
        <footer className="border-t border-border bg-card">
            <div className="mx-auto max-w-7xl px-5 pb-8 pt-12 sm:px-8 sm:pt-14 lg:px-12 lg:pt-16">
                <div className="grid gap-x-10 gap-y-9 sm:grid-cols-2 lg:grid-cols-[1.5fr_1fr_1fr]">
                    <div className="max-w-sm">
                        <Link
                            href="/"
                            aria-label="DilliDera home"
                            className="inline-flex items-center gap-2.5"
                        >
                            <span className="flex size-10 items-center justify-center rounded-xl bg-brand text-lg font-bold text-brand-foreground">
                                डे
                            </span>

                            <span>
                                <span className="block text-lg font-bold leading-tight tracking-tight">
                                    DilliDera
                                </span>
                                <span
                                    lang="hi"
                                    className="block text-[10px] text-muted-foreground"
                                >
                                    दिल्ली डेरा
                                </span>
                            </span>
                        </Link>

                        <p className="mt-4 text-sm leading-7 text-muted-foreground">
                            Finding a place to live should be about more than just four
                            walls. Discover homes and roommates that fit your everyday life.
                        </p>

                        <div className="mt-4 flex items-center gap-2 text-xs text-muted-foreground">
                            <MapPin size={14} className="shrink-0 text-brand" />
                            <span>Made for Delhi NCR</span>
                        </div>

                        <div className="mt-5">
                            <p className="text-sm font-semibold text-foreground">
                                Have a question?
                            </p>

                            <p className="mt-1 text-xs leading-5 text-muted-foreground">
                                For general enquiries, questions or support, reach out to us at:
                            </p>

                            <a
                                href={`https://mail.google.com/mail/?view=cm&fs=1&to=${SUPPORT_EMAIL}`}
                                target="_blank"
                                rel="noopener noreferrer"
                                aria-label="Email DilliDera for general enquiries and support"
                                className="mt-3 inline-flex min-h-10 items-center gap-2 rounded-xl border border-border bg-background px-3.5 py-2 text-xs font-medium text-foreground transition hover:border-brand/40 hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                            >
                                <Mail size={15} className="shrink-0 text-brand" />
                                <span>{SUPPORT_EMAIL}</span>
                            </a>
                        </div>
                    </div>

                    <div>
                        <h3 className="text-sm font-semibold">Explore</h3>

                        <ul className="mt-4 space-y-3">
                            {footerLinks.explore.map((link) => (
                                <li key={link.label}>
                                    <Link
                                        href={link.href}
                                        className="text-sm text-muted-foreground transition hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                                    >
                                        {link.label}
                                    </Link>
                                </li>
                            ))}
                        </ul>
                    </div>

                    <div>
                        <h3 className="text-sm font-semibold">The platform</h3>

                        <ul className="mt-4 space-y-3">
                            {footerLinks.platform.map((link) => (
                                <li key={link.label}>
                                    <Link
                                        href={link.href}
                                        className="text-sm text-muted-foreground transition hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                                    >
                                        {link.label}
                                    </Link>
                                </li>
                            ))}
                        </ul>
                    </div>
                </div>

                <div className="mt-10 flex flex-col gap-3 border-t border-border pt-5 sm:mt-12 sm:flex-row sm:items-center sm:justify-between">
                    <p className="text-xs text-muted-foreground">
                        © {new Date().getFullYear()} DILLIDERA. All rights reserved.
                    </p>

                    <p lang="hi" className="text-xs text-muted-foreground">
                        अपना ठिकाना। अपने लोग।
                    </p>
                </div>
            </div>
        </footer>
    );
}