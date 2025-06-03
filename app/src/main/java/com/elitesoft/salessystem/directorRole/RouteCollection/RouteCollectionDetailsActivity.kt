package com.elitesoft.salessystem.directorRole.RouteCollection

import android.app.ActionBar
import android.app.Dialog
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.AdminRouteCollectionDetailsAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCollectionDetailsBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteCollectionDetailsData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class RouteCollectionDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityDistributorRouteCollectionDetailsBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRouteCollectionDetailsAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var orderList: ArrayList<RouteCollectionDetailsData.Data> = ArrayList()

    private var mDialog: Dialog? = null
    var mInvoiceNo: String = ""
    var mOrderId: String = ""


    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDistributorRouteCollectionDetailsBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        mOrderId = intent.getStringExtra("orderId").toString()
        mInvoiceNo = intent.getStringExtra("orderNo").toString()
        setToolbarTitle(mInvoiceNo)

        mPreferenceManager = SharedPreferenceManager(this@RouteCollectionDetailsActivity)


        db = DatabaseHandler(this@RouteCollectionDetailsActivity)

        callRouteCollectionDetails()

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

    private fun callRouteCollectionDetails() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.addProperty("header_id", mOrderId)
        jObj.addProperty("user_id", mSalesmanId)


        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteCollectionDetails(jObj)
            .enqueue(object :
                Callback<RouteCollectionDetailsData> {
                override fun onResponse(
                    call: Call<RouteCollectionDetailsData>,
                    response: Response<RouteCollectionDetailsData>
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

                override fun onFailure(call: Call<RouteCollectionDetailsData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setUpRecycler()

                }
            })
    }

    private fun setUpRecycler() {
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@RouteCollectionDetailsActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRouteCollectionDetailsAdapter(this@RouteCollectionDetailsActivity, orderList)

        binding!!.rvMoving.adapter = mAdapter


    }
}