package com.elitesoft.salessystem.consumer

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityConsumerHomeBinding

data class ConsumerHomeModel(
    val title: String
)

class ConsumerHomeActivity : BaseActivity() {

    lateinit var binding: ActivityConsumerHomeBinding

    private var menuList = ArrayList<ConsumerHomeModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityConsumerHomeBinding.inflate(
            layoutInflater,
            baseBinding.frameContainer,
            true
        )

        setToolbarTitle("Movit Consumer")

        setData()
    }

    private fun setData() {

        menuList.add(ConsumerHomeModel("Product Catalogue"))
        menuList.add(ConsumerHomeModel("Sales Enquiry"))

        menuList.add(ConsumerHomeModel("Order Creation"))
        menuList.add(ConsumerHomeModel("Invoice List"))

        menuList.add(ConsumerHomeModel("Delivery Confirm"))
        menuList.add(ConsumerHomeModel("Account Statement"))

        menuList.add(ConsumerHomeModel("Complaint"))
        menuList.add(ConsumerHomeModel("Live Chat"))
        menuList.add(ConsumerHomeModel("Logout"))

//        binding.rvMenu.layoutManager =
//            GridLayoutManager(this, 2)
        val gridLayoutManager = GridLayoutManager(this, 2)

        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (menuList[position].title == "Logout") 2 else 1
            }
        }

        binding.rvMenu.layoutManager = gridLayoutManager

        binding.rvMenu.adapter =
            ConsumerHomeAdapter(menuList)
        binding.navigation.selectedItemId = R.id.nav_consumer_transaction

        binding.navigation.setOnNavigationItemSelectedListener { menu ->
            when (menu.itemId) {
                R.id.nav_consumer_dashboard -> {
                    val intent = Intent(this@ConsumerHomeActivity, ConsumerDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_consumer_transaction -> {
                    true
                }
                else -> false
            }
        }
    }
}