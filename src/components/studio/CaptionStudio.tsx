import { useCallback, useEffect, useRef, useState } from 'react';
import { generateImageCaption } from '../../services/captionApi';
import { ApiDocs } from './ApiDocs';
import { CaptionCard } from './CaptionCard';
import { Hero } from './Hero';
import { Navbar } from './Navbar';
import { type Notice, NoticeStack } from './NoticeStack';
import { AuroraBackdrop, ParticleField } from './ParticleField';
import { UploadCard } from './UploadCard';

export function CaptionStudio() {
  const [file, setFile] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [caption, setCaption] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [isProcessing, setIsProcessing] = useState(false);
  const [notices, setNotices] = useState<Notice[]>([]);
  const abortRef = useRef<AbortController | null>(null);
  const noticeId = useRef(0);

  useEffect(() => {
    if (!file) {
      setPreviewUrl(null);
      return;
    }
    const url = URL.createObjectURL(file);
    setPreviewUrl(url);
    return () => URL.revokeObjectURL(url);
  }, [file]);

  useEffect(() => {
    return () => {
      abortRef.current?.abort();
    };
  }, []);

  const dismiss = useCallback((id: number) => {
    setNotices((n) => n.filter((x) => x.id !== id));
  }, []);

  const notify = useCallback(
    (type: Notice['type'], message: string) => {
      const id = ++noticeId.current;
      setNotices((n) => [...n.slice(-2), { id, type, message }]);
      window.setTimeout(() => dismiss(id), type === 'error' ? 6000 : 3500);
    },
    [dismiss],
  );

  const cancelPending = () => {
    abortRef.current?.abort();
    abortRef.current = null;
    setIsProcessing(false);
  };

  const handleSelect = (next: File) => {
    cancelPending();
    setFile(next);
    setCaption('');
    setError(null);
  };

  const handleReset = () => {
    cancelPending();
    setFile(null);
    setCaption('');
    setError(null);
  };

  const handleGenerate = async () => {
    if (!file || isProcessing) return;
    const controller = new AbortController();
    abortRef.current = controller;
    setIsProcessing(true);
    setError(null);

    try {
      const result = await generateImageCaption(file, { signal: controller.signal });
      setCaption(result);
      notify('success', 'Caption generated successfully.');
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') return;
      const message =
        err instanceof Error ? err.message : 'Something went wrong while generating the caption.';
      setError(message);
      notify('error', message);
    } finally {
      if (abortRef.current === controller) {
        abortRef.current = null;
        setIsProcessing(false);
      }
    }
  };

  return (
    <div className="relative isolate min-h-dvh">
      <AuroraBackdrop />
      <ParticleField />
      <Navbar onReset={handleReset} canReset={Boolean(file || caption || error)} />
      <main>
        <Hero />
        <div
          id="workspace"
          className="mx-auto grid max-w-6xl scroll-mt-28 animate-float-up gap-6 px-4 pb-16 lg:grid-cols-2"
          style={{ animationDelay: '240ms' }}
        >
          <UploadCard
            file={file}
            previewUrl={previewUrl}
            isProcessing={isProcessing}
            onSelect={handleSelect}
            onRemove={handleReset}
            onInvalid={(message) => notify('error', message)}
          />
          <CaptionCard
            caption={caption}
            error={error}
            hasImage={Boolean(file)}
            isProcessing={isProcessing}
            onGenerate={handleGenerate}
            onCopied={() => notify('success', 'Caption copied to clipboard.')}
            onCopyFailed={() => notify('error', 'Could not access the clipboard.')}
          />
        </div>
        <ApiDocs />
      </main>
      <footer className="border-t border-glass-border py-6 text-center text-sm text-muted-foreground">
        Caption Studio · Powered by Gemini
      </footer>
      <NoticeStack notices={notices} onDismiss={dismiss} />
    </div>
  );
}
