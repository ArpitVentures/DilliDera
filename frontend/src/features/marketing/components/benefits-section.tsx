import {
    ShieldCheck,
    TrainFront,
    Users,
    Wallet,
    CheckCircle2,
    Sparkles,
} from "lucide-react";

import type { LucideIcon } from "lucide-react";
import ScrollReveal from "@/components/shared/scroll-reveal";

type Benefit = {
    icon: LucideIcon;
    tag: string;
    title: string;
    description: string;
    number: string;
    className: string;
    visual?: "cost-preview" | "trust-preview";
    accent: {
        icon: string;
        glow: string;
        preview: string;
    };
};

const benefits: Benefit[] = [
    {
        icon: Wallet,
        tag: "TRANSPARENCY",
        title: "Know the real cost",
        description:
            "Rent, deposit, bills and shared household expenses laid out upfront—so there are no unpleasant surprises later.",
        number: "01",
        className: "lg:col-span-2",
        visual: "cost-preview",
        accent: {
            icon: "border-amber-500/20 bg-amber-500/10 text-amber-700",
            glow: "bg-amber-500/10",
            preview: "text-amber-700",
        },
    },
    {
        icon: TrainFront,
        tag: "COMMUTE",
        title: "Stay Metro connected",
        description:
            "Discover accommodation around the stations, campuses and work hubs that matter to your routine.",
        number: "02",
        className: "lg:col-span-1",
        accent: {
            icon: "border-sky-500/20 bg-sky-500/10 text-sky-700",
            glow: "bg-sky-500/10",
            preview: "text-sky-700",
        },
    },
    {
        icon: Users,
        tag: "COMPATIBILITY",
        title: "Find your kind of people",
        description:
            "Explore roommates based on sleep schedules, food habits and everyday lifestyle compatibility.",
        number: "03",
        className: "lg:col-span-1",
        accent: {
            icon: "border-violet-500/20 bg-violet-500/10 text-violet-700",
            glow: "bg-violet-500/10",
            preview: "text-violet-700",
        },
    },
    {
        icon: ShieldCheck,
        tag: "ACCOUNTABILITY",
        title: "Make informed decisions",
        description:
            "Structured house rules, transparent maintenance responsibilities and identity-reviewed profiles.",
        number: "04",
        className: "lg:col-span-2",
        visual: "trust-preview",
        accent: {
            icon: "border-teal-500/20 bg-teal-500/10 text-teal-700",
            glow: "bg-teal-500/10",
            preview: "text-teal-700",
        },
    },
];

