package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityPaymentDetailBinding
import com.elitesoft.salessystem.interfaces.OnSearchableDialog
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.printer.PrintLog
import com.elitesoft.salessystem.printer.TanzaniaPrintLog
import com.elitesoft.salessystem.utils.PrinterHelper
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONArray
import org.json.JSONObject
import java.lang.reflect.Type
import java.util.Date


class DirectPaymentDetailActivity : BaseActivity() {

    lateinit var binding: ActivityPaymentDetailBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var mInvNo = ""
    var mPaidAmount = "0"
    var collectionNo = ""
    var paidAmt = "0"
    var collectionType = "1"
    var chequeNo = ""
    var chequeDate = ""
    var bankName = ""
    var mCustomerType: String = "0"
    private var jsonArray: JSONArray? = null
    private var jsonArray_sale: JSONArray? = null
    var printer_configue: String = ""
    private var mInvoiceType: String? = "No"


    var orderDate: String = ""
    var delveryDates: String = ""
    var customerId: String = ""
    var gross: String = ""
    var discount: String = ""
    var net: String = ""
    var vat: String = ""
    var total: String = ""
    var comment: String = ""
    var fdnNumber: String = ""

    var fdnCode: String = ""
    var fdnQR: String = ""
    var str_invoice_total: String = ""
    var discount_type:String=""

    var orderItemsList: ArrayList<ItemData.Data> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentDetailBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    fun callbackFunctionExchange() {
        finish()
    }

    private fun init() {
        setToolbarTitle("Payment")

        customerCode = intent.getStringExtra("customerCode").toString()
        mPaidAmount = intent.getStringExtra("invoiceAmount").toString()
        mInvNo = intent.getStringExtra("invoiceNo").toString()
        mInvoiceType = intent.getStringExtra("invoicetype").toString()
        discount_type = intent.getStringExtra("discount_type").toString()




        mCustomer = db!!.getCustomerDetail(customerCode)
        mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())


        /*   orderDate = intent.getStringExtra("orderDate").toString()*/
        orderDate = Utils.getCurrentDate() + " " + Utils.get24CurrentTime()
        /* delveryDates = intent.getStringExtra("deliveryDate").toString()*/
        delveryDates = Utils.getCurrentDate() + " " + Utils.get24CurrentTime()

        System.out.println("Check--> " + orderDate + ", " + delveryDates)
        customerId = intent.getStringExtra("customerId").toString()
        gross = intent.getStringExtra("gross").toString()

        discount = intent.getStringExtra("discount").toString()
        net = intent.getStringExtra("net").toString()
        vat = intent.getStringExtra("vat").toString()
        total = intent.getStringExtra("total").toString()

        comment = intent.getStringExtra("comment").toString()
        fdnNumber = intent.getStringExtra("fdnNumber").toString()
        fdnCode = intent.getStringExtra("fdnCode").toString()
        fdnQR = intent.getStringExtra("fdnQR").toString()
        str_invoice_total = intent.getStringExtra("invoice_total").toString()


        val strObj = intent!!.getStringExtra("orderItemList")
        val listOfUomType: Type = object : TypeToken<List<ItemData.Data?>?>() {}.type

        System.out.println("pp-->" + strObj)
        orderItemsList = Gson().fromJson(strObj, listOfUomType)



        binding.txtName.text = mCustomer!!.customerName
        binding.txtAmt.text = Utils.getCurrencyFormate2(this, mPaidAmount.toDouble())
        binding.edtAmount.text = Utils.getCurrencyFormate2(this, mPaidAmount.toDouble())

        printer_configue = mPreferenceManager!!.getString(Constants.PRINTER_CONFIGURE).toString()

