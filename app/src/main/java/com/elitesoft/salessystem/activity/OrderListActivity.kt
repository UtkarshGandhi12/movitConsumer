package com.elitesoft.salessystem.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityOrderListBinding
import com.elitesoft.salessystem.databinding.RowOrderListItemBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderListActivity : BaseActivity() {

    lateinit var binding: ActivityOrderListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allOrder: ArrayList<Order> = ArrayList()
    private var arrData: ArrayList<Transaction> = ArrayList<Transaction>()
    private var mAdapter: CommonAdapter<Order>? = null
    private var mAdapter1: CommonAdapter<Transaction>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        db = DatabaseHandler(this)
        arrData = db!!.getTransactionsByCustomerNum(customerCode)
        init()
    }

    private fun init() {
        setToolbarTitle("Order")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, AddStockActivity::class.java)
                    .putExtra("Type", "Order")
                    .putExtra("customerCode", customerCode)
            )
        }
        binding.btnSync.setOnClickListener {
            getOrderList()
        }
    }

    private fun getData() {
        allOrder.clear()
        arrData = db!!.getTransactionsByCustomerNum(customerCode)
        allOrder = db!!.getAllCustomerOrderList(mCustomer!!.customerId.toString())
        setAdapter(arrData)

    }

    fun setAdapter(mList: ArrayList<Transaction>?) {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allOrder!!) {

            @SuppressLint("SetTextI18n")
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowOrderListItemBinding) {

                    val mData = allOrder!![position]
                    val item =
                        if (mList != null && mList!!.size > holder.adapterPosition) mList!![holder.adapterPosition] else null

                    (holder.binding as RowOrderListItemBinding).tvODate.visibility = View.VISIBLE
                    (holder.binding as RowOrderListItemBinding).tvDDate.visibility = View.VISIBLE
                    (holder.binding as RowOrderListItemBinding).tvODate.text =
                        "Order Date : " + mData.orderDate
                    (holder.binding as RowOrderListItemBinding).tvDDate.text =
                        "Delivery Date : " + mData.deliveryDate
                    (holder.binding as RowOrderListItemBinding).item = mData
                    holder.binding.executePendingBindings()

                    (holder.binding as RowOrderListItemBinding).tvOrderDate.text =
                        "Order Amount : " + Utils.getCurrencyFormate(
                            this@OrderListActivity!!, mData.total!!.toFloat()
                        )

                    (holder.binding as RowOrderListItemBinding).pandingstatus.text =
                        "Status : " + mData.loadStatus

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(this@OrderListActivity, InvoiceDetailActivity::class.java)
                                .putExtra("orderNo", mData.orderNo)
                                .putExtra("orderID", mData.stockId)
                                .putExtra("Type", "Order")
                        )
                    }

                    if (item != null) {
                        var orderId = item.tr_order_id
                        Log.d("orderId", "onBind: $orderId")
                        if (item.tr_is_posted.equals("Yes")) {
                            (holder.binding as RowOrderListItemBinding).ivInfo.visibility =
                                View.GONE
                        } else if (item.tr_is_posted.equals("Fail")) {
                            (holder.binding as RowOrderListItemBinding).ivInfo.visibility =
                                View.VISIBLE
                        } else if (item.tr_is_posted.equals("No")) {
                            (holder.binding as RowOrderListItemBinding).ivInfo.visibility =
                                View.VISIBLE
                        } else {
                            (holder.binding as RowOrderListItemBinding).ivInfo.visibility =
                                View.VISIBLE
                        }

                        (holder.binding as RowOrderListItemBinding).ivInfo.setOnClickListener {
                            Utils.displayAlert(this@OrderListActivity, "Order Not Placed")
                        }
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_order_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    private fun getOrderList() {

        Log.e("API CALL", "Order Call")
        val mOrder: Order = db!!.getPostInvoiceDetail()

        Utils.showOnlyProgressDialog(this)

        var customerId = mCustomer!!.customerId.toString()
        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesman = mPreferenceManager!!.getUserId()
        Log.e("request", mROuteId + mSalesman)
        var mURL = MyApplication.ROUTE_ORDER_LIST + "/" + customerId
        Log.e("request", mURL)
        ApiClient.getClient(this).getOrderList(mURL)
            .enqueue(object : Callback<OrderDetails> {
                override fun onResponse(
                    call: Call<OrderDetails>,
                    response: Response<OrderDetails>,
                ) {
                    Log.e("response", Gson().toJson(response.body()))
                    if (response.isSuccessful) {

                        Log.d("orderList", "onResponse: ${response.body()}")
                        if (response.body()!!.API_Status == 1) {
                            for (item in response.body()!!.Result) {
                                db!!.updateOrdeStatus(
                                    item.id.toString(), item.status
                                )
                            }
                        }
                    } else {
                        Log.d("orderListElse", "onResponse: ${response.message()}")

                    }

                    Utils.dismissDialog()
                    getData()

                }

                override fun onFailure(call: Call<OrderDetails>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    Utils.dismissDialog()
                }
            })
    }
}