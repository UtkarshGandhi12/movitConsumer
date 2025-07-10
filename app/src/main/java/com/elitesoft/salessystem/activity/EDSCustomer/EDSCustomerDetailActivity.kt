package com.elitesoft.salessystem.activity.EDSCustomer

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.CollectionPaidListActivity
import com.elitesoft.salessystem.activity.Complain.ComplainActivity
import com.elitesoft.salessystem.activity.DeliveryListActivity
import com.elitesoft.salessystem.activity.EditEdsCustomerActivity
import com.elitesoft.salessystem.activity.ExchangeListActivity
import com.elitesoft.salessystem.activity.InvoiceListActivity
import com.elitesoft.salessystem.activity.OrderListActivity
import com.elitesoft.salessystem.activity.ReturnAgainstInvoiceListActivity
import com.elitesoft.salessystem.activity.ReturnListActivity
import com.elitesoft.salessystem.activity.SurveyListActivity
import com.elitesoft.salessystem.activity.sample.SampleListActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityCustomerDetailsBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.CustomerListNavigation
import com.elitesoft.salessystem.model.Feed
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date


class EDSCustomerDetailActivity : AppCompatActivity() {
    lateinit var binding: ActivityCustomerDetailsBinding
    var customerObj: CustomerData.Data? = null
    var customerCode: String? = null
    var visitedId: String? = null
    var mVisitId: String? = null
    val itemCount: Int? = null
    var transactionList: ArrayList<Transaction> = ArrayList()
    var feedList: ArrayList<Feed> = ArrayList()
    var bottomSheetBehavior: BottomSheetBehavior<*>? = null
    var db: DatabaseHandler? = null
    var mPreferenceManager: SharedPreferenceManager? = null
    var arrNavigationMenu: java.util.ArrayList<CustomerListNavigation> = java.util.ArrayList()
    var outStand = 0.0
    var customerSegment: String = ""
    var mCustCategoryId: String = ""

    companion object {
        var completedTask = 0
        var InvoiceCount = 0
        var OrderCount = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        binding = ActivityCustomerDetailsBinding.inflate(
//            LayoutInflater.from(this),
//            baseBinding.frameContainer,
//            true
//        )
        binding = ActivityCustomerDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = DatabaseHandler(this)
        val bottomSheet = findViewById<LinearLayout>(R.id.bottom_sheet_behavior_id)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet)
        mPreferenceManager = SharedPreferenceManager(this)
        init()
    }

    private fun init() {
        setData()
    }


    private fun setData() {

        customerCode = intent.getStringExtra("customer_code")
        visitedId = intent.getStringExtra("visitedId")
        customerObj = db!!.getCustomerDetail(customerCode!!)
        Log.e("customer", Gson().toJson(customerObj))
        setToolBar(binding.mToolbar)
        // setToolbarTitle(customerObj!!.customerName)
        try {
            setToolbarTitle(customerObj!!.customerName)
        } catch (e: Exception) {
        }

        arrNavigationMenu = db!!.getMenuCustomer()
        setTransactionData()
        setUpRecycler()

        var cust_degment = db!!.getAllNewPriceCustSegment()

        try {
            customerSegment = cust_degment.get(0).cust_segment!!

        } catch (e: Exception) {

        }
        mCustCategoryId = customerObj!!.customer_category_id

        if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
            if (mCustCategoryId == "" || !customerSegment.contains(mCustCategoryId)) {
                Utils.displayAlert(this, "This Customer does not contain new pricing.")
            }
        }

        outStand = db!!.getCustomerTotalOutstandingAmt(customerObj!!.customerId.toString())

        binding.txtAvailableBal.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(
            this@EDSCustomerDetailActivity!!,
            outStand.toFloat()
        )

        if (customerObj!!.credit_limit == "") {
            binding.txtCreditLimit.text = "0"
        } else {
            binding.txtCreditLimit.text = customerObj!!.credit_limit
        }

        if (customerObj!!.credit_days == "") {
            binding.txtCreditDays.text = "0"
        } else {
            binding.txtCreditDays.text = customerObj!!.credit_days
        }

