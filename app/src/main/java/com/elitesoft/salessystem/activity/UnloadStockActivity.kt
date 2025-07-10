package com.elitesoft.salessystem.activity

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.GradientDrawable
import android.os.AsyncTask
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.adapter.UnloadUomListAdapter
import com.elitesoft.salessystem.adapter.UomListAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityUnloadStockBinding
import com.elitesoft.salessystem.databinding.RowCashUnloadListItemBinding
import com.elitesoft.salessystem.databinding.RowCollectionUnloadListItemBinding
import com.elitesoft.salessystem.databinding.RowInvoiceUnloadListItemBinding
import com.elitesoft.salessystem.databinding.RowItemUnloadBinding
import com.elitesoft.salessystem.databinding.RowItemUnloadExpensesBinding
import com.elitesoft.salessystem.databinding.RowItemVanstockBinding
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.printer.PrintLog
import com.elitesoft.salessystem.printer.TanzaniaPrintLog
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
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
import java.text.SimpleDateFormat
import java.util.*

import android.util.Base64
import java.io.ByteArrayOutputStream

class UnloadStockActivity : BaseActivity() {

    lateinit var binding: ActivityUnloadStockBinding
    private var countPlus = 0
    private var unloadStep = 6
    var allItemList: ArrayList<ItemData.Data> = ArrayList()
    var allItemList1: ArrayList<ItemData.Data> = ArrayList()
    var allDamageItemList: ArrayList<ItemData.Data> = ArrayList()
    var allDamageItemListSend: ArrayList<ItemData.Data> = ArrayList()
    var allDamageItemListDB: ArrayList<ItemData.Data> = ArrayList()
    var allBadItemList: ArrayList<ItemData.Data> = ArrayList()
    var allVarianceList: ArrayList<ItemData.Data> = ArrayList()
    var allGoodItemList: ArrayList<ItemData.Data> = ArrayList()
    var allClosingList: ArrayList<ItemData.Data> = ArrayList()
    var allClosingListShow: ArrayList<ItemData.Data> = ArrayList()
    private var mAdapter: CommonAdapter<ItemData.Data>? = null
    private var mAdapterGood: CommonAdapter<Item>? = null
    var itemPositionId = 0
    var itemPosition = -1
    private val intentCode = 100

    private var jsonArray: JSONArray? = null
    var printer_configue: String = ""
    private var mAdapterExpense: CommonAdapter<Expense>? = null
    private var mAdapterStock: CommonAdapter<ItemData.Data>? = null
    var allExpenseList: ArrayList<Expense> = ArrayList()

    var stock_view = false
    var expense_view = false
    var sales_view = false
    var deposit_view = false
    var cash_view = false
    var allInvoice: ArrayList<Order> = ArrayList()
    var allDeposit: ArrayList<Collection> = ArrayList()
    private var mSalesAdapter: CommonAdapter<Order>? = null
    var invoice_date: String = ""
    private var mDepositdapter: CommonAdapter<Collection>? = null
    private var mCashAdapter: CommonAdapter<CashDeposit>? = null
    var allCashList: ArrayList<CashDeposit> = ArrayList()

