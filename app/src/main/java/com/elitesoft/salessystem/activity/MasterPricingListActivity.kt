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
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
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


open class MasterPricingListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterPricingListBinding

    var mAdapter: MasterRoutePricingPlanAdapter? = null
    var allItemList: ArrayList<Item> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var customerList: ArrayList<AdminPricingPlanData.Data> = ArrayList()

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

        mPreferenceManager = SharedPreferenceManager(this@MasterPricingListActivity)

        db = DatabaseHandler(this@MasterPricingListActivity)

        binding.btnSync.setOnClickListener {
            getNewPrice()
        }

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllNewPrice()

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
                this@MasterPricingListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterRoutePricingPlanAdapter(this@MasterPricingListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter


    }


    private fun getNewPrice() {

        shoProgressDialog()
        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)

        var mURL = MyApplication.NEW_PRICE+mROuteId
        Log.e("API CALL", mURL)
        ApiClient.getClient(this).getNewPrices(mURL)
            .enqueue(object : Callback<NewPriceModel> {

                override fun onResponse(
                    call: Call<NewPriceModel>,
                    response: Response<NewPriceModel>
                ) {
                    if (response.isSuccessful) {
                        db!!.deletePricingItem()
                        val result = response.body()?.Result
                        if (result != null && result.isNotEmpty()) {
                            val firstResult = result[0]
                            if (firstResult.route_id.contains(mROuteId) &&
                                firstResult.region_id.contains(
                                    mPreferenceManager!!.getString(
                                        Constants.REGIONID
                                    )
                                ) &&
                                firstResult.sub_region_id.contains(
                                    mPreferenceManager!!.getString(
                                        Constants.SUB_REGIONID
                                    )
                                )
                            ) {
                                Log.e("API CALL", Gson().toJson(response.body()))
                                db!!.insertNewPrice(firstResult.material, firstResult)
                            }
                        }
                    }

                    dismisDialog()
                    setBrandData()
                }


                override fun onFailure(call: Call<NewPriceModel>, error: Throwable) {
//                    Toast.makeText(applicationContext, ""+call.toString()+" "+error.toString(), Toast.LENGTH_SHORT).show()
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                    setBrandData()
                }
            })
    }
}