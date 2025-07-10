package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.activity.CollectionReportDetaialsActivity
import com.elitesoft.salessystem.databinding.RowAllCollectionListreportItemBinding
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.model.RouteCollectionResponse
import kotlin.collections.ArrayList


class CollectionReportListAdapter(
    var context: Context,
    var allList: ArrayList<RouteCollectionResponse.Data>
) : RecyclerView.Adapter<CollectionReportListAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowAllCollectionListreportItemBinding.inflate(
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
        holder.binding.tvOrderNo.text = mData.collectionNumber

        holder.itemView.setOnClickListener {
            context.startActivity(
                Intent(context, CollectionReportDetaialsActivity::class.java)
                    .putExtra("orderId", mData.id.toString())
                    .putExtra("orderno", mData.collectionNumber.toString())
                    .putExtra("orderdate", mData.collectionDate.toString())
                    .putExtra("customerName", mData.customerName.toString())
                    .putExtra("type", mData.collectionType.toString())

            )
        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowAllCollectionListreportItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}