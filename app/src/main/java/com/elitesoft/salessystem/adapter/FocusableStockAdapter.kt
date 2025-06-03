package com.elitesoft.salessystem.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.model.ItemData
import kotlin.collections.ArrayList

class FocusableStockAdapter(private val items: ArrayList<ItemData.Data>) : RecyclerView.Adapter<FocusableStockAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.textView.text = items[position].itemCode+" - "+items[position].itemName
    }

    override fun getItemCount(): Int {
        return items.size
    }
}

