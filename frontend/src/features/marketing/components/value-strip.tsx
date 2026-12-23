const values = [
    { number: "01", label: "Transparent costs" },
    { number: "02", label: "Lifestyle fit" },
    { number: "03", label: "Metro access" },
    { number: "04", label: "Better decisions" },
];

export default function ValueStrip() {
    return (
        <section
            aria-label="What DilliDera focuses on"
            className="border-y border-border bg-card"
        >
            <div className="mx-auto grid max-w-7xl grid-cols-2 gap-px px-5 sm:px-8 md:grid-cols-4 lg:px-12">
                {values.map(({ number, label }) => (
                    <div
                        key={number}
                        className="flex items-center gap-3 py-5 sm:py-7"
                    >
            <span className="text-xs font-semibold text-brand">
              {number}
            </span>

                        <span className="text-xs font-semibold sm:text-sm">
              {label}
            </span>
                    </div>
                ))}
            </div>
        </section>
    );
}
