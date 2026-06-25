# Trading Signal Tracker Build Log

## Current State
- Status: Complete
- Started from an empty workspace.
- PDF requirements extracted to `PDF_REQUIREMENTS.txt`.

## Completed
- Read the assignment PDF and identified required backend, frontend, validation, status, ROI, persistence, Swagger, and testing scope.
- Confirmed Java 17 and Node.js are available locally.
- Found Maven is not globally installed, so the repository will include a Maven wrapper script.
- Added Spring Boot backend skeleton, JPA entity, PostgreSQL Flyway migration, Binance REST client, validation service, status/ROI evaluation service, REST controller, scheduler, and unit tests.
- Added lightweight Maven wrapper scripts under `backend/`.
- Backend verification passed with `backend\mvnw.cmd test`: 10 tests, 0 failures.
- Added Vite React frontend scaffold and implemented signal creation/tracking UI.
- Frontend verification passed with `npm run lint` and `npm run build`.
- Backend package verification passed with `backend\mvnw.cmd package`: 10 tests, 0 failures, executable jar created.
- Added README with setup, database, API, Swagger, architecture, business logic, and verification notes.
- Added `.gitignore` for generated backend/frontend artifacts.
- Fixed frontend price inputs so entry, stop loss, and target price use plain decimal input instead of browser exponent notation.
- Re-verified frontend after the price input fix with `npm run lint` and `npm run build`; both passed.
- Replaced free-text Symbol input with a dropdown of common Binance USDT trading pairs to reduce invalid symbol typos.
- Re-verified frontend after the symbol dropdown change with `npm run lint` and `npm run build`; both passed.
- Restored native number spinners for entry price, stop loss, and target price with `0.01` steps while blocking exponent/sign keyboard input.
- Re-verified frontend after restoring number spinners with `npm run lint` and `npm run build`; both passed.
- Found frontend was running on `5173` but backend was not listening on `8080`, which prevents create/fetch API calls.
- Added a backend `dev` profile using H2 for local API testing when PostgreSQL/Docker is unavailable. Default backend configuration still targets PostgreSQL as required by the PDF.
- Updated backend CORS defaults to allow both `http://localhost:5173` and `http://127.0.0.1:5173`, matching the in-app browser URL.
- Re-verified backend with `backend\mvnw.cmd package`: 10 tests passed and jar packaging succeeded.
- Started backend with `backend\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev`; `GET /api/signals` returned HTTP 200.
- Runtime checked signal create/fetch: `POST /api/signals` created a BTCUSDT signal and `GET /api/signals` returned it with live status evaluation applied.
- Runtime checked CORS preflight from `http://127.0.0.1:5173`; backend returned `Access-Control-Allow-Origin: http://127.0.0.1:5173`.
- Removed the previous assignment/client name from project branding, package names, database defaults, Docker defaults, frontend metadata, and documentation. Project is now named Trading Signal Tracker.
- Re-verified after rename with `backend\mvnw.cmd package`, `frontend npm run lint`, and `frontend npm run build`; all passed.

## Errors Fixed
- PDF extraction printed a Windows code-page `UnicodeEncodeError` when writing bullet characters to terminal. The extracted file itself was written successfully and is read with UTF-8.
- Initial `backend/mvnw.cmd test` could not find `powershell` from `cmd`. Updated the wrapper to call the standard Windows PowerShell executable path.
- Frontend build failed because Vite `ImportMeta.env` types were missing. Added `frontend/src/vite-env.d.ts`.
- Frontend lint initially parsed TypeScript as plain JavaScript. Added TypeScript ESLint parser/plugin configuration.
- Frontend lint found an unused `nowLocal` helper after removing the extra entry-time picker restriction. Removed the helper.
- Disabled ESLint `no-undef` for TypeScript files so TypeScript handles DOM/global type checks without false positives like `RequestInit`.
- Replaced native `type="number"` price inputs because browsers allow scientific notation such as `1e5`. Added decimal-only input normalization and submit-time validation.

## Remaining Notes
- To run the full app locally, start PostgreSQL with `docker compose up -d postgres`, run the backend from `backend/`, and run the frontend from `frontend/`.
- Docker is not installed in this execution environment, so PostgreSQL-backed runtime smoke testing could not be performed here. Build, package, unit tests, lint, and frontend production bundling were verified successfully.
- For local testing without Docker/PostgreSQL, run `backend\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev`.
