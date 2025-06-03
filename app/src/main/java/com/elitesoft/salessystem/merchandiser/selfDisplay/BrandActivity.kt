package com.elitesoft.salessystem.merchandiser.selfDisplay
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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.BrandAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityAssetListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.BrandData
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.engear.vansales.adapter.AssetsAdapter

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BrandActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityAssetListBinding
    var customerCode: String? = null
    var customerObj: CustomerData.Data? = null
    private var allData: ArrayList<String> = ArrayList()
    var mAdapter: BrandAdapter? = null
    var visitId: String? = null
    var activityId: String? = null
    var allBrand: ArrayList<Brand> = ArrayList()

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
        setToolbarTitle("Display Tool Brand")

        customerCode = intent.getStringExtra("customer_code")

        getData()

        binding.btnRefresh.setOnClickListener {
            getBrandList()
        }
    }

    private fun getData() {
//        allData = db!!.getAllAssetsList(customerObj!!.userDetail.id.toString())
        allBrand = ArrayList()
        allBrand.clear()
        allBrand = db!!.getAllBrand()
        setAdapter()
    }



    private fun setAdapter() {
        binding.rvList.layoutManager = GridLayoutManager(applicationContext, 2)
        mAdapter = BrandAdapter(this, allBrand)
        binding.rvList.adapter = mAdapter
    }



    override fun onItemsClick(position: Int, tag: String) {
//        startActivity(Intent(me, AssetDetailActivity::class.java).apply {
//            this.putExtra("customer_code", customerCode)
//            this.putExtra("assets_id", allData[position].assetsId)
//        })
    }


    private fun getBrandList() {
        showOnlyProgressDialog()

        var mURL = MyApplication.BRAND_LIST

        ApiClient.getClient(this).getBrandList(mURL).enqueue(object : Callback<BrandData> {
            override fun onResponse(
                call: Call<BrandData>,
                response: Response<BrandData>
            ) {
                if (response.isSuccessful) {

                    if (response.body()!!.status == 1) {
                        db!!.deleteShelf()
                        db!!.insertBrand(response.body()!!.data)
                    }
                }
                dismissDialog()
                getData()

            }

            override fun onFailure(call: Call<BrandData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
            }
        })
    }


}