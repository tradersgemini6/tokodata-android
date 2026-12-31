package com.tokodata.analytics.data.repository

import android.content.Context
import com.tokodata.analytics.data.local.AppDatabase
import com.tokodata.analytics.data.local.ChatMessageEntity
import com.tokodata.analytics.data.local.FilterPresetEntity
import com.tokodata.analytics.data.local.FollowEntity
import com.tokodata.analytics.data.local.ImportedProductEntity
import com.tokodata.analytics.data.local.LiveScheduleEntity
import com.tokodata.analytics.data.local.OutreachEntity
import com.tokodata.analytics.data.model.AppLanguage
import com.tokodata.analytics.data.model.AppSettings
import com.tokodata.analytics.data.model.BrandItem
import com.tokodata.analytics.data.model.CategoryItem
import com.tokodata.analytics.data.model.CreatorItem
import com.tokodata.analytics.data.model.CurrencyOption
import com.tokodata.analytics.data.model.DateRange
import com.tokodata.analytics.data.model.FollowTargetType
import com.tokodata.analytics.data.model.LivestreamItem
import com.tokodata.analytics.data.model.Market
import com.tokodata.analytics.data.model.PlatformFilter
import com.tokodata.analytics.data.model.ProductItem
import com.tokodata.analytics.data.model.ReviewInsight
import com.tokodata.analytics.data.model.ShopItem
import com.tokodata.analytics.data.model.ThemeMode
import com.tokodata.analytics.data.model.TutorialItem
import com.tokodata.analytics.data.model.VideoAdItem
import com.tokodata.analytics.data.seed.SeedData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID

class AnalyticsRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao = AppDatabase.getInstance(appContext).dao()
    private val prefs = appContext.getSharedPreferences("tokodata_prefs", Context.MODE_PRIVATE)

    val follows: Flow<List<FollowEntity>> = dao.observeFollows()
    val presets: Flow<List<FilterPresetEntity>> = dao.observePresets()
    val outreachEntries: Flow<List<OutreachEntity>> = dao.observeOutreach()
    val liveSchedules: Flow<List<LiveScheduleEntity>> = dao.observeLiveSchedules()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()

    val importedProducts: Flow<List<ProductItem>> = dao.observeImportedProducts().map { entities ->
        entities.map { entity ->
            ProductItem(
                id = entity.id,
                name = entity.name,
                categoryL1 = entity.categoryL1,
                categoryL2 = entity.categoryL1,
                categoryL3 = entity.categoryL1,
                shopId = "imported",
                shopName = entity.shopName,
                brandName = entity.shopName,
                priceIdr = entity.priceIdr,
                originalPriceIdr = (entity.priceIdr * 1.25).toLong(),
                commissionPct = entity.commissionPct,
                gmvIdr = entity.gmvIdr,
                unitsSold = entity.unitsSold,
                growthPct = entity.growthPct,
                rating = entity.rating,
                reviewCount = (entity.unitsSold * 0.12).toInt().coerceAtLeast(1),
                videoSharePct = 50,
                liveSharePct = 35,
                mallSharePct = 15,
                creatorCount = 12,
                videoCount = 24,
                liveCount = 6,
                dailyGmvSeries = listOf(0.6, 0.72, 0.85, 0.91, 1.0, 1.08, 1.15).map {
                    (entity.gmvIdr / 30_000_000.0) * it
                },
                accentHex = 0xFF0EA5E9,
                iconCode = "CSV",
                badge = "CSV Asli",
                aiSummary = "Produk ini diimpor dari file CSV milik Anda sendiri. Data disimpan 100% lokal di perangkat tanpa biaya.",
                sellingPoints = listOf("Data asli pengguna (Impor CSV)", "Tersedia untuk analisis TokoPilot AI", "Komisi tercatat ${entity.commissionPct}%"),
                targetAudience = "Sesuaikan berdasarkan data analitik toko Anda.",
                reviewInsight = ReviewInsight(
                    positivePct = 85, neutralPct = 10, negativePct = 5,
                    praises = listOf("Data impor lokal siap dianalisis"),
                    complaints = listOf("Tambahkan kolom ulasan untuk analisis sentimen mendalam"),
                    questions = listOf("Bandingkan GMV & komisi dengan kategori serupa")
                ),
                isImported = true
            )
        }
    }

    fun loadSettings(): AppSettings {
        return AppSettings(
            market = Market.entries.find { it.name == prefs.getString("market", Market.ID.name) } ?: Market.ID,
            platform = PlatformFilter.entries.find { it.name == prefs.getString("platform", PlatformFilter.ALL.name) } ?: PlatformFilter.ALL,
            dateRange = DateRange.entries.find { it.name == prefs.getString("dateRange", DateRange.D30.name) } ?: DateRange.D30,
            currency = CurrencyOption.entries.find { it.name == prefs.getString("currency", CurrencyOption.IDR.name) } ?: CurrencyOption.IDR,
            language = AppLanguage.entries.find { it.name == prefs.getString("language", AppLanguage.ID.name) } ?: AppLanguage.ID,
            themeMode = ThemeMode.entries.find { it.name == prefs.getString("themeMode", ThemeMode.SYSTEM.name) } ?: ThemeMode.SYSTEM,
            customApiUrl = prefs.getString("customApiUrl", "") ?: "",
            geminiApiKey = prefs.getString("geminiApiKey", "") ?: ""
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString("market", settings.market.name)
            .putString("platform", settings.platform.name)
            .putString("dateRange", settings.dateRange.name)
            .putString("currency", settings.currency.name)
            .putString("language", settings.language.name)
            .putString("themeMode", settings.themeMode.name)
            .putString("customApiUrl", settings.customApiUrl)
            .putString("geminiApiKey", settings.geminiApiKey)
            .apply()
    }

    fun scaleFactor(settings: AppSettings): Double =
        settings.market.gmvScale * settings.platform.factor * settings.dateRange.scale

    fun getScaledProducts(settings: AppSettings, imported: List<ProductItem>): List<ProductItem> {
        val factor = scaleFactor(settings)
        val scaledSeed = SeedData.products.map { p ->
            p.copy(
                gmvIdr = (p.gmvIdr * factor).toLong(),
                unitsSold = (p.unitsSold * factor).toLong(),
                dailyGmvSeries = p.dailyGmvSeries.map { it * factor }
            )
        }
        return imported + scaledSeed
    }

    fun getScaledCategories(settings: AppSettings): List<CategoryItem> {
        val factor = scaleFactor(settings)
        return SeedData.categories.map { c ->
            c.copy(
                gmvIdr = (c.gmvIdr * factor).toLong(),
                unitsSold = (c.unitsSold * factor).toLong(),
                trendSeries = c.trendSeries.map { it * factor }
            )
        }
    }

    fun getScaledShops(settings: AppSettings): List<ShopItem> {
        val factor = scaleFactor(settings)
        return SeedData.shops.map { s ->
            s.copy(
                gmvIdr = (s.gmvIdr * factor).toLong(),
                unitsSold = (s.unitsSold * factor).toLong(),
                trendSeries = s.trendSeries.map { it * factor }
            )
        }
    }

    fun getScaledBrands(settings: AppSettings): List<BrandItem> {
        val factor = scaleFactor(settings)
        return SeedData.brands.map { b ->
            b.copy(totalGmvIdr = (b.totalGmvIdr * factor).toLong())
        }
    }

    fun getScaledCreators(settings: AppSettings): List<CreatorItem> {
        val factor = scaleFactor(settings)
        return SeedData.creators.map { c ->
            c.copy(
                gmvIdr = (c.gmvIdr * factor).toLong(),
                unitsSold = (c.unitsSold * factor).toLong(),
                trendSeries = c.trendSeries.map { it * factor }
            )
        }
    }

    fun getScaledVideos(settings: AppSettings): List<VideoAdItem> {
        val factor = scaleFactor(settings)
        return SeedData.videos.map { v ->
            v.copy(
                gmvIdr = (v.gmvIdr * factor).toLong(),
                unitsSold = (v.unitsSold * factor).toLong(),
                views = (v.views * factor.coerceAtLeast(0.25)).toLong()
            )
        }
    }

    fun getScaledLivestreams(settings: AppSettings): List<LivestreamItem> {
        val factor = scaleFactor(settings)
        return SeedData.livestreams.map { l ->
            l.copy(
                gmvIdr = (l.gmvIdr * factor).toLong(),
                unitsSold = (l.unitsSold * factor).toLong(),
                gmvTimeline = l.gmvTimeline.map { it * factor }
            )
        }
    }

    fun getTutorials(): List<TutorialItem> = SeedData.tutorials

    suspend fun toggleFollow(
        targetId: String,
        targetType: FollowTargetType,
        title: String,
        subtitle: String,
        currentlyFollowed: Boolean
    ) {
        if (currentlyFollowed) {
            dao.deleteFollow(targetId, targetType.name)
        } else {
            dao.insertFollow(FollowEntity(targetId, targetType.name, title, subtitle))
        }
    }

    suspend fun savePreset(preset: FilterPresetEntity) = dao.insertPreset(preset)
    suspend fun deletePreset(id: Long) = dao.deletePreset(id)

    suspend fun upsertOutreach(entry: OutreachEntity) = dao.upsertOutreach(entry)
    suspend fun deleteOutreach(creatorId: String) = dao.deleteOutreach(creatorId)

    suspend fun addLiveSchedule(schedule: LiveScheduleEntity) = dao.insertLiveSchedule(schedule)
    suspend fun deleteLiveSchedule(id: Long) = dao.deleteLiveSchedule(id)

    suspend fun addChatMessage(isUser: Boolean, content: String, sourceLabel: String = "TokoPilot Lokal") {
        dao.insertChatMessage(ChatMessageEntity(isUser = isUser, content = content, sourceLabel = sourceLabel))
    }

    suspend fun clearChat() = dao.clearChatMessages()

    suspend fun clearImportedProducts() = dao.clearImportedProducts()

    suspend fun importProductsCsv(csvText: String): Int {
        val parsed = CsvHelper.parseProductsCsv(csvText)
        if (parsed.isNotEmpty()) {
            dao.insertImportedProducts(parsed)
        }
        return parsed.size
    }

    suspend fun insertSyncedProducts(items: List<com.tokodata.analytics.data.local.ImportedProductEntity>) {
        if (items.isNotEmpty()) {
            dao.insertImportedProducts(items)
            prefs.edit().putLong("lastSyncAt", System.currentTimeMillis()).apply()
        }
    }

    fun getLastSyncTime(): Long = prefs.getLong("lastSyncAt", 0L)

    fun exportCsvToCache(fileName: String, content: String): File {
        val dir = File(appContext.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        file.writeText(content)
        return file
    }
}

object CsvHelper {
    fun parseProductsCsv(csvText: String): List<ImportedProductEntity> {
        val lines = csvText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()
        val dataLines = if (
            lines.first().lowercase().contains("nama") ||
            lines.first().lowercase().contains("name") ||
            lines.first().lowercase().contains("gmv")
        ) lines.drop(1) else lines

        return dataLines.mapIndexedNotNull { idx, line ->
            val cols = splitCsvLine(line)
            if (cols.isEmpty() || cols[0].isBlank()) return@mapIndexedNotNull null
            val name = cols.getOrNull(0)?.trim().orEmpty()
            val category = cols.getOrNull(1)?.trim()?.ifBlank { "Rumah Tangga" } ?: "Rumah Tangga"
            val shopName = cols.getOrNull(2)?.trim()?.ifBlank { "Toko Saya" } ?: "Toko Saya"
            val price = parseLongSafe(cols.getOrNull(3), 75_000L)
            val commission = parseDoubleSafe(cols.getOrNull(4), 12.0)
            val gmv = parseLongSafe(cols.getOrNull(5), price * 100L)
            val units = parseLongSafe(cols.getOrNull(6), if (price > 0) gmv / price else 100L)
            val growth = parseDoubleSafe(cols.getOrNull(7), 20.0)
            val rating = parseDoubleSafe(cols.getOrNull(8), 4.8).coerceIn(1.0, 5.0)
            ImportedProductEntity(
                id = "csv_${UUID.randomUUID().toString().take(8)}_$idx",
                name = name,
                categoryL1 = category,
                shopName = shopName,
                priceIdr = price,
                commissionPct = commission,
                gmvIdr = gmv,
                unitsSold = units,
                growthPct = growth,
                rating = rating
            )
        }
    }

    fun productsToCsv(products: List<ProductItem>): String = buildString {
        appendLine("Nama Produk,Kategori,Toko,Harga (IDR),Komisi (%),GMV (IDR),Terjual,Growth (%),Rating,Video %,Live %,Mall %")
        products.forEach { p ->
            appendLine("${esc(p.name)},${esc(p.categoryL1)},${esc(p.shopName)},${p.priceIdr},${p.commissionPct},${p.gmvIdr},${p.unitsSold},${p.growthPct},${p.rating},${p.videoSharePct},${p.liveSharePct},${p.mallSharePct}")
        }
    }

    fun creatorsToCsv(creators: List<CreatorItem>): String = buildString {
        appendLine("Handle,Nama,Niche,Tier,Follower,GMV (IDR),Terjual,Engagement %,Konversi %,GPM (IDR),Email,WhatsApp,Telegram")
        creators.forEach { c ->
            appendLine("${esc(c.handle)},${esc(c.displayName)},${esc(c.niche)},${esc(c.tier)},${c.followerCount},${c.gmvIdr},${c.unitsSold},${c.engagementRatePct},${c.conversionRatePct},${c.gpmIdr},${esc(c.email)},${esc(c.whatsapp)},${esc(c.telegram)}")
        }
    }

    fun shopsToCsv(shops: List<ShopItem>): String = buildString {
        appendLine("Toko,Brand,Kategori,Mall,GMV (IDR),Terjual,Growth %,AOV (IDR),Produk Aktif,Kreator Afiliasi,Kota")
        shops.forEach { s ->
            appendLine("${esc(s.name)},${esc(s.brandName)},${esc(s.mainCategory)},${s.isMallOfficial},${s.gmvIdr},${s.unitsSold},${s.growthPct},${s.avgOrderValueIdr},${s.activeProducts},${s.affiliateCreators},${esc(s.city)}")
        }
    }

    private fun esc(value: String): String =
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else value

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '\"' -> inQuotes = !inQuotes
                (ch == ',' || ch == ';') && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }

    private fun parseLongSafe(raw: String?, fallback: Long): Long {
        if (raw.isNullOrBlank()) return fallback
        val cleaned = raw.replace("[^0-9]".toRegex(), "")
        return cleaned.toLongOrNull() ?: fallback
    }

    private fun parseDoubleSafe(raw: String?, fallback: Double): Double {
        if (raw.isNullOrBlank()) return fallback
        val cleaned = raw.replace("%", "").replace(",", ".").replace("[^0-9.-]".toRegex(), "")
        return cleaned.toDoubleOrNull() ?: fallback
    }

    val sampleCsvTemplate = """
        nama,kategori,toko,harga,komisi,gmv,terjual,growth,rating
        Serum Vitamin C Brightening 20ml,Kecantikan & Perawatan,GlowSaya ID,75000,18,1250000000,16666,48.5,4.9
        Panci Listrik Mini Kos 1.8L,Rumah Tangga,DapurHemat ID,115000,15,980000000,8521,62.1,4.8
    """.trimIndent()
}
