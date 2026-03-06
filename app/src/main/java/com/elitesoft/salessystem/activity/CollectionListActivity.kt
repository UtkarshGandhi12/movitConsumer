package com.elitesoft.salessystem.activity

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.interfaces.OnSearchableDialog
import com.elitesoft.salessystem.model.BankData
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.printer.PrintLog
import com.elitesoft.salessystem.printer.TanzaniaPrintLog
import com.elitesoft.salessystem.utils.PrinterHelper
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Calendar
import java.util.Date

class CollectionListActivity : BaseActivity() {

    lateinit var binding: ActivityCollectionListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allCollection: ArrayList<Collection> = ArrayList()
    var arrBank: List<BankData.Data> = ArrayList()
    var arrListBank = arrayOfNulls<String>(2)
    private var mAdapter: CommonAdapter<Collection>? = null
    var outStand = 0.0
    var outStandAmount = 0.0f
    var collectionNo = ""
    var paidAmt = "0"
    var chequeNo = ""
    var chequeDate = ""
    var bankName = ""
    var collectionType = "1"
    var mobile_name = ""
    var mobile_number = ""
    private var jsonArray: JSONArray? = null
    var printer_configue:String=""
    var str_image_bit=""
    var bmpSign: Bitmap? = null
    var strDigitSign = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Collection")

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        binding.txtName.text = mCustomer!!.customerName
        outStand = db!!.getCustomerTotalOutstandingAmt(mCustomer!!.customerId.toString())
        binding.txtAmt.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(
            this@CollectionListActivity!!,
            outStand.toFloat()
        )

        if (outStand > 0) {
            binding.btnPay.visibility = View.VISIBLE
        } else {
            binding.btnPay.visibility = View.INVISIBLE
        }

        allCollection = ArrayList()
        allCollection = db!!.getAllCustomerCollectionList(mCustomer!!.customerId.toString())

        Log.e("collections", Gson().toJson(allCollection))
        setAdapter()

        printer_configue = mPreferenceManager!!.getString(Constants.PRINTER_CONFIGURE).toString()

        arrBank = ArrayList()
        arrBank = db!!.getAllBank()
        getBankName()

        binding.lytPaymentType.setOnClickListener {
            showPaymentType()
        }

        binding.lytBank.setOnClickListener {
            showBank()
        }

        binding.edtChequeDate.setOnClickListener {
            showDateDialog()
        }

        binding.btnPay.setOnClickListener {
            if (isValid()) {

                val alertDialogBuilder =
                    android.app.AlertDialog.Builder(this@CollectionListActivity)
                alertDialogBuilder
                    .setMessage("Are you sure you want to confirm this transaction?")
                    .setCancelable(false)
                    .setPositiveButton("Yes",
                        DialogInterface.OnClickListener { dialog, which ->
                            dialog.dismiss()
                            // addCollection()
                            showCustomerSignCapture()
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
    }

    private fun showDateDialog() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                binding.edtChequeDate.text = "$year-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + String.format("%02d", dayOfMonth)
                chequeDate = "$year-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + String.format("%02d", dayOfMonth)

            },
            year,
            month,
            day
        )

        dpd.show()
    }

