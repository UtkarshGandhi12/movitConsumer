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
import com.elitesoft.salessystem.databinding.RowTopMovingBinding
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.RouteOrderData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteOrderAdapter(
    var context: Context,
    var allList: ArrayList<RouteOrderData.Data>
) : RecyclerView.Adapter<AdminRouteOrderAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowAdminOrderListBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.order_number
        holder.binding.tvOrderDate.text = mData.order_date
        holder.binding.tvOutletName.text = mData.customer_name
        holder.binding.tvOrderValue.text = mData.total_order_value

        holder.binding.tvAction.setOnClickListener {
            context.startActivity(
                Intent(context, RouteOrderDetailsActivity::class.java)
                    .putExtra("orderNo", mData.order_number)
                    .putExtra("orderId", mData.id.toString())
                    .putExtra("orderGross", mData.total_gross)
                    .putExtra("orderVat", mData.total_vat)
                    .putExtra("orderDiscount", mData.total_discount)
                    .putExtra("orderNet", mData.net_total_amount)
                    .putExtra("orderTotalValue", mData.total_order_value)
                    .putExtra("type", "order")
            )

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowAdminOrderListBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}