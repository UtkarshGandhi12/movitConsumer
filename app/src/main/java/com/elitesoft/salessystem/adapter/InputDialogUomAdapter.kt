package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.databinding.RowUomDialogItemBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.utils.Utils


class InputDialogUomAdapter(
    var context: Context,
    var qtyList: MutableList<UomData>?,
    var mType: String
) : RecyclerView.Adapter<InputDialogUomAdapter.ViewHolder>() {

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowUomDialogItemBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return qtyList!!.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mQtyData = qtyList!![position]
        holder.binding.item = mQtyData

        holder.binding.tvPrice.text =
            Utils.getCurrencyFormate2(context, mQtyData.uomPrice.toDouble())
        holder.binding.executePendingBindings()

        holder.binding.btnRemove.setOnClickListener {
            onItemClickListener.onItemsClick(position, "remove")
        }

        holder.binding.btnEdit.visibility = View.VISIBLE


        holder.binding.btnEdit.setOnClickListener {
            onItemClickListener.onItemsClick(position, "edit")
        }
    }


    inner class ViewHolder(val binding: RowUomDialogItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}