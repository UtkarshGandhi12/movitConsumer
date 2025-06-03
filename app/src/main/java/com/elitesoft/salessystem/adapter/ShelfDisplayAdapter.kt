package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowBrandListBinding
import com.elitesoft.salessystem.databinding.RowShelfdisplayListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.Distribution


class ShelfDisplayAdapter(
    var context: Context,
    var allList: ArrayList<Distribution>
) : RecyclerView.Adapter<ShelfDisplayAdapter.ViewHolder>() {

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowShelfdisplayListBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData

        /*if (mData.isPosted) {
            holder.binding.ivCheckDone.visibility = View.VISIBLE
        } else {
            holder.binding.ivCheckDone.visibility = View.GONE
        }*/

        holder.binding.executePendingBindings()

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, "dialog")
        }

    }


    inner class ViewHolder(val binding: RowShelfdisplayListBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}