package com.example.mynotesapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mynotesapp.data.Note
import com.example.mynotesapp.data.NoteDatabase
import com.example.mynotesapp.data.NoteRepository
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val allNotes: LiveData<List<Note>>
    val allCategories: LiveData<List<String>>

    private val _searchQuery = MutableLiveData("")
    private val _selectedCategory = MutableLiveData("All")

    val filteredNotes = MediatorLiveData<List<Note>>()

    init {
        val dao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(dao)
        allNotes = repository.allNotes
        allCategories = repository.allCategories

        var notes: List<Note> = emptyList()
        var query = ""
        var category = "All"

        fun update() {
            filteredNotes.value = notes.filter { note ->
                val matchesQuery = query.isEmpty() ||
                        note.title.contains(query, ignoreCase = true) ||
                        note.content.contains(query, ignoreCase = true)
                val matchesCategory = category == "All" || note.category == category
                matchesQuery && matchesCategory
            }
        }

        filteredNotes.addSource(allNotes) { list ->
            notes = list ?: emptyList()
            update()
        }

        filteredNotes.addSource(_searchQuery) { q ->
            query = q ?: ""
            update()
        }

        filteredNotes.addSource(_selectedCategory) { c ->
            category = c ?: "All"
            update()
        }
    }


    fun insert(note: Note) = viewModelScope.launch {
        repository.insert(note)
    }

    fun update(note: Note) = viewModelScope.launch {
        repository.update(note)
    }

    fun delete(note: Note) = viewModelScope.launch {
        repository.delete(note)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    suspend fun isDuplicateTitle(title: String, excludeId: Int = 0): Boolean =
        repository.isDuplicateTitle(title, excludeId)
}