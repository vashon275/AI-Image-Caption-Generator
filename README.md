# Caption Studio — AI Image Caption Generator

An AI-powered Image Caption Generator combining a futuristic glassmorphic **React + Vite + TypeScript** frontend with a **Java 25 + Spring Boot 3.5** REST backend powered by the **Google Gemini API**.

## Features

- **Futuristic Studio UI:** Dark-first glassmorphism with light/dark theme toggle, animated aurora backdrop, floating particle canvas, scanning laser overlay while analyzing images, and toast notifications.
- **Image Upload & Validation:** Drag-and-drop or file picker supporting **JPG/JPEG, PNG, and WEBP** (up to **10 MB**), validated client-side and server-side (MIME type + magic-byte signature verification).
- **Live Preview & Actions:** Instant image preview, replace/remove image controls, **Generate** / **Regenerate** captions, live word and character counts, and one-click clipboard copy.
- **Secure Backend Gemini Integration:** `GEMINI_API_KEY` is read strictly on the server via environment variable or gitignored `backend/.env` and sent via the `x-goog-api-key` header — never exposed in frontend code.
- **Zero Global Maven Required:** Uses the included Maven Wrapper (`mvnw` / `mvnw.cmd`).

## Tech Stack

- **Frontend:** React 19, TypeScript, Vite 8, Tailwind CSS v4, `tw-animate-css`, `lucide-react`
- **Backend:** Java 25, Spring Boot 3.5.16, Spring Web (`RestClient`), Bean Validation, Maven Wrapper (`3.10.3`)
- **AI Model:** Google Gemini (`gemini-3.5-flash-lite` by default, configurable via `GEMINI_MODEL`)

## Project Structure

```text
caption-studio/
├── backend/                          # Java 25 + Spring Boot 3.5 REST API
│   ├── .env.example                  # Template for backend/.env (gitignored)
│   ├── .mvn/wrapper/                 # Maven Wrapper configuration
│   ├── mvnw / mvnw.cmd               # Maven Wrapper scripts
│   ├── pom.xml                       # Spring Boot 3.5.16 + Java 25 build config
│   ├── README.md                     # Detailed backend documentation
│   └── src/
│       ├── main/java/com/captionstudio/backend/
│       │   ├── config/               # CORS, RestClient, GeminiProperties, startup check
│       │   ├── controller/           # POST /api/captions & GET /api/health
│       │   ├── dto/                  # CaptionResponse & ErrorResponse
│       │   ├── exception/            # GlobalExceptionHandler & custom exceptions
│       │   └── service/              # ImageValidationService & GeminiCaptionService
│       ├── main/resources/
│       │   └── application.yml       # Server port, CORS, multipart limits, Gemini config
│       └── test/java/...             # JUnit 5 & MockMvc / MockRestServiceServer tests
├── public/                           # App icons
├── src/
│   ├── components/studio/            # Futuristic UI components (Navbar, Hero, UploadCard, CaptionCard, ApiDocs, etc.)
│   ├── lib/utils.ts                  # Tailwind class merging utility
│   ├── services/captionApi.ts        # Fetch client for POST /api/captions
│   ├── utils/                        # Validation, parser, clipboard, and theme utilities
│   ├── App.tsx
│   ├── index.css                     # Design tokens, glass utilities, and animations
│   └── main.tsx
├── .env.example                      # Template for frontend .env.local
├── index.html
├── package.json
└── vite.config.ts
```

## Prerequisites

- **Java JDK 25**
- **Node.js 20+** and **npm**
- **Google Gemini API Key**

## Getting Started

### 1. Configure & Start the Spring Boot Backend (`http://localhost:8080`)

```powershell
cd backend
Copy-Item .env.example .env
```

Edit `backend/.env` (gitignored) and add your Gemini API key:

```env
GEMINI_API_KEY=your-actual-gemini-api-key
```

*(Alternatively, set `$env:GEMINI_API_KEY = "your-actual-gemini-api-key"` in your PowerShell session.)*

Start the backend using the Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

*(On macOS/Linux, run `./mvnw spring-boot:run`.)*

### 2. Configure & Start the React Frontend (`http://localhost:3000`)

From the repository root:

```powershell
npm install --legacy-peer-deps
Copy-Item .env.example .env.local
```

Set `VITE_API_BASE_URL` in `.env.local` (gitignored):

```env
VITE_API_BASE_URL=http://localhost:8080
```

Start the Vite dev server:

```powershell
npm run dev
```

Open **http://localhost:3000** in your browser.

## API Contract

### `POST /api/captions`

- **Content-Type:** `multipart/form-data`
- **Form field:** `image` (`MultipartFile`, max 10 MB; supported formats: `JPG`, `PNG`, `WEBP`)

**Example:**

```bash
curl -X POST http://localhost:8080/api/captions \
  -F "image=@src/assets/images/sample_coastal_lighthouse_1797158638219.jpg"
```

**Response (`200 OK`):**

```json
{
  "caption": "Generated image description"
}
```

### `GET /api/health`

Returns `{"status":"UP"}` (`200 OK`).

## Running Tests & Checks

**Backend (from `backend/`):**

```powershell
.\mvnw.cmd test
```

**Frontend (from repository root):**

```powershell
npm run lint
npm run build
npx tsx --test src/utils/captionParser.test.ts src/utils/imageValidation.test.ts
```
