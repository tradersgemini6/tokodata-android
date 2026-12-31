package com.tokodata.analytics.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.data.model.FollowTargetType
import com.tokodata.analytics.data.model.ProductSort
import com.tokodata.analytics.data.seed.SeedData
import com.tokodata.analytics.domain.LocalAiEngine
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.AvatarSquare
import com.tokodata.analytics.ui.components.ChannelMixBar
import com.tokodata.analytics.ui.components.DonutChannelChart
import com.tokodata.analytics.ui.components.FollowStarButton
import com.tokodata.analytics.ui.components.GrowthChip
import com.tokodata.analytics.ui.components.KpiMetricCard
import com.tokodata.analytics.ui.components.RankBadge
import com.tokodata.analytics.ui.components.SectionHeader
import com.tokodata.analytics.ui.components.SparklineChart
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.components.TrendAreaChart
import com.tokodata.analytics.ui.theme.AccentAmber
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.ChannelLiveColor
import com.tokodata.analytics.ui.theme.DeclineRed
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel
import com.tokodata.analytics.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    state: MainUiState,
    vm: MainViewModel,
    onOpenProduct: (String) -> Unit
) {
    val context = LocalContext.current
    val cur = state.settings.currency
    val filter = state.productFilter
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + Filter + Export Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = filter.query,
                onValueChange = { q -> vm.updateProductFilter { copy(query = q) } },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Cari produk, brand, toko...", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        IconButton(onClick = { vm.updateProductFilter { copy(query = "") } }) {
                            Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp)
            )
            IconButton(onClick = { showFilterSheet = true }) {
                Icon(Icons.Rounded.FilterList, "Filter", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { vm.exportProductsCsv(context) }) {
                Icon(Icons.Rounded.Download, "Ekspor CSV", tint = GrowthGreen)
            }
        }

        // Saved Custom Filter Presets
        if (state.presets.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(state.presets, key = { it.id }) { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { vm.applyPreset(preset) },
                        label = { Text("★ ${preset.name}", style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.Close,
                                null,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { vm.deletePreset(preset.id) }
                            )
                        }
                    )
                }
            }
        }

        // Category L1 chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(SeedData.categoriesL1) { cat ->
                FilterChip(
                    selected = filter.categoryL1 == cat,
                    onClick = { vm.updateProductFilter { copy(categoryL1 = cat) } },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                )
            }
        }

        // Sort chips + count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${state.filteredProducts.size} produk",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ProductSort.entries) { sort ->
                    FilterChip(
                        selected = filter.sort == sort,
                        onClick = { vm.updateProductFilter { copy(sort = sort) } },
                        label = { Text(sort.labelId, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(state.filteredProducts, key = { _, p -> p.id }) { idx, p ->
                val followed = state.isFollowed(p.id, FollowTargetType.PRODUCT)
                AnalyticsCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenProduct(p.id) }
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RankBadge(idx + 1)
                            Spacer(Modifier.width(8.dp))
                            AvatarSquare(p.iconCode, p.accentHex, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    p.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "${p.shopName} • ${p.categoryL1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FollowStarButton(
                                isFollowed = followed,
                                onToggle = {
                                    vm.toggleFollow(
                                        p.id,
                                        FollowTargetType.PRODUCT,
                                        p.name,
                                        "GMV ${Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur)} • Kom ${p.commissionPct}%"
                                    )
                                }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("GMV", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text("Terjual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.formatCountCompact(p.unitsSold), style = MaterialTheme.typography.titleSmall)
                            }
                            Column {
                                Text("Harga", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.formatMoneyCompact(p.priceIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall)
                            }
                            SparklineChart(
                                values = p.dailyGmvSeries,
                                lineColor = if (p.growthPct >= 0) GrowthGreen else DeclineRed,
                                modifier = Modifier.width(56.dp).height(26.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            GrowthChip(p.growthPct)
                            TagPill("Kom ${p.commissionPct}%", AccentAmber)
                            TagPill("★ ${p.rating}", Color(0xFF0EA5E9))
                            if (p.badge != null) TagPill(p.badge, if (p.isImported) GrowthGreen else ChannelLiveColor)
                        }
                        Spacer(Modifier.height(8.dp))
                        ChannelMixBar(p.videoSharePct, p.liveSharePct, p.mallSharePct)
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter Lanjutan Produk", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { vm.resetProductFilter() }) { Text("Reset") }
                }

                Text("Komisi Afiliasi Minimum: ${filter.minCommission.toInt()}%", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = filter.minCommission.toFloat(),
                    onValueChange = { v -> vm.updateProductFilter { copy(minCommission = v.toDouble()) } },
                    valueRange = 0f..25f
                )

                Text(
                    "Harga Maksimum: ${if (filter.maxPriceIdr <= 0L) "Semua" else Formatters.formatMoneyFull(filter.maxPriceIdr.toDouble(), cur)}",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = (filter.maxPriceIdr / 1000f).coerceIn(0f, 300f),
                    onValueChange = { v ->
                        val max = if (v < 10f) 0L else (v.toLong() * 1000L)
                        vm.updateProductFilter { copy(maxPriceIdr = max) }
                    },
                    valueRange = 0f..300f
                )

                Text("Pertumbuhan Minimum: ${filter.minGrowth.toInt()}%", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = filter.minGrowth.toFloat().coerceIn(-50f, 100f),
                    onValueChange = { v -> vm.updateProductFilter { copy(minGrowth = v.toDouble()) } },
                    valueRange = -50f..100f
                )

                Text("Kanal Dominan", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Semua", "Video", "Live", "Kartu Produk")) { ch ->
                        FilterChip(
                            selected = filter.channelFilter == ch,
                            onClick = { vm.updateProductFilter { copy(channelFilter = ch) } },
                            label = { Text(ch) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            showFilterSheet = false
                            showSavePresetDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Simpan Preset")
                    }
                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Terapkan (${state.filteredProducts.size})")
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Simpan Preset Filter") },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text("Nama preset (mis: Komisi Tinggi)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.saveCurrentPreset(presetName)
                    presetName = ""
                    showSavePresetDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenCreator: (String) -> Unit,
    onOpenShop: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenLive: (String) -> Unit,
    onOpenSkripClip: () -> Unit
) {
    val product = state.products.find { it.id == productId }
    val cur = state.settings.currency
    if (product == null) {
        BoxErrorScreen("Produk tidak ditemukan", onBack)
        return
    }
    val followed = state.isFollowed(product.id, FollowTargetType.PRODUCT)
    val relatedCreators = state.creators.filter { product.id in it.promotedProductIds }
    val relatedVideos = state.videos.filter { it.productId == product.id }
    val relatedLives = state.livestreams.filter { product.id in it.promotedProductIds }

    // Interactive Profit & Commission Calculator state
    var simUnits by remember(product.id) { mutableIntStateOf(100) }
    var simAdCost by remember(product.id) { mutableDoubleStateOf((product.priceIdr * 0.04).coerceAtLeast(1000.0)) }
    var simCogs by remember(product.id) { mutableDoubleStateOf(product.priceIdr * 0.45) }
    val profit = LocalAiEngine.calculateProfit(
        priceIdr = product.priceIdr.toDouble(),
        commissionPct = product.commissionPct,
        unitsTarget = simUnits,
        adCostPerUnitIdr = simAdCost,
        costOfGoodsIdr = simCogs
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Produk", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                },
                actions = {
                    FollowStarButton(
                        isFollowed = followed,
                        onToggle = {
                            vm.toggleFollow(
                                product.id,
                                FollowTargetType.PRODUCT,
                                product.name,
                                "GMV ${Formatters.formatMoneyCompact(product.gmvIdr.toDouble(), cur)}"
                            )
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnalyticsCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top) {
                        AvatarSquare(product.iconCode, product.accentHex, size = 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${product.categoryL1} › ${product.categoryL2}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    Formatters.formatMoneyFull(product.priceIdr.toDouble(), cur),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TagPill("Komisi ${product.commissionPct}%", AccentAmber)
                                TagPill("★ ${product.rating} (${Formatters.formatCountCompact(product.reviewCount.toLong())})", Color(0xFF0EA5E9))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Toko: ${product.shopName} →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.clickable { if (product.shopId != "imported") onOpenShop(product.shopId) }
                            )
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        "GMV (${state.settings.dateRange.labelId})",
                        Formatters.formatMoneyCompact(product.gmvIdr.toDouble(), cur),
                        growthPct = product.growthPct,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        "Unit Terjual",
                        Formatters.formatCountCompact(product.unitsSold),
                        subtitle = "${product.creatorCount} kreator",
                        accentColor = GrowthGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                AnalyticsCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("Tren GMV Harian (Ketuk / geser grafik)", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        TrendAreaChart(
                            values = product.dailyGmvSeries.map { it * 1_000_000.0 },
                            lineColor = BrandBlue,
                            valueFormatter = { Formatters.formatMoneyCompact(it, cur) }
                        )
                    }
                }
            }

            item {
                AnalyticsCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("Bauran Kanal Penjualan", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        DonutChannelChart(
                            videoPct = product.videoSharePct,
                            livePct = product.liveSharePct,
                            mallPct = product.mallSharePct,
                            centerTitle = "Total",
                            centerValue = Formatters.formatMoneyCompact(product.gmvIdr.toDouble(), cur)
                        )
                    }
                }
            }

            // AI Product Summary (Kalodata Product Detail Summary)
            item {
                AiInsightBox(
                    title = "AI Ringkasan Produk & Nilai Jual",
                    body = buildString {
                        appendLine(product.aiSummary)
                        appendLine()
                        appendLine("Target Audiens: ${product.targetAudience}")
                        appendLine("Selling Points:")
                        product.sellingPoints.forEach { appendLine("• $it") }
                    }
                )
            }

            // AI Buyer Review Analysis
            item {
                AnalyticsCard(modifier = Modifier.fillMaxWidth()) {
                    val ri = product.reviewInsight
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("AI Analisis Ulasan Pembeli", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagPill("Positif ${ri.positivePct}%", GrowthGreen)
                            TagPill("Netral ${ri.neutralPct}%", AccentAmber)
                            TagPill("Negatif ${ri.negativePct}%", DeclineRed)
                        }
                        Text("👍 Pujian Utama:", style = MaterialTheme.typography.labelMedium, color = GrowthGreen)
                        ri.praises.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        Text("⚠️ Keluhan Berulang:", style = MaterialTheme.typography.labelMedium, color = DeclineRed)
                        ri.complaints.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        Text("❓ Pertanyaan Umum:", style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                        ri.questions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            // Interactive Affiliate & Seller Profit Calculator
            item {
                AnalyticsCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader("🧮 Kalkulator Komisi & Profit", "Buat Skrip", onOpenSkripClip)
                        Text("Target Penjualan: $simUnits pcs", style = MaterialTheme.typography.bodySmall)
                        Slider(value = simUnits.toFloat(), onValueChange = { simUnits = it.toInt() }, valueRange = 10f..1000f)

                        Text("Estimasi Biaya Iklan / pcs: ${Formatters.formatMoneyFull(simAdCost, cur)}", style = MaterialTheme.typography.bodySmall)
                        Slider(value = simAdCost.toFloat(), onValueChange = { simAdCost = it.toDouble() }, valueRange = 0f..(product.priceIdr * 0.25f))

                        Text("HPP / Modal Seller per pcs: ${Formatters.formatMoneyFull(simCogs, cur)}", style = MaterialTheme.typography.bodySmall)
                        Slider(value = simCogs.toFloat(), onValueChange = { simCogs = it.toDouble() }, valueRange = 0f..(product.priceIdr * 0.8f))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Laba Bersih Afiliator", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    Formatters.formatMoneyFull(profit.affiliateNetProfit, cur),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (profit.affiliateNetProfit >= 0) GrowthGreen else DeclineRed
                                )
                                Text("Komisi kotor ${Formatters.formatMoneyCompact(profit.affiliateCommissionTotal, cur)}", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Laba Bersih Seller", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    Formatters.formatMoneyFull(profit.sellerNetProfit, cur),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (profit.sellerNetProfit >= 0) BrandBlue else DeclineRed
                                )
                                Text("Margin ${Formatters.formatPct(profit.sellerMarginPct)}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            if (relatedCreators.isNotEmpty()) {
                item { SectionHeader("Kreator Terkait (${relatedCreators.size})") }
                items(relatedCreators) { c ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenCreator(c.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarSquare(c.displayName.take(2), c.accentHex, 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.handle, style = MaterialTheme.typography.titleSmall)
                                Text("${c.tier} • Konversi ${c.conversionRatePct}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                        }
                    }
                }
            }

            if (relatedVideos.isNotEmpty()) {
                item { SectionHeader("Video Promosi Terkait (${relatedVideos.size})") }
                items(relatedVideos) { v ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenVideo(v.id) }) {
                        Column {
                            Text(v.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${v.creatorHandle} • ${Formatters.formatCountCompact(v.views)} views • GMV ${Formatters.formatMoneyCompact(v.gmvIdr.toDouble(), cur)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (relatedLives.isNotEmpty()) {
                item { SectionHeader("Sesi Livestream Terkait (${relatedLives.size})") }
                items(relatedLives) { l ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenLive(l.id) }) {
                        Column {
                            Text(l.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${l.creatorHandle} • Peak ${Formatters.formatCountCompact(l.peakViewers.toLong())} • GMV ${Formatters.formatMoneyCompact(l.gmvIdr.toDouble(), cur)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChannelLiveColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BoxErrorScreen(message: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Star, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onBack) { Text("Kembali") }
    }
}
