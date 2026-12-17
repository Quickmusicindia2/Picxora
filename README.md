# Picxora — Native Android Social App + Node.js Backend

<p align="center">
  <img src="assets/picxora-logo.svg" alt="Picxora Logo" width="140" />
</p>

Picxora is a full-stack Instagram-style core social application built with:
- **Native Android**: Kotlin + Jetpack Compose + Material 3 + Retrofit + OkHttp + Coil
- **Regional Language UI**: Instant in-app switching across **English**, **हिन्दी (Hindi)**, and **Hinglish** (plus Android `values-hi/strings.xml`)
- **Custom Backend**: Zero-dependency Node.js + SQLite (`node:sqlite`) + local media upload storage (`/uploads`)

## Features
- **Authentication**: Register, Login, JWT Bearer authentication, Demo quick-login (`aarav` / `demo1234`)
- **Feed**: Following & For You (`discover`) tabs, pull/tap refresh, double-tap heart animation
- **Posts**: Photo picker upload (`multipart/form-data`), caption & location, delete own posts
- **Likes & Bookmarks**: Optimistic like counts & saved posts collection in Profile
- **Comments**: Bottom sheet with live comments, add & delete own comments
- **Explore & Search**: Search users and posts, 3-column explore grid, Follow/Unfollow
- **Profile**: Posts & Saved tabs, Followers/Following modal lists, Edit Profile with avatar upload & preferred language

## Live Web Preview (`pnpm`)

Run the unified web preview + backend API + SQLite server on port `3000`:

```bash
pnpm start     # Production server at http://127.0.0.1:3000
pnpm dev       # Watch mode
pnpm test      # Run backend + web integration tests
```

## Backend Setup & Tests

```bash
cd backend
node --test tests/*.test.js   # Run integration tests
node src/server.js            # Start backend on http://0.0.0.0:4000
```

On first start, `seedIfEmpty` creates 3 demo accounts (`aarav`, `priya`, `rohan` — password `demo1234`) and 4 sample posts.

## Firebase Setup (100% Free Spark Plan — No Card Required)

1. In [Firebase Console](https://console.firebase.google.com/), create a project and add an Android app with package name **`com.picxora.app`**.
2. Enable **Authentication** (Email/Password) and **Firestore Database** (apply `firebase/firestore.rules`). **Firebase Storage (Blaze plan) is NOT required** — photos, stories, and avatars are automatically compressed on-device and stored directly in Firestore.
3. **Option A (Recommended)**: Download `google-services.json` and place it at `android/app/google-services.json`, then rebuild the APK.
4. **Option B (No rebuild needed)**: Open the Picxora APK → tap the **Settings (⚙️)** gear icon on the Login screen → enter your **Project ID**, **App ID**, and **API Key** (or switch to **Custom Server** to test locally with `pnpm api`).

## Android App Setup

1. Open `android/` in **Android Studio** (AGP 8.7.2, JDK 17) and run on an emulator or device, **or** push to GitHub to trigger `.github/workflows/android-build.yml` and download `picxora-debug-apk`.
2. In the app's Login screen (settings gear icon), choose **Firebase** or **Custom Server** (`http://127.0.0.1:4000/` on same phone, `http://10.0.2.2:4000/` on emulator).
