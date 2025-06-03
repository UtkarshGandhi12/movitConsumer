package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowRouteListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.interfaces.OnItemUpdateListener
import com.elitesoft.salessystem.model.RouteList

class RouteAdapter(
    private val context: Context,
    private var allList: ArrayList<RouteList>
) : RecyclerView.Adapter<RouteAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: MutableList<RouteList> = ArrayList(allList)
    private val onItemClickListener = context as OnItemClickListener
    private val onItemUpdateListener = context as OnItemUpdateListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowRouteListBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = contactListFiltered.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mData = contactListFiltered[position]
        holder.binding.item = mData
        holder.binding.executePendingBindings()
        holder.binding.chTasklist.text = mData.route_name

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, mData.route_name.toString())
        }

        // Remove previous listener to avoid unwanted behavior
        holder.binding.chTasklist.setOnCheckedChangeListener(null)
        holder.binding.chTasklist.isChecked = mData.isSelected

        holder.binding.chTasklist.setOnCheckedChangeListener { _, isChecked ->
            mData.isSelected = isChecked
            if (isChecked) {
                if (mData.route_name == "Select All") {
                    contactListFiltered.forEach { it.isSelected = true }
                }
            } else {
                if (mData.route_name == "Select All") {
                    contactListFiltered.forEach { it.isSelected = false }
                }
            }
            onItemUpdateListener.onItemsUpdate(position, mData.route_name.toString(), isChecked)
            notifyDataSetChanged()
        }
    }

    inner class ViewHolder(val binding: RowRouteListBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Method to get selected items
    fun getSelectedItems(): List<RouteList> {
        return contactListFiltered.filter { it.isSelected }
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                contactListFiltered = if (charString.isEmpty()) {
                    ArrayList(allList)
                } else {
                    allList.filter { it.route_name?.lowercase()?.contains(charString.lowercase()) == true }
                        .toMutableList()
                }
                return FilterResults().apply { values = contactListFiltered }
            }

            override fun publishResults(charSequence: CharSequence, filterResults: FilterResults) {
                contactListFiltered = filterResults.values as? ArrayList<RouteList> ?: arrayListOf()
                notifyDataSetChanged()
            }
        }
    }
}
