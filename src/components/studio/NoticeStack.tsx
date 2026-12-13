import { AlertTriangle, CheckCircle2, X } from 'lucide-react';
import { cn } from '../../lib/utils';

export type Notice = { id: number; type: 'success' | 'error'; message: string };

export function NoticeStack({ notices, onDismiss }: { notices: Notice[]; onDismiss: (id: number) => void }) {
  return (
    <div
      aria-live="polite"
      className="pointer-events-none fixed inset-x-4 bottom-4 z-50 flex flex-col items-center gap-2 sm:inset-x-auto sm:right-6 sm:items-end"
    >
      {notices.map((notice) => (
        <div
          key={notice.id}
          role={notice.type === 'error' ? 'alert' : 'status'}
          className={cn(
            'glass-panel pointer-events-auto flex w-full max-w-sm animate-in fade-in slide-in-from-bottom-4 items-start gap-3 rounded-xl p-3.5 duration-300',
            notice.type === 'error' ? 'border-destructive/40' : 'border-success/40',
          )}
        >
          {notice.type === 'error' ? (
            <AlertTriangle className="mt-0.5 size-4 shrink-0 text-destructive" aria-hidden="true" />
          ) : (
            <CheckCircle2 className="mt-0.5 size-4 shrink-0 text-success" aria-hidden="true" />
          )}
          <p className="flex-1 text-sm leading-relaxed">{notice.message}</p>
          <button
            type="button"
            onClick={() => onDismiss(notice.id)}
            aria-label="Dismiss notification"
            className="rounded-md p-0.5 text-muted-foreground transition-colors hover:text-foreground"
          >
            <X className="size-4" aria-hidden="true" />
          </button>
        </div>
      ))}
    </div>
  );
}
