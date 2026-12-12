
package eu.kanade.tachiyomi.animeextension.zh.huangguo

import eu.kanade.tachiyomi.animesource.model.AnimeFilter
import eu.kanade.tachiyomi.animesource.model.AnimeFilterList
import eu.kanade.tachiyomi.animesource.model.AnimesPage
import eu.kanade.tachiyomi.animesource.model.SAnime
import eu.kanade.tachiyomi.animesource.model.SEpisode
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.animesource.online.AnimeHttpSource
import okhttp3.Headers
import okhttp3.Request
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

/* Short-drama filter */

private class HuangguoCategoryFilter : AnimeFilter.Select<String>(
    "Kategori",
    arrayOf(
        "Semua",
        "Rekomendasi",
        "Potensial",
        "Rating Tertinggi",
        "Drama Tamat",
    ),
)

/**
 * Huangguo short-drama source.
 *
 * API contract documented by ChenJyuan/hghub docs/API.md.
 * Playback URLs are fetched immediately before playback because auth_key expires.
 */
class Huangguo : AnimeHttpSource() {

    override val name = "Huangguo"
    override val baseUrl = "https://huangguoai.com"
    override val lang = "zh"
    override val supportsLatest = true

    private val userAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    override fun headersBuilder(): Headers.Builder =
        Headers.Builder()
            .add("User-Agent", userAgent)
            .add("Accept", "application/json")
            .add("Referer", "$baseUrl/")

    private fun api(path: String): String = "$baseUrl$path"

    private fun data(response: Response): JSONObject {
        val root = JSONObject(response.body!!.string())

        if (root.optInt("status", 1) == 0) {
            throw Exception(root.optString("msg", "Huangguo API error"))
        }

        return root.optJSONObject("data") ?: root
    }

    private fun videoId(anime: SAnime): String =
        anime.url.trimEnd('/')
            .substringAfterLast("/")
            .substringBefore("?")

    private fun JSONArray.joinStrings(): String =
        (0 until length())
            .mapNotNull { optString(it).takeIf(String::isNotBlank) }
            .joinToString(", ")

    private fun cardToAnime(item: JSONObject): SAnime =
        SAnime.create().apply {
            title = item.optString("title", "Untitled")
            url = "/video/${item.optString("id")}/"
            thumbnail_url = coverUrl(item.optString("cover"))
            description = item.optString("description")
            genre = item.optJSONArray("tags")?.joinStrings()
            status = if (item.optBoolean("is_finished")) {
                SAnime.COMPLETED
            } else {
                SAnime.ONGOING
            }
        }

    private fun listPage(response: Response): AnimesPage {
        val payload = data(response)
        val items = payload.optJSONArray("items") ?: JSONArray()
        val pageItems = (0 until items.length())
            .map { cardToAnime(items.getJSONObject(it)) }

        val pagination = payload.optJSONObject("pagination")
        val page = pagination?.optInt("page", 1) ?: 1
        val pages = pagination?.optInt("pages", page) ?: page

        return AnimesPage(pageItems, page < pages)
    }

    override fun popularAnimeRequest(page: Int): Request =
        Request.Builder()
            .url(api("/api/ranks/hot"))
            .headers(headersBuilder().build())
            .build()

    override fun popularAnimeParse(response: Response): AnimesPage {
        val payload = data(response)
        val items = payload.optJSONArray("items") ?: JSONArray()

        val pageItems = (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            val normalized = JSONObject(item.toString()).apply {
                put("id", item.optString("video_id"))
            }
            cardToAnime(normalized)
        }

        return AnimesPage(pageItems, false)
    }

    override fun latestUpdatesRequest(page: Int): Request =
        Request.Builder()
            .url(api("/api/home/latest?page=$page"))
            .headers(headersBuilder().build())
            .build()

    override fun latestUpdatesParse(response: Response): AnimesPage {
        val payload = data(response)
        val items = payload.optJSONArray("items") ?: JSONArray()

        val pageItems = (0 until items.length())
            .mapNotNull { items.optJSONObject(it) }
            .map { cardToAnime(it) }

        val page = payload.optInt("page", 1)
        val size = payload.optInt("size", 20)
        val total = payload.optInt("total", 0)

        return AnimesPage(pageItems, page * size < total)
    }

    override fun searchAnimeRequest(
        page: Int,
        query: String,
        filters: AnimeFilterList,
    ): Request {
        val category = filters
            .find { it is HuangguoCategoryFilter }
            ?.let { (it as HuangguoCategoryFilter).state }
            ?: 0

        val q = URLEncoder.encode(query, "UTF-8")

        val path = when (category) {
            1 -> "/api/ranks/recommend"
            2 -> "/api/ranks/potential"

            3, 4 -> {
                if (query.isNotBlank()) {
                    "/api/search?q=$q&page=$page&size=100"
                } else {
                    "/api/videos?page=$page&size=100"
                }
            }

            else -> {
                if (query.isNotBlank()) {
                    "/api/search?q=$q&page=$page&size=20"
                } else {
                    "/api/videos?page=$page&size=20"
                }
            }
        }

        val request = Request.Builder()
            .url(api(path))
            .headers(headersBuilder().build())

        when (category) {
            3 -> request.addHeader("X-Huangguo-Filter", "score")
            4 -> request.addHeader("X-Huangguo-Filter", "finished")
        }

        return request.build()
    }

