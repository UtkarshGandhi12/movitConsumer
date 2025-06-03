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


open class MasterLanguageListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterLanguageBinding

    var mAdapter: MasterLanguageAdapter? = null
    var allItemList: ArrayList<LanguageData.Data> = ArrayList()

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
        setToolbarTitle("Language")

        mPreferenceManager = SharedPreferenceManager(this@MasterLanguageListActivity)

        db = DatabaseHandler(this@MasterLanguageListActivity)

        binding.btnSync.setOnClickListener {
            getLanguageList()
        }

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getLanguageList()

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
                this@MasterLanguageListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterLanguageAdapter(this@MasterLanguageListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }


    private fun getLanguageList() {
        shoProgressDialog()

        Log.e("API CALL", "Language Call")
        var mCountryId = mPreferenceManager!!.getUserInfo()!!.data.country_id

        var mURL = MyApplication.LANGUAGE_LIST + "/" + mCountryId

        ApiClient.getClient(this).getLanguageList(mURL)
            .enqueue(object : Callback<LanguageData> {
                override fun onResponse(
                    call: Call<LanguageData>,
                    response: Response<LanguageData>
                ) {
                    if (response.isSuccessful) {
                        db!!.deleteLanguage()
                        if (response.body()!!.status == "1") {
                            db!!.insertLanguageData(response.body()!!.data)
                        }
                    }

                    dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<LanguageData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                }
            })
    }

}