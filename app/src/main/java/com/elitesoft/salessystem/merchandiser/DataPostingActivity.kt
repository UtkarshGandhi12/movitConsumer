package com.elitesoft.salessystem.merchandiser

import android.app.ActionBar
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.PDFConverter
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.FragmentDataPostingBinding
import com.elitesoft.salessystem.databinding.RowItemPostingBinding
import com.elitesoft.salessystem.interfaces.OnSearchableDialog
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.Competitior
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.DeliveryPostData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.PdfDetails
import com.elitesoft.salessystem.model.Survey
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.printer.PrintLog
import com.elitesoft.salessystem.printer.TanzaniaPrintLog
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.SyncData
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * A simple [Fragment] subclass.
 * Use the [DataPostingActivity.newInstance] factory method to
 * create an instance of this fragment.
 */
class DataPostingActivity : BaseActivity() {

    lateinit var binding: FragmentDataPostingBinding
    private var arrData: ArrayList<Transaction> = ArrayList<Transaction>()


    //Share

    var mCustomer: CustomerData.Data? = null
    var allItem: ArrayList<Item> = ArrayList()

    var customer_name: String = ""
    var invoice_date: String = ""
    var company_name: String = ""
    var company_address: String = ""
    var company_email: String = ""
    var customer_tin: String = ""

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
    var printer_configue: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentDataPostingBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Data Posting")
        setNavigationView()
        mPreferenceManager = SharedPreferenceManager(this@DataPostingActivity)
        printer_configue = mPreferenceManager!!.getString(Constants.PRINTER_CONFIGURE).toString()

        registerReceiver(broadcastReceiver, IntentFilter(SyncData.BROADCAST_ACTION))

        db = DatabaseHandler(this)
        arrData = db!!.getAllTransactions()
        setAdapter()

        binding.chk.setOnCheckedChangeListener { buttonView, isChecked ->
            if (arrData.size > 0) {
                var type = ""
                if (isChecked) {
                    type = "true"
                } else {
                    type = "false"
                }
                for (i in 0 until arrData.size) {
                    val item = arrData[i]
                    if ((item.tr_is_posted == "Fail" || item.tr_is_posted ==
                                "No")
                    ) {
                        arrData[i].tr_isCheck = type
                    }
                }
                setAdapter()
            }
        }

