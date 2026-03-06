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
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.printer.PrintLog
import com.elitesoft.salessystem.utils.PrinterHelper
import com.elitesoft.salessystem.utils.Utils
import org.json.JSONArray
import org.json.JSONObject
import java.util.*

class PaymentDetailActivity : BaseActivity() {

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentDetailBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Payment")

        customerCode = intent.getStringExtra("customerCode").toString()
        mPaidAmount = intent.getStringExtra("invoiceAmount").toString()
        mInvNo = intent.getStringExtra("invoiceNo").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)
        mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())

        binding.txtName.text = mCustomer!!.customerName
        binding.txtAmt.text = Utils.getCurrencyFormate2(this, mPaidAmount.toDouble())
        binding.edtAmount.text = Utils.getCurrencyFormate2(this, mPaidAmount.toDouble())

        binding.btnPay.setOnClickListener {
            val alertDialogBuilder =
                android.app.AlertDialog.Builder(this@PaymentDetailActivity)
            alertDialogBuilder
                .setMessage("Are you sure you want to confirm this transaction?")
                .setCancelable(false)
                .setPositiveButton("Yes",
                    DialogInterface.OnClickListener { dialog, which ->
                        dialog.dismiss()
                        addCollection()
                    })
                .setNegativeButton("No",
                    DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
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
        paidAmt=paidAmt.replace(",","")

      /*  if (collectionNo.isEmpty())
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
        System.out.println("Paid--> "+paidAmt)

        db!!.insertCollection(
            collectionNo,
            Utils.getCurrentDate(),
            mCustomer!!.customerId.toString(),
            paidAmt,
            chequeNo,
            chequeDate,
            bankName,
            collectionType,
            "1",
            mInvNo,
            "",
            "",
            "",
            mPreferenceManager!!.getString(Constants.TRIPID).toString(),
            AppConstants.Longitude,
            AppConstants.Latitude

        )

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

        val transaction = Transaction()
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
        db!!.insertTransaction(transaction)

        Utils.dialogPrint(this, object : OnSearchableDialog {

            override fun onItemSelected(selection: String?) {

                if (selection.equals("yes", ignoreCase = true)) {
                    val printObject = PrinterHelper(
                        this@PaymentDetailActivity,
                        this@PaymentDetailActivity
                    )
                    printObject.execute("", jsonArray)
                   // finish()
                } else {
                    finish()
                }
            }
        })
    }
    fun callbackFunctionExchange() {
        finish()
    }

    override fun onBackPressed() {

        if (mCustomerType == "3") {
            displayAlert(this, "You can not go Back without collecting payment!")
        } else {
            super.onBackPressed()
        }
    }

    fun displayAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, which ->
                binding.btnPay.visibility= View.VISIBLE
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
            mainArr.put("SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString())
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
            var paidAmountt = Utils.getCurrencyFormate2(this, mPaidAmount.toDouble()).split('.')

            data.put(
               ""+ paidAmountt[0]
            )
//            var mBalance = mPaidAmount.toDouble() - paidAmt.toDouble()
//            data.put(
//                "" + Utils.getCurrencyFormate2(
//                    this,
//                    mBalance
//                )
//            )
            var paidAmountt1 = Utils.getCurrencyFormate2(this, paidAmt.toDouble()).split('.')
            data.put(
                "" + paidAmountt1[0]
            ) // Total
            jData.put(data)

           /* mainArr.put("totalPaidAmt", "" + Utils.getCurrencyFormate2(this, paidAmt.toDouble()))*/
            mainArr.put("totalPaidAmt", "" + paidAmountt1[0])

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