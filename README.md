# Huangguo for Fushi — source package (prototype)

This is the **source package**, not a prebuilt APK. It targets the Aniyomi video-extension ecosystem used by Fushi and is intended to be added to an Aniyomi extensions build workspace.

## Important status

- Fushi's current documentation says video extensions use Aniyomi APKs built with `extensions-lib` 14–17.
- The API implementation is based on the public HGhub Huangguo API notes (retrieved 2026-12-08).
- **Live-site availability has not been verified from this package.** Some newer third-party projects report that the old `huangguoai.com` endpoint can return 502 and may have moved. If the endpoint has changed, update `BASE_URL` and the endpoint contract in `Huangguo.kt`.
- This package has **not yet been compiled against the exact Fushi/An `extensions-lib 14` toolchain**, and no APK is included. Treat it as an initial integration package, not a tested release.

## Included features

- Home feed (`/api/videos`)
- Search (`/api/search?q=...`)
- Video detail and episode list (`/api/videos/{id}`)
- Fresh episode playback URL (`/api/videos/{id}/play?ep=...`)
- HLS URL passed through to the built-in player
- Required User-Agent, Referer and JSON Accept headers
- Edge-request envelope helper (for endpoints routed through `/api/edge/request`)

## Build integration

The `extension/` directory is an extension module skeleton. Copy it into a compatible Aniyomi extensions workspace and follow that workspace's build instructions. The upstream extension build system supplies `common.gradle`, `extensions-lib`, Android Gradle Plugin and signing configuration; those are deliberately not vendored here.

For the first build, verify the source class against the exact `extensions-lib 14` API used by your Fushi installation. If the build reports a constructor/signature mismatch, adjust the adapter layer only; the API client is kept separate.

## Install in Fushi after a successful build

1. Build the extension APK from a compatible workspace.
2. In Fushi: Browse → Sources → Extensions → Video → Import local APK.
3. Trust the signer if prompted.
4. Open Sources → Video → Huangguo.

## API references

- HGhub API notes: https://github.com/ChenJyuan/hghub/blob/main/docs/API.md
- Fushi extension compatibility FAQ: https://fushi.moe/faq/mihon.en

## No login credentials included

The extension uses public catalogue/play endpoints. Do not add account credentials or tokens to source code.
