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
import com.elitesoft.salessystem.adapter.MasterSubCategoryAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterExpenseTypeListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterLanguageBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterSubCategoryBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CategoryData
import com.elitesoft.salessystem.model.ExpenceTypeData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.LanguageData
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.model.SubCategoryData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterSubCategoryListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterSubCategoryBinding

    var mAdapter: MasterSubCategoryAdapter? = null
    var allItemList: ArrayList<SubCategoryData.Data> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""


    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterSubCategoryBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Sub Category")

        mPreferenceManager = SharedPreferenceManager(this@MasterSubCategoryListActivity)

        db = DatabaseHandler(this@MasterSubCategoryListActivity)

        binding.btnSync.setOnClickListener {
            getSubCategoryList()
        }
        binding.tvName.text="Sub Category\nName"

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllSubCategoryDataList()
        System.out.println("pp-->"+allItemList.size)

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
                this@MasterSubCategoryListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterSubCategoryAdapter(this@MasterSubCategoryListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }

    private fun getSubCategoryList() {
        shoProgressDialog()
        Log.e("API CALL", "Sub Category Call")

        var mURL = MyApplication.SUB_CATEGORY_LIST

        ApiClient.getClient(this).getSubCategoryList(mURL)
            .enqueue(object : Callback<SubCategoryData> {
                override fun onResponse(
                    call: Call<SubCategoryData>,
                    response: Response<SubCategoryData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.deleteSubCategory()
                            db!!.insertSubCategoryData(response.body()!!.data)
                        }
                    }

                    dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<SubCategoryData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")

                    dismisDialog()
                }
            })
    }



}