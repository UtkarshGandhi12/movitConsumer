package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowAllBankingListItemBinding
import com.elitesoft.salessystem.databinding.RowAllPaymentListItemBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.BankingReport
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.PaymentCollection
import com.elitesoft.salessystem.utils.Utils


class BankingReportAdapter(
    var context: Context,
    var allCustomerList: ArrayList<BankingReport>,
    var db: DatabaseHandler?,
) : RecyclerView.Adapter<BankingReportAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: ArrayList<BankingReport> = allCustomerList


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowAllBankingListItemBinding.inflate(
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
        holder.binding.item = mData

        holder.binding.tvDepositAmount.text =
            "Deposit Amount: " + Utils.getCurrencyFormate(context, mData.amount_outsatnding!!.toFloat())
        holder.binding.tvDepositCode.text = "Deposit Code: " + mData.deposit_code
        holder.binding.tvDepositStatus.text = "Status:  " + mData.status
        holder.binding.tvDepositDate.text = "Deposit Date: " + mData.deposit_date

        holder.binding.executePendingBindings()


    }


    inner class ViewHolder(val binding: RowAllBankingListItemBinding) :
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

                    val filteredList: MutableList<BankingReport> =
                        java.util.ArrayList<BankingReport>()
                    for (row in allCustomerList) {

                        var isContain = true
                        var name = row.deposit_bank_name + " " + row.deposit_date + " " + row.status
                        for (mSpW in mSplit) {
                            if (!name.contains(mSpW, true)) {
                                isContain = false
                            }
                        }

                        if (isContain) {
                            filteredList.add(row)
                        }
                    }
                    contactListFiltered = filteredList as ArrayList<BankingReport>
                }
                val filterResults = FilterResults()
                filterResults.values = contactListFiltered
                return filterResults
            }

            override fun publishResults(
                charSequence: CharSequence,
                filterResults: FilterResults
            ) {
                contactListFiltered = filterResults.values as java.util.ArrayList<BankingReport>
                notifyDataSetChanged()
            }
        }
    }

}