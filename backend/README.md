# AI Image Caption Generator — Spring Boot Backend

Java 25 + Spring Boot 3.5.x REST backend for the AI Image Caption Generator frontend. It accepts uploaded images via `POST /api/captions` and generates captions using the Google Gemini API.

## Prerequisites

- **Java JDK 25** installed and configured on `PATH` (or via `JAVA_HOME`)
- **Google Gemini API Key** (`GEMINI_API_KEY`)
- **No global Maven installation required** — this project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Configuration

The backend loads `GEMINI_API_KEY` automatically on startup from either:
1. An OS/shell environment variable named `GEMINI_API_KEY` (highest priority), or
2. A local gitignored `.env` / `.env.local` file (checked in `backend/.env`, `backend/.env.local`, and the repository root).

### Option A: Local `backend/.env` File (Recommended for Local Development)

1. Copy `backend/.env.example` to `backend/.env` (`.env*` is gitignored):
   ```powershell
   Copy-Item .env.example .env
   ```
2. Edit `backend/.env` and set your key:
   ```env
   GEMINI_API_KEY=your-actual-gemini-api-key
   ```

### Option B: Environment Variable

| Environment Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `GEMINI_API_KEY` | Yes | *(empty)* | Google Gemini API key (sent via `x-goog-api-key` header) |
| `GEMINI_MODEL` | No | `gemini-3.5-flash-lite` | Gemini model ID used for image captioning |
| `PORT` | No | `8080` | HTTP server port |
| `GEMINI_TIMEOUT_SECONDS` | No | `45` | Read timeout for Gemini API requests |

## Running & Restarting the Backend

Navigate to the `backend` directory first:

```bash
cd backend
```

If the backend is already running, stop it first with `Ctrl+C` in its terminal, then start it again so it reloads `GEMINI_API_KEY`. On startup, look for the log line `Gemini API key loaded for model 'gemini-3.5-flash-lite'.`

### Windows PowerShell

```powershell
# If using backend/.env:
.\mvnw.cmd spring-boot:run

# Or using an environment variable in the current PowerShell session:
$env:GEMINI_API_KEY = "your-gemini-api-key"
.\mvnw.cmd spring-boot:run
```

### Windows Command Prompt (`cmd.exe`)

```cmd
set GEMINI_API_KEY=your-gemini-api-key
mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
export GEMINI_API_KEY="your-gemini-api-key"
./mvnw spring-boot:run
```

The backend listens on `http://localhost:8080` by default and enables CORS for `http://localhost:3000` and `http://127.0.0.1:3000`.

## Connecting the Existing React Frontend

The React frontend in the repository root runs on `http://localhost:3000` (`npm run dev`).

To point the frontend at this Spring Boot backend, create a `.env.local` file in the repository root (without modifying source files):

```env
VITE_API_BASE_URL=http://localhost:8080
```

Then start the frontend from the repository root:

```bash
npm run dev
```

## Running Tests

```powershell
cd backend
.\mvnw.cmd test
```

## API Reference

### `POST /api/captions`

Generates a caption for an uploaded image.

- **Content-Type:** `multipart/form-data`
- **Form field:** `image` (`MultipartFile`, max 10 MB; supported formats: JPG/JPEG, PNG, WEBP)

**Example (`curl`):**

```bash
curl -X POST http://localhost:8080/api/captions \
  -F "image=@../src/assets/images/sample_coastal_lighthouse_1797158638219.jpg"
```

**Success Response (`200 OK`):**

```json
{
  "caption": "A white coastal lighthouse stands on rugged cliffs overlooking crashing ocean waves under a warm sunset sky."
}
```

**Error Responses:**

| Status | Cause |
| --- | --- |
| `400 Bad Request` | Missing `image` field, empty file, or invalid multipart request |
| `413 Payload Too Large` | Image exceeds the 10 MB limit |
| `415 Unsupported Media Type` | File is not a valid JPG, PNG, or WEBP image |
| `422 Unprocessable Entity` | Gemini blocked caption generation for safety/content policy reasons |
| `429 Too Many Requests` | Gemini API quota or rate limit exceeded |
| `502 Bad Gateway` | Upstream Gemini API error or rejected credentials |
| `503 Service Unavailable` | `GEMINI_API_KEY` is not set |
| `504 Gateway Timeout` | Timed out waiting for Gemini API response |

### `GET /api/health`

Returns `{"status":"UP"}` (`200 OK`) for quick health checks.
