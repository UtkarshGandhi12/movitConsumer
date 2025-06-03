package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowTaskListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.interfaces.OnItemUpdateListener
import com.elitesoft.salessystem.model.TaskList


class TaskAdapter(
    var context: Context,
    var allList: ArrayList<TaskList>
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    val onItemClickListener = context as OnItemClickListener

    val onItemUpdateListener = context as OnItemUpdateListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowTaskListBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData

        var str_date = mData.task_date

        holder.binding.executePendingBindings()

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, str_date.toString())
        }

        holder.binding.chTasklist.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                onItemUpdateListener.onItemsUpdate(
                    position,
                    str_date.toString(), isSelected = true
                )
                allList[position].isSelected = true
            } else {
                onItemUpdateListener.onItemsUpdate(
                    allList[position].task_id!!.toInt(),
                    str_date.toString(), isSelected = false
                )
                allList[position].isSelected = false
            }
        })

    }


    inner class ViewHolder(val binding: RowTaskListBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}