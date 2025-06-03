package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsBinding
import com.elitesoft.salessystem.databinding.RowItemAdminExpensesBinding
import com.elitesoft.salessystem.databinding.RowItemTripExpensesBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.model.RouteExpensesData
import com.elitesoft.salessystem.model.TripExpensesData
import java.util.ArrayList


class TourExpensesAdapter(
    var context: Context,
    var allList: ArrayList<TripExpensesData.Data>
) : RecyclerView.Adapter<TourExpensesAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemTripExpensesBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpenseCode.text = mData.expense_code
        holder.binding.tvExpenseDate.text = mData.expense_date
        holder.binding.tvExpType.text = mData.expense_type_code+"-"+mData.expense_type_name
        holder.binding.tvExpValue.text = mData.expense_amount
        //   holder.binding.tvOrderValue.text = Utils.getCurrencyFormate2(context, mData.total_invoice_value.toDouble())


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemTripExpensesBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}