        binding.btnSync.setOnClickListener {
            getCustomerList()
            for (i in 0 until arrData.size) {
                Log.e("datapost", arrData[i].tr_is_posted + " " + arrData[i].tr_isCheck)
                val item = arrData[i]
                if (item.tr_isCheck == "true" || item.tr_isCheck == "false") {
                    if ((item.tr_is_posted == "Fail" || item.tr_is_posted == "No"
                                || item.tr_is_posted == "")
                    ) {

                        when (item.tr_type) {
                            Constants.TRANSACTION_TYPES.LoadConfirmation_TR -> db!!.markForLoadConnfirmPost(
                                item.tr_invoice_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_LOAD_REQUEST -> db!!.markForLoadOrderPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> db!!.markForInvoicePost(
                                item.tr_invoice_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> db!!.markForDirectInvoicePost(
                                item.tr_invoice_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> db!!.markForSamplePost(
                                item.tr_invoice_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_EXCHANGE_REQUEST -> db!!.markForExchangePost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> db!!.markForOrderPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> db!!.markForReturnPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> db!!.markForCollectionPost(
                                item.tr_collection_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL -> db!!.markForToolPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_EXP -> db!!.markForToolExpPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_DER -> db!!.markForToolDerPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_PLANOGRAM -> db!!.markForPlanogramPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_COMPLAINT_FEEDBACK -> db!!.markForComplaintPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_ASSIGN_TASK -> db!!.markForTaskPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_CASH_DEPOSIT -> db!!.markForCashDepositPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_UNLOAD_REQUEST -> db!!.markForUnloadPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_EXPENSE_REQUEST ->
                                if (!db!!.checkExpenseExist(item.tr_order_id!!)) {
                                    db!!.markForExpensePost(
                                        item.tr_order_id!!
                                    )
                                }

                            Constants.TRANSACTION_TYPES.TT_COMPETITIOR_REQUEST ->
                                if (!db!!.checkCompetitorExist(item.tr_order_id!!)) {
                                    db!!.markForCompetitorPost(
                                        item.tr_order_id!!
                                    )
                                }

                            Constants.TRANSACTION_TYPES.TT_DELIVERY_REQUEST ->
                                if (!db!!.checkDeliveryPostExist(item.tr_order_id!!)) {
                                    db!!.markForDeliveryPost(
                                        item.tr_order_id!!
                                    )
                                }

                            Constants.TRANSACTION_TYPES.TT_CUSTOMER_REQUEST
                            -> db!!.markForCustomerPost(
                                item.tr_order_id!!
                            )

                            Constants.TRANSACTION_TYPES.TT_EDS_CUSTOMER_REQUEST
                            -> db!!.markForEdsCustomerPost(
                                item.tr_order_id!!
                            )


                            Constants.TRANSACTION_TYPES.TT_SURVEY_REQUEST -> db!!.markForSurveyPost(
                                item.tr_order_id!!
                            )
                        }
                    }
                }
            }

            if (Utils.isNetworkAvailable(this)) {
                Utils.createBackgroundJob(this)
            }
        }
        // return binding.root
    }

    private fun getCustomerList() {
        Utils.showOnlyProgressDialog(this)

        var mROuteId = mPreferenceManager!!.getUserId()
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)
        var mURL = MyApplication.ROUTE_CUSTOMER_LIST + mCustomerType + "/" + mROuteId

        try {

            ApiClient.getClient(this).getRouteCustomerList(mURL)
                .enqueue(object : Callback<CustomerData> {
                    override fun onResponse(
                        call: Call<CustomerData>, response: Response<CustomerData>
                    ) {
                        Utils.dismissDialog()
                        Log.e("counstomer_res", response.toString())
                        Log.e("counstomer_res", response.body().toString())
                        if (response.body() != null) {

                            if (response.isSuccessful) {
                                Log.e(
                                    "insertcustomer",
                                    response.body()
                                        .toString() + " " + mCustomerType + "/" + mROuteId
                                )
                                if (response.body()!!.status == 1) {
                                    db!!.insertCustomer(response.body()!!.data)
                                }
                            } else {
                                Log.e(
                                    "insertcustomer",
                                    response.body()
                                        .toString() + " " + mCustomerType + "/" + mROuteId
                                )

                            }
                        } else {
//                            Toast.makeText(applicationContext, "Data Not Found", Toast.LENGTH_SHORT).show()
                        }


                    }

                    override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                        //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                        Utils.dismissDialog()
                    }
                })

        } catch (e: Exception) {
            Log.e("counstomer_e", e.toString())

        }


    }

    inner class TransactionAdapter(
        var context: Context,
        var mList: ArrayList<Transaction>?
    ) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding =
                RowItemPostingBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
            return ViewHolder(binding)
        }

        override fun getItemCount(): Int {
            return mList!!.size
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {

            val item = mList!![holder.adapterPosition]

            when (item.tr_type) {
                Constants.TRANSACTION_TYPES.LoadConfirmation_TR -> {
                    (holder.binding).tvType.setText("LC")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).tvTransaction.setText(item.tr_invoice_id)

                    (holder.binding).layShareJson.setOnClickListener {

                        val jObj = getLCForPost(item.tr_invoice_id)
                        Log.d("responseLC", "Body: ${jObj}")
                        // renderPdf(jObj.toString())

                    }
                }

                Constants.TRANSACTION_TYPES.TT_LOAD_REQUEST -> {
                    (holder.binding).tvType.setText("LR")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getLoadRequestForPost(item.tr_order_id)
                        Log.d("responseLR", "Body: ${jObj}")
                        //renderPdf(jObj.toString())
                        /*val jsonFile = writeJsonToFile(context, jObj.toString(),item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }*/
                    }
                }

                Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> {
                    (holder.binding).tvType.setText("SI")
                    (holder.binding).layShare.visibility = View.VISIBLE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_invoice_id)

                    //Share
                    (holder.binding).layShare.setOnClickListener {
                        shoProgressDialog()
                        allItem = db!!.getAllInvoiceItem(item.tr_invoice_id!!)

                        mCustomer = db!!.getCustomerDetail(item.tr_customer_num!!)

                        invoice_date = item!!.tr_date_time.toString()
                        val yourArray: List<String> = invoice_date.split(" ")
                        invoice_date = yourArray[0]

                        var allInvoice =
                            db!!.getPostInvoiceDetailSync(item.tr_invoice_id!!.toString())
                        customer_name = item.tr_customer_name!!
                        invoice_no = item.tr_invoice_id!!
                        fdn_no = allInvoice.fdnNumber.toString()
                        fdn_code = allInvoice.fdnCode.toString()
                        fdn_QR = allInvoice.fdnQR.toString()
                        discountAmt_send = allInvoice.discount!!.toDouble()
                        Handler().postDelayed({
                            calculateOrderPrice()
                        }, 300)
                        /* if (item.tr_is_posted.equals("Yes")) {
                             customer_name = item.tr_customer_name!!
                             invoice_no = item.tr_invoice_id!!
                             fdn_no = allInvoice.fdnNumber.toString()
                             fdn_code = allInvoice.fdnCode.toString()
                             fdn_QR = allInvoice.fdnQR.toString()
                             calculateOrderPrice()
                         } else if (item.tr_is_posted.equals("Fail")) {
                             Utils.displayAlert(this@DataPostingActivity, item.tr_message!!)
                         } else {
                             Utils.displayAlert(this@DataPostingActivity, item.tr_message!!)
                         }*/

                    }

                    (holder.binding).layShareJson.setOnClickListener {

                        val jObj = getInvoiceForPost(item.tr_invoice_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile =
                            writeJsonToFile(context, jObj.toString(), item.tr_invoice_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> {
                    (holder.binding).tvType.setText("SI")
                    (holder.binding).layShare.visibility = View.VISIBLE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_invoice_id)

                    //Share

                    (holder.binding).layShare.setOnClickListener {
                        shoProgressDialog()
                        allItem = db!!.getAllInvoiceItem(item.tr_invoice_id!!)

                        mCustomer = db!!.getCustomerDetail(item.tr_customer_num!!)

                        invoice_date = item!!.tr_date_time.toString()
                        val yourArray: List<String> = invoice_date.split(" ")
                        invoice_date = yourArray[0]

                        var allInvoice = db!!.getPostDirectInvoiceDetaiSync(item.tr_invoice_id!!)

                        customer_name = item.tr_customer_name!!
                        invoice_no = item.tr_invoice_id!!
                        fdn_no = allInvoice.fdnNumber.toString()
                        fdn_code = allInvoice.fdnCode.toString()
                        fdn_QR = allInvoice.fdnQR.toString()
                        discountAmt_send = allInvoice.discount!!.toDouble()
                        Handler().postDelayed({
                            calculateOrderPrice()
                        }, 300)

                        /* if (item.tr_is_posted.equals("Yes")) {
                             customer_name = item.tr_customer_name!!
                             invoice_no = item.tr_invoice_id!!
                             fdn_no = allInvoice.fdnNumber.toString()
                             fdn_code = allInvoice.fdnCode.toString()
                             fdn_QR = allInvoice.fdnQR.toString()
                             Handler().postDelayed({
                                 calculateOrderPrice()
                             }, 300)
                         } else if (item.tr_is_posted.equals("Fail")) {
                             Utils.displayAlert(this@DataPostingActivity, item.tr_message!!)
                         } else {
                             Utils.displayAlert(this@DataPostingActivity, item.tr_message!!)
                         }*/

                    }

                    (holder.binding).layShareJson.setOnClickListener {

                        val jObj = getDirectInvoiceForPost(item.tr_invoice_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //  renderPdf(jObj.toString())
                        val jsonFile =
                            writeJsonToFile(context, jObj.toString(), item.tr_invoice_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> {
                    (holder.binding).tvType.setText("SAM")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_invoice_id)

                    (holder.binding).layShareJson.setOnClickListener {

                        val jObj = getSampleForPost(item.tr_invoice_id)
                        Log.d("responseSample", "Body: ${jObj}")
                        //renderPdf(jObj.toString())
                        val jsonFile =
                            writeJsonToFile(context, jObj.toString(), item.tr_invoice_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }

                    }
                }

                Constants.TRANSACTION_TYPES.TT_EXCHANGE_REQUEST -> {
                    (holder.binding).tvType.setText("EX")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {

                        val jObj = getExchangeForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        renderPdf(jObj.toString())


                    }
                }

                Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> {
                    (holder.binding).tvType.setText("OR")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getOrderForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }

                    }
                }

                Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> {
                    (holder.binding).tvType.setText("RT")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getReturnForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> {
                    (holder.binding).tvType.setText("CL")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvCode.visibility = View.VISIBLE
                    (holder.binding).tvCustomer.visibility = View.VISIBLE
                    (holder.binding).tvCode.setText("Code:" + item.tr_customer_num)
                    (holder.binding).tvCustomer.setText("Name:" + item.tr_customer_name)
                    (holder.binding).tvTransaction.setText("TN:" + item.tr_collection_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getCollectionForPost(item.tr_collection_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile =
                            writeJsonToFile(context, jObj.toString(), item.tr_collection_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_UNLOAD_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).tvType.setText("UL")
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getUnloadForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_DELIVERY_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("DEL")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getDeliveryForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //  renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }


                Constants.TRANSACTION_TYPES.TT_EXPENSE_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("EXP")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getExpenseForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //  renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("TOOL")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)
                }

                Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_EXP -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("TLEXP")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)
                }

                Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_DER -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("TLDER")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)
                }

                Constants.TRANSACTION_TYPES.TT_PLANOGRAM -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("PLNG")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)
                }

                Constants.TRANSACTION_TYPES.TT_ASSIGN_TASK -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("TASK")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)
                }

