package com.example.mynotesapp.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mynotesapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter
    private var selectedCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.fabAdd.translationY = -150f

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupSearch()
        setupObservers()

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditNoteActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(
            mutableListOf(),
            onNoteClick = { note ->
                startActivity(
                    Intent(this, AddEditNoteActivity::class.java).apply {
                        putExtra("note_id", note.id)
                        putExtra("note_title", note.title)
                        putExtra("note_content", note.content)
                        putExtra("note_category", note.category)
                    }
                )
            },
            onDeleteClick = { note ->
                AlertDialog.Builder(this)
                    .setTitle("Delete Note")
                    .setMessage("Delete '${note.title}'?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.delete(note)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
            }
        })
    }

    private fun setupObservers() {
        viewModel.filteredNotes.observe(this) { notes ->
            adapter.updateNotes(notes)

            binding.tvEmpty.visibility =
                if (notes.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.allCategories.observe(this) { categories ->
            updateCategoryFilter(
                listOf("All") + categories.filter { it.isNotEmpty() }
            )
        }
    }

    private fun updateCategoryFilter(categories: List<String>) {
        binding.categoryFilterLayout.removeAllViews()

        categories.forEach { category ->

            val tv = TextView(this).apply {
                text = category
                textSize = 13f

                setPadding(24, 8, 24, 8)

                setTextColor(
                    if (category == selectedCategory)
                        Color.WHITE
                    else
                        Color.BLACK
                )

                setBackgroundColor(
                    if (category == selectedCategory)
                        Color.parseColor("#2196F3")
                    else
                        Color.parseColor("#E0E0E0")
                )

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 8, 0)
                }

                setOnClickListener {
                    selectedCategory = category
                    viewModel.setCategory(category)
                    updateCategoryFilter(categories)
                }
            }

            binding.categoryFilterLayout.addView(tv)
        }
    }
}