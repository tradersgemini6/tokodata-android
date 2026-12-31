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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.data.model.ContentTone
import com.tokodata.analytics.data.model.LiveSort
import com.tokodata.analytics.data.model.VideoSort
import com.tokodata.analytics.domain.LocalAiEngine
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.AvatarSquare
import com.tokodata.analytics.ui.components.DualLineChart
import com.tokodata.analytics.ui.components.KpiMetricCard
import com.tokodata.analytics.ui.components.RankBadge
import com.tokodata.analytics.ui.components.SectionHeader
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
fun ContentHubScreen(
    initialTab: Int,
    state: MainUiState,
    vm: MainViewModel,
    onOpenVideo: (String) -> Unit,
    onOpenLive: (String) -> Unit
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val cur = state.settings.currency

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Video & Iklan (${state.videos.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Livestream (${state.livestreams.size})") })
        }

        if (tab == 0) {
            var adFilter by remember { mutableStateOf("Semua") }
            var videoSort by remember { mutableStateOf(VideoSort.GMV) }
            val list = remember(state.videos, adFilter, videoSort) {
                val f = state.videos.filter {
                    when (adFilter) {
                        "Iklan" -> it.isPaidAd
                        "Organik" -> !it.isPaidAd
                        else -> true
                    }
                }
                when (videoSort) {
                    VideoSort.GMV -> f.sortedByDescending { it.gmvIdr }
                    VideoSort.VIEWS -> f.sortedByDescending { it.views }
                    VideoSort.ROAS -> f.sortedByDescending { it.roas }
                    VideoSort.UNITS -> f.sortedByDescending { it.unitsSold }
                }
            }

            Column(Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(listOf("Semua", "Organik", "Iklan")) { f ->
                        FilterChip(selected = adFilter == f, onClick = { adFilter = f }, label = { Text(f, style = MaterialTheme.typography.labelSmall) })
                    }
                    items(VideoSort.entries) { s ->
                        FilterChip(selected = videoSort == s, onClick = { videoSort = s }, label = { Text("Urut: ${s.labelId}", style = MaterialTheme.typography.labelSmall) })
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(list, key = { _, v -> v.id }) { idx, v ->
                        AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenVideo(v.id) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RankBadge(idx + 1)
                                    Spacer(Modifier.width(8.dp))
                                    TagPill(if (v.isPaidAd) "Iklan • ROAS ${v.roas}x" else "Organik Viral", if (v.isPaidAd) BrandBlue else GrowthGreen)
                                    Spacer(Modifier.width(6.dp))
                                    TagPill("Hook ${v.hookScore}", AccentAmber)
                                    Spacer(Modifier.weight(1f))
                                    Text("${v.durationSec}d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(v.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${v.creatorHandle} • ${v.productName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GMV ${Formatters.formatMoneyCompact(v.gmvIdr.toDouble(), cur)}", style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                                    Text("${Formatters.formatCountCompact(v.views)} views", style = MaterialTheme.typography.labelSmall)
                                    Text("CTR ${v.ctrPct}%", style = MaterialTheme.typography.labelSmall, color = GrowthGreen)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            var sourceFilter by remember { mutableStateOf("Semua") }
            var liveSort by remember { mutableStateOf(LiveSort.GMV) }
            val list = remember(state.livestreams, sourceFilter, liveSort) {
                val f = state.livestreams.filter {
                    sourceFilter == "Semua" || it.productSource == sourceFilter
                }
                when (liveSort) {
                    LiveSort.GMV -> f.sortedByDescending { it.gmvIdr }
                    LiveSort.PEAK -> f.sortedByDescending { it.peakViewers }
                    LiveSort.GPM -> f.sortedByDescending { it.gpmIdr }
                    LiveSort.UNITS -> f.sortedByDescending { it.unitsSold }
                }
            }

            Column(Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(listOf("Semua", "Toko Sendiri", "Afiliasi")) { f ->
                        FilterChip(selected = sourceFilter == f, onClick = { sourceFilter = f }, label = { Text(f, style = MaterialTheme.typography.labelSmall) })
                    }
                    items(LiveSort.entries) { s ->
                        FilterChip(selected = liveSort == s, onClick = { liveSort = s }, label = { Text("Urut: ${s.labelId}", style = MaterialTheme.typography.labelSmall) })
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(list, key = { _, l -> l.id }) { idx, l ->
                        AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenLive(l.id) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RankBadge(idx + 1)
                                    Spacer(Modifier.width(8.dp))
                                    TagPill("LIVE", ChannelLiveColor)
                                    Spacer(Modifier.width(6.dp))
                                    TagPill(l.productSource, BrandIndigo)
                                    Spacer(Modifier.weight(1f))
                                    Text(Formatters.formatMinutes(l.durationMinutes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(l.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${l.creatorHandle} • ${l.shopName} • ${l.startTimeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GMV ${Formatters.formatMoneyCompact(l.gmvIdr.toDouble(), cur)}", style = MaterialTheme.typography.titleSmall, color = ChannelLiveColor)
                                    Text("Peak ${Formatters.formatCountCompact(l.peakViewers.toLong())}", style = MaterialTheme.typography.labelSmall)
                                    Text("Konv ${l.conversionPct}%", style = MaterialTheme.typography.labelSmall, color = GrowthGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    videoId: String,
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCreator: (String) -> Unit
) {
    val video = state.videos.find { it.id == videoId }
    val cur = state.settings.currency
    if (video == null) {
        BoxErrorScreen("Video tidak ditemukan", onBack)
        return
    }
    var selectedTone by remember { mutableStateOf(ContentTone.HARD_SELL) }
    var rewritten by remember(video.id) { mutableStateOf<String?>(null) }
    val fullScript = remember(video.id) {
        video.scriptSegments.joinToString("\n\n") { "[${it.timeRange}] ${it.phase}:\n${it.text}" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analisis Video & Skrip", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TagPill(if (video.isPaidAd) "Iklan Berbayar" else "Organik Viral", if (video.isPaidAd) BrandBlue else GrowthGreen)
                            TagPill("Hook Score ${video.hookScore}/100", AccentAmber)
                            TagPill("${video.durationSec} detik", BrandIndigo)
                        }
                        Text(video.title, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onOpenCreator(video.creatorId) }) { Text(video.creatorHandle) }
                            OutlinedButton(onClick = { onOpenProduct(video.productId) }) { Text("Lihat Produk") }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard("GMV Video", Formatters.formatMoneyCompact(video.gmvIdr.toDouble(), cur), subtitle = "${Formatters.formatCountCompact(video.unitsSold)} terjual", modifier = Modifier.weight(1f))
                    KpiMetricCard("Views", Formatters.formatCountCompact(video.views), subtitle = "CTR ${video.ctrPct}%", accentColor = GrowthGreen, modifier = Modifier.weight(1f))
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMini("Likes", Formatters.formatCountCompact(video.likes))
                        StatMini("Komen", Formatters.formatCountCompact(video.comments))
                        StatMini("Share", Formatters.formatCountCompact(video.shares))
                        StatMini("ROAS", if (video.roas > 0) "${video.roas}x" else "Organik")
                    }
                }
            }

            // Original extracted script
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "📝 Ekstraksi Struktur Skrip",
                            actionLabel = "Salin Skrip",
                            onAction = { vm.copyToClipboard("Skrip Video", fullScript) }
                        )
                        video.scriptSegments.forEach { seg ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                TagPill(seg.timeRange, BrandBlue, Modifier.width(62.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(seg.phase, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(seg.text, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            // AI Script Rewrite Tool
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("✨ AI Tulis Ulang Skrip (Gratis)", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ContentTone.entries) { tone ->
                                FilterChip(
                                    selected = selectedTone == tone,
                                    onClick = { selectedTone = tone },
                                    label = { Text(tone.labelId, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Button(
                            onClick = { rewritten = LocalAiEngine.rewriteScript(video, selectedTone) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buat Variasi Skrip Baru")
                        }
                        rewritten?.let { result ->
                            AiInsightBox("Skrip Baru (${selectedTone.labelId})", result)
                            OutlinedButton(
                                onClick = { vm.copyToClipboard("Skrip AI", result) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Salin Skrip AI")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveDetailScreen(
    liveId: String,
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCreator: (String) -> Unit
) {
    val live = state.livestreams.find { it.id == liveId }
    val cur = state.settings.currency
    if (live == null) {
        BoxErrorScreen("Sesi Livestream tidak ditemukan", onBack)
        return
    }
    val promoted = state.products.filter { it.id in live.promotedProductIds }
    val highlightIdx = remember(live.id) {
        live.keyMoments.map { km ->
            ((km.minuteMark.toFloat() / live.durationMinutes.coerceAtLeast(1)) * (live.viewerTimeline.size - 1)).toInt()
                .coerceIn(0, live.viewerTimeline.lastIndex)
        }.toSet()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analisis Livestream", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TagPill("LIVE • ${live.productSource}", ChannelLiveColor)
                            TagPill(Formatters.formatMinutes(live.durationMinutes), BrandIndigo)
                            TagPill(live.startTimeLabel, BrandBlue)
                        }
                        Text(live.title, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onOpenCreator(live.creatorId) }) { Text(live.creatorHandle) }
                            Button(onClick = {
                                vm.scheduleLiveReminder(
                                    live.creatorId,
                                    live.creatorHandle,
                                    "Sesi lanjutan: ${live.shopName}",
                                    "Jadwal berikutnya (cek jam yang sama)",
                                    "Pelajari moment peak & strategi bundling"
                                )
                            }) {
                                Icon(Icons.Rounded.Event, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ingatkan Live")
                            }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard("GMV Live", Formatters.formatMoneyCompact(live.gmvIdr.toDouble(), cur), subtitle = "${Formatters.formatCountCompact(live.unitsSold)} terjual", accentColor = ChannelLiveColor, modifier = Modifier.weight(1f))
                    KpiMetricCard("Peak Viewers", Formatters.formatCountCompact(live.peakViewers.toLong()), subtitle = "Avg ${Formatters.formatCountCompact(live.avgViewers.toLong())}", accentColor = BrandBlue, modifier = Modifier.weight(1f))
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Grafik Menit-ke-Menit: Penonton vs Lonjakan GMV", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        DualLineChart(
                            seriesA = live.viewerTimeline.map { it.toDouble() },
                            seriesB = live.gmvTimeline,
                            highlightIndices = highlightIdx
                        )
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("⚡ Key Moments Lonjakan Penjualan", style = MaterialTheme.typography.titleSmall)
                        live.keyMoments.forEach { km ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                TagPill("Menit ${km.minuteMark}", AccentAmber)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(km.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("${Formatters.formatCountCompact(km.viewers.toLong())} penonton • Lonjakan ${Formatters.formatMoneyCompact(km.gmvSpikeIdr.toDouble(), cur)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item {
                AiInsightBox("💡 Analisis Host & Pace Live", live.hostTips)
            }

            item { SectionHeader("Produk Dipromosikan (${promoted.size})") }
            items(promoted) { p ->
                AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenProduct(p.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarSquare(p.iconCode, p.accentHex, 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Harga ${Formatters.formatMoneyFull(p.priceIdr.toDouble(), cur)} • Kom ${p.commissionPct}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
