package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCustomerBinding
import com.elitesoft.salessystem.databinding.RowItemAdminDisocuntBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.databinding.RowItemAdminPriceBinding
import com.elitesoft.salessystem.databinding.RowItemAdminSalesmanBinding
import com.elitesoft.salessystem.databinding.RowItemAdminVehicleBinding
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminDiscountData
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.AdminVehicleListData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteDiscountListAdapter(
    var context: Context,
    var allList: ArrayList<AdminDiscountData.Data>
) : RecyclerView.Adapter<AdminRouteDiscountListAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminDisocuntBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.discount_name
        holder.binding.tvOrderDate.text = mData.from_date
        holder.binding.tvOutletName.text = mData.discount_on
        holder.binding.tvOrderValue.text = mData.to_date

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


    inner class ViewHolder(val binding: RowItemAdminDisocuntBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}