package com.elitesoft.salessystem.consumer

import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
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

        binding.rvMenu.layoutManager =
            GridLayoutManager(this, 2)

        binding.rvMenu.adapter =
            ConsumerHomeAdapter(menuList)
    }
}