import Link from "next/link";
import { ArrowUpRight } from "lucide-react";
import MobileNavigation from "./mobile-navigation";

const navigationLinks = [
    { label: "Discover", href: "#discover" },
    { label: "Why DilliDera", href: "#why-dillidera" },
    { label: "How it works", href: "#how-it-works" },
];

export default function MarketingHeader() {
    return (
        <header className="sticky top-0 z-50 border-b border-border/80 bg-background/90 backdrop-blur-xl">
            <nav
                aria-label="Main navigation"
                className="mx-auto flex h-[68px] max-w-7xl items-center justify-between px-5 sm:px-8 lg:px-12"
            >

                <Link
                    href="/"
                    aria-label="DilliDera home"
                    className="flex shrink-0 items-center gap-2.5"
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

                <div className="hidden items-center gap-6 text-sm font-medium text-muted-foreground lg:flex">
                    {navigationLinks.map((link) => (
                        <Link
                            key={link.href}
                            href={link.href}
                            className="whitespace-nowrap transition-colors hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                        >
                            {link.label}
                        </Link>
                    ))}
                </div>

                <div className="hidden items-center gap-4 lg:flex">
                    <Link
                        href="/auth/login"
                        className="text-sm font-semibold transition-colors hover:text-brand focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                    >
                        Log in
                    </Link>

                    <Link
                        href="/auth/login"
                        className="inline-flex min-h-10 items-center gap-2 rounded-xl bg-foreground px-4 text-xs font-semibold text-background transition-colors hover:bg-brand hover:text-brand-foreground focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                    >
                        Get started
                        <ArrowUpRight size={15} />
                    </Link>
                </div>

                <MobileNavigation />
            </nav>
        </header>
    );
}
