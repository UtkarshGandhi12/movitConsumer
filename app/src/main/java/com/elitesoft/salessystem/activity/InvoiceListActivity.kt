package com.elitesoft.salessystem.activity

import android.app.ActionBar
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.PDFConverter
import com.elitesoft.salessystem.databinding.ActivityInvoiceListBinding
import com.elitesoft.salessystem.databinding.RowInvoiceListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.PdfDetails
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

class InvoiceListActivity : BaseActivity() {

    lateinit var binding: ActivityInvoiceListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allInvoice: ArrayList<Order> = ArrayList()
    var allInvoiceDraft: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null
    var customer_name: String = ""
    var invoice_date: String = ""
    var company_name: String = ""
    var company_address: String = ""
    var company_email: String = ""
    var customer_tin: String = ""

    var allItem: ArrayList<Item> = ArrayList()

    var vatAmt: Double = 0.0
    var netAmt: Double = 0.0
    var grossAmt: Double = 0.0
    var exciseAmt: Float = 0f
    var itemDiscountAmt: Double = 0.0
    var basisAmount: Double = 0.0
    var discountAmt: Double = 0.0
    var totalAmt: Double = 0.0
    var invoice_no: String = ""
    var fdn_no: String = ""
    var fdn_code: String = ""
    var fdn_QR: String = ""
    var discountAmt_send: Double = 0.0

    private var arrData: ArrayList<Transaction> = ArrayList<Transaction>()

    companion object {
        var isInvoiceDone = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()

    }

    private fun init() {
        setToolbarTitle("Invoice List")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)
        customer_name = mCustomer!!.customerName
        customer_tin = mCustomer!!.tin_no

