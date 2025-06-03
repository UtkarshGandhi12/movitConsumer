package com.elitesoft.salessystem.activity

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import androidx.fragment.app.Fragment
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityStockRequestBinding
import com.elitesoft.salessystem.fragment.*
import com.elitesoft.salessystem.sync.SyncData

class StockRequestActivity : BaseActivity() {

    lateinit var binding: ActivityStockRequestBinding
    private var currentPage = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockRequestBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Stock Request")
        setNavigationView()

        registerReceiver(broadcastReceiver, IntentFilter(SyncData.BROADCAST_ACTION))

        binding.navigation.menu.getItem(0).isCheckable = true
        setFragment(StockRequestFragment())
        showAddButton()

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, AddStockActivity::class.java)
                    .putExtra("Type", "Stock")
            )
        }

        binding.navigation.setOnNavigationItemSelectedListener { menu ->

            when (menu.itemId) {

                R.id.action_home -> {
                    currentPage = 0
                    showAddButton()
                    setToolbarTitle("Stock Request")
                    setFragment(StockRequestFragment())
                    true
                }

                R.id.action_customer -> {
                    currentPage = 1
                    hideAddButton()
                    setToolbarTitle("Customer")
                    setFragment(CustomerFragment())
                    true
                }
                R.id.action_stock -> {
                    currentPage = 2
                    hideAddButton()
                    setToolbarTitle("Van Stock")
                    setFragment(VanStockFragment())
                    true
                }

                R.id.action_activity -> {
                    currentPage = 3
                    hideAddButton()
                    setToolbarTitle("Activity Trail")
                    setFragment(DataPostingFragment())
                    true
                }

                else -> false
            }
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

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (currentPage == 3) {

            }
        }
    }

}