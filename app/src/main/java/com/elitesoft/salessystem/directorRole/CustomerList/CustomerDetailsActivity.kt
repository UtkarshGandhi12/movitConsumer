package com.elitesoft.salessystem.directorRole.CustomerList

import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.managmentDashboard.RouteActivity
import com.elitesoft.salessystem.adapter.AdminRouteCustomerListAdapter
import com.elitesoft.salessystem.adapter.AdminRouteSalesmanListAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminViewCustomerBinding
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCustomerBinding
import com.elitesoft.salessystem.databinding.ActivityViewSalesmenBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.*


open class CustomerDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityAdminViewCustomerBinding


    private var mDialog: Dialog? = null
    var customerList: ArrayList<AdminSalesmenListData.Data> = ArrayList()
    var salesmen_id: String = ""

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminViewCustomerBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Customer Details")

        mPreferenceManager = SharedPreferenceManager(this@CustomerDetailsActivity)


        salesmen_id = intent.getStringExtra("salemen_id").toString()

      callRouteCustomerList()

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


    private fun callRouteCustomerList() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mSalesmanId)

        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteCustomerList(jObj)
            .enqueue(object :
                Callback<AdminCustomerListData> {
                override fun onResponse(
                    call: Call<AdminCustomerListData>,
                    response: Response<AdminCustomerListData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data


                        for (day_graph in response) {
                            if(salesmen_id==day_graph.id.toString()) {

                                binding.edtCustomerType.text=day_graph.customer_category_code+"-"+day_graph.customer_category_name
                              //  binding.edtCustCategory.text=day_graph.customer_category_code+"-"+day_graph.customer_category_name
                                binding.edtOutlet.text=day_graph.customer_code+"-"+day_graph.customer_name
                                binding.edtOwnerName.text=day_graph.owner_name
                                binding.edtTinNo.text=day_graph.tin_no
                                binding.edtEmail.text=day_graph.email
                                binding.edtContactNo.text=day_graph.contact_no
                                binding.edtErpCustomer.text=day_graph.erp_customer
                                binding.edtRoute.text=day_graph.route_code+"-"+day_graph.route_name
                                binding.edtRegion.text=day_graph.region_code+"-"+day_graph.region_name
                                binding.edtSubRegion.text=day_graph.sub_region_code+"-"+day_graph.sub_region_name
                                binding.edtTradingCenter.text=day_graph.trading_center_code+"-"+day_graph.region_name
                                binding.edtErifs.text="-"
                                binding.edtRevenueGL.text=day_graph.gl_code+"-"+day_graph.gl_name
                                binding.edtStatus.text=day_graph.status
                                binding.edtAddress.text=day_graph.address
                                binding.edtCountry.text=day_graph.country_code+"-"+day_graph.country_code
                                binding.edtCity.text=day_graph.city_code+"-"+day_graph.city_name
                                binding.edtLatitude.text=day_graph.latitude
                                binding.edtLongitude.text=day_graph.longitude
                                binding.edtMtr.text=day_graph.thresold_frequency

                                binding.edtPaymentTearm.text=day_graph.payment_code+"-"+day_graph.payment_term
                                binding.edtCreditLimit.text=day_graph.credit_limit
                                binding.edtCreditDays.text=day_graph.credit_days
                                binding.edtCreditBalance.text=day_graph.credit_balance

                                break
                            }
                        }

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<AdminCustomerListData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }
}