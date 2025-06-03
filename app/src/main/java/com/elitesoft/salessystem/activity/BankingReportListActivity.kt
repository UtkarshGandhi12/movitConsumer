package com.elitesoft.salessystem.activity

import android.app.SearchManager
import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.EditText
import android.widget.ImageView
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuItemCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.BankingReportAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityDeliveryListBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.model.BankingReport
import com.elitesoft.salessystem.model.BankingReportData
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.collections.ArrayList

class BankingReportListActivity : BaseActivity() {

    lateinit var binding: ActivityDeliveryListBinding

    var allDelivery: ArrayList<BankingReport> = ArrayList()
    private var mAdapter: BankingReportAdapter? = null

    var customerObj: CustomerData.Data? = null

    var imageDialogbinding: DialogCustImageBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeliveryListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()

    }

    private fun init() {
        setToolbarTitle("Banking Report")
        setNavigationView()

        binding.btnRefresh.setOnClickListener {
            getBankingReport()

        }
    }

    private fun getData() {
        allDelivery.clear()
        allDelivery = db!!.getAllBankingReport()

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)
        mAdapter = BankingReportAdapter(this, allDelivery, db)

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }


    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_item, menu)
        val color: Int
        color = resources.getColor(R.color.colorWhite)


        val searchView: SearchView =
            MenuItemCompat.getActionView(menu!!.findItem(R.id.action_search)) as SearchView
        val searchManager = getSystemService(Context.SEARCH_SERVICE) as SearchManager
        searchView.setSearchableInfo(searchManager.getSearchableInfo(componentName))
        searchView.setIconifiedByDefault(true)
        val searchEditText =
            searchView.findViewById(androidx.appcompat.R.id.search_src_text) as EditText
        searchEditText.hint = "Search"

        searchEditText.setTextColor(color)
        searchEditText.setHintTextColor(color)

        val searchIcon =
            searchView.findViewById(androidx.appcompat.R.id.search_button) as ImageView
        searchIcon
            .setImageResource(R.drawable.ic_search)

        val searchClose =
            searchView.findViewById(androidx.appcompat.R.id.search_close_btn) as ImageView
        searchClose.imageTintList =
            ColorStateList.valueOf(color)


        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(s: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(s: String?): Boolean {
                mAdapter!!.filter!!.filter(s)
                return false
            }
        })

        return super.onCreateOptionsMenu(menu)
    }

    private fun getBankingReport() {
        showOnlyProgressDialog()
        Log.e("API CALL", "Outstanding Call")
        db!!.deleteBankingReport()
        var mSalesmanId = mPreferenceManager!!.getString(Constants.TRIPID)
        System.out.println("trip--> "+mSalesmanId)

        var mURL = MyApplication.BANKING_REPORT + mSalesmanId


        ApiClient.getClient(this).getBankingReport(mURL)
            .enqueue(object : Callback<BankingReportData> {
                override fun onResponse(
                    call: Call<BankingReportData>,
                    response: Response<BankingReportData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", Gson().toJson(response.body()!!))
                        if (response.body()!!.status == 1) {
                            db!!.deleteBankingReport()
                            db!!.insertBankingReport(response.body()!!.data)
                        }
                    }

                    dismissDialog()

                    getData()

                }

                override fun onFailure(call: Call<BankingReportData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismissDialog()
                    getData()
                }
            })
    }

}