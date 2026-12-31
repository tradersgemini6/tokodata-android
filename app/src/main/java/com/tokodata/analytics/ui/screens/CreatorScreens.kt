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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.data.model.CreatorSort
import com.tokodata.analytics.data.model.FollowTargetType
import com.tokodata.analytics.data.model.OutreachStatus
import com.tokodata.analytics.domain.LocalAiEngine
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.AvatarSquare
import com.tokodata.analytics.ui.components.FollowStarButton
import com.tokodata.analytics.ui.components.GrowthChip
import com.tokodata.analytics.ui.components.HorizontalBarDistribution
import com.tokodata.analytics.ui.components.KpiMetricCard
import com.tokodata.analytics.ui.components.RankBadge
import com.tokodata.analytics.ui.components.SectionHeader
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.components.TrendAreaChart
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.BrandIndigo
import com.tokodata.analytics.ui.theme.ChannelLiveColor
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel
import com.tokodata.analytics.util.Formatters

@Composable
fun CreatorListScreen(
    state: MainUiState,
    vm: MainViewModel,
    onOpenCreator: (String) -> Unit
) {
    val context = LocalContext.current
    val cur = state.settings.currency
    var query by remember { mutableStateOf("") }
    var tierFilter by remember { mutableStateOf("Semua") }
    var focusFilter by remember { mutableStateOf("Semua") }
    var sort by remember { mutableStateOf(CreatorSort.GMV) }

    val filtered = remember(state.creators, query, tierFilter, focusFilter, sort) {
        val q = query.trim().lowercase()
        val list = state.creators.filter { c ->
            (q.isEmpty() || c.handle.lowercase().contains(q) || c.displayName.lowercase().contains(q) || c.niche.lowercase().contains(q)) &&
                (tierFilter == "Semua" || c.tier == tierFilter) &&
                (focusFilter == "Semua" || c.contentFocus == focusFilter)
        }
        when (sort) {
            CreatorSort.GMV -> list.sortedByDescending { it.gmvIdr }
            CreatorSort.FOLLOWERS -> list.sortedByDescending { it.followerCount }
            CreatorSort.CONVERSION -> list.sortedByDescending { it.conversionRatePct }
            CreatorSort.ENGAGEMENT -> list.sortedByDescending { it.engagementRatePct }
            CreatorSort.GPM -> list.sortedByDescending { it.gpmIdr }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Cari @kreator atau niche...", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(12.dp)
            )
            IconButton(onClick = { vm.exportCreatorsCsv(context) }) {
                Icon(Icons.Rounded.Download, "Ekspor Kreator + Kontak", tint = GrowthGreen)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(listOf("Semua", "Nano", "Micro", "Macro", "Mega")) { tier ->
                FilterChip(
                    selected = tierFilter == tier,
                    onClick = { tierFilter = tier },
                    label = { Text(tier, style = MaterialTheme.typography.labelSmall) }
                )
            }
            items(listOf("Video", "Live", "Hybrid")) { f ->
                FilterChip(
                    selected = focusFilter == f,
                    onClick = { focusFilter = if (focusFilter == f) "Semua" else f },
                    label = { Text(f, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(CreatorSort.entries) { s ->
                FilterChip(
                    selected = sort == s,
                    onClick = { sort = s },
                    label = { Text("Urut: ${s.labelId}", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(filtered, key = { _, c -> c.id }) { idx, c ->
                val followed = state.isFollowed(c.id, FollowTargetType.CREATOR)
                AnalyticsCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenCreator(c.id) }
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RankBadge(idx + 1)
                            Spacer(Modifier.width(8.dp))
                            AvatarSquare(c.displayName.take(2), c.accentHex, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.handle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${c.displayName} • ${Formatters.formatCountCompact(c.followerCount)} flw",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    TagPill(c.tier, BrandIndigo)
                                    TagPill(c.contentFocus, if (c.contentFocus == "Live") ChannelLiveColor else BrandBlue)
                                }
                            }
                            FollowStarButton(
                                isFollowed = followed,
                                onToggle = {
                                    vm.toggleFollow(c.id, FollowTargetType.CREATOR, c.handle, "${c.tier} • ${c.niche}")
                                }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MiniStat("GMV", Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur), BrandBlue)
                            MiniStat("GPM", Formatters.formatMoneyCompact(c.gpmIdr.toDouble(), cur))
                            MiniStat("Konversi", "${c.conversionRatePct}%", GrowthGreen)
                            MiniStat("ER", "${c.engagementRatePct}%")
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GrowthChip(c.growthPct)
                            Text(c.niche, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorDetailScreen(
    creatorId: String,
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenLive: (String) -> Unit
) {
    val creator = state.creators.find { it.id == creatorId }
    val cur = state.settings.currency
    if (creator == null) {
        BoxErrorScreen("Kreator tidak ditemukan", onBack)
        return
    }
    val followed = state.isFollowed(creator.id, FollowTargetType.CREATOR)
    val products = state.products.filter { it.id in creator.promotedProductIds }
    val videos = state.videos.filter { it.creatorId == creator.id }
    val lives = state.livestreams.filter { it.creatorId == creator.id }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var scheduleTime by remember { mutableStateOf("Besok, 19:30 WIB") }
    var scheduleNote by remember { mutableStateOf("Pantau flash sale & produk baru") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Kreator", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                },
                actions = {
                    FollowStarButton(
                        isFollowed = followed,
                        onToggle = {
                            vm.toggleFollow(creator.id, FollowTargetType.CREATOR, creator.handle, "${creator.tier} • ${creator.niche}")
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
                        AvatarSquare(creator.displayName.take(2), creator.accentHex, 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(creator.handle, style = MaterialTheme.typography.titleLarge)
                            Text("${creator.displayName} • ${creator.niche}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TagPill(creator.tier, BrandIndigo)
                                TagPill(creator.contentFocus, BrandBlue)
                                TagPill("${Formatters.formatCountCompact(creator.followerCount)} Flw", GrowthGreen)
                            }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        "GMV (${state.settings.dateRange.labelId})",
                        Formatters.formatMoneyCompact(creator.gmvIdr.toDouble(), cur),
                        growthPct = creator.growthPct,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        "GPM / 1000 Views",
                        Formatters.formatMoneyCompact(creator.gpmIdr.toDouble(), cur),
                        subtitle = "Konversi ${creator.conversionRatePct}%",
                        accentColor = GrowthGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val prod = products.firstOrNull() ?: state.products.first()
                            val msg = LocalAiEngine.generateOutreachMessage(creator, prod, prod.commissionPct + 2.0)
                            vm.saveOutreach(creator, prod, OutreachStatus.SAVED, "Ditambahkan dari Detail Kreator", msg)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Handshake, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ke Outreach", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showScheduleDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Event, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pantau Live", maxLines = 1)
                    }
                }
            }

            // Contacts Card (free outreach info copy)
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Kontak Outreach (Gratis Salin & Ekspor)", style = MaterialTheme.typography.titleSmall)
                        ContactRow("Email", creator.email) { vm.copyToClipboard("Email", creator.email) }
                        ContactRow("WhatsApp", creator.whatsapp) { vm.copyToClipboard("WhatsApp", creator.whatsapp) }
                        ContactRow("Telegram", creator.telegram) { vm.copyToClipboard("Telegram", creator.telegram) }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Tren GMV Kreator", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        TrendAreaChart(
                            values = creator.trendSeries.map { it * 10_000_000.0 },
                            lineColor = Color(creator.accentHex),
                            valueFormatter = { Formatters.formatMoneyCompact(it, cur) },
                            labelPrefix = "Minggu"
                        )
                    }
                }
            }

            item {
                AiInsightBox(
                    title = "AI Ringkasan Kecocokan Audiens",
                    body = creator.audienceDemo.aiFitSummary
                )
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    val d = creator.audienceDemo
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Demografi Audiens", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagPill("Wanita ${d.femalePct}%", ChannelLiveColor)
                            TagPill("Pria ${d.malePct}%", BrandBlue)
                        }
                        Text("Usia Penonton", style = MaterialTheme.typography.labelMedium)
                        HorizontalBarDistribution(d.ageDistribution, BrandIndigo)
                        Text("Top Kota", style = MaterialTheme.typography.labelMedium)
                        HorizontalBarDistribution(d.topCities, GrowthGreen)
                    }
                }
            }

            if (products.isNotEmpty()) {
                item { SectionHeader("Produk Dipromosikan (${products.size})") }
                items(products) { p ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenProduct(p.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarSquare(p.iconCode, p.accentHex, 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Kom ${p.commissionPct}% • ${Formatters.formatMoneyCompact(p.priceIdr.toDouble(), cur)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(Formatters.formatMoneyCompact(p.gmvIdr.toDouble(), cur), style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                        }
                    }
                }
            }

            if (videos.isNotEmpty()) {
                item { SectionHeader("Video Terbaru (${videos.size})") }
                items(videos) { v ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenVideo(v.id) }) {
                        Column {
                            Text(v.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                            Text("${Formatters.formatCountCompact(v.views)} views • GMV ${Formatters.formatMoneyCompact(v.gmvIdr.toDouble(), cur)}", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                        }
                    }
                }
            }

            if (lives.isNotEmpty()) {
                item { SectionHeader("Sesi Live (${lives.size})") }
                items(lives) { l ->
                    AnalyticsCard(Modifier.fillMaxWidth(), onClick = { onOpenLive(l.id) }) {
                        Column {
                            Text(l.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                            Text("${l.startTimeLabel} • Peak ${Formatters.formatCountCompact(l.peakViewers.toLong())}", style = MaterialTheme.typography.labelSmall, color = ChannelLiveColor)
                        }
                    }
                }
            }
        }
    }

    if (showScheduleDialog) {
        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text("Jadwalkan Pantau / Rekam Live") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Simpan pengingat sesi Live ${creator.handle} ke daftar pantauan lokal.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = scheduleTime, onValueChange = { scheduleTime = it }, label = { Text("Waktu Live") }, singleLine = true)
                    OutlinedTextField(value = scheduleNote, onValueChange = { scheduleNote = it }, label = { Text("Catatan") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.scheduleLiveReminder(creator.id, creator.handle, "Pantau Live ${creator.displayName}", scheduleTime, scheduleNote)
                    showScheduleDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}

@Composable
private fun ContactRow(label: String, value: String, onCopy: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Rounded.ContentCopy, "Salin $label", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}