    var bmpSign: Bitmap? = null
    var strDigitSign = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUnloadStockBinding.inflate(
            LayoutInflater.from(this), baseBinding.frameContainer, true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Van Stock")
        setNavigationView()

        printer_configue = mPreferenceManager!!.getString(Constants.PRINTER_CONFIGURE).toString()

        binding.stepView.setStepsNumber(6)
        binding.stepView.go(countPlus, true)

        binding.btnAdd.visibility = View.GONE
        getVanItemData()

        //Sales
        binding.laySalesView.setOnClickListener {
            stock_view = false
            expense_view = false
            deposit_view = false
            cash_view = false
            if (sales_view == false) {
                sales_view = true
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.VISIBLE
                binding.viewListCash.visibility = View.GONE
            } else {
                sales_view = false
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            }
            getSalesData()
        }

        //Deposit
        binding.layDepositView.setOnClickListener {

            stock_view = false
            expense_view = false
            sales_view = false
            cash_view = false
            if (deposit_view == false) {
                deposit_view = true
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.VISIBLE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            } else {
                deposit_view = false
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            }
            getDepositData()
        }

        //Expense
        binding.layExpenseView.setOnClickListener {
            getExpenseData()
            stock_view = false
            sales_view = false
            deposit_view = false
            cash_view = false
            if (expense_view == false) {
                expense_view = true
                if (allExpenseList.isEmpty()) {
                    binding.viewListExpense.visibility = View.GONE
                    Toast.makeText(this, "No Data Found.", Toast.LENGTH_LONG).show()
                } else {
                    binding.viewListExpense.visibility = View.VISIBLE
                }
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            } else {
                expense_view = false
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            }
        }

        binding.layStockView.setOnClickListener {
            expense_view = false
            sales_view = false
            deposit_view = false
            cash_view = false
            setClosingAdapterView()
            if (stock_view == false) {
                stock_view = true
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.VISIBLE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            } else {
                stock_view = false
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            }
        }


        binding.layCashView.setOnClickListener {
            expense_view = false
            sales_view = false
            deposit_view = false
            stock_view = false

            if (cash_view == false) {
                cash_view = true
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.VISIBLE
            } else {
                cash_view = false
                binding.viewListExpense.visibility = View.GONE
                binding.viewListStock.visibility = View.GONE
                binding.viewListDeposit.visibility = View.GONE
                binding.viewListSales.visibility = View.GONE
                binding.viewListCash.visibility = View.GONE
            }
            getCashDeposit()
        }

        binding.laySalesPrint.setOnClickListener {
            getSalesData()

            var data: JSONObject? = null
            try {
                jsonArray = createPrintSalesData()
                data = JSONObject()
                data.put("data", jsonArray)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (printer_configue == "movit") {
                val printObject = PrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            }
        }

        binding.layDepositPrint.setOnClickListener {
            getDepositData()

            var data: JSONObject? = null
            try {
                jsonArray = createPrintDepositData()
                data = JSONObject()
                data!!.put("data", jsonArray)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (printer_configue == "movit") {
                val printObject = PrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            }
        }

        binding.layExpensePrint.setOnClickListener {
            getExpenseData()

            var data: JSONObject? = null
            try {
                jsonArray = createPrintReturnData()
                data = JSONObject()
                data!!.put("data", jsonArray)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (printer_configue == "movit") {
                val printObject = PrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            }
        }

        binding.layStockPrint.setOnClickListener {

            var data: JSONObject? = null
            try {
                jsonArray = createPrintStockData()
                data = JSONObject()
                data!!.put("data", jsonArray)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (printer_configue == "movit") {
                val printObject = PrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            }
        }


        binding.layCashPrint.setOnClickListener {
            getCashDeposit()

            var data: JSONObject? = null
            try {
                jsonArray = createPrintCashDepositData()
                data = JSONObject()
                data!!.put("data", jsonArray)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (printer_configue == "movit") {
                val printObject = PrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@UnloadStockActivity,
                    this@UnloadStockActivity
                )
                printObject.execute("", jsonArray)
            }
        }

        binding.btnUnload.setOnClickListener {
            if (countPlus == 0) {

                allVarianceList!!.clear()

                for (i in allItemList!!) {
                    if (i.itemSelectUOM != null) {
                        if (i.itemSelectUOM!!.isNotEmpty()) {
                            allVarianceList!!.add(i)
                        }
                    }
                }


                if (allVarianceList.size > 0) {
                    val task = getAsyncTask(this@UnloadStockActivity)
                    task.execute("")
                } else {
                    countPlus++
                    binding.stepView.go(countPlus, true)
                    updateData(countPlus)
                }

                /*val alertDialogBuilder =
                    AlertDialog.Builder(this@UnloadStockActivity)
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Are you sure you want to Unload Variance?")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Yes"
                    ) { dialog, which ->
                        dialog.dismiss()

                        allVarianceList!!.clear()

                        for (i in allItemList!!) {
                            if (i.itemSelectUOM != null) {
                                if (i.itemSelectUOM!!.isNotEmpty()) {
                                    allVarianceList!!.add(i)
                                }
                            }
                        }


                        if (allVarianceList.size > 0) {
                            val task = getAsyncTask(this@UnloadStockActivity)
                            task.execute("")
                        } else {
                            countPlus++
                            binding.stepView.go(countPlus, true)
                            updateData(countPlus)
                        }

                    }.setNegativeButton(
                        "No"
                    ) { dialog, which ->
                        dialog.dismiss()
                    }

                alertDialogBuilder.show()*/
            } else {
                countPlus++
                binding.stepView.go(countPlus, true)
                updateData(countPlus)
            }

        }

        var mUnloadSM = UnloadSummary()/*  mUnloadSM.regionId = mPreferenceManager!!.getUserInfo()!!.data.region_id.toString()
          mUnloadSM.routeId = mPreferenceManager!!.getUserInfo()!!.data.route_id.toString()
          mUnloadSM.subregionId = mPreferenceManager!!.getUserInfo()!!.data.sub_region_id.toString()*/

        mUnloadSM.regionId = mPreferenceManager!!.getString(
            Constants.REGIONID
        )
        mUnloadSM.routeId = mPreferenceManager!!.getString(
            Constants.ROUTEID
        )
        mUnloadSM.subregionId = mPreferenceManager!!.getString(
            Constants.SUB_REGIONID
        )

        mUnloadSM.totalTodayCustomer = db!!.getPlanCustomerTotalCount().toString()
        mUnloadSM.visitedCustomer = db!!.getOpenVisitCount("1").toString()//1 open visit customer
        mUnloadSM.closeCustomer = db!!.getOpenVisitCount("0").toString()// 0close visit cusstomer
        mUnloadSM.planCustomer = db!!.getPlanOpenVisitCount("1").toString();
        mUnloadSM.soldCustomer = db!!.getTotalInvoice().toString()
        mUnloadSM.unplannedCustomer =
            (db!!.getPlanCustomerTotalCount() - db!!.getPlanOpenVisitCount("1")).toString()
        mUnloadSM.unvisitedCustomer = db!!.getAllCustomerTotalCount().toString()
        Log.e("unloaddata", Gson().toJson(mUnloadSM))


        binding.btnAdd.setOnClickListener {
            countPlus--
            binding.stepView.go(countPlus, true)

            updateBackData(countPlus)
        }

        binding.btnCloseTrip.setOnClickListener {
            showCustomerSignCapture()
        }


    }

    //Sales
    private fun getSalesData() {
        allInvoice.clear()
        allInvoice = db!!.getAllUnlaodInvoiceList()
        if (allInvoice.isEmpty()) {
            binding.viewListSales.visibility = View.GONE
            Toast.makeText(this, "Sales Summery No Data Found.", Toast.LENGTH_LONG).show()
        } else {
            setSalesAdapter()
        }
    }

    //Deposit
    private fun getDepositData() {
        allDeposit.clear()
        allDeposit = db!!.getAllCollectionDetail()
        if (allDeposit.isEmpty()) {
            binding.viewListDeposit.visibility = View.GONE
            Toast.makeText(this, "No Data Found.", Toast.LENGTH_LONG).show()
        } else {
            setDepositAdapter()
        }
    }

    fun setDepositAdapter() {
        binding!!.rvDeposit.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mDepositdapter = object : CommonAdapter<Collection>(allDeposit!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowCollectionUnloadListItemBinding) {
                    val mData = allDeposit!![position]
                    (holder.binding as RowCollectionUnloadListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowCollectionUnloadListItemBinding).tvAmount.text =
                        Utils.getCurrencyFormate(
                            this@UnloadStockActivity!!, mData.paidAmt!!.toFloat()
                        )
                    var cust_name = db!!.getCustomerName(mData!!.customerId.toString())
                    (holder.binding as RowCollectionUnloadListItemBinding).tvCustName.text =
                        cust_name

                    invoice_date = mData!!.invoiceDate.toString()
                    val yourArray: List<String> = invoice_date.split(" ")
                    invoice_date = yourArray[0]
                    (holder.binding as RowCollectionUnloadListItemBinding).tvInvoiceDate.text =
                        mData!!.collectionFrom.toString()
                    (holder.binding as RowCollectionUnloadListItemBinding).tvInvoiceNo.text =
                        mData.collectionNo


                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_collection_unload_list_item
            }
        }

        binding.rvDeposit.adapter = mDepositdapter
    }

    fun setSalesAdapter() {
        binding!!.rvSales.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mSalesAdapter = object : CommonAdapter<Order>(allInvoice!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowInvoiceUnloadListItemBinding) {
                    val mData = allInvoice!![position]
                    (holder.binding as RowInvoiceUnloadListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowInvoiceUnloadListItemBinding).tvAmount.text =
                        Utils.getCurrencyFormate(
                            this@UnloadStockActivity!!, mData.total!!.toFloat()
                        )
                    var cust_name = db!!.getCustomerName(mData!!.customerId.toString())
                    (holder.binding as RowInvoiceUnloadListItemBinding).tvCustName.text =
                        cust_name

                    invoice_date = mData!!.orderDate.toString()
                    val yourArray: List<String> = invoice_date.split(" ")
                    invoice_date = yourArray[0]
                    (holder.binding as RowInvoiceUnloadListItemBinding).tvInvoiceDate.text =
                        invoice_date
                    (holder.binding as RowInvoiceUnloadListItemBinding).tvInvoiceNo.text =
                        mData.orderNo


                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_invoice_unload_list_item
            }
        }

        binding.rvSales.adapter = mSalesAdapter
    }

    //Expense
    private fun getExpenseData() {
        allExpenseList.clear()
        allExpenseList = db!!.getAllExpenseList()
        if (allExpenseList.isEmpty()) {
            binding.viewListExpense.visibility = View.GONE
            Toast.makeText(this, "No Data Found.", Toast.LENGTH_LONG).show()
        } else {
            setExpenseUpRecycler()
        }
    }

    private fun setExpenseUpRecycler() {

        binding!!.rvExpense.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapterExpense = object : CommonAdapter<Expense>(allExpenseList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemUnloadExpensesBinding) {
                    val mData = allExpenseList!![position]
                    (holder.binding as RowItemUnloadExpensesBinding).item = mData

                    (holder.binding as RowItemUnloadExpensesBinding).tvExpenseCode.text =
                        allExpenseList.get(position).expenseNo!!
                    (holder.binding as RowItemUnloadExpensesBinding).tvExpType.text =
                        allExpenseList.get(position).expenseType!!
                    (holder.binding as RowItemUnloadExpensesBinding).tvDate.text =
                        allExpenseList.get(position).date!!

                    (holder.binding as RowItemUnloadExpensesBinding).tvAmount.text =
                        Utils.getCurrencyFormate2(
                            mActivity = this@UnloadStockActivity,
                            allExpenseList.get(position).amount!!.toDouble()
                        )
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_unload_expenses
            }
        }

        binding.rvExpense.adapter = mAdapterExpense
    }

    //Cash Deposit
    private fun getCashDeposit() {
        allCashList.clear()
        allCashList = db!!.getAllCashDepositList()
        if (allCashList.isEmpty()) {
            binding.viewListCash.visibility = View.GONE
            Toast.makeText(this, "No Data Found.", Toast.LENGTH_LONG).show()
        } else {
            allCashList.reverse()
            setCashUpRecycler()
        }
    }

    private fun setCashUpRecycler() {

        binding!!.rvCash.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mCashAdapter = object : CommonAdapter<CashDeposit>(allCashList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowCashUnloadListItemBinding) {
                    val mData = allCashList!![position]
                    (holder.binding as RowCashUnloadListItemBinding).item = mData
                    (holder.binding as RowCashUnloadListItemBinding).tvBankName.text =
                        allCashList.get(position).deposit_bank_name

                    (holder.binding as RowCashUnloadListItemBinding).tvDate.text =
                        allCashList.get(position).deposit_date

                    (holder.binding as RowCashUnloadListItemBinding).tvAmount.text =
                        "Amount : " + Utils.getCurrencyFormate2(
                            mActivity = this@UnloadStockActivity,
                            allCashList.get(position).deposit_amount!!.toDouble()
                        )
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_cash_unload_list_item
            }
        }

        binding.rvCash.adapter = mCashAdapter
    }

