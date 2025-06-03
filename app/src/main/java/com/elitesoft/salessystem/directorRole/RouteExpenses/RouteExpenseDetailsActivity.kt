package com.elitesoft.salessystem.directorRole.RouteExpenses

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
import com.elitesoft.salessystem.adapter.AdminRouteSalesmanListAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCustomerBinding
import com.elitesoft.salessystem.databinding.ActivityViewAdminExpenseBinding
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
import com.elitesoft.salessystem.utils.Utils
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


open class RouteExpenseDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityViewAdminExpenseBinding


    private var mDialog: Dialog? = null
    var customerList: ArrayList<AdminSalesmenListData.Data> = ArrayList()
    var salesmen_id: String = ""

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewAdminExpenseBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Expense Details")

        mPreferenceManager = SharedPreferenceManager(this@RouteExpenseDetailsActivity)

        salesmen_id = intent.getStringExtra("expense_no").toString()

        var warehouse = intent.getStringExtra("warehouse")
        var salesmen = intent.getStringExtra("salesmen")
        var exp_date = intent.getStringExtra("expense_date")
        var exp_amt = intent.getStringExtra("expense_amt")
        var cmt = intent.getStringExtra("expense_cmt")
        var route = intent.getStringExtra("route")
        var exp_type = intent.getStringExtra("expense_type")

        binding.edtExpCode.text = salesmen_id
        binding.edtWarehouse.text = warehouse
        binding.edtSalesmenName.text = salesmen
        binding.edtExpDate.text = exp_date
        binding.edtExpAmt.text=Utils.getCurrencyFormate2(this@RouteExpenseDetailsActivity, exp_amt!!.toDouble())
        binding.edtComment.text=cmt
        binding.edtRoute.text=route
        binding.edtExpType.text=exp_type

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

}