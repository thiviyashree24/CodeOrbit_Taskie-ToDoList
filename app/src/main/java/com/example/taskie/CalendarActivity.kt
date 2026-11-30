package com.example.taskie
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import org.json.JSONArray
class CalendarActivity : AppCompatActivity() {

    private lateinit var calendarGrid: android.widget.GridLayout
    private lateinit var tvCalendarMonth: TextView
    private lateinit var btnPreviousMonth: TextView
    private lateinit var btnNextMonth: TextView
    private lateinit var tvCalendarTaskCount: TextView
    private lateinit var tvSelectedDate: TextView
    private lateinit var calendarTaskContainer: LinearLayout

    private val taskPrefs by lazy {
        getSharedPreferences("TaskieTasks", MODE_PRIVATE)
    }

    private var selectedDate = ""
    private val displayedMonth = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        calendarGrid = findViewById(R.id.calendarGrid)
        tvCalendarMonth = findViewById(R.id.tvCalendarMonth)
        btnPreviousMonth = findViewById(R.id.btnPreviousMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        tvCalendarTaskCount = findViewById(R.id.tvCalendarTaskCount)
        calendarTaskContainer = findViewById(R.id.calendarTaskContainer)

        findViewById<TextView>(R.id.btnCalendarBack).setOnClickListener {
            finish()
        }

        btnPreviousMonth.setOnClickListener {
            changeMonth(-1)
        }

        btnNextMonth.setOnClickListener {
            changeMonth(1)
        }

        val today = Calendar.getInstance()
        displayedMonth.timeInMillis = today.timeInMillis

        selectedDate =
            "${today.get(Calendar.DAY_OF_MONTH)}/${today.get(Calendar.MONTH) + 1}/${today.get(Calendar.YEAR)}"

        tvCalendarMonth.text = SimpleDateFormat(
            "MMMM yyyy",
            Locale.getDefault()
        ).format(today.time)

        renderCalendar()
        showTasksForSelectedDate()
    }

