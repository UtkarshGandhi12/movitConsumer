package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.utils.Utils

class ItemPdfRecyclerAdapter(val subjectMarksList: ArrayList<Item>, var context: Context) :
    RecyclerView.Adapter<ItemPdfRecyclerAdapter.MarksViewHolder>() {

    class MarksViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvUOM: TextView = view.findViewById(R.id.tvUOM)
        val tvQty: TextView = view.findViewById(R.id.tvQty)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvTotal: TextView = view.findViewById(R.id.tvTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarksViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_item_invoice_pdf, parent, false)
        return MarksViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarksViewHolder, position: Int) {
        holder.tvName.text = subjectMarksList[position].itemName
        holder.tvUOM.text = subjectMarksList[position].itemUOMName
        holder.tvQty.text =
            subjectMarksList[position].itemQty.toString() + "\n" + subjectMarksList[position].itemUOMName

        var price=Utils.getCurrencyFormate(
            context,
            subjectMarksList[position].itemPrice!!.toFloat()
        ).split('.')
        holder.tvPrice.text = Utils.getCurrency(context) + " " + price[0]
        var totalAmt=Utils.getCurrencyFormate(
            context, subjectMarksList[position].total!!.toFloat()
        ).split('.')

        holder.tvTotal.text = Utils.getCurrency(context) + " " + totalAmt[0]

    }

    override fun getItemCount(): Int {
        return subjectMarksList.size

    }
}