package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterBankListBinding
import com.elitesoft.salessystem.databinding.RowItemMasterCompalintTypeBinding
import com.elitesoft.salessystem.model.BankData


class MasterBankAdapter(
    var context: Context,
    var allList: List<BankData.Data>
) : RecyclerView.Adapter<MasterBankAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterBankListBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpenseCode.text = mData.bank_code
        holder.binding.tvExpanseName.text = mData.bank_name


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterBankListBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}