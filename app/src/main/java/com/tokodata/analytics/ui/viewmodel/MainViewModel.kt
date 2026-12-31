package com.tokodata.analytics.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tokodata.analytics.data.local.ChatMessageEntity
import com.tokodata.analytics.data.local.FilterPresetEntity
import com.tokodata.analytics.data.local.FollowEntity
import com.tokodata.analytics.data.local.LiveScheduleEntity
import com.tokodata.analytics.data.local.OutreachEntity
import com.tokodata.analytics.data.model.AppLanguage
import com.tokodata.analytics.data.model.AppSettings
import com.tokodata.analytics.data.model.BrandItem
import com.tokodata.analytics.data.model.CategoryItem
import com.tokodata.analytics.data.model.CreatorItem
import com.tokodata.analytics.data.model.CurrencyOption
import com.tokodata.analytics.data.model.DateRange
import com.tokodata.analytics.data.model.FollowTargetType
import com.tokodata.analytics.data.model.LivestreamItem
import com.tokodata.analytics.data.model.Market
import com.tokodata.analytics.data.model.OutreachStatus
import com.tokodata.analytics.data.model.PlatformFilter
import com.tokodata.analytics.data.model.ProductFilterState
import com.tokodata.analytics.data.model.ProductItem
import com.tokodata.analytics.data.model.ProductSort
import com.tokodata.analytics.data.model.ShopItem
import com.tokodata.analytics.data.model.ThemeMode
import com.tokodata.analytics.data.model.TutorialItem
import com.tokodata.analytics.data.model.VideoAdItem
import com.tokodata.analytics.data.remote.LiveDataService
import com.tokodata.analytics.data.remote.LiveTrendItem
import com.tokodata.analytics.data.remote.RemoteResult
import com.tokodata.analytics.data.repository.AnalyticsRepository
import com.tokodata.analytics.data.repository.CsvHelper
import com.tokodata.analytics.domain.LocalAiEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val products: List<ProductItem> = emptyList(),
    val importedCount: Int = 0,
    val categories: List<CategoryItem> = emptyList(),
    val shops: List<ShopItem> = emptyList(),
    val brands: List<BrandItem> = emptyList(),
    val creators: List<CreatorItem> = emptyList(),
    val videos: List<VideoAdItem> = emptyList(),
    val livestreams: List<LivestreamItem> = emptyList(),
    val tutorials: List<TutorialItem> = emptyList(),
    val follows: List<FollowEntity> = emptyList(),
    val presets: List<FilterPresetEntity> = emptyList(),
    val outreachEntries: List<OutreachEntity> = emptyList(),
    val liveSchedules: List<LiveScheduleEntity> = emptyList(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val productFilter: ProductFilterState = ProductFilterState(),
    val isAiThinking: Boolean = false,
    val liveTrends: List<LiveTrendItem> = emptyList(),
    val isLoadingTrends: Boolean = false,
    val trendsError: String? = null,
    val trendsUpdatedLabel: String = "",
    val isSyncingApi: Boolean = false,
    val apiSyncStatus: String = ""
) {
    fun isFollowed(id: String, type: FollowTargetType): Boolean =
        follows.any { it.targetId == id && it.targetType == type.name }

    val filteredProducts: List<ProductItem>
        get() {
            val q = productFilter.query.trim().lowercase()
            val list = products.filter { p ->
                val matchQ = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.shopName.lowercase().contains(q) ||
                    p.brandName.lowercase().contains(q) ||
                    p.categoryL1.lowercase().contains(q)
                val matchCat = productFilter.categoryL1 == "Semua" || p.categoryL1 == productFilter.categoryL1
                val matchCom = p.commissionPct >= productFilter.minCommission
                val matchPrice = productFilter.maxPriceIdr <= 0L || p.priceIdr <= productFilter.maxPriceIdr
                val matchGrowth = p.growthPct >= productFilter.minGrowth
                val matchChannel = when (productFilter.channelFilter) {
                    "Video" -> p.videoSharePct >= 50
                    "Live" -> p.liveSharePct >= 40
                    "Kartu Produk" -> p.mallSharePct >= 14
                    else -> true
                }
                matchQ && matchCat && matchCom && matchPrice && matchGrowth && matchChannel
            }
            return when (productFilter.sort) {
                ProductSort.GMV -> list.sortedByDescending { it.gmvIdr }
                ProductSort.UNITS -> list.sortedByDescending { it.unitsSold }
                ProductSort.GROWTH -> list.sortedByDescending { it.growthPct }
                ProductSort.COMMISSION -> list.sortedByDescending { it.commissionPct }
                ProductSort.RATING -> list.sortedByDescending { it.rating }
            }
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AnalyticsRepository(application)

    private val _settings = MutableStateFlow(repo.loadSettings())
    private val _productFilter = MutableStateFlow(ProductFilterState())
    private val _isAiThinking = MutableStateFlow(false)
    private val _liveBundle = MutableStateFlow(
        LiveBundle(
            apiSyncStatus = formatLastSync(repo.getLastSyncTime())
        )
    )

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private val baseFlow = combine(
        _settings,
        repo.importedProducts,
        repo.follows,
        repo.presets,
        _productFilter
    ) { settings, imported, follows, presets, filter ->
        BaseBundle(settings, imported, follows, presets, filter)
    }

    private val extraFlow = combine(
        repo.outreachEntries,
        repo.liveSchedules,
        repo.chatMessages,
        _isAiThinking
    ) { outreach, schedules, chat, thinking ->
        ExtraBundle(outreach, schedules, chat, thinking)
    }

    val uiState: StateFlow<MainUiState> = combine(baseFlow, extraFlow, _liveBundle) { base, extra, live ->
        val s = base.settings
        MainUiState(
            settings = s,
            products = repo.getScaledProducts(s, base.imported),
            importedCount = base.imported.size,
            categories = repo.getScaledCategories(s),
            shops = repo.getScaledShops(s),
            brands = repo.getScaledBrands(s),
            creators = repo.getScaledCreators(s),
            videos = repo.getScaledVideos(s),
            livestreams = repo.getScaledLivestreams(s),
            tutorials = repo.getTutorials(),
            follows = base.follows,
            presets = base.presets,
            outreachEntries = extra.outreach,
            liveSchedules = extra.schedules,
            chatMessages = extra.chat,
            productFilter = base.filter,
            isAiThinking = extra.thinking,
            liveTrends = live.trends,
            isLoadingTrends = live.isLoadingTrends,
            trendsError = live.trendsError,
            trendsUpdatedLabel = live.trendsUpdatedLabel,
            isSyncingApi = live.isSyncingApi,
            apiSyncStatus = live.apiSyncStatus
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState(settings = _settings.value))

    init {
        refreshLiveTrends(silent = true)
        if (_settings.value.customApiUrl.isNotBlank()) {
            syncCustomEndpoint(silent = true)
        }
    }

    // Settings updates
    fun updateMarket(market: Market) {
        saveSetting { copy(market = market) }
        refreshLiveTrends(silent = true)
    }
    fun updatePlatform(platform: PlatformFilter) = saveSetting { copy(platform = platform) }
    fun updateDateRange(range: DateRange) = saveSetting { copy(dateRange = range) }
    fun updateCurrency(currency: CurrencyOption) = saveSetting { copy(currency = currency) }
    fun updateLanguage(language: AppLanguage) = saveSetting { copy(language = language) }
    fun updateThemeMode(mode: ThemeMode) = saveSetting { copy(themeMode = mode) }
    fun updateApiConfig(customUrl: String, geminiKey: String) {
        saveSetting { copy(customApiUrl = customUrl.trim(), geminiApiKey = geminiKey.trim()) }
        notify("Pengaturan API disimpan secara lokal.")
    }

    fun refreshLiveTrends(silent: Boolean = false) {
        val market = _settings.value.market
        viewModelScope.launch {
            _liveBundle.value = _liveBundle.value.copy(isLoadingTrends = true, trendsError = null)
            when (val res = LiveDataService.fetchGoogleTrends(market)) {
                is RemoteResult.Success -> {
                    val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    _liveBundle.value = _liveBundle.value.copy(
                        trends = res.data,
                        isLoadingTrends = false,
                        trendsError = null,
                        trendsUpdatedLabel = "Diperbarui $now • ${market.code}"
                    )
                    if (!silent) notify("Berhasil memuat ${res.data.size} tren live ${market.labelId}!")
                }
                is RemoteResult.Error -> {
                    _liveBundle.value = _liveBundle.value.copy(
                        isLoadingTrends = false,
                        trendsError = res.message
                    )
                    if (!silent) notify(res.message)
                }
            }
        }
    }

    fun syncCustomEndpoint(overrideUrl: String? = null, silent: Boolean = false) {
        val targetUrl = (overrideUrl ?: _settings.value.customApiUrl).trim()
        if (targetUrl.isEmpty()) {
            if (!silent) notify("Masukkan URL JSON atau Google Sheets CSV terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _liveBundle.value = _liveBundle.value.copy(
                isSyncingApi = true,
                apiSyncStatus = "Menarik data dari server..."
            )
            when (val res = LiveDataService.fetchCustomEndpoint(targetUrl)) {
                is RemoteResult.Success -> {
                    repo.insertSyncedProducts(res.data)
                    val stamp = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
                    _liveBundle.value = _liveBundle.value.copy(
                        isSyncingApi = false,
                        apiSyncStatus = "Sinkron berhasil ($stamp): ${res.data.size} produk"
                    )
                    if (!silent) notify("Berhasil sinkron ${res.data.size} produk live!")
                }
                is RemoteResult.Error -> {
                    _liveBundle.value = _liveBundle.value.copy(
                        isSyncingApi = false,
                        apiSyncStatus = "Gagal: ${res.message}"
                    )
                    if (!silent) notify(res.message)
                }
            }
        }
    }

    private fun formatLastSync(timestamp: Long): String {
        if (timestamp <= 0L) return "Belum pernah sinkron otomatis"
        val stamp = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(timestamp))
        return "Sinkron terakhir: $stamp"
    }

    private fun saveSetting(transform: AppSettings.() -> AppSettings) {
        val next = _settings.value.transform()
        _settings.value = next
        repo.saveSettings(next)
    }

    // Product filter updates & presets
    fun updateProductFilter(transform: ProductFilterState.() -> ProductFilterState) {
        _productFilter.value = _productFilter.value.transform()
    }

    fun resetProductFilter() {
        _productFilter.value = ProductFilterState()
    }

    fun applyPreset(preset: FilterPresetEntity) {
        _productFilter.value = ProductFilterState(
            categoryL1 = preset.categoryL1,
            minCommission = preset.minCommission,
            maxPriceIdr = preset.maxPriceIdr,
            minGrowth = preset.minGrowth,
            channelFilter = preset.channelFilter,
            sort = ProductSort.entries.find { it.name == preset.sortName } ?: ProductSort.GMV
        )
        notify("Preset \"${preset.name}\" diterapkan")
    }

    fun saveCurrentPreset(name: String) {
        val f = _productFilter.value
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.savePreset(
                FilterPresetEntity(
                    name = name.trim(),
                    categoryL1 = f.categoryL1,
                    minCommission = f.minCommission,
                    maxPriceIdr = f.maxPriceIdr,
                    minGrowth = f.minGrowth,
                    channelFilter = f.channelFilter,
                    sortName = f.sort.name
                )
            )
            notify("Preset filter \"${name.trim()}\" disimpan")
        }
    }

    fun deletePreset(id: Long) {
        viewModelScope.launch { repo.deletePreset(id) }
    }

    // Follow toggles
    fun toggleFollow(id: String, type: FollowTargetType, title: String, subtitle: String) {
        val currently = uiState.value.isFollowed(id, type)
        viewModelScope.launch {
            repo.toggleFollow(id, type, title, subtitle, currently)
            notify(if (currently) "Dihapus dari Mengikuti" else "Ditambahkan ke Mengikuti")
        }
    }

    // Outreach CRM
    fun saveOutreach(creator: CreatorItem, product: ProductItem, status: OutreachStatus, note: String, message: String) {
        viewModelScope.launch {
            repo.upsertOutreach(
                OutreachEntity(
                    creatorId = creator.id,
                    creatorHandle = creator.handle,
                    productName = product.name,
                    status = status.name,
                    note = note,
                    messageTemplate = message
                )
            )
            notify("${creator.handle} disimpan ke pipeline (${status.labelId})")
        }
    }

    fun updateOutreachStatus(entry: OutreachEntity, nextStatus: OutreachStatus) {
        viewModelScope.launch {
            repo.upsertOutreach(entry.copy(status = nextStatus.name, updatedAt = System.currentTimeMillis()))
            notify("Status ${entry.creatorHandle} → ${nextStatus.labelId}")
        }
    }

    fun deleteOutreach(creatorId: String) {
        viewModelScope.launch { repo.deleteOutreach(creatorId) }
    }

    // Live Schedule Reminders
    fun scheduleLiveReminder(targetId: String, hostHandle: String, title: String, scheduledLabel: String, note: String) {
        viewModelScope.launch {
            repo.addLiveSchedule(
                LiveScheduleEntity(
                    targetId = targetId,
                    hostHandle = hostHandle,
                    title = title,
                    scheduledLabel = scheduledLabel,
                    note = note
                )
            )
            notify("Jadwal pantau Live $hostHandle disimpan!")
        }
    }

    fun deleteLiveSchedule(id: Long) {
        viewModelScope.launch { repo.deleteLiveSchedule(id) }
    }

    // AI Chat (TokoPilot)
    fun askAi(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        val snapshot = uiState.value
        viewModelScope.launch {
            repo.addChatMessage(isUser = true, content = clean, sourceLabel = "Anda")
            _isAiThinking.value = true
            val (reply, source) = LocalAiEngine.answerQuestion(
                prompt = clean,
                settings = snapshot.settings,
                products = snapshot.products,
                creators = snapshot.creators,
                categories = snapshot.categories,
                shops = snapshot.shops,
                videos = snapshot.videos,
                lives = snapshot.livestreams
            )
            repo.addChatMessage(isUser = false, content = reply, sourceLabel = source)
            _isAiThinking.value = false
        }
    }

    fun clearAiChat() {
        viewModelScope.launch {
            repo.clearChat()
            notify("Riwayat chat TokoPilot dibersihkan")
        }
    }

    // CSV Import & Export
    fun importCsvText(csvText: String) {
        viewModelScope.launch {
            val count = repo.importProductsCsv(csvText)
            if (count > 0) {
                notify("Berhasil mengimpor $count produk asli ke database lokal!")
            } else {
                notify("Format CSV tidak dikenali. Gunakan template contoh.")
            }
        }
    }

    fun clearImportedProducts() {
        viewModelScope.launch {
            repo.clearImportedProducts()
            notify("Semua data impor CSV dihapus.")
        }
    }

    fun exportProductsCsv(context: Context) {
        val csv = CsvHelper.productsToCsv(uiState.value.filteredProducts)
        shareCsv(context, "tokodata_produk.csv", csv, "Ekspor Data Produk TokoData")
    }

    fun exportCreatorsCsv(context: Context) {
        val csv = CsvHelper.creatorsToCsv(uiState.value.creators)
        shareCsv(context, "tokodata_kreator_kontak.csv", csv, "Ekspor Data Kreator TokoData")
    }

    fun exportShopsCsv(context: Context) {
        val csv = CsvHelper.shopsToCsv(uiState.value.shops)
        shareCsv(context, "tokodata_toko.csv", csv, "Ekspor Data Toko TokoData")
    }

    private fun shareCsv(context: Context, fileName: String, content: String, chooserTitle: String) {
        try {
            val file = repo.exportCsvToCache(fileName, content)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            copyToClipboard("CSV", content)
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        notify("$label disalin ke clipboard")
    }

    fun notify(message: String) {
        _toast.tryEmit(message)
    }

    private data class BaseBundle(
        val settings: AppSettings,
        val imported: List<ProductItem>,
        val follows: List<FollowEntity>,
        val presets: List<FilterPresetEntity>,
        val filter: ProductFilterState
    )

    private data class ExtraBundle(
        val outreach: List<OutreachEntity>,
        val schedules: List<LiveScheduleEntity>,
        val chat: List<ChatMessageEntity>,
        val thinking: Boolean
    )

    private data class LiveBundle(
        val trends: List<LiveTrendItem> = emptyList(),
        val isLoadingTrends: Boolean = false,
        val trendsError: String? = null,
        val trendsUpdatedLabel: String = "",
        val isSyncingApi: Boolean = false,
        val apiSyncStatus: String = ""
    )
}
