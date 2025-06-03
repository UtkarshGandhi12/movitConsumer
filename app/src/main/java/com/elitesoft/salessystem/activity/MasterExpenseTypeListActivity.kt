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
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterExpenseTypeListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.ExpenceTypeData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterExpenseTypeListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterExpenseTypeListBinding

    var mAdapter: MasterExpenseTypeAdapter? = null
    var allItemList: ArrayList<Expense> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""


    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterExpenseTypeListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Expense Type")

        mPreferenceManager = SharedPreferenceManager(this@MasterExpenseTypeListActivity)

        db = DatabaseHandler(this@MasterExpenseTypeListActivity)

        binding.btnSync.setOnClickListener {
            getExpenseTypeList()
        }

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllExpenseType()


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
                this@MasterExpenseTypeListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterExpenseTypeAdapter(this@MasterExpenseTypeListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }

    private fun getExpenseTypeList() {
        shoProgressDialog()

        Log.e("API CALL", "ExpenceType Call")

        var mURL = MyApplication.EXPENSETYPE_LIST

        ApiClient.getClient(this).getExpenseTypeList(mURL)
            .enqueue(object : Callback<ExpenceTypeData> {
                override fun onResponse(
                    call: Call<ExpenceTypeData>,
                    response: Response<ExpenceTypeData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "ExpenceType res")
                        db!!.deleteExpenseType()
                        if (response.body()!!.status == "1") {
                            db!!.insertExpenseType(response.body()!!.data)
                        }
                    }

                    dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<ExpenceTypeData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                }
            })
    }

}