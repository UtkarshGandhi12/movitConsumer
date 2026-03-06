package com.elitesoft.salessystem.activity.exchange

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.*
import android.print.*
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.AddStockActivity
import com.elitesoft.salessystem.activity.PaymentDetailActivity
import com.elitesoft.salessystem.activity.SalesActivity
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityOrderConfirmBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.databinding.ItemPrintAdapterBinding
import com.elitesoft.salessystem.databinding.RowPreviewItemBinding
import com.elitesoft.salessystem.interfaces.OnSearchableDialog
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.SyncData.Companion.TAG
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.PrinterHelper
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.ref.WeakReference
import java.lang.reflect.Type
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*


class ExchangeConfirmActivity : BaseActivity() {

    lateinit var binding: ActivityOrderConfirmBinding
    var mType: String = ""
    var orderItemsList: ArrayList<ItemData.Data> = ArrayList()
    var orderViewItemsList: ArrayList<ItemData.Data> = ArrayList()
    private var mAdapter: CommonAdapter<ItemData.Data>? = null
    var orderAmt: Float = 0f
    var vatAmt: Double = 0.0
    var netAmt: Double = 0.0
    var grossAmt: Double = 0.0
    var exciseAmt: Float = 0f
    var itemDiscountAmt: Double = 0.0
    var basisAmount: Double = 0.0
    var discountAmt: Double = 0.0
    var totalAmt: Double = 0.0
    var loadNo: String = ""
    var orderDate: String = Utils.getCurrentTimeInPattern("yyyy-MM-dd")
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var deliveryNo: String = ""
    var delveryDates: String = ""
    var orderdate: String = ""
    var bmpSign: Bitmap? = null
    var imageDialogbinding: DialogCustImageBinding? = null
    var strDigitSign: File? = null
    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    var isDiscountApplied = false
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2

    private var jsonArray: JSONArray? = null

