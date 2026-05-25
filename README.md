# AntiNude SDK Android — Demo

Minimal Android app that demonstrates [an-sdk-android](https://github.com/AntiNude/an-sdk-android) **v0.9.0** — on-device nudity detection via NudeNet 320n bundled with the SDK (~12 MB ONNX model). Image bytes never leave the device; only the verdict and per-class scores are reported to `/api/v1/scan`.

## What it shows

- Connecting the SDK from Gradle via JitPack (`com.github.AntiNude:an-sdk-android:0.9.0`).
- Picking an image from the gallery, decoding it to `ByteArray`, and running `client.scanImage(bytes)` on `Dispatchers.Default`.
- Rendering the verdict (`safe` / `unsafe`), top category (one of 18 NudeNet body-part classes), score, request id, latency, and model version.

## Configure

Create a `local.properties` file in the project root (already in `.gitignore`):

```
AN_API_KEY=ak_live_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
AN_BASE_URL=https://antinude.site
```

- `AN_API_KEY` — issue one at <https://antinude.site/keys> (or your own deployment).
- `AN_BASE_URL` — defaults to `https://antinude.site`; override for staging/local.

## Run

1. Open the project in Android Studio (Hedgehog or newer).
2. Wait for Gradle sync — JitPack will pull the SDK.
3. Run on an emulator or device (minSdk 24).
4. Tap **Pick an image**, then **Scan**.

Each scan is recorded in your dashboard at `/stats` and `/live`.
