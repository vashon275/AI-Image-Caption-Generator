export const ACCEPTED_IMAGE_TYPES = [
  'image/jpeg',
  'image/png',
  'image/webp',
] as const;

export const ACCEPTED_IMAGE_EXTENSIONS = ['.jpg', '.jpeg', '.png', '.webp'] as const;

export const MAX_IMAGE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB

export interface FileLike {
  name: string;
  type: string;
  size: number;
}

export type ValidationResult =
  | { valid: true }
  | { valid: false; error: string };

export function validateImageFile(file: FileLike): ValidationResult {
  if (!file) {
    return { valid: false, error: 'Please select an image file.' };
  }

  const normalizedType = file.type.toLowerCase().trim();
  const normalizedName = file.name.toLowerCase().trim();

  const hasValidMime = ACCEPTED_IMAGE_TYPES.includes(
    normalizedType as (typeof ACCEPTED_IMAGE_TYPES)[number],
  );
  const hasValidExtension = ACCEPTED_IMAGE_EXTENSIONS.some((ext) =>
    normalizedName.endsWith(ext),
  );

  if (!hasValidMime && !(normalizedType === '' && hasValidExtension)) {
    return {
      valid: false,
      error: 'Unsupported file format. Please upload a JPG, PNG, or WEBP image.',
    };
  }

  if (file.size <= 0) {
    return {
      valid: false,
      error: 'The selected image file appears to be empty.',
    };
  }

  if (file.size > MAX_IMAGE_SIZE_BYTES) {
    return {
      valid: false,
      error: `Image is too large (${formatFileSize(file.size)}). Maximum allowed size is ${formatFileSize(MAX_IMAGE_SIZE_BYTES)}.`,
    };
  }

  return { valid: true };
}

export function formatFileSize(bytes: number): string {
  if (!Number.isFinite(bytes) || bytes < 0) {
    return '0 B';
  }
  if (bytes < 1024) {
    return `${Math.round(bytes)} B`;
  }
  const kb = bytes / 1024;
  if (kb < 1024) {
    return `${kb.toFixed(1)} KB`;
  }
  const mb = kb / 1024;
  return `${mb.toFixed(2).replace(/\.00$/, '')} MB`;
}

export function countCaptionStats(caption: string): {
  words: number;
  characters: number;
} {
  const trimmed = caption.trim();
  if (!trimmed) {
    return { words: 0, characters: 0 };
  }
  return {
    words: trimmed.split(/\s+/).length,
    characters: trimmed.length,
  };
}
