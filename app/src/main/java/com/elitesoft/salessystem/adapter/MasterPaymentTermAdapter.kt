package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterBankListBinding
import com.elitesoft.salessystem.databinding.RowItemPaymentTermListBinding
import com.elitesoft.salessystem.model.PaymentTermData
import java.util.ArrayList


class MasterPaymentTermAdapter(
    var context: Context,
    var allList: ArrayList<PaymentTermData.Data>
) : RecyclerView.Adapter<MasterPaymentTermAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemPaymentTermListBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpenseCode.text = mData.payment_code
        holder.binding.tvExpanseName.text = mData.payment_term


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemPaymentTermListBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}