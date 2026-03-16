package com.example.galleryapp71

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.lifecycle.Observer
import androidx.activity.viewModels
import com.example.galleryapp71.db.Category
import com.google.android.material.snackbar.Snackbar

class AddCategoryActivity : BaseActivity() {

    private val viewModel: SharedViewModel by viewModels()

    private lateinit var editTextCategoryName: EditText
    private lateinit var spinnerPrivacy: Spinner
    private lateinit var buttonSaveThread: Button
    private lateinit var buttonSaveCoroutine: Button
    private lateinit var buttonCancel: Button
    private lateinit var progressBar: ProgressBar

    private val privacyLevels = listOf("Публичная", "Приватная", "Секретная")

    override fun getLayoutResId() = R.layout.activity_add_category

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initializeViews()
        setupUI()
        observeViewModel()
    }

    private fun initializeViews() {
        editTextCategoryName = findViewById(R.id.editTextCategoryName)
        spinnerPrivacy = findViewById(R.id.spinnerPrivacy)
        buttonSaveThread = findViewById(R.id.buttonSaveThread)
        buttonSaveCoroutine = findViewById(R.id.buttonSaveCoroutine)
        buttonCancel = findViewById(R.id.buttonCancel)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupUI() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            privacyLevels
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerPrivacy.adapter = adapter

        buttonSaveThread.setOnClickListener {
            saveWithThreadSequence()
        }

        buttonSaveCoroutine.setOnClickListener {
            saveWithCoroutineSequence()
        }

        buttonCancel.setOnClickListener {

            val threadActive = viewModel.isThreadSequenceActive()
            val coroutineActive = viewModel.isCoroutineSequenceActive()

            if (!threadActive && !coroutineActive) {

                Snackbar.make(
                    buttonCancel,
                    "Нет активных задач для отмены",
                    Snackbar.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (threadActive) {
                viewModel.cancelThreadSequence()
            }

            if (coroutineActive) {
                viewModel.cancelCoroutineSequence()
            }

            progressBar.visibility = View.GONE
            buttonSaveThread.isEnabled = true
            buttonSaveCoroutine.isEnabled = true

            Snackbar.make(
                buttonCancel,
                "Задачи отменены",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeViewModel() {

        viewModel.operationResult.observe(this, Observer { result ->
            Snackbar.make(buttonSaveCoroutine, result, Snackbar.LENGTH_SHORT).show()
        })
    }

    private fun saveWithThreadSequence() {

        val name = editTextCategoryName.text.toString().trim()

        if (name.isEmpty()) {

            Snackbar.make(
                buttonSaveThread,
                "Введите название",
                Snackbar.LENGTH_SHORT
            ).show()

            return
        }

        if (viewModel.isThreadSequenceActive()) {

            Snackbar.make(
                buttonSaveThread,
                "Предыдущая задача еще выполняется",
                Snackbar.LENGTH_SHORT
            ).show()

            return
        }

        val category = Category(
            null,
            name,
            spinnerPrivacy.selectedItem.toString()
        )

        progressBar.visibility = View.VISIBLE
        buttonSaveThread.isEnabled = false
        buttonSaveCoroutine.isEnabled = false

        Snackbar.make(
            buttonSaveThread,
            "Поток 1: Проверка категории...",
            Snackbar.LENGTH_SHORT
        ).show()

        viewModel.addCategoryWithThreadSequence(
            category,
            onSuccess = {

                runOnUiThread {

                    progressBar.visibility = View.GONE
                    buttonSaveThread.isEnabled = true
                    buttonSaveCoroutine.isEnabled = true

                    Snackbar.make(
                        buttonSaveThread,
                        "Готово! Категория создана",
                        Snackbar.LENGTH_SHORT
                    ).show()

                    setResult(Activity.RESULT_OK)
                    finish()

                }

            },
            onError = { error ->

                runOnUiThread {

                    progressBar.visibility = View.GONE
                    buttonSaveThread.isEnabled = true
                    buttonSaveCoroutine.isEnabled = true

                    Snackbar.make(
                        buttonSaveThread,
                        error,
                        Snackbar.LENGTH_LONG
                    ).show()

                }

            }
        )
    }

    private fun saveWithCoroutineSequence() {

        val name = editTextCategoryName.text.toString().trim()

        if (name.isEmpty()) {

            Snackbar.make(
                buttonSaveCoroutine,
                "Введите название",
                Snackbar.LENGTH_SHORT
            ).show()

            return
        }

        if (viewModel.isCoroutineSequenceActive()) {

            Snackbar.make(
                buttonSaveCoroutine,
                "Предыдущая задача еще выполняется",
                Snackbar.LENGTH_SHORT
            ).show()

            return
        }

        val category = Category(
            null,
            name,
            spinnerPrivacy.selectedItem.toString()
        )

        progressBar.visibility = View.VISIBLE
        buttonSaveThread.isEnabled = false
        buttonSaveCoroutine.isEnabled = false

        Snackbar.make(
            buttonSaveCoroutine,
            "Корутина 1: Проверка категории...",
            Snackbar.LENGTH_SHORT
        ).show()

        viewModel.addCategoryWithCoroutineSequence(
            category,
            onSuccess = {

                progressBar.visibility = View.GONE
                buttonSaveThread.isEnabled = true
                buttonSaveCoroutine.isEnabled = true

                Snackbar.make(
                    buttonSaveCoroutine,
                    "Готово! Категория создана",
                    Snackbar.LENGTH_SHORT
                ).show()

                setResult(Activity.RESULT_OK)
                finish()

            },
            onError = { error ->

                progressBar.visibility = View.GONE
                buttonSaveThread.isEnabled = true
                buttonSaveCoroutine.isEnabled = true

                Snackbar.make(
                    buttonSaveCoroutine,
                    error,
                    Snackbar.LENGTH_LONG
                ).show()

            }
        )
    }
}