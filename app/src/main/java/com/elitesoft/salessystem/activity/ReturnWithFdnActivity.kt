package com.elitesoft.salessystem.activity

import android.app.Activity
import android.app.AlertDialog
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
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.adapter.ReturnwithFdnAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivitySalesBinding
import com.elitesoft.salessystem.databinding.RowItemCategoryBinding
import com.elitesoft.salessystem.interfaces.OnItemRettunClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.ReturnWithFdn
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type

class ReturnWithFdnActivity : BaseActivity(), OnItemRettunClickListener {

    lateinit var binding: ActivitySalesBinding
    var orderItemList: ArrayList<ItemData.Data> = ArrayList()
    var allItemList: ArrayList<ItemData.Data> = ArrayList()
    var allItemListTemp: ArrayList<ItemData.Data> = ArrayList()
    var allDraftItem: ArrayList<Item> = ArrayList()
    var allBrand: ArrayList<Brand> = ArrayList()
    var allDraftItemList: ArrayList<ItemData.Data> = ArrayList()
    private var mBrandAdapter: CommonAdapter<Brand>? = null
    var catPosition = 0
    var selectCatId = ""
    var brandItemList: ArrayList<ItemData.Data>? = ArrayList()
    var brandItemListTemp: ArrayList<ItemData.Data>? = ArrayList()
    var itemBrandPositionId = 0
    var itemPositionId = 0
    var itemPosition = -1
    var itemBrandPosition = -1
    var mAdapter: ReturnwithFdnAdapter? = null
    private val intentCode = 100

    var customerCode: String = ""
    var customerCatId: String = ""
    var mCustomer: CustomerData.Data? = null

    // var mInvoiceNo: String = ""
    var str_fdn: String = ""
    var allReturnWithFdn: ArrayList<ReturnWithFdn.Data> = ArrayList()
    var allReturnWithFdnHeader: ArrayList<ReturnWithFdn.Header> = ArrayList()

    companion object {
        var isOrderCreated = false
        var orderCount = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Add Return")

        customerCode = intent.getStringExtra("customerCode").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)
        str_fdn = intent.getStringExtra("FDN").toString()

        //System.out.println("Cust--> "+mCustomer!!.customer_category_id)
        customerCatId = mCustomer!!.customer_category_id
        // mInvoiceNo = intent.getStringExtra("orderNo").toString()


        // allDraftItem = db!!.getAllFDNRetrun(str_fdn)


        callReturnWithFDN()

        /* setBrandData()
         setUpBrandRecycler()


         brandItemList = ArrayList()
         brandItemList = getBrandItem(selectCatId)
         setAdapter()*/

        binding.txtPrice.setText(
            "0 " +
                    Utils.getCurrency(this!!)
        )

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


