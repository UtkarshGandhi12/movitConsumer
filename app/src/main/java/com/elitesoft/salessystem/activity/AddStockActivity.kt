package com.elitesoft.salessystem.activity

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.adapter.FocusableStockAdapter
import com.elitesoft.salessystem.adapter.StockRequestAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityAddStockBinding
import com.elitesoft.salessystem.databinding.RowItemCategoryBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.Exception
import java.lang.reflect.Type
import java.util.*
import kotlin.collections.ArrayList

class AddStockActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityAddStockBinding
    var orderItemList: ArrayList<ItemData.Data> = ArrayList()
    var orderItemListIsFocus: ArrayList<ItemData.Data> = ArrayList()
    var orderItemListIsFocusName: ArrayList<String> = ArrayList()
    var allItemList: ArrayList<ItemData.Data> = ArrayList()
    var allItemList_focus: ArrayList<ItemData.Data> = ArrayList()
    var allItemList_focus_compare: ArrayList<ItemData.Data> = ArrayList()
    var allBrand: ArrayList<Brand> = ArrayList()
    private var mBrandAdapter: CommonAdapter<Brand>? = null
    var catPosition = 0
    var selectCatId = ""
    var brandItemList: ArrayList<ItemData.Data>? = ArrayList()
    var mType: String = ""
    var itemBrandPositionId = 0
    var itemPositionId = 0
    var itemPosition = -1
    var itemBrandPosition = -1
    private val intentCode = 100
    var mAdapter: StockRequestAdapter? = null
    var customerCode = ""

    var customerCatId: String = ""
    var mCustomer: CustomerData.Data? = null

    companion object {
        var isOrderCreated = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddStockBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()

    }

    private fun init() {

        mType = intent.getStringExtra("Type")!!

        if (mType == "Stock") {
            setToolbarTitle("Add Stock")
            navigation_name = "Add Stock"
        } else if (mType == "Order") {
            setToolbarTitle("Add Order")
            navigation_name = "Add Order"
            customerCode = intent.getStringExtra("customerCode").toString()

            mCustomer = db!!.getCustomerDetail(customerCode)

            //System.out.println("Cust--> "+mCustomer!!.customer_category_id)
            customerCatId = mCustomer!!.customer_category_id
        } else if (mType == "Return") {
            setToolbarTitle("Add Return")
            navigation_name = "Add Return"
            customerCode = intent.getStringExtra("customerCode").toString()

            mCustomer = db!!.getCustomerDetail(customerCode)

            //System.out.println("Cust--> "+mCustomer!!.customer_category_id)
            customerCatId = mCustomer!!.customer_category_id
        } else {
            setToolbarTitle("Add Depo Supply")
        }

        if (mType == "Stock") {
            allItemList = db!!.getAllItemWithNonZeroPriceList()
            try {
                allItemList_focus = db!!.getAllItemFocusItem()
            } catch (e: Exception) {

            }
        } else {
            allItemList = db!!.getAllItemList()
        }

        setBrandData()
        setUpBrandRecycler()

        brandItemList = ArrayList()
        brandItemList = getBrandItem(selectCatId)
        setAdapter()
        // setAdapter()
        binding.txtPrice.setText("0 "+
            Utils.getCurrency(this!!)
        )
        binding.btnProceed.setOnClickListener {
            orderItemList!!.clear()
            orderItemListIsFocus!!.clear()
            allItemList_focus_compare.clear()
            orderItemListIsFocusName.clear()

            for (i in allItemList!!) {
                if (i.itemSelectUOM != null) {
                    if (i.itemSelectUOM!!.isNotEmpty()) {
                        orderItemList!!.add(i)
                        if (i.is_focus == "1") {
                            orderItemListIsFocus.add(i)
                            orderItemListIsFocusName.add(i.itemId.toString())
                        }
                    }

                }
            }


            if (orderItemList!!.isNotEmpty()) {
                if (orderItemListIsFocus.size == allItemList_focus.size) {
                    startActivity(Intent(this, OrderConfirmActivity::class.java).apply {
                        this.putExtra("orderItemList", Gson().toJson(orderItemList))
                        this.putExtra("Type", mType)
                        this.putExtra("customerCode", customerCode)
                    })
                } else {
                    if (mType == "Return" || mType == "Order") {
                        startActivity(Intent(this, OrderConfirmActivity::class.java).apply {
                            this.putExtra("orderItemList", Gson().toJson(orderItemList))
                            this.putExtra("Type", mType)
                            this.putExtra("customerCode", customerCode)
                        })
                    } else {
                        focusableItemDialog()
                    }
                }
            } else {
                Toast.makeText(this, "Please Add Item!", Toast.LENGTH_SHORT).show()
            }

        }
        binding.etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
                mAdapter!!.filter!!.filter(s)
            }
        })
    }

    fun focusableItemDialog() {
        // Inflate the dialog with custom view
        allItemList_focus_compare.clear()

        for (i in allItemList_focus) {
            if (orderItemListIsFocusName.contains(i.itemId.toString())) {

            } else {
                allItemList_focus_compare.add(i)
            }
        }

        val dialogView = layoutInflater.inflate(R.layout.recyclerview_dialog, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = FocusableStockAdapter(allItemList_focus_compare)

        // Build and show the dialog
        AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Do You Want to Add All Focusable Item!")
            .setNegativeButton("No") { dialog, which ->
                // Handle No button click
                startActivity(Intent(this, OrderConfirmActivity::class.java).apply {
                    this.putExtra("orderItemList", Gson().toJson(orderItemList))
                    this.putExtra("Type", mType)
                    this.putExtra("customerCode", customerCode)
                })
            }.setPositiveButton("Yes") { dialog, which ->
                // Handle Yes button click
                dismissDialog()
            }
            .show()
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

        Collections.sort(brandItemList!!, object : Comparator<ItemData.Data> {
            override fun compare(o1: ItemData.Data?, o2: ItemData.Data?): Int {
                return o1!!.itemName.compareTo(o2!!.itemName)
            }
        })

        mAdapter = StockRequestAdapter(this, brandItemList!!, "Add Stock")
        binding.rvList.adapter = mAdapter
    }

    private fun setUpBrandRecycler() {
        binding.rvBrand.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        mBrandAdapter = object : CommonAdapter<Brand>(allBrand!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemCategoryBinding) {
                    val mData = allBrand[position]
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

    private fun getBrandItem(catId: String): ArrayList<ItemData.Data>? {
        val arrMItem = ArrayList<ItemData.Data>()
        for (i in allItemList!!) {
            if (i.brandId.toString() == catId) {
                arrMItem.add(i)
            }
        }
        return arrMItem
    }

    override fun onItemsClick(position: Int, tag: String) {
        itemBrandPosition = getBrandItemPosition(position)
        itemPosition = getItemPosition(position)
        if (mType == "Order") {
            startActivityForResult(
                Intent(this@AddStockActivity, InputOrderQtyDialogActivity::class.java).apply {
                    this.putExtra("item_code", brandItemList!![itemBrandPosition].itemCode)
                    this.putExtra(
                        "uom_list",
                        Gson().toJson(brandItemList!![itemBrandPosition].itemSelectUOM)
                    )
                    this.putExtra("cust_cat_id", customerCatId)
                    this.putExtra("type", mType)
                    this.putExtra("cust_below", mCustomer!!.discount_below_60k)
                    this.putExtra("cust_above", mCustomer!!.discount_above_60k)
                },
                intentCode
            )
        }else{
            startActivityForResult(
                Intent(this@AddStockActivity, InputOrderQtyDialogActivity::class.java).apply {
                    this.putExtra("item_code", brandItemList!![itemBrandPosition].itemCode)
                    this.putExtra(
                        "uom_list",
                        Gson().toJson(brandItemList!![itemBrandPosition].itemSelectUOM)
                    )
                    this.putExtra("cust_cat_id", customerCatId)
                    this.putExtra("type", mType)
                },
                intentCode
            )
        }
    }

    fun getBrandItemPosition(itemId: Int): Int {

        var position = 0
        itemBrandPositionId = itemId
        for (i in brandItemList!!.indices) {
            if (brandItemList!![i].itemId == itemId) {
                position = i
                break
            }
        }
        return position
    }

    fun getItemPosition(itemId: Int): Int {

        var position = 0
        itemPositionId = itemId
        for (i in allItemList!!.indices) {
            if (allItemList!![i].itemId == itemId) {
                position = i
                break
            }
        }
        return position
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == intentCode) {
            if (resultCode == Activity.RESULT_OK) {

                allItemList!![itemPosition].itemSelectUOM = emptyList()
                brandItemList!![itemBrandPosition].itemSelectUOM = emptyList()

                val strObj = data!!.getStringExtra("uomList")
                val listOfUomType: Type =
                    object : TypeToken<List<UomData?>?>() {}.type

                var mList =
                    Gson().fromJson(strObj, listOfUomType) as ArrayList<UomData>
                Log.e("dataoum", Gson().toJson(strObj))
                try {
                    for (itm in allItemList!!.indices) {
                        if (itemPositionId == allItemList!![itm].itemId) {
                            if (mList[0].uomQty == "0") {
                                allItemList!![itm].itemSelectUOM = emptyList()
                            } else {
                                allItemList!![itm].itemSelectUOM = mList
                            }
                            break
                        }
                    }

                    for (itm in brandItemList!!.indices) {
                        if (itemBrandPositionId == brandItemList!![itm].itemId) {
                            if (mList[0].uomQty == "0") {
                                brandItemList!![itm].itemSelectUOM = emptyList()
                            } else {
                                brandItemList!![itm].itemSelectUOM = mList
                            }
                            break
                        }
                    }

                    mAdapter!!.notifyDataSetChanged()
                    calculateOrderPrice()
                } catch (e: Exception) {
                    e.toString()
                    mAdapter!!.notifyDataSetChanged()
                    calculateOrderPrice()
                }

            }
        }
    }

    private fun calculateOrderPrice() {
        var mTotalAmt = 0F
        for (i in allItemList!!) {
            for (j in i.itemSelectUOM!!) {
                var grossPrice = Utils.twoDigit((j!!.uomQty.toFloat() * j!!.uomPrice.toFloat()))
                mTotalAmt = mTotalAmt.plus(Utils.twoDigit(grossPrice))
            }
        }

        binding.txtPrice.setText(
            Utils.getCurrency(this!!) + " " + Utils.getCurrencyFormate(
                this!!,
                mTotalAmt.toFloat()
            )
        )
    }

    override fun onResume() {
        super.onResume()

        if (isOrderCreated) {
            isOrderCreated = false
            finish()
        }

    }

    /* override fun onBackPressed() {
         super.onBackPressed()
         if(allItemList.isNotEmpty()){
             System.out.println("check-->")
             Utils.displayAlert(this,"Are you sure you want to go back.")
         }

     }*/


    override fun onBackPressed() {

        if (allItemList.isNotEmpty()) {
            /*  displayAlertBack(this,"Are you sure you want to go back.")*/
            val alertDialogBuilder = AlertDialog.Builder(this)
            alertDialogBuilder.setTitle("Alert")
                .setMessage("Are you sure you want to go back.")
                .setCancelable(false)
                .setPositiveButton("Yes") { dialog, which ->
                    dialog.dismiss()
                    super.onBackPressed()

                }
                .setNegativeButton("NO") { dialog, which ->
                    dialog.dismiss()
                }
            // create alert dialog
            val alertDialog = alertDialogBuilder.create()
            // show it
            alertDialog.show()
        } else {
            super.onBackPressed()
        }
    }


    fun displayAlertBack(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
            }
            .setNegativeButton("NO") { dialog, which ->
                dialog.dismiss()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }
}