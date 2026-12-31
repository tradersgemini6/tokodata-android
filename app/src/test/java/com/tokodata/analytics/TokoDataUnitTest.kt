package com.tokodata.analytics

import com.tokodata.analytics.data.model.AppSettings
import com.tokodata.analytics.data.model.ContentTone
import com.tokodata.analytics.data.model.CurrencyOption
import com.tokodata.analytics.data.remote.LiveDataService
import com.tokodata.analytics.data.repository.CsvHelper
import com.tokodata.analytics.data.seed.SeedData
import com.tokodata.analytics.domain.LocalAiEngine
import com.tokodata.analytics.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokoDataUnitTest {

    @Test
    fun csvImportParsesValidTemplateRows() {
        val parsed = CsvHelper.parseProductsCsv(CsvHelper.sampleCsvTemplate)
        assertEquals(2, parsed.size)
        assertEquals("Serum Vitamin C Brightening 20ml", parsed[0].name)
        assertEquals(75000L, parsed[0].priceIdr)
        assertEquals(18.0, parsed[0].commissionPct, 0.01)
        assertEquals(1250000000L, parsed[0].gmvIdr)
    }

    @Test
    fun profitCalculatorReturnsAccurateMetrics() {
        val res = LocalAiEngine.calculateProfit(
            priceIdr = 100_000.0,
            commissionPct = 20.0,
            unitsTarget = 100,
            adCostPerUnitIdr = 5_000.0,
            costOfGoodsIdr = 45_000.0
        )
        assertEquals(10_000_000.0, res.grossRevenue, 0.01)
        assertEquals(2_000_000.0, res.affiliateCommissionTotal, 0.01)
        assertEquals(1_500_000.0, res.affiliateNetProfit, 0.01)
        assertEquals(3_000_000.0, res.sellerNetProfit, 0.01)
        assertEquals(30.0, res.sellerMarginPct, 0.01)
    }

    @Test
    fun localAiEngineRoutesBlueOceanAndCreatorQueries() {
        val settings = AppSettings()
        val blueOcean = LocalAiEngine.answerLocally(
            "rekomendasi kategori blue ocean",
            settings, SeedData.products, SeedData.creators, SeedData.categories,
            SeedData.shops, SeedData.videos, SeedData.livestreams
        )
        assertTrue(blueOcean.contains("Blue Ocean Score"))

        val creator = LocalAiEngine.answerLocally(
            "kreator afiliasi terbaik",
            settings, SeedData.products, SeedData.creators, SeedData.categories,
            SeedData.shops, SeedData.videos, SeedData.livestreams
        )
        assertTrue(creator.contains("GPM"))
    }

    @Test
    fun scriptRewriterAndFormattersWork() {
        val rewritten = LocalAiEngine.rewriteScript(SeedData.videos.first(), ContentTone.POV)
        assertTrue(rewritten.contains("POV"))
        assertTrue(Formatters.formatMoneyCompact(1_500_000_000.0, CurrencyOption.IDR).contains("M"))
        assertTrue(Formatters.formatMoneyCompact(16_000_000.0, CurrencyOption.USD).contains("$"))
    }

    @Test
    fun productsExportCsvContainsHeaderAndRows() {
        val csv = CsvHelper.productsToCsv(SeedData.products.take(3))
        val lines = csv.trim().lines()
        assertEquals(4, lines.size)
        assertTrue(lines.first().contains("Nama Produk"))
    }

    @Test
    fun googleTrendsRssParserExtractsItemsAndNews() {
        val xml = """
            <rss version="2.0" xmlns:ht="https://trends.google.com/trending/rss">
              <channel>
                <item>
                  <title>tumbler viral</title>
                  <ht:approx_traffic>10000+</ht:approx_traffic>
                  <pubDate>Thu, 31 Dec 2026 04:00:00 -0800</pubDate>
                  <ht:picture_source>Kompas</ht:picture_source>
                  <ht:news_item>
                    <ht:news_item_title>Tren Tumbler Stainless 2026</ht:news_item_title>
                    <ht:news_item_source>Kompas</ht:news_item_source>
                    <ht:news_item_url>https://example.com/berita</ht:news_item_url>
                  </ht:news_item>
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val items = LiveDataService.parseGoogleTrendsRss(xml)
        assertEquals(1, items.size)
        assertEquals("tumbler viral", items[0].title)
        assertEquals("10000+", items[0].approxTraffic)
        assertEquals(1, items[0].newsItems.size)
        assertEquals("Kompas", items[0].newsItems[0].source)
    }

    @Test
    fun customJsonProductsParserHandlesObjectAndArray() {
        val json = """
            {"products":[{"nama":"Serum Glow","kategori":"Kecantikan & Perawatan","toko":"Toko A","harga":85000,"komisi":17.5,"gmv":850000000,"terjual":10000,"growth":45,"rating":4.9}]}
        """.trimIndent()
        val parsed = LiveDataService.parseProductsJson(json)
        assertEquals(1, parsed.size)
        assertEquals("Serum Glow", parsed[0].name)
        assertEquals(85000L, parsed[0].priceIdr)
        assertEquals(17.5, parsed[0].commissionPct, 0.01)
    }
}
