package com.tokodata.analytics.domain

import com.tokodata.analytics.data.model.AppSettings
import com.tokodata.analytics.data.model.CategoryItem
import com.tokodata.analytics.data.model.ContentTone
import com.tokodata.analytics.data.model.CreatorItem
import com.tokodata.analytics.data.model.LivestreamItem
import com.tokodata.analytics.data.model.ProductItem
import com.tokodata.analytics.data.model.ShopItem
import com.tokodata.analytics.data.model.VideoAdItem
import com.tokodata.analytics.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object LocalAiEngine {

    suspend fun answerQuestion(
        prompt: String,
        settings: AppSettings,
        products: List<ProductItem>,
        creators: List<CreatorItem>,
        categories: List<CategoryItem>,
        shops: List<ShopItem>,
        videos: List<VideoAdItem>,
        lives: List<LivestreamItem>
    ): Pair<String, String> {
        val apiKey = settings.geminiApiKey.trim()
        if (apiKey.isNotEmpty()) {
            val remote = callGeminiOptional(apiKey, prompt, settings, products, categories, creators)
            if (remote != null) return remote to "Gemini AI (Kunci Pengguna)"
        }
        return answerLocally(prompt, settings, products, creators, categories, shops, videos, lives) to "TokoPilot Lokal (Gratis)"
    }

    fun answerLocally(
        prompt: String,
        settings: AppSettings,
        products: List<ProductItem>,
        creators: List<CreatorItem>,
        categories: List<CategoryItem>,
        shops: List<ShopItem>,
        videos: List<VideoAdItem>,
        lives: List<LivestreamItem>
    ): String {
        val q = prompt.lowercase()
        val cur = settings.currency
        val periodLabel = settings.dateRange.labelId

        return when {
            q.contains("blue ocean") || q.contains("peluang") || q.contains("kategori") -> {
                val topCats = categories.sortedByDescending { it.blueOceanScore }.take(3)
                buildString {
                    appendLine("📊 Analisis Peluang Blue Ocean (${settings.market.labelId}, $periodLabel):")
                    appendLine()
                    topCats.forEachIndexed { idx, c ->
                        appendLine("${idx + 1}. ${c.name} (Level L${c.level})")
                        appendLine("   • Blue Ocean Score: ${c.blueOceanScore}/100 | CR5: ${c.cr5ConcentrationPct}%")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur)} (${Formatters.formatGrowth(c.growthPct)})")
                        appendLine("   • Kanal dominan: Video ${c.videoSharePct}% / Live ${c.liveSharePct}%")
                    }
                    appendLine()
                    append("💡 Rekomendasi: Fokus masuk ke sub-kategori dengan skor >85 & CR5 <28% karena pemain besar belum mendominasi.")
                }
            }

            q.contains("kreator") || q.contains("affiliate") || q.contains("afiliasi") || q.contains("endorse") -> {
                val bestRoi = creators.sortedByDescending { it.gpmIdr }.take(3)
                val bestConv = creators.maxByOrNull { it.conversionRatePct }
                buildString {
                    appendLine("🤝 Rekomendasi Kreator ROI Tertinggi ($periodLabel):")
                    appendLine()
                    bestRoi.forEachIndexed { idx, c ->
                        appendLine("${idx + 1}. ${c.handle} (${c.tier} • ${c.niche})")
                        appendLine("   • GPM: ${Formatters.formatMoneyCompact(c.gpmIdr.toDouble(), cur)} | Konversi: ${c.conversionRatePct}%")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur)} | ER: ${c.engagementRatePct}%")
                    }
                    if (bestConv != null) {
                        appendLine()
                        append("💡 Hidden Gem Konversi: ${bestConv.handle} (${bestConv.tier}) punya konversi tertinggi ${bestConv.conversionRatePct}%. Gunakan fitur AfiliasiBoost untuk kirim pesan kolaborasi!")
                    }
                }
            }

            q.contains("video") || q.contains("hook") || q.contains("skrip") || q.contains("konten") || q.contains("iklan") || q.contains("ads") -> {
                val topVids = videos.sortedByDescending { it.gmvIdr }.take(3)
                buildString {
                    appendLine("🎬 Pola Video & Iklan Berperforma Tinggi:")
                    appendLine()
                    topVids.forEachIndexed { idx, v ->
                        val type = if (v.isPaidAd) "Iklan (ROAS ${v.roas}x)" else "Organik Viral"
                        appendLine("${idx + 1}. ${v.title}")
                        appendLine("   • $type | Hook Score: ${v.hookScore}/100 | CTR: ${v.ctrPct}%")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(v.gmvIdr.toDouble(), cur)} | Views: ${Formatters.formatCountCompact(v.views)}")
                    }
                    appendLine()
                    append("💡 Rumus Hook 3 Detik Terbaik: Demo hasil langsung (UV camera / ASMR suara kriuk / tes ekstrem) → sebutkan masalah utama → CTA keranjang kuning.")
                }
            }

            q.contains("live") || q.contains("streaming") || q.contains("host") -> {
                val topLives = lives.sortedByDescending { it.gmvIdr }.take(3)
                buildString {
                    appendLine("📡 Ringkasan Performa Livestream Teratas:")
                    appendLine()
                    topLives.forEachIndexed { idx, l ->
                        appendLine("${idx + 1}. ${l.creatorHandle} — ${l.title}")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(l.gmvIdr.toDouble(), cur)} | Peak: ${Formatters.formatCountCompact(l.peakViewers.toLong())} penonton")
                        appendLine("   • Konversi: ${l.conversionPct}% | GPM: ${Formatters.formatMoneyCompact(l.gpmIdr.toDouble(), cur)}")
                    }
                    appendLine()
                    append("💡 Tips Jam Emas: 11:45–13:30 WIB untuk F&B dan 19:00–22:00 WIB untuk Fashion & Beauty.")
                }
            }

            q.contains("toko") || q.contains("kompetitor") || q.contains("brand") -> {
                val topShops = shops.sortedByDescending { it.gmvIdr }.take(3)
                buildString {
                    appendLine("🏪 Top Toko & Strategi Kompetitor ($periodLabel):")
                    appendLine()
                    topShops.forEachIndexed { idx, s ->
                        appendLine("${idx + 1}. ${s.name} (${s.mainCategory})")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(s.gmvIdr.toDouble(), cur)} (${Formatters.formatGrowth(s.growthPct)})")
                        appendLine("   • Bauran kanal: Video ${s.videoSharePct}% | Live ${s.liveSharePct}% | Mall ${s.mallSharePct}%")
                        appendLine("   • Kreator afiliasi aktif: ${s.affiliateCreators}")
                    }
                    appendLine()
                    append("💡 Gunakan menu Toko & Brand > Bandingkan untuk melihat perbandingan 2 kompetitor secara berdampingan.")
                }
            }

            q.contains("komisi") || q.contains("cuan") || q.contains("margin") -> {
                val highCom = products.sortedByDescending { it.commissionPct * it.priceIdr }.take(3)
                buildString {
                    appendLine("💰 Produk Estimasi Komisi per Checkout Tertinggi:")
                    appendLine()
                    highCom.forEachIndexed { idx, p ->
                        val comRp = p.priceIdr * (p.commissionPct / 100.0)
                        appendLine("${idx + 1}. ${p.name}")
                        appendLine("   • Komisi: ${p.commissionPct}% ≈ ${Formatters.formatMoneyFull(comRp, cur)}/pcs")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur)} | Terjual: ${Formatters.formatCountCompact(p.unitsSold)}")
                    }
                    appendLine()
                    append("💡 Buka Detail Produk > Kalkulator Komisi untuk simulasi profit bersih setelah biaya iklan.")
                }
            }

            else -> {
                val topProducts = products.sortedByDescending { it.gmvIdr }.take(3)
                val fastest = products.maxByOrNull { it.growthPct }
                val totalGmv = products.sumOf { it.gmvIdr.toDouble() }
                buildString {
                    appendLine("📈 Ringkasan Pasar ${settings.market.labelId} ($periodLabel):")
                    appendLine("Total GMV sampel terpantau: ${Formatters.formatMoneyCompact(totalGmv, cur)} (${products.size} produk).")
                    appendLine()
                    appendLine("🏆 Top 3 Produk Winning:")
                    topProducts.forEachIndexed { idx, p ->
                        appendLine("${idx + 1}. ${p.name}")
                        appendLine("   • GMV: ${Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur)} (${Formatters.formatGrowth(p.growthPct)}) | Komisi: ${p.commissionPct}%")
                    }
                    if (fastest != null) {
                        appendLine()
                        appendLine("🚀 Pertumbuhan Tercepat: ${fastest.name} (${Formatters.formatGrowth(fastest.growthPct)})")
                    }
                    appendLine()
                    append("Coba tanyakan: \"kategori blue ocean\", \"kreator ROI tinggi\", \"produk komisi terbesar\", \"pola video viral\", atau \"tips livestream\".")
                }
            }
        }
    }

    fun rewriteScript(video: VideoAdItem, tone: ContentTone): String {
        val hook = when (tone) {
            ContentTone.HARD_SELL -> "PROMO TERBATAS! Produk ${video.productName} lagi diserbu ${Formatters.formatCountCompact(video.unitsSold)} pembeli!"
            ContentTone.STORY -> "Awalnya aku skeptis banget sama ${video.productName}, sampai akhirnya kejadian ini bikin aku nyesel nggak beli dari dulu..."
            ContentTone.EDU -> "Banyak orang salah pilih sebelum tahu 1 fakta penting ini tentang ${video.category}."
            ContentTone.POV -> "POV: Kamu iseng checkout ${video.productName} pas tengah malam, besoknya langsung dipuji semua orang!"
        }
        val body = when (tone) {
            ContentTone.HARD_SELL -> "Sudah terbukti tembus GMV ${Formatters.formatMoneyCompact(video.gmvIdr.toDouble())}! Kualitasnya jelas di atas harganya dan stok varian terlaris sisa sedikit."
            ContentTone.STORY -> "Selama seminggu aku pakai rutin setiap hari. Masalah yang tadinya bikin ribet akhirnya beres jauh lebih cepat tanpa keluar biaya mahal."
            ContentTone.EDU -> "Kuncinya ada pada performa & detail pemakaian. Lihat perbandingan langsungnya di video ini supaya kamu nggak buang uang untuk produk yang salah."
            ContentTone.POV -> "Teman sekantor sampai nanya link-nya berkali-kali. Serius, worth it banget dibanding harga aslinya!"
        }
        val cta = when (tone) {
            ContentTone.HARD_SELL -> "Jangan tunda! Klik keranjang kuning SEKARANG sebelum voucher habis!"
            ContentTone.STORY -> "Kalau kamu punya masalah yang sama, aku taruh link produk resminya di keranjang kuning ya."
            ContentTone.EDU -> "Save video ini biar nggak lupa, dan cek detail spesifikasi lengkapnya di keranjang kuning."
            ContentTone.POV -> "Mumpung masih harga promo, gas klik keranjang kuning sebelum kehabisan warna favorit!"
        }
        return buildString {
            appendLine("✨ Hasil Rewrite AI — Gaya: ${tone.labelId}")
            appendLine("Produk: ${video.productName}")
            appendLine()
            appendLine("⏱ [0-3d] HOOK:")
            appendLine(hook)
            appendLine()
            appendLine("⏱ [3-18d] ISI & DEMO:")
            appendLine(body)
            appendLine()
            appendLine("⏱ [18-28d] CTA:")
            appendLine(cta)
            appendLine()
            append("💡 Skor Hook Prediksi: ${(video.hookScore + if (tone == ContentTone.POV || tone == ContentTone.HARD_SELL) 2 else 1).coerceAtMost(99)}/100")
        }
    }

    fun generateClipScript(product: ProductItem, tone: ContentTone): String {
        val usp = product.sellingPoints.take(3).joinToString("\n• ", prefix = "• ")
        val price = Formatters.formatMoneyFull(product.priceIdr.toDouble())
        val com = Formatters.formatMoneyFull(product.priceIdr * (product.commissionPct / 100.0))
        return buildString {
            appendLine("🎬 SkripClip Studio — ${tone.labelId}")
            appendLine("Produk: ${product.name}")
            appendLine("Harga: $price | Est. Komisi: $com (${product.commissionPct}%)")
            appendLine()
            appendLine("🔥 3 Variasi Hook 3 Detik Pertama:")
            appendLine("1. \"Jangan checkout ${product.categoryL2} sebelum lihat demo ${product.brandName} ini!\"")
            appendLine("2. \"Modal $price tapi rasanya kayak produk 3x lipat lebih mahal?\"")
            appendLine("3. \"Rating ${product.rating} dari ${Formatters.formatCountCompact(product.reviewCount.toLong())} ulasan — beneran sebagus itu?\"")
            appendLine()
            appendLine("📝 Outline Skrip (25–30 detik):")
            appendLine("[0–3d] Tampilkan hasil akhir produk secara close-up + salah satu hook di atas.")
            appendLine("[3–12d] Angkat keluhan umum pembeli & perlihatkan bukti kualitas:")
            appendLine(usp)
            appendLine("[12–22d] Tunjukkan tekstur/penggunaan nyata + teks layar harga promo $price.")
            appendLine("[22–28d] CTA: \"Klik keranjang kuning sekarang mumpung promo & stok masih lengkap!\"")
            appendLine()
            appendLine("#Caption: Wajib punya buat ${product.targetAudience.substringBefore(".")} #tiktokshopindonesia #rekomendasi #racuntiktok #${product.brandName.lowercase().replace(" ", "")}")
        }
    }

    fun generateOutreachMessage(creator: CreatorItem, product: ProductItem, commissionOverride: Double): String {
        return """
            Halo Kak ${creator.displayName} (${creator.handle})! 👋

            Kami dari tim ${product.shopName} sangat terkesan dengan performa konten Kakak di niche ${creator.niche} (ER ${creator.engagementRatePct}% & konversi ${creator.conversionRatePct}%).

            Kami ingin mengundang Kakak berkolaborasi untuk produk best-seller kami:
            ✨ ${product.name}
            💰 Harga: ${Formatters.formatMoneyFull(product.priceIdr.toDouble())}
            🎁 Komisi Afiliasi Spesial: ${commissionOverride}% (di atas rata-rata!)
            📦 Gratis sampel produk untuk review jujur

            Apakah Kakak bersedia kami kirimkan sampel minggu ini? Boleh balas alamat pengiriman atau jadwal diskusi singkat ya Kak. Terima kasih! 🙏
        """.trimIndent()
    }

    fun calculateProfit(
        priceIdr: Double,
        commissionPct: Double,
        unitsTarget: Int,
        adCostPerUnitIdr: Double,
        costOfGoodsIdr: Double
    ): ProfitResult {
        val grossRevenue = priceIdr * unitsTarget
        val affiliateCommissionTotal = grossRevenue * (commissionPct / 100.0)
        val totalAdCost = adCostPerUnitIdr * unitsTarget
        val totalCogs = costOfGoodsIdr * unitsTarget
        val affiliateNetProfit = affiliateCommissionTotal - totalAdCost
        val sellerNetProfit = grossRevenue - affiliateCommissionTotal - totalAdCost - totalCogs
        val sellerMarginPct = if (grossRevenue > 0) (sellerNetProfit / grossRevenue) * 100.0 else 0.0
        val affiliateRoas = if (totalAdCost > 0) affiliateCommissionTotal / totalAdCost else 0.0
        return ProfitResult(
            grossRevenue = grossRevenue,
            affiliateCommissionTotal = affiliateCommissionTotal,
            affiliateNetProfit = affiliateNetProfit,
            sellerNetProfit = sellerNetProfit,
            sellerMarginPct = sellerMarginPct,
            affiliateRoas = affiliateRoas
        )
    }

    data class ProfitResult(
        val grossRevenue: Double,
        val affiliateCommissionTotal: Double,
        val affiliateNetProfit: Double,
        val sellerNetProfit: Double,
        val sellerMarginPct: Double,
        val affiliateRoas: Double
    )

    private suspend fun callGeminiOptional(
        apiKey: String,
        prompt: String,
        settings: AppSettings,
        products: List<ProductItem>,
        categories: List<CategoryItem>,
        creators: List<CreatorItem>
    ): String? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
            val contextSummary = buildString {
                appendLine("Pasar: ${settings.market.labelId}, Periode: ${settings.dateRange.labelId}")
                appendLine("Top Produk: " + products.take(5).joinToString("; ") { "${it.name} (GMV Rp${it.gmvIdr}, komisi ${it.commissionPct}%, growth ${it.growthPct}%)" })
                appendLine("Top Kategori: " + categories.take(5).joinToString("; ") { "${it.name} (BlueOcean ${it.blueOceanScore}, CR5 ${it.cr5ConcentrationPct}%)" })
                appendLine("Top Kreator: " + creators.take(5).joinToString("; ") { "${it.handle} (GMV Rp${it.gmvIdr}, conv ${it.conversionRatePct}%)" })
            }
            val body = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put(
                                    "text",
                                    "Kamu adalah TokoPilot, analis e-commerce TikTok Shop berbahasa Indonesia. Jawab singkat, tajam, dan berbasis data berikut:\n$contextSummary\nPertanyaan pengguna: $prompt"
                                )
                            )
                        )
                    )
                )
            }
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 12000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode in 200..299) {
                val resp = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                val json = JSONObject(resp)
                json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    ?.takeIf { it.isNotBlank() }
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
