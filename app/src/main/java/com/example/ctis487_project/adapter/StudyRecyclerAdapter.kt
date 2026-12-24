package com.example.ctis487_project.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.R
import com.example.ctis487_project.databinding.ItemCompactBinding
import com.example.ctis487_project.databinding.ItemDetailedBinding
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.util.Constant
import com.example.ctis487_project.util.DateUtil

class StudyRecyclerAdapter(var con: Context, var arr: ArrayList<StudyItem>)
    : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    //true -> detailed card layout, false -> compact row layout
    var detailed = true

    lateinit var adapterInterface: StudyInterface

    //MainActivity implements this interface
    interface StudyInterface {
        fun openItem(item: StudyItem)
        fun completeItem(item: StudyItem)
    }

    init {
        adapterInterface = con as StudyInterface
    }

    inner class DetailedVH(val bindItem: ItemDetailedBinding)
        : RecyclerView.ViewHolder(bindItem.root) {
    }

    inner class CompactVH(val bindItem: ItemCompactBinding)
        : RecyclerView.ViewHolder(bindItem.root) {
    }

    //decides which layout each row uses
    override fun getItemViewType(position: Int): Int {
        if (detailed)
            return 1
        else
            return 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (viewType == 1) {
            val bindDetailed = ItemDetailedBinding.inflate(LayoutInflater.from(con), parent, false)
            return DetailedVH(bindDetailed)
        } else {
            val bindCompact = ItemCompactBinding.inflate(LayoutInflater.from(con), parent, false)
            return CompactVH(bindCompact)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        var selected = arr[position]
        val day = DateUtil.dayName(selected.dayOfWeek)

        if (getItemViewType(position) == 1) {
            var detailedHolder = holder as DetailedVH
            detailedHolder.bindItem.tvDetailedDay.text = con.getString(R.string.item_day, day)
            detailedHolder.bindItem.tvDetailedCourse.text = selected.course
            detailedHolder.bindItem.tvDetailedTopic.text = selected.topic

            when (selected.type) {
                Constant.TYPE_EXAM -> detailedHolder.bindItem.tvDetailedType.text = con.getString(R.string.type_exam)
                Constant.TYPE_ASSIGNMENT -> detailedHolder.bindItem.tvDetailedType.text = con.getString(R.string.type_assignment)
                else -> detailedHolder.bindItem.tvDetailedType.text = con.getString(R.string.type_study)
            }
            when (selected.priority) {
                Constant.PRIORITY_HIGH -> detailedHolder.bindItem.tvDetailedPriority.text = con.getString(R.string.priority_high)
                Constant.PRIORITY_LOW -> detailedHolder.bindItem.tvDetailedPriority.text = con.getString(R.string.priority_low)
                else -> detailedHolder.bindItem.tvDetailedPriority.text = con.getString(R.string.priority_medium)
            }

            detailedHolder.bindItem.tvDetailedDuration.text = con.getString(R.string.minutes_value, selected.durationMin)

            if (selected.dueDate != null)
                detailedHolder.bindItem.tvDetailedDue.text =
                    con.getString(R.string.due_value, DateUtil.full(selected.dueDate!!))
            else
                detailedHolder.bindItem.tvDetailedDue.text = con.getString(R.string.no_due_date)

            detailedHolder.bindItem.tvDetailedNote.text = selected.note
            if (selected.note.isEmpty())
                detailedHolder.bindItem.tvDetailedNote.visibility = View.GONE
            else
                detailedHolder.bindItem.tvDetailedNote.visibility = View.VISIBLE

            val (badge, ink) = when (selected.priority) {
                Constant.PRIORITY_HIGH -> R.drawable.nx_high to "#AD3F50"
                Constant.PRIORITY_LOW -> R.drawable.nx_low to "#187650"
                else -> R.drawable.nx_medium to "#945210"
            }
            with(detailedHolder.bindItem) {
                tvDetailedPriority.setBackgroundResource(badge)
                tvDetailedPriority.setTextColor(android.graphics.Color.parseColor(ink))
                btnItemComplete.setImageResource(if (selected.completed) R.drawable.ic_check_circle else R.drawable.ic_circle)
                btnItemComplete.contentDescription = con.getString(if (selected.completed) R.string.mark_open else R.string.mark_done)
                root.alpha = if (selected.completed) 0.8f else 1f
            }

            detailedHolder.bindItem.root.setOnClickListener {
                adapterInterface.openItem(selected)
            }
            detailedHolder.bindItem.btnItemComplete.setOnClickListener {
                adapterInterface.completeItem(selected)
            }
        } else {
            var compactHolder = holder as CompactVH
            compactHolder.bindItem.tvCompactDay.text = day
            compactHolder.bindItem.tvCompactTopic.text = selected.topic

            var status = con.getString(R.string.status_open)
            if (selected.completed)
                status = con.getString(R.string.status_done)
            compactHolder.bindItem.tvCompactMeta.text =
                con.getString(R.string.item_compact_meta, selected.course, selected.durationMin, status)

            if (selected.completed) {
                compactHolder.bindItem.ivCompactCheck.setImageResource(R.drawable.ic_check_circle)
                compactHolder.bindItem.root.alpha = 0.6f
            } else {
                compactHolder.bindItem.ivCompactCheck.setImageResource(R.drawable.ic_circle)
                compactHolder.bindItem.root.alpha = 1f
            }

            compactHolder.bindItem.ivCompactCheck.contentDescription =
                con.getString(if (selected.completed) R.string.mark_open else R.string.mark_done)
            compactHolder.bindItem.root.setOnClickListener {
                adapterInterface.openItem(selected)
            }
            compactHolder.bindItem.ivCompactCheck.setOnClickListener {
                adapterInterface.completeItem(selected)
            }
        }
    }

    override fun getItemCount(): Int {
        return arr.size
    }
}
