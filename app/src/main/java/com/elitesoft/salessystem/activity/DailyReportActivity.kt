package com.elitesoft.salessystem.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.adapter.DailyActivityAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.*
import com.google.gson.Gson

class DailyReportActivity : BaseActivity() {

    lateinit var binding: ActivityDaialyReportBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaialyReportBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Daily Report Sheet")
        setNavigationView()

        binding.vanstockView.setOnClickListener {
            startActivity(Intent(me, VanStockSheetActivity::class.java))
        }
        binding.routeView.setOnClickListener {
            startActivity(Intent(me, RouteSettlementSheetActivity::class.java))
        }

        binding.layTripExpense.setOnClickListener {
            startActivity(Intent(me, TripExpensesActivity::class.java))
        }

        binding.layWarehouseStock.setOnClickListener {
            startActivity(Intent(me, ReportWarehouseStockActivity::class.java))
        }

        binding.layOutstanding.setOnClickListener {
            startActivity(Intent(me, ReportOutstandingActivity::class.java))
        }

        binding.layBanking.setOnClickListener {
            startActivity(Intent(me, BankingReportListActivity::class.java))
        }

        binding.layCollectionReport.setOnClickListener {
            startActivity(Intent(me, CollectionReportListActivity::class.java))
        }
    }

}