package com.elitesoft.salessystem.activity

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.adapter.StockRequestAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityVanInventoryBinding
import com.elitesoft.salessystem.databinding.RowItemCategoryBinding
import com.elitesoft.salessystem.databinding.RowItemUnloadBinding
import com.elitesoft.salessystem.databinding.RowItemVanstockBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.DeliveryStockData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Exception

class VanInventoryActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityVanInventoryBinding
    var allItemList: ArrayList<Item> = ArrayList()
    var allItemListReturn: ArrayList<Item> = ArrayList()
    var allBrand: ArrayList<Brand> = ArrayList()
    private var mBrandAdapter: CommonAdapter<Brand>? = null
    private var mAdapter: CommonAdapter<Item>? = null
    var catPosition = 0
    var selectCatId = "1"
    var brandItemList: ArrayList<Item>? = ArrayList()
    var str_type: String = "1"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVanInventoryBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()
    }

    private fun init() {
        setToolbarTitle("Van Inventory")
        setNavigationView()

        setBrandData()
        setUpBrandRecycler()

        binding.layDelivery.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.lblDaily.setTextColor(getResources().getColor(R.color.black))

        binding.layReturn.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.lblReturn.setTextColor(getResources().getColor(R.color.black))

        binding.layVan.setOnClickListener {
            str_type = "1"
            binding.btnSync.visibility = View.VISIBLE
            binding.lytCategory.visibility = View.VISIBLE
            binding.layVan.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layDelivery.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblVan.setTextColor(getResources().getColor(R.color.white))
            binding.lblDaily.setTextColor(getResources().getColor(R.color.black))

            binding.layReturn.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.lblReturn.setTextColor(getResources().getColor(R.color.black))

            binding.rvList.visibility = View.VISIBLE
            binding.rvDeliveryList.visibility = View.GONE
            binding.rvListReturn.visibility = View.GONE

            binding.laySelect.visibility = View.GONE
            allItemList = ArrayList()
            allItemList = db!!.getAllVanStockItem()

            brandItemList = ArrayList()
            brandItemList = getBrandItem(selectCatId)
            setAdapter()

        }

        binding.btnSync.visibility = View.GONE
        binding.btnSync.setOnClickListener {
            callDeliveryStock()
        }

        binding.layDelivery.setOnClickListener {
            str_type = "2"
            binding.btnSync.visibility = View.VISIBLE
            binding.lytCategory.visibility = View.VISIBLE
            binding.layDelivery.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layVan.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.white))
            binding.lblVan.setTextColor(getResources().getColor(R.color.black))

            binding.layReturn.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.lblReturn.setTextColor(getResources().getColor(R.color.black))

            binding.rvList.visibility = View.VISIBLE
            binding.rvDeliveryList.visibility = View.GONE
            binding.rvListReturn.visibility = View.GONE
            binding.laySelect.visibility = View.GONE

            allItemList = ArrayList()
            allItemList = db!!.getAllDeliveryVanStockItem()

            brandItemList = ArrayList()
            brandItemList = getBrandItem(selectCatId)
            setAdapter()


        }

        binding.layReturn.setOnClickListener {
            goodReturn()
        }

        binding.layGoodReturn.setOnClickListener {
            goodReturn()
        }

        binding.layBedReturn.setOnClickListener {
            binding.btnSync.visibility = View.GONE
            binding.layDelivery.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layVan.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
            binding.lblVan.setTextColor(getResources().getColor(R.color.black))

            binding.layReturn.setBackgroundResource(R.drawable.bg_graph_button)
            binding.lblReturn.setTextColor(getResources().getColor(R.color.white))

            binding.rvList.visibility = View.VISIBLE
            binding.rvDeliveryList.visibility = View.GONE
            binding.laySelect.visibility = View.VISIBLE

            allItemListReturn = ArrayList()
            allItemListReturn.clear()
            allItemListReturn = db!!.getAllReturnItemVan("2")

            binding.layGoodReturn.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.lblGood.setTextColor(getResources().getColor(R.color.black))

            binding.layBedReturn.setBackgroundResource(R.drawable.bg_graph_button)
            binding.lblBadReturn.setTextColor(getResources().getColor(R.color.white))
            allItemList.clear()


            // Group by category
            val groupedByCategory = allItemListReturn.groupBy { it.itemName }

            // Sort within each category by name or value, or any other attribute
            val sortedByCategory = groupedByCategory.mapValues { entry ->
                entry.value.sortedBy { it.itemName }
            }

            // To print the sorted list category-wise
            // To print the sorted list category-wise
            sortedByCategory.forEach { (category, items) ->
                println("Category: $category")
                var totalHeight = 0
                var item_size = 0
                items.forEach {
                    println("  ${it.itemName}")
                    println("  ${it.itemQty}")

                    /*    totalHeight += it.itemQty!!.toInt()
                        it.itemQty = totalHeight.toString()*/


                    if (it.itemUOMId == "3") {
                        //item_size=it.itemQty!!.toInt()*it.itemDisplayUPC!!.toInt()
                        totalHeight += it.itemQty!!.toInt()
                        it.itemQty = totalHeight.toString()
                    } else {
                        item_size = it.itemQty!!.toInt() * it.itemDisplayUPC!!.toInt()
                        totalHeight += item_size
                        it.itemQty = totalHeight.toString()
                    }

                    if (allItemList.contains(it)) {

                    } else {
                        try {
                            allItemList.removeAll(items)
                        } catch (e: Exception) {

                        }
                        allItemList.add(it)
                    }


                }
            }


            // Group by name and sum heights
            val mergedByName = allItemListReturn.groupBy { it.itemName }
                .mapValues { entry ->
                    val totalHeight = entry.value.sumOf { it.itemQty!!.toDouble() }
                    //  Person(entry.key, totalHeight)
                }
                .values

            mergedByName.forEach {

                println(it)
            }

            brandItemList = ArrayList()
            brandItemList = allItemList

            setAdapterReturn()


        }

        str_type = "1"
        binding.btnSync.visibility = View.VISIBLE
        binding.lytCategory.visibility = View.VISIBLE
        binding.layVan.setBackgroundResource(R.drawable.bg_graph_button)
        binding.layDelivery.setBackgroundResource(R.drawable.bg_graph_rect_full)

        binding.lblVan.setTextColor(getResources().getColor(R.color.white))
        binding.lblDaily.setTextColor(getResources().getColor(R.color.black))

        binding.layReturn.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.lblReturn.setTextColor(getResources().getColor(R.color.black))

        binding.rvList.visibility = View.VISIBLE
        binding.rvDeliveryList.visibility = View.GONE
        binding.rvListReturn.visibility = View.GONE

        binding.laySelect.visibility = View.GONE
        allItemList = ArrayList()
        allItemList = db!!.getAllVanStockItem()

        brandItemList = ArrayList()
        brandItemList = getBrandItem(selectCatId)
        setAdapter()

    }

    fun groupAndCalculateTotals(items: List<Item>): MutableMap<String, Pair<Int, List<Item>>> {
        val groupedMap = items.groupBy { it.itemName }
        val result = mutableMapOf<String, Pair<Int, List<Item>>>()

        for ((category, itemList) in groupedMap) {
            val totalQuantity = itemList.sumBy { it.itemQty!!.toInt() }
            result[category!!] = Pair(totalQuantity, itemList)
        }

        return result
    }

    fun goodReturn() {
        binding.btnSync.visibility = View.GONE
        binding.layDelivery.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.layVan.setBackgroundResource(R.drawable.bg_graph_rect_full)

        binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
        binding.lblVan.setTextColor(getResources().getColor(R.color.black))

        binding.layReturn.setBackgroundResource(R.drawable.bg_graph_button)
        binding.lblReturn.setTextColor(getResources().getColor(R.color.white))

        binding.rvList.visibility = View.VISIBLE
        binding.rvDeliveryList.visibility = View.GONE
        binding.laySelect.visibility = View.VISIBLE

        allItemListReturn = ArrayList()
        allItemListReturn.clear()
        allItemList.clear()
        allItemListReturn = db!!.getAllReturnVanInventory()

        binding.layGoodReturn.setBackgroundResource(R.drawable.bg_graph_button)
        binding.lblGood.setTextColor(getResources().getColor(R.color.white))

        binding.layBedReturn.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.lblBadReturn.setTextColor(getResources().getColor(R.color.black))


        // Group by category
        val groupedByCategory = allItemListReturn.groupBy { it.itemName }

        // Sort within each category by name or value, or any other attribute
        val sortedByCategory = groupedByCategory.mapValues { entry ->
            entry.value.sortedBy { it.itemName }
        }

        // To print the sorted list category-wise
        sortedByCategory.forEach { (category, items) ->
            println("Category: $category")
            var totalHeight = 0
            var item_size = 0
            items.forEach {
                println("  ${it.itemName}")
                println("  ${it.itemUOMId}")
                /*  val totalHeight = items.sumOf { it.itemQty!!.toInt() }*/


                if (it.itemUOMId == "3") {
                    totalHeight += it.itemQty!!.toInt()
                    it.itemQty = totalHeight.toString()
                } else {
                    item_size = it.itemQty!!.toInt() * it.itemDisplayUPC!!.toInt()
                    totalHeight += item_size
                    it.itemQty = totalHeight.toString()
                }


                if (allItemList.contains(it)) {

                } else {
                    try {
                        allItemList.removeAll(items)
                    } catch (e: Exception) {

                    }
                    allItemList.add(it)
                }


            }
        }

        // Group by name and sum heights
        val mergedByName = allItemListReturn.groupBy { it.itemName }
            .mapValues { entry ->
                val totalHeight = entry.value.sumOf { it.itemQty!!.toDouble() }
                //  Person(entry.key, totalHeight)
            }
            .values

        mergedByName.forEach {

            println(it)
        }


        brandItemList = ArrayList()
        brandItemList = allItemList

        setAdapterReturn()
    }

    fun setBrandData() {
        allBrand = ArrayList()
        allBrand = db!!.getAllBrand()
        if (allBrand.isNotEmpty()) {
            allBrand[0].isClick = "1"
            selectCatId = allBrand[0].brandId.toString()
        }
    }

    fun setAdapter() {
        brandItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName!!.compareTo(o2!!.itemName!!) })
        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = object : CommonAdapter<Item>(brandItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemVanstockBinding) {
                    val mItem = brandItemList!![position]

                    (holder.binding as RowItemVanstockBinding).item = mItem

                    if (mItem.itemName != null) {
                        (holder.binding as RowItemVanstockBinding).tvText.setText(
                            mItem.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemVanstockBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                me,
                                "300"
                            )
                        )
                    }
                    var qty =
                        Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()

                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility = View.GONE

                    try {
                        var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                            View.VISIBLE
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain


                    } catch (e: Exception) {
                        var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                            View.VISIBLE
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain

                    }

                    var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()


                    try {
                        if (str_type == "3") {
                            if (mItem.itemIsReSale == "1") {
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                                    View.VISIBLE
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                                    "Good Return"
                            } else {
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                                    View.VISIBLE
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                                    "Bad Return"
                            }
                        } else {
                            (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                                View.GONE
                        }
                    } catch (e: Exception) {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                            View.GONE
                    }
                    /* if (mItem.itemUOMId.toString() == mItem.itemDisplayUnitId.toString()) {
                         (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                             mItem.itemDisplayUnitName.toString() + " : " + mItem.itemQty!!
                     } else {
                         var qty =
                             Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                         var displayQty = qty.toInt()
                         var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()

                         if (totalBaseQty == mItem.itemQty!!.toDouble()) {
                             *//*  (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                  mItem.itemDisplayUnitName.toString() + " : " + displayQty*//*
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemUOMName.toString() + " : " + totalBaseQty
                        } else {
                            var remain = mItem.itemQty!!.toDouble() - totalBaseQty
                            var totalqty= totalBaseQty+remain
                            *//* (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                 mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain*//*

                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemUOMName + " : " + totalqty
                        }
                    }
*/
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_vanstock
            }
        }

        binding.rvList.adapter = mAdapter
    }


    fun setReturnAdapter() {
        brandItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName!!.compareTo(o2!!.itemName!!) })
        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = object : CommonAdapter<Item>(brandItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemVanstockBinding) {
                    val mItem = brandItemList!![position]

                    (holder.binding as RowItemVanstockBinding).item = mItem

                    if (mItem.itemName != null) {
                        (holder.binding as RowItemVanstockBinding).tvText.setText(
                            mItem.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemVanstockBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                me,
                                "300"
                            )
                        )
                    }
                    var qty =
                        Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()



                    try {
                        var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                            View.VISIBLE
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain


                    } catch (e: Exception) {
                        var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                            View.VISIBLE
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain

                    }

                    var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()


                    try {
                        if (str_type == "3") {
                            if (mItem.itemIsReSale == "1") {
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                                    View.VISIBLE
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                                    "Good Return"
                            } else {
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                                    View.VISIBLE
                                (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                                    "Bad Return"
                            }
                        } else {
                            (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                                View.GONE
                        }
                    } catch (e: Exception) {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                            View.GONE
                    }
                    /* if (mItem.itemUOMId.toString() == mItem.itemDisplayUnitId.toString()) {
                         (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                             mItem.itemDisplayUnitName.toString() + " : " + mItem.itemQty!!
                     } else {
                         var qty =
                             Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                         var displayQty = qty.toInt()
                         var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()

                         if (totalBaseQty == mItem.itemQty!!.toDouble()) {
                             *//*  (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                  mItem.itemDisplayUnitName.toString() + " : " + displayQty*//*
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemUOMName.toString() + " : " + totalBaseQty
                        } else {
                            var remain = mItem.itemQty!!.toDouble() - totalBaseQty
                            var totalqty= totalBaseQty+remain
                            *//* (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                 mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain*//*

                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemUOMName + " : " + totalqty
                        }
                    }
*/
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_vanstock
            }
        }

        binding.rvList.adapter = mAdapter
    }

    fun setAdapterReturn() {
        brandItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName!!.compareTo(o2!!.itemName!!) })
        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = object : CommonAdapter<Item>(brandItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemVanstockBinding) {
                    val mItem = brandItemList!![position]

                    (holder.binding as RowItemVanstockBinding).item = mItem

                    if (mItem.itemName != null) {
                        (holder.binding as RowItemVanstockBinding).tvText.setText(
                            mItem.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemVanstockBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                me,
                                "300"
                            )
                        )
                    }
                    var qty =
                        Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()

                    var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                        View.VISIBLE

                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility = View.GONE
                    if (mItem.itemIsReSale == "1") {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                            "Good Return"
                    } else {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                            "Bad Return"
                    }

                    if (remain == 0) {
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemUOMName.toString() + " : " + displayQty
                    } else {
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + "Pcs" + " : " + remain
                    }

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_vanstock
            }
        }

        binding.rvList.adapter = mAdapter
    }

    fun setAdapterReturn1() {
        brandItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName!!.compareTo(o2!!.itemName!!) })
        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = object : CommonAdapter<Item>(brandItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemVanstockBinding) {
                    val mItem = brandItemList!![position]

                    (holder.binding as RowItemVanstockBinding).item = mItem

                    if (mItem.itemName != null) {
                        (holder.binding as RowItemVanstockBinding).tvText.setText(
                            mItem.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemVanstockBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                me,
                                "300"
                            )
                        )
                    }
                    var qty =
                        Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()


                    var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                        View.VISIBLE
                    System.out.println("return1--> " + mItem.itemUOMName + " Name" + mItem.itemName)
                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility = View.GONE
                    if (mItem.itemIsReSale == "1") {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                            "Good Return"
                    } else {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                            "Bad Return"
                    }

                    /*if (remain == 0) {
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty
                    } else {
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + "Pcs" + " : " + remain
                    }*/

                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility = View.GONE
                    System.out.println("abc-->" + mItem.itemUOMId.toString() + "->" + mItem.itemDisplayUnitId.toString())

                    if (mItem.itemUOMId.toString() == mItem.itemDisplayUnitId.toString()) {
                        /*var qty =
                            Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                        var displayQty = qty.toInt()
                        var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()

                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + totalBaseQty!!*/

                        if (remain == 0) {
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemDisplayUnitName.toString() + " : " + displayQty
                        } else {
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + "Pcs" + " : " + remain
                        }
                    } else {
                        /*var qty =
                            Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                        var displayQty = qty.toInt()
                        var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()*/

                        var mAvailableQty = mItem.itemQty!!.toString()
                        var mLowerUOM = db!!.getItemLowerUOM(mItem.itemId.toString())

                        var mUPC = db!!.getItemUOMUPC(
                            mItem.itemId.toString(), "1"
                        )
                        var totalBaseQty = 0
                        var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                        var displayQty = qty.toInt()
                        System.out.println("qty-->" + displayQty)
                        if (mUPC.toInt() <= displayQty.toInt()) {
                            //totalBaseQty = displayQty - mUPC.toInt()
                            totalBaseQty = displayQty / mUPC.toInt()

                            System.out.println("totalBaseQty-->" + totalBaseQty)

                            var remain = displayQty - mUPC.toInt()
                            System.out.println("totalBaseQty1-->" + remain)
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                db!!.getItemUOMName(
                                    mItem.itemId.toString(), "1"
                                ) + " : $totalBaseQty " + " | " + db!!.getItemUOMName(
                                    mItem.itemId.toString(), mLowerUOM
                                ) + " : " + remain
                        } else {
                            totalBaseQty = displayQty * mUPC.toInt()

                            var remain = mAvailableQty.toDouble() - totalBaseQty
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                db!!.getItemUOMName(
                                    mItem.itemId.toString(), "1"
                                ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                    mItem.itemId.toString(), mLowerUOM
                                ) + " : " + remain
                        }


                        /* if (totalBaseQty == mItem.itemQty!!.toDouble()) {
                             *//*  (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                  mItem.itemDisplayUnitName.toString() + " : " + displayQty*//*
                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemUOMName.toString() + " : " + totalBaseQty
                        } else {
                            var remain = mItem.itemQty!!.toDouble() - totalBaseQty
                            var totalqty= totalBaseQty+remain
                            *//* (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                 mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + mItem.itemUOMName + " : " + remain*//*

                            (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                                mItem.itemUOMName + " : " + totalqty
                        }*/
                    }

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_vanstock
            }
        }

        binding.rvList.adapter = mAdapter
    }

    private fun setUpBrandRecycler() {
        binding!!.rvBrand.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        mBrandAdapter = object : CommonAdapter<Brand>(allBrand!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemCategoryBinding) {
                    val mData = allBrand!![position]
                    (holder.binding as RowItemCategoryBinding).tvCategory.setText(
                        mData.name
                    )
                    if (mData.isClick.equals("1")) {
                        (holder.binding as RowItemCategoryBinding).tvCategory.setBackgroundResource(
                            R.drawable.rounded_rect_blue_capsule
                        )
                        (holder.binding as RowItemCategoryBinding).tvCategory.setTextColor(
                            Color.parseColor(
                                "#FFFFFF"
                            )
                        )
                    } else {
                        (holder.binding as RowItemCategoryBinding).tvCategory.setBackgroundResource(
                            R.drawable.rounded_rect_white_capsule
                        )
                        (holder.binding as RowItemCategoryBinding).tvCategory.setTextColor(
                            Color.parseColor(
                                "#000000"
                            )
                        )
                    }
                    (holder.binding as RowItemCategoryBinding).tvCategory.setOnClickListener(View.OnClickListener {
                        allBrand!![position].isClick = "1"
                        allBrand!![catPosition].isClick = "0"
                        catPosition = position
                        notifyDataSetChanged()
                        selectCatId = allBrand!![catPosition].brandId.toString()

                        brandItemList = ArrayList()
                        brandItemList = getBrandItem(selectCatId)
                        setAdapter()

                    })

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_category
            }
        }

        binding!!.rvBrand.adapter = mBrandAdapter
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

    override fun onItemsClick(position: Int, tag: String) {
        TODO("Not yet implemented")
    }

    private fun callDeliveryStock() {
        showOnlyProgressDialog()
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        val jObj = JsonObject()

        jObj.addProperty("salesman", mSalesmanId.toString())
        System.out.println("Growth-->" + jObj.toString())


        ApiClient.getClient(this)
            .getDeliveryStock(jObj)
            .enqueue(object :
                Callback<DeliveryStockData> {
                override fun onResponse(
                    call: Call<DeliveryStockData>,
                    response: Response<DeliveryStockData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        db!!.deleteVanItem()
                        db!!.insertDeliveryStockItem(response.body()!!.data)


                    }
                    dismissDialog()
                    // getComplaintCall()
                    allItemList = ArrayList()
                    allItemList = db!!.getAllDeliveryVanStockItem()

                    brandItemList = ArrayList()
                    brandItemList = getBrandItem(selectCatId)
                    setAdapter()
                }

                override fun onFailure(call: Call<DeliveryStockData>, error: Throwable) {
                    // Fail to Post
                    dismissDialog()
                    // getComplaintCall()

                }
            })
    }
}