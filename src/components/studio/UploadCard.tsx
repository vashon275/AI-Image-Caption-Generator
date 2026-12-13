import { FileImage, ImageUp, RefreshCw, Trash2, UploadCloud } from 'lucide-react';
import { useRef, useState } from 'react';
import { cn } from '../../lib/utils';
import { ACCEPTED_IMAGE_TYPES, formatFileSize, validateImageFile } from '../../utils/imageValidation';
import { GlassCard } from './GlassCard';

type UploadCardProps = {
  file: File | null;
  previewUrl: string | null;
  isProcessing: boolean;
  onSelect: (file: File) => void;
  onRemove: () => void;
  onInvalid: (message: string) => void;
};

export function UploadCard({
  file,
  previewUrl,
  isProcessing,
  onSelect,
  onRemove,
  onInvalid,
}: UploadCardProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const [isDragging, setIsDragging] = useState(false);

  const handleFiles = (files: FileList | null) => {
    const selected = files?.[0];
    if (!selected) return;

    const validation = validateImageFile(selected);
    if (!validation.valid) {
      onInvalid(validation.error);
      return;
    }

    onSelect(selected);
  };

  const openPicker = () => inputRef.current?.click();

  const fileFormatLabel = file
    ? (file.type ? file.type.replace('image/', '') : file.name.split('.').pop() ?? 'image').toUpperCase()
    : '';

  return (
    <GlassCard
      eyebrow="Step 01 · Input"
      title="Upload Image"
      icon={<ImageUp className="size-5" aria-hidden="true" />}
    >
      <input
        ref={inputRef}
        type="file"
        accept={ACCEPTED_IMAGE_TYPES.join(',')}
        className="sr-only"
        aria-label="Choose an image to caption"
        onChange={(e) => {
          handleFiles(e.target.files);
          e.target.value = '';
        }}
      />

      {file && previewUrl ? (
        <div className="flex flex-col gap-4">
          <div className="relative overflow-hidden rounded-2xl border border-glass-border bg-foreground/5">
            <img
              src={previewUrl}
              alt={`Preview of ${file.name}`}
              className="aspect-[4/3] w-full object-contain"
            />
            {isProcessing && (
              <div aria-hidden="true" className="pointer-events-none absolute inset-0 bg-primary/10">
                <div className="absolute inset-x-0 h-16 -translate-y-full animate-scan bg-gradient-to-b from-transparent to-accent/40">
                  <div className="absolute inset-x-0 bottom-0 h-px bg-accent shadow-[0_0_12px_2px_var(--glow-cyan)]" />
                </div>
              </div>
            )}
          </div>

          <div className="flex flex-col gap-3 rounded-2xl border border-glass-border bg-foreground/[0.03] p-3 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex min-w-0 items-center gap-3">
              <span className="flex size-9 shrink-0 items-center justify-center rounded-lg bg-primary/15 text-primary">
                <FileImage className="size-4" aria-hidden="true" />
              </span>
              <div className="min-w-0">
                <p className="truncate text-sm font-medium">{file.name}</p>
                <p className="font-mono text-xs text-muted-foreground">
                  {formatFileSize(file.size)} · {fileFormatLabel}
                </p>
              </div>
            </div>
            <div className="flex gap-2">
              <button
                type="button"
                onClick={openPicker}
                disabled={isProcessing}
                className="flex h-9 flex-1 items-center justify-center gap-2 rounded-lg border border-glass-border px-3 text-sm font-medium transition-all hover:border-accent/50 hover:shadow-[0_0_16px_-6px_var(--glow-cyan)] disabled:opacity-40 sm:flex-none"
              >
                <RefreshCw className="size-4" aria-hidden="true" />
                Replace
              </button>
              <button
                type="button"
                onClick={onRemove}
                disabled={isProcessing}
                className="flex h-9 flex-1 items-center justify-center gap-2 rounded-lg border border-glass-border px-3 text-sm font-medium text-destructive transition-all hover:border-destructive/50 hover:bg-destructive/10 disabled:opacity-40 sm:flex-none"
              >
                <Trash2 className="size-4" aria-hidden="true" />
                Remove
              </button>
            </div>
          </div>
        </div>
      ) : (
        <div
          role="button"
          tabIndex={0}
          aria-label="Upload an image: drag and drop or press Enter to browse"
          onClick={openPicker}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              openPicker();
            }
          }}
          onDragOver={(e) => {
            e.preventDefault();
            setIsDragging(true);
          }}
          onDragLeave={() => setIsDragging(false)}
          onDrop={(e) => {
            e.preventDefault();
            setIsDragging(false);
            handleFiles(e.dataTransfer.files);
          }}
          className={cn(
            'group relative flex min-h-80 cursor-pointer flex-col items-center justify-center gap-5 overflow-hidden rounded-2xl border-2 border-dashed p-8 text-center transition-all duration-300',
            isDragging
              ? 'scale-[1.01] border-accent bg-accent/10 shadow-[0_0_48px_-12px_var(--glow-cyan)]'
              : 'border-glass-border hover:border-primary/60 hover:bg-primary/5',
          )}
        >
          <div className="relative">
            <span
              aria-hidden="true"
              className="absolute inset-0 rounded-full bg-ai-gradient opacity-40 blur-xl transition-opacity group-hover:opacity-70"
            />
            <span
              className={cn(
                'relative flex size-16 items-center justify-center rounded-2xl border border-glass-border bg-background/60 transition-transform duration-500 group-hover:-translate-y-1',
                isDragging && '-translate-y-2',
              )}
            >
              <UploadCloud className="size-7 text-accent" aria-hidden="true" />
            </span>
          </div>
          <div className="flex flex-col gap-1.5">
            <p className="font-display text-lg font-semibold">
              {isDragging ? 'Release to upload' : 'Drag & drop your image'}
            </p>
            <p className="text-sm text-muted-foreground">or click to browse from your device (up to 10 MB)</p>
          </div>
          <span className="inline-flex h-10 items-center gap-2 rounded-xl bg-ai-gradient px-5 text-sm font-semibold text-primary-foreground shadow-[0_0_24px_-6px_var(--glow-violet)] transition-all group-hover:shadow-[0_0_32px_-4px_var(--glow-violet)]">
            <ImageUp className="size-4" aria-hidden="true" />
            Upload Image
          </span>
          <div className="flex gap-2" aria-label="Supported formats">
            {['JPG', 'PNG', 'WEBP'].map((fmt) => (
              <span
                key={fmt}
                className="rounded-md border border-glass-border px-2 py-0.5 font-mono text-[11px] tracking-wider text-muted-foreground"
              >
                {fmt}
              </span>
            ))}
          </div>
        </div>
      )}
    </GlassCard>
  );
}
