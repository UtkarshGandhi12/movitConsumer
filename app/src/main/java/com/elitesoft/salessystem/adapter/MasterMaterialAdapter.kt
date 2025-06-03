package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterMaterialBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.ItemData


class MasterMaterialAdapter(
    var context: Context,
    var allList: ArrayList<ItemData.Data>
) : RecyclerView.Adapter<MasterMaterialAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterMaterialBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData

        holder.binding.tvOrderNumber.text=mData.itemName
        holder.binding.tvOutletName.text=mData.itemCode

        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterMaterialBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}