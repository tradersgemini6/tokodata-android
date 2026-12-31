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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokodata.analytics.data.model.ContentTone
import com.tokodata.analytics.data.model.OutreachStatus
import com.tokodata.analytics.domain.LocalAiEngine
import com.tokodata.analytics.ui.components.AiInsightBox
import com.tokodata.analytics.ui.components.AnalyticsCard
import com.tokodata.analytics.ui.components.TagPill
import com.tokodata.analytics.ui.theme.BrandBlue
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.ui.viewmodel.MainUiState
import com.tokodata.analytics.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStudioScreen(
    initialTab: Int,
    state: MainUiState,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Studio (100% Gratis)", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                },
                actions = {
                    if (tab == 0 && state.chatMessages.isNotEmpty()) {
                        IconButton(onClick = { vm.clearAiChat() }) {
                            Icon(Icons.Rounded.DeleteOutline, "Hapus Riwayat")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("TokoPilot", maxLines = 1) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("SkripClip", maxLines = 1) })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("AfiliasiBoost", maxLines = 1) })
            }

            when (tab) {
                0 -> TokoPilotTab(state, vm)
                1 -> SkripClipTab(state, vm)
                2 -> AfiliasiBoostTab(state, vm)
            }
        }
    }
}

@Composable
private fun TokoPilotTab(state: MainUiState, vm: MainViewModel) {
    var prompt by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Produk winning teratas?",
        "Kategori blue ocean",
        "Kreator ROI tinggi",
        "Produk komisi terbesar",
        "Pola video viral",
        "Tips livestream"
    )
    Column(Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(quickPrompts) { qp ->
                FilterChip(selected = false, onClick = { vm.askAi(qp) }, label = { Text(qp, style = MaterialTheme.typography.labelSmall) })
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.chatMessages.isEmpty()) {
                item {
                    AiInsightBox(
                        title = "Halo! Saya TokoPilot AI",
                        body = if (state.settings.geminiApiKey.isNotBlank()) {
                            "Mode Gemini AI aktif menggunakan kunci API Anda sendiri. Tanya apa saja tentang data pasar, produk, kreator, atau strategi!"
                        } else {
                            "Berjalan 100% gratis langsung di perangkat membaca database pasar & CSV impor Anda. (Opsional: masukkan kunci Gemini API di Pengaturan untuk jawaban AI generatif online.)"
                        }
                    )
                }
            }
            items(state.chatMessages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        tonalElevation = if (msg.isUser) 0.dp else 1.dp,
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                msg.sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                msg.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            if (state.isAiThinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Menganalisis data...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tanya analisis pasar...", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )
            Button(
                onClick = {
                    if (prompt.isNotBlank()) {
                        vm.askAi(prompt)
                        prompt = ""
                    }
                },
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, "Kirim", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SkripClipTab(state: MainUiState, vm: MainViewModel) {
    val products = state.products
    var selectedProductIdx by remember { mutableIntStateOf(0) }
    var selectedTone by remember { mutableStateOf(ContentTone.EDU) }
    var output by remember { mutableStateOf<String?>(null) }
    val activeProduct = products.getOrNull(selectedProductIdx)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Pilih Produk", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(products.take(10).mapIndexed { i, p -> i to p }) { (idx, p) ->
                    FilterChip(
                        selected = selectedProductIdx == idx,
                        onClick = { selectedProductIdx = idx },
                        label = { Text(p.brandName.ifBlank { p.name.take(12) }, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                    )
                }
            }
        }

        item {
            Text("Pilih Gaya Konten", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ContentTone.entries) { tone ->
                    FilterChip(
                        selected = selectedTone == tone,
                        onClick = { selectedTone = tone },
                        label = { Text(tone.labelId, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        activeProduct?.let { prod ->
            item {
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(prod.name, style = MaterialTheme.typography.titleSmall)
                        Text("Komisi ${prod.commissionPct}% • ★ ${prod.rating}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = { output = LocalAiEngine.generateClipScript(prod, selectedTone) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Generate Hook, Skrip & Caption")
                        }
                    }
                }
            }
        }

        output?.let { text ->
            item {
                AiInsightBox("Hasil SkripClip (${selectedTone.labelId})", text)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { vm.copyToClipboard("SkripClip", text) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Salin Semua")
                }
            }
        }
    }
}

@Composable
private fun AfiliasiBoostTab(state: MainUiState, vm: MainViewModel) {
    var selectedCreatorIdx by remember { mutableIntStateOf(0) }
    var selectedProductIdx by remember { mutableIntStateOf(0) }
    val creator = state.creators.getOrNull(selectedCreatorIdx)
    val product = state.products.getOrNull(selectedProductIdx)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnalyticsCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Buat Pesan Outreach DM / WA", style = MaterialTheme.typography.titleSmall)
                    Text("Pilih Kreator:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.creators.mapIndexed { i, c -> i to c }) { (idx, c) ->
                            FilterChip(
                                selected = selectedCreatorIdx == idx,
                                onClick = { selectedCreatorIdx = idx },
                                label = { Text(c.handle, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Text("Pilih Produk:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.products.take(8).mapIndexed { i, p -> i to p }) { (idx, p) ->
                            FilterChip(
                                selected = selectedProductIdx == idx,
                                onClick = { selectedProductIdx = idx },
                                label = { Text(p.brandName.ifBlank { p.name.take(12) }, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    if (creator != null && product != null) {
                        val template = remember(creator.id, product.id) {
                            LocalAiEngine.generateOutreachMessage(creator, product, product.commissionPct + 2.0)
                        }
                        AiInsightBox("Template Pesan Siap Kirim", template)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { vm.copyToClipboard("Pesan Outreach", template) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Salin Pesan", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    vm.saveOutreach(creator, product, OutreachStatus.CONTACTED, "Outreach via AfiliasiBoost", template)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Simpan CRM", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Pipeline Kolaborasi (${state.outreachEntries.size})", style = MaterialTheme.typography.titleMedium)
        }

        if (state.outreachEntries.isEmpty()) {
            item {
                Text(
                    "Belum ada kreator di pipeline. Tambahkan dari tombol di atas atau dari Detail Kreator.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.outreachEntries, key = { it.creatorId }) { entry ->
                val curStatus = OutreachStatus.entries.find { it.name == entry.status } ?: OutreachStatus.SAVED
                AnalyticsCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.creatorHandle, style = MaterialTheme.typography.titleSmall)
                                Text(entry.productName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            TagPill(curStatus.labelId, Color(curStatus.colorHex))
                            IconButton(onClick = { vm.deleteOutreach(entry.creatorId) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Hapus", modifier = Modifier.size(18.dp))
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(OutreachStatus.entries) { st ->
                                FilterChip(
                                    selected = st == curStatus,
                                    onClick = { vm.updateOutreachStatus(entry, st) },
                                    label = { Text(st.labelId, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
