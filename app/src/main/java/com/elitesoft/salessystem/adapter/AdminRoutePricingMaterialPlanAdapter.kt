package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemMasterPriceBinding
import com.elitesoft.salessystem.databinding.RowItemPriceDetailsBinding
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminPricingPlanData

import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRoutePricingMaterialPlanAdapter(
    var context: Context,
    var allList: ArrayList<AdminPricingPlanData.Data.MaterialDetails>
) : RecyclerView.Adapter<AdminRoutePricingMaterialPlanAdapter.ViewHolder>(),Filterable{

    private var contactListFiltered: MutableList<AdminPricingPlanData.Data.MaterialDetails> = allList
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
           RowItemPriceDetailsBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = contactListFiltered[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.material_name
        holder.binding.tvOrderDate.text =  Utils.getCurrencyFormate2(context, mData.new_price.toDouble())
        holder.binding.tvOutletName.text = mData.material_code
        holder.binding.tvUomDisplay.text = mData.uom_name

        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemPriceDetailsBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                if (charString.isEmpty()) {
                    contactListFiltered = allList
                } else {

                    var mSplit = charString.split(" ")

                    val filteredList: MutableList<AdminPricingPlanData.Data.MaterialDetails> =
                        java.util.ArrayList<AdminPricingPlanData.Data.MaterialDetails>()
                    for (row in allList) {

                        var isContain = true
                        var name = row.material_code + " " + row.material_name
                        for (mSpW in mSplit) {
                            if (!name.contains(mSpW, true)) {
                                isContain = false
                            }
                        }

                        if (isContain) {
                            filteredList.add(row)
                        }
                    }
                    contactListFiltered = filteredList
                }
                val filterResults = FilterResults()
                filterResults.values = contactListFiltered
                return filterResults
            }

            override fun publishResults(
                charSequence: CharSequence,
                filterResults: FilterResults
            ) {
                contactListFiltered = filterResults.values as java.util.ArrayList<AdminPricingPlanData.Data.MaterialDetails>
                notifyDataSetChanged()
            }
        }
    }

}