    companion object {
        var isOrderCreated = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderConfirmBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        mType = intent.getStringExtra("Type")!!
        mCompressor = FileCompressor(this)
        if (mType == "Stock") {
            setToolbarTitle("Product Request")
        } else if (mType == "Order") {
            setToolbarTitle("Order Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
        } else if (mType == "Return") {
            setToolbarTitle("Return Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
        } else if (mType == "Exchange") {
            setToolbarTitle("Exchange Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
            binding.btnNext.text = "Next"
        } else if (mType == "Sale") {
            setToolbarTitle("Invoice Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)

        } else if (mType == "Delivery") {
            setToolbarTitle("Delivery Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            deliveryNo = intent.getStringExtra("deliveryNo").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)

        } else if (mType == "AllDelivery") {
            setToolbarTitle("Delivery Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            deliveryNo = intent.getStringExtra("deliveryNo").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)

        } else {
            setToolbarTitle("Add Depot Supply")
        }

        val strObj = intent!!.getStringExtra("orderItemList")
        val listOfUomType: Type = object : TypeToken<List<ItemData.Data?>?>() {}.type

        orderItemsList = Gson().fromJson(strObj, listOfUomType)

        orderViewItem()
        calculateOrderPrice()
        setUpRecycler()


        binding.btnProceed.setOnClickListener {
            startActivity(
                Intent(this, ExchangeSalesActivity::class.java)
                    .putExtra("customerCode", customerCode)
                    .putExtra("orderItemList", Gson().toJson(orderItemsList))
            )
        }

    }

    fun showOrderPreview(mType: String, mOrderDate: String, mDeliveryDate: String) {
        val dialog = Dialog(this@ExchangeConfirmActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_invoice_print)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()

        val rvList = dialog.findViewById<View>(R.id.rv_printInvoiceItem) as RecyclerView
        val tvTotal = dialog.findViewById<View>(R.id.tv_totalAmount) as TextView
        val tvDisc = dialog.findViewById<View>(R.id.tv_discount) as TextView
        val tvVat = dialog.findViewById<View>(R.id.tv_vat) as TextView
        val tvGross = dialog.findViewById<View>(R.id.tv_grossTotal) as TextView
        val btnCancel = dialog.findViewById<View>(R.id.btnCancel) as LinearLayout
        val btnSubmit = dialog.findViewById<View>(R.id.btnProceed) as LinearLayout
        val btnProceed = dialog.findViewById<View>(R.id.btnNotPrint) as LinearLayout

        val tvCompanyName = dialog.findViewById<View>(R.id.tv_companyName) as TextView
        val tvCust = dialog.findViewById<View>(R.id.tv_customerName) as TextView
        val tvAddress = dialog.findViewById<View>(R.id.tvAddress) as TextView
        val tvPhone = dialog.findViewById<View>(R.id.tv_phoneNumber) as TextView
        val tvROute = dialog.findViewById<View>(R.id.tv_route) as TextView
        val tvTitle = dialog.findViewById<View>(R.id.tvTitle) as TextView
        val titleOrderNo = dialog.findViewById<View>(R.id.titleORNo) as TextView
        val tvOrderNo = dialog.findViewById<View>(R.id.tv_orderNumber) as TextView
        val titleORDate = dialog.findViewById<View>(R.id.titleORDate) as TextView
        val titleORDDate = dialog.findViewById<View>(R.id.titleORDDate) as TextView
        val titleSalesman = dialog.findViewById<View>(R.id.titleSalesman) as TextView
        val lytQR = dialog.findViewById<View>(R.id.lytQr) as LinearLayout
        val tvorderDate = dialog.findViewById<View>(R.id.tv_orderDate) as TextView
        val tvDDate = dialog.findViewById<View>(R.id.tv_deliveryDate) as TextView
        val tvSalesman = dialog.findViewById<View>(R.id.tv_salesMan) as TextView


        tvCompanyName.text =
            mPreferenceManager!!.getString(Constants.COMPANY_NAME) + "\n" + mPreferenceManager!!.getString(
                Constants.C_ADDRESS
            ) + "\nTIN number:" + mPreferenceManager!!.getString(Constants.C_TRN) + "\nEmail:" + mPreferenceManager!!.getString(
                Constants.C_EMAIL
            )

        tvROute.text = mPreferenceManager!!.getString(Constants.ROUTENAME)

        if (mType == "Order") {

            tvTitle.text = "SALES ORDER"

            tvCust.text = mCustomer!!.customerName
            tvAddress.text = mCustomer!!.address
            tvPhone.text = mCustomer!!.phone

            loadNo =
                Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString(), "order"
                )

            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mDeliveryDate

            tvSalesman.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
        } else if (mType == "Return") {

            tvTitle.text = "RETURN ORDER"

            tvCust.text = mCustomer!!.customerName
            tvAddress.text = mCustomer!!.address
            tvPhone.text = mCustomer!!.phone

            loadNo =
                Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString(), "return"
                )

            titleOrderNo.text = "Return No: "
            titleORDate.text = "Return Date: "
            titleORDDate.text = "Salesman: "

            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            titleSalesman.visibility = View.GONE
            tvSalesman.visibility = View.GONE
        } else {
            tvTitle.text = "TAX INVOICE"

            var invN0 = db!!.getDeliveryInvoiceNo(deliveryNo)
            var invDate = db!!.getDeliveryInvoiceDate(deliveryNo)
            var custName = db!!.getDeliveryCustomernName(deliveryNo)
            var address = db!!.getDeliveryCustomernAddress(deliveryNo)
            var contact = db!!.getDeliveryCustomernContact(deliveryNo)
            var country = db!!.getDeliveryCustomernCountry(deliveryNo)
            var fdn = db!!.getDeliveryINvoiceFDN(deliveryNo)
            var qrCode = db!!.getDeliveryINvoiceQR(deliveryNo)
            var routeName = db!!.getDeliveryCustomernRoute(deliveryNo)

            tvROute.text = routeName

            var mAddress = "$address, $country"
            tvCust.text = custName
            tvAddress.text = mAddress
            tvPhone.text = contact

            titleOrderNo.text = "Invoice No: "
            titleORDate.text = "Invoice Date: "
            titleORDDate.text = "Salesman: "
            titleSalesman.text = "FDN Number: "

            tvOrderNo.text = invN0
            tvorderDate.text = invDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            tvSalesman.text = fdn
            lytQR.visibility = View.VISIBLE

        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnProceed.setOnClickListener {
            dialog.dismiss()

            if (mType == "Order") {
                insertOrderRequest("0")
            } else if (mType == "Return") {
                insertReturnRequest("0")
            } else {
                db!!.updateDelvieryStatus(deliveryNo)
                db!!.updateDelvieryLoadStatus(deliveryNo)
                binding.btnProceed.visibility = View.GONE
                showSuccessDialog("Order delivered successfully!", "0")
            }
        }

        btnSubmit.setOnClickListener {
            dialog.dismiss()

            if (mType == "Order") {
                insertOrderRequest("1")
            } else if (mType == "Return") {
                insertReturnRequest("1")
            } else {
                db!!.updateDelvieryStatus(deliveryNo)
                db!!.updateDelvieryLoadStatus(deliveryNo)
                binding.btnProceed.visibility = View.GONE
                showSuccessDialog("Order delivered successfully!", "1")
            }
        }

        rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        var mAdapter = object : CommonAdapter<ItemData.Data>(orderViewItemsList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is ItemPrintAdapterBinding) {

                    val mItemData = orderViewItemsList[position]

                    (holder.binding as ItemPrintAdapterBinding).tvName.text = mItemData.itemName
                    (holder.binding as ItemPrintAdapterBinding).tvUnitUOM.text =
                        mItemData.itemSelectUOM[0].uomQty + " " +
                                mItemData.itemSelectUOM[0].uomType

                    (holder.binding as ItemPrintAdapterBinding).tvUnitPrice.text =
                        Utils.getCurrencyFormate(
                            this@ExchangeConfirmActivity!!,
                            mItemData.itemSelectUOM[0].uomPrice.toFloat()
                        )

                    (holder.binding as ItemPrintAdapterBinding).totalAmount.text =
                        Utils.getCurrencyFormate(
                            this@ExchangeConfirmActivity!!,
                            mItemData.itemSelectUOM[0].grossPrice.toFloat()
                        )

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.item_print_adapter
            }
        }

        rvList.adapter = mAdapter


        tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        tvVat.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        tvDisc.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        tvGross.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(orderViewItemsList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowPreviewItemBinding) {

                    val mItemData = orderViewItemsList[position]

                    (holder.binding as RowPreviewItemBinding).tvName.text = mItemData.itemName
                    (holder.binding as RowPreviewItemBinding).tvUOM.text =
                        mItemData.itemSelectUOM[0].uomType
                    (holder.binding as RowPreviewItemBinding).tvQty.text =
                        mItemData.itemSelectUOM[0].uomQty
                    (holder.binding as RowPreviewItemBinding).tvPrice.text =
                        Utils.getCurrencyFormate(
                            this@ExchangeConfirmActivity!!,
                            mItemData.itemSelectUOM[0].uomPrice.toFloat()
                        )

                    (holder.binding as RowPreviewItemBinding).tvTotal.text =
                        Utils.getCurrencyFormate(
                            this@ExchangeConfirmActivity!!,
                            mItemData.itemSelectUOM[0].grossPrice.toFloat()
                        )

//                    var discountData =
//                        db!!.getDiscountDetailsByCatId(mItemData.material_category_id.toString())
//                    if (discountData.lower_range <= mItemData.itemSelectUOM[0].grossPrice.toFloat() &&
//                        discountData.upper_range >= mItemData.itemSelectUOM[0].grossPrice.toFloat()
//                    ) {
////
////                        Log.e("discounrdata",mItemData.material_category_id.toString())
////                        Log.e("discounrdata",Gson().toJson(discountData))
//
//                        var perDis =
//                            (discountData.discount_value / 100) * mItemData.itemSelectUOM[0].grossPrice.toFloat()
//                        (holder.binding as RowPreviewItemBinding).tvDiscount.text =
//                            Utils.getCurrencyFormate(
//                                this@OrderConfirmActivity!!, perDis.toFloat()
//                            )
//                    } else {

//                    }


                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_preview_item
            }
        }

        binding!!.rvList.adapter = mAdapter
    }

    private fun orderViewItem() {

        orderViewItemsList = ArrayList()
        for (mItem in orderItemsList) {
            for (mUom in mItem.itemSelectUOM) {
                var mNItem = db!!.getItemDetail(mItem.itemCode)
                var mUOMList: ArrayList<UomData> = ArrayList()
                mUOMList.add(mUom)
                mNItem!!.itemSelectUOM = mUOMList
                orderViewItemsList.add(mNItem)
            }
        }
    }


    @SuppressLint("SetTextI18n")
    private fun calculateOrderPrice() {
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0

        Log.e("itemlist", Gson().toJson(orderViewItemsList))
        for (i in 0 until orderViewItemsList!!.size) {

            var mVat =
                orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18).toDouble()
            vatAmt = vatAmt.plus(mVat)
            orderViewItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            basisAmount =
                basisAmount.plus((orderViewItemsList[i]!!.itemSelectUOM!![0].grossPrice.toDouble() / 1.18))
            var mNetAmt = orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (mVat)
            netAmt = netAmt.plus(mNetAmt)
            System.out.println("net-->" + basisAmount)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
            for (j in orderViewItemsList[i]!!.itemSelectUOM!!) {
                grossPrice = (j!!.uomQty.toDouble() * j!!.uomPrice.toDouble())
                grossAmt = grossAmt.plus(grossPrice)
                var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()

                totalAmt = totalAmt.plus(grossPrice)


            }
          //  invoice_total = totalAmt
            //System.out.println("riddhiIncvoic--> " + invoice_total)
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

            if (mType == "Sale") {
                if (isDiscountApplied) {
                    for (i in 0 until orderViewItemsList!!.size) {
                        var totalAmount =
                            orderViewItemsList[i]!!.itemSelectUOM[0].grossPrice.toDouble()
                        System.out.println("pp--> " + grossAmt + "total-->" + totalAmount)
                        //  var totalAmount =grossAmt
                        if (db!!.checkMaterialDiscountmExist(orderViewItemsList[i]!!.itemId.toString())) {

                            if (discountType.equals("1")) {
                                var disAmt = (discountPercent / 100) * totalAmount
                                //  var disAmt = (discountPercent * totalAmount)/100
                                orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                    disAmt.toString()//row wise discount
                                //////row wise net amount
                                var basisAmount =
                                    (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                ////
                                itemDiscountAmt += disAmt
                                System.out.println("pp--> " + totalAmount + "total-->" + itemDiscountAmt + "," + disAmt)
                            } else {
                                var disAmt = totalAmount - discountPercent
                                orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                    disAmt.toString()
                                //////row wise net amount
                                var basisAmount =
                                    (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                ////
                                itemDiscountAmt += disAmt
                                System.out.println("pp--> " + totalAmount + "total1-->" + itemDiscountAmt + "," + disAmt)
                            }


                        }

                    }

                }

            }
        }

        //totalAmt = totalAmt - itemDiscountAmt
        totalAmt = grossAmt - itemDiscountAmt
        //totalAmt=totalAmt+vatAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        grossAmt = grossAmt - vatAmt
        binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

        binding.tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        /*   if (mType == "Sale") {
               //basisAmount=grossAmt

               //  totalAmt = grossAmt - itemDiscountAmt
               //  netAmt=grossAmt
               // grossAmt=totalAmt-itemDiscountAmt
               grossAmt = grossAmt - vatAmt

               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           } else {
               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           }*/
        /*binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)*/

        binding.txtVat.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        binding.txtDiscount.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        binding.txtGross.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        binding.txtGrandTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)



        Log.e(
            "total cal-", "basisAmount" + basisAmount +
                    "\nnetAmt" + netAmt
                    + "\nvatAmt" + vatAmt
                    + "\nitemDiscountAmt" + itemDiscountAmt
                    + "\ngross" + totalAmt
                    + "\ntotal" + grossAmt
        )

    }

    @SuppressLint("SetTextI18n")
    private fun calculateOrderPriceOld() {
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0

        Log.e("itemlist", Gson().toJson(orderViewItemsList))
        for (i in 0 until orderViewItemsList!!.size) {

            var mVat =
                orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18).toDouble()
            vatAmt = vatAmt.plus(mVat)
            orderViewItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            basisAmount =
                basisAmount.plus((orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18))
            var mNetAmt = orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (mVat)
            netAmt = netAmt.plus(mNetAmt)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
            for (j in orderViewItemsList[i]!!.itemSelectUOM!!) {
                grossPrice = (j!!.uomQty.toDouble() * j!!.uomPrice.toDouble())
                grossAmt = grossAmt.plus(grossPrice)
                var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()

                totalAmt = totalAmt.plus(grossPrice)

            }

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
            if (isDiscountApplied) {
                for (i in 0 until orderViewItemsList!!.size) {
                    var totalAmount =
                        orderViewItemsList[i]!!.itemSelectUOM[0].totalAmt.toDouble() / 1.18
                    if (db!!.checkMaterialDiscountmExist(orderViewItemsList[i]!!.itemId.toString())) {

                        if (discountType.equals("1")) {
                            var disAmt = (discountPercent / 100) * totalAmount
                            orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                disAmt.toString()//row wise discount
                            //////row wise net amount
                            var basisAmount =
                                (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                            var mNetAmt = basisAmount.toDouble() - (disAmt)
                            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                            ////
                            itemDiscountAmt += disAmt
                        } else {
                            var disAmt = totalAmount - discountPercent
                            orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt = disAmt.toString()
                            //////row wise net amount
                            var basisAmount =
                                (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                            var mNetAmt = basisAmount.toDouble() - (disAmt)
                            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                            ////
                            itemDiscountAmt += disAmt
                        }


                    }
                }
            }
        }

        totalAmt = totalAmt - itemDiscountAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        binding.txtBasicAmt!!.text =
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
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

        binding.tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        Log.e(
            "total cal-", "basisAmount" + basisAmount +
                    "\nnetAmt" + netAmt
                    + "\nvatAmt" + vatAmt
                    + "\nitemDiscountAmt" + itemDiscountAmt
                    + "\ngross" + totalAmt
                    + "\ntotal" + grossAmt
        )

    }

    private fun insertStockRequest(isPrint: String) {

//        if (loadNo.isEmpty())
//            Log.e("orderno", mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString())
//        loadNo =
//            if (!mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString()
//                    .isNullOrEmpty()
//            )
//                Utils.getLastIndex(
//                    mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString(), "load"
//                )
//            else "0"

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderDate
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)


        db!!.insertStockRequest(mOrder, orderItemsList)
        //set Order Last Number
        mPreferenceManager!!.setString(Constants.LOAD_FROM_LAST, loadNo)
        AddStockActivity.isOrderCreated = true

        var data: JSONObject? = null
        try {
            jsonArray = createPrintStockData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_LOAD_REQUEST
        transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = ""
        transaction.tr_customer_name = ""
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)

        if (isPrint == "1") {
            val printObject = PrinterHelper(
                this@ExchangeConfirmActivity,
                this@ExchangeConfirmActivity
            )
            printObject.execute("", jsonArray)
            finish()
        } else {
            finish()
        }

    }

    private fun insertReturnRequest(isPrint: String) {

        if (loadNo.isEmpty())
            Log.e(
                "returnno",
                mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString()
            )
        loadNo =
            Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString(), "return"
            )

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)

        db!!.insertReturn(mOrder, orderItemsList)

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.RETURN_FROM_LAST, loadNo)
        AddStockActivity.isOrderCreated = true

        db!!.markForReturnPost(loadNo)

        if (!db!!.checkSoldCustomerExist(mCustomer!!.customerId.toString())) {
            db!!.insertSoldCUstomer(mCustomer!!.customerId.toString(), mCustomer!!.customerCode)
        }

        var data: JSONObject? = null
        try {
            jsonArray = createPrintReturnData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)


        if (isPrint == "1") {
            val printObject = PrinterHelper(
                this@ExchangeConfirmActivity,
                this@ExchangeConfirmActivity
            )
            printObject.execute("", jsonArray)
            finish()
        } else {
            finish()
        }

    }

