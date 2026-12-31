package com.tokodata.analytics.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.tokodata.analytics.data.model.ShopItem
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
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.BrandIndigo
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel
import com.tokodata.analytics.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopBrandScreen(
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenShop: (String) -> Unit
) {
    val context = LocalContext.current
    val cur = state.settings.currency
    var tab by remember { mutableIntStateOf(0) }
    var showCompare by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Toko & Brand", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                },
                actions = {
                    IconButton(onClick = { showCompare = true }) {
                        Icon(Icons.AutoMirrored.Rounded.CompareArrows, "Bandingkan Toko", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { vm.exportShopsCsv(context) }) {
                        Icon(Icons.Rounded.Download, "Ekspor Toko CSV", tint = GrowthGreen)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Ranking Toko (${state.shops.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Brand (${state.brands.size})") })
            }

            if (tab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(state.shops.sortedByDescending { it.gmvIdr }, key = { _, s -> s.id }) { idx, s ->
                        val followed = state.isFollowed(s.id, FollowTargetType.SHOP)
                        AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenShop(s.id) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RankBadge(idx + 1)
                                    Spacer(Modifier.width(8.dp))
                                    AvatarSquare(s.name.take(2), s.accentHex, 42.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(s.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (s.isMallOfficial) TagPill("Mall", Color(0xFF7C3AED))
                                        }
                                        Text("${s.mainCategory} • ${s.city}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    FollowStarButton(
                                        isFollowed = followed,
                                        onToggle = {
                                            vm.toggleFollow(s.id, FollowTargetType.SHOP, s.name, "GMV ${Formatters.formatMoneyCompact(s.gmvIdr.toDouble(), cur)}")
                                        }
                                    )
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("GMV ${Formatters.formatMoneyCompact(s.gmvIdr.toDouble(), cur)}", style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                                    GrowthChip(s.growthPct)
                                    Text("${s.affiliateCreators} kreator", style = MaterialTheme.typography.labelSmall)
                                    SparklineChart(s.trendSeries, GrowthGreen, Modifier.width(44.dp).height(22.dp))
                                }
                                ChannelMixBar(s.videoSharePct, s.liveSharePct, s.mallSharePct)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(state.brands.sortedByDescending { it.totalGmvIdr }, key = { _, b -> b.id }) { idx, b ->
                        val brandShops = state.shops.filter { it.id in b.shopIds }
                        AnalyticsCard(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RankBadge(idx + 1)
                                    Spacer(Modifier.width(8.dp))
                                    AvatarSquare(b.name.take(3), b.accentHex, 42.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(b.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${b.category} • Pangsa ${b.marketSharePct}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    GrowthChip(b.growthPct)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GMV ${Formatters.formatMoneyCompact(b.totalGmvIdr.toDouble(), cur)}", style = MaterialTheme.typography.titleSmall, color = BrandIndigo)
                                    Text("${brandShops.size} toko • ${b.skuCount} SKU", style = MaterialTheme.typography.labelSmall)
                                    Text("${b.creatorCount} kreator", style = MaterialTheme.typography.labelSmall)
                                }
                                Text(b.positioning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (brandShops.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        brandShops.forEach { sh ->
                                            OutlinedButton(onClick = { onOpenShop(sh.id) }) {
                                                Text(sh.name.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompare && state.shops.size >= 2) {
        val sorted = state.shops.sortedByDescending { it.gmvIdr }
        val shopA = sorted[0]
        val shopB = sorted[1]
        AlertDialog(
            onDismissRequest = { showCompare = false },
            title = { Text("Perbandingan Kompetitor", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompareRow("Toko", shopA.name.substringBefore(" "), shopB.name.substringBefore(" "), bold = true)
                    CompareRow("GMV", Formatters.formatMoneyCompact(shopA.gmvIdr.toDouble(), cur), Formatters.formatMoneyCompact(shopB.gmvIdr.toDouble(), cur))
                    CompareRow("Pertumbuhan", Formatters.formatGrowth(shopA.growthPct), Formatters.formatGrowth(shopB.growthPct))
                    CompareRow("AOV", Formatters.formatMoneyCompact(shopA.avgOrderValueIdr.toDouble(), cur), Formatters.formatMoneyCompact(shopB.avgOrderValueIdr.toDouble(), cur))
                    CompareRow("Kreator", "${shopA.affiliateCreators}", "${shopB.affiliateCreators}")
                    CompareRow("Video / Live", "${shopA.videoSharePct}% / ${shopA.liveSharePct}%", "${shopB.videoSharePct}% / ${shopB.liveSharePct}%")
                    CompareRow("Rating", "★ ${shopA.rating}", "★ ${shopB.rating}")
                }
            },
            confirmButton = { TextButton(onClick = { showCompare = false }) { Text("Tutup") } }
        )
    }
}

@Composable
private fun CompareRow(label: String, a: String, b: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(a, style = MaterialTheme.typography.labelSmall, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold, color = BrandBlue, modifier = Modifier.weight(1f))
        Text(b, style = MaterialTheme.typography.labelSmall, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold, color = BrandIndigo, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopDetailScreen(
    shopId: String,
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCreator: (String) -> Unit
) {
    val shop: ShopItem? = state.shops.find { it.id == shopId }
    val cur = state.settings.currency
    if (shop == null) {
        BoxErrorScreen("Toko tidak ditemukan", onBack)
        return
    }
    val followed = state.isFollowed(shop.id, FollowTargetType.SHOP)
    val shopProducts = state.products.filter { it.shopId == shop.id }
    val shopCreators = state.creators.filter { shop.id in it.partnerShopIds }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Toko", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                },
                actions = {
                    FollowStarButton(
                        isFollowed = followed,
                        onToggle = {
                            vm.toggleFollow(shop.id, FollowTargetType.SHOP, shop.name, "GMV ${Formatters.formatMoneyCompact(shop.gmvIdr.toDouble(), cur)}")
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarSquare(shop.name.take(2), shop.accentHex, 52.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(shop.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (shop.isMallOfficial) TagPill("Mall", Color(0xFF7C3AED))
                            }
                            Text("Brand: ${shop.brandName} • ${shop.city} • ★ ${shop.rating}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard("GMV Toko", Formatters.formatMoneyCompact(shop.gmvIdr.toDouble(), cur), growthPct = shop.growthPct, modifier = Modifier.weight(1f))
                    KpiMetricCard("AOV (Rata-rata)", Formatters.formatMoneyCompact(shop.avgOrderValueIdr.toDouble(), cur), subtitle = "${shop.activeProducts} SKU", accentColor = GrowthGreen, modifier = Modifier.weight(1f))
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Tren Penjualan Toko", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        TrendAreaChart(
                            values = shop.trendSeries.map { it * 100_000_000.0 },
                            lineColor = Color(shop.accentHex),
                            valueFormatter = { Formatters.formatMoneyCompact(it, cur) },
                            labelPrefix = "Minggu"
                        )
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Bauran Kanal Penjualan", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        DonutChannelChart(shop.videoSharePct, shop.liveSharePct, shop.mallSharePct, "Kanal", "100%")
                    }
                }
            }

            if (shopProducts.isNotEmpty()) {
                item { SectionHeader("Produk Terlaris Toko (${shopProducts.size})") }
                items(shopProducts) { p ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenProduct(p.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarSquare(p.iconCode, p.accentHex, 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Kom ${p.commissionPct}% • ${Formatters.formatCountCompact(p.unitsSold)} terjual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                        }
                    }
                }
            }

            if (shopCreators.isNotEmpty()) {
                item { SectionHeader("Kreator Afiliasi Toko (${shopCreators.size})") }
                items(shopCreators) { c ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenCreator(c.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarSquare(c.displayName.take(2), c.accentHex, 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.handle, style = MaterialTheme.typography.titleSmall)
                                Text("${c.tier} • Konv ${c.conversionRatePct}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall, color = BrandIndigo)
                        }
                    }
                }
            }
        }
    }
}
