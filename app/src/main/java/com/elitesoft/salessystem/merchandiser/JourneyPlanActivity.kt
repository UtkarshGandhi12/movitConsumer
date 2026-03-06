package com.elitesoft.salessystem.merchandiser

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.MenuItemCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.AddCustomerActivity
import com.elitesoft.salessystem.adapter.CustomerAdapter
import com.elitesoft.salessystem.adapter.CustomerAdapterMechandizer
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityJourneyPlanBinding
import com.elitesoft.salessystem.interfaces.OnMapItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.UserData
import com.elitesoft.salessystem.utils.Utils

class JourneyPlanActivity : BaseActivity(), OnItemClickListener , OnMapItemClickListener {

    private val filterCode = 200
    private val TAG: String = "JourneyPlanActivity"
    lateinit var binding: ActivityJourneyPlanBinding
    var recentCustomerList: ArrayList<CustomerData.Data> = ArrayList()
    var allCustomerList: ArrayList<CustomerData.Data> = ArrayList()
    var sequenceCustomerList: ArrayList<CustomerData.Data> = ArrayList()
    var allData: ArrayList<CustomerData.Data> = ArrayList()
    var day: String? = null
    var planId: String? = null
    var weekNumber: String? = null
    var mSeqAdapter: CustomerAdapterMechandizer? = null
    var mAllAdapter: CustomerAdapterMechandizer? = null
    var mTypeCustomer: String = "Sequence"
    var isFilter = false
    var isEnforceFlag: String? = null
    var mProgressDialog: ProgressDialog? = null
    var lobIdList = ""

    companion object {
        var customerSequenceNo = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityJourneyPlanBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )



        init()
    }

    private fun init() {
        setToolbarTitle("Journey Plan")
        getData()
        setNavigationView()

        day = Utils.getCurrentTimeInPattern("EEEE")
        weekNumber = "week${Utils.getWeekNumberOfMonth()}"
        Log.e("WeekNumber", weekNumber.toString())

        if (weekNumber == "week6") {
            weekNumber = "week4"
        }

//        var salesLOB: List<UserData.UserInfo.SalesmanInfo.SalesmanLob>? = null
//        if (mPreferenceManager!!.getUserInfo() != null) {
//            if (mPreferenceManager!!.getUserInfo()!!.data.userInfo.salesmanInfo.lobList != null) {
//                salesLOB = mPreferenceManager!!.getUserInfo()!!.data.userInfo.salesmanInfo.lobList
//
//                for (mLobId in salesLOB) {
//                    if (lobIdList.isEmpty()) {
//                        lobIdList = mLobId.lob_id.toString()
//                    }
//                }
//            }
//        }


        binding.btnAdd.setOnClickListener {

            startActivity(Intent(this, AddCustomerActivity::class.java))
        }

        binding.btnSequence.setOnClickListener {

            mTypeCustomer = "Sequence"
            binding.rvSequenceList.visibility = View.VISIBLE
            binding.rvAllCustomerList.visibility = View.GONE
            allData = sequenceCustomerList
            setUpBackground(binding.btnSequence)
        }

        binding.btnCustomer.setOnClickListener {

            mTypeCustomer = "All"
            binding.rvAllCustomerList.visibility = View.VISIBLE
            binding.rvSequenceList.visibility = View.GONE
            allData = allCustomerList
            setUpBackground(binding.btnCustomer)
        }

        binding.btnRefresh.setOnClickListener {



        }

        binding.btnSequence.performClick()

    }

    private fun getData() {


            allCustomerList = ArrayList()
            sequenceCustomerList = ArrayList()
            allCustomerList = db!!.getAllCustomer()
            Log.e("Customer Size", allCustomerList.size.toString())
            sequenceCustomerList = db!!.getAllCustomer()
            //sequenceCustomerList = db!!.getSequnceCustomerTime(day!!,lobIdList)
//            planId = db!!.getSequncePlanId(day!!)
//            isEnforceFlag = db!!.getIsEnforceFlag(day!!)


        allData = ArrayList()
        setUpRecycler()

        if (sequenceCustomerList.size > 0) {
            allData = sequenceCustomerList
            if (isEnforceFlag == "1") {
                binding.btnCustomer.isEnabled = false
                binding.btnCustomer.isClickable = false
                binding.btnCustomer.alpha = 0.8f
            }
        } else {
            allCustomerList = db!!.getAllCustomer()
            allData = allCustomerList
        }

//        if (sequenceCustomerList.size > 0) {
//            allData = sequenceCustomerList
////            binding.btnCustomer.isEnabled = false
////            binding.btnCustomer.isClickable = false
////            binding.btnCustomer.alpha = 0.8f
//        } else {
//            allCustomerList = db!!.getAllCustomer()
//            allData = allCustomerList
//        }
    }

    private fun setUpBackground(btn: MaterialButton) {
        val cslWhite = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorWhite))

        val cslAssent = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorPrimary))

        binding.btnSequence.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.hint_gray
            )
        )
        binding.btnSequence.setBackgroundColor(
            ContextCompat.getColor(
                this,
                R.color.transparent
            )
        )

        binding.btnSequence.strokeColor = cslAssent

        binding.btnCustomer.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.hint_gray
            )
        )
        binding.btnCustomer.setBackgroundColor(
            ContextCompat.getColor(
                this,
                R.color.transparent
            )
        )

        binding.btnCustomer.strokeColor = cslAssent


        btn.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.colorWhite
            )
        )
        btn.setBackgroundColor(
            ContextCompat.getColor(
                this,
                R.color.colorPrimary
            )
        )

        btn.strokeColor = cslWhite

    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_customer, menu)
        val color: Int
        color = resources.getColor(R.color.colorWhite)

        var drawable =
            menu!!.findItem(R.id.action_search).icon

        drawable = DrawableCompat.wrap(drawable!!)
        DrawableCompat.setTint(drawable, color)
        menu!!.findItem(R.id.action_search).icon = drawable

