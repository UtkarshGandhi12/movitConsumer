package com.elitesoft.salessystem.consumer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.ItemConsumerMenuBinding

class ConsumerHomeAdapter(
    private val list: ArrayList<ConsumerHomeModel>
) : RecyclerView.Adapter<ConsumerHomeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemConsumerMenuBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemConsumerMenuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.binding.txtTitle.text = item.title
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
