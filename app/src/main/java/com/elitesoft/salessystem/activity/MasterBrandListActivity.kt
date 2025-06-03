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
import com.elitesoft.salessystem.adapter.MasterBrandAdapter

import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterBrandListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler

import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.BrandData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterBrandListActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityMasterBrandListBinding

    var mAdapter: MasterBrandAdapter? = null
    var allItemList: ArrayList<Brand> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""


    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterBrandListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Brand List")

        mPreferenceManager = SharedPreferenceManager(this@MasterBrandListActivity)

        db = DatabaseHandler(this@MasterBrandListActivity)

        binding.btnSync.setOnClickListener {
            getBrandList()
        }

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllBrand()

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
                this@MasterBrandListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterBrandAdapter(this@MasterBrandListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter


    }



    private fun getBrandList() {

        shoProgressDialog()

        var mURL = MyApplication.BRAND_LIST

        ApiClient.getClient(this).getBrandList(mURL).enqueue(object : Callback<BrandData> {
            override fun onResponse(
                call: Call<BrandData>,
                response: Response<BrandData>
            ) {
                if (response.isSuccessful) {

                    if (response.body()!!.status == 1) {
                        db!!.deleteBrandItem()
                        db!!.insertBrand(response.body()!!.data)
                    }
                }

                dismisDialog()
                setBrandData()
            }

            override fun onFailure(call: Call<BrandData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                dismisDialog()
                setBrandData()
            }
        })
    }

    override fun onItemsClick(position: Int, tag: String) {

    }

}