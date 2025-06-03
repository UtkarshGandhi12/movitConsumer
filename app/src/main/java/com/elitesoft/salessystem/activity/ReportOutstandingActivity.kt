package com.elitesoft.salessystem.activity

import android.app.ActionBar
import android.app.Dialog
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.PaymentCollectiionAdapter
import com.elitesoft.salessystem.adapter.ReportWarehouseStockAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDeliveryListBinding
import com.elitesoft.salessystem.databinding.ActivityPaymentDetailBinding
import com.elitesoft.salessystem.databinding.ActivityWarehouseStockBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.OutstandingData
import com.elitesoft.salessystem.model.PaymentCollection
import com.elitesoft.salessystem.model.PaymentCollectionData
import com.elitesoft.salessystem.model.WarehouseStockData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class ReportOutstandingActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityDeliveryListBinding

    var allDelivery: ArrayList<PaymentCollection> = ArrayList()
    private var mAdapter: PaymentCollectiionAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var orderList: ArrayList<WarehouseStockData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeliveryListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Outstanding Report")

        mPreferenceManager = SharedPreferenceManager(this@ReportOutstandingActivity)

        db = DatabaseHandler(this@ReportOutstandingActivity)

        binding.btnRefresh.visibility=View.GONE

        getPaymentCollection()

    }

    private fun getPaymentCollection() {
        showOnlyProgressDialog()

        Log.e("API CALL", "PaymentCollection Call")

        var mURL = MyApplication.PAYMENT_COLLECTION + userInfo!!.data.route_id

        ApiClient.getClient(this).getPaymentCollection(mURL)
            .enqueue(object : Callback<PaymentCollectionData> {
                override fun onResponse(
                    call: Call<PaymentCollectionData>,
                    response: Response<PaymentCollectionData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("PayColl CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.clearPaymentList()
                            db!!.insertPaymentCollection(response.body()!!.data)

                        }

                    }
                    dismissDialog()
                    getData()
                }

                override fun onFailure(call: Call<PaymentCollectionData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismissDialog()
                }
            })
    }

    private fun getData() {
        allDelivery.clear()
        allDelivery = db!!.getAllPaymentCollection()

        setAdapter()
    }
    //
    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)
        mAdapter = PaymentCollectiionAdapter(this, allDelivery, db)

        binding.rvList.adapter = mAdapter
    }

    override fun onItemsClick(position: Int, tag: String) {
      //  TODO("Not yet implemented")
    }
}
