package com.elitesoft.salessystem.consumer

import android.R
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.elitesoft.salessystem.databinding.ActivityConsumerMenuBinding

data class DashboardModel(
    val title: String,
    val icon: Int
)

class ConsumerLandingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsumerMenuBinding

    private var investmentList = ArrayList<DashboardModel>()
    private var personalList = ArrayList<DashboardModel>()
    private var supportList = ArrayList<DashboardModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityConsumerMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setData()
        setupRecyclerViews()
    }

    private fun setData() {

        // =========================
        // Investment Section
        // =========================

        investmentList.add(
            DashboardModel(
                "Portfolio",
                R.drawable.ic_menu_agenda
            )
        )

        investmentList.add(
            DashboardModel(
                "Transaction History",
                R.drawable.ic_menu_recent_history
            )
        )

        investmentList.add(
            DashboardModel(
                "Transaction",
                R.drawable.ic_menu_send
            )
        )

        investmentList.add(
            DashboardModel(
                "Statement",
                R.drawable.ic_menu_edit
            )
        )

        investmentList.add(
            DashboardModel(
                "NAV",
                R.drawable.ic_menu_sort_by_size
            )
        )

        investmentList.add(
            DashboardModel(
                "SIP Calendar",
                R.drawable.ic_menu_today
            )
        )


        // =========================
        // Personal Section
        // =========================

        personalList.add(
            DashboardModel(
                "My Profile",
                R.drawable.ic_menu_myplaces
            )
        )

        personalList.add(
            DashboardModel(
                "Settings",
                R.drawable.ic_menu_manage
            )
        )

        personalList.add(
            DashboardModel(
                "Notifications",
                R.drawable.ic_dialog_info
            )
        )


        // =========================
        // Support Section
        // =========================

        supportList.add(
            DashboardModel(
                "Call Us",
                R.drawable.ic_menu_call
            )
        )

        supportList.add(
            DashboardModel(
                "Invite Friends",
                R.drawable.ic_menu_share
            )
        )

        supportList.add(
            DashboardModel(
                "Rate Us",
                R.drawable.star_big_on
            )
        )
    }

    private fun setupRecyclerViews() {

        binding.rvInvestment.layoutManager =
            GridLayoutManager(this, 3)

        binding.rvInvestment.adapter =
            DashboardAdapter(investmentList)


        binding.rvPersonal.layoutManager =
            GridLayoutManager(this, 3)

        binding.rvPersonal.adapter =
            DashboardAdapter(personalList)


        binding.rvSupport.layoutManager =
            GridLayoutManager(this, 3)

        binding.rvSupport.adapter =
            DashboardAdapter(supportList)
    }
}