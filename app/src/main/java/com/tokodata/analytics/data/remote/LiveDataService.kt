package com.tokodata.analytics.data.remote

import com.tokodata.analytics.data.local.ImportedProductEntity
import com.tokodata.analytics.data.model.Market
import com.tokodata.analytics.data.repository.CsvHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import javax.xml.parsers.DocumentBuilderFactory

data class TrendNewsItem(
    val title: String,
    val source: String,
    val url: String
)

data class LiveTrendItem(
    val title: String,
    val approxTraffic: String,
    val pubDate: String,
    val pictureSource: String,
    val newsItems: List<TrendNewsItem>
) {
    fun trafficScore(): Long {
        val digits = approxTraffic.replace("[^0-9]".toRegex(), "")
        return digits.toLongOrNull() ?: 0L
    }
}

sealed class RemoteResult<out T> {
    data class Success<T>(val data: T) : RemoteResult<T>()
    data class Error(val message: String) : RemoteResult<Nothing>()
}

object LiveDataService {

    fun geoCodeFor(market: Market): String = when (market) {
        Market.UK -> "GB"
        else -> market.code
    }

    fun googleTrendsRssUrl(market: Market): String =
        "https://trends.google.com/trending/rss?geo=${geoCodeFor(market)}"

    suspend fun fetchGoogleTrends(market: Market): RemoteResult<List<LiveTrendItem>> =
        withContext(Dispatchers.IO) {
            try {
                val url = googleTrendsRssUrl(market)
                val body = httpGet(url)
                    ?: return@withContext RemoteResult.Error("Gagal terhubung ke Google Trends.")
                val items = parseGoogleTrendsRss(body)
                if (items.isEmpty()) {
                    RemoteResult.Error("Belum ada data tren untuk wilayah ${market.code}.")
                } else {
                    RemoteResult.Success(items)
                }
            } catch (e: Exception) {
                RemoteResult.Error("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan internet"}")
            }
        }

