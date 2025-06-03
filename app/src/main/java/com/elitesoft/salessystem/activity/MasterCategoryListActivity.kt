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
import com.elitesoft.salessystem.adapter.MasterCategoryAdapter
import com.elitesoft.salessystem.adapter.MasterExpenseTypeAdapter
import com.elitesoft.salessystem.adapter.MasterLanguageAdapter
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterExpenseTypeListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterLanguageBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CategoryData
import com.elitesoft.salessystem.model.ExpenceTypeData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.LanguageData
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterCategoryListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterLanguageBinding

    var mAdapter: MasterCategoryAdapter? = null
    var allItemList: ArrayList<CategoryData.Data> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""


    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterLanguageBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Category")

        mPreferenceManager = SharedPreferenceManager(this@MasterCategoryListActivity)

        db = DatabaseHandler(this@MasterCategoryListActivity)

        binding.btnSync.setOnClickListener {
            getCategoryList()
        }
        binding.tvName.text="Category\nName"

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getCategoryDataList()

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
                this@MasterCategoryListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterCategoryAdapter(this@MasterCategoryListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }

    private fun getCategoryList() {

        shoProgressDialog()

        Log.e("API CALL", "Category Call")

        var mCustomerType = mPreferenceManager!!.getUserInfo()!!.data.customer_type.toString()
        var mURL = MyApplication.CATEGORY_LIST + "/" + mCustomerType

        ApiClient.getClient(this).getCategoryList(mURL)
            .enqueue(object : Callback<CategoryData> {
                override fun onResponse(
                    call: Call<CategoryData>,
                    response: Response<CategoryData>
                ) {
                    if (response.isSuccessful) {
                        db!!.deleteCategory()
                        if (response.body()!!.status == "1") {
                            db!!.insertCategoryData(response.body()!!.data)
                        }
                    }

                    dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<CategoryData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                }
            })
    }

}