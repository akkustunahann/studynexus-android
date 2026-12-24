package com.example.ctis487_project

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.ctis487_project.databinding.ActivityInsightsBinding
import com.example.ctis487_project.db.StudyDB
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.util.Constant
import com.example.ctis487_project.util.DateUtil
import com.example.ctis487_project.util.ReminderScheduler
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter

class InsightsActivity : AppCompatActivity() {
    lateinit var b: ActivityInsightsBinding
    lateinit var studyDB: StudyDB
    var week = DateUtil.monday()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityInsightsBinding.inflate(layoutInflater)
        setContentView(b.root)
        week = intent.getLongExtra(Constant.EXTRA_WEEK, DateUtil.monday())
        b.tvInsightsWeek.text = DateUtil.span(week)
        b.btnBack.setOnClickListener { finish() }
        b.btnTestReminder.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS), 111)
            } else {
                ReminderScheduler.testNow(this)
                Toast.makeText(this, R.string.worker_test_queued, Toast.LENGTH_SHORT).show()
            }
        }
        //EXTERNAL LIBRARY: MPAndroidChart draws the weekly chart
        studyDB = StudyDB.getInstance(this)
        studyDB.studyDAO().getWeekItems(week).observe(this) { list ->
            render(list)
        }
    }
    fun render(list: List<StudyItem>) {
        val done = list.count { it.completed }
        val percent = if (list.isEmpty()) 0 else done * 100 / list.size
        b.summary.text = getString(R.string.stats_summary, percent, list.size - done)
        b.tvInsightsCount.text = getString(R.string.insights_progress, done, list.size)
        b.tvInsightsMinutes.text = getString(R.string.insights_minutes,
            list.filter { it.completed }.sumOf { it.durationMin }, list.sumOf { it.durationMin })
        val planned = (1..7).map { day ->
            BarEntry((day - 1).toFloat(),
                list.filter { it.dayOfWeek == day }.sumOf { it.durationMin } / 60f)
        }
        val finished = (1..7).map { day ->
            BarEntry((day - 1).toFloat(),
                list.filter { it.dayOfWeek == day && it.completed }.sumOf { it.durationMin } / 60f)
        }
        val plannedSet = BarDataSet(planned, getString(R.string.chart_planned))
        val doneSet = BarDataSet(finished, getString(R.string.chart_completed))
        plannedSet.color = android.graphics.Color.rgb(188, 198, 230)
        doneSet.color = android.graphics.Color.rgb(74, 113, 237)
        val hideZero = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                if (value == 0f)
                    return ""
                return String.format("%.2f", value)
            }
        }
        plannedSet.valueFormatter = hideZero
        doneSet.valueFormatter = hideZero
        val data = BarData(plannedSet, doneSet)
        val groupSpace = 0.22f
        val barSpace = 0.03f
        data.barWidth = 0.36f
        b.barChart.data = data
        b.barChart.description.isEnabled = false
        b.barChart.axisRight.isEnabled = false
        b.barChart.axisLeft.axisMinimum = 0f
        b.barChart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            granularity = 1f
            axisMinimum = 0f
            axisMaximum = 7f
            setCenterAxisLabels(true)
            valueFormatter = object : ValueFormatter() {
                private val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                override fun getFormattedValue(value: Float): String =
                    labels.getOrElse(value.toInt()) { "" }
            }
        }
        b.barChart.groupBars(0f, groupSpace, barSpace)
        b.barChart.setFitBars(false)
        b.barChart.invalidate()
        val upcoming = list.filter { !it.completed && it.dueDate != null }
            .sortedBy { it.dueDate }.take(5)
        b.tvUpcoming.text = if (upcoming.isEmpty()) getString(R.string.no_upcoming)
        else upcoming.joinToString("\n\n") {
            "${DateUtil.full(it.dueDate!!)}  •  ${it.course} — ${it.topic}"
        }
    }
}