    fun setClosingAdapterView() {

        binding!!.rvStock.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(allClosingList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemUnloadBinding) {
                    val mData = allClosingList!![position]
                    (holder.binding as RowItemUnloadBinding).item = mData

                    if (mData.itemName != null) {
                        (holder.binding as RowItemUnloadBinding).tvText.setText(
                            mData.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemUnloadBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                this@UnloadStockActivity, "300"
                            )
                        )
                    }

                    if (mData.itemSelectUOM != null && mData.itemSelectUOM.isNotEmpty()) {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                        (holder.binding as RowItemUnloadBinding).rvUomList.layoutManager =
                            LinearLayoutManager(
                                this@UnloadStockActivity, LinearLayoutManager.VERTICAL, false
                            )
                        (holder.binding as RowItemUnloadBinding).rvUomList.adapter = UomListAdapter(
                            this@UnloadStockActivity,
                            UomListAdapter.VIEW_TYPE_ONE,
                            mData.itemSelectUOM!! as MutableList<Any>,
                            "Unload"
                        )
                    } else {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                    }

                    var mAvailableQty = ""

                    if (mAvailableQty == null || mAvailableQty == "") {
                        /*  var mAvailableQty = db!!.getItemReturnQty(mData.itemId.toString(), "")*/
                        for (item_qty in mData.itemSelectUOM!!) {
                            mAvailableQty = item_qty.uomQty
                        }
                        var mLowerUOM = db!!.getItemLowerUOM(mData.itemId.toString())

                        var mUPC = db!!.getItemUOMUPC(
                            mData.itemId.toString(), "1"
                        )
                        try {
                            var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                            var displayQty = qty.toInt()
                            var totalBaseQty = displayQty * mUPC.toInt()

                            var remain = mAvailableQty.toDouble() - totalBaseQty
                            (holder.binding as RowItemUnloadBinding).tvQty.text =
                                db!!.getItemUOMName(
                                    mData.itemId.toString(), "1"
                                ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                    mData.itemId.toString(), mLowerUOM
                                ) + " : " + remain
                        } catch (e: Exception) {

                        }
                    } else {
                        var mAvailableQty = db!!.getItemVanQty(mData.itemId.toString(), "Remaining")
                        var mAvailableQty1 = db!!.getItemReturnQty(mData.itemId.toString(), "")
                        System.out.println("QTY-->" + mAvailableQty1 + ", " + mData.itemName)
                        var mLowerUOM = db!!.getItemLowerUOM(mData.itemId.toString())

                        var mUPC = db!!.getItemUOMUPC(
                            mData.itemId.toString(), "1"
                        )
                        try {
                            var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                            var displayQty = qty.toInt()
                            var totalBaseQty = displayQty * mUPC.toInt()

                            var remain = mAvailableQty.toDouble() - totalBaseQty
                            (holder.binding as RowItemUnloadBinding).tvQty.text =
                                db!!.getItemUOMName(
                                    mData.itemId.toString(), "1"
                                ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                    mData.itemId.toString(), mLowerUOM
                                ) + " : " + remain
                        } catch (e: Exception) {

                        }

                    }



                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_unload
            }
        }
