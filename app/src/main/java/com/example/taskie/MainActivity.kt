package com.example.taskie
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private val taskPrefs by lazy {
        getSharedPreferences("TaskieTasks", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        setupBottomNavigation()
        setupAddTaskButton()
        loadSavedTasks()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {

            val title = data.getStringExtra("task_title") ?: ""
            val description = data.getStringExtra("task_description") ?: ""
            val category = data.getStringExtra("task_category") ?: ""
            val date = data.getStringExtra("task_date") ?: ""
            val time = data.getStringExtra("task_time") ?: ""
            val reminder = data.getBooleanExtra("task_reminder", false)

            val tasks = org.json.JSONArray(
                taskPrefs.getString("tasks", "[]")
            )

            val taskObject = org.json.JSONObject().apply {
                put("title", title)
                put("description", description)
                put("category", category)
                put("date", date)
                put("time", time)
                put("reminder", reminder)
            }

            val editIndex = data.getIntExtra("edit_index", -1)

            val isCompleted =
                if (editIndex >= 0 && editIndex < tasks.length()) {
                    tasks.getJSONObject(editIndex).optBoolean("completed", false)
                } else {
                    false
                }

            taskObject.put("completed", isCompleted)

            if (editIndex >= 0 && editIndex < tasks.length()) {
                tasks.put(editIndex, taskObject)
            } else {
                tasks.put(taskObject)
            }

            taskPrefs.edit()
                .putString("tasks", tasks.toString())
                .apply()

            loadSavedTasks()

            Toast.makeText(
                this,
                "Task saved successfully! ✨",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadSavedTasks() {

        val tasks = org.json.JSONArray(
            taskPrefs.getString("tasks", "[]")
        )

        val taskContainer = findViewById<android.widget.LinearLayout>(
            R.id.taskContainer
        )

        taskContainer.removeAllViews()

        if (tasks.length() == 0) {

            val emptyView = android.widget.TextView(this)

            emptyView.text = "🐱\nNo tasks yet!\nTap + to add your first task."
            emptyView.gravity = android.view.Gravity.CENTER
            emptyView.textSize = 15f

            emptyView.setTextColor(
                android.graphics.Color.parseColor("#A49BB5")
            )

            emptyView.layoutParams =
                android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    (140 * resources.displayMetrics.density).toInt()
                )

            emptyView.setPadding(12, 12, 12, 12)
            taskContainer.addView(emptyView)

            findViewById<android.widget.TextView>(R.id.tvTaskCount).text =
                "0 Tasks"

            return
        }

        for (i in 0 until tasks.length()) {

            val task = tasks.getJSONObject(i)

            val title = task.optString("title")
            val description = task.optString("description")
            val category = task.optString("category")
            val date = task.optString("date")
            val time = task.optString("time")
            val isCompleted = task.optBoolean("completed", false)

            val card = android.widget.LinearLayout(this)

            card.orientation = android.widget.LinearLayout.VERTICAL
            card.setPadding(16, 16, 16, 16)
            card.background = getDrawable(R.drawable.bg_taskie_card)
            card.elevation = 3f

            val taskView = android.widget.TextView(this)

            taskView.text = buildString {
                append("♡  $title\n")
                append("     $category")
                if (date.isNotEmpty()) append("  •  $date")
                if (time.isNotEmpty()) append("  •  $time")
                if (description.isNotEmpty()) append("\n     $description")
            }

            taskView.textSize = 15f

            if (isCompleted) {
                taskView.paintFlags =
                    taskView.paintFlags or
                            android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            }

            taskView.setTextColor(
                android.graphics.Color.parseColor("#51436D")
            )

            card.addView(taskView)

            val checkBox = android.widget.CheckBox(this)

            checkBox.text = "✓ Completed"
            checkBox.isChecked = isCompleted
            checkBox.textSize = 14f

            checkBox.setTextColor(
                android.graphics.Color.parseColor("#51436D")
            )

            card.addView(checkBox)

            checkBox.setOnCheckedChangeListener { _, isChecked ->

                tasks.getJSONObject(i).put("completed", isChecked)

                taskPrefs.edit()
                    .putString("tasks", tasks.toString())
                    .apply()

                taskView.paintFlags = if (isChecked) {
                    taskView.paintFlags or
                            android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    taskView.paintFlags and
                            android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                }
            }

            // Edit and Delete buttons

            val buttonRow = android.widget.LinearLayout(this)

            buttonRow.orientation =
                android.widget.LinearLayout.HORIZONTAL

            buttonRow.gravity =
                android.view.Gravity.END or
                        android.view.Gravity.CENTER_VERTICAL

            buttonRow.setPadding(0, 12, 0, 4)

            val editButton = android.widget.Button(this).apply {
                text = "Edit"
                textSize = 13f
                isAllCaps = false

                setTextColor(
                    android.graphics.Color.parseColor("#625276")
                )

                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(android.graphics.Color.parseColor("#EDE4FA"))
                    cornerRadius = 40f
                    setStroke(
                        2,
                        android.graphics.Color.parseColor("#DCCCF2")
                    )
                }

                elevation = 3f
                minHeight = 0
                minimumHeight = 0
                minWidth = 0
                minimumWidth = 0
                setPadding(22, 12, 22, 12)
            }

            val deleteButton = android.widget.Button(this).apply {
                text = "Delete"
                textSize = 13f
                isAllCaps = false

                setTextColor(
                    android.graphics.Color.parseColor("#A65F80")
                )

                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(android.graphics.Color.parseColor("#FCE4EF"))
                    cornerRadius = 40f
                    setStroke(
                        2,
                        android.graphics.Color.parseColor("#F3C9DC")
                    )
                }

                elevation = 3f
                minHeight = 0
                minimumHeight = 0
                minWidth = 0
                minimumWidth = 0
                setPadding(22, 12, 22, 12)
            }

            editButton.setOnClickListener {

                val intent = android.content.Intent(
                    this,
                    AddTaskActivity::class.java
                )

                intent.putExtra("edit_index", i)
                intent.putExtra("task_title", title)
                intent.putExtra("task_description", description)
                intent.putExtra("task_category", category)
                intent.putExtra("task_date", date)
                intent.putExtra("task_time", time)
                intent.putExtra(
                    "task_reminder",
                    task.optBoolean("reminder")
                )

                startActivityForResult(intent, 100)
            }

            // Premium Delete Confirmation Popup

            deleteButton.setOnClickListener {

                val dialog = android.app.Dialog(this)

                val density = resources.displayMetrics.density

                fun dp(value: Int): Int {
                    return (value * density).toInt()
                }

                val mainLayout = android.widget.LinearLayout(this).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    gravity = android.view.Gravity.CENTER

                    setPadding(
                        dp(24),
                        dp(26),
                        dp(24),
                        dp(22)
                    )

                    background =
                        android.graphics.drawable.GradientDrawable().apply {
                            setColor(
                                android.graphics.Color.parseColor("#FFF9E9")
                            )
                            cornerRadius = dp(28).toFloat()
                            setStroke(
                                dp(2),
                                android.graphics.Color.parseColor("#E8DDF5")
                            )
                        }
                }

                val heading = android.widget.TextView(this).apply {
                    text = "Delete this task?"
                    textSize = 21f

                    setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                    )

                    setTextColor(
                        android.graphics.Color.parseColor("#625276")
                    )

                    gravity = android.view.Gravity.CENTER

                    setPadding(
                        0,
                        dp(12),
                        0,
                        dp(8)
                    )
                }

                val message = android.widget.TextView(this).apply {
                    text = "Are you sure you want to delete \"$title\"?\nThis action cannot be undone."

                    textSize = 14f

                    setTextColor(
                        android.graphics.Color.parseColor("#887B96")
                    )

                    gravity = android.view.Gravity.CENTER

                    setLineSpacing(dp(4).toFloat(), 1f)
                }

                val popupButtonRow = android.widget.LinearLayout(this).apply {
                    orientation =
                        android.widget.LinearLayout.HORIZONTAL

                    gravity = android.view.Gravity.CENTER

                    setPadding(0, dp(24), 0, 0)
                }

                val keepButton = android.widget.TextView(this).apply {
                    text = "Keep Task"
                    textSize = 14f

                    setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                    )

                    setTextColor(
                        android.graphics.Color.parseColor("#625276")
                    )

                    gravity = android.view.Gravity.CENTER

                    setPadding(
                        dp(18),
                        dp(13),
                        dp(18),
                        dp(13)
                    )

                    background =
                        android.graphics.drawable.GradientDrawable().apply {
                            setColor(
                                android.graphics.Color.parseColor("#EDE4FA")
                            )
                            cornerRadius = dp(30).toFloat()
                            setStroke(
                                dp(1),
                                android.graphics.Color.parseColor("#DCCCF2")
                            )
                        }
                }

                val confirmButton = android.widget.TextView(this).apply {
                    text = "Yes, Delete"
                    textSize = 14f

                    setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                    )

                    setTextColor(android.graphics.Color.WHITE)

                    gravity = android.view.Gravity.CENTER

                    setPadding(
                        dp(18),
                        dp(13),
                        dp(18),
                        dp(13)
                    )

                    background =
                        android.graphics.drawable.GradientDrawable().apply {
                            setColor(
                                android.graphics.Color.parseColor("#D98EAF")
                            )
                            cornerRadius = dp(30).toFloat()
                        }
                }

                val keepParams =
                    android.widget.LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1f
                    ).apply {
                        marginEnd = dp(8)
                    }

                val deleteParams =
                    android.widget.LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1f
                    ).apply {
                        marginStart = dp(8)
                    }

                popupButtonRow.addView(keepButton, keepParams)
                popupButtonRow.addView(confirmButton, deleteParams)

                mainLayout.addView(heading)
                mainLayout.addView(message)
                mainLayout.addView(popupButtonRow)

                dialog.setContentView(mainLayout)
                dialog.setCancelable(true)

                dialog.window?.setBackgroundDrawableResource(
                    android.R.color.transparent
                )

                dialog.show()

                dialog.window?.setLayout(
                    dp(320),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                )

                keepButton.setOnClickListener {
                    dialog.dismiss()
                }

                confirmButton.setOnClickListener {

                    val updatedTasks = org.json.JSONArray()

                    for (j in 0 until tasks.length()) {
                        if (j != i) {
                            updatedTasks.put(tasks.getJSONObject(j))
                        }
                    }

                    taskPrefs.edit()
                        .putString("tasks", updatedTasks.toString())
                        .apply()

                    dialog.dismiss()
                    loadSavedTasks()
                }
            }

            val editParams =
                android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                )

            editParams.marginEnd =
                (8 * resources.displayMetrics.density).toInt()

            val deleteParams =
                android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                )

            buttonRow.addView(editButton, editParams)
            buttonRow.addView(deleteButton, deleteParams)

            card.addView(buttonRow)

            val params = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = 12

            taskContainer.addView(card, params)
        }

        findViewById<android.widget.TextView>(R.id.tvTaskCount).text =
            "${tasks.length()} Tasks"
    }

    private fun setupBottomNavigation() {

        val bottomNav = findViewById<BottomNavigationView>(
            R.id.bottomNav
        )

        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    true
                }

                R.id.nav_calendar -> {
                    startActivity(
                        android.content.Intent(
                            this,
                            CalendarActivity::class.java
                        )
                    )
                    true
                }

                R.id.nav_stats -> {
                    startActivity(
                        android.content.Intent(
                            this,
                            StatsActivity::class.java
                        )
                    )
                    true
                }

                else -> false
            }
        }
    }

    private fun setupAddTaskButton() {

        val addButton = findViewById<FloatingActionButton>(
            R.id.btnAddTask
        )

        addButton.setOnClickListener {

            val intent = android.content.Intent(
                this,
                AddTaskActivity::class.java
            )

            startActivityForResult(intent, 100)
        }
    }
}
