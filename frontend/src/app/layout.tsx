import type { Metadata } from "next";
import type { ReactNode } from "react";
import { Inter, Noto_Sans_Devanagari } from "next/font/google";
import "./globals.css";

const inter = Inter({
    variable: "--font-inter",
    subsets: ["latin"],
    display: "swap",
});

const devanagari = Noto_Sans_Devanagari({
    variable: "--font-devanagari",
    subsets: ["devanagari"],
    display: "swap",
});

export const metadata: Metadata = {
    title: {
        default: "DilliDera | Find Your Place, Find Your People",
        template: "%s | DilliDera",
    },
    description:
        "Discover shared accommodation and compatible roommates across Delhi NCR with transparent pricing and Metro-connected locations.",
};

export default function RootLayout({
                                       children,
                                   }: Readonly<{ children: ReactNode }>) {
    return (
        <html
            lang="en"
            className={`${inter.variable} ${devanagari.variable} h-full antialiased`}
        >
        <body className="min-h-full">{children}</body>
        </html>
    );
}
