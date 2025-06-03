package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterBankListBinding
import com.elitesoft.salessystem.databinding.RowItemOutstandingBinding
import com.elitesoft.salessystem.databinding.RowItemPaymentTermListBinding
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.PaymentTermData
import java.util.ArrayList


class MasterOutStandingAdapter(
    var context: Context,
    var allList: ArrayList<Collection>
) : RecyclerView.Adapter<MasterOutStandingAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemOutstandingBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpenseCode.text = mData.customerId
        holder.binding.tvExpanseName.text = mData.remainingAmt


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemOutstandingBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}