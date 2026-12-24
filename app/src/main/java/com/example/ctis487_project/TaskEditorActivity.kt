package com.example.ctis487_project

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ctis487_project.databinding.ActivityTaskEditorBinding
import com.example.ctis487_project.db.StudyDB
import com.example.ctis487_project.model.Course
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.util.Constant
import com.example.ctis487_project.util.DateUtil
import java.time.LocalDate

class TaskEditorActivity : AppCompatActivity() {
    lateinit var b: ActivityTaskEditorBinding
    lateinit var studyDB: StudyDB
    var weekStart = DateUtil.monday()
    var item: StudyItem? = null     //null -> new item, not null -> edit existing item
    var due: Long? = null           //selected due date (epoch day)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTaskEditorBinding.inflate(layoutInflater)
        setContentView(b.root)

        studyDB = StudyDB.getInstance(this)
        weekStart = intent.getLongExtra(Constant.EXTRA_WEEK, DateUtil.monday())
        val itemId = intent.getIntExtra(Constant.EXTRA_ITEM_ID, 0)

        b.spinType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.item_types))
        b.spinDay.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.week_days))

        b.btnBack.setOnClickListener { finish() }
        b.btnChooseDue.setOnClickListener { pickDueDate() }
        b.btnClearDue.setOnClickListener {
            due = null
            showDueDate()
        }
        b.btnSave.setOnClickListener { saveItem() }
        b.btnDelete.setOnClickListener { confirmDelete() }

        if (itemId > 0)
            item = studyDB.studyDAO().getItem(itemId)

        if (item != null) {
            //EDIT mode: fill the form with the item
            b.tvFormTitle.setText(R.string.edit_item)
            b.btnDelete.visibility = View.VISIBLE
            weekStart = item!!.weekStart
            b.etCourse.setText(item!!.course)
            b.etTopic.setText(item!!.topic)
            b.etDuration.setText(item!!.durationMin.toString())
            b.etNote.setText(item!!.note)
            b.spinType.setSelection(item!!.type)
            b.spinDay.setSelection(item!!.dayOfWeek - 1)
            when (item!!.priority) {
                Constant.PRIORITY_HIGH -> b.priorityChips.check(R.id.chipHigh)
                Constant.PRIORITY_LOW -> b.priorityChips.check(R.id.chipLow)
                else -> b.priorityChips.check(R.id.chipMedium)
            }
            due = item!!.dueDate
        } else {
            //NEW mode
            b.tvFormTitle.setText(R.string.new_item)
            b.btnDelete.visibility = View.GONE
            b.etDuration.setText("45")
            b.priorityChips.check(R.id.chipMedium)
            b.spinDay.setSelection(DateUtil.dayOfWeek(DateUtil.today()) - 1)
        }
        showDueDate()
    }

    fun pickDueDate() {
        var date = LocalDate.now()
        if (due != null)
            date = LocalDate.ofEpochDay(due!!)
        //month is 0-11 in DatePickerDialog, 1-12 in LocalDate
        DatePickerDialog(this, { _, year, month, day ->
            due = LocalDate.of(year, month + 1, day).toEpochDay()
            showDueDate()
        }, date.year, date.monthValue - 1, date.dayOfMonth).show()
    }

    fun showDueDate() {
        if (due != null)
            b.tvDueDate.text = DateUtil.full(due!!)
        else
            b.tvDueDate.text = getString(R.string.no_due_date)
    }

    fun saveItem() {
        b.tilCourse.error = null
        b.tilTopic.error = null
        b.tilDuration.error = null

        val course = b.etCourse.text.toString().trim()
        val topic = b.etTopic.text.toString().trim()
        val durationText = b.etDuration.text.toString()
        val note = b.etNote.text.toString().trim()

        if (course.isEmpty()) {
            b.tilCourse.error = getString(R.string.error_course)
            return
        }
        if (topic.isEmpty()) {
            b.tilTopic.error = getString(R.string.error_topic)
            return
        }
        if (durationText.isEmpty() || durationText.toInt() < 1 || durationText.toInt() > 1440) {
            b.tilDuration.error = getString(R.string.error_duration)
            return
        }

        var priority = Constant.PRIORITY_MEDIUM
        if (b.priorityChips.checkedChipId == R.id.chipHigh)
            priority = Constant.PRIORITY_HIGH
        else if (b.priorityChips.checkedChipId == R.id.chipLow)
            priority = Constant.PRIORITY_LOW

        var id = 0
        var completed = false
        if (item != null) {
            id = item!!.id
            completed = item!!.completed
        }

        val record = StudyItem(id, weekStart, b.spinDay.selectedItemPosition + 1, course, topic,
            b.spinType.selectedItemPosition, durationText.toInt(), priority, due, note, completed)

        studyDB.studyDAO().insertCourse(Course(course))
        if (id == 0)
            studyDB.studyDAO().insertItem(record)
        else
            studyDB.studyDAO().updateItem(record)

        Toast.makeText(this, R.string.item_saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    fun confirmDelete() {
        if (item == null)
            return
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_item)
            .setMessage(R.string.confirm_delete_item)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                studyDB.studyDAO().deleteItem(item!!)
                finish()
            }
            .show()
    }
}
