package com.example.notesapp

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.noteapp.NotesAdapter
import com.example.noteapp.Note
import com.example.notesapp.databinding.ActivityMainBinding
import com.example.noteapp.NoteViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        adapter = NotesAdapter { note ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("TITLE", note.title)
                putExtra("CONTENT", note.content)
                putExtra("CATEGORY", note.category)
            }
            startActivity(intent)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        noteViewModel.displayedNotes.observe(this) { notes ->
            adapter.updateList(notes)
        }

        noteViewModel.allCategories.observe(this) { categories ->
            val spinnerList = mutableListOf("All")
            spinnerList.addAll(categories)

            val spinnerAdapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                spinnerList
            )
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCategories.adapter = spinnerAdapter
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()
            val content = binding.etContent.text.toString()
            val category = binding.etCategory.text.toString()

            if (title.isNotBlank() && content.isNotBlank() && category.isNotBlank()) {
                val note = Note(title = title, content = content, category = category)
                noteViewModel.insert(note)

                binding.etTitle.text.clear()
                binding.etContent.text.clear()
                binding.etCategory.text.clear()
                Toast.makeText(this, "Note Saved", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnFilter.setOnClickListener {
            val selected = binding.spinnerCategories.selectedItem?.toString()
            if (selected != null) {
                noteViewModel.filterByCategory(selected)
            }
        }

        binding.btnShowAll.setOnClickListener {
            noteViewModel.showAll()
        }
    }
}