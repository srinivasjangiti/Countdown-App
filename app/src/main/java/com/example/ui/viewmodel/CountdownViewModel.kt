package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Event
import com.example.data.EventDatabase
import com.example.data.EventRepository
import com.example.CountdownWidget
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CountdownViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: EventRepository
    val allEvents: StateFlow<List<Event>>

    init {
        val eventDao = EventDatabase.getDatabase(application).eventDao()
        repository = EventRepository(eventDao)
        allEvents = repository.allEvents
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun getEventById(id: Int): Flow<Event?> {
        return allEvents.map { list -> list.find { it.id == id } }
    }

    fun insertEvent(
        name: String,
        targetTimeMillis: Long,
        notes: String? = null,
        category: String? = null,
        isPinned: Boolean = false,
        backgroundType: String = "solid",
        backgroundValue: String? = null,
        onComplete: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            if (isPinned) {
                repository.unpinAllEvents()
            }
            val event = Event(
                name = name,
                targetTimeMillis = targetTimeMillis,
                notes = notes,
                category = category,
                isPinned = isPinned,
                createdTimeMillis = System.currentTimeMillis(),
                backgroundType = backgroundType,
                backgroundValue = backgroundValue
            )
            val newId = repository.insertEvent(event)
            CountdownWidget.updateAllWidgets(getApplication())
            onComplete(newId.toInt())
        }
    }

    fun updateEvent(
        id: Int,
        name: String,
        targetTimeMillis: Long,
        notes: String? = null,
        category: String? = null,
        isPinned: Boolean = false,
        createdTimeMillis: Long = System.currentTimeMillis(),
        backgroundType: String = "solid",
        backgroundValue: String? = null
    ) {
        viewModelScope.launch {
            if (isPinned) {
                repository.unpinAllEvents()
            }
            val event = Event(
                id = id,
                name = name,
                targetTimeMillis = targetTimeMillis,
                notes = notes,
                category = category,
                isPinned = isPinned,
                createdTimeMillis = createdTimeMillis,
                backgroundType = backgroundType,
                backgroundValue = backgroundValue
            )
            repository.updateEvent(event)
            CountdownWidget.updateAllWidgets(getApplication())
        }
    }

    fun togglePinEvent(event: Event) {
        viewModelScope.launch {
            val targetPinState = !event.isPinned
            if (targetPinState) {
                repository.unpinAllEvents()
            }
            val updated = event.copy(isPinned = targetPinState)
            repository.updateEvent(updated)
            CountdownWidget.updateAllWidgets(getApplication())
        }
    }

    fun deleteEventById(id: Int) {
        viewModelScope.launch {
            repository.deleteEventById(id)
            CountdownWidget.updateAllWidgets(getApplication())
        }
    }
}
