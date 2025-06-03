package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.databinding.RowCustomerOperationBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener



class CustomerOperationAdapter(
    var context: Context,
    var allList: ArrayList<String>
) : RecyclerView.Adapter<CustomerOperationAdapter.ViewHolder>() {

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        R.layout.row_customer_operation
        val binding = RowCustomerOperationBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]

        if (mData == "Shelf Display") {
            holder.binding.ivImage.setImageResource(R.drawable.officer)
        } else if (mData == "Sotck In Store") {
            holder.binding.ivImage.setImageResource(R.drawable.stock_request)
        } else if (mData == "Complain Feedback") {
            holder.binding.ivImage.setImageResource(R.drawable.good_feedback)
        } else if (mData == "Planogram") {
            holder.binding.ivImage.setImageResource(R.drawable.cupboard)
        } else if (mData == "Campaign Picture") {
            holder.binding.ivImage.setImageResource(R.drawable.camera)
        } else if (mData == "Consumer Survey") {
            holder.binding.ivImage.setImageResource(R.drawable.checklist_flo)
        } else if (mData == "Asset Tracking") {
            holder.binding.ivImage.setImageResource(R.drawable.gps)
        }
        holder.binding.nameTv.text = mData.toString()


        holder.binding.executePendingBindings()

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, "dialog")
        }

    }


    inner class ViewHolder(val binding: RowCustomerOperationBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}