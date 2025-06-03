package com.elitesoft.salessystem.merchandiser.selfDisplay

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.*
import android.widget.*
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.RowInventoryExpiryAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityStoreCheckBinding
import com.elitesoft.salessystem.databinding.RowItemDistributionBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.DistributionItem
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import java.lang.ref.WeakReference
import java.lang.reflect.Type
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

class StoreCheckActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityStoreCheckBinding
    var customerCode: String? = null
    private var displayToolId: String? = null
    private var displayToolName: String? = null
    private var customerObj: CustomerData.Data? = null
    private val filterCode = 200
    private val scanCode = 100
    var mAdapter: DistributionItemAdapter? = null
    var brandId: String = ""
    var searchView: SearchView? = null
    var headcategoryId: String = ""
    var dueOn = "1"

    // Declare a variable to hold scanner device to scan
    private var scanner: Scanner? = null

    private var dataLength = 0
    private var statusString = ""
    private val bContinuousMode = true
    var customerId: String? = null

    companion object {
        var allItem: ArrayList<DistributionItem> = ArrayList()
        var itemList: ArrayList<DistributionItem> = ArrayList()
        var isView: Boolean = false
        var itemPositionId = ""
        var isScan = false

        class MyAsyncTask internal constructor(context: StoreCheckActivity) :
            AsyncTask<Int, String, String?>() {

            private var resp: String? = null
            private val activityReference: WeakReference<StoreCheckActivity> =
                WeakReference(context)

            override fun onPreExecute() {
                val activity = activityReference.get()
                if (activity == null || activity.isFinishing) return
                activity.showOnlyProgressDialog()
            }

            override fun doInBackground(vararg params: Int?): String? {
                val activity = activityReference.get()
//4073
                 allItem = activity!!.db!!.getAllDistributionItemList(
                      activity!!.customerObj!!.customerId.toString(),
                      activity!!.displayToolId!!
                  )
                  itemList = activity!!.db!!.getAllDistributionItemList(
                      activity!!.customerObj!!.customerId.toString(),
                      activity!!.displayToolId!!
                  )
              /*  allItem = activity!!.db!!.getAllDistributionItemList(
                    "4073",
                    activity!!.displayToolId!!
                )
                itemList = activity!!.db!!.getAllDistributionItemList(
                    "4073",
                    activity!!.displayToolId!!
                )*/

                return resp
            }


            override fun onPostExecute(result: String?) {

                val activity = activityReference.get()
                if (activity == null || activity.isFinishing) return

                activity.dismissDialog()
                activity.setAdapter()
            }

        }

        class AsyncDataUpdate internal constructor(context: StoreCheckActivity) :
            AsyncTask<String?, Void?, String?>() {

            private var resp: String? = null
            private val activityReference: WeakReference<StoreCheckActivity> =
                WeakReference(context)

            override fun onPostExecute(result: String?) {
                val activity = activityReference.get()
                if (result != null) {
                    if (activity!!.dataLength++ > 100) { //Clear the cache after 100 scans
                        activity!!.dataLength = 0
                    }
                    if (!result.equals("", ignoreCase = true)) {
                        activity!!.openScanItem(result)
                    }
                }
            }

            override fun doInBackground(vararg params: String?): String? {
                return params[0]
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoreCheckBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
        setClickEvent()
    }

    private fun init() {

        customerCode = intent.getStringExtra("customer_code")
        displayToolId = intent.getStringExtra("display_tool_id")
        displayToolName = intent.getStringExtra("name")
        customerId = intent.getStringExtra("customer_id")
        customerObj = db!!.getCustomerDetail(customerCode!!)
        // dueOn = db!!.getCustomerDueOne(customerObj!!.customerId.toString())

        setToolbarTitle(displayToolName!!)


        if (db!!.checkDistributionCustomerPosted(
                "4073",
                displayToolId!!
            )
        ) {
            /* isView = true*/
            isView = false
            binding.btnSubmit.visibility = View.GONE
        } else {
            isView = false
            binding.btnSubmit.visibility = View.VISIBLE
        }

        val task = MyAsyncTask(this@StoreCheckActivity)
        task.execute(10)

    }

    private fun setClickEvent() {
        binding.btnSubmit.setOnClickListener {
            val alertDialogBuilder =
                android.app.AlertDialog.Builder(this@StoreCheckActivity)
            alertDialogBuilder.setTitle("Alert")
                .setMessage("Are you sure you want to submit this display tool check?")
                .setCancelable(false)
                .setPositiveButton(
                    "Yes"
                ) { dialog, which ->
                    addToolCheck()
                }.setNegativeButton(
                    "No"
                ) { dialog, which -> dialog.dismiss() }

            alertDialogBuilder.show()
        }
    }

    fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = DistributionItemAdapter(context = this, allList = itemList)
        binding.rvList.adapter = mAdapter
    }


    private fun addToolCheck() {
        var isExpiry = false
        var isDamage = false

        var rout_id =mPreferenceManager!!.getString(Constants.ROUTEID).toString()
        var marchant_id = mPreferenceManager!!.getUserInfo()!!.data.salesman_id
        var date = Utils.getCurrentDate()

        var uniqId = "SHLF" + Utils.getTimeStamp()!!
            .replace(":", "") + allItem[0].distributionId + customerObj!!.customerId.toString()

        var uniqExpId = "SHLF" + Utils.getTimeStamp()!!
            .replace(":", "")
        db!!.insertDisplayPost(
            uniqId,
            itemList,
            marchant_id,
            rout_id,
            date,
            headcategoryId,
            uniqExpId
        )


        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL
        transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = customerCode
        transaction.tr_customer_name = customerObj!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = uniqId
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = ""
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)

        for (mData in itemList) {
            if (mData.arrExp!!.size > 0) {
                isExpiry = true
            }
            if (mData.arrDer!!.size > 0) {
                isDamage = true
            }
        }

        if (isExpiry) {
            val transactionEx = Transaction()
            transactionEx.tr_type = Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_EXP
            transactionEx.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
            transactionEx.tr_customer_num = customerCode
            transactionEx.tr_customer_name = customerObj!!.customerName
            transactionEx.tr_salesman_id = mPreferenceManager!!.getUserId()
            transactionEx.tr_invoice_id = ""
            transactionEx.tr_order_id = uniqId
            transactionEx.tr_collection_id = ""
            transactionEx.tr_pyament_id = ""
            transactionEx.tr_printData = ""
            transactionEx.tr_is_posted = "No"
            db!!.insertTransaction(transactionEx)
        }

        if (isDamage) {
            val transactionDer = Transaction()
            transactionDer.tr_type = Constants.TRANSACTION_TYPES.TT_DISPLAY_TOOL_DER
            transactionDer.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
            transactionDer.tr_customer_num = customerCode
            transactionDer.tr_customer_name = customerObj!!.customerName
            transactionDer.tr_salesman_id = mPreferenceManager!!.getUserId()
            transactionDer.tr_invoice_id = ""
            transactionDer.tr_order_id = uniqId
            transactionDer.tr_collection_id = ""
            transactionDer.tr_pyament_id = ""
            transactionDer.tr_printData = ""
            transactionDer.tr_is_posted = "No"
            db!!.insertTransaction(transactionDer)
        }

        ShelfDisplayActivity.isCompleted = true
        finish()

    }


    class DistributionItemAdapter(
        var context: Activity,
        var allList: ArrayList<DistributionItem>
    ) : RecyclerView.Adapter<DistributionItemAdapter.ViewHolder>(), Filterable {

        val onItemClickListener = context as OnItemClickListener

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding =
                RowItemDistributionBinding.inflate(LayoutInflater.from(context), parent, false)
            return ViewHolder(binding)
        }

        override fun getItemCount(): Int {
            return itemList.size
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {

//            val mData = itemList[holder.adapterPosition]
            holder.binding.item = itemList[holder.adapterPosition]
            holder.binding.edtSaleable.setText(itemList[holder.adapterPosition].saleable)
            holder.binding.edtFill.setText(itemList[holder.adapterPosition].toFill)

            if (isView) {
                holder.binding.chkOutStock.isClickable = false
                holder.binding.edtModel.isClickable = false
                holder.binding.edtModel.isEnabled = false
                holder.binding.edtSaleable.isClickable = false
                holder.binding.edtSaleable.isEnabled = false
            }
            holder.binding.chkOutStock.isChecked =
                itemList[holder.adapterPosition].outOfStock == "yes"

            holder.binding.chkOutStock.setOnCheckedChangeListener { buttonView, isChecked ->
                if (buttonView.isPressed) {
                    if (isChecked) {
                        var modQty = itemList[holder.adapterPosition].capacity!!.toDouble()
                        var mFill = modQty
                        itemList[holder.adapterPosition].toFill = mFill.toString()
                        itemList[holder.adapterPosition].saleable = "0"
                        itemList[holder.adapterPosition].outOfStock = "yes"
//                        itemList[holder.adapterPosition] = mData
                        // allItem[index] = mData
                        holder.binding.edtSaleable.setText("0")
                        holder.binding.edtFill.setText(itemList[holder.adapterPosition].toFill)
                    } else {
                        var mFill = 0
                        itemList[holder.adapterPosition].toFill = mFill.toString()
                        itemList[holder.adapterPosition].saleable = "0"
                        itemList[holder.adapterPosition].outOfStock = "no"
//                        itemList[holder.adapterPosition] = mData
                        holder.binding.edtFill.setText(itemList[holder.adapterPosition].toFill)
                        holder.binding.edtSaleable.setText("")
                    }
                }
            }

            holder.binding.edtModel.addTextChangedListener(
                object : TextWatcher {

                    override fun afterTextChanged(s: Editable) {
                        if (s.toString().isNotEmpty()) {
                            itemList[holder.adapterPosition].capacity = s.toString()
//                            itemList[holder.adapterPosition] = mData
                        }

                    }

                    override fun beforeTextChanged(
                        s: CharSequence, start: Int,
                        count: Int, after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence, start: Int,
                        before: Int, count: Int
                    ) {

                    }
                })



            holder.binding.edtSaleable.addTextChangedListener(
                object : TextWatcher {

                    override fun afterTextChanged(s: Editable) {
                        var modQty = itemList[holder.adapterPosition].capacity!!.toDouble()

                        if (s.toString().isNotEmpty()) {
                            if (s.toString() == ".") {
                                s.clear()
                                Toast.makeText(
                                    context,
                                    "'.' not allow at starting character",
                                    Toast.LENGTH_SHORT
                                ).show();
                                itemList[holder.adapterPosition].toFill = ""
                                itemList[holder.adapterPosition].saleable = ""
//                                itemList[holder.adapterPosition] = mData
                                // allItem[index] = mData
                                holder.binding.edtFill.setText(itemList[holder.adapterPosition].toFill)
                            } else {
                                if (s.toString().toDouble() > modQty) {
                                    s.clear()
                                    Toast.makeText(
                                        context,
                                        "You can not enter qty more than model stock",
                                        Toast.LENGTH_SHORT
                                    ).show();
                                    itemList[holder.adapterPosition].toFill = ""
                                    itemList[holder.adapterPosition].saleable = ""
//                                itemList[holder.adapterPosition] = mData
                                    // allItem[index] = mData
                                    holder.binding.edtFill.setText(itemList[holder.adapterPosition].toFill)
                                } else {
                                    //var index = allItem.indexOf(mData)
                                    var mFill = modQty - s.toString().toDouble()
                                    itemList[holder.adapterPosition].toFill = mFill.toString()
                                    itemList[holder.adapterPosition].saleable = s.toString()
//                                itemList[holder.adapterPosition] = mData
                                    // allItem[index] = mData
                                    holder.binding.edtFill.setText(itemList[holder.adapterPosition].toFill)
                                }
                            }
                        }

                    }

                    override fun beforeTextChanged(
                        s: CharSequence, start: Int,
                        count: Int, after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence, start: Int,
                        before: Int, count: Int
                    ) {

                    }
                })

            holder.binding.edtFill.addTextChangedListener(
                object : TextWatcher {

                    override fun afterTextChanged(s: Editable) {

                        if (s.toString().isNotEmpty()) {
                            if (s.toString() == ".") {
                                s.clear()
                                Toast.makeText(
                                    context,
                                    "'.' not allow at starting character",
                                    Toast.LENGTH_SHORT
                                ).show();
                                itemList[holder.adapterPosition].toFill = ""
                            } else {
                                //var index = allItem.indexOf(mData)
                                var mFill = s.toString().toDouble()
                                itemList[holder.adapterPosition].toFill = mFill.toString()
                            }
                        }

                    }

                    override fun beforeTextChanged(
                        s: CharSequence, start: Int,
                        count: Int, after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence, start: Int,
                        before: Int, count: Int
                    ) {

                    }
                })


            holder.binding.layoutExeDt.setOnClickListener {
                onItemClickListener.onItemsClick(position, "Exp")
            }

            holder.binding.layoutDer.setOnClickListener {
                onItemClickListener.onItemsClick(position, "DER")
            }

            holder.binding.layoutSOS!!.setOnClickListener {
                onItemClickListener.onItemsClick(position, "SOS")
            }

            holder.binding.executePendingBindings()

        }


        inner class ViewHolder(val binding: RowItemDistributionBinding) :
            RecyclerView.ViewHolder(binding.root) {
        }

        override fun getFilter(): Filter {
            return object : Filter() {
                override fun performFiltering(charSequence: CharSequence): FilterResults {
                    val charString = charSequence.toString()
                    if (charString.isEmpty()) {
                        itemList = allList

                    } else {
                        val filteredList: MutableList<DistributionItem> =
                            java.util.ArrayList<DistributionItem>()
                        for (row in allList) {

                            // name match condition. this might differ depending on your requirement
                            // here we are looking for name or phone number match
                            if (row.itemName!!.toLowerCase()
                                    .contains(charString.toLowerCase()) || row.itemCode!!.toLowerCase()
                                    .contains(charString.toLowerCase())
                            ) {
                                filteredList.add(row)
                            }
                        }
                        itemList = filteredList as ArrayList<DistributionItem>
                    }
                    val filterResults = FilterResults()
                    filterResults.values = itemList
                    return filterResults
                }

                override fun publishResults(
                    charSequence: CharSequence,
                    filterResults: FilterResults
                ) {

                    itemList = filterResults.values as ArrayList<DistributionItem>


                    if (isScan && itemList.size > 1) {

                        var itemPos = 0
                        for (i in 0 until itemList!!.size) {
                            if (itemList!![i].itemId.equals(itemPositionId)) {
                                Log.e(
                                    "itemPositionId2",
                                    i.toString() + "-" + itemPositionId + "  " + itemList.size
                                )
                                itemPos = i
                                break
                            }
                        }
                        if (itemPos > 0) {
//                            itemList.removeAt(itemPos)
                            Collections.swap(itemList, itemPos, 0);
//                            val toMove = itemList!![itemPos]
//                            itemList!!.set(itemPos, itemList!![itemPos - 1])
//                            itemList!!.set(itemPos - 1, toMove)
                            Log.e("itemlistsize", Gson().toJson(itemList))
                        }

                        notifyDataSetChanged()
                        isScan = false
                    }
                    notifyDataSetChanged()
                }
            }
        }

    }

    private fun showExpiryDialog(position: Int, mItem: DistributionItem) {

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_expiray)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val metrics = resources.displayMetrics
        val screenWidth = (metrics.widthPixels * 0.95).toInt()
        dialog.window!!.setLayout(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        val layoutAdd = dialog.findViewById(R.id.layoutAdd) as LinearLayout
        val layoutCancel = dialog.findViewById(R.id.layoutCancel) as LinearLayout
        val layoutShow = dialog.findViewById(R.id.layoutShow) as LinearLayout
        val edtUom = dialog.findViewById(R.id.edtUom) as TextView
        val txtTitleId = dialog.findViewById(R.id.txtTitleId) as TextView
        val txtTitle = dialog.findViewById(R.id.txtTitle) as TextView
        val edtPC = dialog.findViewById(R.id.edtPC) as EditText
        val edtExpiry = dialog.findViewById(R.id.edtExpiry) as TextView
        val layoutExp = dialog.findViewById(R.id.lytExpiry) as LinearLayout
        val rvExpryList = dialog.findViewById(R.id.rvExpiryList) as RecyclerView
        val layoutShowItem = dialog.findViewById(R.id.layoutShowItem) as LinearLayout
        val frameExpiry = dialog.findViewById(R.id.frameExpiry) as FrameLayout
        val btnAdd_Expry = dialog.findViewById(R.id.btnAddExpiry) as TextView
        edtUom.setText(mItem.uomName)
        txtTitleId.setText(mItem.itemCode)
        txtTitle.setText(mItem.itemName)

        if (isView) {
            layoutAdd.isClickable = false
            layoutAdd.isEnabled = false
            layoutAdd.alpha = 0.5f
        }

        var arrExpiry = mItem.arrExp

        var salaQTy = 0.0
        if (mItem.saleable!!.isNotEmpty()) {
            salaQTy = mItem.saleable!!.toDouble()
            for (mExp in arrExpiry!!) {
                var mQty = mExp["Qty"]!!.toDouble()
                salaQTy -= mQty
            }
        }


        btnAdd_Expry.setOnClickListener {
            layoutAdd.isEnabled = true
            layoutAdd.alpha = 1f
            frameExpiry.visibility = View.GONE
            layoutShowItem.visibility = View.VISIBLE
        }

        layoutShow.setOnClickListener {
            layoutShowItem.visibility = View.GONE
            rvExpryList.visibility = View.VISIBLE
            frameExpiry.visibility = View.VISIBLE
            layoutAdd.isEnabled = false
            layoutAdd.alpha = 0.5f

            rvExpryList.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            var mAdapter = RowInventoryExpiryAdapter(context = this, allList = arrExpiry!!)
            rvExpryList.adapter = mAdapter

        }

        layoutAdd.setOnClickListener {
            frameExpiry.visibility = View.GONE
            layoutShowItem.visibility = View.VISIBLE
            if (edtPC.text.toString() == "") {
                Toast.makeText(this@StoreCheckActivity, "Please insert Qty", Toast.LENGTH_SHORT)
                    .show()
            } else if (edtPC.text.toString().toDouble() > salaQTy) {
                Toast.makeText(
                    this@StoreCheckActivity,
                    "You can not eneter Qty more than saleable",
                    Toast.LENGTH_SHORT
                )
                    .show()
            } else {
                var mData = HashMap<String, String>()
                mData.put("UOMId", mItem.uomId!!)
                mData.put("UOM", mItem.uomName!!)
                mData.put("Qty", edtPC.text.toString())
                mData.put("Expiry", edtExpiry.text.toString())
                arrExpiry!!.add(mData)

                mItem.arrExp = arrExpiry
                allItem[position] = mItem
                itemList[position] = mItem

                //mAdapter!!.notifyDataSetChanged()

                Toast.makeText(
                    this@StoreCheckActivity,
                    "Stock added successfully!",
                    Toast.LENGTH_SHORT
                ).show()
                edtPC.setText("")
                edtExpiry.text = ""

                salaQTy = 0.0
                if (mItem.saleable!!.isNotEmpty()) {
                    salaQTy = mItem.saleable!!.toDouble()
                    for (mExp in arrExpiry!!) {
                        var mQty = mExp["Qty"]!!.toDouble()
                        salaQTy -= mQty
                    }
                }
            }
        }

        layoutExp.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)


            val dpd = android.app.DatePickerDialog(
                this,
                android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                    edtExpiry.text = "$year-" + String.format(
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

        layoutCancel.setOnClickListener {
            dialog.dismiss()
        }


        dialog.show()
    }


    private fun showDERDialog(position: Int, mItem: DistributionItem) {

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.view_der_tool)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val metrics = resources.displayMetrics
        val screenWidth = (metrics.widthPixels * 0.95).toInt()
        dialog.window!!.setLayout(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        val layoutAdd = dialog.findViewById(R.id.layoutAdd) as LinearLayout
        val layoutCancel = dialog.findViewById(R.id.layoutCancel) as LinearLayout
        val layoutShow = dialog.findViewById(R.id.layoutShow) as LinearLayout
        val txtTitleId =
            dialog.findViewById<View>(R.id.txtTitleId) as TextView
        val txtTitle = dialog.findViewById<View>(R.id.txtTitle) as TextView
        val edtDamaged =
            dialog.findViewById<View>(R.id.edtDamegedItem) as EditText
        val edtExpiry =
            dialog.findViewById<View>(R.id.edtExpiredItem) as EditText
        val edtSaleableItem =
            dialog.findViewById<View>(R.id.edtSaleableItem) as EditText
        val layoutExp = dialog.findViewById(R.id.lytExpiry) as LinearLayout
        val edtDamage = dialog.findViewById(R.id.edtExpiry) as TextView
        txtTitleId.setText(mItem.itemCode)
        txtTitle.setText(mItem.itemName)
        layoutShow.visibility = View.GONE

        var arrDer = mItem.arrDer

        if (arrDer!!.size > 0) {
            layoutAdd.isEnabled = false
            layoutAdd.isClickable = false
            layoutAdd.alpha = 0.5f

            edtDamaged.setText(arrDer[0]["Damage"])
            edtExpiry.setText(arrDer[0]["Expiry"])
            edtSaleableItem.setText(arrDer[0]["Saleble"])
        }

        if (isView) {
            layoutAdd.isClickable = false
            layoutAdd.isEnabled = false
            layoutAdd.alpha = 0.5f
        }

        layoutAdd.setOnClickListener {

            if (edtDamaged.text.toString().isEmpty() && edtExpiry.text.toString()
                    .isEmpty() && edtSaleableItem.text.toString().isEmpty()
            ) {
                Toast.makeText(
                    this@StoreCheckActivity,
                    "Please enter damaged, expiry or salable qty",
                    Toast.LENGTH_SHORT
                )
                    .show()
            } else {

                var damg = "0"
                var exp = "0"
                var salb = "0"
                if (edtDamaged.text.toString().isNotEmpty()) {
                    damg = edtDamaged.text.toString()
                }

                if (edtExpiry.text.toString().isNotEmpty()) {
                    exp = edtExpiry.text.toString()
                }

                if (edtSaleableItem.text.toString().isNotEmpty()) {
                    salb = edtSaleableItem.text.toString()
                }

                var mData = HashMap<String, String>()
                mData.put("UOMId", mItem.uomId!!)
                mData.put("UOM", mItem.uomName!!)
                mData.put("Damage", damg)
                mData.put("Expiry", exp)
                mData.put("Saleble", salb)
                mData.put("DamageDate", edtDamage.text.toString())
                arrDer!!.add(mData)

                mItem.arrDer = arrDer
                allItem[position] = mItem
                itemList[position] = mItem
                //mAdapter!!.notifyDataSetChanged()

                Toast.makeText(
                    this@StoreCheckActivity,
                    "DER added successfully!",
                    Toast.LENGTH_SHORT
                ).show()
                edtDamaged.setText("")
                edtExpiry.setText("")
                edtSaleableItem.setText("")
                edtDamage.text = ""
            }
        }


        layoutExp.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)


            val dpd = android.app.DatePickerDialog(
                this,
                android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                    edtDamage.text = "$year-" + String.format(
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


        layoutCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onItemsClick(position: Int, tag: String) {
        if (tag == "Exp") {
            showExpiryDialog(position, itemList[position])
        } else if (tag == "SOS") {
            // showSOSDialog(position, itemList[position])
        } else {
            showDERDialog(position, itemList[position])
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == filterCode) {
            if (resultCode == Activity.RESULT_OK) {

                if (data!!.getStringExtra("isClear") != null) {
                    itemList.clear()
                    /*itemList = db!!.getAllDistributionItemList(
                        customerObj!!.user_id.toString(),
                        displayToolId!!
                    )*/
                    setAdapter()
                } else {
                    val strObj = data!!.getStringExtra("itemList")
                    val listOfUomType: Type =
                        object : TypeToken<List<java.util.HashMap<String, String>?>?>() {}.type

                    var mList =
                        Gson().fromJson(
                            strObj,
                            listOfUomType
                        ) as ArrayList<java.util.HashMap<String, String>>

                    var brand: ArrayList<String> = ArrayList()
                    var category: ArrayList<String> = ArrayList()
                    var itemGroup: ArrayList<String> = ArrayList()
                    for (mDat in mList) {
                        if (mDat["Type"] == "Brand") {
                            brand.add(mDat["Id"]!!)
                        } else if (mDat["Type"] == "Category") {
                            category.add(mDat["Id"]!!)
                        } else if (mDat["Type"] == "Item Group") {
                            itemGroup.add(mDat["Id"]!!)
                        }
                    }

                    itemList.clear()
                    itemList = getFilterItem(brand, category, itemGroup)
                    setAdapter()
                }
            }
        }
    }

    fun getFilterItem(
        mBrand: ArrayList<String>,
        mCategory: ArrayList<String>,
        mGroup: ArrayList<String>
    ): ArrayList<DistributionItem> {

        var allData: ArrayList<DistributionItem> = ArrayList()

        for (mData in allItem) {
            if (mCategory.isNotEmpty() && mBrand.isNotEmpty() && mGroup.isNotEmpty()) {
                if (mCategory.contains(mData.categoryId) && mBrand.contains(mData.brand) && mGroup.contains(
                        mData.group
                    )
                ) {
                    allData.add(mData)
                }
            } else if (mCategory.isNotEmpty() && mBrand.isNotEmpty()) {
                if (mCategory.contains(mData.categoryId) && mBrand.contains(mData.brand)) {
                    allData.add(mData)
                }
            } else if (mCategory.isNotEmpty() && mGroup.isNotEmpty()) {
                if (mCategory.contains(mData.categoryId) && mGroup.contains(mData.group)) {
                    allData.add(mData)
                }
            } else if (mBrand.isNotEmpty() && mGroup.isNotEmpty()) {
                if (mBrand.contains(mData.brand) && mGroup.contains(mData.group)) {
                    allData.add(mData)
                }
            } else if (mGroup.isNotEmpty()) {
                if (mGroup.contains(mData.group)) {
                    allData.add(mData)
                }
            } else if (mCategory.isNotEmpty()) {
                if (mCategory.contains(mData.categoryId)) {
                    allData.add(mData)
                }
            } else if (mBrand.isNotEmpty()) {
                if (mBrand.contains(mData.brand)) {
                    allData.add(mData)
                }
            }
        }
        return allData
    }


    private class AsyncStatusUpdate :
        AsyncTask<String?, Void?, String>() {

        override fun onPostExecute(result: String) {}
        override fun doInBackground(vararg params: String?): String {
            return params[0]!!
        }
    }

    fun openScanItem(barcode: String) {

        if (barcode.isNotEmpty()) {
            var itemId = getItemId(barcode)
            var itemPosition = getItemPosition(itemId)
            //openQuantityDialog()
            //searchView!!.performClick()
            searchView!!.isIconified = false
            //searchView!!.onActionViewExpanded()
            searchView!!.setQuery(itemPosition, false)
            //mAdapter!!.filter!!.filter(itemPosition)
        } else {
            Toast.makeText(
                applicationContext,
                "Item not available for given barcode!!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun getItemId(barcode: String): Int {

        var itemId = 0
        for (i in allItem!!) {
            if (i.itembarcode == barcode) {
                itemId = i.itemId!!.toInt()
                break
            }
        }

        return itemId
    }

    fun getItemPosition(itemId: Int): String {
        var mName = ""
        for (mItem in allItem!!) {
            if (mItem.itemId == itemId.toString()) {
                mName = mItem.itemCode!!
                break
            }
        }
        return mName
    }

}