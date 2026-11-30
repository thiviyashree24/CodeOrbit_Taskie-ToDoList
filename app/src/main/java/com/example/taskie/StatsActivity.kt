
package com.example.taskie

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StatsActivity : AppCompatActivity() {

    private lateinit var tvTotalTasks: TextView
    private lateinit var tvCompletedTasks: TextView
    private lateinit var tvPendingTasks: TextView
    private lateinit var tvCompletionPercent: TextView
    private lateinit var progressBarCompletion: ProgressBar
    private lateinit var tvDailyStats: TextView
    private lateinit var tvWeeklyStats: TextView
    private lateinit var tvMonthlyStats: TextView

    private val taskPrefs by lazy {
        getSharedPreferences("TaskieTasks", MODE_PRIVATE)
    }

    private val purple = Color.parseColor("#625276")
    private val lavender = Color.parseColor("#B6A5CC")
    private val pink = Color.parseColor("#E8A8C8")
    private val muted = Color.parseColor("#9486AA")
    private val cream = Color.parseColor("#FFF9E9")
    private val blue = Color.parseColor("#A9C8E8")

    data class TaskInfo(
        val title: String,
        val date: String,
        val completed: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)
        findViewById<TextView>(R.id.btnStatsHome).setOnClickListener {
            finish()
        }
        tvTotalTasks = findViewById(R.id.tvTotalTasks)
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks)
        tvPendingTasks = findViewById(R.id.tvPendingTasks)
        tvCompletionPercent = findViewById(R.id.tvCompletionPercent)
        progressBarCompletion = findViewById(R.id.progressBarCompletion)
        tvDailyStats = findViewById(R.id.tvDailyStats)
        tvWeeklyStats = findViewById(R.id.tvWeeklyStats)
        tvMonthlyStats = findViewById(R.id.tvMonthlyStats)

        updateStatistics()
    }

    override fun onResume() {
        super.onResume()

        if (::tvTotalTasks.isInitialized) {
            updateStatistics()
        }
    }

    private fun readTasks(): List<TaskInfo> {

        val result = mutableListOf<TaskInfo>()

        val tasks = JSONArray(
            taskPrefs.getString("tasks", "[]")
        )

        for (i in 0 until tasks.length()) {

            val task = tasks.getJSONObject(i)

            result.add(
                TaskInfo(
                    title = task.optString("title"),
                    date = task.optString("date"),
                    completed = task.optBoolean("completed", false)
                )
            )
        }

        return result
    }

    private fun parseDate(value: String): Calendar? {

        return try {

            val format = SimpleDateFormat(
                "d/M/yyyy",
                Locale.US
            )

            format.isLenient = false

            val date: Date = format.parse(value) ?: return null

            Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

        } catch (e: Exception) {
            null
        }
    }

    private fun sameDay(first: Calendar, second: Calendar): Boolean {

        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
                first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    }

    private fun updateStatistics() {

        val tasks = readTasks()

        val total = tasks.size
        val completed = tasks.count { it.completed }
        val pending = total - completed

        val percentage = if (total > 0) {
            (completed * 100) / total
        } else {
            0
        }

        // 1. Total Tasks
        tvTotalTasks.text = total.toString()

        // 2. Completed Tasks
        tvCompletedTasks.text = completed.toString()

        // 3. Pending Tasks
        tvPendingTasks.text = pending.toString()

        // 4. Completion Percentage
        tvCompletionPercent.text = "$percentage% Completed"
        progressBarCompletion.progress = percentage

        // 5. Daily Productivity
        showDailyStatistics(tasks)

        // 6. Weekly Statistics
        showWeeklyStatistics(tasks)

        // 7. Monthly Statistics
        showMonthlyStatistics(tasks)
    }

    private fun showDailyStatistics(tasks: List<TaskInfo>) {

        val today = Calendar.getInstance()

        val todayTasks = tasks.filter {
            val date = parseDate(it.date)
            date != null && sameDay(date, today)
        }

        val completed = todayTasks.count { it.completed }
        val pending = todayTasks.size - completed

        val percentage = if (todayTasks.isNotEmpty()) {
            completed * 100 / todayTasks.size
        } else {
            0
        }

        tvDailyStats.text =
            "Today's Tasks: ${todayTasks.size}\n" +
                    "Completed: $completed ✨\n" +
                    "Pending: $pending ♡\n" +
                    "Productivity: $percentage%"
    }

    private fun showWeeklyStatistics(tasks: List<TaskInfo>) {

        val today = Calendar.getInstance()

        val weekStart = today.clone() as Calendar

        weekStart.set(
            Calendar.DAY_OF_WEEK,
            Calendar.MONDAY
        )

        weekStart.set(
            Calendar.HOUR_OF_DAY, 0
        )

        weekStart.set(
            Calendar.MINUTE, 0
        )

        weekStart.set(
            Calendar.SECOND, 0
        )

        weekStart.set(
            Calendar.MILLISECOND, 0
        )

        val weekEnd = weekStart.clone() as Calendar
        weekEnd.add(Calendar.DAY_OF_MONTH, 7)

        val weeklyTasks = tasks.filter {

            val date = parseDate(it.date)

            date != null &&
                    !date.before(weekStart) &&
                    date.before(weekEnd)
        }

        val completed = weeklyTasks.count { it.completed }
        val pending = weeklyTasks.size - completed

        tvWeeklyStats.text =
            "This Week's Tasks: ${weeklyTasks.size}\n" +
                    "Completed: $completed ✨\n" +
                    "Pending: $pending ♡\n" +
                    "Keep going! 🌷"

        val dailyData = mutableListOf<Pair<String, Int>>()

        for (i in 0 until 7) {

            val day = weekStart.clone() as Calendar
            day.add(Calendar.DAY_OF_MONTH, i)

            val count = weeklyTasks.count {

                val date = parseDate(it.date)

                date != null && sameDay(date, day) && it.completed
            }

            val label = SimpleDateFormat(
                "EEE",
                Locale.getDefault()
            ).format(day.time)

            dailyData.add(label to count)
        }

        addChartBelow(tvWeeklyStats, dailyData, lavender)
    }

    private fun showMonthlyStatistics(tasks: List<TaskInfo>) {

        val today = Calendar.getInstance()

        val month = today.get(Calendar.MONTH)
        val year = today.get(Calendar.YEAR)

        val monthlyTasks = tasks.filter {

            val date = parseDate(it.date)

            date != null &&
                    date.get(Calendar.MONTH) == month &&
                    date.get(Calendar.YEAR) == year
        }

        val completed = monthlyTasks.count { it.completed }
        val pending = monthlyTasks.size - completed

        val percentage = if (monthlyTasks.isNotEmpty()) {
            completed * 100 / monthlyTasks.size
        } else {
            0
        }

        tvMonthlyStats.text =
            "This Month's Tasks: ${monthlyTasks.size}\n" +
                    "Completed: $completed ✨\n" +
                    "Pending: $pending ♡\n" +
                    "Monthly Progress: $percentage%"

        val monthlyData = mutableListOf<Pair<String, Int>>()

        val firstDay = Calendar.getInstance().apply {
            set(year, month, 1)
        }

        val totalDays = firstDay.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        val weeks = (totalDays + 6) / 7

        for (i in 0 until weeks) {

            val startDay = i * 7 + 1
            val endDay = minOf(startDay + 6, totalDays)

            val count = monthlyTasks.count {

                val date = parseDate(it.date)

                date != null &&
                        date.get(Calendar.DAY_OF_MONTH) in startDay..endDay &&
                        it.completed
            }

            monthlyData.add("Week ${i + 1}" to count)
        }

        addChartBelow(tvMonthlyStats, monthlyData, pink)
    }

    // 8. Cute Pastel Progress Charts
    private fun addChartBelow(
        anchor: TextView,
        data: List<Pair<String, Int>>,
        barColor: Int
    ) {

        val parent = anchor.parent as? LinearLayout ?: return

        val oldChart = parent.findViewWithTag<View>(
            anchor.id.toString() + "_chart"
        )

        if (oldChart != null) {
            parent.removeView(oldChart)
        }

        val chart = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = anchor.id.toString() + "_chart"
            setPadding(0, 16, 0, 4)
        }

        val maxValue = maxOf(
            data.maxOfOrNull { it.second } ?: 0,
            1
        )

        for ((label, value) in data) {

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 7, 0, 7)
            }

            val labelView = TextView(this).apply {
                text = label
                textSize = 12f
                setTextColor(muted)
                typeface = Typeface.create(
                    "sans-serif-rounded",
                    Typeface.NORMAL
                )
                gravity = Gravity.CENTER_VERTICAL
            }

            row.addView(
                labelView,
                LinearLayout.LayoutParams(
                    (65 * resources.displayMetrics.density).toInt(),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            val progress = ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
            )

            progress.max = maxValue
            progress.progress = value
            progress.progressTintList =
                android.content.res.ColorStateList.valueOf(barColor)

            progress.progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(cream)

            progress.layoutParams = LinearLayout.LayoutParams(
                0,
                (10 * resources.displayMetrics.density).toInt(),
                1f
            )

            row.addView(progress)

            val valueView = TextView(this).apply {
                text = value.toString()
                textSize = 12f
                setTextColor(purple)
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }

            row.addView(
                valueView,
                LinearLayout.LayoutParams(
                    (32 * resources.displayMetrics.density).toInt(),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            chart.addView(row)
        }

        val anchorIndex = parent.indexOfChild(anchor)

        if (anchorIndex >= 0) {
            parent.addView(chart, anchorIndex + 1)
        }
    }
}
