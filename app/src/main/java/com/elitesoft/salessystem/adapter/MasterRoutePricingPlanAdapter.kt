package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding

import com.elitesoft.salessystem.model.Item
import java.util.ArrayList


class MasterRoutePricingPlanAdapter(
    var context: Context,
    var allList: ArrayList<Item>
) : RecyclerView.Adapter<MasterRoutePricingPlanAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
           RowItemMasterPriceBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.itemName
        holder.binding.tvOrderDate.text = mData.itemPrice
        holder.binding.tvOutletName.text = mData.itemCode
        holder.binding.tvUomDisplay.text = mData.itemUOMName

        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterPriceBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}