package com.elitesoft.salessystem.adapter

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowItemOrderBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.utils.Utils


class ReturnInvoiceRequestAdapter(
    var context: Context,
    var allItemList: ArrayList<ItemData.Data>,
    var labelStock: String
) : RecyclerView.Adapter<ReturnInvoiceRequestAdapter.ViewHolder>(), Filterable {

    val onItemClickListener = context as OnItemClickListener
    var db: DatabaseHandler? = null

    private var contactListFiltered: MutableList<ItemData.Data> = allItemList
    var tag_label = labelStock

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowItemOrderBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return contactListFiltered.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        db = DatabaseHandler(context)

        val mItem = contactListFiltered[holder.adapterPosition]
        holder.binding.item = mItem


        var mLowerUOM = db!!.getItemLowerReturnUOM(mItem!!.itemCode.toString())
        var mAvailableQty = db!!.getItemReturnInvoiceQty(mItem!!.itemCode.toString(), tag_label)

        holder.binding.tvStockAvail.text =
            "Available Qty : $mAvailableQty " + db!!.getItemReturnInvoiceUomName(
                mItem!!.itemCode.toString(),
                tag_label
            )



        if (contactListFiltered[holder.adapterPosition].itemName != null) {
            holder.binding.tvText.text =
                contactListFiltered[holder.adapterPosition].itemName.toString()[0].toString()
                    .toUpperCase()
            (holder.binding.imgCircle.background as GradientDrawable).setColor(
                Utils.getMaterialColor(
                    context,
                    "300"
                )
            )
        }


//        try {
//
//            Log.e("price",contactListFiltered[holder.adapterPosition].itemUOM[position].price)
//
//            if (contactListFiltered[holder.adapterPosition].itemUOM[position].price == "0"){
//
//                holder.binding.itemList.visibility=View.GONE
//            }else{
//                holder.binding.itemList.visibility=View.VISIBLE
//
//            }
//
//        }catch (e:Exception){
////  Log.e("error",e.toString())
//
//        }


        holder.itemView.setOnClickListener {

            onItemClickListener.onItemsClick(
                contactListFiltered[holder.adapterPosition].itemId,
                "dialog"


            )


        }

        if (contactListFiltered[holder.adapterPosition].itemSelectUOM != null && contactListFiltered[holder.adapterPosition].itemSelectUOM.isNotEmpty()) {
            holder.binding.rvUomList.visibility = View.VISIBLE
            holder.binding.rvUomList.layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            holder.binding.rvUomList.adapter = UomListAdapter(
                context,
                UomListAdapter.VIEW_TYPE_ONE,
                contactListFiltered[holder.adapterPosition].itemSelectUOM!! as MutableList<Any>,
                tag_label
            )
        } else {
            holder.binding.rvUomList.visibility = View.GONE

        }

        holder.binding.executePendingBindings()

    }

    inner class ViewHolder(val binding: RowItemOrderBinding) :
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

                    val filteredList: MutableList<ItemData.Data> =
                        java.util.ArrayList<ItemData.Data>()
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
                contactListFiltered = filterResults.values as java.util.ArrayList<ItemData.Data>
                notifyDataSetChanged()
            }
        }
    }
}