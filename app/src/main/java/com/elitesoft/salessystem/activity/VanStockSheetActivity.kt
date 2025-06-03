package com.elitesoft.salessystem.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.adapter.DailyActivityAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.*
import com.google.gson.Gson

class VanStockSheetActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityVanStockSheetBinding
    private var mAdapter: DailyActivityAdapter? = null
    var allItemList: ArrayList<Item> = ArrayList()
    var brandItemList: ArrayList<Item>? = ArrayList()
    var totalLoad = 0
    var totalSale = 0
    var totalVanstock = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVanStockSheetBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Van Stock Sheet")
//        setNavigationView()

    }

    private fun getData() {
        allItemList = db!!.getAllVanStockItem()

        brandItemList = ArrayList()

        for (item in allItemList){
            totalLoad  += item.itemTotalQty!!.toInt()
            totalSale += item.itemQty!!.toInt()

        }
        binding.totalLoad.text ="LOADED QTY : +0/"+ totalLoad.toString()
        binding.totalcanstock.text ="TRUCK STOCK : -0/"+ totalLoad.toString()
        binding.totlaSale.text ="SALE QTY : +0/"+ totalSale.toString()

        setUpRecycler()
    }
    private fun getBrandItem(catId: String): ArrayList<Item>? {
        val arrMItem = ArrayList<Item>()
        for (i in allItemList!!) {
            if (i.itemCatId.toString() == catId) {
                arrMItem.add(i)
            }
        }
        return arrMItem
    }
    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter =  DailyActivityAdapter(this,allItemList!!,true)
        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()

        getData()

    }

    override fun onItemsClick(position: Int, tag: String) {
        Log.e("selectedpos",Gson().toJson(allItemList.get(position)))

    }

}