package com.elitesoft.salessystem.activity

import android.graphics.drawable.GradientDrawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson

class InvoiceDetailActivity : BaseActivity() {

    lateinit var binding: ActivityInvoiceDetailBinding
    var mType: String = ""
    var mInvoiceNo: String = ""
    var mOrderId:String=""
    var allItem: ArrayList<Item> = ArrayList()
    private var mAdapter: CommonAdapter<Item>? = null
    var vatAmt: Double = 0.0
    var netAmt: Double = 0.0
    var grossAmt: Double = 0.0
    var exciseAmt: Float = 0f
    var itemDiscountAmt: Double = 0.0
    var basisAmount: Double = 0.0
    var discountAmt: Double = 0.0
    var totalAmt: Double = 0.0
    var isDiscountApplied = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceDetailBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {

        mType = intent.getStringExtra("Type").toString()
        mInvoiceNo = intent.getStringExtra("orderNo").toString()

        if (mType == "Invoice") {
            setToolbarTitle("Invoice Details")
            allItem = db!!.getAllInvoiceItem(mInvoiceNo)
        } else if (mType == "Order") {
            setToolbarTitle("Order Details")
            mOrderId = intent.getStringExtra("orderID").toString()
            try {
                if (mOrderId == "") {
                    allItem = db!!.getAllOrderItem(mInvoiceNo)
                } else {
                    allItem = db!!.getAllOrderItemById(mOrderId)
                }
            }catch (e:Exception){
                allItem = db!!.getAllOrderItem(mInvoiceNo)
            }

        } else if (mType == "Return") {
            setToolbarTitle("Return Details")
            allItem = db!!.getAllReturnItem(mInvoiceNo)
        } else if (mType == "Exchange") {
            setToolbarTitle("Exchange Details")
            // allItem = db!!.getAllExchangeItem(mInvoiceNo)
            allItem = db!!.getAllReturnItem(mInvoiceNo)
        }

        setUpRecycler()
        calculateOrderPrice()


    }

    //    private fun calculateOrderPrice() {
//        grossAmt = 0F
//        itemDiscountAmt = 0F
//        discountAmt = 0F
//        netAmt = 0F
//        vatAmt = 0F
//        totalAmt = 0F
//
//        for (i in allItem!!) {
//            var grossPrice = Utils.twoDigit((i!!.itemQty!!.toFloat() * i!!.itemPrice!!.toFloat()))
//            grossAmt = grossAmt.plus(Utils.twoDigit(grossPrice))
//            itemDiscountAmt = itemDiscountAmt.plus(Utils.twoDigit(0F))
//            var mNetAmt = grossPrice - Utils.twoDigit(0f)
//            var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()
//            var mVat = Utils.getVatAmt((mNetAmt.toFloat()),vatPer).toFloat()
//            netAmt = netAmt.plus(Utils.twoDigit(mNetAmt)- Utils.twoDigit(mVat))
//            vatAmt = vatAmt.plus(Utils.twoDigit(mVat))
//            var mTotal =
//                Utils.twoDigit(mNetAmt)
//            totalAmt = totalAmt.plus(Utils.twoDigit(mTotal))
//        }
//
//        binding.txtGross.text =
//            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(this, grossAmt)
////        binding.txtLnDiscount!!.text =
////            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(this, itemDiscountAmt)
//        binding.txtNet.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(this, netAmt)
//        binding.txtVat.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(this, vatAmt)
//        binding.txtDiscount.text =
//            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(this, itemDiscountAmt)
//        binding.txtGrandTotal.text =
//            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(this, totalAmt)
//
//
//    }

