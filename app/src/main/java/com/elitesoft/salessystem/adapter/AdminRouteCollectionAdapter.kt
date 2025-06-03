package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowAdminOrderListBinding
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.RouteCollectionData
import com.elitesoft.salessystem.model.RouteCollectionDetailsData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteCollectionAdapter(
    var context: Context,
    var allList: ArrayList<RouteCollectionData.Data>
) : RecyclerView.Adapter<AdminRouteCollectionAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminCollectionsBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.collection_number
        holder.binding.tvOrderDate.text = mData.collection_date
        holder.binding.tvOutletName.text = mData.customer_name
        holder.binding.tvOrderValue.text = mData.route_name
        //   holder.binding.tvOrderValue.text = Utils.getCurrencyFormate2(context, mData.total_invoice_value.toDouble())

        holder.binding.tvAction.setOnClickListener {
            context.startActivity(
                Intent(context, RouteCollectionDetailsActivity::class.java)
                    .putExtra("orderNo", mData.collection_number)
                    .putExtra("orderId", mData.id.toString())

            )

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminCollectionsBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}