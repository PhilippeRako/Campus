package com.example.campusmobileapp

sealed class EventsContent {
    data class Success(val events: List<Event>) : EventsContent()
    data object Empty : EventsContent()
}

data class EventsUiState(
    val content: EventsContent = EventsContent.Empty,
    val favoriteIds: List<Int> = emptyList()
)
