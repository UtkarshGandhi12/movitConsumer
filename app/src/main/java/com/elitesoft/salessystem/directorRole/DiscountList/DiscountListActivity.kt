package com.elitesoft.salessystem.directorRole.DiscountList

import DiscountData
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
import com.elitesoft.salessystem.adapter.AdminRouteSalesmanListAdapter
import com.elitesoft.salessystem.adapter.AdminRouteDiscountListAdapter
import com.elitesoft.salessystem.adapter.MasterRouteDiscountAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminPricingListBinding
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCustomerBinding
import com.elitesoft.salessystem.databinding.ActivityMasterDiscountBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminDiscountData
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.AdminVehicleListData
import com.elitesoft.salessystem.model.Item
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


open class DiscountListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterDiscountBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRouteDiscountListAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var customerList: ArrayList<AdminDiscountData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    //
    var mAdapter1: MasterRouteDiscountAdapter? = null
    var allItemList: ArrayList<Item> = ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterDiscountBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Discount")
        //setNavigationView()

      //  showFilterButton()

        binding.layRoute.visibility = View.GONE
      /*  baseBinding.btnFilter.setOnClickListener {
            binding.layRoute.visibility = View.VISIBLE
        }*/
        mPreferenceManager = SharedPreferenceManager(this@DiscountListActivity)

        db = DatabaseHandler(this@DiscountListActivity)

       /* binding.tvInvoiceNumber.text="Discount"
        binding.tvName.text="Discount On"
        binding.tvInvoiceValue.text="From\nDate"
        binding.tvInvoiceDate.text="To\nDate"*/

        binding.tvInvoiceNumber.text = "Discount"
        binding.tvName.text = "Status"
        binding.tvInvoiceValue.text = "From\nDate"
        binding.tvInvoiceDate.text = "To\nDate"

        binding.btnSync.visibility=View.GONE

      //  callRouteCustomerList()
        getDiscountList()

        binding.layFromDate.setOnClickListener {
            showDilveryDialog(binding.textFromDate)
        }

        binding.layToDate.setOnClickListener {
            showDilveryDialog(binding.txtTodate)
        }

        binding.btnConfirm.setOnClickListener {
            binding.layRoute.visibility = View.GONE
            callRouteCustomerList()
        }


    }

    @SuppressLint("SetTextI18n")
    private fun showDilveryDialog(textDate: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textDate.text = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
                fromDates = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
            },
            year,
            month,
            day
        )
        // dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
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

    private fun getRigionList() {
        shoProgressDialog()
        Log.e("API CALL", "Rigion List Call")

        var mURL = MyApplication.GRAPH_RIGION_LIST

        ApiClient.getClient(this).getRigionListData(mURL)
            .enqueue(object : Callback<RigionListData> {
                override fun onResponse(
                    call: Call<RigionListData>,
                    response: Response<RigionListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RigionList res")
                        if (response.body()!!.status == 1) {
                            // db!!.insertRigionList(response.body()!!.data)
                            arrDataRegion.clear()
                            var response = response.body()!!.data
                            for (hour_graph in response) {
                                arrDataRegion.add(hour_graph)
                            }

                        }

                    }

                    getRouteList()

                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    getRouteList()
                }
            })
    }

    private fun getRouteList() {
        db!!.clearRouteGraph()
        Log.e("API CALL", "Route List Call")

        var mURL = MyApplication.GRAPH_ROUTE_LIST

        ApiClient.getClient(this).getRouteListData(mURL)
            .enqueue(object : Callback<RouteListData> {
                override fun onResponse(
                    call: Call<RouteListData>,
                    response: Response<RouteListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RouteList res")
                        if (response.body()!!.status == 1) {
                            db!!.insertRouteList(response.body()!!.data)

                        }

                    }
                    dismisDialog()


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()


                }
            })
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
            .getRouteDiscountList(jObj)
            .enqueue(object :
                Callback<AdminDiscountData> {
                override fun onResponse(
                    call: Call<AdminDiscountData>,
                    response: Response<AdminDiscountData>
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

                override fun onFailure(call: Call<AdminDiscountData>, error: Throwable) {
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
                this@DiscountListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRouteDiscountListAdapter(this@DiscountListActivity, customerList)

        binding!!.rvMoving.adapter = mAdapter


    }



    private fun getDiscountList() {
        shoProgressDialog()
        Log.e("API CALL", "Discount Call")

        var mWarehouse_id= mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mCountry_id= mPreferenceManager!!.getUserInfo()!!.data.country_id
        var mURL = MyApplication.DISCOUNT_LIST+mCountry_id
        System.out.println("check--> "+mURL)

        ApiClient.getClient(this).getDiscountList(mURL).enqueue(object : Callback<DiscountData> {
            override fun onResponse(
                call: Call<DiscountData>,
                response: Response<DiscountData>
            ) {
                if (response.isSuccessful) {
                    Log.e("API CALL", Gson().toJson(response.body()!!.Result))
                    if (response.body()!!.API_Status == 1) {
                        db!!.deleteDiscount()
                        db!!.insertDiscount(response.body()!!.Result)
                    }
                }

                dismisDialog()
                setBrandData()
            }

            override fun onFailure(call: Call<DiscountData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                dismisDialog()
                setBrandData()
            }
        })
    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllNewDiscount()

        setUpRecycler1()
    }
    private fun setUpRecycler1() {
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@DiscountListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter1 =
            MasterRouteDiscountAdapter(this@DiscountListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter1


    }
}