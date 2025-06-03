package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsBinding
import com.elitesoft.salessystem.databinding.RowItemAdminExpensesBinding
import com.elitesoft.salessystem.databinding.RowItemRouteStockBinding
import com.elitesoft.salessystem.databinding.RowItemTripExpensesBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.model.RouteExpensesData
import com.elitesoft.salessystem.model.TripExpensesData
import com.elitesoft.salessystem.model.WarehouseStockData
import java.util.ArrayList


class ReportWarehouseStockAdapter(
    var context: Context,
    var allList: ArrayList<WarehouseStockData.Data>
) : RecyclerView.Adapter<ReportWarehouseStockAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemRouteStockBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvCode.text = mData.material_code
        holder.binding.tvMaterialnmae.text = mData.material_name
        holder.binding.tvUom.text = mData.uom
        holder.binding.tvQty.text = mData.available_qty_in_ctn


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemRouteStockBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}