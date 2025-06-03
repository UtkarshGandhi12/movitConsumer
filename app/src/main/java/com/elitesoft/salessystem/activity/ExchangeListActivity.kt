package com.elitesoft.salessystem.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.exchange.AddExchangeActivity
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityReturnListBinding
import com.elitesoft.salessystem.databinding.RowExchangeListItemBinding
import com.elitesoft.salessystem.databinding.RowInvoiceListItemBinding
import com.elitesoft.salessystem.databinding.RowReturnListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.utils.Utils

class ExchangeListActivity : BaseActivity() {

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
        setToolbarTitle("Exchange List")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, AddExchangeActivity::class.java)
                    .putExtra("Type", "Return")
                    .putExtra("customerCode", customerCode)
            )
        }
    }

    private fun getData() {
        allReturn.clear()
        allReturn = db!!.getAllCustomerExchangeList(mCustomer!!.customerId.toString())

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allReturn!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowExchangeListItemBinding) {
                    val mData = allReturn!![position]
                    (holder.binding as RowExchangeListItemBinding).item = mData
                    (holder.binding as RowExchangeListItemBinding).tvOrderNo.text =
                        "Exchange No :" +
                                mData.orderNo!!.toString()

                    (holder.binding as RowExchangeListItemBinding).tvOrderDate.text =
                        "Exchange Amount :" + Utils.getCurrencyFormate(
                            this@ExchangeListActivity,
                            mData.total!!.toFloat()
                        )

                    (holder.binding as RowExchangeListItemBinding).status.visibility = View.GONE
                    holder.binding.executePendingBindings()

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(this@ExchangeListActivity, InvoiceDetailActivity::class.java)
                                .putExtra("orderNo", mData.returnNo)
                                .putExtra("Type", "Exchange")
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_exchange_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }
}