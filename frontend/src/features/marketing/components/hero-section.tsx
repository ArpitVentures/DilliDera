import Link from "next/link";
import {
    ArrowRight,
    CheckCircle2,
    HeartHandshake,
    MapPin,
    TrainFront,
} from "lucide-react";
import ScrollReveal from "@/components/shared/scroll-reveal";
import MetroTrainAnimation from "./metro-train-animation";

export default function HeroSection() {
    return (
        <section className="relative px-5 pb-16 pt-14 sm:px-8 sm:pt-20 lg:px-12 lg:pb-24 lg:pt-24">
            <div className="mx-auto grid max-w-7xl items-center gap-12 lg:grid-cols-[1.05fr_0.95fr]">

                <ScrollReveal>
                    <div className="max-w-2xl">

                        <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-brand/20 bg-brand/5 px-3 py-2 text-[11px] font-semibold text-brand-dark">
                            <MapPin size={13} />
                            MADE FOR DELHI NCR
                        </div>

                        <h1 className="text-[2.65rem] font-semibold leading-[1.12] tracking-[-0.055em] sm:text-6xl lg:text-7xl">
                            अपना ठिकाना।
                            <br />
                            अपने लोग।
                            <span className="mt-2 block text-brand">
                Your kind of living.
              </span>
                        </h1>

                        <p className="mt-6 max-w-lg text-sm leading-7 text-muted-foreground sm:text-base">
                            Finding a place to live should feel exciting, not exhausting.
                            Discover shared homes and roommates that fit your budget,
                            lifestyle and everyday commute.
                        </p>

                        <div className="mt-8 flex flex-col gap-3 sm:flex-row">

                            <Link
                                href="/auth/login"
                                className="inline-flex min-h-12 items-center justify-center gap-2 rounded-xl bg-brand px-6 text-sm font-semibold text-brand-foreground transition hover:-translate-y-0.5 hover:bg-brand-dark focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:scale-[0.98]"
                            >
                                Find your place
                                <ArrowRight size={17} />
                            </Link>

                            <Link
                                href="#how-it-works"
                                className="inline-flex min-h-12 items-center justify-center gap-2 rounded-xl border border-border bg-card px-6 text-sm font-semibold transition hover:bg-muted focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand"
                            >
                                Discover how it works
                            </Link>

                        </div>

                        <div className="mt-9 flex flex-wrap items-center gap-x-5 gap-y-3 text-xs text-muted-foreground">
              <span className="inline-flex items-center gap-2">
                <CheckCircle2 size={15} className="text-brand" />
                Transparent expenses
              </span>

                            <span className="inline-flex items-center gap-2">
                <CheckCircle2 size={15} className="text-brand" />
                Lifestyle compatibility
              </span>
                        </div>

                    </div>
                </ScrollReveal>

                <ScrollReveal delay={0.2}>
                    <div className="relative mx-auto w-full max-w-[480px]">

                        <div className="absolute -right-8 -top-8 size-40 rounded-full bg-brand/10 blur-3xl" />
                        <div className="absolute -bottom-8 -left-8 size-40 rounded-full bg-orange-200/30 blur-3xl" />

                        <div className="relative rounded-[28px] border border-border bg-card p-3 shadow-xl shadow-stone-900/5 sm:p-4">

                            <MetroTrainAnimation />

                            <div className="grid grid-cols-2 gap-3 p-2 pt-4">

                                <div className="rounded-xl bg-muted p-3">
                                    <TrainFront size={18} className="text-brand" />

                                    <p className="mt-2 text-xs font-semibold">
                                        Metro connected
                                    </p>

                                    <p className="mt-1 text-[10px] text-muted-foreground">
                                        Commute with ease
                                    </p>
                                </div>

                                <div className="rounded-xl bg-muted p-3">
                                    <HeartHandshake size={18} className="text-brand" />

                                    <p className="mt-2 text-xs font-semibold">
                                        Better matches
                                    </p>

                                    <p className="mt-1 text-[10px] text-muted-foreground">
                                        Beyond just rent
                                    </p>
                                </div>

                            </div>
                        </div>
                    </div>
                </ScrollReveal>

            </div>
        </section>
    );
}
