# Huangguo Fushi

A video extension for **Fushi 3.4.2**, providing access to the Huangguo drama catalogue.

## Features

- Popular dramas using Huangguo's Hot ranking.
- Latest dramas sorted by publication time.
- Drama detail pages and episode lists.
- Video playback through Fushi's built-in player.
- Cover thumbnails retrieved and decrypted through the Huangguo Cover Cloudflare Worker proxy.

## Requirements

- Fushi 3.4.2 or a compatible build.
- Internet connection.
- The Huangguo Cover Worker must remain available for cover images.

## Cover Image Proxy

The extension uses the project's Cloudflare Worker to retrieve and decrypt Huangguo cover images. The Worker is maintained separately from this repository.

If the Worker address changes, update the proxy URL in the extension source and rebuild the APK.

## Install

1. Download **Huangguo.Fushi.<version>.apk** from the [Releases](https://github.com/rodaberputar/huangguo-fushi/releases) page.
2. Open Fushi's extension/source import option.
3. Select the downloaded APK and complete installation.
4. Open Video Sources and select **Huangguo Fushi**.

## Build

The GitHub Actions workflow builds the extension automatically when extension source or the workflow changes on `main`.

For a versioned release, push a tag matching `v*` (for example, `v1.0.1`). The workflow builds the APK, names it `Huangguo.Fushi.<tag>.apk`, and attaches it to the corresponding GitHub Release.

To run a development build manually:

1. Open the **Actions** tab.
2. Select **Build Huangguo extension**.
3. Choose **Run workflow**.
4. Download the `huangguo-fushi-debug-apk` artifact.

Development artifacts are temporary and are not the stable release download.

## Stable Releases

- Current release: **v1.0.0**
- Next release: **v1.0.1** (cover proxy update)

Get the latest APK from [GitHub Releases](https://github.com/rodaberputar/huangguo-fushi/releases).

## API Reference

The extension uses the Huangguo API documented by the HGhub project:

https://github.com/ChenJyuan/hghub/blob/main/docs/API.md

## Disclaimer

This is an independent, community-made extension and is not affiliated with or endorsed by Huangguo or Fushi. Availability of the upstream service and video sources may change at any time.
