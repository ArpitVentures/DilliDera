import {
    Search,
    Users,
    KeyRound,
    ArrowDown,
} from "lucide-react";

import type { LucideIcon } from "lucide-react";
import ScrollReveal from "@/components/shared/scroll-reveal";

type Step = {
    number: string;
    title: string;
    description: string;
    icon: LucideIcon;
    tag: string;
    accent: {
        icon: string;
        hoverIcon: string;
        tag: string;
        number: string;
    };
};

const steps: Step[] = [
    {
        number: "01",
        title: "Explore places",
        description:
            "Discover shared accommodation by location, budget and Metro connectivity.",
        icon: Search,
        tag: "DISCOVER",
        accent: {
            icon: "border-sky-500/20 bg-sky-500/10 text-sky-700",
            hoverIcon: "group-hover:bg-sky-600 group-hover:text-white",
            tag: "text-sky-700",
            number: "group-hover:text-sky-600/30",
        },
    },
    {
        number: "02",
        title: "Find your match",
        description:
            "Understand roommate habits, routines and lifestyle compatibility.",
        icon: Users,
        tag: "CONNECT",
        accent: {
            icon: "border-violet-500/20 bg-violet-500/10 text-violet-700",
            hoverIcon: "group-hover:bg-violet-600 group-hover:text-white",
            tag: "text-violet-700",
            number: "group-hover:text-violet-600/30",
        },
    },
    {
        number: "03",
        title: "Move in with confidence",
        description:
            "Get to know your landlord, understand the house rules, review every cost and coordinate your move with clarity.",
        icon: KeyRound,
        tag: "SETTLE IN",
        accent: {
            icon: "border-teal-500/20 bg-teal-500/10 text-teal-700",
            hoverIcon: "group-hover:bg-teal-600 group-hover:text-white",
            tag: "text-teal-700",
            number: "group-hover:text-teal-600/30",
        },
    },
];

export default function HowItWorks() {
    return (
        <section
            id="how-it-works"
            className="scroll-mt-24 px-5 py-16 sm:px-8 lg:px-12 lg:py-24"
        >
            <div className="mx-auto max-w-7xl">
                <ScrollReveal>
                    <div className="mx-auto max-w-2xl text-center">
                        <span className="text-xs font-bold uppercase tracking-[0.18em] text-brand">
                            Simple by design
                        </span>

                        <h2 className="mt-3 text-3xl font-semibold tracking-tight sm:text-4xl">
                            Your next chapter, in three steps.
                        </h2>

                        <p className="mt-3 text-sm leading-7 text-muted-foreground">
                            From finding the right neighbourhood to sharing
                            a space with the right people, we make the journey
                            easier to navigate.
                        </p>
                    </div>
                </ScrollReveal>

                <div className="relative mt-12 grid gap-10 md:mt-14 md:grid-cols-3 md:gap-7 lg:gap-10">

                    <div
                        aria-hidden="true"
                        className="absolute left-[16.66%] right-[16.66%] top-7 hidden border-t border-dashed border-border md:block"
                    />

                    {steps.map((step, index) => {
                        const Icon = step.icon;

                        return (
                            <ScrollReveal
                                key={step.number}
                                delay={index * 0.12}
                                className="relative h-full"
                            >
                                <article className="group relative flex h-full flex-col rounded-2xl border border-border bg-card p-6 transition-all duration-300 hover:-translate-y-1 hover:border-brand/35 hover:shadow-lg hover:shadow-stone-900/5">
                                    <div className="relative z-10 flex items-center justify-between">
                                        <div
                                            className={`flex size-14 items-center justify-center rounded-2xl border shadow-xs transition-all duration-300 group-hover:-translate-y-0.5 ${step.accent.icon} ${step.accent.hoverIcon}`}
                                        >
                                            <Icon
                                                size={23}
                                                strokeWidth={1.8}
                                            />
                                        </div>

                                        <span
                                            className={`font-mono text-4xl font-semibold tracking-tighter text-muted-foreground/20 transition-colors duration-300 ${step.accent.number}`}
                                        >
                                            {step.number}
                                        </span>
                                    </div>

                                    <div className="mt-6 border-t border-border pt-5">
                                        <span
                                            className={`font-mono text-[10px] font-bold tracking-[0.18em] ${step.accent.tag}`}
                                        >
                                            {step.tag}
                                        </span>

                                        <h3 className="mt-2.5 text-xl font-semibold tracking-tight">
                                            {step.title}
                                        </h3>

                                        <p className="mt-2.5 text-sm leading-7 text-muted-foreground">
                                            {step.description}
                                        </p>
                                    </div>

                                    {index !== steps.length - 1 && (
                                        <div
                                            aria-hidden="true"
                                            className="absolute -bottom-8 left-1/2 flex -translate-x-1/2 flex-col items-center text-muted-foreground/50 md:hidden"
                                        >
                                            <div className="h-3.5 border-l border-dashed border-border" />
                                            <ArrowDown size={13} />
                                        </div>
                                    )}
                                </article>
                            </ScrollReveal>
                        );
                    })}
                </div>
            </div>
        </section>
    );
}