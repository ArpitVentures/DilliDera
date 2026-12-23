import Link from "next/link";
import {  MapPin } from "lucide-react";
import ScrollReveal from "@/components/shared/scroll-reveal";

export default function VisitCTA() {
    return (
        <section className="px-5 pb-16 sm:px-8 lg:px-12 lg:pb-24">
            <div className="mx-auto max-w-7xl">
                <ScrollReveal>
                    <div className="relative isolate overflow-hidden rounded-[28px] border border-white/10 bg-[#29231F] px-6 py-11 text-white shadow-xl shadow-stone-900/10 sm:px-12 sm:py-16 lg:px-16 lg:py-20">

                        <div
                            aria-hidden="true"
                            className="pointer-events-none absolute inset-0 -z-20 opacity-[0.07]"
                            style={{
                                backgroundImage:
                                    "radial-gradient(#ffffff 1px, transparent 1px)",
                                backgroundSize: "20px 20px",
                            }}
                        />

                        <div
                            aria-hidden="true"
                            className="pointer-events-none absolute -right-24 -top-32 -z-10 size-96 rounded-full bg-orange-400/15 blur-3xl"
                        />

                        <div
                            aria-hidden="true"
                            className="pointer-events-none absolute -bottom-32 -left-20 -z-10 size-80 rounded-full bg-emerald-400/10 blur-3xl"
                        />

                        <div className="relative max-w-2xl">
                            <div className="inline-flex items-center gap-2 rounded-full border border-orange-300/20 bg-orange-300/10 px-3 py-1.5 text-xs font-medium text-orange-200 sm:text-sm">
                                <MapPin size={14} className="shrink-0" />
                                <span lang="hi">नया शहर, नया ठिकाना।</span>
                            </div>

                            <h2 className="mt-5 text-3xl font-semibold leading-[1.15] tracking-tight sm:text-5xl">
                                A place to belong.
                                <span className="mt-1 block text-orange-300">
        A space to call your own.
    </span>
                            </h2>

                            <p className="mt-4 max-w-xl text-sm leading-7 text-white/75 sm:mt-5 sm:text-base">
                                Discover accommodation that fits your routine, roommates
                                who understand your lifestyle, and the details you deserve
                                to know before moving in.
                            </p>

                            <Link
                                href="/auth/login"
                                className="group/btn mt-8 flex min-h-12 w-full items-center justify-center rounded-xl bg-white px-6 text-sm font-semibold text-[#29231F] shadow-md transition-all duration-200 hover:-translate-y-0.5 hover:bg-orange-50 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-orange-300 active:scale-[0.98] sm:inline-flex sm:w-auto"
                            >
                                Get started with DilliDera
                            </Link>
                        </div>

                        <div
                            aria-hidden="true"
                            className="pointer-events-none absolute -bottom-5 -right-2 select-none text-[104px] font-bold leading-none tracking-tighter text-white/[0.04] sm:-bottom-8 sm:-right-4 sm:text-[150px] lg:-bottom-10 lg:-right-5 lg:text-[190px]"
                        >
                            डेरा
                        </div>
                    </div>
                </ScrollReveal>
            </div>
        </section>
    );
}