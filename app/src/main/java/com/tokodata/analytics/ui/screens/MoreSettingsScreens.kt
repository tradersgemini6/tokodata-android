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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.data.model.AppLanguage
import com.tokodata.analytics.data.model.CurrencyOption
import com.tokodata.analytics.data.model.DateRange
import com.tokodata.analytics.data.model.Market
import com.tokodata.analytics.data.model.PlatformFilter
import com.tokodata.analytics.data.model.ThemeMode
import com.tokodata.analytics.data.repository.CsvHelper
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.BrandIndigo
import com.tokodata.analytics.ui.theme.ChannelLiveColor
import com.tokodata.analytics.ui.theme.DeclineRed
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel

@Composable
fun MoreHubScreen(
    state: MainUiState,
    vm: MainViewModel,
    onOpenCategories: () -> Unit,
    onOpenShops: () -> Unit,
    onOpenAiStudio: (Int) -> Unit,
    onOpenDataTools: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AiInsightBox(
                "TokoData — Analitik E-Commerce Gratis",
                "Semua fitur setara platform analitik premium dibuka 100% gratis tanpa paywall, tanpa login wajib, dan tanpa iklan. Mendukung impor CSV data asli Anda."
            )
        }

        item {
            HubItemCard("Kategori & Gambaran Pasar", "Market landscape, Level L1–L3, Blue Ocean Score", Icons.Rounded.Category, Color(0xFF0EA5E9), onOpenCategories)
        }
        item {
            HubItemCard("Toko & Brand", "Ranking toko, portofolio brand & bandingkan kompetitor", Icons.Rounded.Storefront, BrandIndigo, onOpenShops)
        }
        item {
            HubItemCard("AI Studio (TokoPilot • SkripClip • AfiliasiBoost)", "Chat analis AI, generator skrip viral & CRM outreach (${state.outreachEntries.size})", Icons.Rounded.AutoAwesome, BrandBlue) { onOpenAiStudio(0) }
        }
        item {
            HubItemCard("Impor / Ekspor Data CSV & API", "Impor CSV asli (${state.importedCount} aktif), ekspor produk/kreator/toko", Icons.Rounded.CloudUpload, GrowthGreen, onOpenDataTools)
        }
        item {
            HubItemCard("Pengaturan Pasar, Bahasa & Tema", "${state.settings.market.flag} ${state.settings.market.labelId} • ${state.settings.currency.code} • ${state.settings.dateRange.labelId}", Icons.Rounded.Settings, Color(0xFFF59E0B), onOpenSettings)
        }

        if (state.liveSchedules.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text("Jadwal Pantau Live Tersimpan (${state.liveSchedules.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(state.liveSchedules, key = { it.id }) { sch ->
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Event, null, tint = ChannelLiveColor)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(sch.title, style = MaterialTheme.typography.titleSmall)
                            Text("${sch.hostHandle} • ${sch.scheduledLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (sch.note.isNotBlank()) Text(sch.note, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { vm.deleteLiveSchedule(sch.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, "Hapus", tint = DeclineRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubItemCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    AnalyticsCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataToolsScreen(
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var csvInput by remember { mutableStateOf("") }
    var apiUrl by remember(state.settings.customApiUrl) { mutableStateOf(state.settings.customApiUrl) }
    var geminiKey by remember(state.settings.geminiApiKey) { mutableStateOf(state.settings.geminiApiKey) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Impor CSV, Ekspor & API", style = MaterialTheme.typography.titleMedium) },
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Impor CSV Data Asli", style = MaterialTheme.typography.titleSmall)
                            TagPill("${state.importedCount} aktif", GrowthGreen)
                        }
                        Text(
                            "Tempel data CSV dari TikTok Seller Center / Shopee / Excel (kolom: nama,kategori,toko,harga,komisi,gmv,terjual,growth,rating). Disimpan 100% lokal di HP Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = csvInput,
                            onValueChange = { csvInput = it },
                            modifier = Modifier.fillMaxWidth().height(130.dp),
                            placeholder = { Text("nama,kategori,toko,harga,komisi,gmv,terjual,growth,rating", style = MaterialTheme.typography.labelSmall) }
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { csvInput = CsvHelper.sampleCsvTemplate },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Isi Contoh", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    vm.importCsvText(csvInput)
                                    csvInput = ""
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Impor Data", maxLines = 1)
                            }
                        }
                        if (state.importedCount > 0) {
                            OutlinedButton(
                                onClick = { vm.clearImportedProducts() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Hapus Semua Produk Impor CSV", color = DeclineRed)
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ekspor Data CSV Gratis", style = MaterialTheme.typography.titleSmall)
                        Button(onClick = { vm.exportProductsCsv(context) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Daftar Produk (${state.filteredProducts.size})")
                        }
                        OutlinedButton(onClick = { vm.exportCreatorsCsv(context) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Kreator + Kontak Outreach (${state.creators.size})")
                        }
                        OutlinedButton(onClick = { vm.exportShopsCsv(context) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Ranking Toko (${state.shops.size})")
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Konfigurasi API & Gemini AI (Opsional)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tidak wajib! TokoData bekerja penuh secara offline & gratis. Masukkan kunci Gemini API Anda sendiri hanya jika ingin TokoPilot terhubung langsung ke LLM online.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = geminiKey,
                            onValueChange = { geminiKey = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Gemini API Key (opsional)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = apiUrl,
                            onValueChange = { apiUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("URL JSON / Google Sheets CSV Otomatis") },
                            placeholder = { Text("https://.../data.json atau .../pub?output=csv", style = MaterialTheme.typography.labelSmall) },
                            singleLine = true
                        )
                        if (state.apiSyncStatus.isNotBlank()) {
                            Text(
                                state.apiSyncStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.apiSyncStatus.startsWith("Gagal")) DeclineRed else GrowthGreen
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.updateApiConfig(apiUrl, geminiKey) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Simpan", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    vm.updateApiConfig(apiUrl, geminiKey)
                                    vm.syncCustomEndpoint(overrideUrl = apiUrl, silent = false)
                                },
                                enabled = !state.isSyncingApi,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (state.isSyncingApi) "Menarik..." else "Sinkronkan", maxLines = 1)
                            }
                        }
                        Text(
                            "Tip otomatis gratis: masukkan URL raw file JSON dari GitHub atau link Publish-to-Web CSV Google Sheets. Aplikasi akan otomatis menyinkronkan setiap kali dibuka.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    val s = state.settings
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan", style = MaterialTheme.typography.titleMedium) },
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
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pasar / Negara", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(Market.entries) { m ->
                                FilterChip(
                                    selected = s.market == m,
                                    onClick = { vm.updateMarket(m) },
                                    label = { Text("${m.flag} ${m.code}", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Platform E-Commerce", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(PlatformFilter.entries) { pf ->
                                FilterChip(
                                    selected = s.platform == pf,
                                    onClick = { vm.updatePlatform(pf) },
                                    label = { Text(pf.labelId, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Rentang Waktu Data", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DateRange.entries) { dr ->
                                FilterChip(
                                    selected = s.dateRange == dr,
                                    onClick = { vm.updateDateRange(dr) },
                                    label = { Text(dr.labelId, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Mata Uang", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(CurrencyOption.entries) { cur ->
                                FilterChip(
                                    selected = s.currency == cur,
                                    onClick = { vm.updateCurrency(cur) },
                                    label = { Text(cur.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Bahasa Antarmuka", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = s.language == lang,
                                    onClick = { vm.updateLanguage(lang) },
                                    label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Tema Tampilan", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { tm ->
                                FilterChip(
                                    selected = s.themeMode == tm,
                                    onClick = { vm.updateThemeMode(tm) },
                                    label = { Text(tm.labelId, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AiInsightBox(
                    "Tentang Sumber Data & Transparansi",
                    "TokoData adalah aplikasi analitik e-commerce gratis & open-design yang dirancang semirip mungkin dengan workflow Kalodata. Karena data transaksi real-time TikTok Shop bersifat tertutup/berbayar, data bawaan aplikasi adalah simulasi realistis pasar Indonesia untuk belajar riset produk, kategori, kreator, video, dan live. Anda dapat mengimpor CSV data asli penjualan sendiri kapan saja melalui menu Impor CSV."
                )
            }
        }
    }
}
