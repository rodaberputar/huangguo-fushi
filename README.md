
# Huangguo Fushi

A video extension for **Fushi 3.4.2**, providing access to the Huangguo drama catalogue.

## Features

- Popular dramas using Huangguo's Hot ranking.
- Latest dramas sorted by publication time.
- Drama detail pages.
- Episode lists.
- Video playback through Fushi's built-in player.
- Cover thumbnails decrypted through a Cloudflare Worker proxy.

## Requirements

- Fushi 3.4.2 or a compatible build.
- Internet connection.
- The cover proxy Worker must remain available for cover images.

## Cover Image Proxy

The extension uses this Cloudflare Worker to retrieve and decrypt Huangguo cover images:

(Im using free worker from cloudflare, so you can make one by yourself)

If the Worker address changes, update the URL in the extension source and rebuild the APK.

## Build

1. Open the **Actions** tab.
2. Select the extension build workflow.
3. Run the workflow or use the latest successful build.
4. Download the `huangguo-fushi-debug-apk` artifact.
5. Extract the APK from the downloaded ZIP.

## Install in Fushi

1. Download and extract the APK.
2. Open Fushi's extension/source import option.
3. Select the APK and complete installation.
4. Open Video Sources and select **Huangguo Fushi**.

## Stable Release

The first stable version is tracked as **v1.0.0**.

Check the [Releases](https://github.com/rodaberputar/huangguo-fushi/releases) page for published APK assets.

## API Reference

The extension uses the Huangguo API documented by the HGhub project:

https://github.com/ChenJyuan/hghub/blob/main/docs/API.md

## Disclaimer

This is an independent, community-made extension and is not affiliated with or endorsed by Huangguo or Fushi. Availability of the upstream service and video sources may change at any time.
