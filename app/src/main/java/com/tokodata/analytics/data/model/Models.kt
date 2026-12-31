package com.tokodata.analytics.data.model

enum class Market(
    val code: String,
    val labelId: String,
    val labelEn: String,
    val flag: String,
    val gmvScale: Double
) {
    ID("ID", "Indonesia", "Indonesia", "🇮🇩", 1.0),
    MY("MY", "Malaysia", "Malaysia", "🇲🇾", 0.38),
    TH("TH", "Thailand", "Thailand", "🇹🇭", 0.62),
    VN("VN", "Vietnam", "Vietnam", "🇻🇳", 0.54),
    PH("PH", "Filipina", "Philippines", "🇵🇭", 0.33),
    SG("SG", "Singapura", "Singapore", "🇸🇬", 0.25),
    US("US", "Amerika", "United States", "🇺🇸", 2.4),
    UK("UK", "Inggris", "United Kingdom", "🇬🇧", 0.95)
}

enum class PlatformFilter(val labelId: String, val labelEn: String, val factor: Double) {
    ALL("Semua", "All", 1.0),
    TIKTOK_SHOP("TikTok Shop", "TikTok Shop", 0.72),
    SHOPEE("Shopee", "Shopee", 0.18),
    TOKOPEDIA("Tokopedia", "Tokopedia", 0.10)
}

enum class DateRange(val days: Int, val labelId: String, val labelEn: String, val scale: Double) {
    D7(7, "7 Hari", "7 Days", 0.27),
    D14(14, "14 Hari", "14 Days", 0.51),
    D30(30, "30 Hari", "30 Days", 1.0),
    D90(90, "90 Hari", "90 Days", 2.85),
    D180(180, "180 Hari", "180 Days", 5.4)
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val rateFromIdr: Double,
    val label: String
) {
    IDR("IDR", "Rp", 1.0, "IDR (Rp)"),
    USD("USD", "$", 1.0 / 16000.0, "USD ($)"),
    MYR("MYR", "RM", 1.0 / 3600.0, "MYR (RM)"),
    SGD("SGD", "S$", 1.0 / 12000.0, "SGD (S$)"),
    THB("THB", "฿", 1.0 / 460.0, "THB (฿)"),
    GBP("GBP", "£", 1.0 / 20200.0, "GBP (£)")
}

enum class AppLanguage(val code: String, val label: String) {
    ID("id", "Bahasa Indonesia"),
    EN("en", "English")
}

enum class ThemeMode(val labelId: String, val labelEn: String) {
    SYSTEM("Ikuti Sistem", "System"),
    LIGHT("Terang", "Light"),
    DARK("Gelap", "Dark")
}

enum class ChannelType(val labelId: String, val labelEn: String) {
    VIDEO("Video", "Video"),
    LIVE("Live", "LIVE"),
    MALL("Kartu Produk", "Product Card")
}

enum class FollowTargetType {
    PRODUCT, CREATOR, SHOP
}

enum class OutreachStatus(val labelId: String, val labelEn: String, val colorHex: Long) {
    SAVED("Tersimpan", "Saved", 0xFF64748B),
    CONTACTED("Dihubungi", "Contacted", 0xFF2563EB),
    SAMPLE_SENT("Kirim Sampel", "Sample Sent", 0xFFF59E0B),
    POSTED("Sudah Tayang", "Posted", 0xFF8B5CF6),
    DEAL("Deal / Aktif", "Closed Deal", 0xFF10B981)
}

enum class ProductSort(val labelId: String, val labelEn: String) {
    GMV("GMV Tertinggi", "Highest GMV"),
    UNITS("Terjual", "Units Sold"),
    GROWTH("Pertumbuhan", "Growth %"),
    COMMISSION("Komisi %", "Commission %"),
    RATING("Rating", "Rating")
}

enum class CreatorSort(val labelId: String, val labelEn: String) {
    GMV("GMV Tertinggi", "Highest GMV"),
    FOLLOWERS("Follower", "Followers"),
    CONVERSION("Konversi", "Conversion"),
    ENGAGEMENT("Engagement", "Engagement"),
    GPM("GPM", "GPM")
}

enum class VideoSort(val labelId: String, val labelEn: String) {
    GMV("GMV Tertinggi", "Highest GMV"),
    VIEWS("Views", "Views"),
    ROAS("ROAS", "ROAS"),
    UNITS("Terjual", "Units Sold")
}

enum class LiveSort(val labelId: String, val labelEn: String) {
    GMV("GMV Tertinggi", "Highest GMV"),
    PEAK("Peak Viewers", "Peak Viewers"),
    GPM("GPM", "GPM"),
    UNITS("Terjual", "Units Sold")
}

enum class ContentTone(val labelId: String, val labelEn: String) {
    HARD_SELL("Hard-Selling", "Hard-Selling"),
    STORY("Storytelling", "Storytelling"),
    EDU("Edukasi / Problem-Solution", "Educational"),
    POV("Humor / POV", "Humor / POV")
}

data class ReviewInsight(
    val positivePct: Int,
    val neutralPct: Int,
    val negativePct: Int,
    val praises: List<String>,
    val complaints: List<String>,
    val questions: List<String>
)

