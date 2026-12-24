package com.example.ctis487_project.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.WeeksActivity
import com.example.ctis487_project.databinding.ItemWeekBinding
import com.example.ctis487_project.model.WeekPlan
import com.example.ctis487_project.util.DateUtil

class WeekRecyclerAdapter(val context: Context, val arr: ArrayList<WeekPlan>)
    : RecyclerView.Adapter<WeekRecyclerAdapter.RecyclerViewItemHolder>() {

    inner class RecyclerViewItemHolder(val bindingItem: ItemWeekBinding)
        : RecyclerView.ViewHolder(bindingItem.root)

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerViewItemHolder {
        val binding = ItemWeekBinding.inflate(LayoutInflater.from(context), viewGroup, false)
        return RecyclerViewItemHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerViewItemHolder, position: Int) {
        val selected = arr[position]
        val activity = context as WeeksActivity

        holder.bindingItem.tvWeekLabel.text = selected.label
        holder.bindingItem.tvWeekRange.text = DateUtil.span(selected.weekStart)

        holder.bindingItem.root.setOnClickListener {
            activity.chooseWeek(selected.weekStart)
        }
        holder.bindingItem.btnDeleteWeek.setOnClickListener {
            activity.confirmDelete(selected)
        }
    }

    override fun getItemCount(): Int {
        return arr.size
    }
}
