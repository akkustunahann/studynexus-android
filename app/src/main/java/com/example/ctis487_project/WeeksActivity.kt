package com.example.ctis487_project

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_project.adapter.WeekRecyclerAdapter
import com.example.ctis487_project.databinding.ActivityWeeksBinding
import com.example.ctis487_project.db.StudyDB
import com.example.ctis487_project.model.WeekPlan
import com.example.ctis487_project.util.Constant
import com.example.ctis487_project.util.DateUtil

class WeeksActivity : AppCompatActivity() {
    lateinit var b: ActivityWeeksBinding
    lateinit var studyDB: StudyDB
    lateinit var adapter: WeekRecyclerAdapter
    val weekList = ArrayList<WeekPlan>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityWeeksBinding.inflate(layoutInflater)
        setContentView(b.root)

        studyDB = StudyDB.getInstance(this)

        adapter = WeekRecyclerAdapter(this, weekList)
        b.recyclerWeeks.layoutManager = LinearLayoutManager(this)
        b.recyclerWeeks.adapter = adapter

        b.btnBack.setOnClickListener { finish() }
        b.btnThisWeek.setOnClickListener { chooseWeek(DateUtil.monday()) }

        studyDB.studyDAO().getWeeks().observe(this) { weeks ->
            b.emptySaved.visibility = if (weeks.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            weekList.clear()
            weekList.addAll(weeks)
            b.tvSavedCount.text = getString(R.string.saved_week_count, weekList.size)
            adapter.notifyDataSetChanged()
        }
    }

    //sends the selected week back to MainActivity
    fun chooseWeek(week: Long) {
        val resultIntent = Intent()
        resultIntent.putExtra(Constant.EXTRA_WEEK, week)
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    fun confirmDelete(plan: WeekPlan) {
        AlertDialog.Builder(this)
            .setTitle(R.string.remove_saved_week)
            .setMessage(R.string.remove_week_explanation)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                studyDB.studyDAO().deleteWeek(plan)
            }
            .show()
    }
}
