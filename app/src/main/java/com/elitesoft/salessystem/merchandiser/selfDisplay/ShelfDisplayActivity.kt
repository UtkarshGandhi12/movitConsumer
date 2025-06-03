package com.elitesoft.salessystem.merchandiser.selfDisplay

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.GridLayoutManager
import com.elitesoft.salessystem.adapter.ShelfDisplayAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityAssetListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Distribution
import com.elitesoft.salessystem.model.DistributionData
import com.elitesoft.salessystem.model.DistributionItemData
import com.elitesoft.salessystem.restAPI.ApiClient

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ShelfDisplayActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityAssetListBinding
    var customerCode: String? = null
    var customerId: String? = null
    var customerObj: CustomerData.Data? = null
    private var allData: ArrayList<String> = ArrayList()
    var mAdapter: ShelfDisplayAdapter? = null
    var allBrand: ArrayList<Distribution> = ArrayList()


    companion object {
        var isCompleted = false
    }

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
        setToolbarTitle("Shelf Display")

        customerCode = intent.getStringExtra("customer_code")
        customerId = intent.getStringExtra("customer_id")

        getData()

        binding.btnRefresh.setOnClickListener {
            getShelfDisplay()
        }
    }

    private fun getData() {
        allBrand = ArrayList()
        allBrand.clear()
        allBrand = db!!.getAllDistributionList(customerId.toString())
        setAdapter()
    }


    private fun setAdapter() {
        binding.rvList.layoutManager = GridLayoutManager(applicationContext, 2)
        mAdapter = ShelfDisplayAdapter(this, allBrand)
        binding.rvList.adapter = mAdapter
    }


    override fun onItemsClick(position: Int, tag: String) {
       startActivity(Intent(me, StoreCheckActivity::class.java).apply {
           this.putExtra("customer_code", customerCode)
           this.putExtra("display_tool_id", allBrand[position].distributionId)
           this.putExtra("name", allBrand[position].name)
           this.putExtra("customer_id", customerId)
       })
    }


    private fun getShelfDisplay() {
        showOnlyProgressDialog()
        Log.e("API CALL", "DistributionData Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.SHELF_DISPLAY_DETAILS + userInfo!!.data.salesman_id


        ApiClient.getClient(this).getShelfDisplayData(mURL)
            .enqueue(object : Callback<DistributionData> {
                override fun onResponse(
                    call: Call<DistributionData>,
                    response: Response<DistributionData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "DistributionData res")
                        if (response.body()!!.status == 1) {
                            db!!.deleteShelf()
                            db!!.insertDistribution(response.body()!!.data)

                        }

                    }
                    dismissDialog()
                    getData()
                }

                override fun onFailure(call: Call<DistributionData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismissDialog()
                    getData()
                }
            })
    }


    private fun getShelfDisplayItem() {

        Log.e("API CALL", "DistributionItem Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.SHELF_DISPLAY_DATA+userInfo!!.data.salesman_id
        System.out.println("MAR--> "+mURL)

        ApiClient.getClient(this).getShelfDisplayItemData(mURL)
            .enqueue(object : Callback<DistributionItemData> {
                override fun onResponse(
                    call: Call<DistributionItemData>,
                    response: Response<DistributionItemData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", response.body()!!.data.get(0).itemDetail.toString())
                        if (response.body()!!.status == 1) {
                            db!!.deleteShelfItem()
                            db!!.insertItemDistribution(response.body()!!.data)

                        }

                    }
                }

                override fun onFailure(call: Call<DistributionItemData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                }
            })
    }

}