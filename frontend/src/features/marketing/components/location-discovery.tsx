import Link from "next/link";
import { ArrowUpRight } from "lucide-react";
import ScrollReveal from "@/components/shared/scroll-reveal";

const locations = [
    {
        name: "South Delhi",
        slug: "south-delhi",
        areas: "Hauz Khas · Malviya Nagar · Saket",
        description: "For campus life, work and everything in between.",
        number: "01",
    },
    {
        name: "North Delhi",
        slug: "north-delhi",
        areas: "GTB Nagar · Mukherjee Nagar · Kamla Nagar",
        description: "Find a place closer to your everyday routine.",
        number: "02",
    },
    {
        name: "Noida",
        slug: "noida",
        areas: "Sector 15 · 62 · 137",
        description: "Stay connected to your college or workplace.",
        number: "03",
    },
    {
        name: "Gurugram",
        slug: "gurugram",
        areas: "Sector 14 · 29 · Cyber City",
        description: "Make your daily commute a little easier.",
        number: "04",
    },
];

export default function LocationDiscovery() {
    return (
        <section
            id="discover"
            className="scroll-mt-24 px-5 py-16 sm:px-8 lg:px-12 lg:py-24"
        >
            <div className="mx-auto max-w-7xl">
                <div className="max-w-xl">
                    <span className="text-xs font-bold uppercase tracking-[0.18em] text-brand">
                        Find your neighbourhood
                    </span>

                    <h2 className="mt-3 text-3xl font-semibold tracking-tight sm:text-4xl">
                        Delhi NCR, on your terms.
                    </h2>

                    <p className="mt-3 text-sm leading-7 text-muted-foreground">
                        From student neighbourhoods to work hubs, start with the place
                        that makes sense for your everyday life.
                    </p>
                </div>

                <div className="mt-8 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                    {locations.map((location, index) => (
                        <ScrollReveal
                            key={location.number}
                            delay={index * 0.08}
                            className="h-full"
                        >
                            <Link
                                href={`/explore?zone=${location.slug}`}
                                className="group block h-full rounded-2xl border border-border bg-card p-5 transition duration-200 hover:-translate-y-1 hover:border-brand/40 hover:shadow-lg hover:shadow-stone-900/5 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand active:scale-[0.98]"
                            >
                                <div className="flex items-center justify-between">
          <span className="text-xs font-semibold text-brand">
            {location.number}
          </span>

                                    <ArrowUpRight
                                        size={17}
                                        className="text-muted-foreground transition-transform duration-200 group-hover:-translate-y-0.5 group-hover:translate-x-0.5 group-hover:text-brand"
                                    />
                                </div>

                                <h3 className="mt-7 text-xl font-semibold">
                                    {location.name}
                                </h3>

                                <p className="mt-2 text-xs font-medium leading-5 text-brand-dark">
                                    {location.areas}
                                </p>

                                <p className="mt-3 text-xs leading-6 text-muted-foreground">
                                    {location.description}
                                </p>
                            </Link>
                        </ScrollReveal>
                    ))}
            </div>

        </div>
        </section>
    );
}