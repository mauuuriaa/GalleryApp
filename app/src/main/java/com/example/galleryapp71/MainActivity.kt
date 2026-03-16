package com.example.galleryapp71

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.galleryapp71.db.Category
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : BaseActivity() {

    private val sharedViewModel: SharedViewModel by viewModels()
    private val privacyLevels = listOf("Публичная", "Приватная", "Секретная")

    private lateinit var recyclerView: RecyclerView
    private lateinit var fab: FloatingActionButton
    private lateinit var categoryAdapter: CategoryAdapter

    private val addCategoryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {

            sharedViewModel.loadCategories()

            Toast.makeText(this, "Категория успешно добавлена", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getLayoutResId() = R.layout.activity_main

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        recyclerView = findViewById(R.id.recyclerViewCategories)
        fab = findViewById(R.id.fabAddCategory)

        setupRecyclerView()
        setupSwipeToDelete()
        setupFab()
        observeCategories()
    }

    private fun observeCategories() {
        sharedViewModel.categories.observe(this) { list ->
            Log.d("MAIN", "Получен список категорий: ${list.size}")
            categoryAdapter.submitList(list)
            showDatabaseRelationsDemo(list)
        }
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategoryAdapter(
            onEditClick = { showEditDialog(it) },
            onCategoryClick = { showCategoryDetails(it) },
            viewModel = sharedViewModel
        )

        recyclerView.layoutManager =
            GridLayoutManager(this, 3, RecyclerView.HORIZONTAL, false)

        recyclerView.adapter = categoryAdapter
    }

    private fun setupSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.UP or ItemTouchHelper.DOWN
        ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                val category =
                    categoryAdapter.currentList[viewHolder.adapterPosition]

                sharedViewModel.removeCategory(category)

                Snackbar.make(
                    recyclerView,
                    "Категория \"${category.name}\" удалена",
                    Snackbar.LENGTH_LONG
                ).setAction("Отмена") {

                    sharedViewModel.addCategory(category)

                }.show()
            }
        }

        ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
    }

    private fun setupFab() {
        fab.setOnClickListener {
            val intent = Intent(this, AddCategoryActivity::class.java)
            addCategoryLauncher.launch(intent)
        }
    }

    private fun showEditDialog(categoryToEdit: Category) {

        val view = layoutInflater.inflate(R.layout.dialog_edit_category, null)

        val editName = view.findViewById<EditText>(R.id.editTextEditName)
        val spinnerPrivacy = view.findViewById<Spinner>(R.id.spinnerEditPrivacy)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            privacyLevels
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerPrivacy.adapter = adapter

        editName.setText(categoryToEdit.name)

        spinnerPrivacy.setSelection(
            privacyLevels.indexOf(categoryToEdit.privacy).coerceAtLeast(0)
        )

        AlertDialog.Builder(this)
            .setTitle("Редактировать категорию")
            .setView(view)
            .setPositiveButton("Сохранить") { dialog, _ ->

                val newName = editName.text.toString().trim()

                if (newName.isNotEmpty()) {

                    categoryToEdit.name = newName
                    categoryToEdit.privacy =
                        spinnerPrivacy.selectedItem.toString()

                    sharedViewModel.updateCategory(categoryToEdit)

                    dialog.dismiss()

                } else {
                    Toast.makeText(
                        this,
                        "Имя не может быть пустым",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showCategoryDetails(category: Category) {

        val photos =
            sharedViewModel.getPhotosByCategory(category.id ?: -1)

        val message = buildString {
            append("Категория: ${category.name}\n")
            append("Приватность: ${category.privacy}\n")
            append("ID: ${category.id}\n\n")
            append("Связанные фото (${photos.size}):\n\n")

            photos.forEachIndexed { index, photo ->
                append("${index + 1}. ${photo.description}\n")
                append("   ID фото: ${photo.id}\n")
                append("   CategoryID: ${photo.categoryId}\n\n")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Детали категории")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showDatabaseRelationsDemo(categories: List<Category>) {

        categories.forEach { category ->

            val photos =
                sharedViewModel.getPhotosByCategory(category.id ?: -1)

            Log.d(
                "DatabaseDemo",
                "Категория: ${category.name} (ID: ${category.id}) содержит ${photos.size} фото"
            )

            photos.forEach { photo ->
                Log.d(
                    "DatabaseDemo",
                    "  - Фото: ${photo.description} (ID: ${photo.id}, CategoryID: ${photo.categoryId})"
                )
            }
        }
    }
}