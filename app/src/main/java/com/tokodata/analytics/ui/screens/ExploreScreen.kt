package com.tokodata.analytics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.data.model.FollowTargetType
import com.tokodata.analytics.data.model.TutorialItem
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.AvatarSquare
import com.tokodata.analytics.ui.components.ChannelMixBar
import com.tokodata.analytics.ui.components.DemoDataBanner
import com.tokodata.analytics.ui.components.FollowStarButton
import com.tokodata.analytics.ui.components.GrowthChip
import com.tokodata.analytics.ui.components.KpiMetricCard
import com.tokodata.analytics.ui.components.RankBadge
import com.tokodata.analytics.ui.components.SectionHeader
import com.tokodata.analytics.ui.components.SparklineChart
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.theme.AccentAmber
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.BrandIndigo
import com.tokodata.analytics.ui.theme.ChannelLiveColor
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel
import com.tokodata.analytics.util.Formatters

@Composable
fun ExploreScreen(
    state: MainUiState,
    vm: MainViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenCreator: (String) -> Unit,
    onOpenShop: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenLive: (String) -> Unit,
    onGoTabProducts: () -> Unit,
    onGoTabCreators: () -> Unit,
    onGoTabContent: (Int) -> Unit,
    onOpenCategories: () -> Unit,
    onOpenShops: () -> Unit,
    onOpenAiStudio: (Int) -> Unit,
    onOpenDataTools: () -> Unit
) {
    val cur = state.settings.currency
    var subTab by remember { mutableIntStateOf(0) }
    var activeTutorial by remember { mutableStateOf<TutorialItem?>(null) }

    val totalGmv = remember(state.categories) {
        state.categories.filter { it.level == 1 }.sumOf { it.gmvIdr.toDouble() }
    }
    val totalUnits = remember(state.categories) {
        state.categories.filter { it.level == 1 }.sumOf { it.unitsSold }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            listOf("Jelajah", "Tren Live", "Diikuti (${state.follows.size})", "Panduan").forEachIndexed { idx, title ->
                Tab(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            fontWeight = if (subTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (subTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    DemoDataBanner(
                        importedCount = state.importedCount,
                        onImportClick = onOpenDataTools
                    )
                }

                // Live Google Trends preview strip (auto-fetched on startup!)
                if (state.liveTrends.isNotEmpty()) {
                    item {
                        AnalyticsCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { subTab = 1 }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TagPill("LIVE • Google Trends ${state.settings.market.code}", ChannelLiveColor)
                                    Text("Lihat semua →", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                                }
                                Text(
                                    text = state.liveTrends.take(3).joinToString(" • ") { "${it.title} (${it.approxTraffic})" },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // TokoPilot AI Hero Card (mirrors Kalopilot on Explore)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAiStudio(0) },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(BrandBlue, BrandIndigo)))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "TokoPilot AI • 100% Gratis",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        "Tanya tren produk winning, kategori blue ocean, atau strategi live dalam bahasa Indonesia.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Module Shortcuts (All Kalodata modules)
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item { QuickShortcut("Kategori", Icons.Rounded.Category, Color(0xFF0EA5E9), onOpenCategories) }
                        item { QuickShortcut("Toko & Brand", Icons.Rounded.Storefront, Color(0xFF8B5CF6), onOpenShops) }
                        item { QuickShortcut("Video & Ads", Icons.Rounded.VideoLibrary, Color(0xFF2563EB)) { onGoTabContent(0) } }
                        item { QuickShortcut("Livestream", Icons.Rounded.LiveTv, ChannelLiveColor) { onGoTabContent(1) } }
                        item { QuickShortcut("SkripClip AI", Icons.Rounded.PlayCircle, Color(0xFFF59E0B)) { onOpenAiStudio(1) } }
                        item { QuickShortcut("Impor CSV", Icons.Rounded.CloudUpload, GrowthGreen, onOpenDataTools) }
                    }
                }

                // Market KPI Pulse
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard(
                            label = "GMV Pasar ${state.settings.market.code}",
                            value = Formatters.formatMoneyCompact(totalGmv, cur),
                            growthPct = 34.8,
                            accentColor = BrandBlue,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            label = "Total Terjual",
                            value = Formatters.formatCountCompact(totalUnits),
                            growthPct = 28.4,
                            subtitle = state.settings.dateRange.labelId,
                            accentColor = GrowthGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Channel Distribution Snapshot
                item {
                    AnalyticsCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text("Bauran Kanal Penjualan (${state.settings.platform.labelId})", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(10.dp))
                            ChannelMixBar(videoPct = 51, livePct = 36, mallPct = 13)
                        }
                    }
                }

                // Top 3 Winning Products
                item { SectionHeader("🔥 Produk Winning Teratas", "Lihat Semua", onGoTabProducts) }
                itemsIndexed(state.products.sortedByDescending { it.gmvIdr }.take(3)) { idx, p ->
                    AnalyticsCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenProduct(p.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RankBadge(idx + 1)
                            Spacer(Modifier.width(10.dp))
                            AvatarSquare(p.iconCode, p.accentHex, size = 42.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    GrowthChip(p.growthPct)
                                    TagPill("Kom ${p.commissionPct}%", AccentAmber)
                                }
                            }
                            SparklineChart(p.dailyGmvSeries, GrowthGreen, Modifier.width(46.dp).height(26.dp))
                        }
                    }
                }

                // Top 3 Creators
                item { SectionHeader("🤝 Kreator Afiliasi Terbaik", "Lihat Semua", onGoTabCreators) }
                itemsIndexed(state.creators.sortedByDescending { it.gmvIdr }.take(3)) { idx, c ->
                    AnalyticsCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenCreator(c.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RankBadge(idx + 1)
                            Spacer(Modifier.width(10.dp))
                            AvatarSquare(c.displayName.take(2), c.accentHex, size = 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.handle, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text("${c.tier} • ${c.niche} • Konv ${c.conversionRatePct}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text("ER ${c.engagementRatePct}%", style = MaterialTheme.typography.labelSmall, color = GrowthGreen)
                            }
                        }
                    }
                }

                // Top Shops
                item { SectionHeader("🏪 Toko Terlaris", "Semua Toko", onOpenShops) }
                itemsIndexed(state.shops.sortedByDescending { it.gmvIdr }.take(3)) { idx, s ->
                    AnalyticsCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenShop(s.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RankBadge(idx + 1)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(s.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (s.isMallOfficial) TagPill("Mall", Color(0xFF7C3AED))
                                }
                                Text("${s.mainCategory} • ${s.affiliateCreators} kreator", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Formatters.formatMoneyCompact(s.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall)
                                GrowthChip(s.growthPct)
                            }
                        }
                    }
                }

                // Top Video & Live snapshot
                item {
                    SectionHeader(
                        title = "🎬 Video Viral & Live Populer",
                        actionLabel = "Buka Konten",
                        onAction = { onGoTabContent(0) }
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.videos.sortedByDescending { it.gmvIdr }.take(3)) { v ->
                            AnalyticsCard(
                                modifier = Modifier.width(240.dp),
                                onClick = { onOpenVideo(v.id) }
                            ) {
                                Column {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        TagPill(if (v.isPaidAd) "Iklan • ROAS ${v.roas}x" else "Organik Viral", if (v.isPaidAd) BrandBlue else GrowthGreen)
                                        Text("${v.durationSec}d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(v.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(6.dp))
                                    Text("GMV ${Formatters.formatMoneyCompact(v.gmvIdr.toDouble(), cur)} • ${Formatters.formatCountCompact(v.views)} views", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        items(state.livestreams.sortedByDescending { it.gmvIdr }.take(2)) { l ->
                            AnalyticsCard(
                                modifier = Modifier.width(240.dp),
                                onClick = { onOpenLive(l.id) }
                            ) {
                                Column {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        TagPill("LIVE • ${Formatters.formatCountCompact(l.peakViewers.toLong())} peak", ChannelLiveColor)
                                        Text(Formatters.formatMinutes(l.durationMinutes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(l.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(6.dp))
                                    Text("GMV ${Formatters.formatMoneyCompact(l.gmvIdr.toDouble(), cur)} • ${l.creatorHandle}", style = MaterialTheme.typography.labelSmall, color = ChannelLiveColor)
                                }
                            }
                        }
                    }
                }
            }

            // My Following tab
            1 -> if (state.follows.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Star, null, tint = AccentAmber.copy(alpha = 0.7f), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Belum ada item diikuti", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tekan ikon bintang (★) di daftar Produk, Kreator, atau Toko untuk menyimpan ke pantauan Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.follows, key = { "${it.targetType}_${it.targetId}" }) { item ->
                        val type = FollowTargetType.entries.find { it.name == item.targetType } ?: FollowTargetType.PRODUCT
                        AnalyticsCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                when (type) {
                                    FollowTargetType.PRODUCT -> onOpenProduct(item.targetId)
                                    FollowTargetType.CREATOR -> onOpenCreator(item.targetId)
                                    FollowTargetType.SHOP -> onOpenShop(item.targetId)
                                }
                            }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                val (badge, color) = when (type) {
                                    FollowTargetType.PRODUCT -> "Produk" to BrandBlue
                                    FollowTargetType.CREATOR -> "Kreator" to ChannelLiveColor
                                    FollowTargetType.SHOP -> "Toko" to BrandIndigo
                                }
                                Column(Modifier.weight(1f)) {
                                    TagPill(badge, color)
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                FollowStarButton(
                                    isFollowed = true,
                                    onToggle = { vm.toggleFollow(item.targetId, type, item.title, item.subtitle) }
                                )
                            }
                        }
                    }
                }
            }

            // Tutorials tab
            3 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.tutorials) { t ->
                    AnalyticsCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { activeTutorial = t }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TagPill(t.level, BrandBlue)
                                    TagPill(t.duration, GrowthGreen)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(t.title, style = MaterialTheme.typography.titleSmall)
                                Text(t.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }

    activeTutorial?.let { tut ->
        AlertDialog(
            onDismissRequest = { activeTutorial = null },
            title = { Text(tut.title, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tut.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    tut.steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeTutorial = null }) { Text("Mengerti") }
            }
        )
    }
}

@Composable
private fun QuickShortcut(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(86.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
