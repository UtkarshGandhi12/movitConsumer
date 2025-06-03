package com.elitesoft.salessystem.directorRole.CustomerList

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
import com.elitesoft.salessystem.adapter.AdminRouteCustomerListAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCustomerBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.restAPI.ApiClient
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


open class CustomerListActivity : BaseActivity() {

    lateinit var binding: ActivityDistributorRouteCustomerBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRouteCustomerListAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var customerList: ArrayList<AdminCustomerListData.Data> = ArrayList()

    var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDistributorRouteCustomerBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Customer List")
        mPreferenceManager = SharedPreferenceManager(this@CustomerListActivity)

        db = DatabaseHandler(this@CustomerListActivity)

        callRouteCustomerList()
        binding.etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
                mAdapter!!.filter!!.filter(s)
            }
        })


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
    //

    private fun callRouteCustomerList() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mSalesmanId)

        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteCustomerList(jObj)
            .enqueue(object :
                Callback<AdminCustomerListData> {
                override fun onResponse(
                    call: Call<AdminCustomerListData>,
                    response: Response<AdminCustomerListData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data

                        customerList.clear()
                        for (day_graph in response) {
                            customerList.add(day_graph)
                        }

                    }
                    dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<AdminCustomerListData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setUpRecycler()

                }
            })
    }


    private fun setUpRecycler() {
        /*  binding!!.rvMoving.isNestedScrollingEnabled = false
          binding!!.rvMoving.suppressLayout(true)*/
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@CustomerListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRouteCustomerListAdapter(this@CustomerListActivity, customerList)

        binding!!.rvMoving.adapter = mAdapter


    }
}