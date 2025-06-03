package com.elitesoft.salessystem.activity.managmentDashboard

import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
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
import android.widget.CheckBox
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
import com.elitesoft.salessystem.model.AdminBrandwiseGraphData
import com.elitesoft.salessystem.model.AdminMaterialwiseGraphData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.ProductivityData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.SalesRouteGraphDailyData
import com.elitesoft.salessystem.model.SalesRouteGraphMonthlyData
import com.elitesoft.salessystem.model.SalesRouteGraphWeekData
import com.elitesoft.salessystem.model.TopRegionData
import com.elitesoft.salessystem.model.TopRouteData
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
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
import java.util.*
import kotlin.collections.ArrayList


open class SalesDashboardActivity : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: FragmentManagmentDashboardBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()

    // var arrDataRoute: ArrayList<RouteData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var regionNameGraph: ArrayList<TopRegionData.Data> = ArrayList()
    var routeNameGraph: ArrayList<TopRouteData.Data> = ArrayList()

    //var brandwiseName: ArrayList<AdminBrandwiseGraphData.Data>=ArrayList()
    var brandwiseName: ArrayList<AdminBrandwiseGraphData.Data> = ArrayList()
    var materialwiseName: java.util.ArrayList<AdminMaterialwiseGraphData.Data> =
        java.util.ArrayList()


    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0
    var graph_Select = "0"

    var DayGraph: ArrayList<SalesRouteGraphWeekData.Day> = ArrayList()
    var HourGraph: ArrayList<SalesRouteGraphDailyData.Hour> = ArrayList()
    var monthGraph: ArrayList<SalesRouteGraphMonthlyData.Month> = ArrayList()

    private var mDialog: Dialog? = null

    private var currentYear = 0
    private var yearSelected = 0
    private var monthSelected = 0
    private val textView: TextView? = null
    private val shortMonthsCheckBox: CheckBox? = null
    var str_choosen: String = ""

    var arrNavigationWarehouse: java.util.ArrayList<Warehouse> = java.util.ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentManagmentDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Sales Dashboard")
        // setNavigationView()

        //showFilterButton()

        binding.layRoute.visibility = View.VISIBLE
        baseBinding.btnFilter.setOnClickListener {
            binding.layRoute.visibility = View.VISIBLE
        }
        mPreferenceManager = SharedPreferenceManager(this@SalesDashboardActivity)

        db = DatabaseHandler(this@SalesDashboardActivity)

        // getRigionList()
       // getAdminRigionList()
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
                    this@SalesDashboardActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // getRoutes(region_id)
                //getAdminRouteList()
                getWarehouseList()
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
        str_choosen = "daily"


        binding.layDaily.setOnClickListener {
            binding.layDaily.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.white))
            binding.lblWeek.setTextColor(getResources().getColor(R.color.black))
            binding.lblMonth.setTextColor(getResources().getColor(R.color.black))

            graph_Select = "1"
            route_select = 1
            str_choosen = "daily"

            callSalesDailyApi()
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
            str_choosen = "monthly"
            callSalesWeeklyApi()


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
            str_choosen = "yearly"
            callSalesMonthlyApi()
        }


    }

    override fun onValueSelected(e: Entry?, h: Highlight?) {
        binding.chartBrand.setTouchEnabled(true)
        binding.chartBrand.setDrawMarkers(true)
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
                if (graph_Select == "1") {
                    callSalesDailyApi()
                } else if (graph_Select == "2") {
                    callSalesWeeklyApi()
                } else {
                    callSalesMonthlyApi()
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
        System.out.println("GrowthSale-->" + jObj.toString())


        ApiClient.getClient(this)
            .getSalesDailyNew(jObj)
            .enqueue(object :
                Callback<SalesRouteGraphDailyData> {
                override fun onResponse(
                    call: Call<SalesRouteGraphDailyData>,
                    response: Response<SalesRouteGraphDailyData>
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

                override fun onFailure(call: Call<SalesRouteGraphDailyData>, error: Throwable) {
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
        System.out.println("Growth-->" + jObj.toString())


        ApiClient.getClient(this)
            .getSalesWeeklyNew(jObj)
            .enqueue(object :
                Callback<SalesRouteGraphWeekData> {
                override fun onResponse(
                    call: Call<SalesRouteGraphWeekData>,
                    response: Response<SalesRouteGraphWeekData>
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

                override fun onFailure(call: Call<SalesRouteGraphWeekData>, error: Throwable) {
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
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getSalesMonthlyNew(jObj)
            .enqueue(object :
                Callback<SalesRouteGraphMonthlyData> {
                override fun onResponse(
                    call: Call<SalesRouteGraphMonthlyData>,
                    response: Response<SalesRouteGraphMonthlyData>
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

                override fun onFailure(call: Call<SalesRouteGraphMonthlyData>, error: Throwable) {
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
            .getSalesDefaultNew(jObj)
            .enqueue(object :
                Callback<SalesRouteGraphMonthlyData> {
                override fun onResponse(
                    call: Call<SalesRouteGraphMonthlyData>,
                    response: Response<SalesRouteGraphMonthlyData>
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

                override fun onFailure(call: Call<SalesRouteGraphMonthlyData>, error: Throwable) {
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
        weekOneSales.valueTextSize = 8f
        weekOneSales.mode = LineDataSet.Mode.HORIZONTAL_BEZIER
        weekOneSales.color =
            ContextCompat.getColor(this@SalesDashboardActivity, R.color.colorButton)
        weekOneSales.valueTextColor =
            ContextCompat.getColor(this@SalesDashboardActivity, R.color.colorButton)
        weekOneSales.enableDashedLine(0F, 0F, 0F)

        val dataSet = ArrayList<ILineDataSet>()
        dataSet.add(weekOneSales)

        val lineData = LineData(dataSet)
        // Disable drawn values
        lineData.setDrawValues(false)


        // Add a popup when you click a point
        if (graph_Select == "1") {
            binding.chartBrand.marker = ChartPopupDaily(this, HourGraph)
        } else if (graph_Select == "2") {
            binding.chartBrand.marker = ChartPopupWeekly(this, DayGraph)
        } else {
            binding.chartBrand.marker = ChartPopupMonthly(this, monthGraph)
        }
        // val markerView = CustomMarkerView(applicationContext,monthGraph)
        //binding.chartBrand.markerView = markerView

        binding.chartBrand.data = lineData
        //binding.chartBrand.data.isHighlightEnabled = true
        binding.chartBrand.setDrawMarkers(true)

        /*  binding.chartBrand.data.isHighlightEnabled = true
          binding.chartBrand.setOnChartValueSelectedListener(this)*/

        binding.chartBrand.invalidate()
        callBrandwiseGaph()
    }

    class CustomMarkerView(
        context: Context,
        private val models: ArrayList<SalesRouteGraphMonthlyData.Month>
    ) : MarkerView(context, R.layout.chart_popup) {

        // callbacks everytime the MarkerView is redrawn, can be used to update the
        // content (user-interface)
        private var popupText: TextView? = null
        //  private var totalValueText: TextView? = null

        override fun refreshContent(e: Entry, highlight: Highlight) {
            val xIndex = e.x.toInt()
            val model = models[xIndex]
            popupText?.text = "Total: " + model.footer_total
            // totalValueText?.text=model.footer_total
            /*tvDate.text = "Date: " + model.footer_total*/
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
            popupText = findViewById(R.id.tvPrice)
            // totalValueText = findViewById(R.id.tvDate)
        }

    }

    class ChartPopupMonthly(
        context: Context,
        private val models: ArrayList<SalesRouteGraphMonthlyData.Month>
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
        private val models: ArrayList<SalesRouteGraphDailyData.Hour>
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
        private val models: ArrayList<SalesRouteGraphWeekData.Day>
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
                    callSalesDailyApi()
                    //callSalesDefaultApi()
                    // getAdminRouteList()

                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    callSalesDailyApi()
                    //   callSalesDefaultApi()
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
                    callSalesDefaultApi()


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    callSalesDefaultApi()


                }
            })
    }


    //Brand Wise Graph

    private fun callBrandwiseGaph() {
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("date_format", graph_lbel)
        jObj.addProperty("region", region_id)
        jObj.add("route", list)
        System.out.println("brandwise--> " + jObj.toString())


        ApiClient.getClient(this)
            .getAdminBrandwiseData(jObj)
            .enqueue(object :
                Callback<AdminBrandwiseGraphData> {
                override fun onResponse(
                    call: Call<AdminBrandwiseGraphData>,
                    response: Response<AdminBrandwiseGraphData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodysbr", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            brandwiseName.clear()

                            for (hour_graph in response) {
                                brandwiseName.add(hour_graph)
                            }
                        }else{
                            brandwiseName.clear()
                        }


                    }
                    dismisDialog()
                    setBrandwiseChart()


                }

                override fun onFailure(call: Call<AdminBrandwiseGraphData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    brandwiseName.clear()
                    setBrandwiseChart()
                }
            })
    }

    //

    private fun setBrandwiseChart1() {

        var count=brandwiseName.size
        val xAxis: XAxis = binding.chartBrandwise.getXAxis()
        xAxis.labelCount = brandwiseName.size
        xAxis.isGranularityEnabled = true
        xAxis.granularity = count.toFloat()// Ensure minimum interval is respected

        val barDataSet = BarDataSet(brandProductData(), "")
        barDataSet.setDrawValues(true)
        val barData = BarData(barDataSet)
        binding.chartBrandwise.setData(barData)

        barData.barWidth = 0.6f
        binding.chartBrandwise.getAxisRight().setDrawGridLines(false)
        binding.chartBrandwise.getAxisLeft().setDrawGridLines(false)
        binding.chartBrandwise.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK
        binding.chartBrandwise.legend.isEnabled = false

        val rightYAxis: YAxis = binding.chartBrandwise.getAxisRight()
        rightYAxis.isEnabled = false
        //binding.chartRegion.setTouchEnabled(true)

        /* val leftYAxis: YAxis = binding.chartBrandwise.getAxisLeft()
         leftYAxis.spaceBottom = 0f
         // leftYAxis.setSpaceTop(25f);
         leftYAxis.setAxisMinimum(0f);
         leftYAxis.resetAxisMaximum()
         leftYAxis.setLabelCount(6, true)
         leftYAxis.textSize = 8f*/
        // mBarChart.getAxisLeft().setGranularity(100f);

        // leftYAxis.isGranularityEnabled=true

        // Configure the left Y axis
        val leftYAxis: YAxis = binding.chartBrandwise.axisLeft
        leftYAxis.setDrawGridLines(false)
        leftYAxis.setLabelCount(6, true)
        leftYAxis.axisMinimum = 0f

        // Optional: Set a fixed maximum to avoid jumping axis when filtered
        val maxY = (brandProductData().maxOfOrNull { it.y } ?: 0f) + 6f
        leftYAxis.axisMaximum = maxY

        leftYAxis.textSize = 8f
        leftYAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART)

        leftYAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return when {
                    value >= 1_00_00_000 -> String.format("%.1fCR", value / 1_00_00_000)
                    value >= 1_00_000     -> String.format("%.1fLAC", value / 1_00_000)
                    value >= 1_000        -> String.format("%.1fK", value / 1_000)
                    else                  -> value.toInt().toString()
                }
            }
        }


        binding.chartBrandwise.getXAxis()
            .setValueFormatter(MyAxisNonMovingProductFormatter())
        // xAxis.valueFormatter = IndexAxisValueFormatter(reversedXAxisLabels)
        // Reserve space on the left side to avoid Y-axis shifting
        binding.chartBrandwise.setExtraOffsets(10f, 10f, 10f, 40f)
        binding.chartBrandwise.setExtraLeftOffset(10f)

        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.labelRotationAngle = 30f
        // xAxis.labelRotationAngle = -45f
        // xAxis.granularity = 1f
        xAxis.textSize = 8f // Set the desired text size in float (e.g., 12f)
        barData.barWidth = 0.4f // Try values between 0.3f and 0.9f
        binding.chartBrandwise.getDescription().setEnabled(false)
        binding.chartBrandwise.invalidate() // refresh

        callMaterialwiseGaph()

    }
    private fun setBrandwiseChart() {
        val barEntries = brandProductData()
        val count = brandwiseName.size

        // Setup X-Axis
        val xAxis: XAxis = binding.chartBrandwise.xAxis
        xAxis.labelCount = count
        xAxis.isGranularityEnabled = true
        xAxis.granularity = 1f
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.labelRotationAngle = 30f
        xAxis.textSize = 8f
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = MyAxisNonMovingProductFormatter()

        // Create dataset
        val barDataSet = BarDataSet(barEntries, "")
        barDataSet.setDrawValues(true)
        barDataSet.valueTextColor = Color.BLACK

        // Optional: Format values above bars too
        /*  barDataSet.valueFormatter = object : ValueFormatter() {
              override fun getBarLabel(barEntry: BarEntry?): String {
                  val value = barEntry?.y ?: 0f
                  return when {
                      value >= 1_00_00_000 -> String.format("%.1fCR", value / 1_00_00_000)
                      value >= 1_00_000    -> String.format("%.1fLAC", value / 1_00_000)
                      value >= 1_000       -> String.format("%.1fK", value / 1_000)
                      else                 -> value.toInt().toString()
                  }
              }
          }
  */
        // Setup bar data
        val barData = BarData(barDataSet)
        barData.barWidth = 0.4f
        binding.chartBrandwise.data = barData

        // Setup Right Y-Axis
        val rightYAxis: YAxis = binding.chartBrandwise.axisRight
        rightYAxis.isEnabled = false
        rightYAxis.setDrawGridLines(false)

        // Setup Left Y-Axis
        val leftYAxis: YAxis = binding.chartBrandwise.axisLeft
        leftYAxis.setDrawGridLines(false)
        leftYAxis.setLabelCount(6, true)
        leftYAxis.axisMinimum = 0f
        leftYAxis.textSize = 8f
        leftYAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART)

        // Fixed or dynamic Y-Axis max to avoid jump
        val maxY = (barEntries.maxOfOrNull { it.y } ?: 0f) + 6f
        leftYAxis.axisMaximum = maxOf(maxY, 1_00_000f) // use a minimum axis max for stability

        // Formatter to prevent label width change
        /*leftYAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val formatted = when {
                    value >= 1_00_00_000 -> String.format("%.1fCR", value / 1_00_00_000)
                    value >= 1_00_000    -> String.format("%.1fLAC", value / 1_00_000)
                    value >= 1_000       -> String.format("%.1fK", value / 1_000)
                    else                 -> value.toInt().toString()
                }
                return String.format("%-6s", formatted) // pad to fixed width
            }
        }*/

        // General chart styling
        binding.chartBrandwise.legend.isEnabled = false
        binding.chartBrandwise.description.isEnabled = false

        // Prevent axis shift (set padding)
        binding.chartBrandwise.setExtraOffsets(10f, 10f, 10f, 40f)
        binding.chartBrandwise.setExtraLeftOffset(0f) // Reserve space for long Y-axis labels

        // Refresh chart
        binding.chartBrandwise.notifyDataSetChanged()
        binding.chartBrandwise.invalidate()

        // Continue with next chart logic
        callMaterialwiseGaph()
    }



    private fun brandProductData(): java.util.ArrayList<BarEntry> {
        val sales = java.util.ArrayList<BarEntry>()
        sales.clear()
        for (in_week in brandwiseName.indices) {
            var check = brandwiseName[in_week].total_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }


    inner class MyAxisNonMovingProductFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < brandwiseName.size) {
                brandwiseName[index].brand_name
            } else {
                null
            }
        }
    }

    //Material Wise Graph

    private fun callMaterialwiseGaph() {
        shoProgressDialog()
        val jObj = JsonObject()
        jObj.addProperty("date_format", graph_lbel)
        jObj.addProperty("warehouse", region_id)
        jObj.add("route", list)
        System.out.println("materialwise--> " + jObj.toString())


        ApiClient.getClient(this)
            .getAdminMaterialwiseData(jObj)
            .enqueue(object :
                Callback<AdminMaterialwiseGraphData> {
                override fun onResponse(
                    call: Call<AdminMaterialwiseGraphData>,
                    response: Response<AdminMaterialwiseGraphData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        materialwiseName.clear()
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            for (hour_graph in response) {
                                materialwiseName.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()
                    if (materialwiseName.isNotEmpty()) {
                        //  setMaterialwiseChart()
                        setChartData()
                    }


                }

                override fun onFailure(call: Call<AdminMaterialwiseGraphData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    brandwiseName.clear()
                    if (materialwiseName.isNotEmpty()) {
                        // setMaterialwiseChart()
                        setChartData()
                    }
                }
            })
    }

    //
    //Piechart Customer Segment
    fun setChartData() {
        binding.chartPieMaterialwise.setUsePercentValues(true);
        binding.chartPieMaterialwise.getDescription().setEnabled(false);
        // binding.chartPieMaterialwise.setExtraOffsets(15f, 5f, 5f, 5f);
        binding.chartPieMaterialwise.setExtraOffsets(72f, 5f, 0f, 5f)

        binding.chartPieMaterialwise.setDragDecelerationFrictionCoef(0.95f);

        //binding.chartPieMaterialwise.setCenterTextTypeface(tfLight);
        //binding.chartPieMaterialwise.setCenterText(generateCenterSpannableText());

        binding.chartPieMaterialwise.setDrawHoleEnabled(true);
        binding.chartPieMaterialwise.setHoleColor(Color.WHITE);

        binding.chartPieMaterialwise.setTransparentCircleColor(Color.WHITE);
        binding.chartPieMaterialwise.setTransparentCircleAlpha(110);

        binding.chartPieMaterialwise.setHoleRadius(58f);
        binding.chartPieMaterialwise.setTransparentCircleRadius(61f);

        binding.chartPieMaterialwise.setDrawCenterText(false);

        binding.chartPieMaterialwise.setRotationAngle(0F);
        // enable rotation of the chartPieMaterialwise by touch
        binding.chartPieMaterialwise.setRotationEnabled(false)
        binding.chartPieMaterialwise.setHighlightPerTapEnabled(true)

        // chartPieMaterialwise.setUnit(" €");
        // chartPieMaterialwise.setDrawUnitsInChart(true);

        // add a selection listener
        // binding.chartPieMaterialwise.setOnChartValueSelectedListener(this)

        binding.chartPieMaterialwise.setUsePercentValues(true);
        binding.chartPieMaterialwise.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                if (e is PieEntry) {
                    // val percentage = e.value
                    val percentage = (e.value / totalSum) * 100
                    val label = e.label

                    // Show a Toast or handle the click event
                    /* Toast.makeText(
                         binding.root.context,
                         "$label, Percentage: ${String.format("%.2f", percentage)}%",
                         Toast.LENGTH_SHORT
                     ).show()*/
                    Toast.makeText(
                        binding.root.context,
                        "$label, Percentage: ${String.format("%.2f", percentage)}%",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onNothingSelected() {
                // Optional: Handle when no slice is selected
            }
        })

        binding.chartPieMaterialwise.animateY(1400, Easing.EaseInOutQuad)
        // chartPieMaterialwise.spin(2000, 0, 360);

        // chartPieMaterialwise.spin(2000, 0, 360);
        val l: Legend = binding.chartPieMaterialwise.getLegend()
        l.verticalAlignment = Legend.LegendVerticalAlignment.TOP
        l.horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
        l.orientation = Legend.LegendOrientation.VERTICAL
        l.setDrawInside(false)
        l.xEntrySpace = 4f
        l.yEntrySpace = 0f
        l.yOffset = 0f
        // l.yOffset = 20f // Increases space between the legend and the chart
        l.xOffset = 8f // Adjust horizontal space if needed

        // entry label styling
        binding.chartPieMaterialwise.setEntryLabelColor(Color.WHITE)
        // binding.chartPieMaterialwise.setEntryLabelTypeface(tfRegular)
        binding.chartPieMaterialwise.setDrawEntryLabels(false)
        binding.chartPieMaterialwise.setEntryLabelTextSize(0f)

        setData(materialwiseName.size, 50F)
    }
    var totalSum = 0f
    private fun setData(count: Int, range: Float) {
        val entries: java.util.ArrayList<PieEntry> = java.util.ArrayList()
        val colors: java.util.ArrayList<Int> = java.util.ArrayList()
        for (cust in materialwiseName) {
            //    entries.add(PieEntry(cust.total_customer.toFloat(), cust.customer_category_name))
            var total_sales= Utils.getCurrencyFormate2(this, cust.total_sale.toDouble())
            var value = cust.total_sale.toFloat()
            totalSum += value
            entries.add(
                PieEntry(
                    cust.total_sale.toFloat(),
                    cust.material_group_name + " (" + total_sales + ")"
                )
            )

            //Color
            val rnd = Random()
            val color = Color.argb(255, rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256))
            colors.add(color)
        }
        // Sort entries by value in descending order
        entries.sortByDescending { it.value }

        // Update colors to match the sorted entries
        val sortedColors = entries.map { entry ->
            val index = materialwiseName.indexOfFirst { it.material_group_name in entry.label }
            colors[index]
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.setDrawIcons(true)
        dataSet.sliceSpace = 2f
        dataSet.iconsOffset = MPPointF(0F, 40F)
        dataSet.selectionShift = 5f

        // add a lot of colors
        // colors.add(Color.parseColor("#FF0F0F"))
        //dataSet.colors = colors
        dataSet.colors = sortedColors
        //dataSet.setSelectionShift(0f);
        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter())
        data.setValueTextSize(10f)
        data.setValueTextColor(Color.WHITE)
        // data.setValueTypeface(tfLight)
        binding.chartPieMaterialwise.setData(data)
        binding.chartPieMaterialwise.data.setDrawValues(false)

        // undo all highlights
        binding.chartPieMaterialwise.highlightValues(null)
        binding.chartPieMaterialwise.invalidate()

    }

    private fun setMaterialwiseChart() {
        try {
            val xAxis: XAxis = binding.chartMaterialwise.getXAxis()
            xAxis.labelCount = materialwiseName.size


            val barDataSet = BarDataSet(MaterialProductData(), "")
            barDataSet.setDrawValues(true)
            val barData = BarData(barDataSet)
            binding.chartMaterialwise.setData(barData)

            barData.barWidth = 0.6f
            binding.chartMaterialwise.getAxisRight().setDrawGridLines(false)
            binding.chartMaterialwise.getAxisLeft().setDrawGridLines(false)
            binding.chartMaterialwise.getXAxis().setDrawGridLines(false)
            // on below line we are setting colors for our bar chart text
            barDataSet.valueTextColor = Color.BLACK
            binding.chartMaterialwise.legend.isEnabled = false

            val rightYAxis: YAxis = binding.chartMaterialwise.getAxisRight()
            rightYAxis.isEnabled = false
            //binding.chartRegion.setTouchEnabled(true)

            val leftYAxis: YAxis = binding.chartMaterialwise.getAxisLeft()
            leftYAxis.spaceBottom = 0f
            // leftYAxis.setSpaceTop(25f);
            leftYAxis.setAxisMinimum(0f);
            leftYAxis.resetAxisMaximum()
            //  leftYAxis.setLabelCount(6, true)
            leftYAxis.textSize = 8f
            // mBarChart.getAxisLeft().setGranularity(100f);

            // leftYAxis.isGranularityEnabled=true

            binding.chartMaterialwise.getXAxis()
                .setValueFormatter(MyAxisMaterialProductFormatter())
            // xAxis.valueFormatter = IndexAxisValueFormatter(reversedXAxisLabels)
            binding.chartMaterialwise.setExtraOffsets(
                10f,
                10f,
                10f,
                40f
            ) // Adjust the offsets as needed

            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.labelRotationAngle = 30f
            // xAxis.labelRotationAngle = -45f
            // xAxis.granularity = 1f
            xAxis.textSize = 8f // Set the desired text size in float (e.g., 12f)
            binding.chartMaterialwise.getDescription().setEnabled(false)
            binding.chartMaterialwise.invalidate() // refresh
        } catch (e: Exception) {

        }

    }

    private fun MaterialProductData(): java.util.ArrayList<BarEntry> {
        val sales = java.util.ArrayList<BarEntry>()
        try {

            sales.clear()
            for (in_week in materialwiseName.indices) {
                var check = materialwiseName[in_week].total_sale.replace(",", "")
                sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
            }


        } catch (e: Exception) {
        }
        return sales
    }


    inner class MyAxisMaterialProductFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < materialwiseName.size) {
                materialwiseName[index].material_group_name
            } else {
                null
            }
        }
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