//        mAdapter = StockRequestAdapter(this, brandItemList!!)
        binding.rvStock.adapter = mAdapter
    }

    fun getVanItemData() {
        allItemList.clear()
        allItemList = db!!.getAllVanStockSaleItem()

        Collections.sort(allItemList!!, object : Comparator<ItemData.Data> {
            override fun compare(o1: ItemData.Data?, o2: ItemData.Data?): Int {
                return o2!!.itemName!!.compareTo(o1!!.itemName!!)
            }
        })

        setAdapter()
    }

    var allItemListVan: ArrayList<Item> = ArrayList()
    fun getClosingItemData1() {


        binding.rvList.visibility = View.VISIBLE

        allItemListReturn = ArrayList()
        allItemListReturn.clear()
        allItemListSend.clear()
        allItemListReturn = db!!.getAllReturnItemVan("1")

        allItemListVan.clear()
        allItemListVan = db!!.getAllVanStockSaleItemUnload()
        allClosingList.clear()

        val existingItemIds = allItemListVan.map { it.itemId }.toSet()
        val missingItems = allItemListReturn.filterNot { it.itemId in existingItemIds }

// Add missing items
        // allItemListVan.addAll(missingItems)

        for (allvan in allItemListVan) {
            var totalHeight = 0
            for (allReturn in allItemListReturn) {
                if (allvan.itemId == allReturn.itemId) {
                    if (allReturn.itemDisplayUPC == "1") {
                        System.out.println("UPC-->" + allReturn.itemQty!!.toInt() + " ," + allvan.itemQty!!.toInt())
                        totalHeight = allReturn.itemQty!!.toInt() + allvan.itemQty!!.toInt()
                        allReturn.itemQty = totalHeight.toString()
                    } else {
                        totalHeight =
                            allReturn.itemQty!!.toInt() * allReturn.itemDisplayUPC!!.toInt()
                        allReturn.itemQty = totalHeight.toString()
                    }
                }

            }
        }

        // Group by category
        val groupedByCategory = allItemListVan.groupBy { it.itemName }

        // Sort within each category by name or value, or any other attribute
        val sortedByCategory = groupedByCategory.mapValues { entry ->
            entry.value.sortedBy { it.itemName }
        }

        // To print the sorted list category-wise
        sortedByCategory.forEach { (category, items) ->
            println("Category: $category")
            var totalHeight = 0
            items.forEach {
                println("  ${it.itemName}")
                println("  ${it.itemQty}")
                /*  val totalHeight = items.sumOf { it.itemQty!!.toInt() }*/

                if (it.itemDisplayUPC == "1") {
                    totalHeight += it.itemQty!!.toInt()
                    it.itemQty = totalHeight.toString()
                } else {
                    totalHeight += it.itemQty!!.toInt() * it.itemDisplayUPC!!.toInt()
                    it.itemQty = totalHeight.toString()
                }


                if (allItemListSend.contains(it)) {

                } else {
                    try {
                        allItemListSend.removeAll(items)
                    } catch (e: java.lang.Exception) {

                    }
                    allItemListSend.add(it)
                }


            }
        }

        // Group by name and sum heights
        val mergedByName = allItemListReturn.groupBy { it.itemName }
            .mapValues { entry ->
                val totalHeight = entry.value.sumOf { it.itemQty!!.toDouble() }
                //  Person(entry.key, totalHeight)
            }
            .values

        mergedByName.forEach {

            println(it)
        }

        brandItemList = ArrayList()
        brandItemList = allItemListSend

        setAdapterReturn()
    }

    fun getClosingItemData() {
        //if (allClosingListShow.isEmpty()) {
        allItemList1.clear()
        allItemList1 = db!!.getAllVanStockUn()
        allClosingList.clear()

        //Good
        allGoodItemList.clear()
        allGoodItemList = db!!.getAllGoodItem()

        try {
            if (allDamageItemListDB.size > 0) {
                allDamageItemListSend.clear()
                for (i in allDamageItemListDB!!) {
                    if (i.itemSelectUOM != null) {
                        if (i.itemSelectUOM!!.isNotEmpty()) {
                            allDamageItemListSend!!.add(i)
                        }
                    }
                }
            }
            if (allDamageItemListDB.size > 0) {
                val uniqueToAllDamageItemList = allDamageItemListSend.filterNot {
                    it in allItemList1
                }
                println("Items in allDamageItemList but not in allItemList: $uniqueToAllDamageItemList")
                for (mData in uniqueToAllDamageItemList!!) {
                    var mQty = 0
                    for (mUOM in mData.itemSelectUOM) {
                        if (mUOM.uomId == "3") {
                            mQty += mUOM.baseQty.toInt()
                        } else {
                            mQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toInt()
                        }

                    }

                    var existQty =
                        db!!.getItemVanQty(mData.itemId.toString(), "Remaining").toDouble()

                    var mUpdateQty = existQty - mQty

                    // db!!.updateVanStockQty1(mData.itemId.toString(), mUpdateQty.toString())
                    for (mUOM in mData.itemSelectUOM) {
                        mUOM.uomQty = mUpdateQty.toString()
                        mUOM.uomId = "3" // Update uomId
                    }
                    allDamageItemListSend.addAll(uniqueToAllDamageItemList)
                }

            }

        } catch (e: Exception) {

        }
        /* allItemList1.clear()
         allItemList1.addAll(allDamageItemListSend)*/
        for (damageItem in allDamageItemListSend) {
            val existingItem = allItemList1.find { it.itemId == damageItem.itemId }
            if (existingItem != null) {
                // existingItem.itemSelectUOM = damageItem.itemSelectUOM // Update UOM details
                var mQty = 0
                for (mUOM in damageItem.itemSelectUOM) {
                    if (mUOM.uomId == "3") {
                        mQty += mUOM.baseQty.toDouble().toInt()
                    } else {
                        mQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toDouble()
                            .toInt()
                    }

                }

                var existQty =
                    db!!.getItemVanQty(damageItem.itemId.toString(), "Remaining").toDouble()

                var mUpdateQty = existQty - mQty
                //  var mUpdateQty = existQty - mUpdateQty1

                // db!!.updateVanStockQty1(mData.itemId.toString(), mUpdateQty.toString())
                for (mUOM in existingItem.itemSelectUOM) {
                    mUOM.uomQty = mUpdateQty.toString()
                    mUOM.uomId = "3" // Update uomId
                }
                existingItem.itemSelectUOM = damageItem.itemSelectUOM
            } else {
                allItemList1.add(damageItem) // If not found, add it to the list
            }
        }
        // Convert allItemList to a Set for quick lookup
        val existingItemIds = allItemList1.map { it.itemId }.toSet()

        // Merge with allGoodItemList

        val groupedByCategory = allGoodItemList.groupBy { it.itemName }

        // Sort within each category by name or value, or any other attribute
        val sortedByCategory = groupedByCategory.mapValues { entry ->
            entry.value.sortedBy { it.itemName }
        }
//

        sortedByCategory.forEach { (category, items) ->
            println("Category: $category")
            var totalHeight = 0
            var item_size = 0
            items.forEach {
                println("  ${it.itemName}")
                println("  ${it.itemSelectUOM}")
                /*  val totalHeight = items.sumOf { it.itemQty!!.toInt() }*/
                for (in_qty in it.itemSelectUOM) {
                    if (in_qty.uomUPC == "3") {
                        totalHeight += in_qty.uomQty!!.toInt()
                        in_qty.uomQty = totalHeight.toString()
                        in_qty.uomUPC = "1"
                    } else {
                        item_size = in_qty.uomQty!!.toDouble().toInt() * in_qty.uomUPC!!.toDouble().toInt()
                        totalHeight += item_size
                        in_qty.uomQty = totalHeight.toString()
                        in_qty.uomUPC = "1"
                        System.out.println("id-> " + totalHeight + "name->" + in_qty.itemName)
                    }


                    if (allItemList1.contains(it)) {

                    } else {
                        try {
                            allItemList1.removeAll(items)
                        } catch (e: java.lang.Exception) {

                        }
                        allItemList1.add(it)
                    }

                }
            }
        }


        val groupedByCategory1 = allItemList1.groupBy { it.itemName }

        // Sort within each category by name or value, or any other attribute
        val sortedByCategory1 = groupedByCategory1.mapValues { entry ->
            entry.value.sortedBy { it.itemName }
        }
        sortedByCategory1.forEach { (category, items) ->
            println("Categorygood: $category")
            var totalHeight = 0
            var item_size = 0
            items.forEach {
                println("  ${it.itemName}")
                println("  ${it.itemSelectUOM}")
                /*  val totalHeight = items.sumOf { it.itemQty!!.toInt() }*/
                for (in_qty in it.itemSelectUOM) {

                    if (in_qty.uomUPC == "3") {
                        try {
                            totalHeight += in_qty.uomQty!!.toInt()
                            in_qty.uomQty = totalHeight.toString()
                            in_qty.uomId = "3"
                        } catch (e: Exception) {
                            val mQty = in_qty.uomQty.toDouble().toInt()
                            totalHeight += mQty
                            in_qty.uomQty = totalHeight.toString()
                            in_qty.uomId = "1"
                        }
                    } else {
                        item_size = in_qty.uomQty!!.toDouble().toInt() * in_qty.uomUPC!!.toDouble().toInt()
                        totalHeight += item_size
                        in_qty.uomQty = totalHeight.toString()
                        in_qty.uomId = "3"
                        System.out.println("id-> " + totalHeight + "name->" + in_qty.itemName)
                    }


                    if (allItemList1.contains(it)) {
                        System.out.println("Contains-->")
                        allItemList1.removeAll(items)
                        allItemList1.add(it)
                    } else {
                        try {
                            allItemList1.removeAll(items)
                        } catch (e: java.lang.Exception) {

                        }
                        allItemList1.add(it)
                    }

                }
            }
        }
        val mergedItems1 =
            mutableMapOf<String, ItemData.Data>()  // Assuming YourItemModel has itemId and quantity fields

        var display_qty = 0
        var previous_id = ""
// Merge allItemList1 into the HashMap
        for (item in allItemList1) {
            if (mergedItems1.contains(item.itemName)) {
                for (item_qty in mergedItems1[item.itemName]!!.itemSelectUOM) {
                    if (item_qty.itemId == previous_id || previous_id == "") {
                        // display_qty = 0
                    } else {
                        display_qty = 0
                    }
                    if (item_qty.uomUPC == "1") {
                        display_qty += item_qty.uomQty.toInt() * item_qty.uomUPC.toInt()
                        item_qty.uomQty = display_qty.toString()
                        item_qty.uomId = "3" // Update uomId
                        previous_id = item_qty.itemId
                    } else {
                        previous_id = item_qty.itemId
                        try {
                            display_qty += item_qty.uomQty.toInt()
                            item_qty.uomQty = display_qty.toString()
                            item_qty.uomId = "3" // Update uomId
                            System.out.println("pp1--> " + item_qty.uomQty)
                        } catch (e: Exception) {
                            System.out.println("error--> " + item_qty.uomQty)
                        }

                    }
                }

            } else {
                mergedItems1[item.itemName] = item

            }
            // }
        }


// Convert mergedItems back into a list
        val finalMergedList = ArrayList(mergedItems1.values)

        println("cloasing but not in allItemList: ${finalMergedList}")
        println("cloasing but not in allItemList1: ${allItemList1}")
        // Find items in allGoodItemList that are NOT in allItemList
        val missingItems = allItemList1.filterNot { it.itemId in existingItemIds }

        // Create a map to hold merged items (key: itemId, value: item with updated qty)
        val mergedItems = mutableMapOf<String, ItemData.Data>()

        // Add items from allItemList
        for (item in allItemList1) {
            for (item_qty in item.itemSelectUOM) {
                if (item_qty.itemId == previous_id || previous_id == "") {
                    // display_qty = 0
                } else {
                    display_qty = 0
                }
                if (item_qty.uomId == "1") {
                    display_qty += item_qty.uomQty.toInt() * item_qty.uomUPC.toInt()
                    item_qty.uomQty = display_qty.toString()
                    item_qty.uomId = "3" // Update uomId
                    previous_id = item_qty.itemId
                } else {
                    previous_id = item_qty.itemId
                    try {
                        display_qty += item_qty.uomQty.toInt()
                        item_qty.uomQty = display_qty.toString()
                        item_qty.uomId = "3" // Update uomId
                        System.out.println("Dhya--> " + item_qty.uomQty + "name-->" + item_qty.itemName)
                    } catch (e: Exception) {
                        System.out.println("error--> " + item_qty.uomQty)
                    }

                }
            }

            // Assign the updated item back to the merged map
            mergedItems[item.itemId.toString()] = item
        }


// Convert merged map back to a list
        allClosingList.clear()
        allClosingList.addAll(mergedItems.values)

        if (allClosingListShow.isEmpty()) {
            allClosingListShow.addAll(allClosingList)
        }
        /*} else {
            allClosingList.clear()
            allClosingList.addAll(allClosingListShow)
        }*/



        Collections.sort(allClosingList!!, object : Comparator<ItemData.Data> {
            override fun compare(o1: ItemData.Data?, o2: ItemData.Data?): Int {
                return o2!!.itemName!!.compareTo(o1!!.itemName!!)
            }
        })

        setClosingAdapter()
    }

    fun getVanDamageItemData() {
        allDamageItemList.clear()
        allDamageItemList = db!!.getAllVanStockSaleItem()

        Collections.sort(allDamageItemList!!, object : Comparator<ItemData.Data> {
            override fun compare(o1: ItemData.Data?, o2: ItemData.Data?): Int {
                return o2!!.itemName!!.compareTo(o1!!.itemName!!)
            }
        })

        //setAdapter()
        setDamageAdapter()


    }

    fun addVariance1() {

        for (mData in allDamageItemList!!) {
            var mQty = 0.0
            for (mUOM in mData.itemSelectUOM) {
                if (mUOM.uomId == "3") {
                    mQty += mUOM.uomQty.toDouble()
                } else {
                    mQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toDouble()
                }

            }

            var existQty = db!!.getItemVanQty(mData.itemId.toString(), "Remaining").toDouble()

            var mUpdateQty = existQty - mQty

            db!!.updateVanStockQty(
                mData.itemId.toString(), mUpdateQty.toString(), mData.uom_id.toString()
            )
        }
    }

    fun getBadItemData() {
        allBadItemList.clear()
        allBadItemList = db!!.getAllBadItem()

        Collections.sort(allItemList!!, object : Comparator<ItemData.Data> {
            override fun compare(o1: ItemData.Data?, o2: ItemData.Data?): Int {
                return o2!!.itemName!!.compareTo(o1!!.itemName!!)
            }
        })

        setBadAdapter()
    }

    fun getGoodItemData() {
        allGoodItemList.clear()
        allGoodItemList = db!!.getAllGoodItem()

        goodReturn()
    }


    fun getNextView() {
        countPlus++
        binding.stepView.go(countPlus, true)
        updateData(countPlus)
    }

    fun closeView() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    fun addVariance() {

        for (mData in allVarianceList!!) {
            var mQty = 0.0
            for (mUOM in mData.itemSelectUOM) {
                if (mUOM.uomId == db!!.getItemLowerUOM(mData!!.itemId.toString())) {
                    mQty += mUOM.uomQty.toDouble()
                } else {
                    mQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toDouble()
                }

            }

            var existQty = db!!.getItemVanQty(mData.itemId.toString(), "Remaining").toDouble()

            var mUpdateQty = existQty - mQty

            db!!.updateVanStockQty(
                mData.itemId.toString(), mUpdateQty.toString(), mData.uom_id.toString()
            )
        }
    }

    private fun postUnloadDashboard() {

        var mUnloadSM = UnloadSummary()/* mUnloadSM.regionId = mPreferenceManager!!.getUserInfo()!!.data.region_id.toString()
         mUnloadSM.routeId = mPreferenceManager!!.getUserInfo()!!.data.route_id.toString()
         mUnloadSM.subregionId = mPreferenceManager!!.getUserInfo()!!.data.sub_region_id.toString()*/

        mUnloadSM.regionId = mPreferenceManager!!.getString(
            Constants.REGIONID
        )
        mUnloadSM.routeId = mPreferenceManager!!.getString(
            Constants.ROUTEID
        )
        mUnloadSM.subregionId = mPreferenceManager!!.getString(
            Constants.SUB_REGIONID
        )

        mUnloadSM.totalTodayCustomer = db!!.getPlanCustomerTotalCount().toString()
        mUnloadSM.visitedCustomer = db!!.getOpenVisitCount("1").toString()//1 open visit customer
        mUnloadSM.closeCustomer = db!!.getOpenVisitCount("0").toString()// 0close visit cusstomer
        mUnloadSM.planCustomer = db!!.getPlanOpenVisitCount("1").toString();
        mUnloadSM.soldCustomer = db!!.getTotalInvoice().toString()
        mUnloadSM.unplannedCustomer =
            (db!!.getPlanCustomerTotalCount() - db!!.getPlanOpenVisitCount("1")).toString()
        mUnloadSM.unvisitedCustomer = db!!.getAllCustomerTotalCount().toString()
        Log.e("unloaddata", Gson().toJson(mUnloadSM))
        val jObj = JsonObject()
        try {
            jObj.addProperty("route_id", mUnloadSM.routeId)
            jObj.addProperty("region_id", mUnloadSM.regionId)
            jObj.addProperty("subregion_id", mUnloadSM.subregionId)
            jObj.addProperty("total_today_customer", mUnloadSM.totalTodayCustomer)
            jObj.addProperty("visited_customer", mUnloadSM.visitedCustomer)
            jObj.addProperty("closed_customer", mUnloadSM.closeCustomer)
            jObj.addProperty("sold_customer", mUnloadSM.soldCustomer)
            jObj.addProperty("unplanned_customer", mUnloadSM.unplannedCustomer)
            jObj.addProperty("planned_visit", mUnloadSM.planCustomer)
            jObj.addProperty("unvisited_customer", mUnloadSM.unvisitedCustomer)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        Log.e("API CALL", "save_route_completion_dashboard Call")

        showOnlyProgressDialog()


        ApiClient.getClient(this).postUnloadCompleteDashboard(jObj)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>, response: Response<JsonObject>
                ) {
                    dismissDialog()
                    if (response.isSuccessful) {
                        Log.e("API CALL", response.body().toString())

                    }


                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismissDialog()

                }
            })
    }

    fun addUnloadItem() {

        var unloadNumber = Utils.getLastIndex(
            mPreferenceManager!!.getString(Constants.UNLOAD_FROM_LAST).toString(), "unload"
        )



        if (allVarianceList.size > 0) {
            db!!.insertUnloadRequest(unloadNumber, "1", "1", allVarianceList,str_image_bit!!,mPreferenceManager!!.getString(Constants.TRIPID).toString())
        }

        if (allItemList.size > 0) {
            db!!.insertUnloadRequest(unloadNumber, "2", "1", allItemList,str_image_bit,mPreferenceManager!!.getString(Constants.TRIPID).toString())
        }

        if (allBadItemList.size > 0) {
            db!!.insertUnloadRequest(unloadNumber, "3", "2", allBadItemList,str_image_bit,mPreferenceManager!!.getString(Constants.TRIPID).toString())
        }
        if (allGoodItemList.size > 0) {
            db!!.insertUnloadRequest(unloadNumber, "3", "1", allGoodItemList,str_image_bit,mPreferenceManager!!.getString(Constants.TRIPID).toString())
        }
        try {
            if (allDamageItemListDB.size > 0) {
                allDamageItemListSend.clear()
                for (i in allDamageItemListDB!!) {
                    if (i.itemSelectUOM != null) {
                        if (i.itemSelectUOM!!.isNotEmpty()) {
                            if (allDamageItemListSend.isNotEmpty()) {
                                if (allDamageItemListSend.contains(i)) {

                                } else {
                                    allDamageItemListSend!!.add(i)
                                }
                            } else {
                                allDamageItemListSend!!.add(i)
                            }
                        }
                    }
                }
                /*
                                for (mUOM in allDamageItemListSend) {
                                    for (i in mUOM.itemSelectUOM) {
                                        i.uomQty=i.baseQty
                                    }

                                }*/
                db!!.insertUnloadRequest(unloadNumber, "4", "2", allDamageItemListSend,str_image_bit,mPreferenceManager!!.getString(Constants.TRIPID).toString())
            }

        } catch (e: Exception) {

        }


        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_UNLOAD_REQUEST
        transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = ""
        transaction.tr_customer_name = ""
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = unloadNumber
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = ""
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)

        db!!.markForUnloadPost(unloadNumber)

        mPreferenceManager!!.setString(Constants.IS_DAY_END, "1")

        mPreferenceManager!!.setString(Constants.UNLOAD_FROM_LAST, unloadNumber)

        db!!.deleteReturn()
        db!!.deleteVan()

    }

    class getAsyncTask internal constructor(context: UnloadStockActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<UnloadStockActivity> = WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()

            activity!!.getNextView()
        }

        override fun doInBackground(vararg params: String?): String? {

            val activity = activityReference.get()

            if (activity!!.allVarianceList.size > 0) {
                activity!!.addVariance()
            }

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

    class getUnloadAsyncTask internal constructor(context: UnloadStockActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<UnloadStockActivity> = WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()

            activity!!.closeView()
        }

        override fun doInBackground(vararg params: String?): String? {

            val activity = activityReference.get()

            activity!!.addUnloadItem()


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

    private fun updateData(countPlus: Int) {
        if (countPlus == (unloadStep - 1)) {
            setToolbarTitle("Print")
            binding.viewList.visibility = View.GONE
            binding.viewReport.visibility = View.VISIBLE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.INVISIBLE
        } else if (countPlus == 0) {
            setToolbarTitle("Van Stock")
            getVanItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.INVISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 1) {
            setToolbarTitle("Damage Stock")
            getVanDamageItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 2) {
            binding.rvList.visibility = View.VISIBLE
            binding.rvListDamage.visibility = View.GONE
            setToolbarTitle("Closing Stock")
            getClosingItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 3) {
            setToolbarTitle("Bad Return")
            getBadItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 4) {
            setToolbarTitle("Good Return")
            getGoodItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        }
    }

    private fun updateBackData(countPlus: Int) {
        if (countPlus == (unloadStep - 1)) {
            setToolbarTitle("Print")
            binding.viewList.visibility = View.GONE
            binding.viewReport.visibility = View.VISIBLE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.INVISIBLE
        } else if (countPlus == 0) {
            setToolbarTitle("Variance Stock")
            getVanItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.INVISIBLE
            binding.btnUnload.visibility = View.VISIBLE
            binding.rvList.visibility = View.VISIBLE
            binding.rvListDamage.visibility = View.GONE
        } else if (countPlus == 1) {
            setToolbarTitle("Damage Stock")
            //getVanDamageItemData()
            binding.rvList.visibility = View.GONE
            binding.rvListDamage.visibility = View.VISIBLE
            setDamageAdapter()

            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 2) {
            binding.rvList.visibility = View.VISIBLE
            binding.rvListDamage.visibility = View.GONE
            setToolbarTitle("Closing Stock")
            getClosingItemData()
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 3) {
            setToolbarTitle("Bad Return")
            getBadItemData()
            binding.rvList.visibility = View.VISIBLE
            binding.rvListDamage.visibility = View.GONE
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        } else if (countPlus == 4) {
            setToolbarTitle("Good Return")
            getGoodItemData()
            binding.rvList.visibility = View.VISIBLE
            binding.rvListDamage.visibility = View.GONE
            binding.viewList.visibility = View.VISIBLE
            binding.viewReport.visibility = View.GONE
            binding.btnAdd.visibility = View.VISIBLE
            binding.btnUnload.visibility = View.VISIBLE
        }
    }

    fun setClosingAdapter() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(allClosingList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemUnloadBinding) {
                    val mData = allClosingList!![position]
                    (holder.binding as RowItemUnloadBinding).item = mData

                    if (mData.itemName != null) {
                        (holder.binding as RowItemUnloadBinding).tvText.setText(
                            mData.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemUnloadBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                this@UnloadStockActivity, "300"
                            )
                        )
                    }

                    if (mData.itemSelectUOM != null && mData.itemSelectUOM.isNotEmpty()) {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                        (holder.binding as RowItemUnloadBinding).rvUomList.layoutManager =
                            LinearLayoutManager(
                                this@UnloadStockActivity, LinearLayoutManager.VERTICAL, false
                            )
                        (holder.binding as RowItemUnloadBinding).rvUomList.adapter = UomListAdapter(
                            this@UnloadStockActivity,
                            UomListAdapter.VIEW_TYPE_ONE,
                            mData.itemSelectUOM!! as MutableList<Any>,
                            "Unload"
                        )
                    } else {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                    }

                    var mAvailableQty = ""

                    if (mAvailableQty == null || mAvailableQty == "") {
                        /*  var mAvailableQty = db!!.getItemReturnQty(mData.itemId.toString(), "")*/
                        for (item_qty in mData.itemSelectUOM!!) {
                            mAvailableQty = item_qty.uomQty
                        }
                        var mLowerUOM = db!!.getItemLowerUOM(mData.itemId.toString())

                        var mUPC = db!!.getItemUOMUPC(
                            mData.itemId.toString(), "1"
                        )
                        try {
                            var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                            var displayQty = qty.toInt()
                            var totalBaseQty = displayQty * mUPC.toInt()

                            var remain = mAvailableQty.toDouble() - totalBaseQty
                            (holder.binding as RowItemUnloadBinding).tvQty.text =
                                db!!.getItemUOMName(
                                    mData.itemId.toString(), "1"
                                ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                    mData.itemId.toString(), mLowerUOM
                                ) + " : " + remain
                        } catch (e: Exception) {

                        }
                    } else {
                        var mAvailableQty = db!!.getItemVanQty(mData.itemId.toString(), "Remaining")
                        var mAvailableQty1 = db!!.getItemReturnQty(mData.itemId.toString(), "")
                        System.out.println("QTY-->" + mAvailableQty + ", " + mData.itemName)
                        var mLowerUOM = db!!.getItemLowerUOM(mData.itemId.toString())

                        var mUPC = db!!.getItemUOMUPC(
                            mData.itemId.toString(), "1"
                        )
                        try {
                            var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                            var displayQty = qty.toInt()
                            var totalBaseQty = displayQty * mUPC.toInt()

                            var remain = mAvailableQty.toDouble() - totalBaseQty
                            (holder.binding as RowItemUnloadBinding).tvQty.text =
                                db!!.getItemUOMName(
                                    mData.itemId.toString(), "1"
                                ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                    mData.itemId.toString(), mLowerUOM
                                ) + " : " + remain
                        } catch (e: Exception) {

                        }

                    }



                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_unload
            }
        }
