package com.tokodata.analytics.data.seed

import com.tokodata.analytics.data.model.AudienceDemo
import com.tokodata.analytics.data.model.BrandItem
import com.tokodata.analytics.data.model.CategoryItem
import com.tokodata.analytics.data.model.CreatorItem
import com.tokodata.analytics.data.model.KeyMoment
import com.tokodata.analytics.data.model.LivestreamItem
import com.tokodata.analytics.data.model.ProductItem
import com.tokodata.analytics.data.model.ReviewInsight
import com.tokodata.analytics.data.model.ScriptSegment
import com.tokodata.analytics.data.model.ShopItem
import com.tokodata.analytics.data.model.TutorialItem
import com.tokodata.analytics.data.model.VideoAdItem

object SeedData {

    val categoriesL1 = listOf(
        "Semua",
        "Kecantikan & Perawatan",
        "Fashion Muslim & Wanita",
        "Rumah Tangga",
        "Elektronik & Gadget",
        "Ibu & Bayi",
        "Makanan & Minuman",
        "Kesehatan"
    )

    val shops: List<ShopItem> = listOf(
        ShopItem(
            id = "s1", name = "LuminGlow Official ID", brandName = "LuminGlow",
            mainCategory = "Kecantikan & Perawatan", isMallOfficial = true,
            gmvIdr = 18_400_000_000L, unitsSold = 192_000, growthPct = 42.6,
            avgOrderValueIdr = 95_800, activeProducts = 48, affiliateCreators = 3_420,
            rating = 4.9, videoSharePct = 52, liveSharePct = 36, mallSharePct = 12,
            city = "Jakarta Barat", trendSeries = listOf(12.0, 14.0, 13.5, 16.0, 18.2, 21.0, 24.5, 23.0, 26.8),
            accentHex = 0xFFEC4899
        ),
        ShopItem(
            id = "s2", name = "AeraSkin Store", brandName = "AeraSkin",
            mainCategory = "Kecantikan & Perawatan", isMallOfficial = true,
            gmvIdr = 14_200_000_000L, unitsSold = 165_000, growthPct = 31.2,
            avgOrderValueIdr = 86_000, activeProducts = 34, affiliateCreators = 2_890,
            rating = 4.8, videoSharePct = 45, liveSharePct = 44, mallSharePct = 11,
            city = "Tangerang", trendSeries = listOf(10.0, 11.2, 12.1, 13.4, 13.0, 14.8, 16.2, 17.5, 18.1),
            accentHex = 0xFFF43F5E
        ),
        ShopItem(
            id = "s3", name = "ModestaHijab Official", brandName = "Modesta",
            mainCategory = "Fashion Muslim & Wanita", isMallOfficial = true,
            gmvIdr = 12_900_000_000L, unitsSold = 118_000, growthPct = 28.4,
            avgOrderValueIdr = 109_300, activeProducts = 112, affiliateCreators = 1_960,
            rating = 4.9, videoSharePct = 34, liveSharePct = 56, mallSharePct = 10,
            city = "Bandung", trendSeries = listOf(9.5, 10.1, 10.8, 11.6, 13.2, 12.9, 14.0, 15.1, 16.2),
            accentHex = 0xFF8B5CF6
        ),
        ShopItem(
            id = "s4", name = "HydroFlasky Indonesia", brandName = "HydroFlasky",
            mainCategory = "Rumah Tangga", isMallOfficial = true,
            gmvIdr = 11_100_000_000L, unitsSold = 89_500, growthPct = 68.5,
            avgOrderValueIdr = 124_000, activeProducts = 29, affiliateCreators = 4_120,
            rating = 4.9, videoSharePct = 66, liveSharePct = 22, mallSharePct = 12,
            city = "Surabaya", trendSeries = listOf(4.2, 5.1, 6.4, 8.0, 9.5, 12.1, 13.9, 16.4, 18.8),
            accentHex = 0xFF0EA5E9
        ),
        ShopItem(
            id = "s5", name = "SoundPulse Audio ID", brandName = "SoundPulse",
            mainCategory = "Elektronik & Gadget", isMallOfficial = true,
            gmvIdr = 15_600_000_000L, unitsSold = 74_200, growthPct = 24.1,
            avgOrderValueIdr = 210_200, activeProducts = 41, affiliateCreators = 2_310,
            rating = 4.8, videoSharePct = 58, liveSharePct = 27, mallSharePct = 15,
            city = "Jakarta Utara", trendSeries = listOf(12.4, 12.8, 13.5, 13.1, 14.2, 14.9, 15.4, 16.0, 17.3),
            accentHex = 0xFF2563EB
        ),
        ShopItem(
            id = "s6", name = "KaryaDapur Home", brandName = "KaryaDapur",
            mainCategory = "Rumah Tangga", isMallOfficial = false,
            gmvIdr = 7_850_000_000L, unitsSold = 96_000, growthPct = 51.3,
            avgOrderValueIdr = 81_700, activeProducts = 63, affiliateCreators = 1_540,
            rating = 4.7, videoSharePct = 61, liveSharePct = 28, mallSharePct = 11,
            city = "Bekasi", trendSeries = listOf(5.0, 5.6, 6.1, 7.0, 7.4, 8.2, 9.0, 9.8, 11.2),
            accentHex = 0xFF10B981
        ),
        ShopItem(
            id = "s7", name = "NusaBaby Care Official", brandName = "NusaBaby",
            mainCategory = "Ibu & Bayi", isMallOfficial = true,
            gmvIdr = 9_400_000_000L, unitsSold = 112_000, growthPct = 19.7,
            avgOrderValueIdr = 83_900, activeProducts = 52, affiliateCreators = 1_280,
            rating = 4.9, videoSharePct = 39, liveSharePct = 43, mallSharePct = 18,
            city = "Jakarta Timur", trendSeries = listOf(8.0, 8.4, 8.2, 8.9, 9.1, 9.4, 9.7, 10.1, 10.5),
            accentHex = 0xFFF59E0B
        ),
        ShopItem(
            id = "s8", name = "RasaNusantara Snacks", brandName = "RasaNusantara",
            mainCategory = "Makanan & Minuman", isMallOfficial = false,
            gmvIdr = 6_200_000_000L, unitsSold = 178_000, growthPct = 74.2,
            avgOrderValueIdr = 34_800, activeProducts = 24, affiliateCreators = 5_100,
            rating = 4.8, videoSharePct = 55, liveSharePct = 37, mallSharePct = 8,
            city = "Malang", trendSeries = listOf(2.5, 3.1, 3.8, 4.9, 5.5, 6.4, 7.8, 9.1, 10.9),
            accentHex = 0xFFF97316
        ),
        ShopItem(
            id = "s9", name = "FitVital Wellness", brandName = "FitVital",
            mainCategory = "Kesehatan", isMallOfficial = true,
            gmvIdr = 8_750_000_000L, unitsSold = 67_000, growthPct = 36.8,
            avgOrderValueIdr = 130_500, activeProducts = 27, affiliateCreators = 1_710,
            rating = 4.8, videoSharePct = 48, liveSharePct = 35, mallSharePct = 17,
            city = "Jakarta Selatan", trendSeries = listOf(6.1, 6.5, 7.0, 7.2, 8.0, 8.6, 9.3, 9.9, 10.8),
            accentHex = 0xFF14B8A6
        ),
        ShopItem(
            id = "s10", name = "Modesta Outlet Bandung", brandName = "Modesta",
            mainCategory = "Fashion Muslim & Wanita", isMallOfficial = false,
            gmvIdr = 4_300_000_000L, unitsSold = 58_000, growthPct = 22.1,
            avgOrderValueIdr = 74_100, activeProducts = 85, affiliateCreators = 890,
            rating = 4.7, videoSharePct = 29, liveSharePct = 62, mallSharePct = 9,
            city = "Bandung", trendSeries = listOf(3.8, 4.0, 4.3, 4.5, 4.8, 5.0, 5.2, 5.4, 5.8),
            accentHex = 0xFFA855F7
        ),
        ShopItem(
            id = "s11", name = "TechGear Mini ID", brandName = "SoundPulse",
            mainCategory = "Elektronik & Gadget", isMallOfficial = false,
            gmvIdr = 5_100_000_000L, unitsSold = 49_000, growthPct = 44.5,
            avgOrderValueIdr = 104_000, activeProducts = 38, affiliateCreators = 1_620,
            rating = 4.8, videoSharePct = 64, liveSharePct = 21, mallSharePct = 15,
            city = "Jakarta Pusat", trendSeries = listOf(3.2, 3.8, 4.2, 4.9, 5.4, 6.0, 6.5, 7.1, 7.8),
            accentHex = 0xFF3B82F6
        ),
        ShopItem(
            id = "s12", name = "BajuLokal Studio", brandName = "BajuLokal",
            mainCategory = "Fashion Muslim & Wanita", isMallOfficial = true,
            gmvIdr = 9_150_000_000L, unitsSold = 82_000, growthPct = 16.4,
            avgOrderValueIdr = 111_500, activeProducts = 94, affiliateCreators = 1_430,
            rating = 4.8, videoSharePct = 41, liveSharePct = 48, mallSharePct = 11,
            city = "Yogyakarta", trendSeries = listOf(8.2, 8.5, 8.1, 8.8, 9.0, 9.2, 9.5, 9.4, 9.9),
            accentHex = 0xFF6366F1
        )
    )

    val brands: List<BrandItem> = listOf(
        BrandItem("b1", "LuminGlow", "Kecantikan & Perawatan", listOf("s1"), 18_400_000_000L, 42.6, 14.8, 48, 3_420, "Skincare BPOM harga terjangkau, dominasi affiliate micro-beauty", 0xFFEC4899),
        BrandItem("b2", "SoundPulse", "Elektronik & Gadget", listOf("s5", "s11"), 20_700_000_000L, 30.2, 16.5, 79, 3_930, "Gadget TWS & aksesoris HP dengan demo video singkat & garansi lokal", 0xFF2563EB),
        BrandItem("b3", "Modesta", "Fashion Muslim & Wanita", listOf("s3", "s10"), 17_200_000_000L, 26.8, 12.1, 197, 2_850, "Gamis & hijab harian mengandalkan marathon Live 12 jam/hari", 0xFF8B5CF6),
        BrandItem("b4", "AeraSkin", "Kecantikan & Perawatan", listOf("s2"), 14_200_000_000L, 31.2, 11.4, 34, 2_890, "Serum & moisturizer barrier untuk Gen-Z Indonesia", 0xFFF43F5E),
        BrandItem("b5", "HydroFlasky", "Rumah Tangga", listOf("s4"), 11_100_000_000L, 68.5, 9.8, 29, 4_120, "Tumbler viral estetik pastel, konversi tinggi dari video ASMR", 0xFF0EA5E9),
        BrandItem("b6", "NusaBaby", "Ibu & Bayi", listOf("s7"), 9_400_000_000L, 19.7, 8.9, 52, 1_280, "Perawatan kulit & perlengkapan makan bayi terpercaya ibu muda", 0xFFF59E0B),
        BrandItem("b7", "BajuLokal", "Fashion Muslim & Wanita", listOf("s12"), 9_150_000_000L, 16.4, 6.4, 94, 1_430, "Ready-to-wear kasual unisex berbahan katun adem", 0xFF6366F1),
        BrandItem("b8", "FitVital", "Kesehatan", listOf("s9"), 8_750_000_000L, 36.8, 7.2, 27, 1_710, "Suplemen collagen & fiber harian bersertifikat halal", 0xFF14B8A6)
    )