    var calculate_total: Order? = null
    private fun calculateOrderPrice() {

        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0

        Log.e("itemlist", Gson().toJson(allItem))
        for (i in 0 until allItem!!.size) {

            var mVat =
                (allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) - ((allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) / 1.18).toDouble()
            vatAmt = vatAmt.plus(mVat)
            basisAmount =
                basisAmount.plus((allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) / 1.18)
            var mNetAmt =
                (allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toFloat()) - (mVat)
            netAmt = netAmt.plus(mNetAmt)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
//            for (j in  allItem[i]!!.itemSelectUOM!!) {
            grossPrice = (allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble())
            grossAmt = grossAmt.plus(grossPrice)

            totalAmt = totalAmt.plus(grossPrice)

//            }

        }
        var discountPercent = 0.0
        var discountType = ""
        if (mType != "Stock") {
            var carIdList = db!!.getCategoryIdList()
            for (item in carIdList!!) {
//
                if (item.lower_range <= totalAmt &&
                    item.upper_range >= totalAmt
                ) {
                    isDiscountApplied = true
                    discountType = item.discount_type
                    if (item.discount_type.equals("1")) {
                        discountPercent = item.discount_value
                    } else {
                        discountPercent = item.discount_value

                    }

                }

            }
            if (mType == "Invoice"||mType=="Order") {
                for (i in 0 until allItem!!.size) {
                    var totalAmount = totalAmt
                    if (db!!.checkMaterialDiscountmExist(allItem[i]!!.itemId.toString()) && isDiscountApplied) {
                        if (discountType.equals("1")) {
                            System.out.println("check--> " + discountPercent)
                            var disAmt = (discountPercent / 100) * totalAmount
                            itemDiscountAmt += disAmt
                        } else {
                            System.out.println("check1--> " + discountPercent)
                            var disAmt = totalAmount - discountPercent
                            itemDiscountAmt += disAmt
                        }
                    }
                }
            } else {
                for (i in 0 until allItem!!.size) {
                    var totalAmount =
                        (allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) / 1.18
                    if (db!!.checkMaterialDiscountmExist(allItem[i]!!.itemId.toString()) && isDiscountApplied) {
                        if (discountType.equals("1")) {
                            var disAmt = (discountPercent / 100) * totalAmount
                            itemDiscountAmt += disAmt
                        } else {
                            var disAmt = totalAmount - discountPercent
                            itemDiscountAmt += disAmt
                        }
                    }
                }
            }


        }

        /*    totalAmt = totalAmt - itemDiscountAmt
            netAmt = netAmt - itemDiscountAmt
            discountAmt = itemDiscountAmt*/
        totalAmt = grossAmt - itemDiscountAmt
        // totalAmt=totalAmt+vatAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        binding.txtTotalItemSelect.text = allItem.size.toString()

        /*  binding.txtBasicAmt!!.text =
              Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
          binding.txtNet.text =
              Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)
          binding.txtVat.text =
              Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
          binding.txtDiscount.text =
              Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
          binding.txtGross.text =
              Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

          binding.txtGrandTotal.text =
              Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)*/
        /* var subtotal=0.0
         if (mType == "Invoice") {
             subtotal=grossAmt-vatAmt.toDouble()

             binding.txtGross.text =
                 Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, subtotal)
         }else{
             binding.txtGross.text =
                 Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
         }*/

        if (mType == "Invoice") {
            var calculate_total = db!!.getPostInvoiceDetailSync(mInvoiceNo)

            var gross_total =
                calculate_total!!.total!!.toDouble() + calculate_total!!.discount!!.toDouble()
            var gross_total_send = gross_total - calculate_total!!.vat!!.toDouble()
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.total!!.toDouble()
                )
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.net!!.toDouble()
                )
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.vat!!.toDouble()
                )
            binding.txtDiscount.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.discount!!.toDouble()
                )
        } else if (mType == "Order") {
           var calculate_total = db!!.getPostOrderDetailSync(mInvoiceNo)

            var gross_total =
                calculate_total!!.total!!.toDouble() + calculate_total!!.discount!!.toDouble()
            var gross_total_send = gross_total - calculate_total!!.vat!!.toDouble()
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.total!!.toDouble()
                )
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.net!!.toDouble()
                )
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.vat!!.toDouble()
                )
            binding.txtDiscount.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.discount!!.toDouble()
                )
        } else if (mType == "Return") {
            var calculate_total = db!!.getPostReturnDetailSync(mInvoiceNo)

            var gross_total =
                calculate_total!!.total!!.toDouble() + calculate_total!!.discount!!.toDouble()
            var gross_total_send = gross_total - calculate_total!!.vat!!.toDouble()
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.total!!.toDouble()
                )
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.net!!.toDouble()
                )
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.vat!!.toDouble()
                )
            binding.txtDiscount.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.discount!!.toDouble()
                )
        } else if (mType == "Exchange") {
           var calculate_total = db!!.getPostReturnDetailSync(mInvoiceNo)

            var gross_total =
                calculate_total!!.total!!.toDouble() + calculate_total!!.discount!!.toDouble()
            var gross_total_send = gross_total - calculate_total!!.vat!!.toDouble()
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.total!!.toDouble()
                )
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.net!!.toDouble()
                )
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.vat!!.toDouble()
                )
            binding.txtDiscount.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    calculate_total!!.discount!!.toDouble()
                )
        }


        /*if(mType=="Invoice"){
            var gross_total=calculate_total.total!!.toDouble()+calculate_total.discount!!.toDouble()
            var gross_total_send=gross_total-calculate_total.vat!!.toDouble()
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, gross_total_send)
            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this,  calculate_total.total!!.toDouble())
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, calculate_total.net!!.toDouble())
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, calculate_total.vat!!.toDouble())
            binding.txtDiscount.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, calculate_total.discount!!.toDouble())


        }else {
            binding.txtGross.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
            binding.txtBasicAmt!!.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
            binding.txtNet.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
            binding.txtVat.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
            binding.txtDiscount.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)


            binding.txtGrandTotal.text =
                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
        }*/


//        binding.tvTotal.text =
//            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        Log.e(
            "total cal-", "basisAmount" + basisAmount +
                    "\nnetAmt" + netAmt
                    + "\nvatAmt" + vatAmt
                    + "\nitemDiscountAmt" + itemDiscountAmt
                    + "\ngross" + totalAmt
                    + "\ntotal" + grossAmt
        )

    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Item>(allItem!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemInvoiceBinding) {
                    val mData = allItem[position]
                    (holder.binding as RowItemInvoiceBinding).tvName.text = mData.itemName
                    (holder.binding as RowItemInvoiceBinding).tvUOM.text =
                        mData.itemUOMName
                    (holder.binding as RowItemInvoiceBinding).tvQty.text =
                        mData.itemQty
                    (holder.binding as RowItemInvoiceBinding).tvPrice.text =
                        Utils.getCurrencyFormate(
                            this@InvoiceDetailActivity!!, mData.itemPrice!!.toFloat()
                        )
                    (holder.binding as RowItemInvoiceBinding).tvTotal.text =
                        Utils.getCurrencyFormate(
                            this@InvoiceDetailActivity!!, mData.total!!.toFloat()
                        )



                    holder.binding.executePendingBindings()

                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_invoice
            }
        }

        binding.rvList.adapter = mAdapter
    }


}