import { AlertTriangle, Check, Copy, Quote, RefreshCw, Sparkles, Wand2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import { cn } from '../../lib/utils';
import { copyTextToClipboard } from '../../utils/clipboard';
import { countCaptionStats } from '../../utils/imageValidation';
import { GlassCard } from './GlassCard';

type CaptionCardProps = {
  caption: string;
  error: string | null;
  hasImage: boolean;
  isProcessing: boolean;
  onGenerate: () => void;
  onCopied: () => void;
  onCopyFailed: () => void;
};

export function CaptionCard({
  caption,
  error,
  hasImage,
  isProcessing,
  onGenerate,
  onCopied,
  onCopyFailed,
}: CaptionCardProps) {
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    setCopied(false);
  }, [caption]);

  const stats = countCaptionStats(caption);

  const copy = async () => {
    const success = await copyTextToClipboard(caption);
    if (success) {
      setCopied(true);
      onCopied();
      window.setTimeout(() => setCopied(false), 1800);
    } else {
      onCopyFailed();
    }
  };

  return (
    <GlassCard
      eyebrow="Step 02 · Output"
      title="Generated Caption"
      icon={<Wand2 className="size-5" aria-hidden="true" />}
      glow={isProcessing || Boolean(caption)}
    >
      <div
        aria-live="polite"
        aria-busy={isProcessing}
        className={cn(
          'relative flex min-h-64 flex-1 flex-col rounded-2xl border bg-foreground/[0.03] p-5',
          error && !isProcessing ? 'border-destructive/40' : 'border-glass-border',
        )}
      >
        {isProcessing ? (
          <ProcessingState />
        ) : error ? (
          <div role="alert" className="flex flex-1 flex-col items-center justify-center gap-3 text-center">
            <span className="flex size-11 items-center justify-center rounded-xl border border-destructive/30 bg-destructive/10 text-destructive">
              <AlertTriangle className="size-5" aria-hidden="true" />
            </span>
            <div className="flex max-w-sm flex-col gap-1">
              <p className="font-display text-base font-semibold">Could not generate caption</p>
              <p className="text-sm leading-relaxed text-muted-foreground">{error}</p>
            </div>
          </div>
        ) : caption ? (
          <div className="flex animate-float-up flex-col gap-3">
            <Quote className="size-6 text-primary/60" aria-hidden="true" />
            <p className="text-pretty font-display text-xl font-medium leading-relaxed sm:text-2xl">{caption}</p>
          </div>
        ) : (
          <div className="flex flex-1 flex-col items-center justify-center gap-3 text-center">
            <Sparkles className="size-8 text-muted-foreground/50" aria-hidden="true" />
            <p className="max-w-xs text-sm leading-relaxed text-muted-foreground">
              {hasImage
                ? 'Your image is ready. Generate a caption to see the AI at work.'
                : 'Upload an image to begin. Your AI caption will appear here.'}
            </p>
          </div>
        )}
      </div>

      <dl className="grid grid-cols-2 gap-3">
        <Stat label="Words" value={stats.words} />
        <Stat label="Characters" value={stats.characters} />
      </dl>

      <div className="flex flex-col gap-3">
        {caption && !isProcessing ? (
          <div className="grid grid-cols-2 gap-3">
            <button
              type="button"
              onClick={copy}
              className="flex h-12 items-center justify-center gap-2 rounded-xl border border-glass-border text-sm font-semibold transition-all hover:-translate-y-0.5 hover:border-accent/60 hover:shadow-[0_0_24px_-8px_var(--glow-cyan)]"
            >
              {copied ? (
                <Check className="size-4 text-success" aria-hidden="true" />
              ) : (
                <Copy className="size-4" aria-hidden="true" />
              )}
              {copied ? 'Copied' : 'Copy Caption'}
            </button>
            <button
              type="button"
              onClick={onGenerate}
              className="flex h-12 items-center justify-center gap-2 rounded-xl border border-glass-border text-sm font-semibold transition-all hover:-translate-y-0.5 hover:border-primary/60 hover:shadow-[0_0_24px_-8px_var(--glow-violet)]"
            >
              <RefreshCw className="size-4" aria-hidden="true" />
              Regenerate
            </button>
          </div>
        ) : (
          <GenerateButton
            disabled={!hasImage || isProcessing}
            loading={isProcessing}
            label={error ? 'Try Again' : 'Generate Caption'}
            onClick={onGenerate}
          />
        )}
      </div>
    </GlassCard>
  );
}

function GenerateButton({
  disabled,
  loading,
  label,
  onClick,
}: {
  disabled: boolean;
  loading: boolean;
  label: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={disabled}
      className={cn(
        'group relative flex h-14 items-center justify-center gap-2.5 overflow-hidden rounded-xl bg-ai-gradient text-base font-semibold text-primary-foreground transition-all duration-300',
        'shadow-[0_0_32px_-8px_var(--glow-violet)] hover:-translate-y-0.5 hover:shadow-[0_0_48px_-6px_var(--glow-violet)]',
        'disabled:cursor-not-allowed disabled:opacity-40 disabled:hover:translate-y-0 disabled:hover:shadow-none',
      )}
    >
      <span
        aria-hidden="true"
        className="absolute inset-0 animate-shimmer bg-[linear-gradient(110deg,transparent_30%,oklch(1_0_0/0.35)_50%,transparent_70%)] bg-[length:200%_100%] opacity-0 transition-opacity group-hover:opacity-100 group-disabled:opacity-0"
      />
      {loading ? (
        <span
          className="size-4 animate-spin rounded-full border-2 border-primary-foreground/40 border-t-primary-foreground"
          aria-hidden="true"
        />
      ) : (
        <Sparkles className="size-5" aria-hidden="true" />
      )}
      <span className="relative">{loading ? 'Generating…' : label}</span>
    </button>
  );
}

function ProcessingState() {
  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-6">
      <div className="relative flex size-20 items-center justify-center" aria-hidden="true">
        <span className="absolute inset-0 animate-spin rounded-full border-2 border-transparent border-t-glow-violet border-r-glow-cyan [animation-duration:1.4s]" />
        <span className="absolute inset-2 animate-spin rounded-full border-2 border-transparent border-b-glow-blue [animation-direction:reverse] [animation-duration:2s]" />
        <span className="absolute inset-5 animate-pulse rounded-full bg-ai-gradient blur-md" />
        <Sparkles className="relative size-6 text-primary-foreground" />
      </div>
      <div className="flex flex-col items-center gap-2">
        <p className="font-display font-semibold">Analyzing your image</p>
        <p className="text-sm text-muted-foreground">Gemini is reading the scene and composing a caption…</p>
      </div>
      <div className="flex w-full max-w-xs flex-col gap-2" aria-hidden="true">
        {[100, 85, 60].map((w, i) => (
          <span
            key={w}
            className="h-2.5 animate-shimmer rounded-full bg-[linear-gradient(90deg,var(--muted),color-mix(in_oklch,var(--glow-violet)_40%,var(--muted)),var(--muted))] bg-[length:200%_100%]"
            style={{ width: `${w}%`, animationDelay: `${i * 150}ms` }}
          />
        ))}
      </div>
      <span className="sr-only">Generating caption, please wait.</span>
    </div>
  );
}

function Stat({ label, value }: { label: string; value: number }) {
  return (
    <div className="flex items-center justify-between rounded-xl border border-glass-border bg-foreground/[0.03] px-4 py-3">
      <dt className="font-mono text-[11px] uppercase tracking-[0.18em] text-muted-foreground">{label}</dt>
      <dd className="font-display text-lg font-semibold tabular-nums">{value}</dd>
    </div>
  );
}