//        mAdapter = StockRequestAdapter(this, brandItemList!!)
        binding.rvList.adapter = mAdapter
    }

    fun setAdapter() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(allItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemUnloadBinding) {
                    val mData = allItemList!![position]
                    (holder.binding as RowItemUnloadBinding).item = mData

                    if (mData.itemName != null) {
                        (holder.binding as RowItemUnloadBinding).tvText.setText(
                            mData.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemUnloadBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                this@UnloadStockActivity, "300"
                            )
                        )
                    }

                    if (mData.itemSelectUOM != null && mData.itemSelectUOM.isNotEmpty()) {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.VISIBLE
                        (holder.binding as RowItemUnloadBinding).rvUomList.layoutManager =
                            LinearLayoutManager(
                                this@UnloadStockActivity, LinearLayoutManager.VERTICAL, false
                            )
                        (holder.binding as RowItemUnloadBinding).rvUomList.adapter = UomListAdapter(
                            this@UnloadStockActivity,
                            UomListAdapter.VIEW_TYPE_ONE,
                            mData.itemSelectUOM!! as MutableList<Any>,
                            "Unload"
                        )
                    } else {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                    }

                    var mAvailableQty = db!!.getItemVanQty(mData.itemId.toString(), "Remaining")
                    var mDisplayUnitId = db!!.getItemVanDisplayUnnit(mData.itemId.toString())

                    var mLowerUOM = db!!.getItemLowerUOM(mData.itemId.toString())

                    var mUPC = db!!.getItemUOMUPC(
                        mData.itemId.toString(), "1"
                    )
                    var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mUPC.toInt()

                    var remain = mAvailableQty.toDouble() - totalBaseQty
                    (holder.binding as RowItemUnloadBinding).tvQty.text = db!!.getItemUOMName(
                        mData.itemId.toString(), "1"
                    ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                        mData.itemId.toString(), mLowerUOM
                    ) + " : " + remain

                    /*  if (mLowerUOM == mDisplayUnitId) {
                          (holder.binding as RowItemUnloadBinding).tvQty.text =
                              db!!.getItemUOMName(
                                  mData.itemId.toString(),
                                  mLowerUOM
                              ) + " : $mAvailableQty "
                      } else {
                          var mUPC = db!!.getItemUOMUPC(
                              mData.itemId.toString(),
                              mDisplayUnitId
                          )
                          var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                          var displayQty = qty.toInt()
                          var totalBaseQty = displayQty * mUPC.toInt()
                          if (totalBaseQty == mAvailableQty.toInt()) {
                              (holder.binding as RowItemUnloadBinding).tvQty.text =
                                  db!!.getItemUOMName(
                                      mData.itemId.toString(),
                                      mDisplayUnitId
                                  ) + " : $displayQty"
                          } else {
                              var remain = mAvailableQty.toDouble() - totalBaseQty
                              (holder.binding as RowItemUnloadBinding).tvQty.text =
                                  db!!.getItemUOMName(
                                      mData.itemId.toString(),
                                      mDisplayUnitId
                                  ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                      mData.itemId.toString(),
                                      mLowerUOM
                                  ) + " : " + remain
                          }
                      }*/

                    /* holder.binding.root.setOnClickListener {
                         openItem(
                             mData.itemId,
                             "dialog"
                         )
                     }
 */
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_unload
            }
        }
