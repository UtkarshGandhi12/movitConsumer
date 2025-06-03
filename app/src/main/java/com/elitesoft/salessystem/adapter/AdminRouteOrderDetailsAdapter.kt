package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.InvoiceDetailActivity
import com.elitesoft.salessystem.databinding.RowAdminOrderListBinding
import com.elitesoft.salessystem.databinding.RowItemAdminOrderBinding
import com.elitesoft.salessystem.databinding.RowTopMovingBinding
import com.elitesoft.salessystem.model.RouteOrderData
import com.elitesoft.salessystem.model.RouteOrderDetailsData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteOrderDetailsAdapter(
    var context: Context,
    var allList: ArrayList<RouteOrderDetailsData.Data>
) : RecyclerView.Adapter<AdminRouteOrderDetailsAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminOrderBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvName.text = mData.material_name
        holder.binding.tvUOM.text = mData.uom_name
        holder.binding.tvQty.text = mData.quantity.toString()
        holder.binding.tvPrice.text =
            Utils.getCurrencyFormate2(context, mData.unite_price.toDouble())
        holder.binding.tvTotal.text = Utils.getCurrencyFormate2(context,mData.total.toDouble()).toString()




        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}