    suspend fun fetchCustomEndpoint(rawUrl: String): RemoteResult<List<ImportedProductEntity>> =
        withContext(Dispatchers.IO) {
            val url = rawUrl.trim()
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                return@withContext RemoteResult.Error("URL harus diawali https:// atau http://")
            }
            try {
                val body = httpGet(url)
                    ?: return@withContext RemoteResult.Error("Server tidak merespons atau URL tidak dapat diakses.")
                val trimmed = body.trim()
                val parsed = if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
                    parseProductsJson(trimmed)
                } else {
                    CsvHelper.parseProductsCsv(trimmed)
                }
                if (parsed.isEmpty()) {
                    RemoteResult.Error("Data kosong atau format JSON/CSV tidak cocok.")
                } else {
                    RemoteResult.Success(parsed)
                }
            } catch (e: Exception) {
                RemoteResult.Error("Gagal sinkronisasi: ${e.localizedMessage ?: "Periksa URL & internet"}")
            }
        }

    fun parseGoogleTrendsRss(xmlText: String): List<LiveTrendItem> {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val doc = factory.newDocumentBuilder()
            .parse(ByteArrayInputStream(xmlText.toByteArray(Charsets.UTF_8)))
        val nodeList = doc.getElementsByTagName("item")
        val results = mutableListOf<LiveTrendItem>()

        for (i in 0 until nodeList.length) {
            val el = nodeList.item(i) as? Element ?: continue
            val title = el.childText("title").trim()
            if (title.isEmpty()) continue
            val traffic = el.childText("ht:approx_traffic").ifBlank { "—" }.trim()
            val pubDate = el.childText("pubDate").trim()
            val picSource = el.childText("ht:picture_source").trim()

            val newsNodes = el.getElementsByTagName("ht:news_item")
            val news = mutableListOf<TrendNewsItem>()
            for (j in 0 until newsNodes.length) {
                val n = newsNodes.item(j) as? Element ?: continue
                val nTitle = n.childText("ht:news_item_title").trim()
                val nSource = n.childText("ht:news_item_source").trim()
                val nUrl = n.childText("ht:news_item_url").trim()
                if (nTitle.isNotEmpty()) {
                    news.add(TrendNewsItem(title = nTitle, source = nSource, url = nUrl))
                }
            }
            results.add(
                LiveTrendItem(
                    title = title,
                    approxTraffic = traffic,
                    pubDate = pubDate,
                    pictureSource = picSource,
                    newsItems = news
                )
            )
        }
        return results
    }

    fun parseProductsJson(jsonText: String): List<ImportedProductEntity> {
        val array: JSONArray = when {
            jsonText.startsWith("[") -> JSONArray(jsonText)
            jsonText.startsWith("{") -> {
                val obj = JSONObject(jsonText)
                obj.optJSONArray("products")
                    ?: obj.optJSONArray("data")
                    ?: obj.optJSONArray("items")
                    ?: return emptyList()
            }
            else -> return emptyList()
        }

        val out = mutableListOf<ImportedProductEntity>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.firstString("nama", "name", "title", "product_name")
            if (name.isBlank()) continue
            val category = obj.firstString("kategori", "category", "niche").ifBlank { "Umum" }
            val shop = obj.firstString("toko", "shop", "shopName", "store").ifBlank { "Toko Eksternal" }
            val price = obj.firstLong(75_000L, "harga", "price", "priceIdr", "price_idr")
            val commission = obj.firstDouble(12.0, "komisi", "commission", "commissionPct", "commission_pct")
            val gmv = obj.firstLong(price * 100L, "gmv", "gmvIdr", "gmv_idr", "revenue")
            val units = obj.firstLong(if (price > 0) gmv / price else 100L, "terjual", "units", "unitsSold", "sold")
            val growth = obj.firstDouble(20.0, "growth", "growthPct", "growth_pct", "pertumbuhan")
            val rating = obj.firstDouble(4.8, "rating", "score").coerceIn(1.0, 5.0)
            val id = obj.firstString("id").ifBlank { "sync_${UUID.randomUUID().toString().take(8)}_$i" }

            out.add(
                ImportedProductEntity(
                    id = id,
                    name = name,
                    categoryL1 = category,
                    shopName = shop,
                    priceIdr = price,
                    commissionPct = commission,
                    gmvIdr = gmv,
                    unitsSold = units,
                    growthPct = growth,
                    rating = rating
                )
            )
        }
        return out
    }

    private fun Element.childText(tagName: String): String {
        val list = getElementsByTagName(tagName)
        return if (list.length > 0) list.item(0)?.textContent.orEmpty() else ""
    }

    private fun JSONObject.firstString(vararg keys: String): String {
        for (k in keys) {
            if (has(k) && !isNull(k)) {
                val v = optString(k, "").trim()
                if (v.isNotEmpty()) return v
            }
        }
        return ""
    }

    private fun JSONObject.firstLong(fallback: Long, vararg keys: String): Long {
        for (k in keys) {
            if (has(k) && !isNull(k)) {
                val num = optDouble(k, Double.NaN)
                if (!num.isNaN()) return num.toLong()
                val raw = optString(k, "").replace("[^0-9]".toRegex(), "")
                raw.toLongOrNull()?.let { return it }
            }
        }
        return fallback
    }

    private fun JSONObject.firstDouble(fallback: Double, vararg keys: String): Double {
        for (k in keys) {
            if (has(k) && !isNull(k)) {
                val num = optDouble(k, Double.NaN)
                if (!num.isNaN()) return num
                val raw = optString(k, "").replace("%", "").replace(",", ".").replace("[^0-9.-]".toRegex(), "")
                raw.toDoubleOrNull()?.let { return it }
            }
        }
        return fallback
    }

    private fun httpGet(urlString: String): String? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "TokoDataAndroid/1.1")
            setRequestProperty("Accept", "application/rss+xml, application/xml, application/json, text/csv, text/plain, */*")
        }
        return try {
            val code = conn.responseCode
            if (code in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }
}
