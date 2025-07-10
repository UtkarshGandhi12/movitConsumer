package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.activity.CollectionReportDetaialsActivity
import com.elitesoft.salessystem.databinding.ActivityCollctionItemInvoiceDetailsBinding
import com.elitesoft.salessystem.databinding.RowAllCollectionListreportItemBinding
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.model.CollectionReportDetailData
import com.elitesoft.salessystem.model.RouteCollectionResponse
import com.elitesoft.salessystem.utils.Utils
import kotlin.collections.ArrayList


class CollectionReportDetailsAdapter(
    var context: Context,
    var allList: ArrayList<CollectionReportDetailData.Data>
) : RecyclerView.Adapter<CollectionReportDetailsAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ActivityCollctionItemInvoiceDetailsBinding.inflate(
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
        System.out.println("invoice--> "+mData.invoiceNo)
        holder.binding.tvInvoiceAmount.text = "Invoice Amount: "+ Utils.getCurrency(context)+" "+ Utils.getCurrencyFormate2(context, mData.totalOutstanding.toDouble())
        holder.binding.tvInvoicenumber.text = "Invoice No: "+mData.invoiceNo
        holder.binding.tvInvoicedate.text = "Date: "+mData.invoiceDate
        holder.binding.tvCollectedDate.text = "Collected Date: "+mData.invoiceDate
        holder.binding.tvAmountCollected.text = "Amount Collected: "+ Utils.getCurrency(context)+" "+ Utils.getCurrencyFormate2(context, mData.paidAmt.toDouble())



        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: ActivityCollctionItemInvoiceDetailsBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}