//        mAdapter = StockRequestAdapter(this, brandItemList!!)
        binding.rvList.adapter = mAdapter
    }

    fun setDamageAdapter() {
        binding.rvList.visibility = View.GONE
        binding.rvListDamage.visibility = View.VISIBLE
        binding!!.rvListDamage.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(allDamageItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemUnloadBinding) {
                    val mData = allDamageItemList!![position]
                    (holder.binding as RowItemUnloadBinding).item = mData

                    if (mData.itemName != null) {
                        (holder.binding as RowItemUnloadBinding).tvText.setText(
                            mData.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemUnloadBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                this@UnloadStockActivity, "300"
                            )
                        )
                    }

                    if (mData.itemSelectUOM != null && mData.itemSelectUOM.isNotEmpty()) {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.VISIBLE
                        (holder.binding as RowItemUnloadBinding).rvUomList.layoutManager =
                            LinearLayoutManager(
                                this@UnloadStockActivity, LinearLayoutManager.VERTICAL, false
                            )
                        (holder.binding as RowItemUnloadBinding).rvUomList.adapter =
                            UnloadUomListAdapter(
                                this@UnloadStockActivity,
                                UnloadUomListAdapter.VIEW_TYPE_ONE,
                                mData.itemSelectUOM!! as MutableList<Any>,
                                "Unload"
                            )
                    } else {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                    }

                    var mAvailableQty = db!!.getItemVanQty(mData.itemId.toString(), "Remaining")
                    var mDisplayUnitId = db!!.getItemVanDisplayUnnit(mData.itemId.toString())

                    var mLowerUOM = db!!.getItemLowerUOM(mData.itemId.toString())

                    var mUPC = db!!.getItemUOMUPC(
                        mData.itemId.toString(), "1"
                    )
                    var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mUPC.toInt()

                    var remain = mAvailableQty.toDouble() - totalBaseQty
                    (holder.binding as RowItemUnloadBinding).tvQty.text = db!!.getItemUOMName(
                        mData.itemId.toString(), "1"
                    ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                        mData.itemId.toString(), mLowerUOM
                    ) + " : " + remain

                    /*  if (mLowerUOM == mDisplayUnitId) {
                          (holder.binding as RowItemUnloadBinding).tvQty.text =
                              db!!.getItemUOMName(
                                  mData.itemId.toString(),
                                  mLowerUOM
                              ) + " : $mAvailableQty "
                      } else {
                          var mUPC = db!!.getItemUOMUPC(
                              mData.itemId.toString(),
                              mDisplayUnitId
                          )
                          var qty = Utils.getUOMQty(mUPC, mAvailableQty).toDouble()
                          var displayQty = qty.toInt()
                          var totalBaseQty = displayQty * mUPC.toInt()
                          if (totalBaseQty == mAvailableQty.toInt()) {
                              (holder.binding as RowItemUnloadBinding).tvQty.text =
                                  db!!.getItemUOMName(
                                      mData.itemId.toString(),
                                      mDisplayUnitId
                                  ) + " : $displayQty"
                          } else {
                              var remain = mAvailableQty.toDouble() - totalBaseQty
                              (holder.binding as RowItemUnloadBinding).tvQty.text =
                                  db!!.getItemUOMName(
                                      mData.itemId.toString(),
                                      mDisplayUnitId
                                  ) + " : $displayQty " + " | " + db!!.getItemUOMName(
                                      mData.itemId.toString(),
                                      mLowerUOM
                                  ) + " : " + remain
                          }
                      }*/


                    holder.binding.root.setOnClickListener {
                        openItem(
                            mData.itemId, "dialog"
                        )
                    }

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_unload
            }
        }
