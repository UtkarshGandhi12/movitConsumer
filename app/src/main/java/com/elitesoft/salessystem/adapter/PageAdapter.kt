package com.elitesoft.salessystem.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.widget.TextView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.interfaces.OnItemClickListener

class PageAdapter(private val items: List<String>, var context: Context, var page_Select: String) :
    RecyclerView.Adapter<PageAdapter.PageViewHolder>() {
    val onItemClickListener = context as OnItemClickListener
    private var selectedItem = 0 // Initially no item is selected

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.raw_footer_text, parent, false)
        return PageViewHolder(view)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        //  holder.bind(items[position])
        System.out.println("Po--> " + position + " -> " +page_Select)
        if (page_Select != "1") {
            selectedItem=page_Select.toInt()-1
            holder.bind(items[position], position == selectedItem.toInt())
        } else {
            holder.bind(items[position], position == selectedItem.toInt())
        }



        holder.itemView.setOnClickListener {
            // Handle item click
            selectedItem = holder.adapterPosition

            onItemClickListener.onItemsClick(position, items[position])
        }
    }

    override fun getItemCount(): Int = items.size

    class PageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val itemText: TextView = itemView.findViewById(R.id.itemText)

        fun bind(text: String, isSelected: Boolean) {
            itemText.text = text

            if (isSelected) {
                itemText.setTextColor(Color.BLUE) // Change to your desired selected color
            } else {
                itemText.setTextColor(Color.BLACK) // Change to your desired unselected color
            }
        }

    }
}
