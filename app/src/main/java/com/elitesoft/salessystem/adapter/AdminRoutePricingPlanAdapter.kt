package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCustomerBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.databinding.RowItemAdminPriceBinding
import com.elitesoft.salessystem.databinding.RowItemAdminSalesmanBinding
import com.elitesoft.salessystem.databinding.RowItemAdminVehicleBinding
import com.elitesoft.salessystem.directorRole.PricingList.PricingDetailsActivity
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.AdminVehicleListData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRoutePricingPlanAdapter(
    var context: Context,
    var allList: ArrayList<AdminPricingPlanData.Data>
) : RecyclerView.Adapter<AdminRoutePricingPlanAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminPriceBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.plan_name
        holder.binding.tvOrderDate.text = mData.valid_from
        holder.binding.tvOutletName.text = mData.price_applied_on
        holder.binding.tvOrderValue.text = mData.valid_to

        holder.binding.tvAction.setOnClickListener {
            context.startActivity(
                Intent(context, PricingDetailsActivity::class.java)
            )
        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminPriceBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}