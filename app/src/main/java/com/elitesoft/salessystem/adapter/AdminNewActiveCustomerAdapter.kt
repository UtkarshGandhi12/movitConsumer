package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowNewCustomerBinding
import com.elitesoft.salessystem.model.ActiveCustomerGrowthData
import java.util.ArrayList


class AdminNewActiveCustomerAdapter(
    var context: Context,
    var allList: ArrayList<ActiveCustomerGrowthData.Data>
) : RecyclerView.Adapter<AdminNewActiveCustomerAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: MutableList<ActiveCustomerGrowthData.Data> = allList
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowNewCustomerBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

      //  val mData = allList[position]
        val mData = contactListFiltered[position]
        holder.binding.item = mData
        holder.binding.tvName.text = mData.customer_code
        holder.binding.tvTotalSale.text = mData.customer_name
        holder.binding.tvPrevious.text = mData.route_name
        holder.binding.tvGrowth.text = mData.contact_no
        holder.binding.tvdate.text=mData.first_invoice_date

        holder.binding.executePendingBindings()

    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                if (charString.isEmpty()) {
                    contactListFiltered = allList
                } else {

                    var mSplit = charString.split(" ")

                    val filteredList: MutableList<ActiveCustomerGrowthData.Data> =
                        java.util.ArrayList<ActiveCustomerGrowthData.Data>()
                    for (row in allList) {

                        var isContain = true
                        var name = row.customer_code + " " + row.customer_name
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
                contactListFiltered = filterResults.values as java.util.ArrayList<ActiveCustomerGrowthData.Data>
                notifyDataSetChanged()
            }
        }
    }


    inner class ViewHolder(val binding: RowNewCustomerBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }


}