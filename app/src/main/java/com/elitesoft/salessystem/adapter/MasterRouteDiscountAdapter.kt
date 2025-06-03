package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.activity.MasterDiscountDetailsActivity
import com.elitesoft.salessystem.activity.MasterDiscountListActivity
import com.elitesoft.salessystem.databinding.RowItemAdminPriceBinding
import com.elitesoft.salessystem.databinding.RowItemMasterDisocuntBinding
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding
import com.elitesoft.salessystem.model.Item
import java.util.ArrayList


class MasterRouteDiscountAdapter(
    var context: Context,
    var allList: ArrayList<Item>
) : RecyclerView.Adapter<MasterRouteDiscountAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterDisocuntBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.itemUOMName
        holder.binding.tvOrderDate.text = mData.itemCurrentPrice
        holder.binding.tvOutletName.text = mData.itemUOMId
        holder.binding.tvOrderValue.text = mData.itemBatch

        holder.binding.tvView.setOnClickListener {
            context.startActivity(Intent(context, MasterDiscountDetailsActivity::class.java).putExtra("discount_id",mData.itemId).putExtra("name",mData.itemUOMName))

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterDisocuntBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}