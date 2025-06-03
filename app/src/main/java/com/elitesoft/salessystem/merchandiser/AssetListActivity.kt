package com.elitesoft.salessystem.merchandiser
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.ImageView
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.SearchView
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.MenuItemCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityAssetListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.engear.vansales.adapter.AssetsAdapter

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AssetListActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityAssetListBinding
    var customerCode: String? = null
    var customerObj: CustomerData.Data? = null
    private var allData: ArrayList<String> = ArrayList()
    var mAdapter: AssetsAdapter? = null
    var visitId: String? = null
    var activityId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAssetListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Asset Tracking")

        customerCode = intent.getStringExtra("customer_code")
        customerObj = db!!.getCustomerDetail(customerCode!!)
        setActivity()

        getData()

        binding.btnRefresh.setOnClickListener {

        }
    }

    private fun getData() {
//        allData = db!!.getAllAssetsList(customerObj!!.userDetail.id.toString())
        setAdapter()
    }

    private fun setActivity() {

//        val mVisited = VisitedList()
//        mVisited.customerId = customerObj!!.userDetail.id.toString()
//        mVisited.customerCode = customerCode
//        mVisited.activityName = "Asset Tracking"
//        mVisited.activityAction = ""
//        mVisited.startTime = Utils.getCurrentTime()
//        mVisited.endTime = ""
//        activityId = Utils.getVisitActivityNo(customerObj!!.userDetail.id.toString(), "13")
//        mVisited.activityId = activityId
//        visitId = db!!.getCustomerVisitId(customerObj!!.userDetail.id.toString())
//        mVisited.visitedOffId = visitId
//
//        db!!.insertVisitedCustomerActivity(mVisited)
    }

    private fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = AssetsAdapter(this, allData)
        binding.rvList.adapter = mAdapter
    }



    override fun onItemsClick(position: Int, tag: String) {
//        startActivity(Intent(me, AssetDetailActivity::class.java).apply {
//            this.putExtra("customer_code", customerCode)
//            this.putExtra("assets_id", allData[position].assetsId)
//        })
    }

//    private fun getAssetsList() {
//
//        showOnlyProgressDialog()
//
//        ApiClient.getClient(this).getCustomerAssets(
//            "Bearer ${mPreferenceManager!!.getString(AppConstants.TOKEN)}",
//            MyApplication.X_DOMAIN,
//            mPreferenceManager!!.getUserId()!!.toInt()
//        ).enqueue(object : Callback<AsstesData> {
//            override fun onResponse(
//                call: Call<AsstesData>,
//                response: Response<AsstesData>
//            ) {
//                if (response.isSuccessful) {
//                    //Utils.logData(this@DownloadingDataActivity, "Customer Response")
//                    if (response.body()!!.status!!) {
//                        db!!.insertCustomerAssets(response.body()!!.data)
//                    }
//                }
//                dismissDialog()
//                getData()
//            }
//
//            override fun onFailure(call: Call<AsstesData>, error: Throwable) {
//                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
//                dismissDialog()
//            }
//        })
//    }

}