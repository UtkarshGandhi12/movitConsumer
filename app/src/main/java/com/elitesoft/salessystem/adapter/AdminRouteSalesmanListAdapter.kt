package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCustomerBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.databinding.RowItemAdminSalesmanBinding
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.directorRole.SalesmenList.SalesmenDetailsActivity
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import java.util.ArrayList


class AdminRouteSalesmanListAdapter(
    var context: Context,
    var allList: ArrayList<AdminSalesmenListData.Data>
) : RecyclerView.Adapter<AdminRouteSalesmanListAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminSalesmanBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.salesman_code
        holder.binding.tvOrderDate.text = mData.salesman_type_name
        holder.binding.tvOutletName.text = mData.salesman_name
        holder.binding.tvOrderValue.text = mData.route_name

        //holder.binding.tvAction.visibility=View.GONE
        holder.binding.tvAction.setOnClickListener {
            System.out.println("pp--> "+allList[position])
            context.startActivity(
                Intent(context, SalesmenDetailsActivity::class.java)
                    .putExtra("salesmenData", Gson().toJson(allList[position]))
                    .putExtra("salemen_id", mData.id.toString())
            )

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminSalesmanBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}