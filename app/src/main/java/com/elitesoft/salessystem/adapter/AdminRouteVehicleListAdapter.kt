package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCustomerBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.databinding.RowItemAdminSalesmanBinding
import com.elitesoft.salessystem.databinding.RowItemAdminVehicleBinding
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.AdminVehicleListData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteVehicleListAdapter(
    var context: Context,
    var allList: ArrayList<AdminVehicleListData.Data>
) : RecyclerView.Adapter<AdminRouteVehicleListAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminVehicleBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.vehicle_number
        holder.binding.tvOrderDate.text = mData.vehicle_type_name
        holder.binding.tvOutletName.text = mData.vehicle_owner
        holder.binding.tvOrderValue.text = mData.status

        holder.binding.tvAction.setOnClickListener {
           /* context.startActivity(
                Intent(context, RouteOrderDetailsActivity::class.java)
                    .putExtra("orderNo", mData.invoice_number)
                    .putExtra("orderId", mData.id.toString())
                    .putExtra("orderGross", mData.total_gross)
                    .putExtra("orderVat", mData.total_vat)
                    .putExtra("orderDiscount", mData.total_discount)
                    .putExtra("orderNet", mData.net_total_amount)
                    .putExtra("orderTotalValue", mData.total_invoice_value)
                    .putExtra("type", "invoice")
            )*/

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminVehicleBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}