    private fun insertOrderRequest(isPrint: String) {
        Log.e("date", delveryDates)
        if (loadNo.isEmpty())
            Log.e(
                "orderno",
                mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString()
            )
        loadNo =
            Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString(), "order"
            )

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = Utils.getCurrencyFormate2(this, grossAmt).replace(",", "").toString()
        mOrder.discount = Utils.getCurrencyFormate2(this, discountAmt).replace(",", "").toString()
        mOrder.net = Utils.getCurrencyFormate2(this, netAmt).replace(",", "").toString()
        mOrder.vat = Utils.getCurrencyFormate2(this, vatAmt).replace(",", "").toString()
        mOrder.total = Utils.getCurrencyFormate2(this, totalAmt).replace(",", "").toString()
        mOrder.basicAmount =
            Utils.getCurrencyFormate2(this, basisAmount).replace(",", "").toString()
        mOrder.comment = ""
        mOrder.loadStatus = "Pending"
        db!!.insertOrder(mOrder, orderViewItemsList)

        if (db!!.checkPlanCustomerExist((mCustomer!!.customerId.toString()))) {
            if (!db!!.checkSoldCustomerExist(mCustomer!!.customerId.toString())) {
                db!!.insertSoldCUstomer(mCustomer!!.customerId.toString(), mCustomer!!.customerCode)
            }
        }

