import { Terminal } from 'lucide-react';
import { getCaptionsEndpointUrl } from '../../services/captionApi';

export function ApiDocs() {
  const endpointUrl = getCaptionsEndpointUrl();
  const curl = `curl -X POST ${endpointUrl} \\\n  -F "image=@photo.jpg"`;

  return (
    <section id="api" aria-labelledby="api-heading" className="mx-auto w-full max-w-6xl scroll-mt-28 px-4 pb-20">
      <div className="glass-panel grid gap-6 rounded-3xl p-6 md:grid-cols-[1fr_1.3fr] md:p-8">
        <div className="flex flex-col gap-3">
          <span className="font-mono text-[11px] uppercase tracking-[0.18em] text-muted-foreground">Developers</span>
          <h2 id="api-heading" className="text-2xl font-semibold">
            API Documentation
          </h2>
          <p className="leading-relaxed text-muted-foreground">
            The studio talks to the Spring Boot caption service. Send a single image as{' '}
            <code className="rounded bg-foreground/10 px-1.5 py-0.5 font-mono text-sm text-foreground">
              multipart/form-data
            </code>{' '}
            in the{' '}
            <code className="rounded bg-foreground/10 px-1.5 py-0.5 font-mono text-sm text-foreground">image</code> field
            and receive a Gemini-generated caption.
          </p>
          <dl className="mt-2 grid grid-cols-[auto_1fr] gap-x-4 gap-y-2 text-sm">
            <dt className="text-muted-foreground">Method</dt>
            <dd>
              <span className="rounded-md bg-success/15 px-2 py-0.5 font-mono text-xs font-semibold text-success">
                POST
              </span>
            </dd>
            <dt className="text-muted-foreground">Endpoint</dt>
            <dd className="break-all font-mono text-xs">{endpointUrl}</dd>
            <dt className="text-muted-foreground">Formats</dt>
            <dd className="font-mono text-xs">image/jpeg · image/png · image/webp</dd>
          </dl>
        </div>
        <div className="flex flex-col overflow-hidden rounded-2xl border border-glass-border bg-background/70">
          <div className="flex items-center gap-2 border-b border-glass-border px-4 py-2.5">
            <Terminal className="size-4 text-accent" aria-hidden="true" />
            <span className="font-mono text-xs text-muted-foreground">request.sh</span>
          </div>
          <pre className="overflow-x-auto p-4 font-mono text-sm leading-relaxed">
            <code>{curl}</code>
          </pre>
        </div>
      </div>
    </section>
  );
}