    fun addCollection() {

        paidAmt = binding.edtAmount.text.toString()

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


        if (collectionType == "2") {
            bankName = binding.txtBank.text.toString()
            chequeDate = binding.edtChequeDate.text.toString()
            chequeNo = binding.edtChequeNo.text.toString()
            mobile_name = ""
            mobile_number = ""
        } else if (collectionType == "4") {
            bankName = ""
            chequeDate = ""
            chequeNo = ""

            mobile_name = binding.edtMobileMoneyName.text.toString()
            mobile_number = binding.edtMobileMoneyNumber.text.toString()

        } else {
            bankName = ""
            chequeDate = ""
            chequeNo = ""
            mobile_name = ""
            mobile_number = ""
        }
        db!!.insertCollection(
            collectionNo,
            Utils.getCurrentDate(),
            mCustomer!!.customerId.toString(),
            paidAmt,
            chequeNo,
            chequeDate,
            bankName,
            collectionType,
            "2",
            "",
            mobile_name,
            mobile_number,
            str_image_bit,
            mPreferenceManager!!.getString(Constants.TRIPID).toString(),
            AppConstants.Longitude,
            AppConstants.Latitude
        )

        var data: JSONObject? = null
        try {
            jsonArray = createPrintPaymentData(collectionNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }


        for (itm in allCollection) {
            if (paidAmt.toFloat() != 0f) {
                if (itm.remainingAmt!!.toFloat() == paidAmt.toFloat()) {
                    db!!.deleteOutStading(itm.invoiceNo!!)
                    paidAmt = "0"

                } else if (paidAmt.toFloat() > itm.remainingAmt!!.toFloat()) {
                    outStandAmount = paidAmt.toFloat() - itm.remainingAmt!!.toFloat()
                    db!!.deleteOutStading(itm.invoiceNo!!)
                    paidAmt = outStandAmount.toString()

                } else {
                    var rem = itm.paidAmt!!.toFloat() + paidAmt.toFloat()
                    var remaining = itm.remainingAmt!!.toFloat() - paidAmt.toFloat()
                    var credit = itm.remainingAmt!!.toFloat()
                    db!!.updatePaidAmountOutStand(
                        rem.toString(),
                        itm.invoiceNo!!,
                        remaining.toString()
                    )
                    paidAmt = "0"

                }
            }

        }

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.COLLECTION_FROM_LAST, collectionNo)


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

        CustomerDetailActivity.completedTask++

        Utils.dialogPrint(this, object : OnSearchableDialog {

            override fun onItemSelected(selection: String?) {

                if (selection.equals("yes", ignoreCase = true)) {

                    if(printer_configue=="movit") {
                      /*  val printObject = PrintLog(
                            this@CollectionListActivity,
                            this@CollectionListActivity
                        )*/
                        val printObject = TanzaniaPrintLog(
                            this@CollectionListActivity,
                            this@CollectionListActivity
                        )
                        printObject.execute("", jsonArray)
                    }else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelper(
                            this@CollectionListActivity, this@CollectionListActivity
                        )
                        printObject.execute("", jsonArray)
                    } else{
                        val printObject = TanzaniaPrintLog(
                            this@CollectionListActivity,
                            this@CollectionListActivity
                        )
                        printObject.execute("", jsonArray)
                    }
                    //  finish()
                } else {
                    finish()
                }
            }
        })
    }

    private fun isValid(): Boolean {

        if (binding.edtAmount.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter paid amount!")
            return false
        } else if (binding.edtAmount.text.toString().toDouble() > outStand) {
            showSnackBar(this, "You can not enter amount more than total amount!")
            return false
        }
        return true
    }

    private fun showPaymentType() {
        val items = arrayOf<CharSequence>("Cash", "Cheque", "Mobile money")
        val builder = AlertDialog.Builder(this@CollectionListActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Cash") {
                binding.txtPaymentType.setText(items[item])
                binding.lytCheque.visibility = View.GONE
                binding.lytMobileMoney.visibility = View.GONE
                collectionType = "1"
                binding.txtBank.text = "Select Bank"
                binding.edtChequeDate.text = ""
                binding.edtChequeNo.setText("")
            } else if (items[item] == "Cheque") {
                binding.txtPaymentType.setText(items[item])
                binding.lytCheque.visibility = View.VISIBLE
                binding.lytMobileMoney.visibility = View.GONE
                collectionType = "2"
            } else {
                binding.txtPaymentType.setText(items[item])
                binding.lytCheque.visibility = View.GONE
                binding.lytMobileMoney.visibility = View.VISIBLE
                collectionType = "4"
            }
            dialog.dismiss()
        }
        builder.show()
    }

    private fun showBank() {
        val builder = AlertDialog.Builder(this@CollectionListActivity)
        builder.setItems(arrListBank) { dialog, item ->
            binding.txtBank.text = arrListBank[item]
            dialog.dismiss()
        }
        builder.show()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Collection>(allCollection!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowCollecctionListItemBinding) {
                    val mData = allCollection!![position]
                    (holder.binding as RowCollecctionListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowCollecctionListItemBinding).invoiceAmtTv.text =
                        Utils.getCurrencyFormate(
                            this@CollectionListActivity!!,
                            mData.invoiceAmt!!.toFloat()
                        )
                    (holder.binding as RowCollecctionListItemBinding).paidTv.text =
                        Utils.getCurrencyFormate(
                            this@CollectionListActivity!!,
                            mData.paidAmt!!.toFloat()
                        )
                    (holder.binding as RowCollecctionListItemBinding).remainingTv.text =
                        Utils.getCurrencyFormate(
                            this@CollectionListActivity!!,
                            mData.remainingAmt!!.toFloat()
                        )


                    holder.binding.root.setOnClickListener {
//                        startActivity(
//                            Intent(requireContext(), StockRequestDetailActivity::class.java)
//                                .putExtra("loadNo", mData.orderNo)
//                                .putExtra("status", mData.status)
//                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_collecction_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }


    private fun getBankName() {
        var i = 0
        arrListBank = arrayOfNulls<String>(arrBank.size)
        for (mExp in arrBank) {
            arrListBank[i] = mExp.bank_name
            i++
        }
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
            var paidremainingamt=paidAmt.toDouble()
            var paidPrint=paidAmt.toDouble()

            for (itm in allCollection) {
                val data = JSONArray()
                data.put(itm.invoiceNo!!)
                data.put(Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))

                if (paidPrint.toFloat() != 0f) {
                    if (itm.remainingAmt!!.toFloat() == paidPrint.toFloat()) {
                        // db!!.deleteOutStading(itm.invoiceNo!!)
                        //  paidAmt = "0"

                        var outstanding = Utils.getCurrencyFormate2(this, paidPrint.toDouble()).split('.')

                        data.put(
                            "" + "0"
                        )

                        data.put(
                            "" + outstanding[0]
                        )
                        // jData.put(data)

                    } else if (paidPrint.toFloat() > itm.remainingAmt!!.toFloat()) {
                        outStandAmount = paidPrint.toFloat() - itm.remainingAmt!!.toFloat()
                        var outstanding = Utils.getCurrencyFormate2(this, outStandAmount.toDouble()).split('.')
                        var remain = Utils.getCurrencyFormate2(this, 0.0).split('.')
                        var remainingAmt = Utils.getCurrencyFormate2(this, itm.remainingAmt!!.toDouble()).split('.')

                        paidremainingamt=paidremainingamt-itm.remainingAmt!!.toDouble()

                        data.put(
                            "" + remain[0]
                        )

                        data.put(
                            "" + remainingAmt[0]
                        )
                        paidPrint = outStandAmount.toDouble()

                    } else {
                        var rem = itm.paidAmt!!.toFloat() + paidPrint.toFloat()
                        var remaining = itm.remainingAmt!!.toFloat() - paidPrint.toFloat()
                        var credit = itm.remainingAmt!!.toFloat()


                        /*  db!!.updatePaidAmountOutStand(
                              rem.toString(),
                              itm.invoiceNo!!,
                              remaining.toString()
                          )*/

                        // System.out.println("Check--> "+rem+"remaing--> "+remaining)

                        var outstanding = Utils.getCurrencyFormate2(this, remaining.toDouble()).split('.')
                        var remain = Utils.getCurrencyFormate2(this, paidremainingamt.toDouble()).split('.')

                        data.put(
                            "" + outstanding[0]
                        )

                        data.put(
                            "" + remain[0]
                        )

                        data.put(
                            "" + itm.invoiceAmt
                        )
                        jData.put(data)
                        break
                    }
                }

                jData.put(data)
            }

            /* val data = JSONArray()
             data.put(invNum) // DESC
             data.put(Utils.parseDateToddMMyyyy(Utils.getCurrentDate())) //  QTY
             var paidAmountt = Utils.getCurrencyFormate2(this, outStand.toDouble()).split('.')

             data.put(
                 "" + paidAmountt[0]
             )
          */
            var paid=binding.edtAmount.text.toString()
            var paidAmountt1 = Utils.getCurrencyFormate2(this, paid.toDouble()).split('.')
            /*data.put(
                "" + paidAmountt1[0]
            ) // Total
            jData.put(data)*/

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

    fun callbackFunctionExchange() {
        finish()
    }

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@CollectionListActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_cust_sign)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()
        val btn_save = dialog.findViewById<View>(R.id.btn_save) as Button
        val btn_cancel = dialog.findViewById<View>(R.id.btn_Cancel) as Button
        val viewSign: SignaturePad = dialog.findViewById(R.id.signature)

        btn_cancel.setOnClickListener {
            dialog.dismiss()
        }

        btn_save.setOnClickListener {
            dialog.dismiss()

            if (!viewSign.isEmpty()) {

                bmpSign = viewSign.signatureBitmap
                str_image_bit = bitmapToBase64(bmpSign!!)
                System.out.println("bit-->"+str_image_bit)
                //showOnlyProgressDialog()
                addCollection()

            } else {
                val alertDialogBuilder = android.app.AlertDialog.Builder(this@CollectionListActivity)
                alertDialogBuilder
                    .setMessage("Please add signature before proceed!")
                    .setCancelable(false)
                    .setPositiveButton("OK",
                        DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
                // create alert dialog
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                // show it
                alertDialog.show()
            }
        }
    }
    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

}