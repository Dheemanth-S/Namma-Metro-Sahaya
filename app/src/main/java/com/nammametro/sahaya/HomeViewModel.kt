package com.nammametro.sahaya

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val stations: List<StationEntity> = emptyList(),
    val sourceQuery: String = "",
    val destinationQuery: String = "",
    val source: StationEntity? = null,
    val destination: StationEntity? = null,
    val sourceSuggestions: List<StationEntity> = emptyList(),
    val destinationSuggestions: List<StationEntity> = emptyList()
)

class HomeViewModel(private val repository: MetroRepository) : ViewModel() {
    private val sourceQuery = MutableStateFlow("")
    private val destinationQuery = MutableStateFlow("")
    private val source = MutableStateFlow<StationEntity?>(null)
    private val destination = MutableStateFlow<StationEntity?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.stations,
        sourceQuery,
        destinationQuery,
        source,
        destination
    ) { stations, sourceText, destinationText, selectedSource, selectedDestination ->
        HomeUiState(
            stations = stations,
            sourceQuery = sourceText,
            destinationQuery = destinationText,
            source = selectedSource,
            destination = selectedDestination,
            sourceSuggestions = stations.matches(sourceText),
            destinationSuggestions = stations.matches(destinationText)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    fun updateSourceQuery(value: String) {
        sourceQuery.value = value
        if (source.value?.nameEn != value && source.value?.nameKn != value) {
            source.value = null
        }
    }

    fun updateDestinationQuery(value: String) {
        destinationQuery.value = value
        if (destination.value?.nameEn != value && destination.value?.nameKn != value) {
            destination.value = null
        }
    }

    fun selectSource(station: StationEntity) {
        source.value = station
        // We'll let the UI decide which name to show in the text field if needed, 
        // but for now we set it to English as a neutral choice or just keep it.
        sourceQuery.value = station.nameEn 
    }

    fun selectDestination(station: StationEntity) {
        destination.value = station
        destinationQuery.value = station.nameEn
    }

    fun selectNearest(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            repository.nearestStation(latitude, longitude)?.let(::selectSource)
        }
    }

    private fun List<StationEntity>.matches(query: String): List<StationEntity> {
        if (query.isBlank()) return emptyList()
        return filter {
            it.nameEn.contains(query, ignoreCase = true) || it.nameKn.contains(query)
        }.take(5)
    }

    class Factory(private val repository: MetroRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repository) as T
    }
}
