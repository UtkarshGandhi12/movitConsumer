package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsDetailsBinding
import com.elitesoft.salessystem.model.RouteCollectionDetailsData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteCollectionDetailsAdapter(
    var context: Context,
    var allList: ArrayList<RouteCollectionDetailsData.Data>
) : RecyclerView.Adapter<AdminRouteCollectionDetailsAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminCollectionsDetailsBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.invoice_no
        holder.binding.tvOrderDate.text = ""
        holder.binding.tvOutletName.text = Utils.getCurrencyFormate2(context, mData.total_outstanding.toDouble())
        holder.binding.tvOrderValue.text = Utils.getCurrencyFormate2(context, mData.paid_amt.toDouble())
        holder.binding.tvremaingStanding.text =Utils.getCurrencyFormate2(context, mData.outstanding_amt.toDouble())
        //   holder.binding.tvOrderValue.text = Utils.getCurrencyFormate2(context, mData.total_invoice_value.toDouble())


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminCollectionsDetailsBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}