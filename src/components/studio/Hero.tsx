import { Sparkles } from 'lucide-react';

export function Hero() {
  return (
    <section className="mx-auto flex max-w-3xl flex-col items-center gap-6 px-4 pb-12 pt-16 text-center sm:pt-24">
      <span className="inline-flex animate-float-up items-center gap-2 rounded-full border border-primary/30 bg-primary/10 px-3.5 py-1.5 text-xs font-medium text-foreground shadow-[0_0_24px_-8px_var(--glow-violet)]">
        <Sparkles className="size-3.5 text-accent" aria-hidden="true" />
        AI-powered by Gemini Vision
      </span>
      <h1
        className="animate-float-up text-balance text-5xl font-bold leading-[1.05] tracking-tight sm:text-6xl md:text-7xl"
        style={{ animationDelay: '80ms' }}
      >
        Transform Images into <span className="text-gradient">Stories</span>
      </h1>
      <p
        className="max-w-xl animate-float-up text-pretty text-base leading-relaxed text-muted-foreground sm:text-lg"
        style={{ animationDelay: '160ms' }}
      >
        Drop in any photo and our vision model reads the scene — subjects, mood, light and context — then writes a
        caption worth sharing.
      </p>
    </section>
  );
}
