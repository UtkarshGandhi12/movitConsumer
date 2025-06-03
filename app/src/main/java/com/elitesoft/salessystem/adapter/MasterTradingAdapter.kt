package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterExpensetypeBinding
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding
import com.elitesoft.salessystem.databinding.RowItemMasterTradingCenterBinding
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.TredingData
import java.util.ArrayList


class MasterTradingAdapter(
    var context: Context,
    var allList: ArrayList<TredingData.Data>
) : RecyclerView.Adapter<MasterTradingAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterTradingCenterBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpenseCode.text = mData.trading_center_code
        holder.binding.tvExpanseName.text = mData.trading_name


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterTradingCenterBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}