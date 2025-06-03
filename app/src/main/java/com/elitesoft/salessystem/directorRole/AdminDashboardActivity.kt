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
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminDashboardBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler


open class AdminDashboardActivity : BaseActivity() {

    lateinit var binding: ActivityAdminDashboardBinding



    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Dashboard")
        setNavigationView()
       // binding.layRoute.visibility = View.GONE


        mPreferenceManager = SharedPreferenceManager(this@AdminDashboardActivity)

        db = DatabaseHandler(this@AdminDashboardActivity)

        binding.btnSalesDashboard.setOnClickListener {
            startActivity(
                Intent(me, SalesDashboardActivity::class.java).putExtra(
                    "Type",
                    "Home"
                )
            )
        }

        //
        binding.btbOrderDashboard.setOnClickListener {
            startActivity(
                Intent(me, OrdersDashboardActivity::class.java)
            )
        }

        //
        binding.btnRouteCoverage.setOnClickListener {
            startActivity(Intent(me, RouteCoverageDashboardActivity::class.java))
           // finish()
        }

        //
        binding.btnCustomerDashboard.setOnClickListener {
            startActivity(Intent(me, CustomerDashboardActivity::class.java))

        }

        //
        binding.btnPerformance.setOnClickListener {
            startActivity(Intent(me, SalesReportDashboardActivity::class.java))
           // finish()
        }

        //
        binding.btnMaterialAnalysis.setOnClickListener {
            startActivity(Intent(me, MaterialAnalysisActivity::class.java))
            //finish()
        }


    }



}