package com.elitesoft.salessystem.activity

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.InputDialogUomAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityInputOrderQtyDialogBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.Reason
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.text.DecimalFormat

class InputOrderQtyDialogActivity : Activity(), OnItemClickListener {

    lateinit var binding: ActivityInputOrderQtyDialogBinding
    var mUOMList: List<ItemData.Data.ItemUOM> = ArrayList()
    var spUomList: MutableList<String>? = ArrayList()
    var uomIdList: MutableList<Int>? = ArrayList()
    var arrReason: MutableList<Reason>? = ArrayList()
    var spReasonList: MutableList<String>? = ArrayList()
    var spReasonIdList: MutableList<String>? = ArrayList()
    var arrReturnType: MutableList<Reason>? = ArrayList()
    var spReturnList: MutableList<String>? = ArrayList()
    var spReturnIdList: MutableList<String>? = ArrayList()
    var itemCode: String = ""
    var mInvoiceNo: String = ""
    var mCustCategoryId: String = ""
    var mItem: ItemData.Data? = null
    var mSelectUOMId: String = ""
    var mSelectUOMUPC: String = ""
    var mSelectUOMPrice: String = ""
    var mSelectUOMName: String = ""
    var mSelectUOMList: ArrayList<UomData> = ArrayList()
    var db: DatabaseHandler? = null
    var mType: String = ""
    var mDisplayUnitId: String = ""
    var mAvailableQty: String = ""
    var mReturnTypeId: String = ""
    var reason: String = ""
    var selectedUpmPrice = 0f
    var mPreferenceManager: SharedPreferenceManager? = null
    var str_tag = "no"
    var number: String = ""
    var amount = 0.0
    var customerSegment: String = ""
    var mReturnqty: String = ""
    var mUomId: String = ""