                Constants.TRANSACTION_TYPES.TT_CASH_DEPOSIT -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("CASH")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)


                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getCashDepositForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }

                }

                Constants.TRANSACTION_TYPES.TT_COMPLAINT_FEEDBACK -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("CN")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getComplainForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }


                /*  Constants.TRANSACTION_TYPES.TT_DELIVERY_REQUEST -> {
                      (holder.binding).tvCode.visibility = View.GONE
                      (holder.binding).tvCustomer.visibility = View.GONE
                      (holder.binding).layShare.visibility = View.GONE
                      (holder.binding).tvType.setText("DEL")
                      (holder.binding).tvTransaction.setText(item.tr_order_id)
                  }*/

                Constants.TRANSACTION_TYPES.TT_COMPETITIOR_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("CC")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getCompetitiorForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_CUSTOMER_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("CUS")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)


                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getCustomerForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_EDS_CUSTOMER_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).layShare.visibility = View.GONE
                    (holder.binding).tvType.setText("ECUS")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getEdsCustomerForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        //renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }

                Constants.TRANSACTION_TYPES.TT_SURVEY_REQUEST -> {
                    (holder.binding).tvCode.visibility = View.GONE
                    (holder.binding).tvCustomer.visibility = View.GONE
                    (holder.binding).tvType.setText("SUR")
                    (holder.binding).tvTransaction.setText(item.tr_order_id)

                    (holder.binding).layShareJson.setOnClickListener {
                        val jObj = getSurveyForPost(item.tr_order_id!!)
                        Log.d("responseBodyss", "Body: ${jObj}")
                        // renderPdf(jObj.toString())
                        val jsonFile = writeJsonToFile(context, jObj.toString(), item.tr_order_id!!)
                        // Share the file via WhatsApp
                        jsonFile?.let {
                            shareFile(context, it)
                        }
                    }
                }
            }

            Log.e("fkd", item.tr_is_posted.toString())
            if (item.tr_is_posted.equals("Yes")) {
                (holder.binding).ivSync.setImageResource(R.drawable.ic_icon_verified_sel)
                (holder.binding).ivInfo.visibility = View.GONE
                (holder.binding).layShareJson.visibility = View.VISIBLE
            } else if (item.tr_is_posted.equals("Fail")) {
                (holder.binding).ivSync.setImageResource(R.drawable.ic_action_sync)
                (holder.binding).ivInfo.visibility = View.VISIBLE
                (holder.binding).layShareJson.visibility = View.VISIBLE
            } else {
                (holder.binding).ivSync.setImageResource(R.drawable.ic_action_sync)
                (holder.binding).ivInfo.visibility = View.GONE
                (holder.binding).layShareJson.visibility = View.VISIBLE
            }
            (holder.binding).chkRow.isChecked = item.tr_isCheck.equals("true")
            holder.binding.executePendingBindings()

            holder.binding.ivInfo.setOnClickListener {
                Utils.displayAlert(this@DataPostingActivity, item.tr_message!!)
            }

            holder.binding.ivPrint.setOnClickListener {

                var jsonArray: JSONArray? = null
                try {

                    var jsonString = item.tr_printData
                    jsonString = Utils.decodeString(jsonString!!.replace("%".toRegex(), "123ABC"))
                    val jsonObject = JSONObject(jsonString.replace("123ABC".toRegex(), "%"))
                    jsonArray = jsonObject.getJSONArray("data")

                    Utils.dialogPrint(this@DataPostingActivity, object :
                        OnSearchableDialog {

                        override fun onItemSelected(selection: String?) {

                            if (selection.equals("yes", ignoreCase = true)) {

                                /* val printObject = PrinterHelper(
                                     this@DataPostingActivity,
                                     this@DataPostingActivity
                                 )*/
                                if (printer_configue == "movit") {
                                    val printObject = PrintLog(
                                        this@DataPostingActivity,
                                        this@DataPostingActivity
                                    )
                                    printObject.execute("", jsonArray)
                                } else if (printer_configue == "ssevdv") {
                                    val printObject = PrintLog(
                                        this@DataPostingActivity,
                                        this@DataPostingActivity
                                    )
                                    printObject.execute("", jsonArray)
                                } else {
                                    val printObject = TanzaniaPrintLog(
                                        this@DataPostingActivity,
                                        this@DataPostingActivity
                                    )
                                    printObject.execute("", jsonArray)
                                }

                            }
                        }
                    })

                } catch (e: java.lang.Exception) {
                    e.printStackTrace()
                }
            }

            holder.binding.ivSync.setOnClickListener {

                if ((item.tr_is_posted == "Fail") || item.tr_is_posted == "No") {
                    when (item.tr_type) {


                        Constants.TRANSACTION_TYPES.LoadConfirmation_TR -> db!!.markForLoadConnfirmPost(
                            item.tr_invoice_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_LOAD_REQUEST -> db!!.markForLoadOrderPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> db!!.markForInvoicePost(
                            item.tr_invoice_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> db!!.markForDirectInvoicePost(
                            item.tr_invoice_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> db!!.markForSamplePost(
                            item.tr_invoice_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_EXCHANGE_REQUEST -> db!!.markForExchangePost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> db!!.markForOrderPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> db!!.markForReturnPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> db!!.markForCollectionPost(
                            item.tr_collection_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_UNLOAD_REQUEST -> db!!.markForUnloadPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_EXPENSE_REQUEST -> db!!.markForExpensePost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL -> db!!.markForToolPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_EXP -> db!!.markForToolExpPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_DER -> db!!.markForToolDerPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_PLANOGRAM -> db!!.markForPlanogramPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_COMPLAINT_FEEDBACK -> db!!.markForComplaintPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_ASSIGN_TASK -> db!!.markForTaskPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_CASH_DEPOSIT -> db!!.markForCashDepositPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_COMPETITIOR_REQUEST -> db!!.markForCompetitorPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_DELIVERY_REQUEST -> db!!.markForDeliveryPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_CUSTOMER_REQUEST -> db!!.markForCustomerPost(
                            item.tr_order_id!!
                        )

                        Constants.TRANSACTION_TYPES.TT_EDS_CUSTOMER_REQUEST
                        -> db!!.markForEdsCustomerPost(
                            item.tr_order_id!!
                        )


                        Constants.TRANSACTION_TYPES.TT_SURVEY_REQUEST -> db!!.markForSurveyPost(
                            item.tr_order_id!!
                        )
                    }

                    Log.e("jkdf", "lkdjf")

                    if (Utils.isNetworkAvailable(this@DataPostingActivity)) {
                        Utils.createBackgroundJob(this@DataPostingActivity)
                    }
                }
            }

        }


        inner class ViewHolder(val binding: RowItemPostingBinding) :
            RecyclerView.ViewHolder(binding.root) {
        }
    }

    fun setAdapter() {
        var mAdapter = TransactionAdapter(this, arrData)
        binding.rvList.adapter = mAdapter
    }

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            arrData.clear()
            arrData = db!!.getAllTransactions()
            if (binding.rvList != null) {
                setAdapter()
            }
        }
    }

    fun enableDisable() {
        arrData.clear()
        arrData = db!!.getAllTransactions()
        setAdapter()
    }

    private fun calculateOrderPrice() {
        basisAmount = 0.0
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0
        var mVat = 0.0

        Log.e("itemlist", Gson().toJson(allItem))
        for (i in 0 until allItem!!.size) {
            var vat_check = db!!.getItemVATId(allItem[i].itemId.toString())
            if (vat_check != "0") {

                mVat =
                    (allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) - ((allItem[i]!!.itemQty!!.toFloat() * allItem[i]!!.itemPrice!!.toDouble()) / 1.18).toDouble()
                vatAmt = vatAmt.plus(mVat)
            } else {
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

        var salesman_name = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
        var salesman_code = mPreferenceManager!!.getUserInfo()!!.data.salesman_code
        var salesman_ph = mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
        var route = mPreferenceManager!!.getString(Constants.ROUTENAME).toString()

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
            this@DataPostingActivity,
            pdfDetails,
            this@DataPostingActivity,
            binding.rvList
        )
        dismisDialog()

    }

    fun callbackFunctionExchange() {
        startActivity(Intent(me, DataPostingActivity::class.java))
        finish()
    }

    //Share Unsyc data

    fun getLoadRequestForPost(trOrderId: String?): JsonObject? {

        val mOrder: Order = db!!.getPostLoaRequestDetailSync(trOrderId)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostLoadRequestItem(trOrderId!!)

        try {
            jObj.addProperty("load_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("load_date", mOrder.orderDate)
            /*  jObj.addProperty("trip_id", "1")*/
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            jObj.addProperty("status", "pending")
            jObj.addProperty("total_load_value", mOrder.total)
            jObj.add("Details", jsonArray)

            //  renderPdf(jObj.toString())
            var jsonFile = writeJsonToFile(
                this,
                jObj.toString(),
                trOrderId!!
            )
            // Share the file via WhatsApp
            jsonFile?.let {
                shareFile(this, it)
            }
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getLCForPost(trInvoiceId: String?): JsonObject? {

        val mOrder: Order = db!!.getPostLCRequestDetailSync(trInvoiceId)

        val jObj = JsonObject()

        try {
            jObj.addProperty("load_number", trInvoiceId)
            jObj.addProperty("load_id", mOrder.lob_id)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("region_id", mPreferenceManager!!.getString(Constants.REGIONID))
            jObj.addProperty("subregion_id", mPreferenceManager!!.getString(Constants.SUB_REGIONID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty(
                "distributor_id",
                mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )
            jObj.addProperty("status", "confirm")
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("sign", mOrder.signature)

            var jsonFile = writeJsonToFile(
                this,
                jObj.toString(),
                trInvoiceId!!
            )
            // Share the file via WhatsApp
            jsonFile?.let {
                shareFile(this, it)
            }
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getInvoiceForPost(trInvoiceId: String): JsonObject? {

        val mOrder: Order = db!!.getPostInvoiceDetailSync(trInvoiceId!!)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostInvoiceItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("invoice_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("discount_type", mOrder.discount_type)
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_name", mOrder.customerId.toString())
            jObj.addProperty("delivery_date", mOrder.orderDate.toString())
            jObj.addProperty("invoice_date", mOrder.orderDate.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            /*  jObj.addProperty("total_invoice_value", mOrder.net)*/

            jObj.addProperty("footer_total", mOrder.total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)

            /*  jObj.addProperty("total_gross", mOrder.gross)*/
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)
            jObj.addProperty("is_exchange", mOrder.isExchange)
            if (mOrder.isExchange == "0") {
                jObj.addProperty("ura_invoiceNo", mOrder.fdnNumber)
                jObj.addProperty("ura_antifakeCode", mOrder.fdnCode)
                jObj.addProperty("ura_qrCode", mOrder.fdnQR)
                jObj.addProperty("total_invoice_value", gross_total)
                jObj.addProperty("total_gross", gross_total_send.toString())

            } else {
                // jObj.addProperty("total_invoice_value", gross_total_send.toString())
                jObj.addProperty("total_invoice_value", gross_total.toString())
                jObj.addProperty("total_gross", gross_total)
            }
            jObj.add("items", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Direct Invoice
    private fun getDirectInvoiceForPost(trOrderId: String): JsonObject? {

        val mOrder: Order = db!!.getPostDirectInvoiceDetaiSync(trOrderId)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostInvoiceItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("invoice_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("discount_type", mOrder.discount_type)
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_name", mOrder.customerId.toString())
            jObj.addProperty("delivery_date", mOrder.orderDate.toString())
            jObj.addProperty("invoice_date", mOrder.orderDate.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            /*   jObj.addProperty("total_invoice_value", mOrder.net)*/
            jObj.addProperty("total_invoice_value", gross_total)
            jObj.addProperty("footer_total", mOrder.total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("total_gross", gross_total_send.toString())
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)

            jObj.addProperty("ura_invoiceNo", mOrder.fdnNumber)
            jObj.addProperty("ura_antifakeCode", mOrder.fdnCode)
            jObj.addProperty("ura_qrCode", mOrder.fdnQR)

            jObj.addProperty("payment_type", mOrder.paymentType)

            jObj.addProperty("collection_number", mOrder.collectionNo)
            jObj.addProperty("cheque_no", mOrder.chequeNo)
            jObj.addProperty("cheque_date", mOrder.chequeDate)
            jObj.addProperty("paid_amount", mOrder.paymentAmount)
            jObj.addProperty("collection_type", mOrder.collectionType)
            jObj.addProperty("collection_from", mOrder.collectionFrom)
            jObj.addProperty("mobile_money_number", mOrder.mobileNumber)
            jObj.addProperty("mobile_money_name", mOrder.mobileName)
            jObj.addProperty("account_no", "")
            jObj.addProperty("branch_name", "")

            jObj.add("items", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Sample
    private fun getSampleForPost(trInvoiceId: String?): JsonObject? {

        val mOrder: Order = db!!.getPostSampleDetailSync(trInvoiceId!!)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostSampleItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("invoice_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty("company_id", "1")
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))

            jObj.add("items", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    //Exchange
    private fun getExchangeForPost(trOrderId: String?): JsonObject? {

        val mOrder: Order = db!!.getPostExchangeDetailSync(trOrderId!!)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostInvoiceExchangeItem(mOrder.invoiceNo!!)

        try {
            jObj.addProperty("exchange_number", mOrder.orderNo)
            jObj.addProperty("exchange_date", mOrder.orderDate)
            jObj.addProperty("exchange_amount", mOrder.total)
            jObj.addProperty("invoice_code", mOrder.invoiceNo)
            jObj.addProperty("return_code", mOrder.returnNo)
            jObj.addProperty("amount", mOrder.gross)
            //  jObj.addProperty("amount", gross_total_send)
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)

            jObj.add("Invoice", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Order
    private fun getOrderForPost(trOrderId: String): JsonObject? {

        val mOrder: Order = db!!.getPostOrderDetailSync(trOrderId!!)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostOrderItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("order_number", mOrder.orderNo)
            jObj.addProperty("latitude", mOrder.latitude)
            jObj.addProperty("longitude", mOrder.longitude)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("order_date", mOrder.orderDate)
            jObj.addProperty("route_delivery_date", mOrder.deliveryDate)
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency_id", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            //jObj.addProperty("total_invioce_value", mOrder.total)
            jObj.addProperty("footer_total", gross_total.toString())
            jObj.addProperty("total_invioce_value", mOrder.total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("total_gross", gross_total_send.toString())
            // jObj.addProperty("total_gross", mOrder.basicAmount)
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("is_deliver", "0")
            jObj.add("Item", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Return

    private fun getReturnForPost(trOrderId: String): JsonObject? {

        val mOrder: Order = db!!.getPostReturnDetailSync(trOrderId!!)

        val jObj = JsonObject()

        val jsonArray = db!!.getPostReturnItem(mOrder.orderNo!!)

        try {
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()

            jObj.addProperty("return_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("order_date", mOrder.orderDate)
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_name", mOrder.customerId.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            // jObj.addProperty("total_invoice_value", mOrder.total)
            jObj.addProperty("total_invoice_value", gross_total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("total_gross", gross_total_send)
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("against_invoice", mOrder.returnType)
            jObj.addProperty("is_exchange", mOrder.isExchange)
            jObj.addProperty("fdn", mOrder.invoiceType)
            jObj.addProperty("invoice_id", mOrder.invoiceId)
            jObj.add("Item", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Collection

    private fun getCollectionForPost(trOrderId: String): JsonObject? {

        val mOrder: Collection = db!!.getPostCollectionDetailSync(trOrderId!!)

        val jObj = JsonObject()

        try {
            jObj.addProperty("collection_number", mOrder.collectionNo)
            jObj.addProperty("latitude", mOrder.latitude)
            jObj.addProperty("longitude", mOrder.longitude)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.tripId)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            jObj.addProperty("cheque_no", mOrder.chequeNo)
            jObj.addProperty("cheque_date", mOrder.chequeDate)
            jObj.addProperty("paid_amount", mOrder.paidAmt)
            jObj.addProperty("collection_type", mOrder.collectionType)
            jObj.addProperty("collection_from", mOrder.collectionFrom)
            jObj.addProperty("mobile_money_number", mOrder.mobileNumber)
            jObj.addProperty("mobile_money_name", mOrder.mobileName)
            jObj.addProperty("account_no", "")
            jObj.addProperty("branch_name", "")
            jObj.addProperty("images", mOrder.image)


            if (mOrder.collectionFrom == "1") {

                val list = JsonArray()

                val mItem = JsonObject()
                //only one column
                mItem.addProperty(
                    "invoice_id", mOrder.invoiceId
                )
                mItem.addProperty(
                    "paid_amount", mOrder.paidAmt
                )
                mItem.addProperty(
                    "invoice_number", mOrder.invoiceId
                )
                list.add(mItem)
                jObj.add("Item", list)
            }
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    //Unload

    private fun getUnloadForPost(trOrderId: String): JsonObject? {

        val mOrder: Order = db!!.getPostUnloadDetailSync(trOrderId!!)

        val jObj = JsonObject()

        val jsonItemArray = db!!.getPostUnloadItem(mOrder.orderNo!!, "2")
        val jsonVarArray = db!!.getPostUnloadItem(mOrder.orderNo!!, "1")
        val jsonBadArray = db!!.getPostUnloadItem(mOrder.orderNo!!, "3")
        val jsonDamageArray = db!!.getPostDamageUnloadItem(mOrder.orderNo!!, "4")

        try {
            jObj.addProperty("unload_code", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.add("items", jsonItemArray)
            jObj.add("stock_variance", jsonVarArray)
            jObj.add("return_stock", jsonBadArray)
            jObj.add("stock_damages", jsonDamageArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }

    //Complaint
    private fun getComplainForPost(trOrderId: String): JsonObject? {

        val mComplain = db!!.getPostComplainItemSync(trOrderId!!)
        val jObj = JsonObject()

        try {
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            // jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("customer_id", mComplain.customerId)
            jObj.addProperty("complaint_no", mComplain.complaintId)
            jObj.addProperty("about", mComplain.title)
            jObj.addProperty("brand", mComplain.category)
            jObj.addProperty("item", mComplain.item)
            jObj.addProperty("complain", mComplain.description)
            jObj.addProperty("status", mComplain.status)
            jObj.addProperty("complaint_image", mComplain.images)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Expenses

    private fun getExpenseForPost(trOrderId: String): JsonObject? {

        val mOrder: Expense = db!!.getPostExpenseDetailSync(trOrderId!!)
        val jObj = JsonObject()

        try {
            jObj.addProperty("expense_no", mOrder.expenseNo)
            jObj.addProperty("salesman_name", mPreferenceManager!!.getUserId())
            jObj.addProperty("expense_type", mOrder.expenseTypeId)
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("expense_date", mOrder.date)
            jObj.addProperty("expense_amount", mOrder.amount)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))


            jObj.addProperty("comment", mOrder.comment)
            jObj.addProperty("currency", mOrder.currency)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)

            // jObj.addProperty("route_id", mOrder.route)

            jObj.addProperty("image1", mOrder.image1)
            jObj.addProperty("image2", mOrder.image2)
            jObj.addProperty("image3", mOrder.image3)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Competitior

    private fun getCompetitiorForPost(trOrderId: String): JsonObject? {

        val mOrder: Competitior = db!!.getPostCompetitorDetailSync(trOrderId!!)
        val jObj = JsonObject()

        try {
            jObj.addProperty("competitior_no", mOrder.competitiorNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("company_name", mOrder.companyName)
            jObj.addProperty("brand", mOrder.brandame)
            jObj.addProperty("item_name", mOrder.itemName)
            jObj.addProperty("price", mOrder.itemPrice)
            jObj.addProperty("promotions", "1")
            jObj.addProperty("notes", mOrder.note)
            jObj.addProperty("distributer_name", "all")
            jObj.addProperty("competitor_images1", mOrder.image1)
            jObj.addProperty("competitor_images2", mOrder.image2)
            jObj.addProperty("competitor_images3", mOrder.image3)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Delivery

    private fun getDeliveryForPost(trOrderId: String): JsonObject? {

        val mOrder: DeliveryPostData = db!!.getPostDeliveryDetailSync(trOrderId)
        val jObj = JsonObject()

        try {
            jObj.addProperty("delivery_id", mOrder.orderNo)
            jObj.addProperty("dl_confirmation_timestamp", mOrder.orderDate)
            jObj.addProperty("clicked_photo", mOrder.image1)
            jObj.addProperty("sign", mOrder.image2)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Surevry
    private fun getSurveyForPost(trOrderId: String): JsonObject? {

        val mOrder: Survey = db!!.getPostSurveyDetailSync(trOrderId)

        var jObj = JsonObject()
        val jsonArray = db!!.getPostSurveyAnswer(mOrder.uniqueId!!)

        try {
            jObj.addProperty("survey_id", mOrder.surveyId)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("customer_id", mOrder.customerId)
            jObj.addProperty("phone_no", "")
            jObj.addProperty("surveyNo", mOrder.uniqueId)
            jObj.add("answer1", jsonArray)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }

    fun getCustomerForPost(trOrderId: String): JsonObject? {
        var jObj = JsonObject()
        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
            try {
                jObj = db!!.getPostEdsUpdateCustomerDetailSync(trOrderId)
                jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
                jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
                jObj.addProperty(
                    "distributor_id",
                    mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
                )
                System.out.println("esit->"+trOrderId)
            } catch (e: JsonIOException) {
                e.printStackTrace()
            }
        } else {


            try {
                jObj = db!!.getPostCustomerDetailSync(trOrderId)
                jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
                jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
                jObj.addProperty(
                    "warehouse",
                    mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
                )
                jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
                jObj.addProperty(
                    "distributor_id",
                    mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
                )

            } catch (e: JsonIOException) {
                e.printStackTrace()
            }

        }

        return jObj

    }

    fun getEdsCustomerForPost(trOrderId: String): JsonObject? {

        var jObj = JsonObject()
        try {
            jObj = db!!.getPostEDSCustomerDetailSync(trOrderId)
            // jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            // jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty(
                "distributor_id",
                mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }


    private fun getCashDepositForPost(trOrderId: String): JsonObject? {

        var jObj = JsonObject()

        try {
            jObj = db!!.getPostCashDepositSync(trOrderId)
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("region_id", mPreferenceManager!!.getString(Constants.REGIONID))
            jObj.addProperty(
                "sub_region_id",
                mPreferenceManager!!.getString(Constants.SUB_REGIONID)
            )
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            try {
                jObj.addProperty(
                    "vehicle_id",
                    mPreferenceManager!!.getUserInfo()!!.data.vehicle_number.toString()
                )
            } catch (e: Exception) {
                jObj.addProperty(
                    "vehicle_id",
                    "0"
                )
            }
            jObj.addProperty(
                "currency_id",
                mPreferenceManager!!.getUserInfo()!!.data.currency_id.toString()
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }


        return jObj
    }


    //Share Json

    private fun renderPdf(mShareData: String) {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        shareIntent.type = "text/plain"
        shareIntent.putExtra(Intent.EXTRA_TEXT, mShareData)
        startActivity(Intent.createChooser(shareIntent, "Share"))


    }


    fun writeJsonToFile(context: Context, jsonString: String, trInvoiceId: String): File? {
        val fileName = trInvoiceId + ".txt"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        return try {
            FileOutputStream(file).use { fos ->
                fos.write(jsonString.toByteArray())
            }
            file
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        shareIntent.type = "application/json"
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(shareIntent, "Share"))


        /*  val intent = Intent(Intent.ACTION_SEND).apply {
              type = "application/json"
              putExtra(Intent.EXTRA_STREAM, uri)
              setPackage("com.whatsapp")
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }*/

        /* if (intent.resolveActivity(context.packageManager) != null) {
             context.startActivity(intent)
         } else {
             // Handle the case where WhatsApp is not installed
             // You can show a toast message or open Play Store to install WhatsApp
         }*/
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

    fun callback(callingFunction: String?) {
        /*  if (dialog.isShowing()) {
              dialog.hide()
          }*/
        finish()
    }
}
