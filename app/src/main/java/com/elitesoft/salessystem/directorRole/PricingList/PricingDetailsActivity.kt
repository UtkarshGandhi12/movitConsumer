package com.elitesoft.salessystem.directorRole.PricingList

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
import com.elitesoft.salessystem.adapter.AdminRoutePricingMaterialPlanAdapter
import com.elitesoft.salessystem.adapter.AdminRouteSalesmanListAdapter
import com.elitesoft.salessystem.adapter.AdminRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminPricingListBinding
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCustomerBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.AdminVehicleListData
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


open class PricingDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityMasterPricingListBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRoutePricingMaterialPlanAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var customerList: ArrayList<AdminPricingPlanData.Data.MaterialDetails> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterPricingListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Pricing Plan")
     //   setNavigationView()

      //  showFilterButton()

        binding.layRoute.visibility = View.GONE
        binding.btnSync.visibility=View.GONE
        binding.searchview.visibility=View.VISIBLE
      /*  baseBinding.btnFilter.setOnClickListener {
            binding.layRoute.visibility = View.VISIBLE
        }*/
        mPreferenceManager = SharedPreferenceManager(this@PricingDetailsActivity)

        db = DatabaseHandler(this@PricingDetailsActivity)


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
        binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mSalesmanId)

        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRoutePriceList(jObj)
            .enqueue(object :
                Callback<AdminPricingPlanData> {
                override fun onResponse(
                    call: Call<AdminPricingPlanData>,
                    response: Response<AdminPricingPlanData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data


                        customerList.clear()


                      //  customerList= response.get(0).material_details as ArrayList<AdminPricingPlanData.Data.MaterialDetails>
                        for (day_graph in response.get(0).material_details) {
                            if(day_graph.new_price=="0"){

                            }else {
                                customerList.add(day_graph)
                            }
                        }

                    }
                    dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<AdminPricingPlanData>, error: Throwable) {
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
                this@PricingDetailsActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRoutePricingMaterialPlanAdapter(this@PricingDetailsActivity, customerList)

        binding!!.rvMoving.adapter = mAdapter


    }
}