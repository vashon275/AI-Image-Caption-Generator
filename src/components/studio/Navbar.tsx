import type { ReactNode } from 'react';
import { BookOpen, LayoutGrid, Moon, RotateCcw, Sparkles, Sun } from 'lucide-react';
import { useTheme } from '../../utils/theme';

export function Navbar({ onReset, canReset }: { onReset: () => void; canReset: boolean }) {
  const { isDark, toggleTheme } = useTheme();

  return (
    <header className="sticky top-0 z-40 px-4 pt-4">
      <nav
        aria-label="Main"
        className="glass-panel mx-auto flex max-w-6xl items-center justify-between gap-3 rounded-2xl px-3 py-2.5 sm:px-4"
      >
        <a href="#" className="group flex items-center gap-2.5 rounded-lg focus-visible:outline-2">
          <span className="relative flex size-9 items-center justify-center rounded-xl bg-ai-gradient shadow-[0_0_24px_-4px_var(--glow-violet)] transition-transform duration-300 group-hover:rotate-6 group-hover:scale-105">
            <Sparkles className="size-5 text-primary-foreground" aria-hidden="true" />
          </span>
          <span className="font-display text-lg font-semibold tracking-tight">
            Caption<span className="text-gradient">Studio</span>
          </span>
        </a>

        <div className="hidden items-center gap-1 md:flex">
          <NavLink href="#workspace" icon={<LayoutGrid className="size-4" aria-hidden="true" />} label="Workspace" />
          <NavLink href="#api" icon={<BookOpen className="size-4" aria-hidden="true" />} label="API Docs" />
        </div>

        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={toggleTheme}
            aria-label={isDark ? 'Switch to light theme' : 'Switch to dark theme'}
            className="flex size-9 items-center justify-center rounded-xl border border-glass-border text-muted-foreground transition-all hover:border-primary/50 hover:text-foreground hover:shadow-[0_0_16px_-4px_var(--glow-violet)]"
          >
            {isDark ? <Sun className="size-4" aria-hidden="true" /> : <Moon className="size-4" aria-hidden="true" />}
          </button>
          <button
            type="button"
            onClick={onReset}
            disabled={!canReset}
            className="flex h-9 items-center gap-2 rounded-xl border border-glass-border px-3 text-sm font-medium text-muted-foreground transition-all hover:border-accent/50 hover:text-foreground hover:shadow-[0_0_16px_-4px_var(--glow-cyan)] disabled:pointer-events-none disabled:opacity-40"
          >
            <RotateCcw className="size-4" aria-hidden="true" />
            <span className="hidden sm:inline">Reset</span>
          </button>
        </div>
      </nav>
    </header>
  );
}

function NavLink({ href, icon, label }: { href: string; icon: ReactNode; label: string }) {
  return (
    <a
      href={href}
      className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-muted-foreground transition-colors hover:bg-foreground/5 hover:text-foreground"
    >
      {icon}
      {label}
    </a>
  );
}