//        val searchView: SearchView =
//            MenuItemCompat.getActionView(menu!!.findItem(R.id.action_search)) as SearchView
//        val searchManager = getSystemService(Context.SEARCH_SERVICE) as SearchManager
//        searchView.setSearchableInfo(searchManager.getSearchableInfo(componentName))
//        searchView.setIconifiedByDefault(true)
//        val searchEditText =
//            searchView.findViewById(R.id.search_src_text) as EditText
//        searchEditText.hint = "Search"
//
//        searchEditText.setTextColor(color)
//        searchEditText.setHintTextColor(color)
//
//        val searchIcon =
//            searchView.findViewById(R.id.search_button) as ImageView
//        searchIcon
//            .setImageResource(R.drawable.ic_search)
//
//        val searchClose =
//            searchView.findViewById(R.id.search_close_btn) as ImageView
//        searchClose.imageTintList =
//            ColorStateList.valueOf(color)

//        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
//            override fun onQueryTextSubmit(s: String?): Boolean {
//                return false
//            }
//
//            override fun onQueryTextChange(s: String?): Boolean {
//                if (mTypeCustomer == "All") {
//                    mAllAdapter!!.filter!!.filter(s)
//                } else {
//                    mSeqAdapter!!.filter!!.filter(s)
//                }
//                return false
//            }
//        })

        return super.onCreateOptionsMenu(menu)
    }



    private fun setUpRecycler() {
        binding.rvVisitedCustomerList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvVisitedCustomerList.adapter = CustomerAdapterMechandizer(this, recentCustomerList)

        binding.rvAllCustomerList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAllAdapter = CustomerAdapterMechandizer(this, allCustomerList)
        binding.rvAllCustomerList.adapter = mAllAdapter


//        for (i in sequenceCustomerList.indices) {
//            if (db!!.getDelveiryCountCustomer(sequenceCustomerList!![i].user_id.toString()) > 0) {
//                sequenceCustomerList!![i].cust_delviery_time = db!!.getCustomerDelivery(
//                    sequenceCustomerList!![i].user_id.toString(),
//                    ""
//                )[0].deliveryTime
//            } else {
//                sequenceCustomerList!![i].cust_delviery_time = "23:59:59"
//            }
//        }
//        Collections.sort(sequenceCustomerList, Comparator<CustomerData.DataCustomer?> { o1, o2 ->
//            try {
//                return@Comparator SimpleDateFormat("h:mm:ss").parse(o1!!.cust_delviery_time)
//                    .compareTo(SimpleDateFormat("hh:mm:ss").parse(o2!!.cust_delviery_time))
//            } catch (e: ParseException) {
//                return@Comparator 0
//            }
//        })

        binding.rvSequenceList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mSeqAdapter = CustomerAdapterMechandizer(this, sequenceCustomerList)
        binding.rvSequenceList.adapter = mSeqAdapter
    }

    fun getCustomerPosition(custId: Int, mType: String): Int {
        var position = 0

        if (mType == "all") {
            for (i in allCustomerList!!.indices) {
                if (allCustomerList!![i].customerId == custId) {
                    position = i
                    break
                }
            }
        } else {
            for (i in sequenceCustomerList!!.indices) {
                if (sequenceCustomerList!![i].customerId == custId) {
                    position = i
                    break
                }
            }
        }
        return position
    }




    override fun onItemsClick(position: Int, tag: String) {
        var mCustomer: CustomerData.Data? = null
        for (mCus in allCustomerList!!) {
            if (mCus.customerId == position) {
                mCustomer = mCus
                break
            }
        }
        startActivity(
            Intent(this, ViewCustomerDetailActivity::class.java)
                .putExtra("customer_code", mCustomer!!.customerCode)
        )
    }

    override fun onMapItemsClick(position: Int, tag: String) {
        TODO("Not yet implemented")
    }
}