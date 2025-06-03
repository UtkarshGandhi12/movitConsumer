package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.activity.DailyReportActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.RowCustomerListBinding
import com.elitesoft.salessystem.databinding.RowDailyActivityBinding
import com.elitesoft.salessystem.fragment.CustomerFragment
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.interfaces.OnMapItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.Transaction
import com.github.mikephil.charting.utils.Utils


class DailyActivityAdapter(
    var context: Context,
    var allCustomerList: ArrayList<Item>,
    var isVanstock: Boolean
) : RecyclerView.Adapter<DailyActivityAdapter.ViewHolder>() {

    private var contactListFiltered: MutableList<Item> = allCustomerList

    val onItemClickListener = context as OnItemClickListener


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = RowDailyActivityBinding.inflate(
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

        val mItem = contactListFiltered[position]
        holder.binding.item = mItem
        (holder.binding).itemName.setText(mItem.itemName)


        if (isVanstock){
            (holder.binding).loadTv.setText("0/"+mItem.itemTotalQty)
            (holder.binding).soldTv.setText("0/"+mItem.itemQty)
            (holder.binding).unloadTv.setText("0/"+mItem.itemTotalQty)
            (holder.binding).badTv.visibility = View.GONE
            (holder.binding).amountTv.visibility   = View.GONE
        }else{
            (holder.binding).loadTv.setText(mItem.itemTotalQty+"/0")
            (holder.binding).soldTv.setText(mItem.itemQty+"/0")
            var unload= mItem.itemTotalQty!!.toInt() - mItem.itemQty!!.toInt()
            (holder.binding).unloadTv.setText(unload.toString()+"/0")
            (holder.binding).badTv.setText("0"+"/0")
            var price = mItem.itemPrice!!.toFloat() * mItem.itemQty!!.toInt()
            (holder.binding).amountTv.setText( com.elitesoft.salessystem.utils.Utils.getCurrencyFormate(context,price.toFloat()))
        }




        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(
                position,
                "dialog"
            )
        }


        holder.binding.executePendingBindings()

    }

    inner class ViewHolder(val binding: RowDailyActivityBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}