        var mTimeSlot = Utils.checkTimeSlot()
        if (db!!.checkOrderTimeExist(mTimeSlot.toString())) {
            var mExist = db!!.getTimeOrderAmount(mTimeSlot.toString())
            var mTotal = totalAmt + mExist.toDouble()
            db!!.updateTimeOrderStatus(mTimeSlot.toString(), mTotal.toString())
        } else {
            db!!.insertOrderAMOUTNT(mTimeSlot.toString(), totalAmt.toString())
        }

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.ORDER_FROM_LAST, loadNo)
        AddStockActivity.isOrderCreated = true
        db!!.markForOrderPost(loadNo)



        Log.e("dilverytime", Utils.getCurrentTime())

        var data: JSONObject? = null
        try {
            jsonArray = createPrintOrderData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)

        if (isPrint == "1") {
            val printObject = PrinterHelper(
                this@ExchangeConfirmActivity,
                this@ExchangeConfirmActivity
            )
            printObject.execute("", jsonArray)
            finish()
        } else {
            finish()
        }

//        Utils.dialogPrint(this, object : OnSearchableDialog {
//
//            override fun onItemSelected(selection: String?) {
//
//                if (selection.equals("yes", ignoreCase = true)) {
//
////                        val `object` = PrintLog(
////                            this@OrderConfirmActivity,
////                            this@OrderConfirmActivity
////                        )
////                        `object`.execute("", jsonArray)
//
//                    finish()
//                } else {
//                    finish()
//                }
//            }
//        })

    }

    private fun insertInvoiceRequest() {

        if (loadNo.isEmpty())
            Log.e(
                "invoiceno",
                mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString()
            )
        loadNo =
            Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(), "invoice"
            )

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""

        db!!.insertInvoice(mOrder, orderItemsList)

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.INVOICE_FROM_LAST, loadNo)

        if (mType != "Delivery") {
            SalesActivity.isOrderCreated = true
        } else {
            db!!.updateDelvieryStatus(deliveryNo)
        }

        db!!.markForInvoicePost(loadNo)


        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST
        //Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = loadNo
        transaction.tr_order_id = ""
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = ""
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        var mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())

        /* if (mCustomerType != "3") {
             db!!.addOutstanding(
                 loadNo,
                 "",
                 Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                 mCustomer!!.customerId.toString(),
                 totalAmt.toString()
             )
         }*/

        if (mCustomerType == "3") {
            callPaymentActivity()
        } else {
            displayInvoiceAlert(
                this@ExchangeConfirmActivity,
                "Do you want to collect the payment?"
            )
        }

