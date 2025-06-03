package com.elitesoft.salessystem.directorRole.RouteInvoice

import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.managmentDashboard.RouteActivity
import com.elitesoft.salessystem.adapter.AdminRouteInvoiceAdapter
import com.elitesoft.salessystem.adapter.PageAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteOrderBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteInvoiceData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.*


open class RouteInvoiceActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityDistributorRouteOrderBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var selectEntries: ArrayList<String> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""
    var selectedItem = "25"
    var totalCount = 0
    var totalPages = 1
    var page_Select="1"
    var count: Int = 0
  //  private var page = 1
/*    private var page = 1
    private var isLoading = false*/


    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRouteInvoiceAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var arrNavigationWarehouse: java.util.ArrayList<Warehouse> = java.util.ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var orderList: ArrayList<RouteInvoiceData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDistributorRouteOrderBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Route Invoice")
        //setNavigationView()

        showFilterButton()

        binding.layRoute.visibility = View.GONE
        baseBinding.btnFilter.setOnClickListener {
            if (count == 0) {
                count = 1
                binding.layRoute.visibility = View.VISIBLE
            } else {
                count = 0
                binding.layRoute.visibility = View.GONE
            }
        }
        mPreferenceManager = SharedPreferenceManager(this@RouteInvoiceActivity)

        db = DatabaseHandler(this@RouteInvoiceActivity)

        binding.tvInvoiceNumber.text = "Invoice\nNumber"
        binding.tvInvoiceDate.text = "Invoice\nDate"
        binding.tvInvoiceValue.text = "Invoice\nValue"

        //getRigionList()
       // getAdminRigionList()



        // Create an ArrayAdapter using the string array and a default spinner layout
        ArrayAdapter.createFromResource(
            this,
            R.array.spinner_items,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            // Specify the layout to use when the list of choices appears
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            // Apply the adapter to the spinner
            binding.spEntries.adapter = adapter
        }
        // Select the second item (index 1)
        binding.spEntries.setSelection(1)

        // Set an item selected listener on the spinner
        binding.spEntries.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                // Get the selected item
                selectedItem = parent.getItemAtPosition(position).toString()
                // Print the selected item (or display it in a Toast)
                page_Select="1"
                callRouteOrderList(selectedItem)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Another interface callback
            }
        }


        arrNavigationWarehouse.clear()
        arrNavigationWarehouse = db!!.getMenuWarehouse()

        binding.spRigionSelect.setOnClickListener {
            // getAdminRouteList()
            //getRigion()
            getWarehouse()
        }

        binding.spRouteSelect.setOnClickListener {
            // getRoutes("")
            if (region_id == "") {
                Toast.makeText(
                    this@RouteInvoiceActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // getRoutes(region_id)
                // getAdminRouteList()
                getWarehouseList()
            }
        }

        binding.layFromDate.setOnClickListener {
            showDilveryDialog(binding.textFromDate)
        }

        binding.layToDate.setOnClickListener {
            showDilveryDialog(binding.txtTodate)
        }

        binding.btnConfirm.setOnClickListener {
            binding.layRoute.visibility = View.GONE
            orderList.clear()
            page_Select="1"
            callRouteOrderList(selectedItem)
        }

   /*     binding.rvMoving.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()

                if (!isLoading && totalItemCount <= (lastVisibleItem+21)) {
                    isLoading = true
                    page++
                    callRouteOrderList(selectedItem)
                }
            }
        })
*/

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
                fromDates = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
            },
            year,
            month,
            day
        )
        // dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun getRigion() {
        regionNameList!!.clear()
        for (routeData in arrDataRegion) {
            regionNameList!!.add(routeData.region_name!!)
        }
        getRegionSearch()

    }

    private fun getWarehouse() {
        regionNameList!!.clear()
        for (routeData in arrNavigationWarehouse) {
            regionNameList!!.add(routeData.code!!)
        }
        getRegionSearch()

    }
    private fun getRegionSearch() {

        val factory = LayoutInflater.from(this)
        val bindingDialog: DialogSearchableSpinnerBinding =
            DataBindingUtil.inflate(
                factory,
                R.layout.dialog_searchable_spinner,
                null,
                false
            )

        val deleteDialogView: View = bindingDialog.root

        val deleteDialog: AlertDialog = AlertDialog.Builder(this).create()
        deleteDialog.setView(deleteDialogView)
        deleteDialog.setCancelable(false)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1, regionNameList!!
        )

        // set adapter

        bindingDialog.listView.adapter = adapter
        bindingDialog.imgClose.setOnClickListener {
            deleteDialog.dismiss()
        }
        bindingDialog.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable) {}
        })
        bindingDialog.listView.onItemClickListener =
            AdapterView.OnItemClickListener { parent, view, position, id -> // when item selected from list
                // set selected item on textView
                binding.spRigionSelect.setText(adapter.getItem(position))
                region_id = ""
                for (select_id in arrNavigationWarehouse) {
                    if (adapter.getItem(position) == select_id.code) {
                        region_id = select_id.warehouseId.toString()
                    }
                }
                // getRoutes(region_id)
                // getAdminRouteList()
                getWarehouseList()
                // Dismiss dialog
                deleteDialog.dismiss()
            }

        deleteDialog.show()
    }

    private fun getWarehouseList() {
        shoProgressDialog()
        db!!.clearRouteGraph()
        Log.e("API CALL", "Survey Call")

        var mURL = MyApplication.ROUTE_WAREHOUSE_LIST + region_id

        ApiClient.getClient(this).getWarehouseRoute(mURL)
            .enqueue(object : Callback<RouteData> {
                override fun onResponse(
                    call: Call<RouteData>,
                    response: Response<RouteData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL survet", Gson().toJson(response))
                        /*if (response.body()!!.status == 1) {
                            db!!.insertSurvey(response.body()!!.data)
                        }*/
                        db!!.insertAdminRouteList(response.body()!!.data, region_id)
                    }

                    dismisDialog()
                    //callSalesDefaultApi()
                    getRoutes(region_id)
                }

                override fun onFailure(call: Call<RouteData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismisDialog()
                    // callSalesDefaultApi()
                    getRoutes(region_id)
                }
            })
    }


    private fun getRoutes(region_id: String) {
        arrDataRoute = ArrayList()
        arrDataRoute.clear()
        arrDataRoute = db!!.getAllRoutes1()
        routeNameList!!.clear()

        for (routeData in arrDataRoute) {
            routeNameList!!.add(routeData.route_name!!)
        }
        routeNameList!!.add("Select All")
        //getRouteSearch()
        val i = Intent(this, RouteActivity::class.java)
        i.putExtra("regionId", region_id)
        i.putExtra("graph", "0")
        startActivityForResult(i, 1);

    }

    lateinit var strObj: String
    lateinit var mList: ArrayList<String>
    var list: JsonArray = JsonArray()

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1) {
            if (resultCode == Activity.RESULT_OK) {
                val str_name = data!!.getStringExtra("route_name")

                strObj = data!!.getStringExtra("route_ids").toString()
                val listOfUomType: Type =
                    object : TypeToken<List<String?>?>() {}.type

                mList =
                    Gson().fromJson(strObj, listOfUomType) as ArrayList<String>

                binding.spRouteSelect.text = str_name.toString()

                list = JsonArray()

                for (mListIds in mList) {
                    list.add(mListIds)
                }

                //  RouteData()


            }
        }
    }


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

    private fun getRigionList() {
        shoProgressDialog()
        Log.e("API CALL", "Rigion List Call")

        var mURL = MyApplication.GRAPH_RIGION_LIST

        ApiClient.getClient(this).getRigionListData(mURL)
            .enqueue(object : Callback<RigionListData> {
                override fun onResponse(
                    call: Call<RigionListData>,
                    response: Response<RigionListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RigionList res")
                        if (response.body()!!.status == 1) {
                            // db!!.insertRigionList(response.body()!!.data)
                            arrDataRegion.clear()
                            var response = response.body()!!.data
                            for (hour_graph in response) {
                                arrDataRegion.add(hour_graph)
                            }

                        }

                    }

                    getRouteList()

                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    getRouteList()
                }
            })
    }

    private fun getRouteList() {
        db!!.clearRouteGraph()
        Log.e("API CALL", "Route List Call")

        var mURL = MyApplication.GRAPH_ROUTE_LIST

        ApiClient.getClient(this).getRouteListData(mURL)
            .enqueue(object : Callback<RouteListData> {
                override fun onResponse(
                    call: Call<RouteListData>,
                    response: Response<RouteListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RouteList res")
                        if (response.body()!!.status == 1) {
                            db!!.insertRouteList(response.body()!!.data)

                        }

                    }
                    dismisDialog()


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()


                }
            })
    }

    //
    var pageSelect: MutableList<String> = mutableListOf()
    private fun callRouteOrderList(selectedItem: String) {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.add("route", list)
        jObj.addProperty("page_limit", selectedItem)
        jObj.addProperty("page", page_Select)
        jObj.addProperty("from_date", binding.textFromDate.text.toString())
        jObj.addProperty("to_date", binding.txtTodate.text.toString())
        jObj.addProperty("user_id", mSalesmanId)

        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteInvoiceList(jObj)
            .enqueue(object :
                Callback<RouteInvoiceData> {
                override fun onResponse(
                    call: Call<RouteInvoiceData>,
                    response: Response<RouteInvoiceData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        try {
                            totalCount = response.body()!!.total_count
                        } catch (e: java.lang.Exception) {

                        }

                        var response = response.body()!!.data
                        val items = (1..totalCount).toList()

                        orderList.clear()
                        for (day_graph in response) {
                            orderList.add(day_graph)
                        }

                        totalPages = (items.size + selectedItem.toInt() - 1) / selectedItem.toInt()

                        pageSelect.clear()
                        for (page in 1..totalPages) {
                            var paginatedItems =
                                getPaginatedItems(items, page, selectedItem.toInt())
                            println("Page $page: $paginatedItems")
                            pageSelect.add(page.toString())
                        }
                        binding.rvHorizontal.layoutManager = LinearLayoutManager(
                            this@RouteInvoiceActivity,
                            LinearLayoutManager.HORIZONTAL,
                            false
                        )
                        val adapter = PageAdapter(pageSelect,this@RouteInvoiceActivity,page_Select)
                        binding.rvHorizontal.adapter = adapter

                    }
                    dismisDialog()

                    try {
                        binding.txtOutstanding.text = Utils.getCurrencyFormate2(
                            this@RouteInvoiceActivity,
                            response.body()!!.total_amount.toDouble()
                        )

                    } catch (e: Exception) {

                    }

                    setUpRecycler()

                }

                override fun onFailure(call: Call<RouteInvoiceData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setUpRecycler()

                }
            })
    }

    private fun getAdminRigionList() {
        shoProgressDialog()
        Log.e("API CALL", "Rigion List Call")

        val jObj = JsonObject()

        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))

        ApiClient.getClient(this)
            .getAdminRegion(jObj)
            .enqueue(object : Callback<RigionListData> {
                override fun onResponse(
                    call: Call<RigionListData>,
                    response: Response<RigionListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RigionList res")
                        if (response.body()!!.status == 1) {
                            // db!!.insertRigionList(response.body()!!.data)
                            arrDataRegion.clear()
                            var response = response.body()!!.data
                            for (hour_graph in response) {
                                arrDataRegion.add(hour_graph)
                            }

                        }

                    }
                    dismisDialog()
                   // callRouteOrderList(selectedItem)

                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    //callRouteOrderList(selectedItem)
                }
            })
    }

    private fun getAdminRouteList() {
        shoProgressDialog()

        db!!.clearRouteGraph()
        Log.e("API CALL", "Route List Call")

        val jObj = JsonObject()

        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        jObj.addProperty("region_id", region_id)

        ApiClient.getClient(this)
            .getAdminRoute(jObj)
            .enqueue(object : Callback<RouteData> {
                override fun onResponse(
                    call: Call<RouteData>,
                    response: Response<RouteData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RouteList res")
                        if (response.body()!!.status == "1") {
                            db!!.insertAdminRouteList(response.body()!!.data, region_id)
                            /* arrDataRoute.clear()

                             var response = response.body()!!.data
                             for (hour_graph in response) {
                                 arrDataRoute.add(hour_graph)
                             }*/

                        }

                    }
                    dismisDialog()
                    //callSalesDefaultApi()
                    getRoutes(region_id)


                }

                override fun onFailure(call: Call<RouteData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    // callSalesDefaultApi()
                    getRoutes(region_id)

                }
            })
    }

    private fun setUpRecycler() {
        /*  binding!!.rvMoving.isNestedScrollingEnabled = false
          binding!!.rvMoving.suppressLayout(true)*/
        count = 0
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@RouteInvoiceActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRouteInvoiceAdapter(this@RouteInvoiceActivity, orderList)

        binding!!.rvMoving.adapter = mAdapter


    }

    fun getPaginatedItems(items: List<Int>, page: Int, pageSize: Int): List<Int> {
        val fromIndex = (page - 1) * pageSize
        val toIndex = minOf(fromIndex + pageSize, totalCount)
        return if (fromIndex < totalCount) items.subList(fromIndex, toIndex) else emptyList()
    }

    override fun onItemsClick(position: Int, tag: String) {
        page_Select=tag
        callRouteOrderList(selectedItem)

    }
}