    val categories: List<CategoryItem> = listOf(
        // L1
        CategoryItem("c1", "Kecantikan & Perawatan", 1, null, 46_200_000_000L, 512_000, 34.5, 18_420, 4_120, 31_400, 38, 64, 51, 36, 13, listOf(31.0, 33.5, 35.0, 38.2, 41.0, 43.4, 46.2), 0xFFEC4899),
        CategoryItem("c2", "Fashion Muslim & Wanita", 1, null, 38_900_000_000L, 421_000, 22.8, 29_100, 6_450, 24_800, 29, 71, 35, 53, 12, listOf(28.0, 29.4, 31.1, 33.0, 35.2, 37.0, 38.9), 0xFF8B5CF6),
        CategoryItem("c3", "Rumah Tangga", 1, null, 27_400_000_000L, 318_000, 49.2, 15_600, 3_210, 19_500, 24, 83, 62, 26, 12, listOf(16.0, 18.2, 19.9, 21.8, 23.4, 25.1, 27.4), 0xFF0EA5E9),
        CategoryItem("c4", "Elektronik & Gadget", 1, null, 31_800_000_000L, 192_000, 28.1, 11_200, 2_180, 14_900, 46, 55, 59, 25, 16, listOf(23.1, 24.5, 25.8, 27.0, 28.6, 30.2, 31.8), 0xFF2563EB),
        CategoryItem("c5", "Makanan & Minuman", 1, null, 19_600_000_000L, 540_000, 58.6, 13_400, 3_880, 28_600, 21, 88, 56, 34, 10, listOf(11.0, 12.6, 13.8, 15.1, 16.5, 18.0, 19.6), 0xFFF97316),
        CategoryItem("c6", "Ibu & Bayi", 1, null, 16_300_000_000L, 184_000, 18.4, 9_800, 1_960, 9_400, 42, 62, 41, 42, 17, listOf(13.0, 13.6, 14.1, 14.7, 15.2, 15.8, 16.3), 0xFFF59E0B),
        CategoryItem("c7", "Kesehatan", 1, null, 14_900_000_000L, 118_000, 41.2, 6_450, 1_420, 11_200, 35, 76, 48, 36, 16, listOf(9.8, 10.6, 11.4, 12.1, 13.0, 14.0, 14.9), 0xFF14B8A6),
        // L2
        CategoryItem("c8", "Skincare & Serum", 2, "Kecantikan & Perawatan", 28_100_000_000L, 305_000, 39.1, 8_240, 1_840, 19_200, 44, 58, 54, 34, 12, listOf(18.0, 20.1, 21.8, 23.5, 25.0, 26.8, 28.1), 0xFFEC4899),
        CategoryItem("c9", "Peralatan Minum & Tumbler", 2, "Rumah Tangga", 12_800_000_000L, 112_000, 72.4, 2_190, 640, 9_100, 27, 89, 68, 22, 10, listOf(5.8, 6.9, 8.0, 9.2, 10.4, 11.5, 12.8), 0xFF0EA5E9),
        CategoryItem("c10", "Hijab & Khimar", 2, "Fashion Muslim & Wanita", 19_400_000_000L, 268_000, 24.5, 12_300, 3_020, 13_400, 25, 74, 32, 57, 11, listOf(14.0, 14.9, 15.8, 16.9, 17.6, 18.5, 19.4), 0xFF8B5CF6),
        CategoryItem("c11", "Audio & TWS", 2, "Elektronik & Gadget", 16_900_000_000L, 98_000, 31.0, 3_420, 720, 7_600, 49, 52, 60, 24, 16, listOf(12.0, 12.9, 13.7, 14.6, 15.3, 16.1, 16.9), 0xFF2563EB),
        CategoryItem("c12", "Camilan Pedas & Kering", 2, "Makanan & Minuman", 10_200_000_000L, 310_000, 81.2, 4_120, 1_180, 16_400, 19, 92, 58, 34, 8, listOf(4.2, 5.1, 6.0, 7.1, 8.0, 9.2, 10.2), 0xFFF97316),
        // L3
        CategoryItem("c13", "Sunscreen Spray & Gel", 3, "Skincare & Serum", 9_400_000_000L, 124_000, 46.8, 1_120, 310, 6_400, 39, 73, 57, 31, 12, listOf(5.9, 6.5, 7.0, 7.6, 8.1, 8.8, 9.4), 0xFFF43F5E),
        CategoryItem("c14", "Tumbler Stainless Vacuum", 3, "Peralatan Minum & Tumbler", 8_950_000_000L, 71_000, 84.5, 890, 240, 5_800, 22, 94, 71, 20, 9, listOf(3.8, 4.5, 5.2, 6.1, 7.0, 8.0, 8.95), 0xFF0284C7),
        CategoryItem("c15", "Basreng & Makaroni Daun Jeruk", 3, "Camilan Pedas & Kering", 5_400_000_000L, 195_000, 69.3, 1_650, 520, 9_200, 17, 91, 61, 31, 8, listOf(2.4, 2.9, 3.4, 3.9, 4.4, 4.9, 5.4), 0xFFEA580C)
    )

