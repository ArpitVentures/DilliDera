"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Menu, X, ArrowUpRight } from "lucide-react";

const navigationLinks = [
    { label: "Discover", href: "#discover" },
    { label: "Why DilliDera", href: "#why-dillidera" },
    { label: "How it works", href: "#how-it-works" },
];

export default function MobileNavigation() {
    const [isOpen, setIsOpen] = useState(false);

    const closeMenu = () => setIsOpen(false);

    useEffect(() => {
        if (!isOpen) return;

        const handleKeyDown = (event: KeyboardEvent) => {
            if (event.key === "Escape") {
                closeMenu();
            }
        };

        document.addEventListener("keydown", handleKeyDown);

        return () => {
            document.removeEventListener("keydown", handleKeyDown);
        };
    }, [isOpen]);

    return (
        <div className="relative lg:hidden">
            <button
                type="button"
                onClick={() => setIsOpen((previous) => !previous)}
                aria-label={isOpen ? "Close navigation menu" : "Open navigation menu"}
                aria-expanded={isOpen}
                aria-controls="mobile-navigation-menu"
                className="flex size-10 items-center justify-center rounded-xl border border-border bg-card text-foreground transition hover:bg-muted focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
            >
                {isOpen ? <X size={20} /> : <Menu size={20} />}
            </button>

            <div
                id="mobile-navigation-menu"
                aria-hidden={!isOpen}
                inert={!isOpen}
                className={`fixed inset-x-0 top-[68px] z-40 grid w-full max-h-[calc(100dvh-68px)] overflow-y-auto border-b border-border bg-background shadow-lg transition-[grid-template-rows,opacity,transform] duration-300 ease-in-out ${
                    isOpen
                        ? "grid-rows-[1fr] translate-y-0 opacity-100"
                        : "pointer-events-none grid-rows-[0fr] -translate-y-2 opacity-0"
                }`}
            >
                <div className="min-h-0 overflow-hidden">
                    <nav
                        aria-label="Mobile navigation"
                        className="flex flex-col px-5 pb-6 pt-3 sm:px-8"
                    >
                        {navigationLinks.map((link) => (
                            <Link
                                key={link.href}
                                href={link.href}
                                onClick={closeMenu}
                                className="border-b border-border/70 py-4 text-sm font-medium text-foreground transition hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
                            >
                                {link.label}
                            </Link>
                        ))}

                        <div className="mt-5 grid grid-cols-2 gap-3">
                            <Link
                                href="/auth/login"
                                onClick={closeMenu}
                                className="flex min-h-11 items-center justify-center rounded-xl border border-border text-sm font-semibold transition hover:bg-muted focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                            >
                                Log in
                            </Link>

                            <Link
                                href="/auth/login"
                                onClick={closeMenu}
                                className="flex min-h-11 items-center justify-center gap-2 rounded-xl bg-brand px-3 text-sm font-semibold text-brand-foreground transition hover:bg-brand-dark focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                            >
                                Get started
                                <ArrowUpRight size={15} />
                            </Link>
                        </div>
                    </nav>
                </div>
            </div>
        </div>
    );
}