        binding.btnProceed.setOnClickListener {

            orderItemList!!.clear()

            for (i in allItemList!!) {
                if (i.itemSelectUOM != null) {
                    if (i.itemSelectUOM!!.isNotEmpty()) {
                        orderItemList!!.add(i)
                    }
                }
            }

            if (orderItemList!!.isNotEmpty()) {
                startActivity(Intent(this, OrderConfirmActivity::class.java).apply {
                    this.putExtra("orderItemList", Gson().toJson(orderItemList))
                    this.putExtra("Type", "Return")
                    this.putExtra("customerCode", customerCode)
                    this.putExtra("returnType", "ReturnFDN")
                    this.putExtra("invoiceReturnId", allReturnWithFdnHeader.get(0).id.toString())
                })
            } else {
                Toast.makeText(this, "Please Add Item!", Toast.LENGTH_SHORT).show()
            }
        }

    }

    fun setBrandData() {
        allBrand = ArrayList()
        allBrand = db!!.getAllBrand()
        if (allBrand.isNotEmpty()) {
            allBrand[0].isClick = "1"
            selectCatId = allBrand[0].brandId.toString()
        }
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

    private fun getBrandItem(catId: String): ArrayList<ItemData.Data>? {
        val arrMItem = ArrayList<ItemData.Data>()
        for (i in allItemList!!) {
            if (i.brandId.toString() == catId) {
                i.uom_id=i.itemSelectUOM.get(0).uomId.toInt()
                arrMItem.add(i)
            }
        }
        return arrMItem
    }

    fun setAdapter() {

        brandItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName.compareTo(o2!!.itemName) })

        mAdapter = ReturnwithFdnAdapter(this, brandItemList!!, "Add Stock")
        binding.rvList.adapter = mAdapter

        calculateOrderPrice()
    }

    var mSelectUOMList: ArrayList<UomData> = ArrayList()
    var mUomId:String=""
    override fun onItemsClick(position: Int, tag: String,uomId: String) {


        val listOfUomType: Type = object : TypeToken<List<UomData?>?>() {}.type

        mSelectUOMList!!.addAll(0, Gson().fromJson(tag, listOfUomType))
        itemBrandPosition = getBrandItemPosition(position,uomId)
        itemPosition = getItemPosition(position,uomId)
        mUomId=uomId

        System.out.println("itemPosition--> "+itemPosition)
        System.out.println("itemBrandPosition--> "+itemBrandPosition)

        startActivityForResult(
            Intent(this@ReturnWithFdnActivity, InputOrderQtyDialogActivity::class.java).apply {
                this.putExtra("item_code", brandItemList!![itemBrandPosition].itemCode)
                this.putExtra(
                    "uom_list",
                    Gson().toJson(brandItemList!![itemBrandPosition].itemSelectUOM)
                )
                this.putExtra("cust_cat_id", customerCatId)
                this.putExtra("type", "ReturnFdn")
                this.putExtra("invoice", str_fdn)
                this.putExtra("uom_id", uomId)
            },
            intentCode
        )
    }

    fun getBrandItemPosition(itemId: Int, uomId: String): Int {

        var position = 0
        itemBrandPositionId = itemId
        for (i in brandItemList!!.indices) {
          //  if (brandItemList!![i].itemId == itemId) {
            if (brandItemList!![i].uom_id == uomId.toInt() &&brandItemList!![i].itemId == itemId
            ) {

                position = i
                break
            }
        }
        return position
    }

    fun getItemPosition(itemId: Int,uomId: String): Int {

        var position = 0
        itemPositionId = itemId
        for (i in allItemList!!.indices) {
            if (allItemList!![i].itemId == itemId && allItemList!![i].uom_id.toInt() == uomId.toInt()) {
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


              //  System.out.println("itemBrandPosition--> "+itemBrandPosition)

                val strObj = data!!.getStringExtra("uomList")
                val listOfUomType: Type =
                    object : TypeToken<List<UomData?>?>() {}.type

                var mList =
                    Gson().fromJson(strObj, listOfUomType) as ArrayList<UomData>
                Log.e("dataoum", Gson().toJson(strObj))
                try {
                    for (itm in allItemList!!.indices) {
                        if (itemPositionId == allItemList!![itm].itemId&&mUomId==allItemList!![itm].uom_id.toString()) {
                            System.out.println("itemPosition--> "+itemPosition+"-->"+allItemList!![itm].itemId)
                            if (mList[0].uomQty == "0") {
                                allItemList!![itm].itemSelectUOM = emptyList()
                            } else {
                                allItemList!![itm].itemSelectUOM = mList
                            }
                            break
                        }
                    }

                    /*for (itm in brandItemList!!.indices) {
                        if (itemBrandPositionId == brandItemList!![itm].itemId&&mUomId==brandItemList!![itm].uom_id.toString()) {
                            System.out.println("itemBrandPosition--> "+itemBrandPositionId+"-->"+brandItemList!![itm].itemId)
                            if (mList[0].uomQty == "0") {
                                brandItemList!![itm].itemSelectUOM = emptyList()
                            } else {
                                brandItemList!![itm].itemSelectUOM = mList
                            }
                            break
                        }
                    }*/
                } catch (e: Exception) {

                }


                mAdapter!!.notifyDataSetChanged()
                calculateOrderPrice()
            }
        }
    }


    /* var returnCheck: String = ""
     var mSelectUOMList: ArrayList<UomData> = ArrayList()
     override fun onItemsClick(position: Int, tag: String) {
         val listOfUomType: Type = object : TypeToken<List<UomData?>?>() {}.type

         mSelectUOMList!!.addAll(0, Gson().fromJson(tag, listOfUomType))

         // itemBrandPosition = getBrandItemPosition(position)
         itemBrandPosition = getBrandItemPosition(
             mSelectUOMList.get(0).uomId.toInt(),
             mSelectUOMList.get(0).itemId.toInt()
         )
         System.out.println("position--> " + itemBrandPosition)
         returnCheck = tag
         itemPosition = getItemPosition(mSelectUOMList.get(0).uomId.toInt(), position)
         System.out.println("pp-->" + itemPosition)

         startActivityForResult(
             Intent(this@ReturnWithFdnActivity, InputOrderQtyDialogActivity::class.java).apply {
                 this.putExtra("item_code", mSelectUOMList.get(0).itemCode)
                 this.putExtra(
                     "uom_list",
                     tag
                 )
                 this.putExtra("cust_cat_id", customerCatId)
                 this.putExtra("type", "ReturnFdn")
                 this.putExtra("invoice", str_fdn)
             },
             intentCode
         )
     }

     fun getBrandItemPosition(uomId: Int, itemId: Int): Int {

         var position = 0
         itemBrandPositionId = uomId
         for (i in brandItemList!!.indices) {
             if (brandItemList!![i].itemSelectUOM.get(0).uomId.toInt() == uomId && brandItemList!![i].itemSelectUOM.get(
                     0
                 ).itemId.toInt() == itemId
             ) {
                 position = i
                 break
             }
         }
         return position
     }*/

   /* fun getItemPosition(uomId: Int, itemId: Int): Int {

        var position = 0
        itemPositionId = itemId
        for (i in allItemList!!.indices) {
            if (allItemList!![i].itemId == itemId && allItemList!![i].itemSelectUOM.get(0).uomId.toInt() == uomId) {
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

                *//* val listOfUomType1: Type = object : TypeToken<List<UomData?>?>() {}.type
                 mSelectUOMList!!.addAll(0, Gson().fromJson(returnCheck, listOfUomType1))*//*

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
                } catch (e: Exception) {

                }

                mAdapter!!.notifyDataSetChanged()
                calculateOrderPrice()
            }
        }
    }*/

    private fun calculateOrderPrice() {
        var mTotalAmt = 0F
        for (i in allItemList!!) {
            for (j in i.itemSelectUOM!!) {
                var grossPrice = Utils.twoDigit((j!!.uomQty.toFloat() * j!!.uomPrice.toFloat()))
                mTotalAmt = mTotalAmt.plus(Utils.twoDigit(grossPrice))
            }
        }
        binding.txtPrice.setText(mTotalAmt.toString() + " " + Utils.getCurrency(this!!))


    }

    override fun onResume() {
        super.onResume()
        if (isOrderCreated) {
            isOrderCreated = false
            finish()
        }

    }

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

    private fun callReturnWithFDN() {
        showOnlyProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("fdn", str_fdn)
        jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
        jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
        jObj.addProperty("customer_id", mCustomer!!.customerId.toString())
        //jObj.addProperty("customer_id", "73")
        //  jObj.add("route",list)
        System.out.println("Return FDN-->" + jObj.toString())

        ApiClient.getClient(this)
            .getReturnWithFDN(jObj)
            .enqueue(object :
                Callback<ReturnWithFdn> {
                override fun onResponse(
                    call: Call<ReturnWithFdn>,
                    response: Response<ReturnWithFdn>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRouteReturn", "onResponse: ${response.body()}")
                        allReturnWithFdn.clear()
                        allReturnWithFdnHeader.clear()
                        db!!.clearFdnReturnList()
                        if (response.body()!!.data!!.isNotEmpty()) {
                            response!!.body()?.let { db!!.insertReturnWithFdn(it.data, str_fdn) }
                            allReturnWithFdnHeader.add(response.body()!!.header)
                            var response = response.body()!!.data


                            allReturnWithFdn.clear()

                            for (hour_graph in response) {
                                allReturnWithFdn.add(hour_graph)
                            }


                            allItemList = db!!.getAllFDNRetrun1(str_fdn)
                            allItemListTemp = db!!.getAllFDNRetrun1(str_fdn)
                            System.out.println("check->" + allItemList.get(0).itemSelectUOM.get(0))

                            setBrandData()
                            setUpBrandRecycler()


                            brandItemList = ArrayList()
                            brandItemList = getBrandItem(selectCatId)
                            brandItemListTemp = getBrandItem(selectCatId)
                            setAdapter()

                            dismissDialog()
                        } else {
                            dismissDialog()
                            val alertDialogBuilder = AlertDialog.Builder(this@ReturnWithFdnActivity)
                            alertDialogBuilder.setTitle("Alert")
                                .setMessage(response!!.body()!!.message.toString())
                                .setCancelable(false)
                                .setPositiveButton(
                                    "Ok"
                                ) { dialog, which ->
                                    dialog.dismiss()
                                    finish()
                                }
                            // create alert dialog
                            val alertDialog = alertDialogBuilder.create()
                            // show it
                            alertDialog.show()
                        }


                    }
                    //  dismissDialog()


                }

                override fun onFailure(call: Call<ReturnWithFdn>, error: Throwable) {
                    // Fail to Post
                    dismissDialog()

                }
            })
    }

}