//        Utils.dialogPrint(this, object : OnSearchableDialog {
//
//            override fun onItemSelected(selection: String?) {
//
//                if (selection.equals("yes", ignoreCase = true)) {
////                        val `object` = PrintLog(
////                            this@OrderConfirmActivity,
////                            this@OrderConfirmActivity
////                        )
////                        `object`.execute("", jsonArray)
//                    if (mCustomerType == "3") {
//                        callPaymentActivity()
//                    } else {
//                        displayAlert(
//                            this@OrderConfirmActivity,
//                            "Do you want to collect the payment?"
//                        )
//                        finish()
//                    }
//                } else {
//
//                    if (mCustomerType == "3") {
//                        callPaymentActivity()
//                    } else {
//                        displayAlert(
//                            this@OrderConfirmActivity,
//                            "Do you want to collect the payment?"
//                        )
//
//                    }
//                }
//            }
//        })


    }

    fun displayAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                callPaymentActivity()
            }
            .setNegativeButton("No") { dialog, which ->
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }


    fun displayInvoiceAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                callPaymentActivity()
            }
            .setNegativeButton("No") { dialog, which ->
                // if (mCustomerType != "3") {
                db!!.addOutstanding(
                    loadNo,
                    "",
                    Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                    mCustomer!!.customerId.toString(),
                    totalAmt.toString()
                )
                // }
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun displayAlertOrder(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                //date and time set
                dialogOrderNote(this@ExchangeConfirmActivity)

            }
            .setNegativeButton("No") { dialog, which ->
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun dialogOrderNote(mContext: Context?) {
        val alertDialog = Dialog(mContext!!)
        alertDialog.setCancelable(false)
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        alertDialog.setContentView(R.layout.dialog_order_note_details)
        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        var textDate: TextView = alertDialog.findViewById<TextView>(R.id.textDate)
        var textDateDilvery: TextView = alertDialog.findViewById<TextView>(R.id.textDelivery)
        var etNote: EditText = alertDialog.findViewById<EditText>(R.id.edt_notet)

        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        textDate.text = String.format("%02d", day) + "-" + String.format(
            "%02d",
            month + 1
        ) + "-" + "$year"
        orderdate = String.format("%02d", day) + "-" + String.format(
            "%02d",
            month + 1
        ) + "-" + "$year"

        alertDialog.findViewById<View>(R.id.selectDateView).setOnClickListener {
            // showDateDialog(textDate)
        }

        alertDialog.findViewById<View>(R.id.dilveryDateView).setOnClickListener {
            showDilveryDialog(textDateDilvery)
        }

        alertDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {

            showOrderPreview("Order", textDate.text.toString(), textDateDilvery.text.toString())
            // insertOrderRequest()
            alertDialog.dismiss()
        }

        alertDialog.findViewById<View>(R.id.btn_cancel)
            .setOnClickListener { //your business logic

                alertDialog.dismiss()
            }

        alertDialog.show()
    }

    @SuppressLint("SetTextI18n")
    private fun showDateDialog(textDate: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textDate.text = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
                orderdate = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"

            },
            year,
            month,
            day
        )
        dpd.show()
    }

    @SuppressLint("SetTextI18n")
    private fun showDilveryDialog(textDate: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textDate.text = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
                delveryDates = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
            },
            year,
            month,
            day
        )
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    fun callPaymentActivity() {


        startActivity(Intent(this, PaymentDetailActivity::class.java).apply {
            this.putExtra("invoiceNo", loadNo)
            this.putExtra("invoiceAmount", totalAmt.toString())
            this.putExtra("customerCode", customerCode)
        })
        finish()
    }

    class getAsyncTask internal constructor(context: ExchangeConfirmActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<ExchangeConfirmActivity> =
            WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()
            activity!!.showCustomerImageCapture()

        }

        override fun doInBackground(vararg params: String?): String? {

            val activity = activityReference.get()

            activity!!.saveImage(activity!!.bmpSign!!)

            return ""
        }

        override fun onPreExecute() {
            super.onPreExecute()
            val activity = activityReference.get()
            if (activity != null) {
                activity!!.showOnlyProgressDialog()
            }
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(isCmera: Boolean): File {
        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
        var mFileName = ""
        if (isCmera) {
            mFileName = "SalesSystem_" + timeStamp + "_"
        } else {
            mFileName = "SalesSystems_" + timeStamp + "_"
        }

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val mFile = File.createTempFile(mFileName, ".png", storageDir)
        return mFile
    }

    fun saveImage(signature: Bitmap) {

        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        var mFilePath = "load_$timeStamp.png"

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
//        if (!storageDir!!.exists()) {
//            if (!storageDir!!.mkdirs()) {
////                return
//            }
//        }

        val file = createImageFile(false)

        //Store Path
        strDigitSign = file
        try {

            // save the signature
            val out = FileOutputStream(file)
            signature.compress(Bitmap.CompressFormat.PNG, 90, out)
            out.flush()
            out.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showCustomerImageCapture() {

        val dialog = Dialog(this@ExchangeConfirmActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
//        dialog.setContentView(R.layout.dialog_cust_image)

        val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        imageDialogbinding = DialogCustImageBinding.inflate(inflater)
        dialog.setContentView(imageDialogbinding!!.root)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()
//        val btn_save = dialog.findViewById<View>(R.id.btn_save) as Button
//        val btn_cancel = dialog.findViewById<View>(R.id.btn_Cancel) as Button
//        val imgview = dialog.findViewById<View>(R.id.btnAddImage) as ImageView

        imageDialogbinding!!.btnAddImage.setOnClickListener {
            selectImage()
        }

        imageDialogbinding!!.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        imageDialogbinding!!.btnSave.setOnClickListener {
            if (mPhotoFile == null) {
                Toast.makeText(
                    this@ExchangeConfirmActivity,
                    "Please upload image!",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                dialog.dismiss()
                uploadImages()
            }
        }
    }

    private fun selectImage() {
        val items = arrayOf<CharSequence>("Take Photo", "Choose from Library", "Cancel")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this@ExchangeConfirmActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Take Photo") {
                requestStoragePermission(true)
            } else if (items[item] == "Choose from Library") {
                requestStoragePermission(false)
            } else if (items[item] == "Cancel") {
                dialog.dismiss()
            }
        }
        builder.show()
    }

    /**
     * Requesting multiple permissions (storage and camera) at once
     * This uses multiple permission model from dexter
     * On permanent denial opens settings dialog
     */
    private fun requestStoragePermission(isCamera: Boolean) {
        Dexter.withActivity(this)
            .withPermissions(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA
            )
            .withListener(object : MultiplePermissionsListener {
                override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                    // check if all permissions are granted
                    if (report.areAllPermissionsGranted()) {
                        if (isCamera) {
                            dispatchTakePictureIntent()
                        } else {
                            dispatchGalleryIntent()
                        }
                    }
                    // check for permanent denial of any permission
                    if (report.isAnyPermissionPermanentlyDenied) {
                        // show alert dialog navigating to Settings
                        showSettingsDialog()
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    permissions: List<PermissionRequest>,
                    token: PermissionToken,
                ) {
                    token.continuePermissionRequest()
                }
            })
            .withErrorListener { error ->
                Toast.makeText(applicationContext, "Error occurred! ", Toast.LENGTH_SHORT)
                    .show()
            }
            .onSameThread()
            .check()
    }

    /**
     * Showing Alert Dialog with Settings option
     * Navigates user to app settings
     * NOTE: Keep proper title and message depending on your app
     */
    private fun showSettingsDialog() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Need Permissions")
        builder.setMessage(
            "This app needs permission to use this feature. You can grant them in app settings."
        )
        builder.setPositiveButton("GOTO SETTINGS") { dialog, which ->
            dialog.cancel()
            openSettings()
        }
        builder.setNegativeButton("Cancel") { dialog, which -> dialog.cancel() }
        builder.show()
    }

    // navigating user to app settings
    private fun openSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", packageName, null)
        intent.data = uri
        startActivityForResult(intent, 101)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)

            try {
                mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                imageDialogbinding!!.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            imageDialogbinding!!.layoutImage.visibility = View.GONE
            imageDialogbinding!!.btnAddImage.visibility = View.VISIBLE
            imageDialogbinding!!.selectedImage.visibility = View.VISIBLE

        } else if (requestCode == REQUEST_GALLERY_PHOTO && resultCode == RESULT_OK) {
            val selectedImage = data!!.data
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)
            try {
                mPhotoFile = mCompressor!!.compressToFile(
                    File(
                        Utils.getRealPathFromUri(
                            this,
                            selectedImage!!
                        )
                    )
                )
                imageDialogbinding!!.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            imageDialogbinding!!.layoutImage.visibility = View.GONE

            imageDialogbinding!!.selectedImage.visibility = View.VISIBLE
            imageDialogbinding!!.btnAddImage.visibility = View.VISIBLE

        }
    }


    /**
     * Capture image from camera
     */
    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        //     if (takePictureIntent.resolveActivity(packageManager) != null) {
        // Create the File where the photo should go
        var photoFile: File? = null
        try {
            photoFile = createImageFile(true)
        } catch (ex: IOException) {
            ex.printStackTrace()
            // Error occurred while creating the File
        }
        if (photoFile != null) {
            val photoURI = FileProvider.getUriForFile(
                this,
                BuildConfig.APPLICATION_ID + ".provider",
                photoFile
            )
            mPhotoFile = photoFile
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            startActivityForResult(takePictureIntent, TAKE_PHOTO_REQUEST)
        }
        //  }
    }

    /**
     * Select image fro gallery
     */
    private fun dispatchGalleryIntent() {
        val pickPhoto = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        pickPhoto.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivityForResult(pickPhoto, REQUEST_GALLERY_PHOTO)
    }

    private fun uploadImages() {

        var parts: MultipartBody.Part? = null
        var signparts: MultipartBody.Part? = null
        // add dynamic amount
//        Log.e("deliveryId",deliveryNo)
//        Log.e("partdata",mPhotoFile!!.path)
//        Log.e("partdata",strDigitSign!!.path)

        if (mPhotoFile!!.exists()) {
            parts = Utils.prepareFilePart("clicked_photo", mPhotoFile)
        }
        if (strDigitSign!!.exists()) {
            signparts = Utils.prepareFilePart("sign", strDigitSign)
        }
        showOnlyProgressDialog()
        ApiClient.getClient(this).postDeliveryImages(
            RequestBody.create(MediaType.parse("text/plain"), deliveryNo),
            RequestBody.create(MediaType.parse("text/plain"), Utils.getCurrentTime()),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude),
            parts,
            signparts
        ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>,
            ) {
                Log.e("response", response.body().toString())

                dismissDialog()

                var mesg = response.body()!!.get("Message").asString
//                Toast.makeText(this@OrderConfirmActivity,"",Toast.LENGTH_SHORT).show()

                showOrderPreview("Delivery", "", "")

            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()

                Utils.displayAlert(me, error.toString())
            }
        })
    }

    private fun showSuccessDialog(mesg: String, isPrint: String) {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Delivered")
        builder.setMessage(mesg)
        builder.setPositiveButton(
            "Okay"
        ) { dialog, _ ->
            dialog.cancel()

            var data: JSONObject? = null
            try {
                jsonArray = createPrintInvoiceData(deliveryNo)
                data = JSONObject()
                data.put("data", jsonArray as JSONArray?)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (isPrint == "1") {
                val printObject = PrinterHelper(
                    this@ExchangeConfirmActivity,
                    this@ExchangeConfirmActivity
                )
                printObject.execute("", jsonArray)

                finish()
            } else {
                finish()
            }

        }
//        builder.setNegativeButton(
//            "No"
//        ) { dialog, _ ->
//            dialog.cancel()
//        }
        builder.show()
    }

    fun createPrintStockData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.STOCK_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", orderDate)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.COMPANY_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.C_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.C_TRN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.C_EMAIL))

            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    data.put(mUOM.uomType) // UOM
                    data.put(mUOM.uomQty) //  QTY
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.uomPrice.toDouble()
                        )
                    ) // Unit Price
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.totalAmt.toDouble()
                        )
                    ) // Total
                    jData.put(data)
                }
            }

            mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
            mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
            mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
            mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmt))

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintOrderData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.ORDER_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(orderDate))
            mainArr.put("DeliveryDate", delveryDates)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.COMPANY_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.C_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.C_TRN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.C_EMAIL))
            mainArr.put(
                "CUSTOMER",
                mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    data.put(mUOM.uomType) // UOM
                    data.put(mUOM.uomQty) //  QTY
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.uomPrice.toDouble()
                        )
                    ) // Unit Price
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.totalAmt.toDouble()
                        )
                    ) // Total
                    jData.put(data)
                }
            }

            mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
            mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
            mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
            mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmt))

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintReturnData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.RETURN_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(orderdate))
            mainArr.put("DeliveryDate", delveryDates)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.COMPANY_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.C_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.C_TRN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.C_EMAIL))
            mainArr.put(
                "CUSTOMER",
                mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    data.put(mUOM.uomType) // UOM
                    data.put(mUOM.uomQty) //  QTY
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.uomPrice.toDouble()
                        )
                    ) // Unit Price
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.totalAmt.toDouble()
                        )
                    ) // Total
                    jData.put(data)
                }
            }

            mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
            mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
            mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
            mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmt))

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintInvoiceData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()

            var invN0 = db!!.getDeliveryInvoiceNo(deliveryNo)
            var invDate = db!!.getDeliveryInvoiceDate(deliveryNo)
            var custName = db!!.getDeliveryCustomernName(deliveryNo)
            var address = db!!.getDeliveryCustomernAddress(deliveryNo)
            var contact = db!!.getDeliveryCustomernContact(deliveryNo)
            var country = db!!.getDeliveryCustomernCountry(deliveryNo)
            var fdn = db!!.getDeliveryINvoiceFDN(deliveryNo)
            var qrCode = db!!.getDeliveryINvoiceQR(deliveryNo)
            var routeName = db!!.getDeliveryCustomernRoute(deliveryNo)

            var mAddress = "$address, $country"

            jDict.put(MyApplication.REQUEST, MyApplication.INVOICE_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", routeName)
            mainArr.put("OrderDate", invDate)
            mainArr.put("DeliveryDate", "")
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("DOCUMENT NO", invN0) //Load Summary No
            mainArr.put("FDN No", fdn) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.COMPANY_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.C_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.C_TRN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.C_EMAIL))
            mainArr.put(
                "QR",
                qrCode
            ) //Load Summary No
            mainArr.put(
                "CUSTOMER",
                custName
            )
            mainArr.put("ADDRESS", "" + mAddress)
            mainArr.put("PHONE", "" + contact)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    data.put(mUOM.uomType) // UOM
                    data.put(mUOM.uomQty) //  QTY
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.uomPrice.toDouble()
                        )
                    ) // Unit Price
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.totalAmt.toDouble()
                        )
                    ) // Total
                    jData.put(data)
                }
            }

            mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
            mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
            mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
            mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmt))

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    override fun onResume() {
        super.onResume()
        if (isOrderCreated) {
            isOrderCreated = false
            finish()
        }

    }
}