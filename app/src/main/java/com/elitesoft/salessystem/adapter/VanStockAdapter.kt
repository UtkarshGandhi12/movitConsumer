package com.elitesoft.salessystem.adapter

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemVanstockBinding
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.utils.Utils


class VanStockAdapter(
    var context: Context,
    var allItemList: ArrayList<Item>
) : RecyclerView.Adapter<VanStockAdapter.ViewHolder>(), Filterable {

    private var contactListFiltered: MutableList<Item> = allItemList

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowItemVanstockBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mItem = contactListFiltered[position]
        holder.binding.item = mItem

        if (mItem.itemName != null) {
            holder.binding.tvText.setText(mItem.itemName.toString()[0].toString().toUpperCase())
            (holder.binding.imgCircle.background as GradientDrawable).setColor(
                Utils.getMaterialColor(
                    context,
                    "300"
                )
            )
        }

        var qty = Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()

        var displayQty = qty.toInt()
        var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()
        var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()



         holder.binding.tvDisplayUOM.text =
             mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain



       /* if (mItem.itemUOMId.toString() == mItem.itemDisplayUnitId.toString()) {
            holder.binding.tvDisplayUOM.text =
                mItem.itemDisplayUnitName.toString() + " : " + mItem.itemQty!!
        } else {
            var qty = Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()

            var displayQty = qty.toInt()
            var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()
            if (totalBaseQty == mItem.itemQty!!.toDouble()) {
                *//* holder.binding.tvDisplayUOM.text =
                     mItem.itemDisplayUnitName.toString() + " : " + displayQty*//*
                holder.binding.tvDisplayUOM.text =
                    mItem.itemUOMName.toString() + " : " + totalBaseQty
            } else {
                var remain = mItem.itemQty!!.toDouble() - totalBaseQty

                var totalqty = totalBaseQty + remain

                holder.binding.tvDisplayUOM.text =
                    mItem.itemUOMName + " : " + totalqty


                *//* holder.binding.tvDisplayUOM.text =
                     mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain*//*
            }
        }*/

        holder.binding.executePendingBindings()

    }

    inner class ViewHolder(val binding: RowItemVanstockBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                val charString = charSequence.toString()
                if (charString.isEmpty()) {
                    contactListFiltered = allItemList
                } else {

                    var mSplit = charString.split(" ")

                    val filteredList: MutableList<Item> =
                        java.util.ArrayList<Item>()
                    for (row in allItemList) {

                        var isContain = true
                        var name = row.itemCode + " " + row.itemName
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
                contactListFiltered = filterResults.values as java.util.ArrayList<Item>
                notifyDataSetChanged()
            }
        }
    }
}