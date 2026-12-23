"use client";

import { useEffect, useId, useState } from "react";
import {
    motion,
    AnimatePresence,
    useAnimation,
    useReducedMotion,
} from "motion/react";

type Direction = "ltr" | "rtl";

interface StationInfo {
    network: string;
    name: string;
    line: string;
    direction: Direction;
    destination: string;
    ticker: string;
    lineColors: readonly [string, string];
    roofColor: string;
    badgeText: string;
}

const STATIONS: StationInfo[] = [
    {
        network: "DELHI METRO",
        name: "GTB NAGAR",
        line: "YELLOW LINE",
        direction: "ltr",
        destination: "SAMAYPUR BADLI",
        ticker: "NORTH CAMPUS ZONE • ZERO CURFEW",
        lineColors: ["#F4C430", "#F4C430"],
        roofColor: "#713F12",
        badgeText: "text-yellow-300",
    },
    {
        network: "DELHI METRO",
        name: "HAUZ KHAS",
        line: "YELLOW · MAGENTA",
        direction: "rtl",
        destination: "BOTANICAL GARDEN",
        ticker: "SUB-METER ELECTRICITY • SCHEDULED OWNER VISITS",
        lineColors: ["#F4C430", "#C026D3"],
        roofColor: "#701A75",
        badgeText: "text-fuchsia-300",
    },
    {
        network: "NMRC AQUA",
        name: "KNOWLEDGE PARK II",
        line: "AQUA LINE",
        direction: "ltr",
        destination: "DEPOT STATION",
        ticker: "ZERO CURFEW • PROPERTY MAINTENANCE TRANSPARENCY",
        lineColors: ["#06B6D4", "#06B6D4"],
        roofColor: "#164E63",
        badgeText: "text-cyan-300",
    },
    {
        network: "RAPID METRO",
        name: "CYBER CITY",
        line: "GURUGRAM LOOP",
        direction: "rtl",
        destination: "SECTOR 55-56",
        ticker: "ZERO BROKERAGE • TRANSPARENT UTILITY SPLIT",
        lineColors: ["#0284C7", "#0284C7"],
        roofColor: "#0C4A6E",
        badgeText: "text-sky-300",
    },
    {
        network: "DELHI METRO",
        name: "NOIDA SEC-62",
        line: "BLUE LINE",
        direction: "ltr",
        destination: "DWARKA SECTOR 21",
        ticker: "NOIDA IT HUB • VERIFIED STUDENT & PROFESSIONAL PROFILES",
        lineColors: ["#2563EB", "#2563EB"],
        roofColor: "#1E3A8A",
        badgeText: "text-blue-300",
    },
];

const COACH_BODY_PATH = `
    M52 38
    H465
    Q490 38 510 52
    L558 91
    Q575 105 558 119
    L510 158
    Q490 172 465 172
    H52
    Q35 172 35 155
    V55
    Q35 38 52 38
    Z
`;

const wait = (ms: number, signal: { cancelled: boolean }) =>
    new Promise<void>((resolve) => {
        const timer = setTimeout(resolve, ms);

        if (signal.cancelled) {
            clearTimeout(timer);
            resolve();
        }
    });

