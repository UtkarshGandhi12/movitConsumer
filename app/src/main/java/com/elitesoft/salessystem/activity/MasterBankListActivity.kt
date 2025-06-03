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
import com.elitesoft.salessystem.adapter.MasterBankAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterExpenseTypeListBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.BankData
import com.elitesoft.salessystem.model.ComplaintType
import com.elitesoft.salessystem.restAPI.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterBankListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterExpenseTypeListBinding

    var mAdapter: MasterBankAdapter? = null
    var allItemList: ArrayList<ComplaintType> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""
    var arrBank: List<BankData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterExpenseTypeListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Bank List")

        binding.tvInvoiceNumber.text = "Bank Code"
        binding.tvName.text = "Bank Name"

        mPreferenceManager = SharedPreferenceManager(this@MasterBankListActivity)

        db = DatabaseHandler(this@MasterBankListActivity)

        binding.btnSync.setOnClickListener {
            getBankList()
        }

        setBrandData()

    }

    fun setBrandData() {
       /* allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllComplaintType()*/

        arrBank = ArrayList()
        arrBank = db!!.getAllBank()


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
                this@MasterBankListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterBankAdapter(this@MasterBankListActivity, arrBank)

        binding!!.rvMoving.adapter = mAdapter
        dismisDialog()


    }




    private fun getBankList() {

        Log.e("API CALL", "Bank Call")
        shoProgressDialog()

        var mWarehouseId = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.GET_BANK_DETAILS + mWarehouseId

        ApiClient.getClient(this).getBankList(mURL)
            .enqueue(object : Callback<BankData> {
                override fun onResponse(
                    call: Call<BankData>,
                    response: Response<BankData>
                ) {
                    if (response.isSuccessful) {
                        db!!.deleteBankList()
                        if (response.body()!!.status == "1") {
                            db!!.insertBankData(response.body()!!.data)
                        }
                    }
                    dismisDialog()
                    setBrandData()

                }

                override fun onFailure(call: Call<BankData>, error: Throwable) {
                    dismisDialog()

                }
            })
    }

}