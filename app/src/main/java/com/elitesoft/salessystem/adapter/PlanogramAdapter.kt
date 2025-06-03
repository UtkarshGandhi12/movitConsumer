package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.elitesoft.salessystem.databinding.RowPlanogramBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Planogram
import com.elitesoft.salessystem.utils.Utils


class PlanogramAdapter(
    var context: Context,
    var allList: ArrayList<Planogram>
) : RecyclerView.Adapter<PlanogramAdapter.ViewHolder>() {

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowPlanogramBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
        holder.binding.item = mData

        holder.binding.txtTitle.text = mData.name
        holder.binding.txtBrand.text = "Display: " + mData.toolName
        /* Glide.with(context).load(mData.arrImages!!.get(0))
             .into(holder.binding.profileImage)*/

        val drawable = TextDrawable.Builder()
            .setColor(Utils.getMaterialColor(context,"300"))
            .setShape(TextDrawable.SHAPE_RECT)
            .setText(mData.name!!.get(0).toString(),)
            .build()

        holder.binding.profileImage.setImageDrawable(drawable)
        holder.binding.executePendingBindings()

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, "dialog")
        }

    }


    inner class ViewHolder(val binding: RowPlanogramBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}