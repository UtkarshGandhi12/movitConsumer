package com.elitesoft.salessystem.activity

import DiscountData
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
import com.elitesoft.salessystem.adapter.AdminRoutePricingPlanAdapter
import com.elitesoft.salessystem.adapter.MasterRouteDiscountAdapter
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminPricingListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterDiscountBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterDiscountListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterDiscountBinding

    var mAdapter: MasterRouteDiscountAdapter? = null
    var allItemList: ArrayList<Item> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var customerList: ArrayList<AdminPricingPlanData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterDiscountBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Discount List")

        mPreferenceManager = SharedPreferenceManager(this@MasterDiscountListActivity)

        db = DatabaseHandler(this@MasterDiscountListActivity)

        binding.tvInvoiceNumber.text = "Discount"
        binding.tvName.text = "Status"
        binding.tvInvoiceValue.text = "From\nDate"
        binding.tvInvoiceDate.text = "To\nDate"

        binding.btnSync.visibility = View.VISIBLE
        binding.btnSync.setOnClickListener {
            getDiscountList()
        }

          setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllNewDiscount()

        setUpRecycler()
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


    private fun setUpRecycler() {
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@MasterDiscountListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterRouteDiscountAdapter(this@MasterDiscountListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter



    }

    private fun getDiscountList() {
        shoProgressDialog()
        Log.e("API CALL", "Discount Call")

        var mWarehouse_id= mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mCountry_id= mPreferenceManager!!.getUserInfo()!!.data.country_id
        var mURL = MyApplication.DISCOUNT_LIST+mCountry_id

        ApiClient.getClient(this).getDiscountList(mURL).enqueue(object : Callback<DiscountData> {
            override fun onResponse(
                call: Call<DiscountData>,
                response: Response<DiscountData>
            ) {
                if (response.isSuccessful) {
                    Log.e("API CALL", Gson().toJson(response.body()!!.Result))
                    if (response.body()!!.API_Status == 1) {
                        db!!.deleteDiscount()
                        if(mWarehouse_id=="25"){

                        }else {
                            db!!.insertDiscount(response.body()!!.Result)
                        }
                      //  db!!.insertDiscount(response.body()!!.Result)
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
}