package com.elitesoft.salessystem.merchandiser

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.adapter.PlanogramAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityPlanogramListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Planogram
import com.elitesoft.salessystem.model.PlanogramData
import com.elitesoft.salessystem.restAPI.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class PlanogramListActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityPlanogramListBinding
    var customerCode: String? = null
    private var customerObj: CustomerData.Data? = null
    private var allData: ArrayList<Planogram> = ArrayList()
    var mAdapter: PlanogramAdapter? = null
    var visitId: String? = null
    var activityId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlanogramListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {

        setToolbarTitle("Planogram")

        customerCode = intent.getStringExtra("customer_code")
        customerObj = db!!.getCustomerDetail(customerCode!!)
        setActivity()

        getData()

        binding.btnRefresh.setOnClickListener {
            getPlanogramList()
        }
    }

    private fun getData() {

        allData = db!!.getAllPlanogramList(customerObj!!.customerId.toString())
        // allData = db!!.getAllPlanogramList("1422")
        setAdapter()
    }

    private fun setActivity() {

//        val mVisited = VisitedList()
//        mVisited.customerId = customerObj!!.userDetail.id.toString()
//        mVisited.customerCode = customerCode
//        mVisited.activityName = "Planogram"
//        mVisited.activityAction = ""
//        mVisited.startTime = Utils.getCurrentTime()
//        mVisited.endTime = ""
//        activityId = Utils.getVisitActivityNo(customerObj!!.userDetail.id.toString(), "10")
//        mVisited.activityId = activityId
//        visitId = db!!.getCustomerVisitId(customerObj!!.userDetail.id.toString())
//        mVisited.visitedOffId = visitId
//
//        db!!.insertVisitedCustomerActivity(mVisited)
    }

    private fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = PlanogramAdapter(this, allData)
        binding.rvList.adapter = mAdapter
    }

    override fun onItemsClick(position: Int, tag: String) {
        startActivity(Intent(me, PlanogramDetailActivity::class.java).apply {
            this.putExtra("customer_code", customerCode)
            this.putExtra("planogramId", allData[position].planogramId)
            this.putExtra("name", allData[position].name)
            this.putExtra("validfrom", allData[position].validfrom)
            this.putExtra("validto", allData[position].validto)
            this.putExtra("toolname", allData[position].toolName)
            this.putExtra("status", allData[position].status)
        })
    }

    override fun onBackPressed() {
        var action = ""
        action = ""
//        var endTime = Utils.getCurrentTime()
//        db!!.updateCustomerVisitActivity(endTime, action, visitId!!, activityId!!)
        super.onBackPressed()
    }

    private fun getPlanogramList() {

        db!!.clearPlanogram()

        Log.e("API CALL", "Plan Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.MARCHNTIZER_PLANOGRAM_LIST + userInfo!!.data.salesman_id

        ApiClient.getClient(this).getPlanogramData(mURL)
            .enqueue(object : Callback<PlanogramData> {
                override fun onResponse(
                    call: Call<PlanogramData>,
                    response: Response<PlanogramData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Planogram res")
                        if (response.body()!!.status == 1) {
                            db!!.insertPlanogramList(response.body()!!.data)

                        }

                    }
                    getData()
                }

                override fun onFailure(call: Call<PlanogramData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getData()
                }
            })
    }

}