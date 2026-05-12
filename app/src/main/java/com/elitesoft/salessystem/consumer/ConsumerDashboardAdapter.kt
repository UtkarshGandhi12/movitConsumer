package com.elitesoft.salessystem.consumer

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R

class DashboardAdapter(
    private val list: ArrayList<DashboardModel>
) : RecyclerView.Adapter<DashboardAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val imgIcon: ImageView = view.findViewById(R.id.imgIcon)
        val txtTitle: TextView = view.findViewById(R.id.txtTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.txtTitle.text = item.title
        holder.imgIcon.setImageResource(item.icon)
        holder.itemView.setOnClickListener {

            when (item.title) {

                "Portfolio" -> {

                    val intent = Intent(
                        holder.itemView.context,
                        ConsumerDashboardActivity::class.java
                    )

                    holder.itemView.context.startActivity(intent)
                }
                "Transaction" -> {

                    val intent = Intent(
                        holder.itemView.context,
                        ConsumerHomeActivity::class.java
                    )

                    holder.itemView.context.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}