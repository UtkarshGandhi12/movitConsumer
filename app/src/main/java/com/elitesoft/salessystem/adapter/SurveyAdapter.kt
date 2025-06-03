package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.elitesoft.salessystem.databinding.RowSurveyItemBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Survey
import com.elitesoft.salessystem.utils.Utils



class SurveyAdapter(
    var context: Context,
    var allList: ArrayList<Survey>
) : RecyclerView.Adapter<SurveyAdapter.ViewHolder>() {

    val onItemClickListener = context as OnItemClickListener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowSurveyItemBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val mData = allList[position]
//        holder.binding.item = mData
        val drawable = TextDrawable.Builder()
            .setColor(Utils.getMaterialColor(context,"300"))
            .setShape(TextDrawable.SHAPE_RECT)
            .setText("S")
            .build()

        holder.binding.imgCircle.setImageDrawable(drawable)
        holder.binding.executePendingBindings()

        holder.itemView.setOnClickListener {
            onItemClickListener.onItemsClick(position, "dialog")
        }

    }

    inner class ViewHolder(val binding: RowSurveyItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

}