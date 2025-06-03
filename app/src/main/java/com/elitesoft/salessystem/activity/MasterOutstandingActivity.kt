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
import com.elitesoft.salessystem.adapter.MasterOutStandingAdapter
import com.elitesoft.salessystem.adapter.MasterPaymentTermAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterExpenseTypeListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.BankData
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.ComplaintType
import com.elitesoft.salessystem.model.OutstandingData
import com.elitesoft.salessystem.model.PaymentTermData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterOutstandingActivity : BaseActivity() {

    lateinit var binding: ActivityMasterExpenseTypeListBinding

    var mAdapter: MasterOutStandingAdapter? = null
    var allItemList: ArrayList<ComplaintType> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""
   // var arrBank: List<BankData.Data> = ArrayList()
    var arrPaymentTerm: ArrayList<Collection> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterExpenseTypeListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Outstanding Amount List")

        binding.tvInvoiceNumber.text = "Customer Name"
        binding.tvName.text = "Outstanding Amount"

        mPreferenceManager = SharedPreferenceManager(this@MasterOutstandingActivity)

        db = DatabaseHandler(this@MasterOutstandingActivity)

        binding.btnSync.setOnClickListener {
            getOutstandingList()
        }

        setBrandData()

    }

    fun setBrandData() {
        arrPaymentTerm = ArrayList()
        arrPaymentTerm = db!!.getAllCustomerCollectionMasterList()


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
                this@MasterOutstandingActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterOutStandingAdapter(this@MasterOutstandingActivity, arrPaymentTerm)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }



    private fun getPaymentTermList() {

//        Log.e("APICALL", "PAYMENTTERM_LIST Call")

        shoProgressDialog()
        var mURL = MyApplication.PAYMENTTERM_LIST

        ApiClient.getClient(this).getPaymentTermList(mURL)
            .enqueue(object : Callback<PaymentTermData> {
                override fun onResponse(
                    call: Call<PaymentTermData>,
                    response: Response<PaymentTermData>
                ) {
                    if (response.isSuccessful) {
                        db!!.deletePaymentList()
                        if (response.body()!!.status == "1") {
                            db!!.insertPymentTerm(response.body()!!.data)
                        }
                    }


                    dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<PaymentTermData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                }
            })
    }




    private fun getOutstandingList() {
        shoProgressDialog()
        Log.e("API CALL", "Outstanding Call")

        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
//        var mCustomer = db!!.getCustomerIdForOrder("mCustomerId")
//
//        var customerId = mCustomer!!.toString()

        var mURL = MyApplication.OUTSTANDING_LIST + mSalesmanId

        ApiClient.getClient(this).getOutstandingList(mURL)
            .enqueue(object : Callback<OutstandingData> {
                override fun onResponse(
                    call: Call<OutstandingData>,
                    response: Response<OutstandingData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", Gson().toJson(response.body()!!))
                        if (response.body()!!.status == 1) {
                            db!!.deleteOutstanding()
                            db!!.insertOutstanding(response.body()!!.data)
                        }
                    }

                   dismisDialog()
                    setBrandData()
                }

                override fun onFailure(call: Call<OutstandingData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                }
            })
    }

}