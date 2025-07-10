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
import com.elitesoft.salessystem.adapter.StockRequestAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivitySalesBinding
import com.elitesoft.salessystem.databinding.RowItemCategoryBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

class SalesDraftActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivitySalesBinding
    var orderItemList: ArrayList<ItemData.Data> = ArrayList()
    var allItemList: ArrayList<ItemData.Data> = ArrayList()
    var allDraftItem: ArrayList<Item> = ArrayList()
    var allBrand: ArrayList<Brand> = ArrayList()
    var allDraftItemList: ArrayList<ItemData.Data> = ArrayList()
    private var mBrandAdapter: CommonAdapter<Brand>? = null
    var catPosition = 0
    var selectCatId = ""
    var brandItemList: ArrayList<ItemData.Data>? = ArrayList()
    var itemBrandPositionId = 0
    var itemPositionId = 0
    var itemPosition = -1
    var itemBrandPosition = -1
    var mAdapter: StockRequestAdapter? = null
    private val intentCode = 100

    var customerCode: String = ""
    var customerCatId: String = ""
    var mCustomer: CustomerData.Data? = null
    var mInvoiceNo: String = ""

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
        setToolbarTitle("Sales")

        customerCode = intent.getStringExtra("customerCode").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        //System.out.println("Cust--> "+mCustomer!!.customer_category_id)
        customerCatId = mCustomer!!.customer_category_id
        mInvoiceNo = intent.getStringExtra("orderNo").toString()

        allItemList = db!!.getAllVanStockSaleItem()
        allDraftItem = db!!.getAllInvoiceDraftItem(mInvoiceNo)
        val selectUomList: ArrayList<UomData> = ArrayList()
        for (i in allItemList.indices) {
            val item = allItemList[i]
            for (alldraft in allDraftItem) {
                if (item.itemId.toString() == alldraft.itemId.toString()) {
                    Log.d("Price", alldraft.itemPrice ?: "0")
                    Log.d("itemUOMUPC", alldraft.itemUOMUPC ?: "0")


                    val uomData = UomData(
                        item.itemId.toString(),
                        item.itemCode.orEmpty(),
                        item.itemName,
                        alldraft.itemUOMId.orEmpty(),
                        alldraft.itemUOMName.orEmpty(),
                        alldraft.itemUOMUPC.orEmpty(),
                        alldraft.itemQty.orEmpty(),
                        alldraft.itemPrice.orEmpty(),
                        alldraft.total.orEmpty(),
                        "",
                        discountAmt = "0",
                        netAmt = "0",
                        vatAmt = "0",
                        totalAmt = alldraft.total.orEmpty(),
                        promotion_Id = "",
                        discount_Id = "",
                        ""
                    )

                    val currentUOM = item.itemSelectUOM ?: emptyList()
                    val updatedUOMList = arrayListOf(uomData)

                    if (currentUOM.isNotEmpty() && currentUOM[0].itemId == alldraft.itemId.toString()) {
                        item.itemSelectUOM = updatedUOMList
                    } else if (currentUOM.isEmpty()) {
                        item.itemSelectUOM = updatedUOMList
                    }

                    Log.d("ppp", item.itemSelectUOM.toString())
                    break
                }
            }
        }


        setBrandData()
        setUpBrandRecycler()


        brandItemList = ArrayList()
        brandItemList = getBrandItem(selectCatId)
        setAdapter()

        binding.txtPrice.setText(
            "0 " +
                    Utils.getCurrency(this!!)
        )
        calculateOrderPrice()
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


var flag=0
            for (order_in in orderItemList) {
                var uomLowerQty = "0"
                for (qty in order_in.itemSelectUOM) {

                    if (qty.uomId == db!!.getItemLowerUOM(qty!!.itemId.toString())) {
                        uomLowerQty = qty.uomQty.toString()
                    } else {
                        var mUPC =
                            db!!.getItemUOMUPC(qty.itemId.toString(), qty.uomId.toString())

                        uomLowerQty =
                            Utils.getUOMLowerQty(mUPC, qty.uomQty.toString())
                    }
                    var existLowerQty = getExistUOMQTY()
                    var totalUOMQty = uomLowerQty.toDouble() + existLowerQty
                    var mAvailableQty = db!!.getItemVanQty(qty!!.itemId.toString(), "Remaining")


                    if (uomLowerQty.toDouble() > mAvailableQty.toDouble()) {
                        flag=1

                    }
                }
            }

            if (flag==1){
                Toast.makeText(
                    this,
                    "Some item inventory not in stock!",
                    Toast.LENGTH_SHORT
                )
                    .show()
            }else {
                if (orderItemList!!.isNotEmpty()) {
                    startActivity(Intent(this, OrderConfirmActivity::class.java).apply {
                        this.putExtra("orderItemList", Gson().toJson(orderItemList))
                        this.putExtra("Type", "Sale")
                        this.putExtra("customerCode", customerCode)
                        this.putExtra("orderNo", mInvoiceNo)
                        this.putExtra("invoiceType", "Draft")
                    })
                } else {
                    Toast.makeText(this, "Please Add Item!", Toast.LENGTH_SHORT).show()
                }
            }

        }

    }

    private fun getExistUOMQTY(): Double {

        var totalQty = 0.0
        for (order_in in orderItemList) {
            for (mUOM in order_in.itemSelectUOM) {
                var mUPC =
                    db!!.getItemUOMUPC(mUOM.itemId.toString(), mUOM.uomId.toString())

                totalQty += Utils.getUOMLowerQty(mUPC, mUOM.uomQty).toDouble()
            }
        }

        return totalQty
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
                arrMItem.add(i)
            }
        }
        return arrMItem
    }

    fun setAdapter() {

        brandItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName.compareTo(o2!!.itemName) })

        mAdapter = StockRequestAdapter(this, brandItemList!!, "Sales")
        binding.rvList.adapter = mAdapter
    }

    override fun onItemsClick(position: Int, tag: String) {
        itemBrandPosition = getBrandItemPosition(position)
        itemPosition = getItemPosition(position)

        startActivityForResult(
            Intent(this@SalesDraftActivity, InputOrderQtyDialogActivity::class.java).apply {
                this.putExtra("item_code", brandItemList!![itemBrandPosition].itemCode)
                this.putExtra(
                    "uom_list",
                    Gson().toJson(brandItemList!![itemBrandPosition].itemSelectUOM)
                )
                this.putExtra("cust_cat_id", customerCatId)
                this.putExtra("type", "Sale")
            },
            intentCode
        )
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
                } catch (e: Exception) {

                }


                mAdapter!!.notifyDataSetChanged()
                calculateOrderPrice()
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

}