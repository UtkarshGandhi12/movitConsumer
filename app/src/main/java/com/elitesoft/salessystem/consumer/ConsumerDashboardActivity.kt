package com.elitesoft.salessystem.consumer

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.databinding.ActivityConsumerDashboardBinding
import com.elitesoft.salessystem.common.BaseActivity
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class  ConsumerDashboardActivity : BaseActivity() {

    lateinit var binding: ActivityConsumerDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityConsumerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setDummyData()
        setBarChart()
    }

    private fun setDummyData() {

        binding.txtShopName.text = "XYZ Shop"
        binding.txtAddress.text = "Trading Center, Kampala"
        binding.txtCountry.text = "Uganda"
        binding.txtPhone.text = "Phone No.:"

        binding.txtTotalOrder.text = "Total Order:"
        binding.txtTotalInvoice.text = "Total Invoice:"

        binding.txtStock.text = "Stock Spacity:"
        binding.txtOutstanding.text = "Total outstanding:"
        binding.navigation.selectedItemId = R.id.nav_consumer_dashboard

        binding.navigation.setOnNavigationItemSelectedListener { menu ->
            when (menu.itemId) {
                R.id.nav_consumer_dashboard -> {
                    true
                }
                R.id.nav_consumer_transaction -> {
                    val intent =
                        Intent(this@ConsumerDashboardActivity, ConsumerHomeActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    true
                }
                else -> false
            }
        }
    }

    private fun setBarChart() {

        val entries = ArrayList<BarEntry>()

        entries.add(BarEntry(0f, 327f))
        entries.add(BarEntry(1f, 1185f))
        entries.add(BarEntry(2f, 5500f))
        entries.add(BarEntry(3f, 14321f))
        entries.add(BarEntry(4f, 16364f))
        entries.add(BarEntry(5f, 11189f))
        entries.add(BarEntry(6f, 15791f))

        val dataSet = BarDataSet(entries, "")

        dataSet.color = Color.rgb(63, 120, 220)
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 12f

        val data = BarData(dataSet)

        binding.barChart.data = data

        val months = ArrayList<String>()

        months.add("March")
        months.add("April")
        months.add("May")
        months.add("June")
        months.add("July")
        months.add("August")
        months.add("September")

        val xAxis = binding.barChart.xAxis

        xAxis.valueFormatter =
            IndexAxisValueFormatter(months)

        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.labelRotationAngle = -45f

        binding.barChart.axisRight.isEnabled = false
        binding.barChart.description.isEnabled = false
        binding.barChart.legend.isEnabled = false

        binding.barChart.invalidate()
    }
}