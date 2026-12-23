import "../../styles/marketing-theme.css";

export default function MarketingLayout({
                                            children,
                                        }: Readonly<{ children: React.ReactNode }>) {
    return (
        <div className="marketing-theme min-h-dvh">
            {children}
        </div>
    );
}
