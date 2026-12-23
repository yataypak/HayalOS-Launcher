package com.hayalos.launcher

import android.text.Html
import android.util.Xml
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.net.InetAddress
import java.util.concurrent.TimeUnit

internal data class FeedStory(val title: String, val body: String, val link: String, val video: String) {
    val key get() = link.ifBlank { title }
}

internal object FeedReader {
    private const val LIMIT = 1_048_576
    fun address(raw: String) = raw.trim().toHttpUrlOrNull()?.takeIf {
        it.username.isEmpty() && it.password.isEmpty() && it.port in setOf(80, 443) &&
            it.host.contains('.') && !it.host.endsWith(".local")
    }?.newBuilder()?.fragment(null)?.build()

    private val client by lazy {
        OkHttpClient.Builder().callTimeout(12, TimeUnit.SECONDS)
            .followRedirects(false).followSslRedirects(false)
            .dns(object : okhttp3.Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    InetAddress.getAllByName(hostname).toList().also { addresses ->
                        require(addresses.none {
                            it.isLoopbackAddress || it.isAnyLocalAddress || it.isLinkLocalAddress ||
                                it.isSiteLocalAddress || it.isMulticastAddress ||
                                (it.address.size == 16 && (it.address[0].toInt() and 254) == 252)
                        })
                    }
            }).build()
    }

    fun read(raw: String): List<FeedStory> {
        var target = requireNotNull(address(raw))
        repeat(4) {
            client.newCall(Request.Builder().url(target).build()).execute().use { response ->
                if (response.isRedirect) {
                    val next = target.resolve(requireNotNull(response.header("Location")))
                    require(next != null && (!target.isHttps || next.isHttps))
                    target = requireNotNull(address(next.toString()))
                } else {
                    require(response.isSuccessful)
                    val source = requireNotNull(response.body).source()
                    require(!source.request(LIMIT.toLong() + 1))
                    return parse(source.readUtf8().removePrefix("\uFEFF").trim(), target.toString())
                }
            }
        }
        error("Yönlendirme sınırı aşıldı.")
    }

    fun parse(raw: String, base: String): List<FeedStory> {
        val origin = requireNotNull(address(base))
        fun resolve(value: String): String {
            if (value.isBlank()) return ""
            return origin.resolve(value.trim())?.let { address(it.toString()) }?.toString().orEmpty()
        }
        val stories = mutableListOf<FeedStory>()
        fun add(title: String, body: String, link: String, video: String) {
            fun plain(s: String) = Html.fromHtml(s.take(32000), Html.FROM_HTML_MODE_COMPACT).toString().trim()
            val content = plain(body)
            val name = plain(title).ifBlank { content.take(100) }.take(250)
            if (name.isNotBlank()) stories.add(FeedStory(name, content, resolve(link), resolve(video)))
        }
        if (raw.startsWith("{")) {
            val items = JSONObject(raw).getJSONArray("items")
            for (i in 0 until minOf(80, items.length())) {
                val row = items.optJSONObject(i) ?: continue
                val files = row.optJSONArray("attachments")
                val video = (0 until (files?.length() ?: 0)).mapNotNull { files?.optJSONObject(it) }
                    .firstOrNull { it.optString("mime_type").startsWith("video/") }
                add(row.optString("title"), row.optString("content_text").ifBlank {
                    row.optString("content_html").ifBlank { row.optString("summary") }
                }, row.optString("url"), video?.optString("url").orEmpty())
            }
        } else {
            require(!raw.contains("<!DOCTYPE", true))
            val xml = Xml.newPullParser()
            xml.setInput(raw.reader())
            var depth = 0
            val fields = mutableMapOf<String, String>()
            val text = StringBuilder()
            while (xml.next() != XmlPullParser.END_DOCUMENT && stories.size < 80) {
                val tag = xml.name.orEmpty().substringAfter(':').lowercase()
                when (xml.eventType) {
                    XmlPullParser.START_TAG -> {
                        if (depth == 0 && tag in listOf("item", "entry")) {
                            fields.clear()
                            depth = xml.depth
                        } else if (depth > 0 && xml.depth == depth + 1) {
                            text.clear()
                            fun attr(key: String) = xml.getAttributeValue(null, key).orEmpty()
                            val rel = attr("rel")
                            if (tag == "link" && (rel.isEmpty() || rel == "alternate") && attr("href").isNotBlank())
                                fields["link"] = attr("href")
                            if ((tag == "enclosure" || rel == "enclosure" || tag == "content") &&
                                attr("type").startsWith("video/")) fields["video"] = attr("url").ifBlank { attr("href") }
                        }
                    }
                    XmlPullParser.TEXT -> if (depth > 0 && text.length < 32000) text.append(xml.text)
                    XmlPullParser.END_TAG -> if (depth > 0) {
                        if (xml.depth == depth) {
                            add(fields["title"].orEmpty(), fields["encoded"] ?: fields["content"] ?:
                                fields["description"] ?: fields["summary"].orEmpty(),
                                fields["link"].orEmpty(), fields["video"].orEmpty())
                            depth = 0
                        } else if (xml.depth == depth + 1 && text.isNotBlank()) fields[tag] = text.toString().trim()
                    }
                }
            }
        }
        return stories.distinctBy { it.key }
    }
}
