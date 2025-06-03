package com.elitesoft.salessystem.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemAdminCustomerBinding
import com.elitesoft.salessystem.databinding.RowItemAdminInvoiceBinding
import com.elitesoft.salessystem.directorRole.CustomerList.CustomerDetailsActivity
import com.elitesoft.salessystem.directorRole.RouteOrderDetailsActivity
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.utils.Utils
import java.util.ArrayList


class AdminRouteCustomerListAdapter(
    var context: Context,
    var allList: ArrayList<AdminCustomerListData.Data>
) : RecyclerView.Adapter<AdminRouteCustomerListAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: MutableList<AdminCustomerListData.Data> = allList

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowItemAdminCustomerBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = contactListFiltered[position]
        holder.binding.item = mData
        holder.binding.tvOrderNumber.text = mData.customer_code
        holder.binding.tvOrderDate.text = mData.customer_type_name
        holder.binding.tvOutletName.text = mData.customer_name
        holder.binding.tvOrderValue.text = mData.status

        holder.binding.tvAction.setOnClickListener {
            context.startActivity(
                Intent(context, CustomerDetailsActivity::class.java)
                    .putExtra("salemen_id", mData.id.toString())
            )

        }


        holder.binding.executePendingBindings()

    }


    inner class ViewHolder(val binding: RowItemAdminCustomerBinding) :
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

                    val filteredList: MutableList<AdminCustomerListData.Data> =
                        java.util.ArrayList<AdminCustomerListData.Data>()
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
                contactListFiltered = filterResults.values as java.util.ArrayList<AdminCustomerListData.Data>
                notifyDataSetChanged()
            }
        }
    }

}