import test from 'node:test';
import assert from 'node:assert/strict';
import {
  MAX_IMAGE_SIZE_BYTES,
  countCaptionStats,
  formatFileSize,
  validateImageFile,
} from './imageValidation';

test('validateImageFile accepts supported image MIME types within size limit', () => {
  assert.deepEqual(
    validateImageFile({ name: 'photo.jpg', type: 'image/jpeg', size: 1024 * 500 }),
    { valid: true },
  );
  assert.deepEqual(
    validateImageFile({ name: 'graphic.png', type: 'image/png', size: 2048 }),
    { valid: true },
  );
  assert.deepEqual(
    validateImageFile({ name: 'scene.webp', type: 'image/webp', size: 4096 }),
    { valid: true },
  );
});

test('validateImageFile accepts blank MIME type when extension is valid', () => {
  assert.deepEqual(
    validateImageFile({ name: 'capture.jpeg', type: '', size: 1200 }),
    { valid: true },
  );
});

test('validateImageFile rejects unsupported file formats', () => {
  const result = validateImageFile({
    name: 'document.pdf',
    type: 'application/pdf',
    size: 2048,
  });
  assert.equal(result.valid, false);
  if (!result.valid) {
    assert.match(result.error, /Unsupported file format/);
  }
});

test('validateImageFile rejects empty and oversized files', () => {
  const empty = validateImageFile({ name: 'empty.png', type: 'image/png', size: 0 });
  assert.equal(empty.valid, false);

  const huge = validateImageFile({
    name: 'huge.png',
    type: 'image/png',
    size: MAX_IMAGE_SIZE_BYTES + 1,
  });
  assert.equal(huge.valid, false);
  if (!huge.valid) {
    assert.match(huge.error, /too large/i);
  }
});

test('formatFileSize formats bytes, kilobytes, and megabytes', () => {
  assert.equal(formatFileSize(512), '512 B');
  assert.equal(formatFileSize(1536), '1.5 KB');
  assert.equal(formatFileSize(2 * 1024 * 1024), '2 MB');
  assert.equal(formatFileSize(2.5 * 1024 * 1024), '2.50 MB');
});

test('countCaptionStats returns accurate word and character counts', () => {
  assert.deepEqual(countCaptionStats(''), { words: 0, characters: 0 });
  assert.deepEqual(countCaptionStats('  A white lighthouse on coastal cliffs.  '), {
    words: 6,
    characters: 37,
  });
});
