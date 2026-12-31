package com.example.ui.screens.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.LifelogEntry
import com.example.data.model.TriggerType
import com.example.data.repository.LifelogRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LogFilter(val label: String) {
    ALL("All"),
    VOICE("Voice"),
    MANUAL("Manual"),
    SOS("SOS"),
    SAVED("Saved"),
}

data class LogsUiState(
    val entries: List<LifelogEntry> = emptyList(),
    val searchQuery: String = "",
    val isSearchExpanded: Boolean = false,
    val selectedFilter: LogFilter = LogFilter.ALL,
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val playingEntryId: String? = null,
    val playbackProgress: Float = 0f,
    val expandedEntryId: String? = null,
    val statusMessage: String? = null,
)

class LogsViewModel(
    private val lifelogRepository: LifelogRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val isSearchExpanded = MutableStateFlow(false)
    private val selectedFilter = MutableStateFlow(LogFilter.ALL)
    private val isInitialLoading = MutableStateFlow(true)
    private val isRefreshing = MutableStateFlow(false)
    private val playingEntryId = MutableStateFlow<String?>(null)
    private val playbackProgress = MutableStateFlow(0f)
    private val expandedEntryId = MutableStateFlow<String?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    private var playbackJob: kotlinx.coroutines.Job? = null

    init {
        // Brief skeleton handoff demonstration when opening Logs the first time
        viewModelScope.launch {
            delay(520L)
            isInitialLoading.value = false
        }
    }

    val uiState: StateFlow<LogsUiState> = combine(
        combine(
            lifelogRepository.entries,
            searchQuery,
            isSearchExpanded,
            selectedFilter,
        ) { entries, query, expanded, filter ->
            val filtered = entries.filter { item ->
                val matchesFilter = when (filter) {
                    LogFilter.ALL -> true
                    LogFilter.VOICE -> item.triggerType == TriggerType.VOICE
                    LogFilter.MANUAL -> item.triggerType == TriggerType.MANUAL
                    LogFilter.SOS -> item.triggerType == TriggerType.SOS
                    LogFilter.SAVED -> item.isBookmarked
                }
                val q = query.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.transcriptPreview.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q) ||
                    item.tags.any { it.lowercase().contains(q) }
                matchesFilter && matchesQuery
            }
            Triple(filtered, query, expanded) to filter
        },
        combine(
            isInitialLoading,
            isRefreshing,
            playingEntryId,
            playbackProgress,
        ) { initLoad, refreshing, playId, playProg ->
            listOf<Any?>(initLoad, refreshing, playId, playProg)
        },
        combine(
            expandedEntryId,
            statusMessage,
        ) { expId, msg ->
            expId to msg
        },
    ) { (triple, filter), misc, (expId, msg) ->
        LogsUiState(
            entries = triple.first,
            searchQuery = triple.second,
            isSearchExpanded = triple.third,
            selectedFilter = filter,
            isInitialLoading = misc[0] as Boolean,
            isRefreshing = misc[1] as Boolean,
            playingEntryId = misc[2] as String?,
            playbackProgress = misc[3] as Float,
            expandedEntryId = expId,
            statusMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LogsUiState(),
    )

    fun onToggleSearch(expanded: Boolean) {
        isSearchExpanded.value = expanded
        if (!expanded) searchQuery.value = ""
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSelectFilter(filter: LogFilter) {
        selectedFilter.value = filter
    }

    fun onToggleBookmark(id: String) {
        lifelogRepository.toggleBookmark(id)
    }

    fun onDeleteEntry(id: String) {
        if (playingEntryId.value == id) {
            playbackJob?.cancel()
            playingEntryId.value = null
            playbackProgress.value = 0f
        }
        lifelogRepository.deleteEntry(id)
        emitMessage("Log deleted permanently from phone")
    }

    fun onToggleExpand(id: String) {
        expandedEntryId.value = if (expandedEntryId.value == id) null else id
    }

    fun onTogglePlay(entry: LifelogEntry) {
        if (playingEntryId.value == entry.id) {
            playbackJob?.cancel()
            playingEntryId.value = null
            return
        }
        playbackJob?.cancel()
        playingEntryId.value = entry.id
        playbackProgress.value = 0f
        playbackJob = viewModelScope.launch {
            val steps = 60
            for (step in 1..steps) {
                playbackProgress.value = step / steps.toFloat()
                delay(120L)
            }
            playingEntryId.value = null
            playbackProgress.value = 0f
        }
    }

    fun onSummarizeLocally(id: String) {
        viewModelScope.launch {
            emitMessage("Running local Whisper summary…")
            lifelogRepository.summarizeLocally(id)
            emitMessage("On-device summary updated")
        }
    }

    fun onActionFeedback(message: String) {
        emitMessage(message)
    }

    fun onRefresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            isInitialLoading.value = true
            try {
                lifelogRepository.refreshLogs()
            } finally {
                isInitialLoading.value = false
                isRefreshing.value = false
            }
        }
    }

    fun onRestoreSamples() {
        lifelogRepository.resetSampleLogs()
        selectedFilter.value = LogFilter.ALL
        searchQuery.value = ""
    }

    fun onClearMessage() {
        statusMessage.value = null
    }

    private fun emitMessage(text: String) {
        statusMessage.value = text
    }

    class Factory(
        private val lifelogRepository: LifelogRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LogsViewModel(lifelogRepository) as T
        }
    }
}
