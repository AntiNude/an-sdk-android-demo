# AntiNude SDK Android — Demo

Minimal Android app that demonstrates [an-sdk-android](https://github.com/AntiNude/an-sdk-android) v0.2.0 (real HTTP calls against the AntiNude backend).

## What it shows

- Connecting the SDK from Gradle via JitPack (`com.github.AntiNude:an-sdk-android:0.2.0`).
- Picking an image from the gallery and sending it to `POST /api/v1/scan`.
- Rendering the verdict (`safe`/`unsafe`), top category, score, request id and latency.

## Configure

Create a `local.properties` file in the project root (already in `.gitignore`):

```
AN_API_KEY=ak_live_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
AN_BASE_URL=https://api.antinude.com
```

- `AN_API_KEY` — issue one at `https://<your-deployment>/keys`.
- `AN_BASE_URL` — defaults to `https://api.antinude.com`; override for staging/local.

## Run

1. Open the project in Android Studio (Hedgehog or newer).
2. Wait for Gradle sync — JitPack will pull the SDK.
3. Run on an emulator or device (minSdk 24).
4. Tap **Pick an image**, then **Scan**.

Each scan is recorded in your dashboard at `/stats` and `/live`.