    val products: List<ProductItem> = listOf(
        ProductItem(
            id = "p1", name = "LuminGlow Sunscreen Serum SPF50+ PA++++ 50ml",
            categoryL1 = "Kecantikan & Perawatan", categoryL2 = "Skincare & Serum", categoryL3 = "Sunscreen Spray & Gel",
            shopId = "s1", shopName = "LuminGlow Official ID", brandName = "LuminGlow",
            priceIdr = 69_000, originalPriceIdr = 99_000, commissionPct = 18.0,
            gmvIdr = 6_840_000_000L, unitsSold = 99_130, growthPct = 54.2,
            rating = 4.9, reviewCount = 24_810,
            videoSharePct = 56, liveSharePct = 33, mallSharePct = 11,
            creatorCount = 1_420, videoCount = 4_820, liveCount = 612,
            dailyGmvSeries = listOf(140.0, 155.0, 170.0, 168.0, 195.0, 210.0, 232.0, 250.0, 241.0, 274.0),
            accentHex = 0xFFEC4899, iconCode = "SUN", badge = "Winning #1",
            aiSummary = "Sunscreen gel ringan tanpa whitecast dengan Niacinamide 5% yang cocok untuk iklim tropis Indonesia. Konversi video before-after UV camera sangat tinggi (rata-rata CTR 6.4%).",
            sellingPoints = listOf("Tanpa whitecast & cepat meresap", "Niacinamide 5% mencerahkan", "Sudah BPOM & Halal", "Komisi afiliasi tinggi 18%"),
            targetAudience = "Wanita 18–29 tahun, pelajar/mahasiswa & pekerja komuter di kota besar.",
            reviewInsight = ReviewInsight(
                positivePct = 86, neutralPct = 9, negativePct = 5,
                praises = listOf("Tidak perih di mata saat berkeringat", "Finish dewy natural di bawah makeup", "Tekstur ringan seperti air"),
                complaints = listOf("Botol cepat habis jika re-apply rutin", "Pengiriman luar Jawa kadang 4–5 hari"),
                questions = listOf("Aman untuk kulit berjerawat?", "Apakah bumil & busui friendly?")
            )
        ),
        ProductItem(
            id = "p2", name = "HydroFlasky Tumbler Stainless Vacuum 900ml Handle",
            categoryL1 = "Rumah Tangga", categoryL2 = "Peralatan Minum & Tumbler", categoryL3 = "Tumbler Stainless Vacuum",
            shopId = "s4", shopName = "HydroFlasky Indonesia", brandName = "HydroFlasky",
            priceIdr = 119_000, originalPriceIdr = 189_000, commissionPct = 15.0,
            gmvIdr = 5_950_000_000L, unitsSold = 50_000, growthPct = 84.5,
            rating = 4.9, reviewCount = 14_320,
            videoSharePct = 71, liveSharePct = 20, mallSharePct = 9,
            creatorCount = 2_310, videoCount = 6_140, liveCount = 310,
            dailyGmvSeries = listOf(80.0, 95.0, 118.0, 145.0, 160.0, 198.0, 224.0, 240.0, 265.0, 298.0),
            accentHex = 0xFF0EA5E9, iconCode = "CUP", badge = "Viral 🔥",
            aiSummary = "Tumbler stainless 304 tahan dingin 24 jam dengan pilihan warna pastel estetik dan sedotan anti-tumpah. Tumbuh eksplosif berkat tren video ASMR es batu & unboxing meja kerja.",
            sellingPoints = listOf("Stainless SUS 304 Food Grade", "Tahan dingin 24 jam / panas 12 jam", "Muat di cup holder mobil", "12 varian warna pastel"),
            targetAudience = "Gen-Z & milenial pekerja kantoran, mahasiswa, gym enthusiast.",
            reviewInsight = ReviewInsight(
                positivePct = 89, neutralPct = 7, negativePct = 4,
                praises = listOf("Es batu beneran awet sampai besok pagi", "Cat matte tidak mudah baret", "Pegangan kokoh dan nyaman"),
                complaints = listOf("Sedotan agak pendek untuk ukuran 900ml", "Warna sage green sering kehabisan stok"),
                questions = listOf("Apakah anti bocor saat miring?", "Dapat bonus sikat sedotan?")
            )
        ),
        ProductItem(
            id = "p3", name = "SoundPulse AirBuds Pro ANC TWS Bluetooth 5.4",
            categoryL1 = "Elektronik & Gadget", categoryL2 = "Audio & TWS", categoryL3 = "Audio & TWS",
            shopId = "s5", shopName = "SoundPulse Audio ID", brandName = "SoundPulse",
            priceIdr = 199_000, originalPriceIdr = 349_000, commissionPct = 12.0,
            gmvIdr = 5_420_000_000L, unitsSold = 27_236, growthPct = 36.1,
            rating = 4.8, reviewCount = 9_450,
            videoSharePct = 62, liveSharePct = 24, mallSharePct = 14,
            creatorCount = 1_180, videoCount = 3_210, liveCount = 245,
            dailyGmvSeries = listOf(130.0, 142.0, 148.0, 160.0, 174.0, 179.0, 192.0, 188.0, 204.0, 218.0),
            accentHex = 0xFF2563EB, iconCode = "TWS", badge = "Top Tech",
            aiSummary = "TWS dengan Active Noise Cancellation 38dB dan low-latency game mode di bawah Rp200 ribu. Video tes suara mic di jalan raya paling efektif mendorong checkout.",
            sellingPoints = listOf("ANC 38dB + Mode Transparansi", "Baterai total 36 jam", "IPX5 tahan keringat & hujan ringan", "Garansi resmi 12 bulan tukar baru"),
            targetAudience = "Pria & wanita 18–35 tahun, gamer mobile, pekerja WFH & komuter.",
            reviewInsight = ReviewInsight(
                positivePct = 82, neutralPct = 11, negativePct = 7,
                praises = listOf("Bass nendang untuk harga di bawah 200rb", "Koneksi instan buka case", "Mic jernih buat zoom & telepon"),
                complaints = listOf("Eartips bawaan terasa agak kecil", "Sensor sentuh terlalu sensitif"),
                questions = listOf("Support iPhone & Android?", "Ada aplikasi equalizer?")
            )
        ),
        ProductItem(
            id = "p4", name = "AeraSkin 5X Ceramide Barrier Moisture Gel 30g",
            categoryL1 = "Kecantikan & Perawatan", categoryL2 = "Skincare & Serum", categoryL3 = "Skincare & Serum",
            shopId = "s2", shopName = "AeraSkin Store", brandName = "AeraSkin",
            priceIdr = 89_000, originalPriceIdr = 129_000, commissionPct = 16.0,
            gmvIdr = 4_910_000_000L, unitsSold = 55_168, growthPct = 29.4,
            rating = 4.9, reviewCount = 19_200,
            videoSharePct = 44, liveSharePct = 45, mallSharePct = 11,
            creatorCount = 1_540, videoCount = 3_980, liveCount = 540,
            dailyGmvSeries = listOf(125.0, 130.0, 138.0, 145.0, 152.0, 158.0, 162.0, 170.0, 175.0, 182.0),
            accentHex = 0xFFF43F5E, iconCode = "GEL", badge = "Best Seller",
            aiSummary = "Moisturizer perbaikan skin barrier yang konsisten masuk Top 5 lewat bundling promo saat Live malam hari.",
            sellingPoints = listOf("5 jenis Ceramide + Centella Asiatica", "Sensasi dingin menenangkan kemerahan", "Bebas alkohol & paraben", "Tersedia refill ekonomis"),
            targetAudience = "Wanita 17–32 tahun dengan kulit sensitif/kemerahan.",
            reviewInsight = ReviewInsight(
                positivePct = 87, neutralPct = 8, negativePct = 5,
                praises = listOf("Kulit bertekstur membaik dalam 2 minggu", "Dingin banget saat dipakai malam", "Tidak bikin berminyak di T-zone"),
                complaints = listOf("Spatula kecil mudah hilang", "Jar 30g terasa kurang besar"),
                questions = listOf("Bisa digabung retinol?", "Cocok untuk kulit sangat berminyak?")
            )
        ),
        ProductItem(
            id = "p5", name = "Modesta Gamis Crinkle Airflow Premium Busui",
            categoryL1 = "Fashion Muslim & Wanita", categoryL2 = "Hijab & Khimar", categoryL3 = "Hijab & Khimar",
            shopId = "s3", shopName = "ModestaHijab Official", brandName = "Modesta",
            priceIdr = 129_000, originalPriceIdr = 199_000, commissionPct = 14.0,
            gmvIdr = 4_650_000_000L, unitsSold = 36_046, growthPct = 33.8,
            rating = 4.9, reviewCount = 11_480,
            videoSharePct = 31, liveSharePct = 60, mallSharePct = 9,
            creatorCount = 870, videoCount = 1_940, liveCount = 720,
            dailyGmvSeries = listOf(115.0, 120.0, 128.0, 134.0, 148.0, 152.0, 160.0, 166.0, 174.0, 189.0),
            accentHex = 0xFF8B5CF6, iconCode = "DRS", badge = "Top Live",
            aiSummary = "Gamis anti-kusut andalan untuk acara harian maupun pengajian. 60% GMV datang dari Live try-on berbagai ukuran BB 45–90 kg.",
            sellingPoints = listOf("Bahan Crinkle Airflow tebal tidak menerawang", "Resleting depan busui friendly", "Saku samping kanan-kiri", "16 warna earth-tone kekinian"),
            targetAudience = "Ibu rumah tangga & wanita karir 22–45 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 88, neutralPct = 8, negativePct = 4,
                praises = listOf("Benar-benar tidak perlu disetrika", "Jahitan rapi sekelas butik", "Potongan jatuh bikin terlihat jenjang"),
                complaints = listOf("Panjang baju agak kepanjangan untuk TB 150cm", "Warna mocha sedikit lebih gelap dari foto"),
                questions = listOf("Untuk BB 75kg ambil size apa?", "Apakah bahan panas di siang hari?")
            )
        ),
        ProductItem(
            id = "p6", name = "Basreng Pedas Daun Jeruk Toples 500gr Extra Crispy",
            categoryL1 = "Makanan & Minuman", categoryL2 = "Camilan Pedas & Kering", categoryL3 = "Basreng & Makaroni Daun Jeruk",
            shopId = "s8", shopName = "RasaNusantara Snacks", brandName = "RasaNusantara",
            priceIdr = 35_000, originalPriceIdr = 55_000, commissionPct = 20.0,
            gmvIdr = 3_920_000_000L, unitsSold = 112_000, growthPct = 79.4,
            rating = 4.8, reviewCount = 31_500,
            videoSharePct = 58, liveSharePct = 35, mallSharePct = 7,
            creatorCount = 3_840, videoCount = 8_920, liveCount = 480,
            dailyGmvSeries = listOf(58.0, 66.0, 74.0, 88.0, 96.0, 110.0, 128.0, 139.0, 152.0, 169.0),
            accentHex = 0xFFF97316, iconCode = "FNB", badge = "Komisi 20%",
            aiSummary = "Produk impulse buying dengan komisi affiliate 20% dan repeat order tinggi. Mukbang kriuk 10 detik pertama terbukti menghasilkan konversi 4.8%.",
            sellingPoints = listOf("Ikan tenggiri asli tidak keras", "Bumbu daun jeruk melimpah & gurih", "Kemasan toples segel kedap udara", "Halal MUI & PIRT resmi"),
            targetAudience = "Pelajar, mahasiswa, pecinta pedas 16–30 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 84, neutralPct = 10, negativePct = 6,
                praises = listOf("Renyah pol tidak bikin gigi sakit", "Daun jeruknya wangi banget", "Porsi 500gr penuh sampai atas"),
                complaints = listOf("Level ekstra pedas masih kurang pedas untuk sebagian pembeli", "Minyak agak mengendap di dasar"),
                questions = listOf("Tahan berapa bulan setelah dibuka?", "Bisa request tanpa pedas?")
            )
        ),
        ProductItem(
            id = "p7", name = "KaryaDapur Chopper Elektrik Mini Stainless 2L",
            categoryL1 = "Rumah Tangga", categoryL2 = "Rumah Tangga", categoryL3 = "Rumah Tangga",
            shopId = "s6", shopName = "KaryaDapur Home", brandName = "KaryaDapur",
            priceIdr = 79_000, originalPriceIdr = 149_000, commissionPct = 15.0,
            gmvIdr = 3_560_000_000L, unitsSold = 45_063, growthPct = 51.3,
            rating = 4.7, reviewCount = 12_700,
            videoSharePct = 64, liveSharePct = 26, mallSharePct = 10,
            creatorCount = 960, videoCount = 2_450, liveCount = 190,
            dailyGmvSeries = listOf(72.0, 81.0, 89.0, 96.0, 102.0, 114.0, 121.0, 130.0, 138.0, 149.0),
            accentHex = 0xFF10B981, iconCode = "HOM", badge = "Blue Ocean",
            aiSummary = "Chopper serbaguna daging & bumbu dengan 4 mata pisau tajam. Demo menghaluskan daging beku 5 detik sangat efektif untuk audiens ibu muda.",
            sellingPoints = listOf("Wadah stainless 2L anti pecah", "Motor 300W kuat & senyap", "4 pisau ganda food grade", "Mudah dibongkar cuci"),
            targetAudience = "Ibu rumah tangga, penghuni kos, pecinta masak 22–48 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 80, neutralPct = 12, negativePct = 8,
                praises = listOf("Bawang halus dalam 3 detik", "Kapasitas gede muat daging sekilo", "Harga jauh lebih murah dari merk mall"),
                complaints = listOf("Jangan ditekan terus >15 detik agar tidak panas", "Kabel agak pendek"),
                questions = listOf("Bisa buat hancurkan es batu?", "Ada suku cadang karet seal?")
            )
        ),
        ProductItem(
            id = "p8", name = "FitVital Collagen Drink Strawberry Box 15 Sachet",
            categoryL1 = "Kesehatan", categoryL2 = "Kesehatan", categoryL3 = "Kesehatan",
            shopId = "s9", shopName = "FitVital Wellness", brandName = "FitVital",
            priceIdr = 129_000, originalPriceIdr = 179_000, commissionPct = 22.0,
            gmvIdr = 3_480_000_000L, unitsSold = 26_976, growthPct = 44.1,
            rating = 4.8, reviewCount = 8_640,
            videoSharePct = 49, liveSharePct = 36, mallSharePct = 15,
            creatorCount = 1_120, videoCount = 2_890, liveCount = 340,
            dailyGmvSeries = listOf(84.0, 90.0, 94.0, 102.0, 109.0, 114.0, 120.0, 126.0, 134.0, 141.0),
            accentHex = 0xFF14B8A6, iconCode = "VIT", badge = "Komisi 22%",
            aiSummary = "Minuman kolagen rendah gula dengan komisi tertinggi di kategori Kesehatan (22%). Performa terbaik pada kreator review jujur 30 hari.",
            sellingPoints = listOf("Tripeptide Fish Collagen 1500mg", "Pemanis alami stevia 0 gula pasir", "L-Glutathione + Vitamin C", "Rasa stroberi segar tidak amis"),
            targetAudience = "Wanita 23–40 tahun peduli kesehatan kulit & anti-aging.",
            reviewInsight = ReviewInsight(
                positivePct = 85, neutralPct = 10, negativePct = 5,
                praises = listOf("Rasanya enak tidak enek", "Tidak bikin jerawatan", "Packaging sachet praktis dibawa kerja"),
                complaints = listOf("Efek cerah baru terasa setelah box ke-2", "Kadang dus penyok saat pengiriman"),
                questions = listOf("Aman untuk penderita maag?", "Kapan waktu terbaik minum?")
            )
        ),
        ProductItem(
            id = "p9", name = "NusaBaby Set Makan Silikon Suction BPA Free 6in1",
            categoryL1 = "Ibu & Bayi", categoryL2 = "Ibu & Bayi", categoryL3 = "Ibu & Bayi",
            shopId = "s7", shopName = "NusaBaby Care Official", brandName = "NusaBaby",
            priceIdr = 95_000, originalPriceIdr = 149_000, commissionPct = 14.0,
            gmvIdr = 2_850_000_000L, unitsSold = 30_000, growthPct = 21.6,
            rating = 4.9, reviewCount = 7_920,
            videoSharePct = 43, liveSharePct = 41, mallSharePct = 16,
            creatorCount = 680, videoCount = 1_510, liveCount = 260,
            dailyGmvSeries = listOf(80.0, 82.0, 85.0, 88.0, 91.0, 93.0, 96.0, 99.0, 102.0, 106.0),
            accentHex = 0xFFF59E0B, iconCode = "BBY", badge = null,
            aiSummary = "Peralatan makan MPASI silikon food-grade dengan suction kuat di meja. Banyak dibeli sebagai kado lahiran (repeat & gifting).",
            sellingPoints = listOf("100% Platinum Silicone BPA Free", "Tahan suhu -20°C s/d 220°C", "Dapat bib, piring sekat, mangkuk, sendok", "Suction kuat anti-tumpah"),
            targetAudience = "Ibu muda dengan bayi 6–24 bulan.",
            reviewInsight = ReviewInsight(
                positivePct = 91, neutralPct = 6, negativePct = 3,
                praises = listOf("Nempel kuat di high chair", "Warna estetik soft banget", "Aman masuk steamer & microwave"),
                complaints = listOf("Menyerap bau sabun jika tidak dibilas air hangat", "Stok warna oat cepat habis"),
                questions = listOf("Bisa disterilkan UV?", "Ada kotak kado gratis?")
            )
        ),
        ProductItem(
            id = "p10", name = "LuminGlow Lip Velvet Blur Tint Transferproof",
            categoryL1 = "Kecantikan & Perawatan", categoryL2 = "Kecantikan & Perawatan", categoryL3 = "Kecantikan & Perawatan",
            shopId = "s1", shopName = "LuminGlow Official ID", brandName = "LuminGlow",
            priceIdr = 55_000, originalPriceIdr = 79_000, commissionPct = 18.0,
            gmvIdr = 2_690_000_000L, unitsSold = 48_909, growthPct = 47.9,
            rating = 4.9, reviewCount = 15_120,
            videoSharePct = 59, liveSharePct = 31, mallSharePct = 10,
            creatorCount = 1_640, videoCount = 4_120, liveCount = 390,
            dailyGmvSeries = listOf(64.0, 70.0, 74.0, 81.0, 86.0, 92.0, 98.0, 105.0, 111.0, 119.0),
            accentHex = 0xFFDB2777, iconCode = "LIP", badge = "Rising",
            aiSummary = "Lip tint velvet efek blur ringan untuk semua undertone kulit Indonesia. Video swatch 3 shade ombre mendominasi trafik.",
            sellingPoints = listOf("Blurring matte tanpa bikin bibir kering", "Stain tahan hingga 10 jam", "8 shade khusus kulit sawo matang & kuning langsat", "Harga ramah kantong pelajar"),
            targetAudience = "Gen-Z wanita 15–26 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 86, neutralPct = 9, negativePct = 5,
                praises = listOf("Shade 04 sempurna buat base ombre", "Stain awet habis makan berkuah", "Ringan banget di bibir"),
                complaints = listOf("Aplikator sedikit kaku", "Warna 02 terlalu nude di bibir gelap"),
                questions = listOf("Bisa dipakai sebagai blush on?", "Transfer ke masker tidak?")
            )
        ),
        ProductItem(
            id = "p11", name = "BajuLokal Kemeja Linen Oversize Wanita Premium",
            categoryL1 = "Fashion Muslim & Wanita", categoryL2 = "Fashion Muslim & Wanita", categoryL3 = "Fashion Muslim & Wanita",
            shopId = "s12", shopName = "BajuLokal Studio", brandName = "BajuLokal",
            priceIdr = 105_000, originalPriceIdr = 145_000, commissionPct = 15.0,
            gmvIdr = 2_480_000_000L, unitsSold = 23_619, growthPct = 19.2,
            rating = 4.8, reviewCount = 6_430,
            videoSharePct = 46, liveSharePct = 43, mallSharePct = 11,
            creatorCount = 740, videoCount = 1_890, liveCount = 310,
            dailyGmvSeries = listOf(74.0, 76.0, 79.0, 78.0, 82.0, 84.0, 86.0, 89.0, 91.0, 94.0),
            accentHex = 0xFF6366F1, iconCode = "SHR", badge = null,
            aiSummary = "Kemeja linen kasual multi-styling (outer/tuck-in) yang stabil sepanjang tahun dengan return rate rendah (<2.1%).",
            sellingPoints = listOf("Linen cotton blend adem & jatuh", "Potongan oversize ramah hijab", "Kancing hidup warna senada", "10 pilihan warna netral"),
            targetAudience = "Mahasiswa & pekerja wanita 19–34 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 85, neutralPct = 11, negativePct = 4,
                praises = listOf("Tidak gatal di kulit", "Gampang dipadu-padankan", "Kualitas bahan di atas harganya"),
                complaints = listOf("Warna putih masih agak menerawang, butuh inner", "Mudah kusut jika tidak digantung"),
                questions = listOf("Muat sampai LD berapa?", "Cocok untuk acara semi-formal?")
            )
        ),
        ProductItem(
            id = "p12", name = "TechGear Powerbank Magnetic 10000mAh Fast 22.5W",
            categoryL1 = "Elektronik & Gadget", categoryL2 = "Elektronik & Gadget", categoryL3 = "Elektronik & Gadget",
            shopId = "s11", shopName = "TechGear Mini ID", brandName = "SoundPulse",
            priceIdr = 165_000, originalPriceIdr = 259_000, commissionPct = 13.0,
            gmvIdr = 2_310_000_000L, unitsSold = 14_000, growthPct = 58.9,
            rating = 4.8, reviewCount = 4_910,
            videoSharePct = 67, liveSharePct = 19, mallSharePct = 14,
            creatorCount = 890, videoCount = 2_210, liveCount = 165,
            dailyGmvSeries = listOf(45.0, 52.0, 58.0, 66.0, 74.0, 81.0, 89.0, 96.0, 102.0, 114.0),
            accentHex = 0xFF3B82F6, iconCode = "PWR", badge = "Rising",
            aiSummary = "Powerbank slim magnetik MagSafe dengan stand lipat bawaan. Pertumbuhan tajam dari kreator travel & komuter.",
            sellingPoints = listOf("Kapasitas real 10000mAh aman naik pesawat", "Magnet N52 kuat tidak mudah lepas", "PD 20W + Kabel Type-C built-in", "Indikator LED baterai digital"),
            targetAudience = "Pengguna smartphone iPhone/Android aktif bepergian 20–38 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 83, neutralPct = 11, negativePct = 6,
                praises = listOf("Tipis banget enak digenggam bareng HP", "Magnet nempel kencang", "Praktis ada penyangga nonton"),
                complaints = listOf("Agak hangat saat wireless fast charging", "Berat sekitar 210 gram"),
                questions = listOf("Bisa ngecas sambil pakai casing?", "Flight friendly?")
            )
        ),
        ProductItem(
            id = "p13", name = "Modesta Pashmina Silk Matte Premium 180x75cm",
            categoryL1 = "Fashion Muslim & Wanita", categoryL2 = "Hijab & Khimar", categoryL3 = "Hijab & Khimar",
            shopId = "s3", shopName = "ModestaHijab Official", brandName = "Modesta",
            priceIdr = 49_000, originalPriceIdr = 75_000, commissionPct = 16.0,
            gmvIdr = 2_190_000_000L, unitsSold = 44_693, growthPct = 26.4,
            rating = 4.9, reviewCount = 13_400,
            videoSharePct = 38, liveSharePct = 52, mallSharePct = 10,
            creatorCount = 1_090, videoCount = 2_610, liveCount = 640,
            dailyGmvSeries = listOf(60.0, 62.0, 65.0, 68.0, 71.0, 74.0, 76.0, 79.0, 82.0, 85.0),
            accentHex = 0xFFA855F7, iconCode = "HJB", badge = null,
            aiSummary = "Pashmina finishing tepi jahit rapi dengan efek shimmer halus untuk wisuda & kondangan. Sering di-bundle 3 pcs saat Live.",
            sellingPoints = listOf("Silk matte tidak licin di kepala", "Mudah dibentuk tanpa jarum banyak", "24 pilihan warna pastel & bold", "Harga satuan & bundling hemat"),
            targetAudience = "Wanita muslimah 17–38 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 88, neutralPct = 8, negativePct = 4,
                praises = listOf("Tidak bikin budeg", "Tampak mewah banget saat difoto", "Gampang banget dibentuk tegak di dahi"),
                complaints = listOf("Harus disetrika suhu rendah agar tidak mengkerut", "Pengiriman puncak event agak ramai"),
                questions = listOf("Menerawang tidak warna broken white?", "Ukuran menutup dada?")
            )
        ),
        ProductItem(
            id = "p14", name = "KaryaDapur Rak Bumbu Putar 360° Organizer Dapur",
            categoryL1 = "Rumah Tangga", categoryL2 = "Rumah Tangga", categoryL3 = "Rumah Tangga",
            shopId = "s6", shopName = "KaryaDapur Home", brandName = "KaryaDapur",
            priceIdr = 65_000, originalPriceIdr = 99_000, commissionPct = 17.0,
            gmvIdr = 1_840_000_000L, unitsSold = 28_307, growthPct = 62.0,
            rating = 4.8, reviewCount = 5_840,
            videoSharePct = 70, liveSharePct = 21, mallSharePct = 9,
            creatorCount = 1_240, videoCount = 3_120, liveCount = 140,
            dailyGmvSeries = listOf(36.0, 41.0, 48.0, 54.0, 61.0, 67.0, 72.0, 78.0, 84.0, 91.0),
            accentHex = 0xFF059669, iconCode = "ORG", badge = "Blue Ocean",
            aiSummary = "Produk problem-solver dapur sempit dengan video before-after berantakan -> estetik yang sangat mudah FYP.",
            sellingPoints = listOf("Rotasi 360 derajat halus anti macet", "Kaki karet anti selip", "Bahan ABS tebal tahan beban 8kg", "Cocok juga untuk rak skincare"),
            targetAudience = "Ibu rumah tangga, penyewa apartemen/kos 20–45 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 86, neutralPct = 9, negativePct = 5,
                praises = listOf("Dapur langsung rapi seketika", "Putaran enteng banget walau penuh botol kaca", "Multifungsi buat kulkas"),
                complaints = listOf("Cek diameter sebelum beli untuk kabinet kecil", "Hanya tersedia warna putih & hijau sage"),
                questions = listOf("Diameter berapa cm?", "Ada varian 2 tingkat?")
            )
        ),
        ProductItem(
            id = "p15", name = "AeraSkin Retinol Gentle Serum 0.5% Encapsulated",
            categoryL1 = "Kecantikan & Perawatan", categoryL2 = "Skincare & Serum", categoryL3 = "Skincare & Serum",
            shopId = "s2", shopName = "AeraSkin Store", brandName = "AeraSkin",
            priceIdr = 99_000, originalPriceIdr = 149_000, commissionPct = 17.0,
            gmvIdr = 1_960_000_000L, unitsSold = 19_797, growthPct = 38.4,
            rating = 4.9, reviewCount = 6_180,
            videoSharePct = 54, liveSharePct = 35, mallSharePct = 11,
            creatorCount = 810, videoCount = 2_010, liveCount = 280,
            dailyGmvSeries = listOf(49.0, 52.0, 55.0, 59.0, 62.0, 66.0, 69.0, 74.0, 78.0, 82.0),
            accentHex = 0xFFE11D48, iconCode = "SRM", badge = null,
            aiSummary = "Serum retinol pemula minim iritasi, sering dipasangkan (cross-sell) dengan 5X Ceramide Moisturizer AeraSkin.",
            sellingPoints = listOf("Teknologi Encapsulated minim purging", "Ditambah Bakuchiol & Peptide", "Botol pump airless higienis", "BPOM verified"),
            targetAudience = "Wanita & pria 22–38 tahun pemula anti-aging.",
            reviewInsight = ReviewInsight(
                positivePct = 87, neutralPct = 8, negativePct = 5,
                praises = listOf("Nggak bikin wajah mengelupas", "Bekas jerawat perlahan pudar", "Botol airless anti tumpah"),
                complaints = listOf("Tetap wajib pakai sunscreen besok pagi", "Isi 20ml terasa mungil"),
                questions = listOf("Dipakai berapa kali seminggu?", "Aman untuk pemula usia 20?")
            )
        ),
        ProductItem(
            id = "p16", name = "RasaNusantara Sambal Cumi Asin Botol Kaca 200gr",
            categoryL1 = "Makanan & Minuman", categoryL2 = "Camilan Pedas & Kering", categoryL3 = "Camilan Pedas & Kering",
            shopId = "s8", shopName = "RasaNusantara Snacks", brandName = "RasaNusantara",
            priceIdr = 39_000, originalPriceIdr = 55_000, commissionPct = 18.0,
            gmvIdr = 1_610_000_000L, unitsSold = 41_282, growthPct = 66.2,
            rating = 4.9, reviewCount = 10_420,
            videoSharePct = 60, liveSharePct = 33, mallSharePct = 7,
            creatorCount = 1_920, videoCount = 4_310, liveCount = 290,
            dailyGmvSeries = listOf(31.0, 35.0, 41.0, 46.0, 52.0, 57.0, 62.0, 69.0, 74.0, 81.0),
            accentHex = 0xFFEA580C, iconCode = "SBL", badge = "Viral 🔥",
            aiSummary = "Lauk praktis makan nasi hangat. Video tuang sambal ke nasi mengepul mendorong konversi impulsif di jam makan siang & malam.",
            sellingPoints = listOf("Potongan cumi besar tidak hancur", "Segel aluminium foil ganda anti bocor", "Tanpa pengawet buatan", "Tahan 14 hari suhu ruang sebelum dibuka"),
            targetAudience = "Pekerja sibuk, anak kos, ibu rumah tangga 20–42 tahun.",
            reviewInsight = ReviewInsight(
                positivePct = 88, neutralPct = 7, negativePct = 5,
                praises = listOf("Cuminya banyak banget nggak pelit", "Pedas nampol bikin nambah nasi", "Packing bubble wrap super tebal"),
                complaints = listOf("Wajib masuk kulkas begitu dibuka", "Agak berminyak agar awet alami"),
                questions = listOf("Aman dikirim ke luar pulau?", "Tingkat kepedasan seberapa?")
            )
        )
    )

    val creators: List<CreatorItem> = listOf(
        CreatorItem(
            id = "cr1", handle = "@nadya.glowup", displayName = "Nadya Kartika",
            niche = "Kecantikan & Perawatan", followerCount = 842_000, tier = "Macro", contentFocus = "Hybrid",
            gmvIdr = 4_850_000_000L, unitsSold = 58_200, growthPct = 46.2,
            engagementRatePct = 6.8, conversionRatePct = 4.9, gpmIdr = 1_850_000, avgViews = 148_000,
            videoCount = 62, liveCount = 28,
            promotedProductIds = listOf("p1", "p4", "p10", "p15"), partnerShopIds = listOf("s1", "s2"),
            email = "collab@nadyaglowup.demo", whatsapp = "+62 812-0000-0101", telegram = "@nadyaglow_biz",
            audienceDemo = AudienceDemo(
                femalePct = 87, malePct = 13,
                ageDistribution = listOf("18–24" to 46, "25–34" to 34, "35–44" to 12, "45+" to 8),
                topCities = listOf("Jakarta" to 24, "Surabaya" to 14, "Bandung" to 13, "Medan" to 9),
                aiFitSummary = "Sangat cocok untuk produk skincare BPOM Rp50rb–Rp150rb. Hook UV camera & review 14 hari konsisten menghasilkan CTR di atas rata-rata industri."
            ),
            trendSeries = listOf(310.0, 340.0, 360.0, 390.0, 420.0, 450.0, 485.0),
            accentHex = 0xFFEC4899
        ),
        CreatorItem(
            id = "cr2", handle = "@dimas.techid", displayName = "Dimas Pratama",
            niche = "Elektronik & Gadget", followerCount = 1_240_000, tier = "Mega", contentFocus = "Video",
            gmvIdr = 6_120_000_000L, unitsSold = 31_400, growthPct = 38.5,
            engagementRatePct = 5.4, conversionRatePct = 3.8, gpmIdr = 2_420_000, avgViews = 215_000,
            videoCount = 48, liveCount = 12,
            promotedProductIds = listOf("p3", "p12"), partnerShopIds = listOf("s5", "s11"),
            email = "dimas@techid.demo", whatsapp = "+62 813-0000-0202", telegram = "@dimastech_mgr",
            audienceDemo = AudienceDemo(
                femalePct = 28, malePct = 72,
                ageDistribution = listOf("18–24" to 41, "25–34" to 39, "35–44" to 15, "45+" to 5),
                topCities = listOf("Jakarta" to 28, "Tangerang" to 11, "Bandung" to 10, "Surabaya" to 10),
                aiFitSummary = "Dominasi audiens pria tech-savvy berdaya beli tinggi. Paling kuat untuk TWS, powerbank, dan aksesoris meja kerja."
            ),
            trendSeries = listOf(420.0, 450.0, 490.0, 510.0, 550.0, 580.0, 612.0),
            accentHex = 0xFF2563EB
        ),
        CreatorItem(
            id = "cr3", handle = "@rani.hijabstyle", displayName = "Rani Maulida",
            niche = "Fashion Muslim & Wanita", followerCount = 528_000, tier = "Macro", contentFocus = "Live",
            gmvIdr = 4_290_000_000L, unitsSold = 41_900, growthPct = 34.1,
            engagementRatePct = 7.2, conversionRatePct = 5.6, gpmIdr = 1_640_000, avgViews = 86_000,
            videoCount = 39, liveCount = 54,
            promotedProductIds = listOf("p5", "p13", "p11"), partnerShopIds = listOf("s3", "s10", "s12"),
            email = "booking@ranihijab.demo", whatsapp = "+62 811-0000-0303", telegram = "@ranihijab_ops",
            audienceDemo = AudienceDemo(
                femalePct = 95, malePct = 5,
                ageDistribution = listOf("18–24" to 32, "25–34" to 44, "35–44" to 18, "45+" to 6),
                topCities = listOf("Bandung" to 21, "Jakarta" to 19, "Bekasi" to 12, "Yogyakarta" to 10),
                aiFitSummary = "Ratu Live Fashion Muslim. Durasi live rata-rata 4 jam dengan pace try-on cepat dan menjawab pertanyaan BB/TB secara presisi."
            ),
            trendSeries = listOf(290.0, 315.0, 330.0, 360.0, 385.0, 410.0, 429.0),
            accentHex = 0xFF8B5CF6
        ),
        CreatorItem(
            id = "cr4", handle = "@rumah.estetikina", displayName = "Ina Rahmawati",
            niche = "Rumah Tangga", followerCount = 318_000, tier = "Macro", contentFocus = "Video",
            gmvIdr = 3_410_000_000L, unitsSold = 34_800, growthPct = 71.8,
            engagementRatePct = 8.4, conversionRatePct = 5.2, gpmIdr = 2_050_000, avgViews = 132_000,
            videoCount = 58, liveCount = 14,
            promotedProductIds = listOf("p2", "p7", "p14"), partnerShopIds = listOf("s4", "s6"),
            email = "ina@estetikina.demo", whatsapp = "+62 815-0000-0404", telegram = "@estetikina",
            audienceDemo = AudienceDemo(
                femalePct = 82, malePct = 18,
                ageDistribution = listOf("18–24" to 29, "25–34" to 48, "35–44" to 17, "45+" to 6),
                topCities = listOf("Jakarta" to 22, "Surabaya" to 16, "Semarang" to 11, "Depok" to 9),
                aiFitSummary = "Spesialis video ASMR & before-after rumah rapi. Tingkat konversi sangat tinggi untuk tumbler, organizer dapur, dan elektronik mini."
            ),
            trendSeries = listOf(140.0, 175.0, 210.0, 240.0, 275.0, 310.0, 341.0),
            accentHex = 0xFF0EA5E9
        ),
        CreatorItem(
            id = "cr5", handle = "@mukbang.fajar", displayName = "Fajar Nugroho",
            niche = "Makanan & Minuman", followerCount = 695_000, tier = "Macro", contentFocus = "Hybrid",
            gmvIdr = 2_980_000_000L, unitsSold = 81_200, growthPct = 82.3,
            engagementRatePct = 9.1, conversionRatePct = 6.3, gpmIdr = 1_310_000, avgViews = 194_000,
            videoCount = 74, liveCount = 31,
            promotedProductIds = listOf("p6", "p16"), partnerShopIds = listOf("s8"),
            email = "fajar@mukbangid.demo", whatsapp = "+62 817-0000-0505", telegram = "@fajarmukbang",
            audienceDemo = AudienceDemo(
                femalePct = 61, malePct = 39,
                ageDistribution = listOf("18–24" to 52, "25–34" to 31, "35–44" to 11, "45+" to 6),
                topCities = listOf("Surabaya" to 18, "Jakarta" to 17, "Malang" to 14, "Bandung" to 11),
                aiFitSummary = "Ahli konten impulse-buying kuliner pedas. Pembukaan kriuk 2 detik pertama menahan retensi penonton di atas 64%."
            ),
            trendSeries = listOf(110.0, 140.0, 175.0, 200.0, 238.0, 270.0, 298.0),
            accentHex = 0xFFF97316
        ),
        CreatorItem(
            id = "cr6", handle = "@mamakayla.mpasi", displayName = "Bunda Kayla",
            niche = "Ibu & Bayi", followerCount = 245_000, tier = "Micro", contentFocus = "Live",
            gmvIdr = 2_140_000_000L, unitsSold = 24_600, growthPct = 28.9,
            engagementRatePct = 7.9, conversionRatePct = 6.1, gpmIdr = 1_780_000, avgViews = 64_000,
            videoCount = 41, liveCount = 36,
            promotedProductIds = listOf("p9", "p7"), partnerShopIds = listOf("s7", "s6"),
            email = "halo@mamakayla.demo", whatsapp = "+62 818-0000-0606", telegram = "@mamakayla_mpasi",
            audienceDemo = AudienceDemo(
                femalePct = 94, malePct = 6,
                ageDistribution = listOf("18–24" to 21, "25–34" to 62, "35–44" to 14, "45+" to 3),
                topCities = listOf("Jakarta" to 23, "Bekasi" to 13, "Tangerang" to 12, "Surabaya" to 11),
                aiFitSummary = "Audiens sangat loyal (ibu muda 25–34 tahun). Trust tinggi membuat konversi produk bayi & dapur mencapai 6.1%."
            ),
            trendSeries = listOf(145.0, 158.0, 170.0, 180.0, 192.0, 204.0, 214.0),
            accentHex = 0xFFF59E0B
        ),
        CreatorItem(
            id = "cr7", handle = "@dokter.sehatfit", displayName = "Dr. Siska Amalia",
            niche = "Kesehatan", followerCount = 412_000, tier = "Macro", contentFocus = "Video",
            gmvIdr = 2_690_000_000L, unitsSold = 21_500, growthPct = 52.4,
            engagementRatePct = 6.5, conversionRatePct = 4.7, gpmIdr = 2_210_000, avgViews = 112_000,
            videoCount = 36, liveCount = 15,
            promotedProductIds = listOf("p8", "p1", "p15"), partnerShopIds = listOf("s9", "s1", "s2"),
            email = "mgmt@sehatfit.demo", whatsapp = "+62 819-0000-0707", telegram = "@sehatfit_pr",
            audienceDemo = AudienceDemo(
                femalePct = 78, malePct = 22,
                ageDistribution = listOf("18–24" to 24, "25–34" to 46, "35–44" to 21, "45+" to 9),
                topCities = listOf("Jakarta" to 26, "Bandung" to 14, "Surabaya" to 13, "Medan" to 8),
                aiFitSummary = "Kredibilitas edukasi medis meningkatkan kepercayaan untuk suplemen collagen, sunscreen, dan retinol."
            ),
            trendSeries = listOf(160.0, 178.0, 195.0, 210.0, 232.0, 250.0, 269.0),
            accentHex = 0xFF14B8A6
        ),
        CreatorItem(
            id = "cr8", handle = "@cici.racunshop", displayName = "Celine Tan",
            niche = "Kecantikan & Perawatan", followerCount = 96_000, tier = "Nano", contentFocus = "Video",
            gmvIdr = 1_380_000_000L, unitsSold = 21_400, growthPct = 94.5,
            engagementRatePct = 11.2, conversionRatePct = 7.1, gpmIdr = 2_690_000, avgViews = 52_000,
            videoCount = 68, liveCount = 19,
            promotedProductIds = listOf("p1", "p2", "p10"), partnerShopIds = listOf("s1", "s4"),
            email = "celine@racunshop.demo", whatsapp = "+62 821-0000-0808", telegram = "@ciciracun",
            audienceDemo = AudienceDemo(
                femalePct = 91, malePct = 9,
                ageDistribution = listOf("18–24" to 58, "25–34" to 29, "35–44" to 9, "45+" to 4),
                topCities = listOf("Jakarta" to 29, "Surabaya" to 16, "Medan" to 11, "Bandung" to 10),
                aiFitSummary = "Hidden gem Nano-creator! Engagement 11.2% dan GPM Rp2,69Jt sangat tinggi — biaya endorse rendah dengan ROI luar biasa."
            ),
            trendSeries = listOf(42.0, 56.0, 74.0, 91.0, 108.0, 122.0, 138.0),
            accentHex = 0xFFDB2777
        ),
        CreatorItem(
            id = "cr9", handle = "@abdul.gadgethemat", displayName = "Abdul Malik",
            niche = "Elektronik & Gadget", followerCount = 148_000, tier = "Micro", contentFocus = "Hybrid",
            gmvIdr = 1_560_000_000L, unitsSold = 11_200, growthPct = 49.2,
            engagementRatePct = 7.6, conversionRatePct = 4.4, gpmIdr = 2_120_000, avgViews = 71_000,
            videoCount = 52, liveCount = 22,
            promotedProductIds = listOf("p3", "p12"), partnerShopIds = listOf("s5", "s11"),
            email = "abdul@gadgethemat.demo", whatsapp = "+62 822-0000-0909", telegram = "@abdulgadget",
            audienceDemo = AudienceDemo(
                femalePct = 24, malePct = 76,
                ageDistribution = listOf("18–24" to 47, "25–34" to 36, "35–44" to 12, "45+" to 5),
                topCities = listOf("Jakarta" to 21, "Bekasi" to 12, "Surabaya" to 12, "Makassar" to 9),
                aiFitSummary = "Gaya review jujur ala teman tongkrongan. Sangat efektif untuk gadget Rp100rb–Rp300rb."
            ),
            trendSeries = listOf(88.0, 99.0, 112.0, 121.0, 134.0, 145.0, 156.0),
            accentHex = 0xFF3B82F6
        ),
        CreatorItem(
            id = "cr10", handle = "@dina.outfitlokal", displayName = "Dina Lestari",
            niche = "Fashion Muslim & Wanita", followerCount = 186_000, tier = "Micro", contentFocus = "Video",
            gmvIdr = 1_420_000_000L, unitsSold = 14_900, growthPct = 31.7,
            engagementRatePct = 8.1, conversionRatePct = 4.8, gpmIdr = 1_590_000, avgViews = 68_000,
            videoCount = 49, liveCount = 18,
            promotedProductIds = listOf("p11", "p13", "p5"), partnerShopIds = listOf("s12", "s3"),
            email = "dina@outfitlokal.demo", whatsapp = "+62 823-0000-1010", telegram = "@dinaoutfit",
            audienceDemo = AudienceDemo(
                femalePct = 93, malePct = 7,
                ageDistribution = listOf("18–24" to 49, "25–34" to 37, "35–44" to 10, "45+" to 4),
                topCities = listOf("Yogyakarta" to 19, "Bandung" to 18, "Jakarta" to 17, "Semarang" to 10),
                aiFitSummary = "Kuat di video mix-and-match 3 outfit dari 1 kemeja. Sangat pas untuk brand fashion lokal."
            ),
            trendSeries = listOf(96.0, 102.0, 110.0, 118.0, 126.0, 134.0, 142.0),
            accentHex = 0xFF6366F1
        )
    )

    val videos: List<VideoAdItem> = listOf(
        VideoAdItem(
            id = "v1", title = "Tes UV Camera! Sunscreen 69rb ini bikin kaget seharian di luar",
            creatorId = "cr1", creatorHandle = "@nadya.glowup",
            productId = "p1", productName = "LuminGlow Sunscreen Serum SPF50+",
            category = "Kecantikan & Perawatan", durationSec = 28, isPaidAd = true,
            views = 3_420_000, likes = 248_000, comments = 8_920, shares = 34_100,
            gmvIdr = 1_480_000_000L, unitsSold = 21_449, gpmIdr = 432_748,
            roas = 4.8, ctrPct = 6.4, adSpendEstIdr = 308_000_000L, publishedAgoDays = 4, hookScore = 95,
            scriptSegments = listOf(
                ScriptSegment("0-3d", "Hook", "Jangan beli sunscreen sebelum kamu lihat hasil UV camera setelah 6 jam dipakai panas-panasan!"),
                ScriptSegment("3-11d", "Masalah", "Aku tuh paling males sunscreen yang bikin muka abu-abu, lengket, terus perih banget pas kena keringat."),
                ScriptSegment("11-23d", "Solusi & Demo", "Makanya aku pindah ke LuminGlow SPF50+. Lihat nih, dioles langsung nyerep jadi air, nol whitecast, dan di UV camera perlindungannya masih rapat banget."),
                ScriptSegment("23-28d", "CTA", "Mumpung stok promo Rp69rb masih ada, langsung cek keranjang kuning sekarang sebelum kehabisan shade!")
            ),
            accentHex = 0xFFEC4899
        ),
        VideoAdItem(
            id = "v2", title = "ASMR es batu 24 jam! Tumbler viral 900ml masih utuh pagi hari",
            creatorId = "cr4", creatorHandle = "@rumah.estetikina",
            productId = "p2", productName = "HydroFlasky Tumbler Stainless 900ml",
            category = "Rumah Tangga", durationSec = 22, isPaidAd = false,
            views = 4_890_000, likes = 412_000, comments = 14_200, shares = 62_400,
            gmvIdr = 1_310_000_000L, unitsSold = 11_008, gpmIdr = 267_893,
            roas = 0.0, ctrPct = 5.9, adSpendEstIdr = 0L, publishedAgoDays = 3, hookScore = 97,
            scriptSegments = listOf(
                ScriptSegment("0-3d", "Hook", "[Suara es batu gemerincing keras] Ini jam 7 pagi, padahal esnya aku masukin kemarin jam 8 pagi!"),
                ScriptSegment("3-9d", "Masalah", "Bete banget kan beli tumbler estetik tapi baru 2 jam airnya udah hangat dan berembun basahin tas."),
                ScriptSegment("9-18d", "Solusi & Demo", "HydroFlasky ini stainless 304, ada handle kokoh, muat di cup holder mobil, dan sama sekali nggak berembun di luar."),
                ScriptSegment("18-22d", "CTA", "Warna sage green sering sold out, buruan pilih warna favoritmu di keranjang kuning!")
            ),
            accentHex = 0xFF0EA5E9
        ),
        VideoAdItem(
            id = "v3", title = "Tes mic TWS 199rb di pinggir jalan macet Jakarta! Jernih parah?",
            creatorId = "cr2", creatorHandle = "@dimas.techid",
            productId = "p3", productName = "SoundPulse AirBuds Pro ANC TWS",
            category = "Elektronik & Gadget", durationSec = 36, isPaidAd = true,
            views = 2_610_000, likes = 184_000, comments = 6_410, shares = 21_900,
            gmvIdr = 1_190_000_000L, unitsSold = 5_979, gpmIdr = 455_938,
            roas = 5.2, ctrPct = 5.7, adSpendEstIdr = 228_000_000L, publishedAgoDays = 5, hookScore = 92,
            scriptSegments = listOf(
                ScriptSegment("0-4d", "Hook", "Cek cek 1-2! Aku lagi berdiri di samping bus kota, dan ini suara asli dari mic TWS harga 199 ribu!"),
                ScriptSegment("4-13d", "Masalah", "Banyak TWS murah yang bass-nya oke, tapi pas dipakai telepon atau zoom suaranya kayak di dalam ember."),
                ScriptSegment("13-29d", "Solusi & Demo", "SoundPulse AirBuds Pro punya ANC 38dB dan mode game low-latency. Baterai total 36 jam plus garansi 12 bulan tukar baru."),
                ScriptSegment("29-36d", "CTA", "Kalau cari TWS daily di bawah 200rb yang aman, langsung sikat lewat keranjang kuning di bawah!")
            ),
            accentHex = 0xFF2563EB
        ),
        VideoAdItem(
            id = "v4", title = "Kriuk pecah banget! Basreng daun jeruk 500gr full satu toples",
            creatorId = "cr5", creatorHandle = "@mukbang.fajar",
            productId = "p6", productName = "Basreng Pedas Daun Jeruk 500gr",
            category = "Makanan & Minuman", durationSec = 19, isPaidAd = false,
            views = 5_120_000, likes = 389_000, comments = 18_400, shares = 51_200,
            gmvIdr = 980_000_000L, unitsSold = 28_000, gpmIdr = 191_406,
            roas = 0.0, ctrPct = 7.2, adSpendEstIdr = 0L, publishedAgoDays = 2, hookScore = 96,
            scriptSegments = listOf(
                ScriptSegment("0-3d", "Hook", "[Gigit basreng kriuk dekat mic] Dengerin bunyi kriuknya! Ini basreng ikan tenggiri nggak keras sama sekali."),
                ScriptSegment("3-10d", "Masalah", "Sering kecewa beli basreng murah malah alot kayak batu dan bumbunya pelit banget?"),
                ScriptSegment("10-15d", "Solusi & Demo", "Lihat nih daun jeruknya melimpah, gurih pedasnya nampol, isinya penuh satu toples segel 500 gram."),
                ScriptSegment("15-19d", "CTA", "Cuma 35 ribuan! Cocok buat teman nonton malam ini, klik keranjang kuning!")
            ),
            accentHex = 0xFFF97316
        ),
        VideoAdItem(
            id = "v5", title = "Dapur sempit berantakan jadi estetik cuma modal 65rb!",
            creatorId = "cr4", creatorHandle = "@rumah.estetikina",
            productId = "p14", productName = "KaryaDapur Rak Bumbu Putar 360°",
            category = "Rumah Tangga", durationSec = 26, isPaidAd = true,
            views = 2_180_000, likes = 162_000, comments = 5_210, shares = 28_900,
            gmvIdr = 760_000_000L, unitsSold = 11_692, gpmIdr = 348_623,
            roas = 4.3, ctrPct = 5.4, adSpendEstIdr = 176_000_000L, publishedAgoDays = 6, hookScore = 90,
            scriptSegments = listOf(
                ScriptSegment("0-3d", "Hook", "Stop! Kalau botol kecapmu sering jatuh waktu nyari garam di belakang, kamu wajib punya alat 65rb ini."),
                ScriptSegment("3-11d", "Masalah", "Dapur kecil bikin meja numpuk dan kelihatan sempit padahal bumbunya cuma itu-itu aja."),
                ScriptSegment("11-21d", "Solusi & Demo", "Tinggal susun di rak putar 360 derajat ini. Mulus anti macet walau penuh botol kaca, bahannya juga anti selip."),
                ScriptSegment("21-26d", "CTA", "Auto rapi dalam 1 menit! Ambil harga diskonnya di keranjang kuning.")
            ),
            accentHex = 0xFF10B981
        ),
        VideoAdItem(
            id = "v6", title = "Review jujur 30 hari minum collagen 0 gula pasir — hasil nyata!",
            creatorId = "cr7", creatorHandle = "@dokter.sehatfit",
            productId = "p8", productName = "FitVital Collagen Drink Strawberry",
            category = "Kesehatan", durationSec = 42, isPaidAd = true,
            views = 1_640_000, likes = 118_000, comments = 4_890, shares = 16_400,
            gmvIdr = 840_000_000L, unitsSold = 6_511, gpmIdr = 512_195,
            roas = 3.9, ctrPct = 4.6, adSpendEstIdr = 215_000_000L, publishedAgoDays = 7, hookScore = 88,
            scriptSegments = listOf(
                ScriptSegment("0-4d", "Hook", "Jangan asal minum collagen kalau kandungan gulanya lebih tinggi dari kolagennya!"),
                ScriptSegment("4-16d", "Masalah", "Banyak yang berharap kulit glowing tapi malah breakout gara-gara pemanis gula pasir berlebih."),
                ScriptSegment("16-34d", "Solusi & Demo", "FitVital pakai Tripeptide Fish Collagen 1500mg dengan pemanis stevia 0 gula pasir, plus L-Glutathione dan Vitamin C."),
                ScriptSegment("34-42d", "CTA", "Dapatkan paket hemat 2 box dengan harga promo lewat keranjang kuning sekarang.")
            ),
            accentHex = 0xFF14B8A6
        ),
        VideoAdItem(
            id = "v7", title = "Swatch 3 shade ombre paling dicari kulit sawo matang!",
            creatorId = "cr8", creatorHandle = "@cici.racunshop",
            productId = "p10", productName = "LuminGlow Lip Velvet Blur Tint",
            category = "Kecantikan & Perawatan", durationSec = 21, isPaidAd = false,
            views = 1_920_000, likes = 194_000, comments = 7_110, shares = 24_800,
            gmvIdr = 690_000_000L, unitsSold = 12_545, gpmIdr = 359_375,
            roas = 0.0, ctrPct = 6.9, adSpendEstIdr = 0L, publishedAgoDays = 3, hookScore = 94,
            scriptSegments = listOf(
                ScriptSegment("0-3d", "Hook", "Ini kombinasi ombre 55 ribuan yang bikin teman sekampus nanyain terus!"),
                ScriptSegment("3-10d", "Masalah", "Susah banget nyari base ombre yang nggak bikin bibir pucat di kulit sawo matang."),
                ScriptSegment("10-17d", "Solusi & Demo", "Pakai LuminGlow shade 04 sebagai base, lalu tap shade 07 di tengah. Efek blur-nya halus banget dan stain awet 10 jam."),
                ScriptSegment("17-21d", "CTA", "Buruan checkout bundling 2 shade lebih murah di keranjang kuning!")
            ),
            accentHex = 0xFFDB2777
        ),
        VideoAdItem(
            id = "v8", title = "Nasi hangat + sambal cumi botol kaca = bahaya banget buat diet!",
            creatorId = "cr5", creatorHandle = "@mukbang.fajar",
            productId = "p16", productName = "RasaNusantara Sambal Cumi Asin 200gr",
            category = "Makanan & Minuman", durationSec = 24, isPaidAd = true,
            views = 2_450_000, likes = 178_000, comments = 6_920, shares = 22_300,
            gmvIdr = 620_000_000L, unitsSold = 15_897, gpmIdr = 253_061,
            roas = 4.6, ctrPct = 6.1, adSpendEstIdr = 135_000_000L, publishedAgoDays = 4, hookScore = 93,
            scriptSegments = listOf(
                ScriptSegment("0-3d", "Hook", "Awas gagal diet! Lihat ukuran cumi di dalam sambal harga 39 ribuan ini."),
                ScriptSegment("3-11d", "Masalah", "Bosan kan beli sambal cumi isinya cuma cabai doang, cuminya dicari nggak ketemu?"),
                ScriptSegment("11-19d", "Solusi & Demo", "RasaNusantara ini cuminya gede-gede, empuk, nggak amis, dan segel aluminium foil anti bocor sampai luar pulau."),
                ScriptSegment("19-24d", "CTA", "Stok anak kos wajib banget punya minimal 2 botol. Klik keranjang kuning!")
            ),
            accentHex = 0xFFEA580C
        )
    )

    val livestreams: List<LivestreamItem> = listOf(
        LivestreamItem(
            id = "l1", title = "FLASH SALE GAMIS CRINKLE! Try-On BB 45–90kg + Voucher 50%",
            creatorId = "cr3", creatorHandle = "@rani.hijabstyle",
            shopId = "s3", shopName = "ModestaHijab Official",
            category = "Fashion Muslim & Wanita", productSource = "Afiliasi",
            startTimeLabel = "Hari ini, 19:00 WIB", durationMinutes = 245,
            peakViewers = 18_420, avgViewers = 6_840, totalViews = 412_000,
            gmvIdr = 1_240_000_000L, unitsSold = 9_612, gpmIdr = 3_009_708,
            conversionPct = 5.8, avgWatchSec = 192,
            promotedProductIds = listOf("p5", "p13", "p11"),
            viewerTimeline = listOf(1200, 3400, 5800, 8200, 12400, 18420, 14100, 9800, 11200, 8600, 5400, 3900),
            gmvTimeline = listOf(18.0, 52.0, 88.0, 124.0, 185.0, 290.0, 210.0, 142.0, 168.0, 118.0, 74.0, 48.0),
            keyMoments = listOf(
                KeyMoment(45, "Spill warna Sage Green", 8200, 124_000_000),
                KeyMoment(105, "Flash Sale 100 pcs pertama", 18420, 290_000_000),
                KeyMoment(170, "Bundling Gamis + Pashmina", 11200, 168_000_000)
            ),
            hostTips = "Pace try-on berganti warna tiap 6–8 menit menjaga retensi penonton. Selalu sebutkan TB/BB model dan beri hitungan mundur 60 detik sebelum flash sale ditutup.",
            accentHex = 0xFF8B5CF6
        ),
        LivestreamItem(
            id = "l2", title = "PAYDAY BEAUTY FEST! Sunscreen & Moisturizer Buy 1 Get 1 Mini",
            creatorId = "cr1", creatorHandle = "@nadya.glowup",
            shopId = "s1", shopName = "LuminGlow Official ID",
            category = "Kecantikan & Perawatan", productSource = "Toko Sendiri",
            startTimeLabel = "Kemarin, 20:00 WIB", durationMinutes = 190,
            peakViewers = 24_600, avgViewers = 8_920, totalViews = 528_000,
            gmvIdr = 1_580_000_000L, unitsSold = 22_890, gpmIdr = 2_992_424,
            conversionPct = 6.2, avgWatchSec = 215,
            promotedProductIds = listOf("p1", "p4", "p10"),
            viewerTimeline = listOf(2100, 5600, 9400, 15200, 24600, 19800, 16400, 14200, 11800, 9200, 6800, 4200),
            gmvTimeline = listOf(29.0, 78.0, 134.0, 218.0, 345.0, 268.0, 224.0, 190.0, 154.0, 112.0, 78.0, 46.0),
            keyMoments = listOf(
                KeyMoment(35, "Live demo UV camera", 9400, 134_000_000),
                KeyMoment(80, "Drop Voucher Eksklusif 35%", 24600, 345_000_000),
                KeyMoment(135, "Q&A kulit berjerawat + Lip Tint", 14200, 190_000_000)
            ),
            hostTips = "Demo tekstur langsung di punggung tangan + UV camera saat peak penonton menaikkan add-to-cart 2.4x lipat dibanding hanya bicara spesifikasi.",
            accentHex = 0xFFEC4899
        ),
        LivestreamItem(
            id = "l3", title = "SPESIAL GADGET MALAM: Cek Mic TWS & Powerbank MagSafe Live",
            creatorId = "cr2", creatorHandle = "@dimas.techid",
            shopId = "s5", shopName = "SoundPulse Audio ID",
            category = "Elektronik & Gadget", productSource = "Afiliasi",
            startTimeLabel = "Kemarin, 21:00 WIB", durationMinutes = 150,
            peakViewers = 11_800, avgViewers = 4_250, totalViews = 218_000,
            gmvIdr = 790_000_000L, unitsSold = 4_180, gpmIdr = 3_623_853,
            conversionPct = 4.1, avgWatchSec = 178,
            promotedProductIds = listOf("p3", "p12"),
            viewerTimeline = listOf(900, 2400, 4600, 7200, 11800, 9600, 8100, 6400, 5200, 3800, 2600, 1800),
            gmvTimeline = listOf(14.0, 38.0, 76.0, 118.0, 196.0, 154.0, 128.0, 96.0, 72.0, 48.0, 32.0, 21.0),
            keyMoments = listOf(
                KeyMoment(40, "Perbandingan ANC pakai kipas angin", 7200, 118_000_000),
                KeyMoment(65, "Giveaway & Drop stok 50 unit", 11800, 196_000_000)
            ),
            hostTips = "Siapkan dua perangkat perbandingan nyata (tanpa ANC vs dengan ANC) agar penonton merasakan nilai produk secara langsung.",
            accentHex = 0xFF2563EB
        ),
        LivestreamItem(
            id = "l4", title = "BORONG BASRENG & SAMBAL CUMI! Tebus Murah Mulai 19 Ribu",
            creatorId = "cr5", creatorHandle = "@mukbang.fajar",
            shopId = "s8", shopName = "RasaNusantara Snacks",
            category = "Makanan & Minuman", productSource = "Afiliasi",
            startTimeLabel = "2 hari lalu, 12:00 WIB", durationMinutes = 165,
            peakViewers = 15_200, avgViewers = 5_640, totalViews = 342_000,
            gmvIdr = 680_000_000L, unitsSold = 19_428, gpmIdr = 1_988_304,
            conversionPct = 6.9, avgWatchSec = 148,
            promotedProductIds = listOf("p6", "p16"),
            viewerTimeline = listOf(1500, 4800, 9200, 15200, 12800, 10400, 8600, 7200, 6100, 4900, 3600, 2400),
            gmvTimeline = listOf(21.0, 68.0, 132.0, 218.0, 184.0, 146.0, 118.0, 94.0, 76.0, 58.0, 41.0, 26.0),
            keyMoments = listOf(
                KeyMoment(30, "Makan nasi hangat jam makan siang", 9200, 132_000_000),
                KeyMoment(55, "Paket combo 2 toples + sambal", 15200, 218_000_000)
            ),
            hostTips = "Jam makan siang (11:45–13:30) dan malam (20:00–22:00) adalah golden hour untuk konversi makanan pedas.",
            accentHex = 0xFFF97316
        ),
        LivestreamItem(
            id = "l5", title = "MPASI CHECKLIST IBU BARU: Demo Suction & Tips Anti-GTM",
            creatorId = "cr6", creatorHandle = "@mamakayla.mpasi",
            shopId = "s7", shopName = "NusaBaby Care Official",
            category = "Ibu & Bayi", productSource = "Toko Sendiri",
            startTimeLabel = "2 hari lalu, 10:00 WIB", durationMinutes = 120,
            peakViewers = 6_420, avgViewers = 2_890, totalViews = 138_000,
            gmvIdr = 490_000_000L, unitsSold = 5_157, gpmIdr = 3_550_724,
            conversionPct = 6.7, avgWatchSec = 234,
            promotedProductIds = listOf("p9", "p7"),
            viewerTimeline = listOf(720, 1980, 3420, 5120, 6420, 5800, 4920, 4120, 3400, 2700, 2100, 1500),
            gmvTimeline = listOf(12.0, 32.0, 58.0, 88.0, 114.0, 96.0, 81.0, 64.0, 52.0, 40.0, 31.0, 22.0),
            keyMoments = listOf(
                KeyMoment(50, "Tes tarik piring suction di meja kaca", 6420, 114_000_000),
                KeyMoment(85, "Demo chopper MPASI lembut", 4120, 64_000_000)
            ),
            hostTips = "Sapa nama bayi/usia bulan penonton agar tercipta kedekatan emosional sebelum menawarkan paket MPASI.",
            accentHex = 0xFFF59E0B
        ),
        LivestreamItem(
            id = "l6", title = "RESTOCK WARNA SAGE & LILAC! Tumbler 900ml Anti Tumpah",
            creatorId = "cr4", creatorHandle = "@rumah.estetikina",
            shopId = "s4", shopName = "HydroFlasky Indonesia",
            category = "Rumah Tangga", productSource = "Afiliasi",
            startTimeLabel = "3 hari lalu, 19:30 WIB", durationMinutes = 135,
            peakViewers = 13_900, avgViewers = 5_120, totalViews = 264_000,
            gmvIdr = 810_000_000L, unitsSold = 6_806, gpmIdr = 3_068_181,
            conversionPct = 5.4, avgWatchSec = 165,
            promotedProductIds = listOf("p2", "p14"),
            viewerTimeline = listOf(1100, 3600, 7400, 10800, 13900, 11200, 8900, 7400, 6100, 4800, 3400, 2200),
            gmvTimeline = listOf(16.0, 54.0, 112.0, 168.0, 228.0, 178.0, 138.0, 110.0, 88.0, 66.0, 44.0, 29.0),
            keyMoments = listOf(
                KeyMoment(48, "Tes balik tumbler isi air penuh", 13900, 228_000_000)
            ),
            hostTips = "Selalu lakukan tes balik tumbler berisi air es di depan kamera setiap 15 menit untuk meyakinkan penonton baru yang baru bergabung.",
            accentHex = 0xFF0EA5E9
        )
    )

    val tutorials: List<TutorialItem> = listOf(
        TutorialItem(
            id = "t1", title = "Cara Riset Produk Winning & Blue Ocean", duration = "3 mnt", level = "Pemula",
            summary = "Temukan produk komisi tinggi dengan persaingan masih rendah sebelum pasar jenuh.",
            steps = listOf(
                "Buka menu Lainnya > Kategori dan urutkan berdasarkan Blue Ocean Score tertinggi.",
                "Pilih sub-kategori dengan pertumbuhan >40% dan CR5 di bawah 30%.",
                "Pindah ke tab Produk, terapkan filter Komisi ≥15% dan Pertumbuhan ≥30%.",
                "Cek Detail Produk > AI Analisis Ulasan untuk melihat keluhan kompetitor yang bisa kamu perbaiki."
            )
        ),
        TutorialItem(
            id = "t2", title = "Strategi Pilih Kreator Afiliasi ROI Tinggi", duration = "4 mnt", level = "Menengah",
            summary = "Fokus pada Micro/Nano creator berkonversi tinggi dibanding hanya mengejar jumlah follower.",
            steps = listOf(
                "Buka tab Kreator lalu filter tier Nano atau Micro.",
                "Urutkan berdasarkan Konversi atau GPM tertinggi.",
                "Buka Detail Kreator untuk memeriksa kecocokan usia & kota audiens.",
                "Tekan Salin Kontak atau Tambah ke AfiliasiBoost untuk mengirim pesan outreach otomatis."
            )
        ),
        TutorialItem(
            id = "t3", title = "Impor Data Asli CSV dari TikTok Seller Center", duration = "2 mnt", level = "Semua",
            summary = "Gunakan data penjualan asli tokomu sendiri secara gratis di dalam TokoData.",
            steps = listOf(
                "Ekspor file CSV produk dari TikTok Seller Center / Shopee.",
                "Buka menu Lainnya > Impor / Ekspor Data CSV.",
                "Format kolom: nama,kategori,toko,harga,komisi,gmv,terjual,growth,rating.",
                "Semua produk yang kamu impor langsung masuk ke ranking, grafik KPI, dan analisis TokoPilot AI!"
            )
        ),
        TutorialItem(
            id = "t4", title = "Membongkar Skrip Video Viral & Rewrite AI", duration = "3 mnt", level = "Pemula",
            summary = "Pelajari struktur Hook 3 detik, Masalah, Solusi, dan CTA dari video GMV tertinggi.",
            steps = listOf(
                "Buka tab Konten > Video & Iklan lalu urutkan berdasarkan GMV atau ROAS.",
                "Ketuk salah satu video untuk membuka breakdown Skrip Video per detik.",
                "Pilih gaya tulis ulang (Hard-Selling / Storytelling / Edukasi / POV) untuk membuat skrip baru.",
                "Salin skrip atau buka AI Studio > SkripClip untuk variasi hook tambahan."
            )
        )
    )
}
