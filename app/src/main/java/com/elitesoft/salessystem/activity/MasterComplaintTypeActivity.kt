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
import com.elitesoft.salessystem.adapter.MasterComplaintTypeAdapter
import com.elitesoft.salessystem.adapter.MasterExpenseTypeAdapter
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.adapter.MasterTradingAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterExpenseTypeListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.ComplaintType
import com.elitesoft.salessystem.model.ComplaintTypeData
import com.elitesoft.salessystem.model.ExpenceTypeData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.model.TredingData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterComplaintTypeActivity : BaseActivity() {

    lateinit var binding: ActivityMasterExpenseTypeListBinding

    var mAdapter: MasterComplaintTypeAdapter? = null
    var allItemList: ArrayList<ComplaintType> = ArrayList()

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
        setToolbarTitle("Complaint Type")

        binding.tvInvoiceNumber.text = "Complaint Type Code"
        binding.tvName.text = "Complaint Type Name"

        mPreferenceManager = SharedPreferenceManager(this@MasterComplaintTypeActivity)

        db = DatabaseHandler(this@MasterComplaintTypeActivity)

        binding.btnSync.setOnClickListener {
            getComplaintTypeCall()
        }

        setBrandData()

    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllComplaintType()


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
                this@MasterComplaintTypeActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterComplaintTypeAdapter(this@MasterComplaintTypeActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }


    private fun getComplaintTypeCall() {
        shoProgressDialog()

        Log.e("API CALL", "ComplaintType Call")

        var mURL = MyApplication.COMPLAINT_TYPE

        ApiClient.getClient(this).getComplaintTypeData(mURL)
            .enqueue(object : Callback<ComplaintTypeData> {
                override fun onResponse(
                    call: Call<ComplaintTypeData>,
                    response: Response<ComplaintTypeData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Complaint CALL", response.body()!!.data.toString())
                        db!!.deleteComplaintType()
                        if (response.body()!!.status == 1) {

                            db!!.insertComplaintType(response.body()!!.data)

                        }

                    }
                    dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<ComplaintTypeData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                }
            })
    }

}