package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCollectionsBinding
import com.elitesoft.salessystem.databinding.RowItemAdminExpensesBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.directorRole.RouteExpenses.RouteExpenseDetailsActivity
import com.elitesoft.salessystem.model.RouteExpensesData
import java.util.ArrayList


class AdminRouteExpensesAdapter(
    var context: Context,
    var allList: ArrayList<RouteExpensesData.Data>
) : RecyclerView.Adapter<AdminRouteExpensesAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminExpensesBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.expense_no
        holder.binding.tvOrderDate.text = mData.expense_date
        holder.binding.tvOutletName.text = mData.route_code+"-"+mData.route_name
        holder.binding.tvOrderValue.text = mData.expense_amount
        //   holder.binding.tvOrderValue.text = Utils.getCurrencyFormate2(context, mData.total_invoice_value.toDouble())

        holder.binding.tvAction.setOnClickListener {
            context.startActivity(
                Intent(context, RouteExpenseDetailsActivity::class.java)
                    .putExtra("expense_no", mData.expense_no)
                    .putExtra("warehouse", mData.warehouse_code+"-"+mData.warehouse_name)
                    .putExtra("route", mData.route_code+"-"+mData.route_name)
                    .putExtra("salesmen", mData.salesman_code+"-"+mData.salesman_name)
                    .putExtra("expense_date", mData.expense_date)
                    .putExtra("expense_amt", mData.expense_amount)
                    .putExtra("expense_cmt", mData.comment)
                    .putExtra("expense_type", mData.expense_type)
            )

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminExpensesBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}