export default function BenefitsSection() {
    return (
        <section
            id="why-dillidera"
            className="scroll-mt-24 bg-muted/70 px-5 py-16 sm:px-8 lg:px-12 lg:py-24"
        >
            <div className="mx-auto max-w-7xl">
                <ScrollReveal>
                    <div className="max-w-xl">
                        <span className="text-xs font-bold uppercase tracking-[0.18em] text-brand">
                            A more thoughtful way to live together
                        </span>

                        <h2 className="mt-3 text-3xl font-semibold tracking-tight sm:text-4xl">
                            More than four walls and a rent agreement.
                        </h2>

                        <p className="mt-3 text-sm leading-7 text-muted-foreground">
                            The right place is about the people, the costs and
                            the little things that make everyday living work.
                        </p>
                    </div>
                </ScrollReveal>

                <div className="mt-9 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                    {benefits.map(
                        (
                            {
                                icon: Icon,
                                tag,
                                title,
                                description,
                                number,
                                className,
                                visual,
                                accent,
                            },
                            index
                        ) => (
                            <ScrollReveal
                                key={number}
                                delay={index * 0.08}
                                className={className}
                            >
                                <article className="group relative flex h-full flex-col justify-between overflow-hidden rounded-2xl border border-border bg-card p-5 transition-all duration-300 hover:-translate-y-1 hover:border-brand/40 hover:shadow-xl hover:shadow-stone-900/5 active:scale-[0.99] sm:p-6">

                                    <div
                                        aria-hidden="true"
                                        className={`pointer-events-none absolute -right-12 -top-12 size-40 rounded-full opacity-0 blur-2xl transition-opacity duration-300 group-hover:opacity-100 ${accent.glow}`}
                                    />

                                    <div>

                                        <div className="flex items-center justify-between gap-2">
                                            <div className="flex items-center gap-2.5">
                                                <div
                                                    className={`flex size-10 items-center justify-center rounded-xl border transition-transform duration-300 group-hover:scale-105 ${accent.icon}`}
                                                >
                                                    <Icon
                                                        size={20}
                                                        strokeWidth={1.8}
                                                    />
                                                </div>
                                                <span className="rounded-md bg-muted px-2 py-1 font-mono text-[10px] font-semibold tracking-wider text-muted-foreground">
                                                    {tag}
                                                </span>
                                            </div>

                                            <span className="font-mono text-xs font-medium text-muted-foreground/60">
                                                {number}
                                            </span>
                                        </div>

                                        <div className="mt-6 flex flex-col justify-between gap-5 lg:flex-row lg:items-end">
                                            <div className="max-w-md">
                                                <h3 className="text-lg font-semibold tracking-tight">
                                                    {title}
                                                </h3>

                                                <p className="mt-2 text-xs leading-6 text-muted-foreground sm:text-[13px]">
                                                    {description}
                                                </p>
                                            </div>

                                            {visual === "cost-preview" && (
                                                <div className="w-full shrink-0 rounded-xl border border-border bg-background/80 p-3 text-xs lg:w-64">
                                                    <p className="mb-2 font-mono text-[9.5px] font-bold tracking-wider text-muted-foreground/80">
                                                        ILLUSTRATIVE MONTHLY BREAKDOWN
                                                    </p>
                                                    <div className="flex items-center justify-between text-[11px] text-muted-foreground">
                                                        <span>Base Rent</span>
                                                        <span className="font-mono font-medium text-foreground">
                                                            ₹9,500
                                                        </span>
                                                    </div>
                                                    <div className="mt-1.5 flex items-center justify-between text-[11px] text-muted-foreground">
                                                        <span>Wi-Fi + Maid Split</span>
                                                        <span className="font-mono font-medium text-foreground">
                                                            ₹1,650
                                                        </span>
                                                    </div>
                                                    <div
                                                        className={`mt-2 flex items-center justify-between border-t border-border pt-2 text-[11px] font-semibold ${accent.preview}`}
                                                    >
                                                        <span>Brokerage Fee</span>
                                                        <span className="font-mono">
                                                            ₹0
                                                        </span>
                                                    </div>
                                                </div>
                                            )}

                                            {visual === "trust-preview" && (
                                                <div className="flex w-full shrink-0 flex-col gap-1.5 rounded-xl border border-border bg-background/80 p-3 text-[11px] lg:w-64">
                                                    <span className="inline-flex items-center gap-1.5 font-medium text-foreground">
                                                        <CheckCircle2
                                                            size={14}
                                                            className={`shrink-0 ${accent.preview}`}
                                                        />
                                                        Identity-reviewed profiles
                                                    </span>
                                                    <span className="inline-flex items-center gap-1.5 font-medium text-foreground">
                                                        <CheckCircle2
                                                            size={14}
                                                            className={`shrink-0 ${accent.preview}`}
                                                        />
                                                        Scheduled owner visit rules
                                                    </span>
                                                    <span
                                                        className={`inline-flex items-center gap-1.5 font-medium ${accent.preview}`}
                                                    >
                                                        <Sparkles
                                                            size={14}
                                                            className="shrink-0"
                                                        />
                                                        Clear repair & deposit terms
                                                    </span>
                                                </div>
                                            )}
                                        </div>
                                    </div>
                                </article>
                            </ScrollReveal>
                        )
                    )}
                </div>
            </div>
        </section>
    );
}