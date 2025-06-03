package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.activity.MasterDiscountDetailsActivity
import com.elitesoft.salessystem.activity.MasterDiscountListActivity
import com.elitesoft.salessystem.databinding.RowItemAdminPriceBinding
import com.elitesoft.salessystem.databinding.RowItemMasterDiscountDetailsBinding
import com.elitesoft.salessystem.databinding.RowItemMasterDisocuntBinding
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding
import com.elitesoft.salessystem.model.Discount
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class MasterRouteDiscountDetailsAdapter(
    var context: Context,
    var allList: ArrayList<Discount>
) : RecyclerView.Adapter<MasterRouteDiscountDetailsAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterDiscountDetailsBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        if (mData.discount_type == "1") {
            holder.binding.tvOrderNumber.text = "Percentage"
        } else {
            holder.binding.tvOrderNumber.text = "Value"
        }
        holder.binding.tvOrderDate.text = Utils.getCurrencyFormate(
            context, mData.upper_range!!.toFloat()
        )
        holder.binding.tvOutletName.text = Utils.getCurrencyFormate(
            context, mData.lower_range!!.toFloat()
        )
        holder.binding.tvOrderValue.text = mData.discount_value


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterDiscountDetailsBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}