package com.elitesoft.salessystem.activity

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
import com.elitesoft.salessystem.adapter.AdminRouteExpensesAdapter
import com.elitesoft.salessystem.adapter.TourExpensesAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteOrderBinding
import com.elitesoft.salessystem.databinding.ActivityTripExpensesBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CategoryData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteExpensesData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.TripExpensesData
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


open class TripExpensesActivity : BaseActivity() {

    lateinit var binding: ActivityTripExpensesBinding

    var mAdapter: TourExpensesAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var orderList: ArrayList<TripExpensesData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTripExpensesBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Trip Expense Overview")

        mPreferenceManager = SharedPreferenceManager(this@TripExpensesActivity)

        db = DatabaseHandler(this@TripExpensesActivity)

        getExpensesList()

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


    //Expenses
    private fun getExpensesList() {
        shoProgressDialog()
        Log.e("API CALL", "Expenses Call")

        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        var mTripId = mPreferenceManager!!.getString(Constants.TRIPID)
        var mURL = MyApplication.TRIP_EXPENSES_OVERVIEW + mSalesmanId + "/" + mTripId

        ApiClient.getClient(this).getTripExpenseList(mURL)
            .enqueue(object : Callback<TripExpensesData> {
                override fun onResponse(
                    call: Call<TripExpensesData>,
                    response: Response<TripExpensesData>
                ) {
                    if (response.isSuccessful) {

                        var response = response.body()!!.data

                        orderList.clear()
                        for (day_graph in response) {
                            orderList.add(day_graph)
                        }
                    }

                    dismisDialog()

                    setUpRecycler()
                }

                override fun onFailure(call: Call<TripExpensesData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()

                    setUpRecycler()


                }
            })
    }
    //


    private fun setUpRecycler() {
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@TripExpensesActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = TourExpensesAdapter(this@TripExpensesActivity, orderList)

        binding!!.rvMoving.adapter = mAdapter


    }
}