package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowCompititorBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener



class CompetitorInfoAdapter(
    var context: Context,
    var allList: ArrayList<String>
) : RecyclerView.Adapter<CompetitorInfoAdapter.ViewHolder>() {

    private var contactListFiltered: ArrayList<String> = allList

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowCompititorBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = contactListFiltered[position]
//        holder.binding.item = mData
        holder.binding.executePendingBindings()

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, "dialog")
        }

    }


    inner class ViewHolder(val binding: RowCompititorBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }


}