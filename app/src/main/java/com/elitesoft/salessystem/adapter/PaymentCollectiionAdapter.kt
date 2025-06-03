package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowAllDeliveryListItemBinding
import com.elitesoft.salessystem.databinding.RowAllPaymentListItemBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.PaymentCollection
import com.elitesoft.salessystem.utils.Utils


class PaymentCollectiionAdapter(
    var context: Context,
    var allCustomerList: ArrayList<PaymentCollection>,
    var db: DatabaseHandler?,
) : RecyclerView.Adapter<PaymentCollectiionAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: ArrayList<PaymentCollection> = allCustomerList

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowAllPaymentListItemBinding.inflate(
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

        //var customer = db!!.getCustomerDetailByiD(mData.customerId.toString())
        holder.binding.tvdeliveryAmount.text =
            ": " + Utils.getCurrencyFormate(context, mData.amount_outsatnding!!.toFloat())
        holder.binding.tvCustomerName.text = ": " + mData.customer_name
        holder.binding.tvCustomerCode.text = ":  " + mData.customer_code
        holder.binding.tvTradingcenter.text = ": " + mData.trading_center_code+" - "+mData.trading_name

        holder.binding.executePendingBindings()

        holder.binding.root.setOnClickListener {
            onItemClickListener.onItemsClick(position, contactListFiltered[position].customer_code!!)
        }
    }


    inner class ViewHolder(val binding: RowAllPaymentListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                if (charString.isEmpty()) {
                    contactListFiltered = allCustomerList
                } else {
                    val filteredList: ArrayList<PaymentCollection> =
                        ArrayList<PaymentCollection>()
                    for (row in allCustomerList) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        if (row.customer_code!!.toLowerCase()
                                .contains(charString.toLowerCase()) || row.customer_name!!.toLowerCase()
                                .contains(charString.toLowerCase()) || row.trading_name!!.toLowerCase()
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
                contactListFiltered = filterResults.values as ArrayList<PaymentCollection>
                notifyDataSetChanged()
            }
        }
    }

}