import test from 'node:test';
import assert from 'node:assert/strict';
import {
  buildCaptionFormData,
  buildCaptionsEndpoint,
  parseCaptionResponse,
  parseErrorMessage,
} from './captionParser';

test('buildCaptionsEndpoint defaults to /api/captions and strips trailing slashes', () => {
  assert.equal(buildCaptionsEndpoint(), '/api/captions');
  assert.equal(buildCaptionsEndpoint(''), '/api/captions');
  assert.equal(buildCaptionsEndpoint('http://localhost:8080/'), 'http://localhost:8080/api/captions');
  assert.equal(buildCaptionsEndpoint('https://api.example.com'), 'https://api.example.com/api/captions');
});

test('buildCaptionFormData attaches the image file under the image field', () => {
  const file = new File(['abc'], 'sample.jpg', { type: 'image/jpeg' });
  const formData = buildCaptionFormData(file);
  const attached = formData.get('image');
  assert.ok(attached instanceof File);
  assert.equal(attached.name, 'sample.jpg');
});

test('parseCaptionResponse supports common Spring Boot JSON shapes and plain text', () => {
  assert.equal(
    parseCaptionResponse({ caption: 'A lighthouse overlooking rough ocean waves.' }),
    'A lighthouse overlooking rough ocean waves.',
  );
  assert.equal(
    parseCaptionResponse({ data: { caption: 'Nested caption payload.' } }),
    'Nested caption payload.',
  );
  assert.equal(
    parseCaptionResponse({ text: 'Text field caption.' }),
    'Text field caption.',
  );
  assert.equal(parseCaptionResponse('  Plain text caption  '), 'Plain text caption');
});

test('parseCaptionResponse throws on empty or unrecognized payloads', () => {
  assert.throws(() => parseCaptionResponse({}), /valid caption/);
  assert.throws(() => parseCaptionResponse('   '), /valid caption/);
  assert.throws(() => parseCaptionResponse(null), /valid caption/);
});

test('parseErrorMessage extracts Spring Boot error details and falls back cleanly', () => {
  assert.equal(
    parseErrorMessage({ detail: 'File exceeds maximum multipart upload size.' }, 413),
    'File exceeds maximum multipart upload size.',
  );
  assert.equal(
    parseErrorMessage({ message: 'Model inference timed out.' }, 504),
    'Model inference timed out.',
  );
  assert.match(parseErrorMessage(null, 404), /\/api\/captions/);
  assert.match(parseErrorMessage('', 500), /internal error/i);
});