    override fun searchAnimeParse(response: Response): AnimesPage {
        val payload = data(response)
        val items = payload.optJSONArray("items") ?: JSONArray()
        val path = response.request.url.encodedPath
        val filter = response.request.header("X-Huangguo-Filter")

        val rankEndpoint = path.endsWith("/recommend") ||
            path.endsWith("/potential")

        val dramas = (0 until items.length())
            .mapNotNull { items.optJSONObject(it) }
            .filter { item ->
                filter != "finished" || item.optBoolean("is_finished")
            }
            .sortedByDescending { item ->
                if (filter == "score") {
                    item.optDouble("score", 0.0)
                } else {
                    0.0
                }
            }

        val pageItems = dramas.map { item ->
            val normalized = if (rankEndpoint) {
                JSONObject(item.toString()).apply {
                    put("id", item.optString("video_id"))
                }
            } else {
                item
            }

            cardToAnime(normalized)
        }

        val pagination = payload.optJSONObject("pagination")
        val page = pagination?.optInt("page", 1) ?: 1
        val pages = pagination?.optInt("pages", page) ?: page

        return AnimesPage(pageItems, !rankEndpoint && page < pages)
    }

    override fun animeDetailsRequest(anime: SAnime): Request =
        Request.Builder()
            .url(api("/api/videos/${videoId(anime)}"))
            .headers(headersBuilder().build())
            .build()

    override fun animeDetailsParse(response: Response): SAnime {
        val item = data(response)

        return SAnime.create().apply {
            title = item.optString("title", "Untitled")
            url = "/video/${item.optString("id")}/"
            thumbnail_url = coverUrl(item.optString("cover"))
            description = item.optString("description")
            genre = item.optJSONArray("tags")?.joinStrings()
            status = if (item.optBoolean("is_finished")) {
                SAnime.COMPLETED
            } else {
                SAnime.ONGOING
            }
        }
    }

    private fun coverUrl(url: String): String {
        val imageUrl = when {
            url.startsWith("https://") -> url
            url.startsWith("/") -> "https://pic.hfdqcn.cn$url"
            else -> return ""
        }

        val encodedUrl = URLEncoder.encode(imageUrl, "UTF-8")

        return "https://huangguo-cover-v2.filateri223.workers.dev/?url=$encodedUrl"
    }

    override fun episodeListRequest(anime: SAnime): Request =
        Request.Builder()
            .url(api("/api/videos/${videoId(anime)}"))
            .headers(headersBuilder().build())
            .build()

    override fun episodeListParse(response: Response): List<SEpisode> {
        val item = data(response)
        val id = item.optString("id")
        val episodes = item.optJSONArray("episodes") ?: JSONArray()

        return (0 until episodes.length())
            .map { index ->
                val ep = episodes.getJSONObject(index)

                SEpisode.create().apply {
                    name = ep.optString("title")
                        .ifBlank { "Episode ${ep.optInt("ep_num", index + 1)}" }

                    episode_number = ep.optDouble(
                        "ep_num",
                        (index + 1).toDouble(),
                    ).toFloat()

                    url = "$id/${ep.optInt("ep_num", index + 1)}"
                    date_upload = 0L
                }
            }
            .reversed()
    }

    override fun videoListRequest(episode: SEpisode): Request {
        val id = episode.url.substringBefore("/")
        val ep = episode.url.substringAfter("/", "1")

        val body = "{}".toRequestBody(
            "application/json; charset=utf-8".toMediaType(),
        )

        return Request.Builder()
            .url(api("/api/videos/$id/episodes/$ep/playback"))
            .post(body)
            .headers(
                headersBuilder()
                    .add("Content-Type", "application/json")
                    .build(),
            )
            .build()
    }

    override fun videoListParse(response: Response): List<Video> {
        val item = data(response)
        val streams = item.optJSONObject("streams")

        val standard = item.optString("video_url")
            .ifBlank { streams?.optString("main").orEmpty() }

        val hevc = item.optString("video_url_hevc")
            .ifBlank { streams?.optString("hevc").orEmpty() }

        val result = mutableListOf<Video>()

        if (standard.startsWith("http")) {
            result += Video(standard, "HLS", standard)
        }

        if (hevc.startsWith("http")) {
            result += Video(hevc, "HLS · HEVC", hevc)
        }

        return result
    }

    override fun getFilterList(): AnimeFilterList =
        AnimeFilterList(HuangguoCategoryFilter())
}

// Rebuild trigger: rebuild the latest source for Fushi installation testing.