        showBottomDialog(customerObj!!)

    }

    fun setToolbarTitle(title: String) {
        binding.toolbarTitle.text = title
        binding.mToolbar.navigationIcon!!.setColorFilter(
            resources.getColor(R.color.colorWhite),
            PorterDuff.Mode.SRC_ATOP
        )
    }

    fun setToolBar(mToolBar: Toolbar?) {
        try {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            window.setWindowAnimations(0)
            setSupportActionBar(mToolBar)
            supportActionBar!!.setHomeButtonEnabled(true)
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
            supportActionBar!!.setDisplayShowTitleEnabled(false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setUpRecycler() {
//        binding.txtCreditDays.text = customerObj!!.credit_limit
//        binding.txtCreditLimit.text = customerObj!!.credit_days
        try {
            var avlbnlc = db!!.getCustomerTotalOutstandingAmt(customerObj!!.customerId.toString())
            /*  binding.txtAvailableBal.text = Utils.getCurrency(this) + " " + avlbnlc*/

            binding.txtAvailableBal.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate(
                this@EDSCustomerDetailActivity!!,
                avlbnlc.toFloat()
            )
        } catch (e: Exception) {
            e.toString()
        }
        binding.rvOperation.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.rvOperation.adapter = FeedAdapter(this, feedList!!)
    }

    private fun showBottomDialog(mCustomer: CustomerData.Data) {


        bottomSheetBehavior!!.setBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_HIDDEN -> {
                        binding.bottomSheetBehaviorId.txtshutter.text = "Open Menu"
                        binding.bottomSheetBehaviorId.closeIcon.visibility = View.GONE
                    }

                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        binding.bottomSheetBehaviorId.txtshutter.text = "Open Menu"
                        binding.bottomSheetBehaviorId.closeIcon.visibility = View.GONE
                    }

                    BottomSheetBehavior.STATE_EXPANDED -> {
                        binding.bottomSheetBehaviorId.txtshutter.text = "Close Menu"
                        binding.bottomSheetBehaviorId.closeIcon.visibility = View.VISIBLE
                    }

                    BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                        binding.bottomSheetBehaviorId.txtshutter.text = "Open Menu"
                        binding.bottomSheetBehaviorId.closeIcon.visibility = View.GONE
                    }

                    BottomSheetBehavior.STATE_DRAGGING -> {
                        bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_EXPANDED
                    }

                    BottomSheetBehavior.STATE_SETTLING -> {}
                    else -> {}
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {

            }

        })

        for (bottomMenu in arrNavigationMenu) {
            if (bottomMenu.name == "Sales") {
                binding.bottomSheetBehaviorId.btnSale!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Pre-Order") {
                binding.bottomSheetBehaviorId.btnOrder!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Delivery") {
                binding.bottomSheetBehaviorId.btnDelivery!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Collection") {
                binding.bottomSheetBehaviorId.btnCollection!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Return") {
                binding.bottomSheetBehaviorId.btnReturn!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Exchange") {
                binding.bottomSheetBehaviorId.btnExchange!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Complain") {
                binding.bottomSheetBehaviorId.btnComplain!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Survey") {
                binding.bottomSheetBehaviorId.btnSurvey!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Update Customer") {
                binding.bottomSheetBehaviorId.btnupdateCustomer!!.visibility = View.VISIBLE
            } else if (bottomMenu.name == "Sample") {
                binding.bottomSheetBehaviorId.btnSample!!.visibility = View.VISIBLE
            }
        }

        var allItemList: ArrayList<ItemData.Data> = ArrayList()
        allItemList = db!!.getAllVanStockSaleItem()

        if (allItemList.isEmpty()) {
            binding.bottomSheetBehaviorId.btnSale!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnSale!!.isClickable = false
            binding.bottomSheetBehaviorId.btnSale!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnSample!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnSample!!.isClickable = false
            binding.bottomSheetBehaviorId.btnSample!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnCollection!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnCollection!!.isClickable = false
            binding.bottomSheetBehaviorId.btnCollection!!.isEnabled = false

            /*  binding.bottomSheetBehaviorId.btnDelivery!!.alpha = 0.5f
              binding.bottomSheetBehaviorId.btnDelivery!!.isClickable = false
              binding.bottomSheetBehaviorId.btnDelivery!!.isEnabled = false*/

            binding.bottomSheetBehaviorId.btnExchange!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnExchange!!.isClickable = false
            binding.bottomSheetBehaviorId.btnExchange!!.isEnabled = false

        }

        binding.bottomSheetBehaviorId.shutterview!!.setOnClickListener {
            if (bottomSheetBehavior!!.state == BottomSheetBehavior.STATE_COLLAPSED) {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_EXPANDED
            } else {
                if (bottomSheetBehavior!!.state == BottomSheetBehavior.STATE_EXPANDED) {
                    bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                }
            }
        }
        binding.bottomSheetBehaviorId.closeIcon!!.setOnClickListener {
            bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
        }
        binding.bottomSheetBehaviorId.btnSale!!.setOnClickListener {
            if (mCustCategoryId == "" || !customerSegment.contains(mCustCategoryId)) {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                Utils.displayAlert(this, "This Customer does not contain new pricing.")
            } else {
                startActivity(
                    Intent(applicationContext, InvoiceListActivity::class.java)
                        .putExtra("customerCoe", mCustomer.customerCode)
                )
            }
//            bottomSheetDialog.dismiss()
        }

        binding.bottomSheetBehaviorId.btnSample!!.setOnClickListener {
            startActivity(
                Intent(applicationContext, SampleListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
//            bottomSheetDialog.dismiss()
        }

        binding.bottomSheetBehaviorId.btnOrder!!.setOnClickListener {
            if (mCustCategoryId == "" || !customerSegment.contains(mCustCategoryId)) {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                Utils.displayAlert(this, "This Customer does not contain new pricing.")
            } else {
                startActivity(
                    Intent(applicationContext, OrderListActivity::class.java)
                        .putExtra("customerCoe", mCustomer.customerCode)
                )
            }
        }

        binding.bottomSheetBehaviorId.btnDelivery.setOnClickListener {
            startActivity(
                Intent(applicationContext, DeliveryListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            // bottomSheetDialog.dismiss()
        }

        binding.bottomSheetBehaviorId.btnCollection.setOnClickListener {
            startActivity(
                Intent(applicationContext, CollectionPaidListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            //bottomSheetDialog.dismiss()
        }

        binding.bottomSheetBehaviorId.btnReturn!!.setOnClickListener {
            if (mCustCategoryId == "" || !customerSegment.contains(mCustCategoryId)) {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                Utils.displayAlert(this, "This Customer does not contain new pricing.")
            } else {
                startActivity(
                    Intent(applicationContext, ReturnListActivity::class.java)
                        .putExtra("customerCoe", mCustomer.customerCode)
                )


            }
        }

        binding.bottomSheetBehaviorId.btnReturnAgainstInvoice!!.setOnClickListener {
            if (mCustCategoryId == "" || !customerSegment.contains(mCustCategoryId)) {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                Utils.displayAlert(this, "This Customer does not contain new pricing.")
            } else {
                startActivity(
                    Intent(applicationContext, ReturnAgainstInvoiceListActivity::class.java)
                        .putExtra("customerCoe", mCustomer.customerCode)
                )
            }
        }

        binding.bottomSheetBehaviorId.btnExchange!!.setOnClickListener {
            if (mCustCategoryId == "" || !customerSegment.contains(mCustCategoryId)) {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                Utils.displayAlert(this, "This Customer does not contain new pricing.")
            } else {
                startActivity(
                    Intent(applicationContext, ExchangeListActivity::class.java)
                        .putExtra("customerCoe", mCustomer.customerCode)
                )
            }
        }

        binding.bottomSheetBehaviorId.btnComplain!!.setOnClickListener {
            startActivity(
                Intent(applicationContext, ComplainActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
        }
        binding.bottomSheetBehaviorId.btnupdateCustomer!!.setOnClickListener {
            /*  startActivity(
                  Intent(applicationContext, EditCustomerActivity::class.java)
                      .putExtra("customer_code", mCustomer!!.customerCode)
                      .putExtra("type", "customer")
              )*/
            startActivity(
                Intent(applicationContext, EditEdsCustomerActivity::class.java)
                    .putExtra("customer_code", mCustomer!!.customerCode)
                    .putExtra("type", "customer")
            )
        }

        binding.bottomSheetBehaviorId.btnSurvey!!.setOnClickListener {
            startActivity(
                Intent(applicationContext, SurveyListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )

//            bottomSheetDialog.dismiss()
        }

        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("21")) {
            binding.bottomSheetBehaviorId.btnSale!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnSale!!.isClickable = false
            binding.bottomSheetBehaviorId.btnSale!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnDelivery!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnDelivery!!.isClickable = false
            binding.bottomSheetBehaviorId.btnDelivery!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnCollection!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnCollection!!.isClickable = false
            binding.bottomSheetBehaviorId.btnCollection!!.isEnabled = false
        } else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("25")) {

            binding.bottomSheetBehaviorId.cillectionTxtName.text = "Payment"

            binding.bottomSheetBehaviorId.btnCollection!!.alpha = 1f
            binding.bottomSheetBehaviorId.btnCollection!!.isClickable = true
            binding.bottomSheetBehaviorId.btnCollection!!.isEnabled = true

            binding.bottomSheetBehaviorId.btnDelivery!!.alpha = 1f
            binding.bottomSheetBehaviorId.btnDelivery!!.isClickable = true
            binding.bottomSheetBehaviorId.btnDelivery!!.isEnabled = true

            binding.bottomSheetBehaviorId.btnSale!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnSale!!.isClickable = false
            binding.bottomSheetBehaviorId.btnSale!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnOrder!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnOrder!!.isClickable = false
            binding.bottomSheetBehaviorId.btnOrder!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnReturn!!.alpha = 1f
            binding.bottomSheetBehaviorId.btnReturn!!.isClickable = true
            binding.bottomSheetBehaviorId.btnReturn!!.isEnabled = true

            binding.bottomSheetBehaviorId.btnExchange!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnExchange!!.isClickable = false
            binding.bottomSheetBehaviorId.btnExchange!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnComplain!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnComplain!!.isClickable = false
            binding.bottomSheetBehaviorId.btnComplain!!.isEnabled = false

            binding.bottomSheetBehaviorId.btnSurvey!!.alpha = 0.5f
            binding.bottomSheetBehaviorId.btnSurvey!!.isClickable = false
            binding.bottomSheetBehaviorId.btnSurvey!!.isEnabled = false
        }

//        bottomSheetDialog.show()
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {

            android.R.id.home -> {
                bottomSheetBehavior!!.state = BottomSheetBehavior.STATE_COLLAPSED
                if (completedTask > 0) {
                    onBackPressed()
                } else {
                    onBackPressed()
                }
                return true
            }
        }
        return false
    }


    fun setTransactionData() {
        transactionList = ArrayList()
        feedList = ArrayList()
        transactionList = db!!.getAllTransactionsodCustomer(customerCode!!)
        Log.e("transectiondate", Gson().toJson(transactionList))

        Collections.sort(transactionList, object : Comparator<Transaction> {
            override fun compare(o1: Transaction?, o2: Transaction?): Int {
                val format = SimpleDateFormat("dd-MM-yyyy")
                var mm: Date? = null
                var nn: Date? = null

                if (!o1?.tr_date_time.isNullOrEmpty() && !o2?.tr_date_time.isNullOrEmpty()) {
                    try {
                        mm = format.parse(o1!!.tr_date_time)
                        nn = format.parse(o2!!.tr_date_time)
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }
                } else {
                    // Handle the case where tr_date_time is null or empty for either transaction
                }

                return nn?.compareTo(mm) ?: 0
            }
        })

//        for (i in 0 until transactionList.size) {
//            val feed = Feed()
//            if (i == 0) {
//                Log.e("trdate",transactionList[i].tr_date_time!!)
//                val trDateTime = transactionList[i].tr_date_time
//                if (!trDateTime.isNullOrEmpty()) {
//                    val date = trDateTime.substring(0, minOf(trDateTime.length, 10))
//                    val time = Utils.getStringDate(date)
//                    feed.type = 1
//                    feed.date = time
//                    feedList.add(feed)
//                    addFeedData(transactionList[i])
//                } else {
//                    // handle the case where tr_date_time is null or empty
//                }
//            } else {
//                val trDateTime = transactionList[i].tr_date_time
//                if (!trDateTime.isNullOrEmpty()) {
//                    val date = trDateTime.substring(0, minOf(trDateTime.length, 10))
////                    val prdate = transactionList[(i - 1)].tr_date_time!!.substring(0, 10)
//                    var isSame = false
//
//                    if (i > 0) {
//                        val prdate = transactionList[(i - 1)].tr_date_time!!.substring(0, 10)
//                        isSame = prdate.equals(date, ignoreCase = true)
//                    }
////                    isSame = prdate.equals(date, ignoreCase = true)
//                    if (isSame) {
//                        addFeedData(transactionList[i])
//                    } else {
//                        val mDate = transactionList[i].tr_date_time!!.substring(0, 10)
//                        val time = Utils.getStringDate(mDate)
//                        feed.type = 1
//                        feed.date = time
//                        feedList.add(feed)
//                        addFeedData(transactionList[i])
//                    }
//                } else {
//                    // handle the case where tr_date_time is null or empty
//                }
//            }
//        }
//
//    }

        for (i in 0 until transactionList.size) {
            val feed = Feed()
            if (i == 0) {
                Log.e("trdate", transactionList[i].tr_date_time!!)
                val trDateTime = transactionList[i].tr_date_time
                if (!trDateTime.isNullOrEmpty()) {
                    val date = trDateTime.substring(0, minOf(trDateTime.length, 10))
                    val time = Utils.getStringDate(date)
                    feed.type = 1
                    feed.date = time
                    feedList.add(feed)
                    addFeedData(transactionList[i])
                } else {
                    // handle the case where tr_date_time is null or empty
                }
            } else {
                val trDateTime = transactionList[i].tr_date_time
                if (!trDateTime.isNullOrEmpty()) {
                    val date = trDateTime.substring(0, minOf(trDateTime.length, 10))
                    var isSame = false
                    if (i > 0) {
                        val prDateTime = transactionList[(i - 1)].tr_date_time
                        if (!prDateTime.isNullOrEmpty()) {
                            val prdate = prDateTime.substring(0, minOf(prDateTime.length, 10))
                            isSame = prdate.equals(date, ignoreCase = true)
                        }
                    }
                    if (isSame) {
                        addFeedData(transactionList[i])
                    } else {
                        val mDate = trDateTime.substring(0, minOf(trDateTime.length, 10))
                        val time = Utils.getStringDate(mDate)
                        feed.type = 1
                        feed.date = time
                        feedList.add(feed)
                        addFeedData(transactionList[i])
                    }
                } else {
                    // handle the case where tr_date_time is null or empty
                }
            }
        }
    }

    private fun addFeedData(mTransaction: Transaction) {
        val feed = Feed()
        feed.type = 2
        feed.desc = mTransaction.tr_date_time
        feed.inv_type = mTransaction.tr_type
        when (mTransaction.tr_type) {
            Constants.TRANSACTION_TYPES.LoadConfirmation_TR -> {

            }

            Constants.TRANSACTION_TYPES.TT_LOAD_REQUEST -> {

            }

            Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> {
                feed.name = "Invoice created."
                feed.inv_no = "No.: " + mTransaction.tr_invoice_id
            }

            Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> {
                feed.name = "Invoice created."
                feed.inv_no = "No.: " + mTransaction.tr_invoice_id
            }

            Constants.TRANSACTION_TYPES.TT_COMPLAINT_FEEDBACK -> {
                feed.name = "Complaint created."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_DELIVERY_REQUEST -> {
                feed.name = "Order delivered."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> {
                feed.name = "Sample Invoice created."
                feed.inv_no = "No.: " + mTransaction.tr_invoice_id
            }

            Constants.TRANSACTION_TYPES.TT_EXCHANGE_REQUEST -> {
                feed.name = "Exchange created."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> {
                feed.name = "Order created."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> {
                feed.name = "Return created."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> {
                feed.name = "Credit collection created"
                feed.inv_no = "No.: " + mTransaction.tr_collection_id
            }

            Constants.TRANSACTION_TYPES.TT_UNLOAD_REQUEST -> {
                feed.name = "Order created."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_EXPENSE_REQUEST -> {

            }

            Constants.TRANSACTION_TYPES.TT_CUSTOMER_REQUEST -> {
                feed.name = "Customer Updated."
                feed.inv_no = "No.: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_SURVEY_REQUEST -> {

            }
        }
        feedList.add(feed)
    }

    override fun onPause() {
        super.onPause()
    }

    inner class FeedAdapter(
        val context: Context,
        var mList: ArrayList<Feed>
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        override fun getItemViewType(position: Int): Int {
            return mList[position].type
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

            if (viewType == 2) {
                return View1ViewHolder(
                    LayoutInflater.from(context)
                        .inflate(R.layout.row_item_feed, parent, false)
                )
            }
            return View2ViewHolder(
                LayoutInflater.from(context).inflate(R.layout.row_feed_header, parent, false)
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (mList[position].type === 2) {
                (holder as View1ViewHolder).bind(position)
            } else {
                (holder as View2ViewHolder).bind(position)
            }
        }

        override fun getItemCount(): Int {
            return mList.size
        }

        private inner class View1ViewHolder(itemView: View) :
            RecyclerView.ViewHolder(itemView) {
            var txtTime: TextView = itemView.findViewById(R.id.txtTime)
            var txtInvoiceNo: TextView = itemView.findViewById(R.id.txtInvoiceNo)
            var txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
            var ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
            fun bind(position: Int) {
                val recyclerViewModel = mList[position]
                txtTime.text = recyclerViewModel.desc
                txtInvoiceNo.text = recyclerViewModel.inv_no
                txtActivity.text = recyclerViewModel.name
                ivIcon.setImageResource(
                    R.drawable.icon_fan_discount_sel
                )
            }
        }

        private inner class View2ViewHolder(itemView: View) :
            RecyclerView.ViewHolder(itemView) {
            var tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
            fun bind(position: Int) {
                val recyclerViewModel = mList[position]
                tvTitle.text = recyclerViewModel.date
            }
        }

    }

    override fun onResume() {
        super.onResume()
        setTransactionData()
        setUpRecycler()

    }

    override fun onBackPressed() {
        showCloseDialog()
    }

    private fun callPostVisitAPI(jObj: JsonObject) {
        Log.e("Visit Body", jObj.toString())
        ApiClient.getClient(this)
            .postVisit(
                jObj
            )
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            val planningId = response.body()!!.getAsJsonPrimitive("Planing_id")
                            if (planningId != null) {
                                mVisitId = planningId.asString
                                db!!.updateVisitPost(
                                    jObj["id"].asString, "1", mVisitId.toString()
                                )
                            }
                        }
                    }
                    Constants.isVisitSync = false
                    sendBroadcast(intent)
                    InvoiceCount = 0
                    OrderCount = 0
                    completedTask = 0
                    var mRouteId = mPreferenceManager!!.getString(Constants.EDS_ROUTE_ID)
                    startActivity(
                        Intent(
                            this@EDSCustomerDetailActivity,
                            EDSDashboardActivity::class.java
                        ).putExtra("Type", "Customer")
                            .putExtra("RouteId", mRouteId)
                    )
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        db!!.updateVisitPost(jObj["id"].asString, "2", "")
                    } catch (e: Exception) {

                    }
                    Constants.isVisitSync = false
                }
            })
    }

    private fun getVisitForPost(): JsonObject? {

        val jObj = JsonObject()
        val adapterSize = db!!.getPlanCustomerTotalCount()

        val mComplain = db!!.getPostVisit()
        val orderNo =
            mComplain.visitedOffId // Replace with the order number you want to fetch status for
        var status: String? = null
        var reason_send: String = ""

        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("1")) {
            /*  if (InvoiceCount == 0) {*/
            if (completedTask == 0) {
                status = "0"
                db!!.updateStatusReason(mComplain.customerId.toString(), "0", reason)
            } else {
                status = "1"
                db!!.updateStatusReason(mComplain.customerId.toString(), "1", reason)

            }
            //status = db!!.getStatusForCustomer(mComplain.customerId.toString())
            try {
                reason_send = db!!.getReasonsForCustomer(mComplain.customerId.toString())!!
            } catch (e: java.lang.Exception) {

            }
        } else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("21")) {
            /*  if (OrderCount == 0) {*/
            if (completedTask == 0) {
                status = "0"
                db!!.updateStatusReason(mComplain.customerId.toString(), "0", reason)
            } else {
                status = "1"
                db!!.updateStatusReason(mComplain.customerId.toString(), "1", reason)

            }
            //status = db!!.getStatusForCustomer(mComplain.customerId.toString())
            try {
                reason_send = db!!.getReasonsForCustomer(mComplain.customerId.toString())!!
            } catch (e: java.lang.Exception) {

            }
        } else {
            if (orderNo != null) {
                status = db!!.getStatusForOrder(orderNo).toString()
            }
        }

        try {

            jObj.addProperty("total_planned_customer", "$adapterSize")
            jObj.addProperty("sold_customer", status)
            jObj.addProperty("customer_id", mComplain.customerId)
            jObj.addProperty("route_id", mComplain.routeId)
            jObj.addProperty("lat", mComplain.latitude)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("long", mComplain.longitude)
            jObj.addProperty("region_id", mComplain.regionId)
            jObj.addProperty("sub_region_id", mComplain.subRegionId)
            jObj.addProperty("check_in_time", mComplain.checkInTime)
            jObj.addProperty("check_out_time", mComplain.checkOutime)
            jObj.addProperty("shop_open", mComplain.shopOpen)
            jObj.addProperty("plan_visite", mComplain.planVisit)
            jObj.addProperty("used_pass ", mComplain.usedPass)
            jObj.addProperty("id", mComplain.visitedOffId)
            jObj.addProperty("reason", reason)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    private fun showCloseDialog() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Exit from this Outlet?")
        builder.setMessage("Are you sure you want exit from this Outlet?")
        builder.setPositiveButton(
            "Yes"
        ) { dialog, _ ->
            dialog.cancel()
            if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("1")) {
                // if (InvoiceCount == 0) {
                if (completedTask > 0) {
                    db!!.updateRoutePlanPost(visitedId!!, "1")
                    val jObj = getVisitForPost()
                    callPostVisitAPI(jObj!!)
                    finish()

                } else {
                    shopReasonDialog(visitedId!!, "0")
                }

            } else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("21")) {
                // if (OrderCount == 0) {
                if (completedTask > 0) {
                    db!!.updateRoutePlanPost(visitedId!!, "1")
                    val jObj = getVisitForPost()
                    callPostVisitAPI(jObj!!)
                    finish()

                } else {
                    shopReasonDialog(visitedId!!, "0")
                }

            } else {
                db!!.updateRoutePlanPost(visitedId!!, "1")
                val jObj = getVisitForPost()
                callPostVisitAPI(jObj!!)
                finish()
            }
        }
        builder.setNegativeButton(
            "No"
        ) { dialog, _ ->
            db!!.updateRoutePlanPost(visitedId!!, "0")
            val jObj = getVisitForPost()
            callPostVisitAPI(jObj!!)
            dialog.cancel()
        }
        builder.show()
    }


    var reason: String = ""
    lateinit var edt_comment: EditText

    private fun shopReasonDialog(visitedId: String, status: String) {
        val mCustomSpaceDialog: Dialog
        try {

            mCustomSpaceDialog = Dialog(this)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.close_popup_view)
            var txt_cmt = mCustomSpaceDialog.findViewById(R.id.txt_name) as TextView

            edt_comment = mCustomSpaceDialog.findViewById(R.id.edt_comment) as EditText

            txt_cmt.text = "Reason"

            mCustomSpaceDialog.findViewById<View>(R.id.btn_cancel).setOnClickListener {

                mCustomSpaceDialog.dismiss()
            }

            mCustomSpaceDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {
                reason = edt_comment.text.toString()
                if (reason == "") {
                    Toast.makeText(this, "Please enter reason first.", Toast.LENGTH_LONG).show()
                } else {
                    db!!.updateRoutePlanPost(visitedId!!, status)
                    val jObj = getVisitForPost()
                    callPostVisitAPI(jObj!!)
                    InvoiceCount = 0
                    OrderCount = 0
                    completedTask = 0
                    finish()
                    mCustomSpaceDialog.dismiss()
                }


            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


}