        arrData = db!!.getAllTransactions()


        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, SalesActivity::class.java)
                    .putExtra("customerCode", customerCode)
            )
        }
    }

    private fun getData() {
        allInvoice.clear()
        allInvoice = db!!.getAllCustomerInvoiceList(mCustomer!!.customerId.toString())
        allInvoiceDraft = db!!.getAllCustomerInvoiceListDraft(mCustomer!!.customerId.toString())



      /*  if (allInvoice.isNotEmpty()) {
            if (allInvoiceDraft.isNotEmpty()) {
                // Step 1: Build a set of invoice numbers from allInvoice
                val existingInvoiceNumbers = allInvoiceDraft.map { it.invoiceNo }.toSet()

// Step 2: Go through each draft invoice
                allInvoice.forEach { draftInvoice ->
                    System.out.println("check-->" + draftInvoice.invoiceNo)
                    if (existingInvoiceNumbers.contains(draftInvoice.invoiceNo)) {
                        // If invoice number exists, update the flag in the original invoice
                        allInvoiceDraft.find { it.invoiceNo == draftInvoice.invoiceNo }?.invoiceType = ""
                    } else {

                        // If invoice number doesn't exist, add the draft invoice to allInvoice
                        allInvoice.add(draftInvoice)
                    }
                }
            }
        } else {*/
            for (all in allInvoiceDraft) {
                allInvoice.add(all)
            }
     //   }

        setAdapter()
    }


    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allInvoice!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowInvoiceListItemBinding) {
                    val mData = allInvoice!![position]
                    (holder.binding as RowInvoiceListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowInvoiceListItemBinding).tvOrderDate.text =
                        "Invoice Amount : " + Utils.getCurrencyFormate(
                            this@InvoiceListActivity!!, mData.total!!.toFloat()
                        )
                    (holder.binding as RowInvoiceListItemBinding).tvInvoiceDate.text =
                        "Invoice Date : " + mData.orderDate
                    invoice_date = mData!!.orderDate.toString()
                    val yourArray: List<String> = invoice_date.split(" ")
                    invoice_date = yourArray[0]

                    if (mData!!.invoiceType == "Yes") {

                        (holder.binding as RowInvoiceListItemBinding).imgPdf.visibility =
                            View.GONE
                        (holder.binding as RowInvoiceListItemBinding).tvInvoiceType.visibility =
                            View.VISIBLE
                        (holder.binding as RowInvoiceListItemBinding).tvInvoiceType.text =
                            "Invoice Type: Draft"
                    } else {
                        (holder.binding as RowInvoiceListItemBinding).imgPdf.visibility =
                            View.VISIBLE
                        (holder.binding as RowInvoiceListItemBinding).tvInvoiceType.visibility =
                            View.GONE
                    }
                    (holder.binding as RowInvoiceListItemBinding).ivPrint.visibility = View.GONE

                    (holder.binding as RowInvoiceListItemBinding).imgPdf.setOnClickListener {
                        shoProgressDialog()

                        allItem = db!!.getAllInvoiceItem(mData.orderNo!!)
                        invoice_no = mData.orderNo!!
                        fdn_no = mData.fdnNumber.toString()
                        fdn_code = mData.fdnCode.toString()
                        fdn_QR = mData.fdnQR.toString()
                        discountAmt_send = mData.discount!!.toDouble()

                        Handler().postDelayed({
                            calculateOrderPrice("share")
                        }, 300)

                    }


                    holder.binding.root.setOnClickListener {
                        if (mData!!.invoiceType == "Yes") {
                            startActivity(
                                Intent(this@InvoiceListActivity, SalesDraftActivity::class.java)
                                    .putExtra("customerCode", customerCode)
                                    .putExtra("orderNo", mData.orderNo)
                            )
                        } else {
                            startActivity(
                                Intent(this@InvoiceListActivity, InvoiceDetailActivity::class.java)
                                    .putExtra("orderNo", mData.orderNo)
                                    .putExtra("Type", "Invoice")
                            )
                        }
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_invoice_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    override fun onBackPressed() {
        var action = ""
        if (isInvoiceDone) {
            isInvoiceDone = false
            CustomerDetailActivity.InvoiceCount++
            CustomerDetailActivity.completedTask++
        }
        super.onBackPressed()
    }

    private fun calculateOrderPrice(type: String) {
        basisAmount = 0.0
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0
        var mVat=0.0

        Log.e("itemlist", Gson().toJson(allItem))
        for (i in 0 until allItem!!.size) {
            var vat_check=db!!.getItemVATId(allItem[i].itemId.toString())

            if(vat_check!="0") {

                 mVat =
                    (allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) - ((allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) / 1.18).toDouble()
                vatAmt = vatAmt.plus(mVat)
            }else{
                vatAmt = vatAmt.plus(0.0)
            }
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


        /* totalAmt = totalAmt - discountAmt_send
         netAmt = netAmt - discountAmt_send
         discountAmt = itemDiscountAmt*/
        totalAmt = totalAmt - discountAmt_send
        // totalAmt=totalAmt+vatAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt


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
        company_address = mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS).toString()
        company_name = mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME).toString()
        company_email = mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL).toString()

        var customer_address = mCustomer!!.address + "," + mCustomer!!.country_name
        var customer_phone = mCustomer!!.phone

        var salesman_name =
            "Salesman Name: " + mPreferenceManager!!.getUserInfo()!!.data.salesman_name
        var salesman_code = mPreferenceManager!!.getUserInfo()!!.data.salesman_code
        var salesman_ph = mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
        var route = mPreferenceManager!!.getString(Constants.ROUTENAME).toString()

        if (type == "share") {
            val pdfDetails = PdfDetails(
                company_name,
                company_address,
                company_email,
                customer_name,
                invoice_date,
                invoice_no,
                basisAmount.toString(),
                grossAmt.toString(),
                discountAmt_send.toString(),
                discountAmt_send.toString(),
                netAmt.toString(),
                vatAmt.toString(),
                totalAmt.toString(),
                customer_tin,
                customer_address,
                customer_phone,
                fdn_no,
                fdn_code,
                fdn_QR,
                salesman_name,
                salesman_code,
                salesman_ph,
                route,
                mPreferenceManager!!.getString(Constants.FDN_INTEGRATE).toString(),
                allItem
            )
            val pdfConverter = PDFConverter()
            pdfConverter.createPdf(
                this@InvoiceListActivity,
                pdfDetails,
                this@InvoiceListActivity,
                binding.rvList
            )
            dismisDialog()
        }

    }


    fun createPrintSalesData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()

            jDict.put(MyApplication.REQUEST, MyApplication.INVOICE_REQUEST)
            val mainArr = JSONObject()

            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", "")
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
            /*mainArr.put(
                "QR",
                mQRCode
            ) //Load Summary No*/
            mainArr.put(
                "FDN Number",
                fdn_no
            )
            mainArr.put(
                "FDN Code",
                fdn_code
            )
            mainArr.put(
                "QR",
                fdn_QR

            )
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
            for (i in allItem!!) {

                //  for (mUOM in i.itemSelectUOM) {

                //Add Base UOM
                val data = JSONArray()
                data.put("" + (jData.length() + 1))
                data.put(i.itemName) // DESC
                data.put(i.itemUOMUPC) // UOM
                data.put(i.itemQty) //  QTY
                data.put(
                    "" + Utils.getCurrencyFormate2(
                        this,
                        i.itemPrice!!.toDouble()
                    )
                ) // Unit Price
                data.put(
                    "" + Utils.getCurrencyFormate2(
                        this,
                        i.total!!.toDouble()
                    )
                ) // Total
                jData.put(data)
                //  }
            }

            mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, grossAmt.toDouble()))
            mainArr.put(
                "totalDiscount",
                "" + Utils.getCurrencyFormate2(this, discountAmt.toDouble())
            )
            mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt.toDouble()))
            mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmt.toDouble()))

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    private var mDialog: Dialog? = null
    private fun shoProgressDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                return
            }
            mDialog = Dialog(this)
            mDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            mDialog!!.setCancelable(false)
            mDialog!!.window!!.setBackgroundDrawableResource(android.R.color.transparent)
            mDialog!!.setContentView(R.layout.custom_only_progress_dialog)
            mDialog!!.window!!.setLayout(
                ActionBar.LayoutParams.MATCH_PARENT,
                ActionBar.LayoutParams.WRAP_CONTENT
            )
            mDialog!!.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun dismisDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                mDialog!!.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}