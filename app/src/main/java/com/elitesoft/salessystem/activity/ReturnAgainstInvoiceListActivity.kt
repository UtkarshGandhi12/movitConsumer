package com.elitesoft.salessystem.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityReturnListBinding
import com.elitesoft.salessystem.databinding.RowReturnInvoiceListItemBinding
import com.elitesoft.salessystem.databinding.RowReturnListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.utils.Utils

class ReturnAgainstInvoiceListActivity : BaseActivity() {

    lateinit var binding: ActivityReturnListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allReturn: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReturnListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Return Against Invoice List")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)
        baseBinding.btnAdd.visibility = View.GONE

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, AddStockActivity::class.java)
                    .putExtra("Type", "Return")
                    .putExtra("customerCode", customerCode)
            )
        }
    }

    private fun getData() {
        allReturn.clear()
        allReturn = db!!.getAllCustomerReturnInvoiceList(mCustomer!!.customerId.toString())

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allReturn!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowReturnInvoiceListItemBinding) {
                    val mData = allReturn!![position]
                    (holder.binding as RowReturnInvoiceListItemBinding).item = mData
                    (holder.binding as RowReturnInvoiceListItemBinding).tvOrderNo.text =
                        "Invoice No :" + mData.orderNo
                    (holder.binding as RowReturnInvoiceListItemBinding).tvOrderDate.text =
                        "Invoice Date: " + mData.orderDate

                    (holder.binding as RowReturnInvoiceListItemBinding).status.text =
                        "Invoice Amount :" + Utils.getCurrencyFormate2(
                            this@ReturnAgainstInvoiceListActivity,
                            mData.total!!.toDouble()
                        )
                    holder.binding.executePendingBindings()

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(
                                this@ReturnAgainstInvoiceListActivity,
                                ReturnWithInvoiceItemActivity::class.java
                            )
                                .putExtra("orderNo", mData.orderNo)
                                .putExtra("Type", "Return")
                                .putExtra("customerCode", customerCode)
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_return_invoice_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }
}