export default function MetroTrainAnimation() {
    const [cycleIndex, setCycleIndex] = useState(0);

    const prefersReducedMotion = useReducedMotion();
    const rawId = useId();
    const cleanId = rawId.replace(/:/g, "");
    const gradientId = `metro-line-${cleanId}`;
    const bodyClipId = `coach-clip-${cleanId}`;

    const trainControls = useAnimation();
    const leftDoorControls = useAnimation();
    const rightDoorControls = useAnimation();

    const current = STATIONS[cycleIndex % STATIONS.length];
    const isReverse = current.direction === "rtl";

    useEffect(() => {
        const signal = { cancelled: false };

        const closeDoors = () => {
            leftDoorControls.set({ x: 264 });
            rightDoorControls.set({ x: 301 });
        };

        if (prefersReducedMotion) {
            trainControls.set({ x: 0 });
            leftDoorControls.set({ x: 232 });
            rightDoorControls.set({ x: 333 });

            return () => {
                signal.cancelled = true;
            };
        }

        async function runSequence() {
            let index = 0;

            while (!signal.cancelled) {
                const station = STATIONS[index % STATIONS.length];
                const reverse = station.direction === "rtl";

                const startX = reverse ? 620 : -620;
                const exitX = reverse ? -620 : 620;

                trainControls.set({ x: startX });
                closeDoors();

                setCycleIndex(index);

                await wait(350, signal);
                if (signal.cancelled) break;

                await trainControls.start({
                    x: 0,
                    transition: {
                        duration: 1.8,
                        ease: [0.22, 1, 0.36, 1],
                    },
                });

                if (signal.cancelled) break;

                await wait(300, signal);
                if (signal.cancelled) break;

                await Promise.all([
                    leftDoorControls.start({
                        x: 232,
                        transition: {
                            duration: 0.65,
                            ease: "easeInOut",
                        },
                    }),
                    rightDoorControls.start({
                        x: 333,
                        transition: {
                            duration: 0.65,
                            ease: "easeInOut",
                        },
                    }),
                ]);

                if (signal.cancelled) break;

                await wait(3400, signal);
                if (signal.cancelled) break;

                await Promise.all([
                    leftDoorControls.start({
                        x: 264,
                        transition: {
                            duration: 0.65,
                            ease: "easeInOut",
                        },
                    }),
                    rightDoorControls.start({
                        x: 301,
                        transition: {
                            duration: 0.65,
                            ease: "easeInOut",
                        },
                    }),
                ]);

                if (signal.cancelled) break;

                await wait(250, signal);
                if (signal.cancelled) break;

                await trainControls.start({
                    x: exitX,
                    transition: {
                        duration: 1.6,
                        ease: [0.55, 0, 1, 0.45],
                    },
                });

                if (signal.cancelled) break;

                await wait(500, signal);

                index += 1;
            }
        }

        void runSequence();

        return () => {
            signal.cancelled = true;
            trainControls.stop();
            leftDoorControls.stop();
            rightDoorControls.stop();
        };
    }, [
        prefersReducedMotion,
        trainControls,
        leftDoorControls,
        rightDoorControls,
    ]);

    return (
        <div className="relative w-full overflow-hidden rounded-[20px] border border-border bg-[#EAE4DA] select-none">
            <div className="absolute inset-0 bg-gradient-to-b from-[#E2DBD0] via-[#D5CEC2] to-[#C2B9AC]" />

            <div className="relative z-20 flex items-start justify-between gap-2 px-4 pt-4">
                <div className="flex flex-col gap-1.5">
                    <span className="inline-flex items-center gap-1.5 rounded-full bg-white/85 px-2.5 py-1 text-[10px] font-bold tracking-wider text-stone-800 backdrop-blur-xs">
                        <span
                            className="size-2 rounded-full"
                            style={{
                                background: `linear-gradient(90deg, ${current.lineColors[0]} 50%, ${current.lineColors[1]} 50%)`,
                            }}
                        />
                        {current.network} · {current.line}
                    </span>

                    <span className="inline-flex w-fit items-center rounded bg-stone-800/10 px-2 py-0.5 font-mono text-[9px] font-bold tracking-widest text-stone-700">
                        DEMO
                    </span>
                </div>

                <div className="rounded-lg border border-stone-800/40 bg-[#141A17] px-3 py-1.5 text-right shadow-inner">
                    <AnimatePresence mode="wait">
                        <motion.div
                            key={current.name}
                            initial={
                                prefersReducedMotion
                                    ? false
                                    : { opacity: 0, y: 4 }
                            }
                            animate={{ opacity: 1, y: 0 }}
                            exit={
                                prefersReducedMotion
                                    ? undefined
                                    : { opacity: 0, y: -4 }
                            }
                            transition={{ duration: 0.25 }}
                        >
                            <p
                                className={`font-mono text-[11px] font-bold tracking-widest ${current.badgeText}`}
                            >
                                {current.name}
                            </p>

                            <p className="mt-0.5 text-[9px] font-medium tracking-wide text-stone-300/85">
                                NEXT: {current.destination}
                            </p>
                        </motion.div>
                    </AnimatePresence>
                </div>
            </div>

            <div
                className="absolute bottom-12 left-0 right-0 h-2"
                style={{
                    background: `linear-gradient(90deg, ${current.lineColors[0]} 50%, ${current.lineColors[1]} 50%)`,
                }}
            />

            <div className="absolute bottom-0 left-0 right-0 h-12 bg-[#232725]" />

            <motion.div
                className="relative z-10 mt-3 w-full"
                initial={{ x: -620 }}
                animate={trainControls}
            >
                <motion.svg
                    viewBox="0 0 600 220"
                    className="block w-full drop-shadow-md"
                    style={{
                        scaleX: isReverse ? -1 : 1,
                    }}
                    aria-hidden="true"
                >
                    <defs>
                        <linearGradient
                            id={gradientId}
                            x1="0%"
                            y1="0%"
                            x2="100%"
                            y2="0%"
                        >
                            <stop offset="0%" stopColor={current.lineColors[0]} />
                            <stop offset="50%" stopColor={current.lineColors[0]} />
                            <stop offset="50%" stopColor={current.lineColors[1]} />
                            <stop offset="100%" stopColor={current.lineColors[1]} />
                        </linearGradient>

                        <clipPath id={bodyClipId}>
                            <path d={COACH_BODY_PATH} />
                        </clipPath>
                    </defs>

                    <path
                        d="M75 168 H500 L520 180 H75 Z"
                        fill="#2A2A2A"
                    />

                    <circle cx="135" cy="178" r="12" fill="#1F1F1F" stroke="#525252" strokeWidth="2" />
                    <circle cx="465" cy="178" r="12" fill="#1F1F1F" stroke="#525252" strokeWidth="2" />

                    <path d={COACH_BODY_PATH} fill="#F9F7F2" />

                    <g clipPath={`url(#${bodyClipId})`}>
                        <rect
                            x="35"
                            y="38"
                            width="540"
                            height="24"
                            fill={current.roofColor}
                        />
                        <rect
                            x="35"
                            y="140"
                            width="540"
                            height="7"
                            fill={`url(#${gradientId})`}
                        />
                    </g>

                    <path
                        d={COACH_BODY_PATH}
                        fill="none"
                        stroke="#B5ACA0"
                        strokeWidth="2.5"
                    />

                    <path
                        d="M510 75 L546 103 Q553 108 546 114 L510 143 Z"
                        fill="#2C3E46"
                        stroke="#52636A"
                        strokeWidth="2"
                    />

                    <rect x="62" y="68" width="76" height="44" rx="7" fill="#2C3E46" />
                    <rect x="152" y="68" width="76" height="44" rx="7" fill="#2C3E46" />
                    <rect x="372" y="68" width="76" height="44" rx="7" fill="#2C3E46" />

                    <rect
                        x="262"
                        y="62"
                        width="76"
                        height="106"
                        rx="5"
                        fill="#222B28"
                    />
                    <line
                        x1="300"
                        y1="64"
                        x2="300"
                        y2="166"
                        stroke="#64748B"
                        strokeWidth="2.5"
                    />

                    <motion.rect
                        initial={{ x: 264 }}
                        animate={leftDoorControls}
                        y="64"
                        width="35"
                        height="102"
                        rx="2"
                        fill="#EAE4DA"
                        stroke="#9C958A"
                        strokeWidth="1.5"
                    />

                    <motion.rect
                        initial={{ x: 301 }}
                        animate={rightDoorControls}
                        y="64"
                        width="35"
                        height="102"
                        rx="2"
                        fill="#EAE4DA"
                        stroke="#9C958A"
                        strokeWidth="1.5"
                    />

                    <circle cx="552" cy="132" r="3" fill="#FDE68A" />
                    <circle cx="552" cy="91" r="3" fill="#FDE68A" />
                </motion.svg>
            </motion.div>

            <div className="relative z-20 flex h-12 items-center justify-center px-4 text-center">
                <AnimatePresence mode="wait">
                    <motion.p
                        key={current.ticker}
                        initial={
                            prefersReducedMotion
                                ? false
                                : { opacity: 0, y: 6 }
                        }
                        animate={{ opacity: 1, y: 0 }}
                        exit={
                            prefersReducedMotion
                                ? undefined
                                : { opacity: 0, y: -6 }
                        }
                        transition={{ duration: 0.3 }}
                        className="inline-flex items-center gap-2 font-mono text-[10.5px] font-semibold tracking-wide text-amber-200/95"
                    >
                        <span className="size-1.5 shrink-0 rounded-full bg-emerald-400" />
                        {current.ticker}
                    </motion.p>
                </AnimatePresence>
            </div>
        </div>
    );
}