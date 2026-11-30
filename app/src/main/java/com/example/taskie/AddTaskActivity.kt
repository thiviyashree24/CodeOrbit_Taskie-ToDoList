package com.example.taskie
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var etTaskTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var spCategory: Spinner
    private lateinit var btnSelectDate: Button
    private lateinit var btnSelectTime: Button
    private lateinit var btnSaveTask: Button
    private lateinit var btnBack: TextView

    private var selectedDate = ""
    private var selectedTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        initializeViews()
        setupCategory()
        setupDatePicker()
        setupTimePicker()
        loadTaskForEditing()

        btnBack.setOnClickListener {
            finish()
        }

        btnSaveTask.setOnClickListener {
            saveTask()
        }
    }

    private fun initializeViews() {
        etTaskTitle = findViewById(R.id.etTaskTitle)
        etDescription = findViewById(R.id.etDescription)
        spCategory = findViewById(R.id.spCategory)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        btnSelectTime = findViewById(R.id.btnSelectTime)
        btnSaveTask = findViewById(R.id.btnSaveTask)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupCategory() {
        val categories = listOf(
            "Study",
            "Work",
            "Personal",
            "Health",
            "Home",
            "Others"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spCategory.adapter = adapter
    }

    private fun loadTaskForEditing() {
        if (!intent.hasExtra("edit_index")) return

        etTaskTitle.setText(
            intent.getStringExtra("task_title") ?: ""
        )

        etDescription.setText(
            intent.getStringExtra("task_description") ?: ""
        )

        val category = intent.getStringExtra("task_category") ?: "Study"

        val categoryIndex = (0 until spCategory.count).firstOrNull {
            spCategory.getItemAtPosition(it).toString() == category
        } ?: -1

        if (categoryIndex >= 0) {
            spCategory.setSelection(categoryIndex)
        }

        selectedDate = intent.getStringExtra("task_date") ?: ""
        selectedTime = intent.getStringExtra("task_time") ?: ""

        if (selectedDate.isNotEmpty()) {
            btnSelectDate.text = "📅 $selectedDate"
        }

        if (selectedTime.isNotEmpty()) {
            btnSelectTime.text = "🕒 $selectedTime"
        }

        btnSaveTask.text = "Update Task ✨"
    }

    private fun setupDatePicker() {
        btnSelectDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            val datePicker = DatePickerDialog(
                this,
                { _, year, month, day ->

                    selectedDate = "$day/${month + 1}/$year"
                    btnSelectDate.text = "📅 $selectedDate"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePicker.show()
        }
    }

    private fun setupTimePicker() {
        btnSelectTime.setOnClickListener {

            val calendar = Calendar.getInstance()

            val timePicker = TimePickerDialog(
                this,
                { _, hour, minute ->

                    selectedTime = String.format(
                        Locale.US,
                        "%02d:%02d",
                        hour,
                        minute
                    )

                    btnSelectTime.text = "🕒 $selectedTime"
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            )

            timePicker.show()
        }
    }

    private fun saveTask() {

        val title = etTaskTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (title.isEmpty()) {
            etTaskTitle.error = "Please enter task title"
            etTaskTitle.requestFocus()
            return
        }

        val category = spCategory.selectedItem?.toString() ?: "Others"

        val resultIntent = intent.apply {
            putExtra("task_title", title)
            putExtra("task_description", description)
            putExtra("task_category", category)
            putExtra("task_date", selectedDate)
            putExtra("task_time", selectedTime)
        }

        setResult(RESULT_OK, resultIntent)

        Toast.makeText(
            this,
            "Task details saved! ✨",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