    var discount_above = ""
    var discount_below = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setFinishOnTouchOutside(false)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_input_order_qty_dialog)
        db = DatabaseHandler(this)
        mPreferenceManager = SharedPreferenceManager(this)

        val metrics = resources.displayMetrics
        val screenWidth = (metrics.widthPixels * 0.90).toInt()
        val screenHeight = (metrics.heightPixels * 0.90).toInt()

        window.setLayout(screenWidth, screenHeight)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))


        init()
    }

    private fun init() {

        itemCode = intent.getStringExtra("item_code").toString()
        mType = intent.getStringExtra("type").toString()
        try {
            mInvoiceNo = intent.getStringExtra("invoice").toString()
        } catch (e: Exception) {

        }
        try {
            mCustCategoryId = intent.getStringExtra("cust_cat_id").toString()
        } catch (e: Exception) {

        }

        try {
            discount_below = intent.getStringExtra("cust_below").toString()
            discount_above = intent.getStringExtra("cust_above").toString()
        } catch (e: Exception) {

        }

        if (mType == "Sale") {
            binding.titleQty.visibility = View.VISIBLE
        } else if (mType == "ReturnInvoice") {
            binding.titleQty.visibility = View.VISIBLE
        } else if (mType == "ReturnFdn") {
            binding.titleQty.visibility = View.VISIBLE
            binding.llReturnType.visibility = View.VISIBLE
            binding.llReason.visibility = View.VISIBLE
        } else if (mType == "SampleSale") {
            binding.titleQty.visibility = View.VISIBLE
            binding.titlePrice.visibility = View.GONE
            binding.etPrice.visibility = View.GONE
        } else if (mType == "Return") {
            binding.titleQty.visibility = View.INVISIBLE
            binding.llReturnType.visibility = View.VISIBLE
            binding.llReason.visibility = View.VISIBLE
        } else if (mType == "Stock") {
            binding.titleQty.visibility = View.INVISIBLE
        } else {
            binding.titleQty.visibility = View.INVISIBLE
        }

        arrReturnType = db!!.getAllReturnList()
        if (arrReturnType!!.isNotEmpty()) {
            for (i in arrReturnType!!) {
                if (i != null) {
                    spReturnList!!.add(i.reason!!)
                    spReturnIdList!!.add(i.reasonId!!)
                }
            }
        }

        mItem = db!!.getItemDetail(itemCode)

        val strObj = intent.getStringExtra("uom_list")
        val listOfUomType: Type = object : TypeToken<List<UomData?>?>() {}.type

        mSelectUOMList!!.addAll(0, Gson().fromJson(strObj, listOfUomType))

        if (mType == "ReturnFdn") {
            //mReturnqty=mSelectUOMList!!.get(0).uomQty
            // mUomId=mSelectUOMList!!.get(0).uomId

            // mReturnqty= intent.getStringExtra("qty").toString()
            mUomId = intent.getStringExtra("uom_id").toString()
        }

        binding.txtName.text = mItem!!.itemName
        mUOMList = mItem!!.itemUOM

        if (mUOMList.isNotEmpty()) {
            for (i in mUOMList) {
                if (i != null) {
                    spUomList!!.add(i.name!!)
                    uomIdList!!.add(i.uom_id)
                }
            }
        }

        Log.e(
            "dfj",
            db!!.getItemNewPrice(mItem!!.itemId.toString(), mUOMList!![0].uom_id.toString())
        )

        var cust_degment = db!!.getAllNewPriceCustSegment()

        try {
            customerSegment = cust_degment.get(0).cust_segment!!
        } catch (e: Exception) {
            e.toString()
        }


        if (mType == "Sale" || mType == "ReturnInvoice" || mType == "SampleSale" || mType == "Return" || mType == "Order" || mType == "ReturnFdn") {
            if (mCustCategoryId != "") {
                if (customerSegment.contains(mCustCategoryId)) {
                    number =
                        db!!.getItemNewPrice(
                            mItem!!.itemId.toString(),
                            mUOMList!![0].uom_id.toString()
                        )
                    amount = 0.0
                    if (number.isNotEmpty()) {
                        amount = number.toDouble()
                        selectedUpmPrice = number.toFloat()
                    } else {
                        amount = mUOMList!![0].price.toDouble()
                        selectedUpmPrice = mUOMList!![0].price.toFloat()
                    }


                } else {
                    number =
                        db!!.getItemNewPriceCurrent(
                            mItem!!.itemId.toString(),
                            mUOMList!![0].uom_id.toString()
                        )
                    amount = 0.0
                    if (number.isNotEmpty()) {
                        amount = number.toDouble()
                        selectedUpmPrice = number.toFloat()
                    } else {
                        amount = mUOMList!![0].price.toDouble()
                        selectedUpmPrice = mUOMList!![0].price.toFloat()
                    }

                }
            } else {

                number =
                    db!!.getItemNewPriceCurrent(
                        mItem!!.itemId.toString(),
                        mUOMList!![0].uom_id.toString()
                    )
                System.out.println("Cust_id-->" + number)
                amount = 0.0
                if (number.isNotEmpty()) {
                    amount = number.toDouble()
                    selectedUpmPrice = number.toFloat()
                } else {
                    amount = mUOMList!![0].price.toDouble()
                    selectedUpmPrice = mUOMList!![0].price.toFloat()
                }
            }
        } else {
            number =
                db!!.getItemNewPrice(
                    mItem!!.itemId.toString(),
                    mUOMList!![0].uom_id.toString()
                )
            amount = 0.0
            if (number.isNotEmpty()) {
                amount = number.toDouble()
                selectedUpmPrice = number.toFloat()
            } else {
                amount = mUOMList!![0].price.toDouble()
                selectedUpmPrice = mUOMList!![0].price.toFloat()
            }
        }


        val formatter = DecimalFormat("#,###")
        val formatted = formatter.format(amount)
        binding.etPrice.setText(
            amount.toString()
        )

        setUpSpinner()
        setUpRecycler()


        when (mType) {
            "ReturnInvoice" -> {
                mAvailableQty =
                    db!!.getItemReturnInvoiceQty(mItem!!.itemCode.toString(), mInvoiceNo)
                mDisplayUnitId = db!!.getItemReturnInvoiceUomName(
                    mItem!!.itemCode.toString(),
                    mInvoiceNo
                )
                binding.titleQty.text =
                    "Available Qty : $mAvailableQty " + db!!.getItemReturnInvoiceUomName(
                        mItem!!.itemCode.toString(),
                        mInvoiceNo
                    )
            }

            /*"ReturnFdn"->{
              *//*  mAvailableQty =
                    db!!.getItemReturnFDNInvoiceQty(mItem!!.itemId.toString(), mInvoiceNo)
                mDisplayUnitId = db!!.getItemReturnInvoiceFdnUomName(
                    mItem!!.itemId.toString(),
                    mInvoiceNo
                )
                binding.titleQty.text =
                    "Available Qty : $mAvailableQty " + db!!.getItemReturnInvoiceFdnUomName(
                        mItem!!.itemId.toString(),
                        mInvoiceNo
                    )*//*

                mAvailableQty = db!!.getItemReturnFDNInvoiceQty(mItem!!.itemId.toString(), mInvoiceNo)
                mDisplayUnitId = db!!.getItemReturnInvoiceFdnUomID(
                    mItem!!.itemId.toString(),
                    mInvoiceNo
                )
                System.out.println("id-->"+mDisplayUnitId)

                var mLowerUOM = db!!.getItemLowerUOM(mItem!!.itemId.toString())
                var mUPC = db!!.getItemUOMUPC(
                    mItem!!.itemId.toString(),
                    "1"
                )
                System.out.println("mUPC-->"+mUPC)

                var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                var displayQty = qty.toInt()
                var totalBaseQty = displayQty * mUPC.toInt()

                var remain = mAvailableQty.toInt() - totalBaseQty.toInt()
                binding.titleQty.text = "Available Qty : $displayQty " +
                        db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            "1"
                        ) + " | " + remain + " " + db!!.getItemUOMName(
                    mItem!!.itemId.toString(),
                    mLowerUOM
                )

            }*/

            "ReturnFdn" -> {
                /*mAvailableQty =
                    db!!.getItemReturnFDNInvoiceQty(mItem!!.itemId.toString(), mInvoiceNo,)
                mDisplayUnitId =
                    db!!.getItemReturnInvoiceFdnUomID(mItem!!.itemId.toString(), mInvoiceNo)*/

                // mAvailableQty=mReturnqty
                mAvailableQty =
                    db!!.getItemReturnFDNInvoiceQty(mItem!!.itemId.toString(), mInvoiceNo, mUomId)
                /* mDisplayUnitId =
                     db!!.getItemReturnInvoiceFdnUomID(mItem!!.itemId.toString(), mInvoiceNo)*/
                mDisplayUnitId = mUomId


                var mLowerUOM = db!!.getItemLowerUOM(mItem!!.itemId.toString())

                if (mLowerUOM == mDisplayUnitId) {
                    binding.titleQty.text =
                        "Available Qty : $mAvailableQty " + db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            mLowerUOM
                        )
                } else {
                    var mUPC = db!!.getItemUOMUPC(
                        mItem!!.itemId.toString(),
                        "1"
                    )
                    var return_qty = mUPC.toInt() * mAvailableQty.toInt()
                    mAvailableQty = return_qty.toString()
                    var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mUPC.toInt()
                    if (totalBaseQty == mAvailableQty.toInt()) {
                        binding.titleQty.text =
                            "Available Qty : $displayQty " + db!!.getItemUOMName(
                                mItem!!.itemId.toString(),
                                mDisplayUnitId
                            )
                    } else {
                        var remain = mAvailableQty.toDouble() - totalBaseQty
                        binding.titleQty.text = "Available Qty : $displayQty " +
                                db!!.getItemUOMName(
                                    mItem!!.itemId.toString(),
                                    mDisplayUnitId
                                ) + " | " + remain + " " + db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            mLowerUOM
                        )
                    }
                }

            }

            "Sale" -> {
                mAvailableQty = db!!.getItemVanQty(mItem!!.itemId.toString(), "Remaining")
                mDisplayUnitId = db!!.getItemVanDisplayUnnit(mItem!!.itemId.toString())

                System.out.println("avail--> " + mAvailableQty)
                var mLowerUOM = db!!.getItemLowerUOM(mItem!!.itemId.toString())
                /*  var mUPC = db!!.getItemUOMUPC(
                      mItem!!.itemId.toString(),
                      mDisplayUnitId
                  )*/
                var mUPC = db!!.getItemUOMUPC(
                    mItem!!.itemId.toString(),
                    "1"
                )

                var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                var displayQty = qty.toInt()
                var totalBaseQty = displayQty * mUPC.toInt()

                var remain = mAvailableQty.toInt() - totalBaseQty.toInt()
                binding.titleQty.text = "Available Qty : $displayQty " +
                        db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            "1"
                        ) + " | " + remain + " " + db!!.getItemUOMName(
                    mItem!!.itemId.toString(),
                    mLowerUOM
                )


            }

            "SampleSale" -> {
                mAvailableQty = db!!.getItemVanQty(mItem!!.itemId.toString(), "Remaining")
                mDisplayUnitId = db!!.getItemVanDisplayUnnit(mItem!!.itemId.toString())

                var mLowerUOM = db!!.getItemLowerUOM(mItem!!.itemId.toString())

                var mUPC = db!!.getItemUOMUPC(
                    mItem!!.itemId.toString(),
                    "1"
                )

                var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                var displayQty = qty.toInt()
                var totalBaseQty = displayQty * mUPC.toInt()

                var remain = mAvailableQty.toInt() - totalBaseQty.toInt()
                binding.titleQty.text = "Available Qty : $displayQty " +
                        db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            "1"
                        ) + " | " + remain + " " + db!!.getItemUOMName(
                    mItem!!.itemId.toString(),
                    mLowerUOM
                )

                /* if (mLowerUOM == mDisplayUnitId) {
                     binding.titleQty.text =
                         "Available Qty : $mAvailableQty " + db!!.getItemUOMName(
                             mItem!!.itemId.toString(),
                             mLowerUOM
                         )
                 } else {
                     var mUPC = db!!.getItemUOMUPC(
                         mItem!!.itemId.toString(),
                         mDisplayUnitId
                     )
                     var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                     var displayQty = qty.toInt()
                     var totalBaseQty = displayQty * mUPC.toInt()
                     if (totalBaseQty == mAvailableQty.toInt()) {
                         binding.titleQty.text =
                             "Available Qty : $displayQty " + db!!.getItemUOMName(
                                 mItem!!.itemId.toString(),
                                 mDisplayUnitId
                             )
                     } else {
                         var remain = mAvailableQty.toDouble() - totalBaseQty
                         binding.titleQty.text = "Available Qty : $displayQty " +
                                 db!!.getItemUOMName(
                                     mItem!!.itemId.toString(),
                                     mDisplayUnitId
                                 ) + " | " + remain + " " + db!!.getItemUOMName(
                             mItem!!.itemId.toString(),
                             mLowerUOM
                         )
                     }
                 }*/
            }

            "unload" -> {
                mAvailableQty = db!!.getItemVanQty(mItem!!.itemId.toString(), "Remaining")
                mDisplayUnitId = db!!.getItemVanDisplayUnnit(mItem!!.itemId.toString())

                var mLowerUOM = db!!.getItemLowerUOM(mItem!!.itemId.toString())

                if (mLowerUOM == mDisplayUnitId) {
                    binding.titleQty.text =
                        "Available Qty : $mAvailableQty " + db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            mLowerUOM
                        )
                } else {
                    var mUPC = db!!.getItemUOMUPC(
                        mItem!!.itemId.toString(),
                        mDisplayUnitId
                    )
                    var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mUPC.toInt()
                    if (totalBaseQty == mAvailableQty.toInt()) {
                        binding.titleQty.text =
                            "Available Qty : $displayQty " + db!!.getItemUOMName(
                                mItem!!.itemId.toString(),
                                mDisplayUnitId
                            )
                    } else {
                        var remain = mAvailableQty.toDouble() - totalBaseQty
                        binding.titleQty.text = "Available Qty : $displayQty " +
                                db!!.getItemUOMName(
                                    mItem!!.itemId.toString(),
                                    mDisplayUnitId
                                ) + " | " + remain + " " + db!!.getItemUOMName(
                            mItem!!.itemId.toString(),
                            mLowerUOM
                        )
                    }
                }
            }


        }

        binding.ivAddQty.setOnClickListener {
            if (isValidQTY()) {

                if (checkUOMExist()) {
                    Utils.displayAlert(mContext = this, message = "UOM is already added")
                } else {
                    addSelectUOM()
                    binding.rvQtyList.adapter!!.notifyDataSetChanged()

                    binding.etQty.setText("")

                    binding.llUom.visibility = View.VISIBLE
                }

            }

        }

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnConfirm.setOnClickListener {

            if (str_tag == "remove") {
                val returnIntent = Intent()
                returnIntent.putExtra("uomList", Gson().toJson(mSelectUOMList))
                setResult(RESULT_OK, returnIntent)
                finish()
            } else {
                when {
                    mSelectUOMList!!.isNotEmpty() -> {

                        var isSameUom = false
                        if (isValidQTY()) {
                            isSameUom = checkUOMExist()
                            if (isSameUom) {
                                Utils.displayAlert(
                                    mContext = this,
                                    message = "UOM is already added"
                                )
                            } else {
                                addSelectUOM()
                            }
                        } else {
                            isSameUom = true
                        }

                        if (!isSameUom) {
                            if (mSelectUOMUPC == "0") {
                                Utils.displayAlert(
                                    mContext = this,
                                    message = "UOM packing size must not be zero."
                                )
                            } else {

                                val returnIntent = Intent()
                                returnIntent.putExtra("uomList", Gson().toJson(mSelectUOMList))
                                setResult(RESULT_OK, returnIntent)
                                finish()
                            }
                        }
                    }

                    isValidQTY() -> {
                        if (mSelectUOMUPC == "0") {
                            Utils.displayAlert(
                                mContext = this,
                                message = "UOM packing size must not be zero."
                            )
                        } else {
                            addSelectUOM()
                            val returnIntent = Intent()
                            returnIntent.putExtra("uomList", Gson().toJson(mSelectUOMList))
                            setResult(RESULT_OK, returnIntent)
                            finish()
                        }
                    }
                }
            }
        }

    }

    private fun checkUOMExist(): Boolean {

        var isExist = false
        for (mUom in mSelectUOMList) {
            if (mUom.uomType == mSelectUOMName) {
                isExist = true
                break
            }
        }
        return isExist
    }

    private fun checkUOMSizeExist(): Boolean {

        var isExist = false
        for (mUom in mSelectUOMList) {
            if (mSelectUOMUPC == "0") {
                isExist = true
                break
            }
        }
        return isExist
    }

    private fun addSelectUOM() {

        var discountAmt = 0F
        var discountPer = ""
        var mUOMPrice = 0F
        var netAmt = 0F
        var vatAmt = 0F
        var totalAmt = 0F
        var baseQty = 0
        mUOMPrice = Utils.twoDigit(mSelectUOMPrice.toFloat())
        var grossPrice = binding.etQty.text.toString()
            .toInt() * mUOMPrice

        //netAmt = Utils.twoDigit((grossPrice - discountAmt))
        var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()
        var mVat = Utils.getVatAmt(grossPrice.toFloat(), vatPer)
        vatAmt = Utils.twoDigit(mVat.toFloat())
        netAmt = Utils.twoDigit((grossPrice - vatAmt))
        totalAmt = Utils.twoDigit(grossPrice)
        baseQty = binding.etQty.text.toString()
            .toInt() * mSelectUOMUPC.toInt()

        if (mPreferenceManager!!.getString(AppConstants.CUSTOMER_WISE_DISCOUNT) == "0") {
            mSelectUOMList!!.add(
                UomData(
                    mItem!!.itemId.toString(),
                    mItem!!.itemCode,
                    mItem!!.itemName,
                    mSelectUOMId,
                    mSelectUOMName,
                    mSelectUOMUPC,
                    binding.etQty.text.toString(),
                    mUOMPrice.toString(),
                    grossPrice.toString(),
                    discountPer,
                    discountAmt.toString(),
                    netAmt.toString(),
                    vatAmt.toString(),
                    totalAmt.toString(),
                    "",
                    "",
                    reason,
                    mReturnTypeId,
                    baseQty.toString()
                )
            )
        } else {
            if (mType == "Sale" || mType == "Order") {
                if (mSelectUOMId == "1") {
                    if (mUOMPrice.toDouble() > 60000) {
                        grossPrice =
                            grossPrice.toFloat() - discount_above.toInt()
                        discountAmt = discount_above.toFloat()

                    } else {
                        grossPrice =
                            grossPrice.toFloat() - discount_below.toInt()
                        discountAmt = discount_below.toFloat()
                    }
                }
                mSelectUOMList!!.add(
                    UomData(
                        mItem!!.itemId.toString(),
                        mItem!!.itemCode,
                        mItem!!.itemName,
                        mSelectUOMId,
                        mSelectUOMName,
                        mSelectUOMUPC,
                        binding.etQty.text.toString(),
                        mUOMPrice.toString(),
                        grossPrice.toString(),
                        discountPer,
                        discountAmt.toString(),
                        netAmt.toString(),
                        vatAmt.toString(),
                        totalAmt.toString(),
                        "",
                        "",
                        reason,
                        mReturnTypeId,
                        baseQty.toString()
                    )
                )
            } else {
                mSelectUOMList!!.add(
                    UomData(
                        mItem!!.itemId.toString(),
                        mItem!!.itemCode,
                        mItem!!.itemName,
                        mSelectUOMId,
                        mSelectUOMName,
                        mSelectUOMUPC,
                        binding.etQty.text.toString(),
                        mUOMPrice.toString(),
                        grossPrice.toString(),
                        discountPer,
                        discountAmt.toString(),
                        netAmt.toString(),
                        vatAmt.toString(),
                        totalAmt.toString(),
                        "",
                        "",
                        reason,
                        mReturnTypeId,
                        baseQty.toString()
                    )
                )
            }
        }
    }


    private fun isValidQTY(): Boolean {
        if (binding.etQty.text.toString().isEmpty() || binding.etQty.text.toString()
                .isEmpty()
        ) {
            Toast.makeText(this, "Please Enter Item Quantity or Price!", Toast.LENGTH_SHORT)
                .show()
            return false
        } else if (selectedUpmPrice
                .toFloat() == 0f
        ) {
            Toast.makeText(this, "Price should not be 0!", Toast.LENGTH_SHORT)
                .show()
            return false
        } else if (mType == "Sale" || mType == "SampleSale") {
            var uomLowerQty = "0"
            if (mSelectUOMId == db!!.getItemLowerUOM(mItem!!.itemId.toString())) {
                uomLowerQty = binding.etQty.text.toString()
            } else {
                uomLowerQty =
                    Utils.getUOMLowerQty(mSelectUOMUPC, binding.etQty.text.toString())
            }
            var existLowerQty = getExistUOMQTY()
            var totalUOMQty = uomLowerQty.toDouble() + existLowerQty
            if (totalUOMQty > mAvailableQty.toDouble()) {
                Toast.makeText(
                    this,
                    "You can not enter qty more than available Qty!",
                    Toast.LENGTH_SHORT
                )
                    .show()
                return false
            }
        } else if (mType == "unload") {
            var uomLowerQty = "0"
            if (mSelectUOMId == db!!.getItemLowerUOM(mItem!!.itemId.toString())) {
                uomLowerQty = binding.etQty.text.toString()
            } else {
                uomLowerQty =
                    Utils.getUOMLowerQty(mSelectUOMUPC, binding.etQty.text.toString())
            }
            var existLowerQty = getExistUOMQTY()
            var totalUOMQty = uomLowerQty.toDouble() + existLowerQty
            if (totalUOMQty > mAvailableQty.toDouble()) {
                Toast.makeText(
                    this,
                    "You can not enter qty more than available Qty!",
                    Toast.LENGTH_SHORT
                )
                    .show()
                return false
            }
        } else if (mType == "ReturnInvoice") {
            mAvailableQty =
                db!!.getItemReturnInvoiceQty(mItem!!.itemCode.toString(), mInvoiceNo)
            var uomLowerQty = "0"
            if (mSelectUOMId == db!!.getItemLowerUOM(mItem!!.itemId.toString())) {
                uomLowerQty = binding.etQty.text.toString()
            } else {
                uomLowerQty =
                    Utils.getUOMLowerQty(mSelectUOMUPC, binding.etQty.text.toString())
            }
            var existLowerQty = getExistUOMQTY()
            var totalUOMQty = uomLowerQty.toDouble() + existLowerQty
            if (totalUOMQty > mAvailableQty.toDouble()) {
                Toast.makeText(
                    this,
                    "You can not enter qty more than available Qty!",
                    Toast.LENGTH_SHORT
                )
                    .show()
                return false
            }

            /*   mAvailableQty =
                   db!!.getItemReturnInvoiceQty(mItem!!.itemCode.toString(), mInvoiceNo)
               var mLowerUOM = db!!.getItemLowerReturnUOM(mItem!!.itemCode.toString())

               var qty = binding.etQty.text.toString()
               if (mAvailableQty.toInt() <= qty.toInt()) {
                   Utils.displayAlert(
                       mContext = this,
                       message = "Return quantity not more than the invoice quantity."
                   )

               }*/
        } else if (mType == "ReturnFdn") {
            /* mAvailableQty =
                 db!!.getItemReturnFDNInvoiceQty(mItem!!.itemId.toString(), mInvoiceNo)*/
            System.out.println("qty-->" + mAvailableQty)
            var uomLowerQty = "0"
            if (mSelectUOMId == db!!.getItemLowerUOM(mItem!!.itemId.toString())) {
                uomLowerQty = binding.etQty.text.toString()
            } else {
                uomLowerQty =
                    Utils.getUOMLowerQty(mSelectUOMUPC, binding.etQty.text.toString())
            }
            var existLowerQty = getExistUOMQTY()
            var totalUOMQty = uomLowerQty.toDouble() + existLowerQty
            if (totalUOMQty > mAvailableQty.toDouble()) {
                Toast.makeText(
                    this,
                    "You can not enter qty more than available Qty!",
                    Toast.LENGTH_SHORT
                )
                    .show()
                return false
            }

            /*   mAvailableQty =
                   db!!.getItemReturnInvoiceQty(mItem!!.itemCode.toString(), mInvoiceNo)
               var mLowerUOM = db!!.getItemLowerReturnUOM(mItem!!.itemCode.toString())

               var qty = binding.etQty.text.toString()
               if (mAvailableQty.toInt() <= qty.toInt()) {
                   Utils.displayAlert(
                       mContext = this,
                       message = "Return quantity not more than the invoice quantity."
                   )

               }*/
        }

        return true
    }

    private fun getExistUOMQTY(): Double {

        var totalQty = 0.0
        for (mUOM in mSelectUOMList) {
            totalQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toDouble()
        }

        return totalQty
    }

    private fun setUpSpinner() {

        val dataAdapter = spUomList?.let {
            ArrayAdapter<String>(
                applicationContext,
                R.layout.my_spinner_item, it
            )
        }
        dataAdapter!!.setDropDownViewResource(R.layout.my_spinner_item)
        binding.qtySpinner.adapter = dataAdapter

        binding.qtySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parentView: AdapterView<*>,
                selectedItemView: View,
                position: Int,
                id: Long
            ) {
                mSelectUOMId = mUOMList!![position].uom_id.toString()
                if (mType == "Sale" || mType == "ReturnInvoice" || mType == "SampleSale" || mType == "Return" || mType == "Order" || mType == "ReturnFdn") {
                    if (mCustCategoryId != "") {
                        if (customerSegment.contains(mCustCategoryId)) {
                            if (db!!.getItemNewPrice(
                                    mItem!!.itemId.toString(),
                                    mUOMList!![position].uom_id.toString()
                                ).isNotEmpty()
                            ) {
                                mSelectUOMPrice = db!!.getItemNewPrice(
                                    mItem!!.itemId.toString(),
                                    mUOMList!![position].uom_id.toString()
                                )
                            } else {
                                mSelectUOMPrice =
                                    mUOMList!![position].price.toString()


                            }

                            mSelectUOMUPC = mUOMList!![position].uomUPC
                            mSelectUOMName = mUOMList!![position].name

                            val number: String = db!!.getItemNewPrice(
                                mItem!!.itemId.toString(),
                                mUOMList!![position].uom_id.toString()
                            )
                            var amount = 0.0
                            if (number.isNotEmpty()) {
                                amount = number.toDouble()
                                selectedUpmPrice = Utils.twoDigit(number.toFloat())
                            } else {
                                amount = mUOMList!![position].price.toDouble()
                                selectedUpmPrice =
                                    Utils.twoDigit(mUOMList!![position].price.toFloat())
                            }

                            binding.etPrice.setText(
                                Utils.getCurrencyFormate2(this@InputOrderQtyDialogActivity, amount)
                            )
                        } else {
                            if (db!!.getItemNewPriceCurrent(
                                    mItem!!.itemId.toString(),
                                    mUOMList!![position].uom_id.toString()
                                ).isNotEmpty()
                            ) {
                                mSelectUOMPrice = db!!.getItemNewPriceCurrent(
                                    mItem!!.itemId.toString(),
                                    mUOMList!![position].uom_id.toString()
                                )
                            } else {
                                mSelectUOMPrice =
                                    mUOMList!![position].price.toString()


                            }

                            mSelectUOMUPC = mUOMList!![position].uomUPC
                            mSelectUOMName = mUOMList!![position].name

                            val number: String = db!!.getItemNewPriceCurrent(
                                mItem!!.itemId.toString(),
                                mUOMList!![position].uom_id.toString()
                            )
                            var amount = 0.0
                            if (number.isNotEmpty()) {
                                amount = number.toDouble()
                                selectedUpmPrice = Utils.twoDigit(number.toFloat())
                            } else {
                                amount = mUOMList!![position].price.toDouble()
                                selectedUpmPrice =
                                    Utils.twoDigit(mUOMList!![position].price.toFloat())
                            }

                            binding.etPrice.setText(
                                Utils.getCurrencyFormate2(this@InputOrderQtyDialogActivity, amount)
                            )
                        }
                    } else {
                        if (db!!.getItemNewPriceCurrent(
                                mItem!!.itemId.toString(),
                                mUOMList!![position].uom_id.toString()
                            ).isNotEmpty()
                        ) {
                            mSelectUOMPrice = db!!.getItemNewPriceCurrent(
                                mItem!!.itemId.toString(),
                                mUOMList!![position].uom_id.toString()
                            )
                        } else {
                            mSelectUOMPrice =
                                mUOMList!![position].price.toString()


                        }

                        mSelectUOMUPC = mUOMList!![position].uomUPC
                        mSelectUOMName = mUOMList!![position].name

                        val number: String = db!!.getItemNewPriceCurrent(
                            mItem!!.itemId.toString(),
                            mUOMList!![position].uom_id.toString()
                        )
                        var amount = 0.0
                        if (number.isNotEmpty()) {
                            amount = number.toDouble()
                            selectedUpmPrice = Utils.twoDigit(number.toFloat())
                        } else {
                            amount = mUOMList!![position].price.toDouble()
                            selectedUpmPrice = Utils.twoDigit(mUOMList!![position].price.toFloat())
                        }

                        binding.etPrice.setText(
                            Utils.getCurrencyFormate2(this@InputOrderQtyDialogActivity, amount)
                        )
                    }
                } else {
                    if (db!!.getItemNewPrice(
                            mItem!!.itemId.toString(),
                            mUOMList!![position].uom_id.toString()
                        ).isNotEmpty()
                    ) {
                        mSelectUOMPrice = db!!.getItemNewPrice(
                            mItem!!.itemId.toString(),
                            mUOMList!![position].uom_id.toString()
                        )
                    } else {
                        mSelectUOMPrice =
                            mUOMList!![position].price.toString()


                    }

                    mSelectUOMUPC = mUOMList!![position].uomUPC
                    mSelectUOMName = mUOMList!![position].name

                    val number: String = db!!.getItemNewPrice(
                        mItem!!.itemId.toString(),
                        mUOMList!![position].uom_id.toString()
                    )
                    var amount = 0.0
                    if (number.isNotEmpty()) {
                        amount = number.toDouble()
                        selectedUpmPrice = Utils.twoDigit(number.toFloat())
                    } else {
                        amount = mUOMList!![position].price.toDouble()
                        selectedUpmPrice = Utils.twoDigit(mUOMList!![position].price.toFloat())
                    }

                    binding.etPrice.setText(
                        Utils.getCurrencyFormate2(this@InputOrderQtyDialogActivity, amount)
                    )
                }


            }

            override fun onNothingSelected(parentView: AdapterView<*>) {
                // your code here
            }
        }

        val dataReturnAdapter = spReturnList?.let {
            ArrayAdapter<String>(
                applicationContext,
                R.layout.my_spinner_item, it
            )
        }
        dataReturnAdapter!!.setDropDownViewResource(R.layout.my_spinner_item)
        binding.returnTypeSpinner.adapter = dataReturnAdapter
        binding.returnTypeSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parentView: AdapterView<*>,
                    selectedItemView: View,
                    position: Int,
                    id: Long
                ) {
                    mReturnTypeId = spReturnIdList!![position]
                    arrReason!!.clear()
                    arrReason = db!!.getAllReturnReasonList(mReturnTypeId)
                    setReasonData()
                }

                override fun onNothingSelected(parentView: AdapterView<*>) {
                    // your code here
                }
            }

    }

    private fun setReasonData() {

        spReasonList!!.clear()
        spReasonIdList!!.clear()
        if (arrReason!!.isNotEmpty()) {
            for (i in arrReason!!) {
                if (i != null) {
                    spReasonList!!.add(i.reason!!)
                    spReasonIdList!!.add(i.reasonId!!)
                }
            }
        }

        val dataReasonAdapter = spReasonList?.let {
            ArrayAdapter<String>(
                applicationContext,
                R.layout.my_spinner_item, it
            )
        }
        dataReasonAdapter!!.setDropDownViewResource(R.layout.my_spinner_item)
        binding.reasonSpinner.adapter = dataReasonAdapter

        binding.reasonSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parentView: AdapterView<*>,
                    selectedItemView: View,
                    position: Int,
                    id: Long
                ) {
                    reason = spReasonIdList!![position]
                }

                override fun onNothingSelected(parentView: AdapterView<*>) {
                    // your code here
                }
            }
    }

    private fun setUpRecycler() {
        if (mSelectUOMList.isNotEmpty()) {
            binding.llUom.visibility = View.VISIBLE
        }
        binding.rvQtyList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.rvQtyList.adapter = InputDialogUomAdapter(this, mSelectUOMList, mType)
    }


    override fun onItemsClick(position: Int, tag: String) {
        str_tag = tag
        if (tag == "edit") {
            binding.etQty.setText(mSelectUOMList!![position].uomQty)

            Log.e(
                "dfj",
                db!!.getItemNewPrice(mItem!!.itemId.toString(), mUOMList!![0].uom_id.toString())
            )
            if (mType == "Sale" || mType == "ReturnInvoice" || mType == "SampleSale" || mType == "Return" || mType == "Order" || mType == "ReturnFdn") {
                if (mCustCategoryId != "") {
                    if (customerSegment.contains(mCustCategoryId)) {
                        val number: String = db!!.getItemNewPrice(
                            mItem!!.itemId.toString(),
                            mSelectUOMList!![position].uomId.toString()
                        )
                        var amount = 0.0
                        if (number.isNotEmpty()) {
                            amount = number.toDouble()
                        } else {
                            amount = mUOMList!![position].price.toDouble()
                        }
                        val formatter = DecimalFormat("#,###")
                        val formatted = formatter.format(amount)
                        binding.etPrice.setText(
                            amount.toString()
                        )

                        mSelectUOMList!!.removeAt(position)
                    } else {
                        val number: String = db!!.getItemNewPriceCurrent(
                            mItem!!.itemId.toString(),
                            mSelectUOMList!![position].uomId.toString()
                        )
                        var amount = 0.0
                        if (number.isNotEmpty()) {
                            amount = number.toDouble()
                        } else {
                            amount = mUOMList!![position].price.toDouble()
                        }
                        val formatter = DecimalFormat("#,###")
                        val formatted = formatter.format(amount)
                        binding.etPrice.setText(
                            amount.toString()
                        )

                        mSelectUOMList!!.removeAt(position)
                    }
                } else {
                    val number: String = db!!.getItemNewPriceCurrent(
                        mItem!!.itemId.toString(),
                        mSelectUOMList!![position].uomId.toString()
                    )
                    var amount = 0.0
                    if (number.isNotEmpty()) {
                        amount = number.toDouble()
                    } else {
                        amount = mUOMList!![position].price.toDouble()
                    }
                    val formatter = DecimalFormat("#,###")
                    val formatted = formatter.format(amount)
                    binding.etPrice.setText(
                        amount.toString()
                    )

                    mSelectUOMList!!.removeAt(position)
                }
            } else {
                val number: String = db!!.getItemNewPrice(
                    mItem!!.itemId.toString(),
                    mSelectUOMList!![position].uomId.toString()
                )
                var amount = 0.0
                if (number.isNotEmpty()) {
                    amount = number.toDouble()
                } else {
                    amount = mUOMList!![position].price.toDouble()
                }
                val formatter = DecimalFormat("#,###")
                val formatted = formatter.format(amount)
                binding.etPrice.setText(
                    amount.toString()
                )

                mSelectUOMList!!.removeAt(position)
            }


        } else if (tag == "remove") {
            mSelectUOMList!!.removeAt(position)
        }
        binding.rvQtyList.adapter!!.notifyDataSetChanged()
    }

}