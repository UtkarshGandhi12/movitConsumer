package com.elitesoft.salessystem.activity.sample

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
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson

class SampleDetailActivity : BaseActivity() {

    lateinit var binding: ActivityInvoiceDetailBinding
    var mType: String = ""
    var mInvoiceNo: String = ""
    var allItem: ArrayList<Item> = ArrayList()
    private var mAdapter: CommonAdapter<Item>? = null
    var vatAmt: Double =0.0
    var netAmt: Double = 0.0
    var grossAmt: Double = 0.0
    var exciseAmt: Float = 0f
    var itemDiscountAmt: Double = 0.0
    var basisAmount: Double = 0.0
    var discountAmt: Double =  0.0
    var totalAmt: Double = 0.0
    var   isDiscountApplied = false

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

        setToolbarTitle("Sample Details")
        allItem = db!!.getAllSampleItem(mInvoiceNo)
        binding.rlCheckout.visibility=View.GONE


        setUpRecycler()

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
                /*    (holder.binding as RowItemInvoiceBinding).tvPrice.visibility=View.GONE
                    (holder.binding as RowItemInvoiceBinding).tvTotal.visibility=View.GONE*/
                    (holder.binding as RowItemInvoiceBinding).tvPrice.text =
                        Utils.getCurrencyFormate(
                            this@SampleDetailActivity!!,  0f)
                    (holder.binding as RowItemInvoiceBinding).tvTotal.text =
                        Utils.getCurrencyFormate(
                            this@SampleDetailActivity!!,     0f)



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