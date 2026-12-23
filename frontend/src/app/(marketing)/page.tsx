import MarketingHeader from "@/components/layout/marketing-header";
import MarketingFooter from "@/components/layout/marketing-footer";
import HeroSection from "@/features/marketing/components/hero-section";
import ValueStrip from "@/features/marketing/components/value-strip";
import LocationDiscovery from "@/features/marketing/components/location-discovery";
import BenefitsSection from "@/features/marketing/components/benefits-section";
import HowItWorks from "@/features/marketing/components/how-it-works";
import VisitCTA from "@/features/marketing/components/visit-cta";

export default function LandingPage() {
  return (
      <main className="min-h-dvh overflow-hidden bg-background text-foreground">
        <MarketingHeader />

        <HeroSection />

        <ValueStrip />

        <LocationDiscovery />

        <BenefitsSection />

        <HowItWorks />

        <VisitCTA />

        <MarketingFooter />
      </main>
  );
}