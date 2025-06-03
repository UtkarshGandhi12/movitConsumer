package com.elitesoft.salessystem.activity.managmentDashboard

import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.TopSalesmanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivitySalesreportDashboardBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.TopMovingProductData
import com.elitesoft.salessystem.model.TopNonMovingProductData
import com.elitesoft.salessystem.model.TopRegionData
import com.elitesoft.salessystem.model.TopRouteData
import com.elitesoft.salessystem.model.TopSalesmanData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.dewinjm.monthyearpicker.MonthFormat
import com.github.dewinjm.monthyearpicker.MonthYearPickerDialogFragment
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.text.DateFormatSymbols
import java.util.*


open class SalesReportDashboardActivity : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: ActivitySalesreportDashboardBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var regionNameGraph: ArrayList<TopRegionData.Data> = ArrayList()
    var routeNameGraph1: ArrayList<TopRouteData.Data> = ArrayList()
    var routeNameGraph: MutableList<TopRouteData.Data> = ArrayList()
    var movingProductGraph: ArrayList<TopMovingProductData.Data> = ArrayList()
    var nonmovingProductGraph: ArrayList<TopNonMovingProductData.Data> = ArrayList()
    var topSalesmanGraph: ArrayList<TopSalesmanData.Data> = ArrayList()

    var mAdapter: TopSalesmanAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0

    private var mDialog: Dialog? = null

    private var currentYear = 0
    private var yearSelected = 0
    private var monthSelected = 0
    private val textView: TextView? = null
    private val shortMonthsCheckBox: CheckBox? = null
    var count: Int = 0

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesreportDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Performance Analysis")
        // setNavigationView()

        showFilterButton()

        binding.layDate.visibility = View.GONE
        baseBinding.btnFilter.setOnClickListener {
            if (count == 0) {
                count = 1
                binding.layDate.visibility = View.VISIBLE
            } else {
                count = 0
                binding.layDate.visibility = View.GONE
            }
        }
        mPreferenceManager = SharedPreferenceManager(this@SalesReportDashboardActivity)

        db = DatabaseHandler(this@SalesReportDashboardActivity)

        getAdminRigionList()

        binding.spRigionSelect.setOnClickListener {
            getRigion()
        }

        binding.spRouteSelect.setOnClickListener {
            // getRoutes("")
            if (region_id == "") {
                Toast.makeText(
                    this@SalesReportDashboardActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // getRoutes(region_id)
                getAdminRouteList()
            }
        }


        binding.spMonthYear.setOnClickListener {
            if (optionSelect_year == 1) {
                createDialogWithoutDateField()
            } else {
                displayMonthYearPickerDialogFragment(
                    true, true
                )
            }

        }

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            val text = if (R.id.rgYes == checkedId) "Yes" else "No"
            if (text == "Yes") {
                count = 0
                binding.layDate.visibility = View.GONE
                binding.lblCurrentMonth.text = "Current\nYear Sales"
                binding.lblPreviousMonth.text = "Previous\nYear Sales"
                optionSelect_year = 1
                binding.spMonthYear.text = String.format(currentYear.toString())
                yearSelected = currentYear
                callSalesRegion(monthSend, yearSelected)

            } else {
                count = 0
                binding.layDate.visibility = View.GONE
                binding.lblCurrentMonth.text = "Current\nMonth Sales"
                binding.lblPreviousMonth.text = "Previous\nMonth Sales"
                optionSelect_year = 2
                updateViews()
            }
        }

        val calendar = Calendar.getInstance()
        currentYear = calendar[Calendar.YEAR]
        yearSelected = currentYear
        monthSelected = calendar[Calendar.MONTH]


    }

    override fun onValueSelected(e: Entry?, h: Highlight?) {
        binding.chartRegion.setTouchEnabled(true)
        binding.chartRegion.setDrawMarkers(true)
        binding.chartRegion.highlightValue(h, true);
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
                for (select_id in arrDataRegion) {
                    if (adapter.getItem(position) == select_id.region_name) {
                        region_id = select_id.id.toString()
                    }
                }
                // getRoutes(region_id)
                getAdminRouteList()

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
                if (optionSelect_year == 1) {
                    createDialogWithoutDateField()
                } else {
                    displayMonthYearPickerDialogFragment(
                        true, true
                    )
                }


            }
        }
    }

    private fun callSalesRegion(monthSend: Int, yearSelected: Int) {
        shoProgressDialog()
        binding.layDate.visibility = View.GONE
        /*  val jObj = JsonObject()
          jObj.addProperty("month", monthSend.toString())
          jObj.addProperty("year", yearSelected)*/
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        // jObj.add("route", list)
        System.out.println("Growth-->" + jObj.toString())


        ApiClient.getClient(this)
            .getTopRegionSale(jObj)
            .enqueue(object :
                Callback<TopRegionData> {
                override fun onResponse(
                    call: Call<TopRegionData>,
                    response: Response<TopRegionData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            regionNameGraph.clear()

                            for (hour_graph in response) {
                                regionNameGraph.add(hour_graph)
                            }
                        }


                    }
                    //dismisDialog()
                    setRegion()

                }

                override fun onFailure(call: Call<TopRegionData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    /* private fun setRegion() {


         val barDataSet = BarDataSet(week1(), "")
         barDataSet.setDrawValues(true)
         val barData = BarData(barDataSet)
         binding.chartRegion.setData(barData)
         barData.barWidth = 0.3f
         binding.chartRegion.invalidate() // refresh
         binding.chartRegion.getAxisRight().setDrawGridLines(false)
         binding.chartRegion.getAxisLeft().setDrawGridLines(false)
         binding.chartRegion.getXAxis().setDrawGridLines(false)
         // on below line we are setting colors for our bar chart text
         barDataSet.valueTextColor = Color.BLACK

         val rightYAxis: YAxis = binding.chartRegion.getAxisRight()
         rightYAxis.isEnabled = false
         binding.chartRegion.setTouchEnabled(true)

         binding.chartRegion.getXAxis().setValueFormatter(MyAxisHourFormatter())

         val xAxis: XAxis = binding.chartRegion.getXAxis()
         xAxis.labelCount = regionNameGraph.size
         xAxis.position = XAxis.XAxisPosition.BOTTOM
         xAxis.labelRotationAngle = 30f
         binding.chartRegion.getDescription().setEnabled(false)

         callSalesRoute(monthSend, yearSelected)
     }*/

    private fun setRegion() {

        val barDataSet = BarDataSet(week1(), "Current Month")
        barDataSet.setDrawValues(true)
        barDataSet.valueTextSize = 9f
        barDataSet.valueTextColor = Color.BLACK
        barDataSet.setColors(Color.parseColor("#A0D063"));
        val barDataSet1 = BarDataSet(week2(), "Previous Month")
        barDataSet1.setDrawValues(true)
        barDataSet1.valueTextSize = 9f
        barDataSet1.valueTextColor = Color.BLACK
        barDataSet1.setColors(Color.parseColor("#DF8142"));
        val barData = BarData(barDataSet1, barDataSet)
        //  val data = BarData(barDataSet.map { it }.reversed())
        binding.chartRegion.setData(barData)
        binding.chartRegion.getAxisRight().setDrawGridLines(false)
        binding.chartRegion.getAxisLeft().setDrawGridLines(false)
        binding.chartRegion.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chartMonthlyProductivity text

        val legend = binding.chartRegion.legend
        legend.isEnabled = true  // Ensure the legend is visible
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.orientation = Legend.LegendOrientation.HORIZONTAL
        legend.setDrawInside(false)  // Prevents overlapping with chart
        legend.yOffset = 10f  // Moves legend slightly up
        legend.xEntrySpace = 20f  // Increases space between legend items
        legend.formSize = 12f  // Adjust icon size
        legend.textSize = 12f  // Improve readability
        binding.chartRegion.setExtraOffsets(0f, 0f, 0f, 10f)

        val rightYAxis: YAxis = binding.chartRegion.getAxisRight()
        // rightYAxis.isInverted=true
        rightYAxis.isEnabled = true
        rightYAxis.spaceBottom = 0f
        // rightYAxis.setSpaceTop(25f);
        rightYAxis.setAxisMinimum(0f);
        rightYAxis.setCenterAxisLabels(false)
        rightYAxis.setLabelCount(5, true)
        binding.chartRegion.setTouchEnabled(true)

        val leftYAxis: YAxis = binding.chartRegion.getAxisLeft()
        leftYAxis.isEnabled = false
        leftYAxis.spaceBottom = 0f
        leftYAxis.setSpaceTop(25f);
        leftYAxis.setAxisMinimum(1000f);
        // leftYAxis.setLabelCount(5, true)

        binding.chartRegion.getXAxis().setValueFormatter(MyAxisHourFormatter())

        val xAxis: XAxis = binding.chartRegion.getXAxis()
        xAxis.labelCount = regionNameGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        //xAxis.labelRotationAngle = 45f
        binding.chartRegion.getDescription().setEnabled(false)
        xAxis.granularity = 1f;
        xAxis.isGranularityEnabled = true;
        xAxis.setAvoidFirstLastClipping(true)
        //xAxis.setCenterAxisLabels(true)
        //xAxis.isCenterAxisLabelsEnabled
        val barSpace = 0.02f
        val groupSpace = 0.28f
        val groupCount = 2

        //IMPORTANT *****
        barData.barWidth = 0.28f;
        binding.chartRegion.setDrawValueAboveBar(true)
        binding.chartRegion.getXAxis().axisMinimum = 0f;
        binding.chartRegion.setVisibleXRangeMinimum(regionNameGraph.size.toFloat() - 1f)
        /*  binding.chartProductivity.getXAxis().axisMaximum =
              0 + binding.chartProductivity.barData.getGroupWidth(groupSpace, barSpace) * groupCount;*/

        binding.chartRegion.groupBars(
            0f,
            groupSpace,
            barSpace
        ); // perform the "explicit" grouping
        //***** IMPORTANT
        binding.chartRegion.invalidate() // refresh

        callSalesRoute(monthSend, yearSelected)

    }

    private fun setRegion1() {

        val barDataSet = BarDataSet(week1(), "Current Month")
        barDataSet.setDrawValues(true)
        barDataSet.setColors(Color.parseColor("#A0D063"));
        val barDataSet1 = BarDataSet(week2(), "Previous Month")
        barDataSet1.setDrawValues(true)
        barDataSet1.setColors(Color.parseColor("#DF8142"));

        val dataSets = ArrayList<IBarDataSet>()
        dataSets.add(barDataSet);
        dataSets.add(barDataSet1);
        val barData = BarData(dataSets)
        binding.chartRegion.setData(barData)
        binding.chartRegion.invalidate() // refresh
        binding.chartRegion.getAxisRight().setDrawGridLines(false)
        binding.chartRegion.getAxisLeft().setDrawGridLines(false)
        binding.chartRegion.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chartMonthlyProductivity text
        barDataSet.valueTextColor = Color.BLACK

        /*val rightYAxis: YAxis = binding.chartRegion.getAxisRight()
        rightYAxis.isEnabled = false*/

        val rightYAxis: YAxis = binding.chartRegion.getAxisRight()
        // rightYAxis.isInverted=true
        rightYAxis.isEnabled = true
        rightYAxis.spaceBottom = 0f
        rightYAxis.setSpaceTop(25f);
        rightYAxis.setAxisMinimum(0f);
        rightYAxis.setCenterAxisLabels(true)
        rightYAxis.setLabelCount(4, true)
        binding.chartRoute.setTouchEnabled(true)


        val leftYAxis: YAxis = binding.chartRegion.getAxisLeft()
        leftYAxis.isInverted = false
        leftYAxis.spaceBottom = 0f
        leftYAxis.setSpaceTop(25f);
        leftYAxis.setAxisMinimum(0f);
        //leftYAxis.setCenterAxisLabels(true)
        val xAxis: XAxis = binding.chartRegion.getXAxis()
        xAxis.labelCount = regionNameGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f;
        // xAxis.labelRotationAngle = 45f
        xAxis.isAvoidFirstLastClippingEnabled
        xAxis.isCenterAxisLabelsEnabled

        /*   xAxis.apply {
               position = XAxis.XAxisPosition.TOP // ✅ Fix for horizontal bars
               labelCount = regionNameGraph.size
               granularity = 1f
               labelRotationAngle = 45f
               setDrawGridLines(false)
               valueFormatter = MyAxisHourFormatter()
               axisMinimum = 0f
               axisMaximum = regionNameGraph.size.toFloat() // ✅ Fix for correct grouping
           }*/

        binding.chartRegion.getXAxis().setValueFormatter(MyAxisHourFormatter())

        // xAxis.setCenterAxisLabels(true)
        binding.chartRegion.getDescription().setEnabled(false)

        val barSpace = 0.05f
        val groupSpace = 0.3f
        val groupCount = 2

        //IMPORTANT *****
        barData.barWidth = 0.28f;

        //binding.chartRegion.getXAxis().axisMinimum = 0f
        //binding.chartRegion.setVisibleXRangeMinimum(regionNameGraph.size.toFloat())
        //xAxis.setCenterAxisLabels(true)

        /*   binding.chartRegion.getBarData().setBarWidth(0.2f)
        val groupSpace1: Float = 1f - (barSpace + 0.2f) * groupCount*/
        /* binding.chartRoute.getXAxis().axisMinimum = 0f;
         binding.chartRoute.setVisibleXRangeMinimum(12f)*/

        binding.chartRegion.groupBars(
            0f,
            groupSpace,
            barSpace
        ) /// perform the "explicit" grouping

        callSalesRoute(monthSend, yearSelected)
    }


    private fun week1(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        sales.clear()
        for (in_week in regionNameGraph.indices) {
            var check = regionNameGraph[in_week].current_month_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    private fun week2(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        sales.clear()
        for (in_week in regionNameGraph.indices) {
            var check = regionNameGraph[in_week].previous_month_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }


    inner class MyAxisHourFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()

            return if (index < regionNameGraph.size) {
                regionNameGraph[index].region_name
            } else {
                null
            }
        }
    }

    //Route
    private fun callSalesRoute(monthSend: Int, yearSelected: Int) {
        //shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        // jObj.add("route",list)
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getTopRouteSale(jObj)
            .enqueue(object :
                Callback<TopRouteData> {
                override fun onResponse(
                    call: Call<TopRouteData>,
                    response: Response<TopRouteData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            routeNameGraph1.clear()
                            routeNameGraph.clear()

                            val temp = (response.size)

                            for (hour_graph in response) {
                                routeNameGraph1.add(hour_graph)
                            }

                            routeNameGraph = routeNameGraph1.asReversed()
                        }


                    }
                    setRouteData()

                }

                override fun onFailure(call: Call<TopRouteData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }


    /*   private fun setRouteData() {

           *//* val barDataSet = BarDataSet(routeData(), "")
         barDataSet.setDrawValues(true)
         val barData = BarData(barDataSet)
         binding.chartRoute.setData(barData)
         binding.chartRoute.invalidate() // refresh
         binding.chartRoute.getAxisRight().setDrawGridLines(false)
         binding.chartRoute.getAxisLeft().setDrawGridLines(false)
         binding.chartRoute.getXAxis().setDrawGridLines(false)
         // on below line we are setting colors for our bar chart text
         barDataSet.valueTextColor = Color.BLACK

         val rightYAxis: YAxis = binding.chartRoute.getAxisRight()
         rightYAxis.isEnabled = false
         binding.chartRoute.setTouchEnabled(true)

         binding.chartRoute.getXAxis().setValueFormatter(MyAxisRouteFormatter())

         val xAxis: XAxis = binding.chartRoute.getXAxis()
         xAxis.labelCount = routeNameGraph.size
         xAxis.position = XAxis.XAxisPosition.BOTTOM
         xAxis.labelRotationAngle = 90f
         binding.chartRoute.getDescription().setEnabled(false)
 *//*
        // callMovingProduct()

        val barDataSet = BarDataSet(routeData(), "Current Month")
        barDataSet.setDrawValues(true)
        barDataSet.setColors(Color.parseColor("#FF0F0F"));
        val barDataSet1 = BarDataSet(routePreData(), "Previous Month")
        barDataSet1.setDrawValues(true)
        barDataSet1.setColors(Color.parseColor("#A0D063"));
        val barData = BarData(barDataSet, barDataSet1)
        binding.chartRoute.setData(barData)

        binding.chartRoute.getAxisRight().setDrawGridLines(false)
        binding.chartRoute.getAxisLeft().setDrawGridLines(false)
        binding.chartRoute.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chartMonthlyProductivity text
        barDataSet.valueTextColor = Color.BLACK

        val rightYAxis: YAxis = binding.chartRoute.getAxisRight()
        rightYAxis.isEnabled = true
        rightYAxis.spaceBottom = 0f

        val leftYAxis: YAxis = binding.chartRoute.getAxisLeft()
        leftYAxis.isEnabled = false
        leftYAxis.spaceBottom = 0f

        binding.chartRoute.getXAxis().setValueFormatter(MyAxisRouteFormatter())

        val xAxis: XAxis = binding.chartRoute.getXAxis()
        xAxis.labelCount = routeNameGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        binding.chartRoute.getDescription().setEnabled(false)
        xAxis.granularity = 0f;
        xAxis.isGranularityEnabled = false;
        val barSpace = 0.02f
        val groupSpace = 0.2f
        val groupCount = 2

//IMPORTANT *****
        barData.barWidth = 0.4f;
        //binding.chartRegion.getXAxis().axisMinimum = 0f
        binding.chartRoute.setVisibleXRangeMinimum(routeNameGraph.size.toFloat())
        //xAxis.setCenterAxisLabels(true)

        binding.chartRoute.groupBars(
            0f,
            groupSpace,
            barSpace
        ) // perform the "explicit" grouping

        binding.chartRoute.invalidate() // refresh
        callTopSalesman()
    }*/

    private fun setRouteData() {

        val barDataSet = BarDataSet(routeData(), "Current Month")
        barDataSet.setDrawValues(true)
        barDataSet.valueTextSize = 9f
        barDataSet.valueTextColor = Color.BLACK
        barDataSet.setColors(Color.parseColor("#A0D063"));
        val barDataSet1 = BarDataSet(routePreData(), "Previous Month")
        barDataSet1.setDrawValues(true)
        barDataSet1.valueTextSize = 9f
        barDataSet1.valueTextColor = Color.BLACK
        barDataSet1.setColors(Color.parseColor("#DF8142"));
        val barData = BarData(barDataSet1, barDataSet)
        //  val data = BarData(barDataSet.map { it }.reversed())
        binding.chartRoute.setData(barData)
        binding.chartRoute.getAxisRight().setDrawGridLines(false)
        binding.chartRoute.getAxisLeft().setDrawGridLines(false)
        binding.chartRoute.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chartMonthlyProductivity text

        val legend = binding.chartRoute.legend
        legend.isEnabled = true  // Ensure the legend is visible
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.orientation = Legend.LegendOrientation.HORIZONTAL
        legend.setDrawInside(false)  // Prevents overlapping with chart
        legend.yOffset = 10f  // Moves legend slightly up
        legend.xEntrySpace = 20f  // Increases space between legend items
        legend.formSize = 12f  // Adjust icon size
        legend.textSize = 12f  // Improve readability
        binding.chartRoute.setExtraOffsets(0f, 0f, 0f, 10f)

        val rightYAxis: YAxis = binding.chartRoute.getAxisRight()
        // rightYAxis.isInverted=true
        rightYAxis.isEnabled = true
        rightYAxis.spaceBottom = 0f
        rightYAxis.setSpaceTop(25f);
        rightYAxis.setAxisMinimum(0f);
        rightYAxis.setCenterAxisLabels(false)
        rightYAxis.setLabelCount(5, true)
        binding.chartRoute.setTouchEnabled(true)


        val leftYAxis: YAxis = binding.chartRoute.getAxisLeft()
        leftYAxis.isEnabled = false
        leftYAxis.spaceBottom = 0f
        leftYAxis.setSpaceTop(25f);
        leftYAxis.setAxisMinimum(0f);
        // leftYAxis.setLabelCount(5, true)

        binding.chartRoute.getXAxis().setValueFormatter(MyAxisRouteFormatter())

        val xAxis: XAxis = binding.chartRoute.getXAxis()
        xAxis.labelCount = routeNameGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        //xAxis.labelRotationAngle = 45f
        binding.chartRoute.getDescription().setEnabled(false)
        xAxis.granularity = 1f;
        xAxis.isGranularityEnabled = true;
        // xAxis.isAvoidFirstLastClippingEnabled
        //xAxis.isCenterAxisLabelsEnabled
        val barSpace = 0.05f
        val groupSpace = 0.3f
        val groupCount = 2


//IMPORTANT *****
        barData.barWidth = 0.27f;
        binding.chartRoute.setDrawValueAboveBar(true)
        binding.chartRoute.getXAxis().axisMinimum = 0f;
        binding.chartRoute.setVisibleXRangeMinimum(routeNameGraph.size.toFloat() - 1f)
        /*  binding.chartProductivity.getXAxis().axisMaximum =
              0 + binding.chartProductivity.barData.getGroupWidth(groupSpace, barSpace) * groupCount;*/

        binding.chartRoute.groupBars(
            0f,
            groupSpace,
            barSpace
        ); // perform the "explicit" grouping
        //***** IMPORTANT
        binding.chartRoute.invalidate() // refresh

        callTopSalesman()

    }


    private fun routeData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        for (in_week in routeNameGraph.indices) {
            var check = routeNameGraph[in_week].current_month_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    private fun routePreData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        for (in_week in routeNameGraph.indices) {
            var check = routeNameGraph[in_week].previous_month_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    inner class MyAxisRouteFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < routeNameGraph.size) {
                routeNameGraph[index].route_name
            } else {
                null
            }
        }
    }

    //Moving Product

    private fun callMovingProduct() {
        shoProgressDialog()

        val jObj = JsonObject()
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        //  jObj.add("route",list)
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getTopProductMovingSale(jObj)
            .enqueue(object :
                Callback<TopMovingProductData> {
                override fun onResponse(
                    call: Call<TopMovingProductData>,
                    response: Response<TopMovingProductData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            movingProductGraph.clear()

                            for (hour_graph in response) {
                                movingProductGraph.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()

                    setMovingProduct()

                }

                override fun onFailure(call: Call<TopMovingProductData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setMovingProduct()

                }
            })
    }

    //Top Salesman
    private fun callTopSalesman() {
        // shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        //  jObj.add("route",list)
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getTopSalesman(jObj)
            .enqueue(object :
                Callback<TopSalesmanData> {
                override fun onResponse(
                    call: Call<TopSalesmanData>,
                    response: Response<TopSalesmanData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            topSalesmanGraph.clear()

                            for (hour_graph in response) {
                                topSalesmanGraph.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<TopSalesmanData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setUpRecycler()

                }
            })
    }

    private fun setUpRecycler() {
        count = 0
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@SalesReportDashboardActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = TopSalesmanAdapter(this@SalesReportDashboardActivity, topSalesmanGraph)
        binding!!.rvMoving.adapter = mAdapter


    }

    private fun setMovingProduct() {

        val barDataSet = BarDataSet(movingProductData(), "")
        barDataSet.setDrawValues(true)
        val barData = BarData(barDataSet)
        binding.chartMovingProduct.setData(barData)
        binding.chartMovingProduct.invalidate() // refresh
        binding.chartMovingProduct.getAxisRight().setDrawGridLines(false)
        binding.chartMovingProduct.getAxisLeft().setDrawGridLines(false)
        binding.chartMovingProduct.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK

        val rightYAxis: YAxis = binding.chartMovingProduct.getAxisRight()
        rightYAxis.isEnabled = false
        binding.chartMovingProduct.setTouchEnabled(true)

        binding.chartMovingProduct.getXAxis().setValueFormatter(MyAxisMovingProductFormatter())

        val xAxis: XAxis = binding.chartMovingProduct.getXAxis()
        xAxis.labelCount = movingProductGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.labelRotationAngle = 90f
        binding.chartMovingProduct.getDescription().setEnabled(false)

        callNonMovingProduct()
    }

    private fun movingProductData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        for (in_week in movingProductGraph.indices) {
            var check = movingProductGraph[in_week].current_month_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    inner class MyAxisMovingProductFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < movingProductGraph.size) {
                movingProductGraph[index].material_code
            } else {
                null
            }
        }
    }

    //NonMoving Product

    private fun callNonMovingProduct() {
        shoProgressDialog()

        val jObj = JsonObject()
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)

        ApiClient.getClient(this)
            .getTopNonProductMovingSale(jObj)
            .enqueue(object :
                Callback<TopNonMovingProductData> {
                override fun onResponse(
                    call: Call<TopNonMovingProductData>,
                    response: Response<TopNonMovingProductData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            nonmovingProductGraph.clear()

                            for (hour_graph in response) {
                                nonmovingProductGraph.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()

                    setNonMovingProduct()

                }

                override fun onFailure(call: Call<TopNonMovingProductData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun setNonMovingProduct() {

        val barDataSet = BarDataSet(nonmovingProductData(), "")
        barDataSet.setDrawValues(true)
        val barData = BarData(barDataSet)
        binding.chartNonMovingProduct.setData(barData)
        binding.chartNonMovingProduct.invalidate() // refresh
        binding.chartNonMovingProduct.getAxisRight().setDrawGridLines(false)
        binding.chartNonMovingProduct.getAxisLeft().setDrawGridLines(false)
        binding.chartNonMovingProduct.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK

        val rightYAxis: YAxis = binding.chartNonMovingProduct.getAxisRight()
        rightYAxis.isEnabled = false
        binding.chartNonMovingProduct.setTouchEnabled(true)

        binding.chartNonMovingProduct.getXAxis()
            .setValueFormatter(MyAxisNonMovingProductFormatter())

        val xAxis: XAxis = binding.chartNonMovingProduct.getXAxis()
        xAxis.labelCount = nonmovingProductGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.labelRotationAngle = 30f
        binding.chartNonMovingProduct.getDescription().setEnabled(false)
    }

    private fun nonmovingProductData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        sales.clear()
        for (in_week in nonmovingProductGraph.indices) {
            var check = nonmovingProductGraph[in_week].current_month_sale
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    inner class MyAxisNonMovingProductFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < nonmovingProductGraph.size) {
                nonmovingProductGraph[index].material_code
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

    private fun createDialogWithRanges(customTitle: Boolean): MonthYearPickerDialogFragment {
        val minYear = 1990
        val maxYear: Int = currentYear
        val maxMoth = 11
        val minMoth = 0
        val minDay = 1
        val maxDay = 31
        val minDate: Long
        val maxDate: Long
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar[minYear, minMoth] = minDay
        minDate = calendar.timeInMillis
        calendar.clear()
        calendar[maxYear, maxMoth] = maxDay
        maxDate = calendar.timeInMillis
        return MonthYearPickerDialogFragment
            .getInstance(
                monthSelected,
                yearSelected,
                minDate,
                maxDate,
                if (customTitle) getString(com.elitesoft.salessystem.R.string.custom_title).uppercase(
                    Locale.getDefault()
                ) else null,
                MonthFormat.SHORT
            )
    }

    private fun displayMonthYearPickerDialogFragment(
        withRanges: Boolean,
        customTitle: Boolean
    ) {
        val dialogFragment =
            if (withRanges) createDialogWithRanges(customTitle) else createDialog(customTitle)
        dialogFragment!!.setOnDateSetListener { year, monthOfYear ->
            monthSelected = monthOfYear
            yearSelected = year
            updateViews()
        }
        dialogFragment!!.show(supportFragmentManager, null)
    }

    var monthSend: Int = 0
    private fun updateViews() {
        val month: String = DateFormatSymbols().getMonths().get(monthSelected)
        binding.spMonthYear.text = String.format("%s - %s", month, yearSelected)
        monthSend = monthSelected + 1
        binding.layDate.visibility = View.GONE
        callSalesRegion(monthSend, yearSelected)

    }

    private fun createDialog(customTitle: Boolean): MonthYearPickerDialogFragment? {
        return MonthYearPickerDialogFragment
            .getInstance(
                monthSelected,
                yearSelected,
                if (customTitle) getString(R.string.custom_title).uppercase(Locale.getDefault()) else null,
                if (shortMonthsCheckBox!!.isChecked) MonthFormat.SHORT else MonthFormat.LONG
            )
    }

    private fun createDialogWithoutDateField() {

        val alertDialog: AlertDialog?
        val builder = AlertDialog.Builder(this, R.style.AlertDialogStyle)
        val inflater = this.layoutInflater

        val cal = Calendar.getInstance()

        val dialog = inflater.inflate(R.layout.month_year_picker_dialog, null)
        val yearPicker = dialog.findViewById(R.id.picker_year) as NumberPicker


        val year = cal.get(Calendar.YEAR)
        yearPicker.minValue = 1900
        yearPicker.maxValue = currentYear
        yearPicker.value = year

        builder.setView(dialog)
            .setPositiveButton(Html.fromHtml("<font color='#FF4081'>Ok</font>")) { dialogInterface, which ->
                //Toast.makeText(applicationContext,"clicked yes",Toast.LENGTH_LONG).show()

                val value = yearPicker.value
                binding.spMonthYear.text = String.format(value.toString())
                dialogInterface.cancel()
                yearSelected = value
                binding.layDate.visibility = View.GONE
                callSalesRegion(0, yearSelected)

            }

        builder.setNegativeButton(Html.fromHtml("<font color='#FF4081'>Cancel</font>")) { dialogInterface, which ->
            dialogInterface.cancel()
        }

        alertDialog = builder.create()
        // Set other dialog properties
        alertDialog.setCancelable(true)
        alertDialog.show()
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
                    if (optionSelect_year == 1) {
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callSalesRegion(monthSend, currentYear)
                    } else {
                        updateViews()
                    }


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    if (optionSelect_year == 1) {
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callSalesRegion(monthSend, currentYear)
                    } else {
                        updateViews()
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
                    if (optionSelect_year == 1) {
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callSalesRegion(monthSend, currentYear)
                    } else {
                        updateViews()
                    }


                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    if (optionSelect_year == 1) {
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callSalesRegion(monthSend, currentYear)
                    } else {
                        updateViews()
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
}