package com.example.noteapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val allCategories: LiveData<List<String>>
    val displayedNotes: LiveData<List<Note>>

    private val _filterCategory = MutableLiveData<String?>(null)

    init {
        val noteDao = AppDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allCategories = repository.allCategories

        displayedNotes = _filterCategory.switchMap { category ->
            if (category == null || category == "All") {
                repository.allNotes
            } else {
                repository.getNotesByCategory(category)
            }
        }
    }

    fun insert(note: Note) = viewModelScope.launch {
        repository.insert(note)
    }

    fun getNoteById(id: Int): LiveData<Note> {
        return repository.getNoteById(id)
    }

    fun filterByCategory(category: String) {
        _filterCategory.value = category
    }

    fun showAll() {
        _filterCategory.value = null
    }
}
