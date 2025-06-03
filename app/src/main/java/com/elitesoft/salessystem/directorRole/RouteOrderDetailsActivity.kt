package com.elitesoft.salessystem.directorRole

import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.managmentDashboard.RouteActivity
import com.elitesoft.salessystem.adapter.AdminRouteOrderAdapter
import com.elitesoft.salessystem.adapter.AdminRouteOrderDetailsAdapter
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteOrderBinding
import com.elitesoft.salessystem.databinding.ActivityRouteOrderBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.databinding.RowItemInvoiceBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.RouteOrderData
import com.elitesoft.salessystem.model.RouteOrderDetailsData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.*


open class RouteOrderDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityRouteOrderBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var region_id = ""

    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRouteOrderDetailsAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var orderList: ArrayList<RouteOrderDetailsData.Data> = ArrayList()

    private var mDialog: Dialog? = null
    var mInvoiceNo: String = ""
    var mOrderId: String = ""

    var mOderGross: String = ""
    var mOderVat: String = ""
    var mOrderNet: String = ""
    var mOrderDiscount: String = ""
    var mOrderTotal: String = ""
    var mType: String = ""

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRouteOrderBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        mOrderId = intent.getStringExtra("orderId").toString()
        mInvoiceNo = intent.getStringExtra("orderNo").toString()

        mOderGross = intent.getStringExtra("orderGross").toString()
        mOderVat = intent.getStringExtra("orderVat").toString()
        mOrderDiscount = intent.getStringExtra("orderDiscount").toString()
        mOrderNet = intent.getStringExtra("orderNet").toString()
        mOrderTotal = intent.getStringExtra("orderTotalValue").toString()
        mType = intent.getStringExtra("type").toString()

        setToolbarTitle(mInvoiceNo)

        mPreferenceManager = SharedPreferenceManager(this@RouteOrderDetailsActivity)

        db = DatabaseHandler(this@RouteOrderDetailsActivity)


        if (mType == "invoice") {
            callRouteInvoiceDetailList()
        } else {
            callRouteOrderDetailList()
        }


    }


    private fun shoProgressDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                return
            }
            mDialog = Dialog(this)
            mDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            mDialog!!.setCancelable(false)
            mDialog!!.window!!.setBackgroundDrawableResource(android.R.color.transparent)
            mDialog!!.setContentView(R.layout.custom_only_progress_dialog)
            mDialog!!.window!!.setLayout(
                ActionBar.LayoutParams.MATCH_PARENT,
                ActionBar.LayoutParams.WRAP_CONTENT
            )
            mDialog!!.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun dismisDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                mDialog!!.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    //Order

    private fun callRouteOrderDetailList() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.addProperty("header_id", mOrderId)
        jObj.addProperty("user_id", mSalesmanId)


        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteOrderDetailsList(jObj)
            .enqueue(object :
                Callback<RouteOrderDetailsData> {
                override fun onResponse(
                    call: Call<RouteOrderDetailsData>,
                    response: Response<RouteOrderDetailsData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data



                        orderList.clear()
                        for (day_graph in response) {
                            orderList.add(day_graph)
                        }

                    }
                    dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<RouteOrderDetailsData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    // setUpRecycler()

                }
            })
    }

    //Invoice
    private fun callRouteInvoiceDetailList() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.addProperty("header_id", mOrderId)
       // jObj.addProperty("user_id", mSalesmanId)

        System.out.println("InvoiceList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteInvoiceDetailsList(jObj)
            .enqueue(object :
                Callback<RouteOrderDetailsData> {
                override fun onResponse(
                    call: Call<RouteOrderDetailsData>,
                    response: Response<RouteOrderDetailsData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data

                        orderList.clear()
                        for (day_graph in response) {
                            orderList.add(day_graph)
                        }

                    }
                    dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<RouteOrderDetailsData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    // setUpRecycler()

                }
            })
    }

    private fun setUpRecycler() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(
                this@RouteOrderDetailsActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRouteOrderDetailsAdapter(this@RouteOrderDetailsActivity, orderList)

        binding!!.rvList.adapter = mAdapter



        if(mType=="invoice"){
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, mOrderNet.toDouble())
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, mOrderNet.toDouble())
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, mOderVat.toDouble())
            try {
                binding.txtDiscount.text =
                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        mOrderDiscount.toDouble()
                    )
            }catch (e:Exception){
                binding.txtDiscount.text =
                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                        this,
                       0.00
                    )
            }
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, mOderGross.toDouble())

            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, mOrderTotal.toDouble())
        }else{
            binding.txtBasicAmt!!.text = Utils.getCurrency(this) + " " + mOrderNet
            binding.txtNet.text = Utils.getCurrency(this) + " " + mOrderNet
            binding.txtVat.text = Utils.getCurrency(this) + " " + mOderVat
            binding.txtDiscount.text = Utils.getCurrency(this) + " " + mOrderDiscount
            binding.txtGross.text = Utils.getCurrency(this) + " " + mOderGross
            binding.txtGrandTotal.text = Utils.getCurrency(this) + " " + mOrderTotal
        }


    }


}