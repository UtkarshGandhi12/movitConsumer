package com.elitesoft.salessystem.directorRole

import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.managmentDashboard.CustomerDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.MaterialAnalysisActivity
import com.elitesoft.salessystem.activity.managmentDashboard.OrdersDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.RouteCoverageDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.SalesDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.SalesReportDashboardActivity
import com.elitesoft.salessystem.adapter.TopSalesmanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminDashboardBinding
import com.elitesoft.salessystem.databinding.ActivityAdminTransectionsDashboardBinding
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteOrderBinding
import com.elitesoft.salessystem.databinding.ActivitySalesreportDashboardBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.databinding.FragmentManagmentDashboardBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionActivity
import com.elitesoft.salessystem.directorRole.RouteExpenses.RouteExpensesActivity
import com.elitesoft.salessystem.directorRole.RouteInvoice.RouteInvoiceActivity
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.SalesGraphData
import com.elitesoft.salessystem.model.SalesGraphMonthData
import com.elitesoft.salessystem.model.SalesRouteGraphDailyData
import com.elitesoft.salessystem.model.SalesRouteGraphMonthlyData
import com.elitesoft.salessystem.model.SalesRouteGraphWeekData
import com.elitesoft.salessystem.model.TopMovingProductData
import com.elitesoft.salessystem.model.TopNonMovingProductData
import com.elitesoft.salessystem.model.TopRegionData
import com.elitesoft.salessystem.model.TopRouteData
import com.elitesoft.salessystem.model.TopSalesmanData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.dewinjm.monthyearpicker.MonthFormat
import com.github.dewinjm.monthyearpicker.MonthYearPickerDialogFragment
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.MPPointF
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.text.DateFormatSymbols
import java.util.*


open class AdminTransectionDashboardActivity : BaseActivity() {

    lateinit var binding: ActivityAdminTransectionsDashboardBinding



    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminTransectionsDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Transaction")
        setNavigationView()
       // binding.layRoute.visibility = View.GONE


        mPreferenceManager = SharedPreferenceManager(this@AdminTransectionDashboardActivity)

        db = DatabaseHandler(this@AdminTransectionDashboardActivity)

        binding.btnInvoice.setOnClickListener {
            startActivity(Intent(me, RouteInvoiceActivity::class.java))
         //   finish()
        }

        //
        binding.btnOrder.setOnClickListener {
            startActivity(Intent(me, RouteOrderActivity::class.java))
          //  finish()
        }

        //
        binding.btnCollection.setOnClickListener {
            startActivity(Intent(me, RouteCollectionActivity::class.java))
          //  finish()
        }

        //
        binding.btnExpenseRoute.setOnClickListener {
            startActivity(Intent(me, RouteExpensesActivity::class.java))
           // finish()
        }


    }



}