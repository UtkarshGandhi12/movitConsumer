package com.elitesoft.salessystem.directorRole.SalesmenList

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


open class SalesmenDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityViewSalesmenBinding


    private var mDialog: Dialog? = null
    var customerList: ArrayList<AdminSalesmenListData.Data> = ArrayList()
    var salesmen_id: String = ""

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewSalesmenBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Salesman Details")

        mPreferenceManager = SharedPreferenceManager(this@SalesmenDetailsActivity)


        val strObj = intent!!.getStringExtra("salesmenData")
        val listOfUomType: Type = object : TypeToken<List<AdminSalesmenListData.Data?>?>() {}.type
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
            .getRouteSalesmanList(jObj)
            .enqueue(object :
                Callback<AdminSalesmenListData> {
                override fun onResponse(
                    call: Call<AdminSalesmenListData>,
                    response: Response<AdminSalesmenListData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data

                        customerList.clear()
                        for (day_graph in response) {
                            if(salesmen_id==day_graph.id.toString()) {
                                customerList.add(day_graph)
                                binding.edtSalesmenType.text=day_graph.salesman_type_code+"-"+day_graph.salesman_type_name
                                binding.edtSalesmenName.text=day_graph.salesman_name+"-"+day_graph.salesman_code
                                binding.edtContactNumber.text=day_graph.contact_number
                                binding.edtRoute.text=day_graph.route_code+"-"+day_graph.route_name
                                binding.edtWarehouse.text=day_graph.warehouse_code+"-"+day_graph.warehouse_name
                                binding.edtStatus.text=day_graph.status

                                binding.edtCustomerFrom.text=day_graph.customer_from
                                binding.edtInvoiceFrom.text=day_graph.invoice_from
                                binding.edtOrderFrom.text=day_graph.order_from
                                binding.edtDeliveryFrom.text=day_graph.delivery_from
                                binding.edtCollectionFrom.text=day_graph.collection_from
                                binding.edtReturnOrderFrom.text=day_graph.return_order_from
                                binding.edtExchangeFrom.text=day_graph.exchange_from
                                binding.edtLoadFrom.text=day_graph.load_from
                                binding.edtUnloadFrom.text=day_graph.unload_from
                                binding.edtExpenseFrom.text=day_graph.expense_from
                                binding.edtVehicleNo.text=day_graph.vehicle_number
                                binding.edtSecurityCode.text=day_graph.security_code
                            }
                        }

                    }
                    dismisDialog()
                   

                }

                override fun onFailure(call: Call<AdminSalesmenListData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()


                }
            })
    }
}