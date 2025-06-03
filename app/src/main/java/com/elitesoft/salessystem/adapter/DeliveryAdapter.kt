package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowAllDeliveryListItemBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.utils.Utils


class DeliveryAdapter(
    var context: Context,
    var allCustomerList: ArrayList<Order>,
    var db: DatabaseHandler?,
) : RecyclerView.Adapter<DeliveryAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: ArrayList<Order> = allCustomerList

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowAllDeliveryListItemBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = contactListFiltered[position]
        holder.binding.items = mData

        if (mData.status == "1") {
            (holder.binding as RowAllDeliveryListItemBinding).imgVerified.visibility =
                View.VISIBLE
            (holder.binding as RowAllDeliveryListItemBinding).tvdeliveryStatus.text =
                " :" + "Delivered"

        } else {
            (holder.binding as RowAllDeliveryListItemBinding).imgVerified.visibility =
                View.GONE
            (holder.binding as RowAllDeliveryListItemBinding).tvdeliveryStatus.text =
                " : Pending"
        }
        //var customer = db!!.getCustomerDetailByiD(mData.customerId.toString())
        holder.binding.tvdeliveryAmount.text =
            ": " + Utils.getCurrencyFormate(context, mData.total!!.toFloat())
        holder.binding.tvCustomerName.text = ": " + mData.customerName
        holder.binding.tvCustomerCode.text = ":  " + mData.custCode
        holder.binding.tvTradingcenter.text = ": " + mData.tradingName

        holder.binding.executePendingBindings()

        holder.binding.root.setOnClickListener {
            onItemClickListener.onItemsClick(position, contactListFiltered[position].orderNo!!)
        }
    }


    inner class ViewHolder(val binding: RowAllDeliveryListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                if (charString.isEmpty()) {
                    contactListFiltered = allCustomerList
                } else {
                    val filteredList: ArrayList<Order> =
                        ArrayList<Order>()
                    for (row in allCustomerList) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        if (row.orderNo!!.toLowerCase()
                                .contains(charString.toLowerCase()) || row.routeCode!!.toLowerCase()
                                .contains(charString.toLowerCase()) || row.routeName!!.toLowerCase()
                                .contains(charString.toLowerCase()) || row.customerName!!.toLowerCase()
                                .contains(charString.toLowerCase()) || row.tradingName!!.toLowerCase()
                                .contains(charString.toLowerCase())
                        ) {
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
                contactListFiltered = filterResults.values as ArrayList<Order>
                notifyDataSetChanged()
            }
        }
    }


}