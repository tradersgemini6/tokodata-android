package com.tokodata.analytics

import com.tokodata.analytics.data.model.AppSettings
import com.tokodata.analytics.data.model.ContentTone
import com.tokodata.analytics.data.model.CurrencyOption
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
}
