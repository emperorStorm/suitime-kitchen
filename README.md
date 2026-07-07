# suitime-kitchen

Suitime Kitchen is a full-stack, multi-platform project for the Chinese product "岁岁食光小厨房". It includes a Spring Boot backend, a UniApp multi-platform client, a Vue 3 admin web app, a Tauri desktop shell, and project documentation.

## Structure

```text
suitime-kitchen/
├── server/          # Java Spring Boot API service
├── uni-client/      # UniApp multi-platform client
├── admin-web/       # Vue 3 PC admin web app
├── tauri-desktop/   # Tauri desktop shell
└── docs/            # API, deployment, and packaging docs
```

## Local Development

```bash
cd server
mvn spring-boot:run
```

```bash
cd uni-client
npm install
npm run dev:h5
```

```bash
cd admin-web
npm install
npm run dev
```

```bash
cd tauri-desktop
npm install
npm run tauri:dev
```

The default backend URL is `http://localhost:8080`. The UniApp client can be configured in `uni-client/src/config/env.js`, and the admin web app can configure `VITE_API_BASE_URL` through `admin-web/.env.local`. The actual source entry for the UniApp CLI project is under `uni-client/src/`.

## Features

- Account registration, login, user profile, and WeChat OpenID binding.
- Kitchens, categories, recipes, ingredients, steps, daily meal plans, shopping lists, and feedback.
- Original images, thumbnails, and cartoon images are uploaded through the unified backend upload API.
- `/api/suisui/action` keeps compatibility with legacy mini program action calls.
- H5, WeChat Mini Program, App, and desktop clients share the same `uni-client` business code.
- The PC admin web app supports kitchens, categories, recipes, daily meal plans, feedback, and dashboard statistics.

## Current Boundaries

- The backend uses MySQL 8+ for real persistence. On first startup, it initializes core tables from `server/src/main/resources/schema.sql`.
- Login tokens are still runtime sessions. Users need to log in again after a backend restart, but business data is preserved.
- New file uploads are stored in Aliyun OSS through the backend upload API. Legacy local records can still be read from `server/data/uploads`.

## Platform Notes

- Android, iOS, WeChat Mini Program, and H5 are built from UniApp.
- Windows and macOS are provided through Tauri loading the H5 build.
- HarmonyOS mobile support must be verified separately against the current DCloud, HBuilderX, and DevEco toolchain.
- HarmonyOS desktop is not an officially guaranteed Tauri target and requires a separate validation plan.