//        mAdapter = StockRequestAdapter(this, brandItemList!!)
        binding.rvListDamage.adapter = mAdapter
    }

    fun setBadAdapter() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(allBadItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemUnloadBinding) {
                    val mData = allBadItemList!![position]
                    (holder.binding as RowItemUnloadBinding).item = mData

                    if (mData.itemName != null) {
                        (holder.binding as RowItemUnloadBinding).tvText.setText(
                            mData.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemUnloadBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                this@UnloadStockActivity, "300"
                            )
                        )
                    }

                    (holder.binding as RowItemUnloadBinding).tvQty.visibility = View.GONE

                    if (mData.itemSelectUOM != null && mData.itemSelectUOM.isNotEmpty()) {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.VISIBLE
                        (holder.binding as RowItemUnloadBinding).rvUomList.layoutManager =
                            LinearLayoutManager(
                                this@UnloadStockActivity, LinearLayoutManager.VERTICAL, false
                            )
                        (holder.binding as RowItemUnloadBinding).rvUomList.adapter = UomListAdapter(
                            this@UnloadStockActivity,
                            UomListAdapter.VIEW_TYPE_ONE,
                            mData.itemSelectUOM!! as MutableList<Any>,
                            "unload"
                        )
                    } else {
                        (holder.binding as RowItemUnloadBinding).rvUomList.visibility = View.GONE
                    }

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_unload
            }
        }
//        mAdapter = StockRequestAdapter(this, brandItemList!!)
        binding.rvList.adapter = mAdapter
    }

    var allItemListSend: ArrayList<Item> = ArrayList()
    var allItemListReturn: ArrayList<Item> = ArrayList()
    var brandItemList: ArrayList<Item>? = ArrayList()
    fun goodReturn() {


        binding.rvList.visibility = View.VISIBLE

        allItemListReturn = ArrayList()
        allItemListReturn.clear()
        allItemListSend.clear()
        allItemListReturn = db!!.getAllReturnItemVan("1")


        // Group by category
        val groupedByCategory = allItemListReturn.groupBy { it.itemName }

        // Sort within each category by name or value, or any other attribute
        val sortedByCategory = groupedByCategory.mapValues { entry ->
            entry.value.sortedBy { it.itemName }
        }

        // To print the sorted list category-wise
        sortedByCategory.forEach { (category, items) ->
            println("Category: $category")
            var totalHeight = 0
            items.forEach {
                println("  ${it.itemName}")
                println("  ${it.itemQty}")
                /*  val totalHeight = items.sumOf { it.itemQty!!.toInt() }*/


                if (it.itemUOMId == "3") {
                    totalHeight += it.itemQty!!.toInt()
                    it.itemQty = totalHeight.toString()
                } else {
                    totalHeight += it.itemQty!!.toInt() * it.itemDisplayUPC!!.toInt()
                    it.itemQty = totalHeight.toString()
                }


                if (allItemListSend.contains(it)) {

                } else {
                    try {
                        allItemListSend.removeAll(items)
                    } catch (e: java.lang.Exception) {

                    }
                    allItemListSend.add(it)
                }


            }
        }

        // Group by name and sum heights
        val mergedByName = allItemListReturn.groupBy { it.itemName }
            .mapValues { entry ->
                val totalHeight = entry.value.sumOf { it.itemQty!!.toDouble() }
                //  Person(entry.key, totalHeight)
            }
            .values

        mergedByName.forEach {

            println(it)
        }

        brandItemList = ArrayList()
        brandItemList = allItemListSend

        setAdapterReturn()
    }

    fun setAdapterReturn() {
        allItemListSend!!.sortWith(Comparator { o1, o2 -> o1!!.itemName!!.compareTo(o2!!.itemName!!) })
        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapterGood = object : CommonAdapter<Item>(brandItemList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemVanstockBinding) {
                    val mItem = brandItemList!![position]

                    (holder.binding as RowItemVanstockBinding).item = mItem

                    if (mItem.itemName != null) {
                        (holder.binding as RowItemVanstockBinding).tvText.setText(
                            mItem.itemName.toString()[0].toString().toUpperCase()
                        )
                        ((holder.binding as RowItemVanstockBinding).imgCircle.background as GradientDrawable).setColor(
                            Utils.getMaterialColor(
                                me,
                                "300"
                            )
                        )
                    }
                    var qty =
                        Utils.getUOMQty(mItem.itemDisplayUPC!!, mItem.itemQty!!).toDouble()
                    var displayQty = qty.toInt()
                    var totalBaseQty = displayQty * mItem.itemDisplayUPC!!.toDouble()

                    var remain = mItem.itemQty!!.toInt() - totalBaseQty.toInt()
                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility =
                        View.VISIBLE
                    System.out.println("return1--> " + mItem.itemUOMName + " Name" + mItem.itemName)
                    (holder.binding as RowItemVanstockBinding).tvMaterialType.visibility = View.GONE
                    if (mItem.itemIsReSale == "1") {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                            "Good Return"
                    } else {
                        (holder.binding as RowItemVanstockBinding).tvMaterialType.text =
                            "Bad Return"
                    }

                    if (remain == 0) {
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty
                    } else {
                        (holder.binding as RowItemVanstockBinding).tvDisplayUOM.text =
                            mItem.itemDisplayUnitName.toString() + " : " + displayQty + " | " + "Pcs" + " : " + remain
                    }


                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_vanstock
            }
        }

        binding.rvList.adapter = mAdapterGood
    }


    fun openItem(position: Int, tag: String) {
        itemPosition = getItemPosition(position)

        startActivityForResult(
            Intent(this@UnloadStockActivity, InputOrderQtyDialogActivity::class.java).apply {
                this.putExtra("item_code", allDamageItemList!![itemPosition].itemCode)
                this.putExtra(
                    "uom_list", Gson().toJson(allDamageItemList!![itemPosition].itemSelectUOM)
                )
                this.putExtra("type", "unload")
            }, intentCode
        )
    }

