
package com.example.campusmobileapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EventsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        EventsUiState(
            content = if (sampleEvents.isEmpty()) {
                EventsContent.Empty
            } else {
                EventsContent.Success(sampleEvents)
            }
        )
    )

    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    fun onFavoriteClick(eventId: Int) {
        _uiState.update { current ->
            val ids = current.favoriteIds

            current.copy(
                favoriteIds = if (eventId in ids) {
                    ids - eventId
                } else {
                    ids + eventId
                }
            )
        }
    }
}