        binding.btnPay.setOnClickListener {
            binding.btnPay.visibility = View.GONE
            val alertDialogBuilder =
                android.app.AlertDialog.Builder(this@DirectPaymentDetailActivity)
            alertDialogBuilder
                .setMessage("Are you sure you want to confirm this transaction?")
                .setCancelable(false)
                .setPositiveButton("Yes",
                    DialogInterface.OnClickListener { dialog, which ->
                        dialog.dismiss()
                        addCollection()
                    })
                .setNegativeButton("No",
                    DialogInterface.OnClickListener { dialog, which ->
                        binding.btnPay.visibility = View.VISIBLE
                        dialog.dismiss()
                    })
            // create alert dialog
            // create alert dialog
            val alertDialog = alertDialogBuilder.create()
            // show it
            // show it
            alertDialog.show()
        }

    }

    fun addCollection() {

        paidAmt = binding.edtAmount.text.toString()
        paidAmt = paidAmt.replace(",", "")

       /* if (collectionNo.isEmpty())
            Log.e(
                "collectionno",
                mPreferenceManager!!.getString(Constants.COLLECTION_FROM_LAST).toString()
            )
        collectionNo =
            Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.COLLECTION_FROM_LAST).toString(),
                "collection"
            )*/
        collectionNo=db!!.generateCollectionNumber()

        bankName = ""
        chequeDate = ""
        chequeNo = ""

        var mOrder = Order()
        mOrder.orderNo = mInvNo
        mOrder.orderDate = Utils.getCurrentDate() + " " + Utils.get24CurrentTime()
        mOrder.deliveryDate = Utils.getCurrentDate() + " " + Utils.get24CurrentTime()
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = gross
        mOrder.discount = discount
        mOrder.net = net
        mOrder.vat = vat
        mOrder.total = total.toString()
        mOrder.comment = ""
        mOrder.fdnNumber = fdnNumber
        mOrder.fdnCode = fdnCode
        mOrder.fdnQR = fdnQR
        mOrder.customerType = ""
        mOrder.collectionType = "1"
        mOrder.collectionNo = collectionNo
        mOrder.paymentType = "1"
        mOrder.paymentAmount = paidAmt
        mOrder.collectionFrom = "1"
        mOrder.chequeNo = chequeNo
        mOrder.chequeDate = chequeDate
        mOrder.collectionBank = bankName
        mOrder.mobileNumber = ""
        mOrder.mobileName = ""
        mOrder.paymentMode = "Cash"
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)
        mOrder.discount_type=discount_type
        mOrder.latitude = AppConstants.Latitude
        mOrder.longitude=AppConstants.Longitude

        db!!.insertDirectInvoice(mOrder, orderItemsList)

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.COLLECTION_FROM_LAST, collectionNo)

        var data: JSONObject? = null
        try {
            jsonArray = createPrintPaymentData(collectionNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        var data_sale: JSONObject? = null
        try {
            jsonArray_sale = createPrintSalesData(mInvNo)
            data_sale = JSONObject()
            data_sale.put("data", jsonArray_sale as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }


        /*  val transaction = Transaction()
          transaction.tr_type = Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST
          transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
          transaction.tr_customer_num = mCustomer!!.customerCode
          transaction.tr_customer_name = mCustomer!!.customerName
          transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
          transaction.tr_invoice_id = ""
          transaction.tr_order_id = ""
          transaction.tr_collection_id = collectionNo
          transaction.tr_pyament_id = ""
          transaction.tr_printData = data.toString()
          transaction.tr_is_posted = "No"
          db!!.insertTransaction(transaction)*/
        /*if (mInvoiceType == "Draft") {

        } else {*/
        db!!.insertInvoiceCopy(mOrder, orderItemsList)
        //}
        db!!.markForDirectInvoicePost(mInvNo)


        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST
        transaction.tr_date_time = orderDate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = mInvNo
        transaction.tr_order_id = ""
        transaction.tr_collection_id = collectionNo
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data_sale.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)

        Utils.dialogPrint(this, object : OnSearchableDialog {

            override fun onItemSelected(selection: String?) {

                if (selection.equals("yes", ignoreCase = true)) {
                    /*val printObject = PrintLog(
                        this@DirectPaymentDetailActivity,
                        this@DirectPaymentDetailActivity
                    )
                    printObject.execute("", jsonArray)*/
                    if (printer_configue == "movit") {
                        val printObject = TanzaniaPrintLog(
                            this@DirectPaymentDetailActivity,
                            this@DirectPaymentDetailActivity
                        )
                        printObject.execute("", jsonArray)
                    } else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelper(
                            this@DirectPaymentDetailActivity, this@DirectPaymentDetailActivity
                        )
                        printObject.execute("", jsonArray)
                    } else {
                        val printObject = TanzaniaPrintLog(
                            this@DirectPaymentDetailActivity,
                            this@DirectPaymentDetailActivity
                        )
                        printObject.execute("", jsonArray)
                    }
                    //finish()
                } else {
                    finish()
                }
            }
        })
    }

    override fun onBackPressed() {

        // if (mCustomerType == "3") {
        displayAlert(this, "You can not go Back without collecting payment!")
        /*  } else {
              super.onBackPressed()
          }*/
    }

    fun displayAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, which ->
                binding.btnPay.visibility = View.VISIBLE
                dialog.dismiss()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun createPrintPaymentData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.COLLECTION_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON",
                mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put(
                "CUSTOMER",
                mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Invoice#")
            HEADERS.put("Invoice Date")
            HEADERS.put("Due Amount")
            HEADERS.put("Amount Paid")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            val jData = JSONArray()
            val data = JSONArray()
            data.put(invNum) // DESC
            //  data.put(Utils.getTCDueDate(mCustomer!!.credit_days)) // UOM
            data.put(Utils.parseDateToddMMyyyy(Utils.getCurrentDate())) //  QTY

            var paidAmountt = Utils.getCurrencyFormate2(this, paidAmt.toDouble()).split('.')
            data.put(
                "" + paidAmountt[0]
            )
//            var mBalance = mPaidAmount.toDouble() - paidAmt.toDouble()
//            data.put(
//                "" + Utils.getCurrencyFormate2(
//                    this,
//                    mBalance
//                )
//            )

            data.put(
                "" + paidAmountt[0]
            ) // Total
            jData.put(data)

            mainArr.put("totalPaidAmt", "" + paidAmountt[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }


    fun createPrintSalesData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()

            jDict.put(MyApplication.REQUEST, MyApplication.INVOICE_REQUEST)
            val mainArr = JSONObject()

            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            // mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(orderdate))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", delveryDates)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON",
                mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put("FDNCheck", mPreferenceManager!!.getString(Constants.FDN_INTEGRATE))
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
                fdnNumber
            )
            mainArr.put(
                "Verification",
                fdnCode
            )
            mainArr.put(
                "QR",
                fdnQR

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
            val jData = JSONArray()
            for (i in orderItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    /*  data.put(mUOM.uomType) // UOM
                      data.put(mUOM.uomQty) //  QTY*/
                    data.put(mUOM.uomQty + "" + mUOM.uomType)

                    var price = Utils.getCurrencyFormate2(
                        this,
                        mUOM.uomPrice.toDouble()
                    ).split('.')
                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this,
                        mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total

                    jData.put(data)
                }
            }

            var baseAmount = Utils.getCurrencyFormate2(this, total.toDouble()).split('.')
            mainArr.put("totalGross", "" + (baseAmount[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, discount.toDouble()).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vat.toDouble()).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))

            var totalAmtSend = Utils.getCurrencyFormate2(this, gross.toDouble()).split('.')
            mainArr.put("totalAmount", "" + totalAmtSend[0])

            var incVatAmoiunt =
                Utils.getCurrencyFormate2(this, str_invoice_total.toDouble()).split('.')
            mainArr.put("totalAmountIncVat", "" + incVatAmoiunt[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

}