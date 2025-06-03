package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowAdminOrderListBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.RouteInvoiceData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteInvoiceAdapter(
    var context: Context,
    var allList: ArrayList<RouteInvoiceData.Data>
) : RecyclerView.Adapter<AdminRouteInvoiceAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminInvoiceBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.invoice_number
        holder.binding.tvOrderDate.text = mData.invoice_date
        holder.binding.tvOutletName.text = mData.customer_name
        holder.binding.tvOrderValue.text = Utils.getCurrencyFormate2(context, mData.total_invoice_value.toDouble())

        holder.binding.tvAction.setOnClickListener {
            context.startActivity(
                Intent(context, RouteOrderDetailsActivity::class.java)
                    .putExtra("orderNo", mData.invoice_number)
                    .putExtra("orderId", mData.id.toString())
                    .putExtra("orderGross", mData.total_gross)
                    .putExtra("orderVat", mData.total_vat)
                    .putExtra("orderDiscount", mData.total_discount)
                    .putExtra("orderNet", mData.net_total_amount)
                    .putExtra("orderTotalValue", mData.total_invoice_value)
                    .putExtra("type", "invoice")
            )

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminInvoiceBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}