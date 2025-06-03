package com.elitesoft.salessystem.activity

import android.app.ActionBar
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Window
import androidx.annotation.RequiresApi
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityMasterDataBinding
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


open class MasterDataActivity : BaseActivity() {

    lateinit var binding: ActivityMasterDataBinding


    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterDataBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Master Data")
        setNavigationView()

        binding.btnMasterItem.setOnClickListener {
            startActivity(Intent(me, MasterItemListActivity::class.java))
        }

        binding.btnPricingPlan.setOnClickListener {
            startActivity(Intent(me, MasterPricingListActivity::class.java))
        }

        binding.btnDiscount.setOnClickListener {
            startActivity(Intent(me, MasterDiscountListActivity::class.java))

        }

        binding.btnBrand.setOnClickListener {
            startActivity(Intent(me, MasterBrandListActivity::class.java))

        }

        binding.btnPromotion.setOnClickListener {

        }

        binding.btnExpenseType.setOnClickListener {
            startActivity(Intent(me, MasterExpenseTypeListActivity::class.java))
        }

        binding.btnLanguage.setOnClickListener {
            startActivity(Intent(me, MasterLanguageListActivity::class.java))
        }

        binding.btnCategory.setOnClickListener {
            startActivity(Intent(me, MasterCategoryListActivity::class.java))
        }

        binding.btnSubCategory.setOnClickListener {
            startActivity(Intent(me, MasterSubCategoryListActivity::class.java))
        }

        binding.btnTradingCenter.setOnClickListener {
            startActivity(Intent(me, MasterTradingCenterListActivity::class.java))
        }

        binding.btnComplaintType.setOnClickListener {
            startActivity(Intent(me, MasterComplaintTypeActivity::class.java))
        }

        binding.btnBank.setOnClickListener {
            startActivity(Intent(me, MasterBankListActivity::class.java))
        }

        binding.btnPaymentTerm.setOnClickListener {
            startActivity(Intent(me, MasterPaymentTermActivity::class.java))
        }

        binding.btnOutstanding.setOnClickListener {
            startActivity(Intent(me, MasterOutstandingActivity::class.java))
        }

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


    private fun getNewPrice() {
        shoProgressDialog()

        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)

        var mURL = MyApplication.NEW_PRICE
        Log.e("API CALL", mURL)
        ApiClient.getClient(this).getNewPrices(mURL)
            .enqueue(object : Callback<NewPriceModel> {
                override fun onResponse(
                    call: Call<NewPriceModel>,
                    response: Response<NewPriceModel>
                ) {
                    if (response.isSuccessful) {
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
                }


                override fun onFailure(call: Call<NewPriceModel>, error: Throwable) {
//                    Toast.makeText(applicationContext, ""+call.toString()+" "+error.toString(), Toast.LENGTH_SHORT).show()
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                }
            })
    }

}