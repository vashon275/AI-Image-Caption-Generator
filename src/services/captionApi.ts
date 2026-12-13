import {
  buildCaptionFormData,
  buildCaptionsEndpoint,
  parseCaptionResponse,
  parseErrorMessage,
} from '../utils/captionParser';

export interface GenerateCaptionOptions {
  signal?: AbortSignal;
  baseUrl?: string;
}

export function getCaptionsEndpointUrl(baseUrl?: string): string {
  return buildCaptionsEndpoint(baseUrl ?? import.meta.env.VITE_API_BASE_URL);
}

export async function generateImageCaption(
  file: File,
  options: GenerateCaptionOptions = {},
): Promise<string> {
  const endpoint = buildCaptionsEndpoint(
    options.baseUrl ?? import.meta.env.VITE_API_BASE_URL,
  );
  const formData = buildCaptionFormData(file, 'image');

  let response: Response;
  try {
    response = await fetch(endpoint, {
      method: 'POST',
      body: formData,
      signal: options.signal,
    });
  } catch (err) {
    if (err instanceof DOMException && err.name === 'AbortError') {
      throw err;
    }
    throw new Error(
      `Unable to reach the caption API at POST ${endpoint}. Ensure the Spring Boot backend is running and reachable.`,
    );
  }

  const contentType = response.headers.get('content-type') ?? '';
  let payload: unknown = null;

  try {
    if (contentType.includes('application/json')) {
      payload = await response.json();
    } else {
      const text = await response.text();
      try {
        payload = text ? JSON.parse(text) : '';
      } catch {
        payload = text;
      }
    }
  } catch {
    payload = null;
  }

  if (!response.ok) {
    throw new Error(parseErrorMessage(payload, response.status, response.statusText));
  }

  return parseCaptionResponse(payload);
}
