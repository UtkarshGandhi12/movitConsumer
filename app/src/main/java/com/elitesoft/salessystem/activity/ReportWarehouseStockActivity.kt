package com.elitesoft.salessystem.activity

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
import com.elitesoft.salessystem.adapter.ReportWarehouseStockAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityWarehouseStockBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.WarehouseStockData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class ReportWarehouseStockActivity : BaseActivity() {

    lateinit var binding: ActivityWarehouseStockBinding

    var mAdapter: ReportWarehouseStockAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var orderList: ArrayList<WarehouseStockData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWarehouseStockBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Warehouse Stock")

        mPreferenceManager = SharedPreferenceManager(this@ReportWarehouseStockActivity)

        db = DatabaseHandler(this@ReportWarehouseStockActivity)

        getWarehouseStockList()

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


    //Warehouse Stock
    private fun getWarehouseStockList() {
        shoProgressDialog()
        Log.e("API CALL", "Warehouse stock Call")

        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        var mTripId = mPreferenceManager!!.getString(Constants.TRIPID)
        var warehouseId = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.WAREHOUSE_STOCK + warehouseId

        ApiClient.getClient(this).getWarehouseStockList(mURL)
            .enqueue(object : Callback<WarehouseStockData> {
                override fun onResponse(
                    call: Call<WarehouseStockData>,
                    response: Response<WarehouseStockData>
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

                override fun onFailure(call: Call<WarehouseStockData>, error: Throwable) {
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
                this@ReportWarehouseStockActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = ReportWarehouseStockAdapter(this@ReportWarehouseStockActivity, orderList)

        binding!!.rvMoving.adapter = mAdapter

    }
}