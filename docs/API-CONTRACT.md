# Huangguo API contract used by this source

Base URL: `https://huangguoai.com`

Headers:
- User-Agent: desktop Chrome UA
- Accept: application/json
- Referer: `https://huangguoai.com/`

Endpoints:
- `GET /api/videos?page=1&size=20`
- `GET /api/search?q=<keyword>&page=1&size=20`
- `GET /api/videos/{id}`
- `GET /api/videos/{id}/play?ep={episode}&page_texts=0`

All API responses use `{data, status, msg, req_time}`. `status == 0` is an application-level error.

The play endpoint returns a time-limited HLS URL (reported lifetime about one hour), so the source requests it when the user selects an episode rather than storing it in the episode list.

Cover URLs are documented as AES-CBC encrypted binary payloads by the upstream API notes. This first package passes the cover URL through unchanged. If Fushi's image loader cannot display the encrypted cover, a follow-up image-decoder implementation is required.

The API notes also document an edge request envelope (`POST /api/edge/request`) for requests routed through the site's edge layer. This initial adapter uses the documented public GET routes directly.
