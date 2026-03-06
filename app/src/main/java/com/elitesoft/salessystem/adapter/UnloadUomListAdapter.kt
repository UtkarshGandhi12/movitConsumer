package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowUomListItemBinding
import com.elitesoft.salessystem.databinding.RowUomUnloadListItemBinding
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.utils.Utils

class UnloadUomListAdapter(
    var context: Context,
    var viewType: Int,
    var qtyList: MutableList<Any>,
    var tag_label: String
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_ONE = 1
    }

    inner class View1ViewHolder(val binding: RowUomUnloadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return View1ViewHolder(
            RowUomUnloadListItemBinding.inflate(LayoutInflater.from(context), parent, false)
        )

    }

    override fun getItemCount(): Int {
        return qtyList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (viewType == VIEW_TYPE_ONE) {
            val list: List<UomData> =
                qtyList.filterIsInstance<UomData>()
            val mListData = list[position]
            (holder as View1ViewHolder).binding.item = mListData
            System.out.println("ada-->"+ mListData.uomUPC)
            /*mListData.uomId="3"
            mListData.uomType="Pcs"*/

            (holder as View1ViewHolder).binding.tvUomPrice.text =
                "Price: " + Utils.getCurrency(context!!) + " " + Utils.getCurrencyFormate(
                    context!!,
                    mListData.grossPrice.toFloat()
                )

            if(tag_label=="SampleSale"){
                holder.binding.tvUomPrice.visibility=View.GONE
            }
            holder.binding.executePendingBindings()

        }
    }

    override fun getItemViewType(position: Int): Int {
        return viewType
    }
}

