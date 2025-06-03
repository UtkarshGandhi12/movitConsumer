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
import com.elitesoft.salessystem.adapter.MasterRouteDiscountDetailsAdapter
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminPricingListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterDiscountBinding
import com.elitesoft.salessystem.databinding.ActivityMasterDiscountDetailBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.Discount
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterDiscountDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityMasterDiscountDetailBinding

    var mAdapter: MasterRouteDiscountDetailsAdapter? = null
    var allItemList: ArrayList<Discount> = ArrayList()
    var mdiscount_id: String = ""

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterDiscountDetailBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        mPreferenceManager = SharedPreferenceManager(this@MasterDiscountDetailsActivity)

        db = DatabaseHandler(this@MasterDiscountDetailsActivity)
        mdiscount_id = intent.getStringExtra("discount_id").toString()
        var name = intent.getStringExtra("name").toString()

        setToolbarTitle(name)

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllNewDiscountDetails(mdiscount_id)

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
                this@MasterDiscountDetailsActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter =
            MasterRouteDiscountDetailsAdapter(this@MasterDiscountDetailsActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter


    }


}