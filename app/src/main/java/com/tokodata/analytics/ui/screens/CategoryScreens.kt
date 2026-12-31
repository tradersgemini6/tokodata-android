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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.ChannelMixBar
import com.tokodata.analytics.ui.components.DonutChannelChart
import com.tokodata.analytics.ui.components.GrowthChip
import com.tokodata.analytics.ui.components.HorizontalBarDistribution
import com.tokodata.analytics.ui.components.KpiMetricCard
import com.tokodata.analytics.ui.components.RankBadge
import com.tokodata.analytics.ui.components.SparklineChart
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.components.TrendAreaChart
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onSelectCategoryForProducts: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var levelFilter by remember { mutableIntStateOf(0) } // 0=All, 1/2/3
    var sortBlueOcean by remember { mutableStateOf(false) }
    val cur = state.settings.currency
    val l1Cats = remember(state.categories) { state.categories.filter { it.level == 1 } }
    val totalGmv = remember(l1Cats) { l1Cats.sumOf { it.gmvIdr.toDouble() }.coerceAtLeast(1.0) }
    val totalUnits = remember(l1Cats) { l1Cats.sumOf { it.unitsSold } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kategori & Gambaran Pasar", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Gambaran Pasar") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Analisis Kategori (L1–L3)") })
            }

            if (tab == 0) {
                val combinedTrend = remember(l1Cats) {
                    (0 until 7).map { dayIdx -> l1Cats.sumOf { it.trendSeries.getOrElse(dayIdx) { 0.0 } } * 1_000_000_000.0 }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiMetricCard(
                                "Total GMV ${state.settings.market.labelId}",
                                Formatters.formatMoneyCompact(totalGmv, cur),
                                growthPct = 34.8,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                "Volume Terjual",
                                Formatters.formatCountCompact(totalUnits),
                                subtitle = state.settings.dateRange.labelId,
                                accentColor = GrowthGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        AnalyticsCard(Modifier.fillMaxWidth()) {
                            Column {
                                Text("Tren GMV Makro Pasar", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(8.dp))
                                TrendAreaChart(
                                    values = combinedTrend,
                                    lineColor = BrandBlue,
                                    valueFormatter = { Formatters.formatMoneyCompact(it, cur) },
                                    labelPrefix = "Periode"
                                )
                            }
                        }
                    }

                    item {
                        AnalyticsCard(Modifier.fillMaxWidth()) {
                            Column {
                                Text("Kontribusi Kanal Nasional", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(10.dp))
                                DonutChannelChart(
                                    videoPct = 51, livePct = 36, mallPct = 13,
                                    centerTitle = "Pasar",
                                    centerValue = state.settings.market.code
                                )
                            }
                        }
                    }

                    item {
                        AnalyticsCard(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Pangsa Pasar Kategori L1", style = MaterialTheme.typography.titleSmall)
                                HorizontalBarDistribution(
                                    items = l1Cats.sortedByDescending { it.gmvIdr }.map { c ->
                                        c.name.substringBefore(" ") to ((c.gmvIdr / totalGmv) * 100).toInt().coerceAtLeast(1)
                                    },
                                    barColor = BrandBlue
                                )
                            }
                        }
                    }

                    item {
                        val bestBlue = state.categories.maxByOrNull { it.blueOceanScore }
                        AiInsightBox(
                            "Peluang Blue Ocean Terbaik Saat Ini",
                            if (bestBlue != null) {
                                "Sub-kategori ${bestBlue.name} (L${bestBlue.level}) mencetak Blue Ocean Score ${bestBlue.blueOceanScore}/100 dengan pertumbuhan ${Formatters.formatGrowth(bestBlue.growthPct)} dan konsentrasi CR5 hanya ${bestBlue.cr5ConcentrationPct}% (persaingan belum dikuasai pemain besar)."
                            } else "Pilih rentang waktu untuk melihat rekomendasi."
                        )
                    }
                }
            } else {
                val filtered = remember(state.categories, levelFilter, sortBlueOcean) {
                    val base = if (levelFilter == 0) state.categories else state.categories.filter { it.level == levelFilter }
                    if (sortBlueOcean) base.sortedByDescending { it.blueOceanScore } else base.sortedByDescending { it.gmvIdr }
                }

                Column(Modifier.fillMaxSize()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(listOf(0 to "Semua", 1 to "Level L1", 2 to "Level L2", 3 to "Level L3")) { (lvl, label) ->
                            FilterChip(selected = levelFilter == lvl, onClick = { levelFilter = lvl }, label = { Text(label, style = MaterialTheme.typography.labelSmall) })
                        }
                        item {
                            FilterChip(
                                selected = sortBlueOcean,
                                onClick = { sortBlueOcean = !sortBlueOcean },
                                label = { Text("🌊 Blue Ocean", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(filtered, key = { _, c -> c.id }) { idx, c ->
                            AnalyticsCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val targetL1 = if (c.level == 1) c.name else c.parentName ?: "Semua"
                                    onSelectCategoryForProducts(targetL1)
                                }
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RankBadge(idx + 1)
                                        Spacer(Modifier.width(8.dp))
                                        Column(Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(c.name, style = MaterialTheme.typography.titleSmall)
                                                TagPill("L${c.level}", Color(c.accentHex))
                                            }
                                            c.parentName?.let {
                                                Text("Induk: $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        SparklineChart(c.trendSeries, GrowthGreen, Modifier.width(50.dp).height(24.dp))
                                    }

                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("GMV ${Formatters.formatMoneyCompact(c.gmvIdr.toDouble(), cur)}", style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                                        GrowthChip(c.growthPct)
                                        TagPill("Blue Ocean ${c.blueOceanScore}", if (c.blueOceanScore >= 80) GrowthGreen else Color(0xFF0EA5E9))
                                    }
                                    Text(
                                        "CR5: ${c.cr5ConcentrationPct}% • ${Formatters.formatCountCompact(c.productCount.toLong())} produk • ${Formatters.formatCountCompact(c.creatorCount.toLong())} kreator",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ChannelMixBar(c.videoSharePct, c.liveSharePct, c.mallSharePct)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
