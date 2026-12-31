package com.tokodata.analytics.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.RankBadge
import com.tokodata.analytics.ui.components.SectionHeader
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.BrandIndigo
import com.tokodata.analytics.ui.theme.ChannelLiveColor
import com.tokodata.analytics.ui.theme.DeclineRed
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel

@Composable
fun LiveTrendsTab(
    state: MainUiState,
    vm: MainViewModel,
    onAskAiTopic: (String) -> Unit
) {
    val context = LocalContext.current

    fun openExternal(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            vm.notify("Tidak dapat membuka link di browser.")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Live status banner
        item {
            AiInsightBox(
                title = "🔴 Tren Live Otomatis — ${state.settings.market.flag} ${state.settings.market.labelId}",
                body = if (state.trendsUpdatedLabel.isNotBlank()) {
                    "Sumber: Google Trends RSS Resmi (Gratis, tanpa API key & tanpa upload manual). ${state.trendsUpdatedLabel}."
                } else {
                    "Otomatis menarik pencarian yang sedang viral hari ini dari Google Trends RSS resmi — gratis & tanpa daftar akun."
                }
            )
        }

        // Official free TikTok Creative Center shortcuts
        item {
            SectionHeader("Pintasan Resmi TikTok Creative Center")
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedButton(onClick = { openExternal("https://ads.tiktok.com/business/creativecenter/inspiration/topads/pc/en") }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Top Ads Viral", style = MaterialTheme.typography.labelSmall)
                    }
                }
                item {
                    OutlinedButton(onClick = { openExternal("https://ads.tiktok.com/business/creativecenter/inspiration/popular/hashtag/pc/en") }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Hashtag Trending", style = MaterialTheme.typography.labelSmall)
                    }
                }
                item {
                    OutlinedButton(onClick = { openExternal("https://trends.google.co.id/trending?geo=${state.settings.market.code}") }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Google Trends Web", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Refresh header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Topik Sedang Viral (${state.liveTrends.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(
                    onClick = { vm.refreshLiveTrends(silent = false) },
                    enabled = !state.isLoadingTrends
                ) {
                    if (state.isLoadingTrends) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, "Refresh Tren Live", tint = BrandBlue)
                    }
                }
            }
        }

        // Loading / Error states
        if (state.isLoadingTrends && state.liveTrends.isEmpty()) {
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Menarik tren live ${state.settings.market.labelId}...")
                    }
                }
            }
        } else if (state.trendsError != null && state.liveTrends.isEmpty()) {
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WifiOff, null, tint = DeclineRed, modifier = Modifier.size(28.dp))
                        Text(state.trendsError, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { vm.refreshLiveTrends(silent = false) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
        }

        itemsIndexed(state.liveTrends, key = { idx, t -> "${idx}_${t.title}" }) { idx, item ->
            AnalyticsCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RankBadge(idx + 1)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                TagPill("${item.approxTraffic} pencarian", GrowthGreen)
                                if (item.pictureSource.isNotBlank()) {
                                    TagPill(item.pictureSource, BrandIndigo)
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                val hook = "POV: Semua orang lagi cari \"${item.title}\" hari ini! Ini peluang produk & sudut konten yang bisa kamu angkat di TikTok Shop."
                                vm.copyToClipboard("Ide Hook Viral", hook)
                            }
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, "Salin Ide Hook", tint = ChannelLiveColor, modifier = Modifier.size(18.dp))
                        }
                    }

                    item.newsItems.take(2).forEach { news ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (news.url.isNotBlank()) openExternal(news.url) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(12.dp), tint = BrandBlue)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${news.source.ifBlank { "Berita" }}: ${news.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onAskAiTopic("Analisis peluang produk atau konten dari topik viral: ${item.title}") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tanya TokoPilot AI", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
