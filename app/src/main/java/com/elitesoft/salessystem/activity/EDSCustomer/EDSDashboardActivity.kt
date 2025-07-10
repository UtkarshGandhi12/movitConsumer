package com.elitesoft.salessystem.activity.EDSCustomer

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
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.TopSalesmanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityEdsDashboardBinding
import com.elitesoft.salessystem.databinding.ActivitySalesreportDashboardBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.databinding.FragmentManagmentDashboardBinding
import com.elitesoft.salessystem.fragment.CustomerFragment
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.OrderRouteGraphDailyDataNew
import com.elitesoft.salessystem.model.OrderRouteGraphMonthlyDataNew
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekDataNew
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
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


open class EDSDashboardActivity : BaseActivity() {

    lateinit var binding: ActivityEdsDashboardBinding


    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEdsDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        setToolbarTitle("Update Customer")

        showMapButton()

        val args = intent.extras
        if (args != null) {
            if (args.containsKey("SyncValue")) {
                val isSyncFailed = args.getBoolean("SyncValue")
                setFragment(CustomerFragment().newInstance(isSyncFailed))
                Log.d("faukd", "onCreateView: SyncValue found, isSyncFailed=$isSyncFailed")
            } else {
                Log.d("faukd", "onCreateView: SyncValue not found in extras")
            }
        } else {
            Log.d("faukd", "onCreateView: No extras found in intent")
        }

        if (intent.getStringExtra("Type") != null) {
            setFragment(EDSCustomerFragment())
        }


    }

    fun setFragment(fr: Fragment) {
        val frag = supportFragmentManager.beginTransaction()
        frag.setCustomAnimations(
            R.anim.slide_in_left,
            R.anim.slide_out_right,
            R.anim.slide_in_right,
            R.anim.slide_out_left
        )
        frag.replace(R.id.fragment, fr)
        frag.commit()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(me, EDSCustomerRouteSelection::class.java))
        finish()
    }

}