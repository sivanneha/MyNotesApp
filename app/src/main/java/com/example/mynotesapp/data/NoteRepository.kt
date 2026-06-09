package com.example.mynotesapp.data

import androidx.lifecycle.LiveData

class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: LiveData<List<Note>> = noteDao.getAllNotes()
    val allCategories: LiveData<List<String>> = noteDao.getAllCategories()

    suspend fun insert(note: Note) = noteDao.insert(note)
    suspend fun update(note: Note) = noteDao.update(note)
    suspend fun delete(note: Note) = noteDao.delete(note)

    fun searchNotes(query: String): LiveData<List<Note>> =
        noteDao.searchNotes("%$query%")

    fun getNotesByCategory(category: String): LiveData<List<Note>> =
        noteDao.getNotesByCategory(category)

    suspend fun isDuplicateTitle(title: String, excludeId: Int = 0): Boolean =
        noteDao.countByTitle(title, excludeId) > 0
}