export function buildCaptionsEndpoint(baseUrl?: string): string {
  const cleaned = (baseUrl ?? '').trim().replace(/\/+$/, '');
  return cleaned ? `${cleaned}/api/captions` : '/api/captions';
}

export function buildCaptionFormData(file: File, fieldName = 'image'): FormData {
  const formData = new FormData();
  formData.append(fieldName, file);
  return formData;
}

const CAPTION_KEYS = [
  'caption',
  'generatedCaption',
  'text',
  'description',
  'result',
  'output',
] as const;

function readStringField(obj: Record<string, unknown>, keys: readonly string[]): string | null {
  for (const key of keys) {
    const val = obj[key];
    if (typeof val === 'string' && val.trim().length > 0) {
      return val.trim();
    }
  }
  return null;
}

export function parseCaptionResponse(payload: unknown): string {
  if (typeof payload === 'string') {
    const trimmed = payload.trim();
    if (trimmed.length > 0) {
      return trimmed;
    }
  }

  if (payload && typeof payload === 'object' && !Array.isArray(payload)) {
    const record = payload as Record<string, unknown>;
    const direct = readStringField(record, CAPTION_KEYS);
    if (direct) {
      return direct;
    }

    if (record.data && typeof record.data === 'object' && !Array.isArray(record.data)) {
      const nested = readStringField(record.data as Record<string, unknown>, CAPTION_KEYS);
      if (nested) {
        return nested;
      }
    }
  }

  throw new Error('The server response did not contain a valid caption.');
}

export function parseErrorMessage(
  payload: unknown,
  status: number,
  statusText = '',
): string {
  if (typeof payload === 'string' && payload.trim().length > 0) {
    return payload.trim();
  }

  if (payload && typeof payload === 'object' && !Array.isArray(payload)) {
    const record = payload as Record<string, unknown>;
    const message = readStringField(record, ['detail', 'message', 'error', 'title']);
    if (message) {
      return message;
    }
  }

  if (status === 400) {
    return 'The uploaded image could not be processed. Please check the file and try again.';
  }
  if (status === 413) {
    return 'The uploaded image exceeds the server size limit.';
  }
  if (status === 415) {
    return 'Unsupported image media type. Please try a PNG, JPG, or WEBP file.';
  }
  if (status === 404) {
    return 'Caption endpoint (/api/captions) was not found. Make sure your Spring Boot API is running.';
  }
  if (status >= 500) {
    return 'The caption service encountered an internal error. Please try again in a moment.';
  }

  return statusText
    ? `Request failed (${status} ${statusText}).`
    : `Request failed with status ${status}.`;
}
