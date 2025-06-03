package com.elitesoft.salessystem.directorRole

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import androidx.annotation.RequiresApi
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminMasterDashboardBinding
import com.elitesoft.salessystem.directorRole.CustomerList.CustomerListActivity
import com.elitesoft.salessystem.directorRole.DiscountList.DiscountListActivity
import com.elitesoft.salessystem.directorRole.PricingList.PricingListActivity
import com.elitesoft.salessystem.directorRole.SalesmenList.SalesmenListActivity
import com.elitesoft.salessystem.directorRole.VehicleList.VehicleListActivity
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.github.mikephil.charting.data.*
import java.util.*


open class AdminMasterDashboardActivity : BaseActivity() {

    lateinit var binding: ActivityAdminMasterDashboardBinding



    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMasterDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Master Data")
        setNavigationView()
       // binding.layRoute.visibility = View.GONE


        mPreferenceManager = SharedPreferenceManager(this@AdminMasterDashboardActivity)

        db = DatabaseHandler(this@AdminMasterDashboardActivity)

        binding.btnCustomer.setOnClickListener {
            startActivity(Intent(me, CustomerListActivity::class.java))
           // finish()
        }

        //
        binding.btnSalesmen.setOnClickListener {
            startActivity(Intent(me, SalesmenListActivity::class.java))
            //finish()
        }

        //
        binding.btnVehicle.setOnClickListener {
            startActivity(Intent(me, VehicleListActivity::class.java))
          //  finish()
        }

        //
        binding.btnPrice.setOnClickListener {
            startActivity(Intent(me, PricingListActivity::class.java))
            //finish()
        }

        //
        binding.btnDiscount.setOnClickListener {
            startActivity(Intent(me, DiscountListActivity::class.java))
            //finish()
        }


    }



}