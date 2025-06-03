package com.elitesoft.salessystem.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.EDSCustomer.EDSCustomerFragment
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.RowCustomerListBinding
import com.elitesoft.salessystem.databinding.RowOrderListItemBinding
import com.elitesoft.salessystem.fragment.CustomerFragment
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.interfaces.OnMapItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.utils.Utils


class EdsCustomerAdapter(
    var context: EDSCustomerFragment,
    var allCustomerList: ArrayList<CustomerData.Data>,
    var mList: ArrayList<Transaction>?
) : RecyclerView.Adapter<EdsCustomerAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: MutableList<CustomerData.Data> = allCustomerList
    private var arrData: ArrayList<Transaction>? = mList
    val onItemClickListener = context as OnItemClickListener
    val onItemMapClickListener = context as OnMapItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowCustomerListBinding.inflate(
            LayoutInflater.from(context.requireContext()),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return (contactListFiltered).size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mItem = contactListFiltered[position]
        holder.binding.item = mItem
        holder.binding.executePendingBindings()


//        if (mItem.customerType == "3") {
//            holder.binding.tvType.text = "Customer Type: Cash"
//        } else {
//            holder.binding.tvType.text = "Customer Type: Credit"
//        }

//        holder.binding.tvLimit.text = "Credit Limit: " + mItem.credit_limit
//        holder.binding.tvPending.text = "Pending: " + mItem.amount_outstanding
//        if (  mItem!!.latitude != null && mItem!!.latitude.isNotEmpty() ){
//            holder.binding.btnMap.visibility = View.VISIBLE
//        }else{
//            holder.binding.btnMap.visibility = View.GONE
//        }

        if(mItem.customerType=="3"){
            holder.binding.tvpaymentType.text = "Cash"
        }else{
            holder.binding.tvpaymentType.text = "Credit"
        }

        holder.binding.btnMap.setOnClickListener {
            onItemMapClickListener.onMapItemsClick(
                contactListFiltered[holder.adapterPosition].customerId,
                "dialog"
            )
        }
        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(
                contactListFiltered[holder.adapterPosition].customerId,
                "dialog"
            )
        }


        holder.binding.executePendingBindings()

    }

    inner class ViewHolder(val binding: RowCustomerListBinding) :
        RecyclerView.ViewHolder(binding.root) {

    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                if (charString.isEmpty()) {
                    contactListFiltered = allCustomerList
                } else {

                    var mSplit = charString.split(" ")

                    val filteredList: MutableList<CustomerData.Data> =
                        java.util.ArrayList<CustomerData.Data>()
                    for (row in allCustomerList) {

                        var isContain = true
                        var name = row.customerCode + " " + row.customerName + " " + row.trading_name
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
                contactListFiltered = filterResults.values as java.util.ArrayList<CustomerData.Data>
                notifyDataSetChanged()
            }
        }
    }
}