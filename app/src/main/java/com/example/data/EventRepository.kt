package com.example.data

import kotlinx.coroutines.flow.Flow

class EventRepository(private val eventDao: EventDao) {
    val allEvents: Flow<List<Event>> = eventDao.getAllEvents()

    suspend fun getEventById(id: Int): Event? {
        return eventDao.getEventById(id)
    }

    suspend fun insertEvent(event: Event): Long {
        return eventDao.insertEvent(event)
    }

    suspend fun unpinAllEvents() {
        eventDao.unpinAllEvents()
    }

    suspend fun updateEvent(event: Event) {
        eventDao.updateEvent(event)
    }

    suspend fun deleteEventById(id: Int) {
        eventDao.deleteEventById(id)
    }
}
