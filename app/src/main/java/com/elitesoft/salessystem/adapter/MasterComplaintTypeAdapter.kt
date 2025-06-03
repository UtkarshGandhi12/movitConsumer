package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterCompalintTypeBinding
import com.elitesoft.salessystem.databinding.RowItemMasterExpensetypeBinding
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding
import com.elitesoft.salessystem.model.ComplaintType
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import java.util.ArrayList


class MasterComplaintTypeAdapter(
    var context: Context,
    var allList: ArrayList<ComplaintType>
) : RecyclerView.Adapter<MasterComplaintTypeAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterCompalintTypeBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpenseCode.text = mData.complaint_type_code
        holder.binding.tvExpanseName.text = mData.complaint_type_name


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterCompalintTypeBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}