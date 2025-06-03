package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.databinding.RowPlanogramBinding
import com.elitesoft.salessystem.databinding.RowTopCustomerBinding
import com.elitesoft.salessystem.databinding.RowTopCustomerNewBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Planogram
import com.elitesoft.salessystem.model.TopCustomerData
import com.elitesoft.salessystem.utils.Utils


class TopCustomerAdapter(
    var context: Context,
    var allList: ArrayList<TopCustomerData.Data>
) : RecyclerView.Adapter<TopCustomerAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowTopCustomerNewBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData

        /*  holder.binding.tvName.text = mData.customer_name
          holder.binding.tvRegion.text = "Region: " + mData.region_name
          holder.binding.tvRoute.text = "Route: " + mData.route_code + " - " + mData.route_name
          holder.binding.tvSale.text = "Total Sale: " + mData.current_month_sale*/

        holder.binding.tvName.text = mData.customer_code + " " + mData.customer_name
        holder.binding.tvCustCode.text = mData.route_name
        holder.binding.tvTotalSale.text = mData.current_month_sale
        holder.binding.tvPrevious.text = mData.previous_month_sale

        var previous_month_sale = mData.previous_month_sale.replace(",", "")
        var current_month_sale = mData.current_month_sale.replace(",", "")

        var per = 0.0f
        try {
            per =
                Utils.twoDigit((current_month_sale.toFloat() - previous_month_sale.toFloat()) / previous_month_sale.toFloat() * 100)
        } catch (e: Exception) {
            if (current_month_sale == "0") {
                per = 0f
            }else{
                per = 100f
            }
        }
        if (previous_month_sale == current_month_sale) {
            holder.binding.imgGrowth.visibility = View.GONE
        } else if (per == 0.0f) {
            holder.binding.imgGrowth.visibility = View.GONE
        } else {
            holder.binding.imgGrowth.visibility = View.VISIBLE
            if (current_month_sale.toFloat() > previous_month_sale.toFloat()) {
                holder.binding.imgGrowth.setBackgroundResource(R.drawable.ic_up)
            } else {
                holder.binding.imgGrowth.setBackgroundResource(R.drawable.ic_down)
            }
        }
        var per_send = per.toString().replace("-", "")
        holder.binding.tvGrowth.text = per_send + "%"



        holder.binding.executePendingBindings()


    }


    inner class ViewHolder(val binding: RowTopCustomerNewBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}