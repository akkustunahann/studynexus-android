package com.example.ctis487_project

import android.Manifest
import android.graphics.Canvas
import android.graphics.Paint
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.example.ctis487_project.databinding.SheetFiltersBinding
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.adapter.StudyRecyclerAdapter
import com.example.ctis487_project.databinding.ActivityMainBinding
import com.example.ctis487_project.databinding.DialogWeekBinding
import com.example.ctis487_project.db.StudyDB
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.model.WeekPlan
import com.example.ctis487_project.util.Constant
import com.example.ctis487_project.util.DateUtil
import com.example.ctis487_project.util.ReminderScheduler
import com.example.ctis487_project.util.SoundUtil
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity(), StudyRecyclerAdapter.StudyInterface {
    lateinit var b: ActivityMainBinding
    lateinit var studyDB: StudyDB
    lateinit var adapter: StudyRecyclerAdapter

    private lateinit var filters: SheetFiltersBinding
    var weekStart = DateUtil.monday()           //Monday of the week on the screen
    val weekItems = ArrayList<StudyItem>()      //all items of the week (from DB)
    val shownItems = ArrayList<StudyItem>()     //items after filter/sort (shown in recycler)
    val courseNames = ArrayList<String>()
    var weekLive: LiveData<List<StudyItem>>? = null
    var sortDue = false

    //WeeksActivity sends back the selected saved week
    val weeksLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val selected = result.data!!.getLongExtra(Constant.EXTRA_WEEK, 0L)
            if (selected != 0L)
                switchWeek(selected)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        studyDB = StudyDB.getInstance(this)

        adapter = StudyRecyclerAdapter(this, shownItems)
        b.recyclerItems.layoutManager = LinearLayoutManager(this)
        b.recyclerItems.adapter = adapter

        b.btnAdd.setOnClickListener {
            val intent = Intent(this, TaskEditorActivity::class.java)
            intent.putExtra(Constant.EXTRA_WEEK, weekStart)
            startActivity(intent)
        }
        b.btnPrev.setOnClickListener { switchWeek(weekStart - 7) }
        b.btnNext.setOnClickListener { switchWeek(weekStart + 7) }
        b.btnToday.setOnClickListener { switchWeek(DateUtil.monday()) }

        //switch between the two recycler layouts
        b.btnViewMode.setOnClickListener {
            adapter.detailed = !adapter.detailed
            b.btnViewMode.setImageResource(if (adapter.detailed) R.drawable.nx_list else R.drawable.nx_planner)
            adapter.notifyDataSetChanged()
            if (adapter.detailed)
                b.btnViewMode.contentDescription = getString(R.string.compact_view)
            else
                b.btnViewMode.contentDescription = getString(R.string.detailed_view)
        }
        val sheet = BottomSheetDialog(this)
        filters = SheetFiltersBinding.inflate(layoutInflater)
        sheet.setContentView(filters.root)
        filters.btnShowTasks.setOnClickListener { sheet.dismiss() }
        sheet.setOnDismissListener { render() }
        b.btnFilters.setOnClickListener { sheet.show() }
        filters.btnSort.setOnClickListener {
            sortDue = !sortDue
            if (sortDue)
                filters.btnSort.text = getString(R.string.sort_default)
            else
                filters.btnSort.text = getString(R.string.sort_due)
            render()
        }
        b.btnSaveWeek.setOnClickListener { showSaveWeekDialog() }
        b.bottomNav.setOnItemSelectedListener { entry ->
            when (entry.itemId) {
                R.id.nav_saved -> weeksLauncher.launch(Intent(this, WeeksActivity::class.java))
                R.id.nav_insights -> startActivity(Intent(this, InsightsActivity::class.java)
                    .putExtra(Constant.EXTRA_WEEK, weekStart))
                R.id.nav_discover -> startActivity(Intent(this, DiscoverActivity::class.java)
                    .putExtra(Constant.EXTRA_WEEK, weekStart))
                R.id.nav_planner -> {
                    b.plannerBar.setExpanded(true, true)
                    b.recyclerItems.scrollToPosition(0)
                }
            }
            // The other destinations are separate activities.
            entry.itemId == R.id.nav_planner
        }

        //filter spinners
        filters.spinStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.status_filter))
        filters.spinPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.priority_filter))

        val filterListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                render()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        filters.spinCourse.onItemSelectedListener = filterListener
        filters.spinStatus.onItemSelectedListener = filterListener
        filters.spinPriority.onItemSelectedListener = filterListener

        //course spinner is filled from the Courses table
        studyDB.studyDAO().getCourses().observe(this) { courses ->
            courseNames.clear()
            for (course in courses)
                courseNames.add(course.name)
            val choices = ArrayList<String>()
            choices.add(getString(R.string.all_courses))
            choices.addAll(courseNames)
            filters.spinCourse.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, choices)
            render()
        }

        //GESTURE: swipe right -> complete, swipe left -> delete
        val swipe = object : ItemTouchHelper.SimpleCallback(0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                                target: RecyclerView.ViewHolder): Boolean {
                return false
            }
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onChildDraw(c: Canvas, recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder, dX: Float, dY: Float,
                actionState: Int, isCurrentlyActive: Boolean) {
                if (dX != 0f) {
                    val row = viewHolder.itemView
                    val right = dX > 0
                    val unit = resources.displayMetrics.density
                    val size = (24 * unit).toInt()
                    val x = if (right) row.left + size else row.right - 2 * size
                    val y = row.top + (row.height - size) / 2
                    paint.color = getColor(if (right) R.color.green else R.color.red)
                    c.save()
                    c.clipRect(if (right) row.left.toFloat() else row.right + dX, row.top.toFloat(),
                        if (right) row.left + dX else row.right.toFloat(), row.bottom.toFloat())
                    c.drawRoundRect(row.left.toFloat(), row.top.toFloat(), row.right.toFloat(),
                        row.bottom.toFloat(), 16 * unit, 16 * unit, paint)
                    val reopen = shownItems.getOrNull(viewHolder.bindingAdapterPosition)?.completed == true
                    val icon = when {
                        !right -> R.drawable.nx_trash
                        reopen -> R.drawable.nx_back
                        else -> R.drawable.nx_tick
                    }
                    getDrawable(icon)?.mutate()?.apply {
                        setTint(android.graphics.Color.WHITE)
                        setBounds(x, y, x + size, y + size)
                        draw(c)
                    }
                    c.restore()
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val item = shownItems.getOrNull(viewHolder.bindingAdapterPosition) ?: return
                if (direction == ItemTouchHelper.RIGHT)
                    completeItem(item)
                else
                    deleteItem(item)
            }
        }
        ItemTouchHelper(swipe).attachToRecyclerView(b.recyclerItems)

        switchWeek(weekStart)

        //WORKER: daily reminder
        ReminderScheduler.schedule(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    //shows the items of the given week
    fun switchWeek(week: Long) {
        weekStart = DateUtil.monday(week)
        b.tvWeekRange.text = DateUtil.span(weekStart)

        //stop observing the old week, start observing the new week
        if (weekLive != null)
            weekLive!!.removeObservers(this)
        weekLive = studyDB.studyDAO().getWeekItems(weekStart)
        weekLive!!.observe(this) { list ->
            weekItems.clear()
            weekItems.addAll(list)
            render()
        }
    }

    //applies filters + sorting, updates the list and the progress card
    fun render() {
        val course = filters.spinCourse.selectedItemPosition       //0 = all courses
        val status = filters.spinStatus.selectedItemPosition       //0 = all, 1 = open, 2 = done
        val priority = filters.spinPriority.selectedItemPosition   //0 = all, 1 = high, 2 = medium, 3 = low

        val active = listOf(course, status, priority).count { it > 0 } + (if (sortDue) 1 else 0)
        b.btnFilters.text = if (active == 0) getString(R.string.filters)
            else getString(R.string.filters_active, active)
        var filtered = weekItems.filter { item ->
            (course <= 0 || item.course == courseNames[course - 1]) &&
            (status <= 0 || (status == 1 && !item.completed) || (status == 2 && item.completed)) &&
            (priority <= 0 || item.priority == 3 - priority)
        }
        if (sortDue)
            filtered = filtered.sortedBy { if (it.dueDate == null) Long.MAX_VALUE else it.dueDate!! }

        shownItems.clear()
        shownItems.addAll(filtered)
        adapter.notifyDataSetChanged()

        val done = weekItems.count { it.completed }
        var percent = 0
        if (weekItems.size > 0)
            percent = done * 100 / weekItems.size
        b.tvTotal.text = weekItems.size.toString()
        b.tvCompleted.text = done.toString()
        val minutes = weekItems.sumOf { it.durationMin }
        b.tvMinutes.text = getString(R.string.hours_minutes, minutes / 60, minutes % 60)
        b.tvProgress.text = getString(R.string.progress_percentage, percent)
        b.progressWeek.progress = percent

        if (shownItems.isEmpty()) {
            b.tvEmpty.visibility = View.VISIBLE
            if (weekItems.isEmpty())
                b.tvEmpty.text = getString(R.string.empty_week_none)
            else
                b.tvEmpty.text = getString(R.string.empty_week)
        } else
            b.tvEmpty.visibility = View.GONE
    }

    //row clicked -> open the editor
    override fun openItem(item: StudyItem) {
        val intent = Intent(this, TaskEditorActivity::class.java)
        intent.putExtra(Constant.EXTRA_ITEM_ID, item.id)
        intent.putExtra(Constant.EXTRA_WEEK, weekStart)
        startActivity(intent)
    }

    //done button, check icon or swipe right
    override fun completeItem(item: StudyItem) {
        item.completed = !item.completed
        studyDB.studyDAO().updateItem(item)
        if (item.completed)
            SoundUtil.completed(this)

        var message = R.string.task_reopened
        if (item.completed)
            message = R.string.task_completed
        Snackbar.make(b.root, message, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) {
                item.completed = !item.completed
                studyDB.studyDAO().updateItem(item)
            }.show()
    }

    //swipe left
    fun deleteItem(item: StudyItem) {
        studyDB.studyDAO().deleteItem(item)
        Snackbar.make(b.root, R.string.task_deleted, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) {
                studyDB.studyDAO().insertItem(item)
            }.show()
    }

    fun showSaveWeekDialog() {
        val dialog = DialogWeekBinding.inflate(layoutInflater)
        dialog.etWeekName.setText(getString(R.string.default_week_name, DateUtil.span(weekStart)))
        AlertDialog.Builder(this)
            .setTitle(R.string.save_week_title)
            .setView(dialog.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                val label = dialog.etWeekName.text.toString().trim()
                if (label.isNotEmpty()) {
                    studyDB.studyDAO().insertWeek(WeekPlan(weekStart, label))
                    Snackbar.make(b.root, R.string.week_saved, Snackbar.LENGTH_SHORT).show()
                }
            }
            .show()
    }
}
