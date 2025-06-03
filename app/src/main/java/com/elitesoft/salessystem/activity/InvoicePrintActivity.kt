package com.elitesoft.salessystem.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.PrintInvoiceAdapter

class InvoicePrintActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invoice_print)
        val recyclerView = findViewById<RecyclerView>(R.id.rv_printInvoiceItem)


        val myAdapter = PrintInvoiceAdapter(4)
        recyclerView.adapter = myAdapter
    }
}