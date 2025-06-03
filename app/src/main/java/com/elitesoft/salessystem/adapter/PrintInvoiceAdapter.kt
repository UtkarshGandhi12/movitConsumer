package com.elitesoft.salessystem.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class PrintInvoiceAdapter(val count: Int):RecyclerView.Adapter<PrintInvoiceAdapter.PrintViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrintViewHolder {
        TODO("Not yet implemented")
    }

    override fun onBindViewHolder(holder: PrintViewHolder, position: Int) {
    }

    override fun getItemCount(): Int {
      return  count
    }

    class PrintViewHolder(itemView: View):RecyclerView.ViewHolder(itemView) {

    }
}