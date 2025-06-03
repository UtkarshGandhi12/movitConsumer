package com.elitesoft.salessystem.activity.managmentDashboard

import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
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
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.databinding.FragmentManagmentDashboardBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.OrderRouteGraphDailyDataNew
import com.elitesoft.salessystem.model.OrderRouteGraphMonthlyDataNew
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekDataNew
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.TopRegionData
import com.elitesoft.salessystem.model.TopRouteData
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.MPPointF
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type


open class OrdersDashboardActivity : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: FragmentManagmentDashboardBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var regionNameGraph: ArrayList<TopRegionData.Data> = ArrayList()
    var routeNameGraph: ArrayList<TopRouteData.Data> = ArrayList()


    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0
    var graph_Select = "1"

    var DayGraph: ArrayList<OrderRouteGraphWeekDataNew.Day> = ArrayList()
    var HourGraph: ArrayList<OrderRouteGraphDailyDataNew.Hour> = ArrayList()
    var monthGraph: ArrayList<OrderRouteGraphMonthlyDataNew.Month> = ArrayList()

    private var mDialog: Dialog? = null

    var radio_selection = 1

    var arrNavigationWarehouse: java.util.ArrayList<Warehouse> = java.util.ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentManagmentDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Orders Dashboard")
        // setNavigationView()

        //showFilterButton()

        binding.layRadioButton.visibility = View.VISIBLE
        binding.layRoute.visibility = View.VISIBLE
        binding.layBrandheader.visibility = View.GONE
        binding.layGraphDaily.visibility = View.GONE

        binding.layMaterialwise.visibility = View.GONE
        binding.cardMaterialwise.visibility = View.GONE

        binding.tvGross.text = "Gross Order"
        binding.tvNet.text = "Net Order"

        baseBinding.btnFilter.setOnClickListener {
            binding.layRoute.visibility = View.VISIBLE
        }
        mPreferenceManager = SharedPreferenceManager(this@OrdersDashboardActivity)

        db = DatabaseHandler(this@OrdersDashboardActivity)

        //  getRigionList()

        getAdminRigionList()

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
                    this@OrdersDashboardActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // getRoutes(region_id)
                //getAdminRouteList()
                getWarehouseList()
            }
        }

        //Radio button Selection

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            //val text = if (R.id.rgYes == checkedId) "Yes" else "No"

            var text = "Yes"
            if (R.id.rgYes == checkedId) {
                text = "Yes"
            } else if (R.id.rgPending == checkedId) {
                text = "Pending"
            } else {
                text = "No"
            }
            //Toast.makeText(applicationContext, text, Toast.LENGTH_SHORT).show()
            if (text == "Yes") {
                radio_selection = 1

                if (graph_Select == "1") {
                    callSalesDailyApi()
                } else if (graph_Select == "2") {
                    callSalesWeeklyApi()
                } else if (graph_Select == "3") {
                    callSalesMonthlyApi()
                } else {
                    callSalesDefaultApi()
                }

            } else if (text == "Pending") {
                radio_selection = 3

                if (graph_Select == "1") {
                    callSalesPendingDailyApi()
                } else if (graph_Select == "2") {
                    callSalesPendingWeeklyApi()
                } else if (graph_Select == "3") {
                    callSalesPendingMonthlyApi()
                } else {
                    callSalesDefaultApi()
                }

            } else {
                radio_selection = 2
                if (graph_Select == "1") {
                    callSalesDailyCancelApi()
                } else if (graph_Select == "2") {
                    callSalesWeeklyCancelApi()
                } else if (graph_Select == "3") {
                    callSalesMonthlyCancelApi()
                } else {
                    callSalesDefaultCancelApi()
                }
            }
        }

        binding.layDaily.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
        binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

        binding.layDaily.setBackgroundResource(R.drawable.bg_graph_button)
        binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

        binding.lblDaily.setTextColor(getResources().getColor(R.color.white))
        binding.lblWeek.setTextColor(getResources().getColor(R.color.black))
        binding.lblMonth.setTextColor(getResources().getColor(R.color.black))

        graph_Select = "1"
        route_select = 1

        binding.layDaily.setOnClickListener {
            binding.layDaily.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.white))
            binding.lblWeek.setTextColor(getResources().getColor(R.color.black))
            binding.lblMonth.setTextColor(getResources().getColor(R.color.black))

            graph_Select = "1"
            route_select = 1


            if (radio_selection == 1) {
                callSalesDailyApi()
            } else if (radio_selection == 3) {
                callSalesPendingDailyApi()
            } else {
                callSalesDailyCancelApi()
            }
        }

        binding.layWeek.setOnClickListener {
            binding.layDaily.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layWeek.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
            binding.lblWeek.setTextColor(getResources().getColor(R.color.white))
            binding.lblMonth.setTextColor(getResources().getColor(R.color.black))
            route_select = 2
            graph_Select = "2"

            if (radio_selection == 1) {
                callSalesWeeklyApi()
            } else if (radio_selection == 3) {
                callSalesPendingWeeklyApi()
            } else {
                callSalesWeeklyCancelApi()
            }


        }

        binding.layMonthly.setOnClickListener {
            binding.layDaily.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_button)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
            binding.lblWeek.setTextColor(getResources().getColor(R.color.black))
            binding.lblMonth.setTextColor(getResources().getColor(R.color.white))
            graph_Select = "3"
            route_select = 3

            if (radio_selection == 1) {
                callSalesMonthlyApi()
            } else if (radio_selection == 3) {
                callSalesPendingMonthlyApi()
            } else {
                callSalesMonthlyCancelApi()
            }

        }


    }

    override fun onValueSelected(e: Entry?, h: Highlight?) {
        Log.i("Entry selected", e.toString())
        binding.chartBrand.setTouchEnabled(true)
        binding.chartBrand.setDrawMarkers(true)

        val x: Float = e!!.x
        val y: Float = e!!.y
        binding.chartBrand.highlightValue(h);
    }

    override fun onNothingSelected() {
        Log.i("PieChart", "nothing selected");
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


    private fun getRoutes(region_id: String) {
        arrDataRoute = ArrayList()
        arrDataRoute.clear()
        arrDataRoute = db!!.getAllRoutes1()
        routeNameList!!.clear()
        routeNameList!!.add("Select All")
        for (routeData in arrDataRoute) {
            routeNameList!!.add(routeData.route_name!!)
        }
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
                /* if (graph_Select == "1") {
                     callSalesDailyApi()
                 } else if (graph_Select == "2") {
                     callSalesWeeklyApi()
                 } else if (graph_Select == "3") {
                     callSalesMonthlyApi()
                 }*/

                if (radio_selection == 1) {
                    if (graph_Select == "1") {
                        callSalesDailyApi()
                    } else if (graph_Select == "2") {
                        callSalesWeeklyApi()
                    } else if (graph_Select == "3") {
                        callSalesMonthlyApi()
                    } else {
                        callSalesDefaultApi()
                    }

                } else {
                    if (graph_Select == "1") {
                        callSalesDailyCancelApi()
                    } else if (graph_Select == "2") {
                        callSalesWeeklyCancelApi()
                    } else if (graph_Select == "3") {
                        callSalesMonthlyCancelApi()
                    } else {
                        callSalesDefaultCancelApi()
                    }
                }

            }
        }
    }

    private fun callSalesDailyApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("GrowthD-->" + jObj.toString())


        ApiClient.getClient(this)
            .getOrderssDailyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphDailyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphDailyDataNew>,
                    response: Response<OrderRouteGraphDailyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }

                        HourGraph.clear()
                        for (day_graph in response!!.body()!!.hour) {
                            HourGraph.add(day_graph)
                        }

                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<OrderRouteGraphDailyDataNew>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun callSalesWeeklyApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("GrowthwEEK-->" + jObj.toString())


        ApiClient.getClient(this)
            .getOrderssWeeklyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphWeekDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphWeekDataNew>,
                    response: Response<OrderRouteGraphWeekDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        DayGraph.clear()
                        for (day_graph in response!!.body()!!.day) {
                            DayGraph.add(day_graph)
                        }

                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<OrderRouteGraphWeekDataNew>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun callSalesMonthlyApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("GrowthMONTH-->" + jObj.toString())

        ApiClient.getClient(this)
            .getOrderssMonthlyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphMonthlyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    response: Response<OrderRouteGraphMonthlyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        monthGraph.clear()
                        for (day_graph in response!!.body()!!.month) {
                            monthGraph.add(day_graph)
                        }
                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    error: Throwable
                ) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun callSalesDefaultApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getOrderssDefaultNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphMonthlyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    response: Response<OrderRouteGraphMonthlyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        monthGraph.clear()
                        for (day_graph in response!!.body()!!.month) {
                            monthGraph.add(day_graph)
                        }
                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    error: Throwable
                ) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //Cancel APIS
    private fun callSalesDailyCancelApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("GrowthDC-->" + jObj.toString())


        ApiClient.getClient(this)
            .getOrderssDailyCancelNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphDailyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphDailyDataNew>,
                    response: Response<OrderRouteGraphDailyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }

                        HourGraph.clear()
                        for (day_graph in response!!.body()!!.hour) {
                            HourGraph.add(day_graph)
                        }

                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<OrderRouteGraphDailyDataNew>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //Weekly Cancel
    private fun callSalesWeeklyCancelApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("GrowthWC-->" + jObj.toString())


        ApiClient.getClient(this)
            .getOrderssWeeklCancelyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphWeekDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphWeekDataNew>,
                    response: Response<OrderRouteGraphWeekDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        DayGraph.clear()
                        for (day_graph in response!!.body()!!.day) {
                            DayGraph.add(day_graph)
                        }

                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<OrderRouteGraphWeekDataNew>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //Monthly
    private fun callSalesMonthlyCancelApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("GrowthMC-->" + jObj.toString())

        ApiClient.getClient(this)
            .getOrderssMonthlyCancelNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphMonthlyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    response: Response<OrderRouteGraphMonthlyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        monthGraph.clear()
                        for (day_graph in response!!.body()!!.month) {
                            monthGraph.add(day_graph)
                        }
                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    error: Throwable
                ) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //Default Cancel
    private fun callSalesDefaultCancelApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getOrdersDefaultCancelNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphMonthlyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    response: Response<OrderRouteGraphMonthlyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        monthGraph.clear()
                        for (day_graph in response!!.body()!!.month) {
                            monthGraph.add(day_graph)
                        }
                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    error: Throwable
                ) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }


    //Pending Daily

    private fun callSalesPendingDailyApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("Growth Pending-->" + jObj.toString())


        ApiClient.getClient(this)
            .getOrderssPendingDailyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphDailyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphDailyDataNew>,
                    response: Response<OrderRouteGraphDailyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }

                        HourGraph.clear()
                        for (day_graph in response!!.body()!!.hour) {
                            HourGraph.add(day_graph)
                        }

                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<OrderRouteGraphDailyDataNew>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //Pending Weekly
    private fun callSalesPendingWeeklyApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("Growth Pending Week-->" + jObj.toString())


        ApiClient.getClient(this)
            .getOrderssPendingWeeklyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphWeekDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphWeekDataNew>,
                    response: Response<OrderRouteGraphWeekDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        DayGraph.clear()
                        for (day_graph in response!!.body()!!.day) {
                            DayGraph.add(day_graph)
                        }

                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(call: Call<OrderRouteGraphWeekDataNew>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //Pending Monthly
    private fun callSalesPendingMonthlyApi() {
        //  binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()

        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("Growth Monthly-->" + jObj.toString())

        ApiClient.getClient(this)
            .getOrderssPendingMonthlyNew(jObj)
            .enqueue(object :
                Callback<OrderRouteGraphMonthlyDataNew> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    response: Response<OrderRouteGraphMonthlyDataNew>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        try {

                            binding.layGrossSale.text = response!!.body()!!.weeklydata.get(0).total
                            binding.layNetSale.text =
                                response!!.body()!!.weeklydata.get(0).net_total_amount
                            binding.txtDiscount.text =
                                response!!.body()!!.weeklydata.get(0).total_discount
                            binding.txtTax.text = response!!.body()!!.weeklydata.get(0).total_vat

                        } catch (e: java.lang.Exception) {

                        }
                        monthGraph.clear()
                        for (day_graph in response!!.body()!!.month) {
                            monthGraph.add(day_graph)
                        }
                        setUpLineChart()
                        setDataToLineChart()

                    }
                    dismisDialog()

                }

                override fun onFailure(
                    call: Call<OrderRouteGraphMonthlyDataNew>,
                    error: Throwable
                ) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun setUpLineChart() {
        with(binding.chartBrand) {

            axisRight.isEnabled = false
            animateX(600, Easing.EaseInSine)


            description.isEnabled = false

            xAxis.position = XAxis.XAxisPosition.BOTTOM
            if (graph_Select == "1") {
                xAxis.valueFormatter = MyAxisHourFormatter()
            } else if (graph_Select == "2") {
                xAxis.valueFormatter = MyAxisFormatter()
            } else if (graph_Select == "3") {
                xAxis.valueFormatter = MyAxisMonthFormatter()
            } else {
                xAxis.valueFormatter = MyAxisMonthFormatter()
            }

            xAxis.granularity = 1F
            xAxis.setDrawGridLines(false)
            xAxis.setDrawAxisLine(true)
            axisLeft.setDrawGridLines(false)
            extraRightOffset = 25f

            legend.isEnabled = false
            legend.orientation = Legend.LegendOrientation.VERTICAL
            legend.verticalAlignment = Legend.LegendVerticalAlignment.TOP
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
            legend.form = Legend.LegendForm.LINE


        }

    }

    var graph_lbel: String = ""
    private fun setDataToLineChart() {
        if (graph_Select == "1") {
            graph_lbel = "Daily"
        } else if (graph_Select == "2") {
            graph_lbel = "Weekly"
        } else {
            graph_lbel = "Monthly"
        }
        val weekOneSales = LineDataSet(week1(), graph_lbel)
        weekOneSales.lineWidth = 3f
        weekOneSales.valueTextSize = 12f
        weekOneSales.mode = LineDataSet.Mode.HORIZONTAL_BEZIER
        weekOneSales.color =
            ContextCompat.getColor(this@OrdersDashboardActivity, R.color.colorButton)
        weekOneSales.valueTextColor =
            ContextCompat.getColor(this@OrdersDashboardActivity, R.color.colorButton)
        weekOneSales.enableDashedLine(0F, 0F, 0F)

        val dataSet = ArrayList<ILineDataSet>()
        dataSet.add(weekOneSales)

        val lineData = LineData(dataSet)
        lineData.setDrawValues(false)


        if (graph_Select == "1") {
            binding.chartBrand.marker = ChartPopupDaily(this, HourGraph)
        } else if (graph_Select == "2") {
            binding.chartBrand.marker = ChartPopupWeekly(this, DayGraph)
        } else {
            binding.chartBrand.marker = ChartPopupMonthly(this, monthGraph)
        }

        binding.chartBrand.data = lineData
        binding.chartBrand.setDrawMarkers(true)
        // binding.chartBrand.data.isHighlightEnabled = true
        // binding.chartBrand.setOnChartValueSelectedListener(this)

        binding.chartBrand.invalidate()
    }

    private fun week1(): ArrayList<Entry> {
        val sales = ArrayList<Entry>()
        if (graph_Select == "1") {
            for (in_week in HourGraph.indices) {
                var total = HourGraph[in_week].footer_total.replace(",", "")
                sales.add(Entry(in_week.toFloat(), total.toFloat()))
            }
        } else if (graph_Select == "2") {
            for (in_week in DayGraph.indices) {
                var total = DayGraph[in_week].footer_total.replace(",", "")
                sales.add(Entry(in_week.toFloat(), total.toFloat()))
            }
        } else {
            for (in_week in monthGraph.indices) {
                var total = monthGraph[in_week].footer_total.replace(",", "")
                sales.add(Entry(in_week.toFloat(), total.toFloat()))
            }
        }


        return sales
    }

    inner class MyAxisHourFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < HourGraph.size) {
                HourGraph[index].hour
            } else {
                null
            }
        }
    }

    inner class MyAxisFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < DayGraph.size) {
                DayGraph[index].days
            } else {
                null
            }
        }
    }

    //Month
    inner class MyAxisMonthFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < monthGraph.size) {
                monthGraph[index].date
            } else {
                null
            }
        }
    }


    class ChartPopupMonthly(
        context: Context,
        private val models: ArrayList<OrderRouteGraphMonthlyDataNew.Month>
    ) : MarkerView(context, R.layout.chart_popup) {

        private var popupText: TextView? = null

        override fun refreshContent(e: Entry, highlight: Highlight?) {
            /*  popupText?.text = "${ highlight!!.x}"+"\n total:"+"${ highlight!!.y}"*/

            val xIndex = e.x.toInt()
            val model = models[xIndex]
            popupText?.text = "Date: " + model.date + "\nTotal Sales: " + model.footer_total

            super.refreshContent(e, highlight)
        }

        private var customOffset: MPPointF? = null
        override fun getOffset(): MPPointF {
            if (customOffset == null) {
                // center the marker horizontally and vertically
                customOffset = MPPointF((-(width / 2)).toFloat(), (-height).toFloat())
            }
            return customOffset!!
        }

        init {
            popupText = findViewById(R.id.popup_text)
        }
    }

    class ChartPopupDaily(
        context: Context,
        private val models: ArrayList<OrderRouteGraphDailyDataNew.Hour>
    ) : MarkerView(context, R.layout.chart_popup) {

        private var popupText: TextView? = null

        override fun refreshContent(e: Entry, highlight: Highlight?) {
            /*  popupText?.text = "${ highlight!!.x}"+"\n total:"+"${ highlight!!.y}"*/

            val xIndex = e.x.toInt()
            val model = models[xIndex]
            popupText?.text = "Hour: " + model.hour + "\nTotal Sales: " + model.footer_total

            super.refreshContent(e, highlight)
        }

        private var customOffset: MPPointF? = null
        override fun getOffset(): MPPointF {
            if (customOffset == null) {
                // center the marker horizontally and vertically
                customOffset = MPPointF((-(width / 2)).toFloat(), (-height).toFloat())
            }
            return customOffset!!
        }

        init {
            popupText = findViewById(R.id.popup_text)
        }
    }


    class ChartPopupWeekly(
        context: Context,
        private val models: ArrayList<OrderRouteGraphWeekDataNew.Day>
    ) : MarkerView(context, R.layout.chart_popup) {

        private var popupText: TextView? = null

        override fun refreshContent(e: Entry, highlight: Highlight?) {
            /*  popupText?.text = "${ highlight!!.x}"+"\n total:"+"${ highlight!!.y}"*/

            val xIndex = e.x.toInt()
            val model = models[xIndex]
            popupText?.text = "Day: " + model.days + "\nTotal Sales: " + model.footer_total

            super.refreshContent(e, highlight)
        }

        private var customOffset: MPPointF? = null
        override fun getOffset(): MPPointF {
            if (customOffset == null) {
                // center the marker horizontally and vertically
                customOffset = MPPointF((-(width / 2)).toFloat(), (-height).toFloat())
            }
            return customOffset!!
        }

        init {
            popupText = findViewById(R.id.popup_text)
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


    private fun getRouteSearch() {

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
            android.R.layout.simple_list_item_1, routeNameList!!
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
                binding.spRouteSelect.setText(adapter.getItem(position))

                for (vendorlist in arrDataRoute!!) {
                    if (vendorlist.route_name.equals(adapter.getItem(position))) {
                        route_id = vendorlist.routeId!!.toInt()
                        break
                    }

                }


                // Dismiss dialog
                deleteDialog.dismiss()
            }

        deleteDialog.show()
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
                    if (radio_selection == 1) {
                        callSalesDefaultApi()
                    } else {
                        callSalesDefaultCancelApi()
                    }


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    if (radio_selection == 1) {
                        callSalesDefaultApi()
                    } else {
                        callSalesDefaultCancelApi()
                    }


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
                    if (radio_selection == 1) {
                        //callSalesDefaultApi()
                        callSalesDailyApi()
                    } else {
                        //  callSalesDefaultCancelApi()
                        callSalesDailyCancelApi()
                    }


                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    if (radio_selection == 1) {
                        callSalesDefaultApi()
                    } else {
                        callSalesDefaultCancelApi()
                    }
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
}