data class ProductItem(
    val id: String,
    val name: String,
    val categoryL1: String,
    val categoryL2: String,
    val categoryL3: String,
    val shopId: String,
    val shopName: String,
    val brandName: String,
    val priceIdr: Long,
    val originalPriceIdr: Long,
    val commissionPct: Double,
    val gmvIdr: Long,
    val unitsSold: Long,
    val growthPct: Double,
    val rating: Double,
    val reviewCount: Int,
    val videoSharePct: Int,
    val liveSharePct: Int,
    val mallSharePct: Int,
    val creatorCount: Int,
    val videoCount: Int,
    val liveCount: Int,
    val dailyGmvSeries: List<Double>,
    val accentHex: Long,
    val iconCode: String,
    val badge: String?,
    val aiSummary: String,
    val sellingPoints: List<String>,
    val targetAudience: String,
    val reviewInsight: ReviewInsight,
    val isImported: Boolean = false
)

data class CategoryItem(
    val id: String,
    val name: String,
    val level: Int, // 1, 2, or 3
    val parentName: String?,
    val gmvIdr: Long,
    val unitsSold: Long,
    val growthPct: Double,
    val productCount: Int,
    val shopCount: Int,
    val creatorCount: Int,
    val cr5ConcentrationPct: Int, // lower = more blue ocean
    val blueOceanScore: Int, // 1..100
    val videoSharePct: Int,
    val liveSharePct: Int,
    val mallSharePct: Int,
    val trendSeries: List<Double>,
    val accentHex: Long
)

data class ShopItem(
    val id: String,
    val name: String,
    val brandName: String,
    val mainCategory: String,
    val isMallOfficial: Boolean,
    val gmvIdr: Long,
    val unitsSold: Long,
    val growthPct: Double,
    val avgOrderValueIdr: Long,
    val activeProducts: Int,
    val affiliateCreators: Int,
    val rating: Double,
    val videoSharePct: Int,
    val liveSharePct: Int,
    val mallSharePct: Int,
    val city: String,
    val trendSeries: List<Double>,
    val accentHex: Long
)

data class BrandItem(
    val id: String,
    val name: String,
    val category: String,
    val shopIds: List<String>,
    val totalGmvIdr: Long,
    val growthPct: Double,
    val marketSharePct: Double,
    val skuCount: Int,
    val creatorCount: Int,
    val positioning: String,
    val accentHex: Long
)

data class AudienceDemo(
    val femalePct: Int,
    val malePct: Int,
    val ageDistribution: List<Pair<String, Int>>,
    val topCities: List<Pair<String, Int>>,
    val aiFitSummary: String
)

data class CreatorItem(
    val id: String,
    val handle: String,
    val displayName: String,
    val niche: String,
    val followerCount: Long,
    val tier: String, // Nano, Micro, Macro, Mega
    val contentFocus: String, // Video, Live, Hybrid
    val gmvIdr: Long,
    val unitsSold: Long,
    val growthPct: Double,
    val engagementRatePct: Double,
    val conversionRatePct: Double,
    val gpmIdr: Long, // GMV per 1000 views
    val avgViews: Long,
    val videoCount: Int,
    val liveCount: Int,
    val promotedProductIds: List<String>,
    val partnerShopIds: List<String>,
    val email: String,
    val whatsapp: String,
    val telegram: String,
    val audienceDemo: AudienceDemo,
    val trendSeries: List<Double>,
    val accentHex: Long
)

data class ScriptSegment(
    val timeRange: String,
    val phase: String,
    val text: String
)

data class VideoAdItem(
    val id: String,
    val title: String,
    val creatorId: String,
    val creatorHandle: String,
    val productId: String,
    val productName: String,
    val category: String,
    val durationSec: Int,
    val isPaidAd: Boolean,
    val views: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val gmvIdr: Long,
    val unitsSold: Long,
    val gpmIdr: Long,
    val roas: Double, // 0 if organic
    val ctrPct: Double,
    val adSpendEstIdr: Long,
    val publishedAgoDays: Int,
    val scriptSegments: List<ScriptSegment>,
    val hookScore: Int,
    val accentHex: Long
)

data class KeyMoment(
    val minuteMark: Int,
    val label: String,
    val viewers: Int,
    val gmvSpikeIdr: Long
)

data class LivestreamItem(
    val id: String,
    val title: String,
    val creatorId: String,
    val creatorHandle: String,
    val shopId: String,
    val shopName: String,
    val category: String,
    val productSource: String, // "Toko Sendiri" or "Afiliasi"
    val startTimeLabel: String,
    val durationMinutes: Int,
    val peakViewers: Int,
    val avgViewers: Int,
    val totalViews: Long,
    val gmvIdr: Long,
    val unitsSold: Long,
    val gpmIdr: Long,
    val conversionPct: Double,
    val avgWatchSec: Int,
    val promotedProductIds: List<String>,
    val viewerTimeline: List<Int>,
    val gmvTimeline: List<Double>,
    val keyMoments: List<KeyMoment>,
    val hostTips: String,
    val accentHex: Long
)

data class AppSettings(
    val market: Market = Market.ID,
    val platform: PlatformFilter = PlatformFilter.ALL,
    val dateRange: DateRange = DateRange.D30,
    val currency: CurrencyOption = CurrencyOption.IDR,
    val language: AppLanguage = AppLanguage.ID,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val customApiUrl: String = "",
    val geminiApiKey: String = ""
)

data class ProductFilterState(
    val query: String = "",
    val categoryL1: String = "Semua",
    val categoryL2: String = "Semua",
    val minCommission: Double = 0.0,
    val maxPriceIdr: Long = 0L, // 0 means no limit
    val minGrowth: Double = -100.0,
    val channelFilter: String = "Semua", // Semua, Video, Live, Kartu Produk
    val sort: ProductSort = ProductSort.GMV
)

data class TutorialItem(
    val id: String,
    val title: String,
    val duration: String,
    val level: String,
    val summary: String,
    val steps: List<String>
)