    private fun renderCalendar() {

        calendarGrid.removeAllViews()

        val year = displayedMonth.get(Calendar.YEAR)
        val month = displayedMonth.get(Calendar.MONTH)

        val days = arrayOf(
            "MON", "TUE", "WED", "THU",
            "FRI", "SAT", "SUN"
        )

        val density = resources.displayMetrics.density

        // Weekday headings
        for (i in days.indices) {

            val dayView = TextView(this)
            dayView.text = days[i]
            dayView.textSize = 11f
            dayView.gravity = Gravity.CENTER

            dayView.setTextColor(
                android.graphics.Color.parseColor("#9486AA")
            )

            val params = android.widget.GridLayout.LayoutParams(
                android.widget.GridLayout.spec(0),
                android.widget.GridLayout.spec(i, 1f)
            )

            params.width = 0
            params.height = (38 * density).toInt()

            calendarGrid.addView(dayView, params)
        }

        val firstDay = Calendar.getInstance()
        firstDay.set(year, month, 1)

        val startDay =
            (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7

        val totalDays =
            firstDay.getActualMaximum(Calendar.DAY_OF_MONTH)

        val tasks = JSONArray(
            taskPrefs.getString("tasks", "[]")
        )

        val taskDates = mutableSetOf<String>()
        val completedTaskDates = mutableSetOf<String>()

        for (i in 0 until tasks.length()) {

            val task = tasks.getJSONObject(i)
            val taskDate = task.optString("date")

            taskDates.add(taskDate)

            if (task.optBoolean("completed", false)) {
                completedTaskDates.add(taskDate)
            }
        }

        // Calendar dates
        for (day in 1..totalDays) {

            val position = startDay + day - 1
            val row = position / 7 + 1
            val column = position % 7

            val dateView = TextView(this)

            dateView.textSize = 16f
            dateView.gravity = Gravity.CENTER

            dateView.setTextColor(
                android.graphics.Color.parseColor("#625276")
            )

            val dateKey = "$day/${month + 1}/$year"

            val isSelected = selectedDate == dateKey
            val hasTasks = taskDates.contains(dateKey)
            val hasCompletedTasks =
                completedTaskDates.contains(dateKey)

            val today = Calendar.getInstance()

            val isToday =
                day == today.get(Calendar.DAY_OF_MONTH) &&
                        month == today.get(Calendar.MONTH) &&
                        year == today.get(Calendar.YEAR)

            // Show task indicator
            dateView.text = if (hasTasks) {
                "$day\n•"
            } else {
                day.toString()
            }

            // Pending = Pink, Completed = Lavender
            if (hasTasks) {

                dateView.setTextColor(
                    android.graphics.Color.parseColor(
                        if (hasCompletedTasks) {
                            "#B6A5CC"
                        } else {
                            "#E8A8C8"
                        }
                    )
                )
            }

            // Date background
            val shape =
                android.graphics.drawable.GradientDrawable()

            shape.cornerRadius = 18 * density

            shape.setColor(
                android.graphics.Color.parseColor(
                    if (isSelected) "#C8B5E8" else "#FFF9FC"
                )
            )

            // Today's pink border
            if (isToday && !isSelected) {

                shape.setStroke(
                    (2 * density).toInt(),
                    android.graphics.Color.parseColor("#E8A8C8")
                )
            }

            dateView.background = shape

            val params = android.widget.GridLayout.LayoutParams(
                android.widget.GridLayout.spec(row),
                android.widget.GridLayout.spec(column, 1f)
            )

            params.width = 0
            params.height = (46 * density).toInt()
            params.setMargins(2, 3, 2, 3)

            calendarGrid.addView(dateView, params)

            // Date selection
            dateView.setOnClickListener {

                selectedDate = dateKey
                displayedMonth.set(year, month, day)

                tvCalendarMonth.text = SimpleDateFormat(
                    "MMMM yyyy",
                    Locale.getDefault()
                ).format(displayedMonth.time)

                renderCalendar()
                showTasksForSelectedDate()
            }
        }
    }

    private fun changeMonth(amount: Int) {

        displayedMonth.add(Calendar.MONTH, amount)
        displayedMonth.set(Calendar.DAY_OF_MONTH, 1)

        val year = displayedMonth.get(Calendar.YEAR)
        val month = displayedMonth.get(Calendar.MONTH)

        selectedDate = "1/${month + 1}/$year"

        tvCalendarMonth.text = SimpleDateFormat(
            "MMMM yyyy",
            Locale.getDefault()
        ).format(displayedMonth.time)

        renderCalendar()
        showTasksForSelectedDate()
    }

    private fun showTasksForSelectedDate() {

        tvSelectedDate.text = "Tasks for $selectedDate 📅"

        calendarTaskContainer.removeAllViews()

        val tasks = JSONArray(
            taskPrefs.getString("tasks", "[]")
        )

        var foundTasks = 0
        var completedCount = 0
        var pendingCount = 0

        for (i in 0 until tasks.length()) {

            val task = tasks.getJSONObject(i)

            if (task.optString("date") == selectedDate) {

                foundTasks++

                val taskView = TextView(this)

                val title = task.optString("title")
                val category = task.optString("category")
                val time = task.optString("time")
                val completed =
                    task.optBoolean("completed", false)

                if (completed) {
                    completedCount++
                } else {
                    pendingCount++
                }

                taskView.text = buildString {

                    append(if (completed) "✓ " else "♡ ")
                    append(title)
                    append("\n")
                    append(category)

                    if (time.isNotEmpty()) {
                        append(" • $time")
                    }

                    if (completed) {
                        append("\nCompleted ✨")
                    }
                }

                taskView.textSize = 16f

                taskView.setTextColor(
                    android.graphics.Color.parseColor("#625276")
                )

                taskView.setPadding(22, 24, 22, 24)

                taskView.background =
                    getDrawable(R.drawable.bg_calendar_task)

                taskView.elevation = 3f
                taskView.setLineSpacing(5f, 1f)

                taskView.typeface =
                    android.graphics.Typeface.create(
                        "sans-serif-rounded",
                        android.graphics.Typeface.NORMAL
                    )

                if (completed) {

                    taskView.paintFlags =
                        taskView.paintFlags or
                                android.graphics.Paint.STRIKE_THRU_TEXT_FLAG

                    taskView.setTextColor(
                        android.graphics.Color.parseColor("#B6A5CC")
                    )

                    taskView.alpha = 0.8f
                }

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                params.bottomMargin =
                    (14 * resources.displayMetrics.density).toInt()

                calendarTaskContainer.addView(taskView, params)
            }
        }

        // Task summary
        tvCalendarTaskCount.text =
            "♡ $foundTasks Tasks  •  ✓ $completedCount Completed  •  $pendingCount Pending"

        // Empty state
        if (foundTasks == 0) {

            val emptyView = TextView(this)

            emptyView.text = "🌷\nNo tasks for this day!"

            emptyView.background =
                getDrawable(R.drawable.bg_calendar_empty)

            emptyView.gravity = Gravity.CENTER
            emptyView.textSize = 15f

            emptyView.setTextColor(
                android.graphics.Color.parseColor("#A49BB5")
            )

            emptyView.height =
                (140 * resources.displayMetrics.density).toInt()

            calendarTaskContainer.addView(emptyView)
        }
    }
}
