package com.example.mynotesapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.mynotesapp.data.Note
import com.example.mynotesapp.databinding.ActivityAddEditNoteBinding
import kotlinx.coroutines.launch

class AddEditNoteActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditNoteBinding
    private val viewModel: NoteViewModel by viewModels()
    private var noteId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityAddEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        noteId = intent.getIntExtra("note_id", 0)
        if (noteId != 0) {
            binding.toolbar.title = "Edit Note"
            binding.etTitle.setText(intent.getStringExtra("note_title"))
            binding.etCategory.setText(intent.getStringExtra("note_category"))
            binding.etContent.setText(intent.getStringExtra("note_content"))
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSave.setOnClickListener { saveNote() }
    }

    private fun saveNote() {
        val title    = binding.etTitle.text.toString().trim()
        val category = binding.etCategory.text.toString().trim().ifEmpty { "General" }
        val content  = binding.etContent.text.toString().trim()

        if (title.isEmpty()) {
            binding.tilTitle.error = "Please enter a title"
            return
        }
        binding.tilTitle.error = null

        lifecycleScope.launch {
            if (viewModel.isDuplicateTitle(title, noteId)) {
                binding.tilTitle.error = "This title already exists"
                return@launch
            }

            val note = Note(id = noteId, title = title, category = category, content = content)
            if (noteId != 0) {
                viewModel.update(note)
                Toast.makeText(this@AddEditNoteActivity, "Note updated", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.insert(note)
                Toast.makeText(this@AddEditNoteActivity, "Note saved", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }
}