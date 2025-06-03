package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterCategoryBinding
import com.elitesoft.salessystem.databinding.RowItemMasterExpensetypeBinding
import com.elitesoft.salessystem.databinding.RowItemMasterLanguageBinding
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding
import com.elitesoft.salessystem.databinding.RowItemMasterSubcategoryBinding
import com.elitesoft.salessystem.model.CategoryData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.LanguageData
import com.elitesoft.salessystem.model.SubCategoryData
import java.util.ArrayList


class MasterSubCategoryAdapter(
    var context: Context,
    var allList: ArrayList<SubCategoryData.Data>
) : RecyclerView.Adapter<MasterSubCategoryAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemMasterSubcategoryBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData
        holder.binding.tvExpanseName.text = mData.customer_sub_category_name
        holder.binding.tvCategoryName.text = mData.customer_category_name

        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemMasterSubcategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}