//    override fun onItemsClick(position: Int, tag: String) {
//        itemBrandPosition = getBrandItemPosition(position)
//        itemPosition = getItemPosition(position)
//
//        startActivityForResult(
//            Intent(this@UnloadStockActivity, InputOrderQtyDialogActivity::class.java).apply {
//                this.putExtra("item_code", brandItemList!![itemBrandPosition].itemCode)
//                this.putExtra(
//                    "uom_list",
//                    Gson().toJson(brandItemList!![itemBrandPosition].itemSelectUOM)
//                )
//                this.putExtra("type", "unload")
//            },
//            intentCode
//        )
//    }


    fun getItemPosition(itemId: Int): Int {

        var position = 0
        itemPositionId = itemId
        for (i in allDamageItemList!!.indices) {
            if (allDamageItemList!![i].itemId == itemId) {
                position = i
                break
            }
        }
        return position
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == intentCode) {
            if (resultCode == Activity.RESULT_OK) {

                allDamageItemList!![itemPosition].itemSelectUOM = emptyList()

                val strObj = data!!.getStringExtra("uomList")
                val listOfUomType: Type = object : TypeToken<List<UomData?>?>() {}.type

                var mList = Gson().fromJson(strObj, listOfUomType) as ArrayList<UomData>
                Log.e("dataoum", Gson().toJson(strObj))
                /*  for (itm in allDamageItemList!!.indices) {
                      if (itemPositionId == allDamageItemList!![itm].itemId) {
                          allDamageItemList!![itm].itemSelectUOM = mList
                          break
                      }
                  }*/

                for (itm in allDamageItemList!!.indices) {
                    if (itemPositionId == allDamageItemList!![itm].itemId) {
                        allDamageItemList!![itm].itemSelectUOM = mList
                        if (allDamageItemListDB.isNotEmpty()) {
                            if (allDamageItemListDB.contains(allDamageItemList!![itm])) {

                            } else {
                                allDamageItemListDB.addAll(allDamageItemList)
                            }
                        } else {
                            allDamageItemListDB.addAll(allDamageItemList)
                        }
                        break
                    }
                }


                mAdapter!!.notifyDataSetChanged()
            }
        }
    }

    //SAles Print

    fun createPrintSalesData(): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.SALES_SUMMERY_REQUEST)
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

            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))

            mainArr.put("Warehouse", mPreferenceManager!!.getUserInfo()!!.data.warehouse_name)
            mainArr.put("TRIP", mPreferenceManager!!.getString(Constants.TRIPCODE))

            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Date")
            HEADERS.put("Customer Name")
            HEADERS.put("Amount")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            val jData = JSONArray()
            for (i in allInvoice!!) {
                var cust_name = db!!.getCustomerName(i.customerId.toString())
                // for (mUOM in i.itemSelectUOM) {
                val yourArray: List<String> = i.orderDate!!.split(" ")
                invoice_date = yourArray[0]
                //Add Base UOM
                val data = JSONArray()
                data.put("" + (jData.length() + 1))
                data.put(i.orderNo) // DESC
                data.put(invoice_date)
                data.put(cust_name)
                //data.put(i.total)
                var price = Utils.getCurrencyFormate2(
                    this,
                    i.total!!.toDouble()
                ).split('.')
                data.put(
                    "" + price[0]
                ) // Unit Price
                jData.put(data)
                // }
            }


            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    //Cash Print

    fun createPrintCashDepositData(): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.CASH_DEPOSIT_SUMMERY_REQUEST)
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

            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))

            mainArr.put("Warehouse", mPreferenceManager!!.getUserInfo()!!.data.warehouse_name)
            mainArr.put("TRIP", mPreferenceManager!!.getString(Constants.TRIPCODE))

            val HEADERS = JSONArray()
            HEADERS.put("Bank Name")
            HEADERS.put("Date")
            HEADERS.put("Amount")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            val jData = JSONArray()
            for (i in allCashList!!) {

                //Add Base UOM
                val data = JSONArray()
                data.put("" + (jData.length() + 1))
                data.put(i.deposit_bank_name) // DESC
                data.put(i.deposit_date)
                //data.put(i.total)
                var price = Utils.getCurrencyFormate2(
                    this,
                    i.deposit_amount!!.toDouble()
                ).split('.')
                data.put(
                    "" + price[0]
                ) // Unit Price
                jData.put(data)
                // }
            }


            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    //DEposit Print

    fun createPrintDepositData(): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.DEPOSIT_SUMMERY_REQUEST)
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

            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))

            mainArr.put("Warehouse", mPreferenceManager!!.getUserInfo()!!.data.warehouse_name)
            mainArr.put("TRIP", mPreferenceManager!!.getString(Constants.TRIPCODE))

            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Customer Name")
            HEADERS.put("Amount")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            val jData = JSONArray()
            for (i in allDeposit!!) {
                var cust_name = db!!.getCustomerName(i.customerId.toString())
                // for (mUOM in i.itemSelectUOM) {

                //Add Base UOM
                val data = JSONArray()
                data.put("" + (jData.length() + 1))
                data.put(i.collectionNo) // DESC
                data.put(cust_name)
                //data.put(i.total)
                var price = Utils.getCurrencyFormate2(
                    this,
                    i.paidAmt!!.toDouble()
                ).split('.')
                data.put(
                    "" + price[0]
                ) // Unit Price
                jData.put(data)
                // }
            }


            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }
//Expense Print

    fun createPrintReturnData(): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.EXPENSE_REQUEST)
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

            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))

            mainArr.put("Warehouse", mPreferenceManager!!.getUserInfo()!!.data.warehouse_name)
            mainArr.put("TRIP", mPreferenceManager!!.getString(Constants.TRIPCODE))

            val HEADERS = JSONArray()
            HEADERS.put("Expense Code")
            HEADERS.put("Expense Type")
            HEADERS.put("Date")
            HEADERS.put("Amount")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in allExpenseList!!) {

                // for (mUOM in i.itemSelectUOM) {

                //Add Base UOM
                val data = JSONArray()
                data.put("" + (jData.length() + 1))
                data.put(i.expenseNo) // DESC
                /*  data.put(mUOM.uomType) // UOM
                  data.put(mUOM.uomQty) //  QTY*/
                data.put(i.expenseType)
                data.put(i.date)

                var price = Utils.getCurrencyFormate2(
                    this,
                    i.amount!!.toDouble()
                ).split('.')
                data.put(
                    "" + price[0]
                ) // Unit Price


                jData.put(data)
                // }
            }




            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintStockData(): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.CLOSINGSTOCK_REQUEST)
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

            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))

            mainArr.put("Warehouse", mPreferenceManager!!.getUserInfo()!!.data.warehouse_name)
            mainArr.put("TRIP", mPreferenceManager!!.getString(Constants.TRIPCODE))
            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE

            val jData = JSONArray()
            for (i in allClosingList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    data.put(mUOM.uomType) // UOM
                    data.put(mUOM.uomQty) //  QTY

                    jData.put(data)
                }
            }




            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun callbackFunction() {
        //finish()
        /* if(mType=="ReturnInvoice"){
             ReturnWithInvoiceItemActivity.isOrderCreated = true
         }else{
             AddStockActivity.isOrderCreated = true
         }*/
        finish()
    }
    var str_image_bit=""

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@UnloadStockActivity)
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
                closeTrip()

            } else {
                val alertDialogBuilder = AlertDialog.Builder(this@UnloadStockActivity)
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





    fun closeTrip() {
        val alertDialogBuilder = AlertDialog.Builder(this@UnloadStockActivity)
        alertDialogBuilder.setTitle("Alert").setMessage("Are you sure you want to Close Trip?")
            .setCancelable(false).setPositiveButton(
                "Yes"
            ) { dialog, which ->
                dialog.dismiss()

                postUnloadDashboard()

                val task = getUnloadAsyncTask(this@UnloadStockActivity)
                task.execute("")

            }.setNegativeButton(
                "No"
            ) { dialog, which ->
                dialog.dismiss()
            }

        alertDialogBuilder.show()
    }

    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }


}
