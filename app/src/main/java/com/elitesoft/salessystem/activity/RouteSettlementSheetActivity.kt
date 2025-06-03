package com.elitesoft.salessystem.activity

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.adapter.DailyActivityAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson

class RouteSettlementSheetActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityRouteSettlementSheetBinding
    private var mAdapter: DailyActivityAdapter? = null
    var allItemList: ArrayList<Item> = ArrayList()
    var brandItemList: ArrayList<Item>? = ArrayList()
        var totalLoad = 0
        var totalSold = 0
        var totalUnload = 0
        var totalBad = 0
        var totalAmount = 0f
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRouteSettlementSheetBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Rout Settlement Sheet")
//        setNavigationView()
    }

    private fun getData() {
        allItemList = db!!.getAllVanStockItem()
        brandItemList = ArrayList()

        for (item in allItemList){
            totalLoad  += item.itemTotalQty!!.toInt()
            totalSold += item.itemQty!!.toInt()
            var unload= item.itemTotalQty!!.toInt() - item.itemQty!!.toInt()
            totalUnload += unload
            var price = item.itemPrice!!.toFloat() * item.itemQty!!.toInt()
            totalAmount += price.toFloat()
        }

        binding.totalLoad.text = totalLoad.toString()+"/0"
        binding.totlaSold.text = totalSold.toString()+"/0"
        binding.totalUnload.text = totalUnload.toString()+"/0"
        binding.totleAmt.text = Utils.getCurrencyFormate(this,totalAmount.toFloat())+"/0"
        binding.totalBad.text = totalBad.toString()+"/0"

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

        mAdapter =  DailyActivityAdapter(this,allItemList!!,false)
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