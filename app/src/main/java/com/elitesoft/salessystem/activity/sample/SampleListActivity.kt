package com.elitesoft.salessystem.activity.sample

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.InvoiceDetailActivity
import com.elitesoft.salessystem.activity.SalesActivity
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityInvoiceListBinding
import com.elitesoft.salessystem.databinding.RowInvoiceListItemBinding
import com.elitesoft.salessystem.databinding.RowOrderListItemBinding
import com.elitesoft.salessystem.databinding.RowStockListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SampleListActivity : BaseActivity() {

    lateinit var binding: ActivityInvoiceListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allInvoice: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()

    }

    private fun init() {
        setToolbarTitle("Sample List")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, SampleSaleActivity::class.java)
                    .putExtra("customerCode", customerCode)
            )
        }
    }

    private fun getData() {
        allInvoice.clear()
        allInvoice = db!!.getAllCustomerSampleList(mCustomer!!.customerId.toString())

        setAdapter()
    }


    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allInvoice!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowInvoiceListItemBinding) {
                    val mData = allInvoice!![position]
                    (holder.binding as RowInvoiceListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowInvoiceListItemBinding).tvOrderDate.visibility=View.GONE
                    (holder.binding as RowInvoiceListItemBinding).tvInvoiceDate.text =
                        "Invoice Date : " + mData.orderDate

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(this@SampleListActivity, SampleDetailActivity::class.java)
                                .putExtra("orderNo", mData.orderNo)
                                .putExtra("Type", "Invoice")
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_invoice_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }
}