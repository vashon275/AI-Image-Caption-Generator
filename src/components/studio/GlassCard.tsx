import type { ReactNode } from 'react';
import { cn } from '../../lib/utils';

export function GlassCard({
  title,
  eyebrow,
  icon,
  actions,
  children,
  className,
  glow = false,
}: {
  title: string;
  eyebrow: string;
  icon: ReactNode;
  actions?: ReactNode;
  children: ReactNode;
  className?: string;
  glow?: boolean;
}) {
  return (
    <section
      aria-label={title}
      className={cn(
        'glass-panel relative flex flex-col gap-5 rounded-3xl p-5 transition-shadow duration-500 sm:p-6',
        glow && 'shadow-[0_0_60px_-20px_var(--glow-violet)]',
        className,
      )}
    >
      <header className="flex items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <span className="flex size-10 items-center justify-center rounded-xl border border-glass-border bg-foreground/5 text-accent">
            {icon}
          </span>
          <div className="flex flex-col">
            <span className="font-mono text-[11px] uppercase tracking-[0.18em] text-muted-foreground">
              {eyebrow}
            </span>
            <h2 className="text-lg font-semibold leading-tight">{title}</h2>
          </div>
        </div>
        {actions}
      </header>
      {children}
    </section>
  );
}
