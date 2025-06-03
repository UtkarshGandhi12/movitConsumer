package com.elitesoft.salessystem.activity.managmentDashboard

import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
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
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.DownloadingActivity
import com.elitesoft.salessystem.adapter.AdminInActiveCustomerAdapter
import com.elitesoft.salessystem.adapter.AdminNewActiveCustomerAdapter
import com.elitesoft.salessystem.adapter.TopCustomerAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityCustomerDashboardBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.ActiveCustomerGrowthData
import com.elitesoft.salessystem.model.CustomerDashboardData
import com.elitesoft.salessystem.model.CustomerGrowthData
import com.elitesoft.salessystem.model.CustomerSegmentData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.TopCustomerData
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.dewinjm.monthyearpicker.MonthFormat
import com.github.dewinjm.monthyearpicker.MonthYearPickerDialogFragment
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.MPPointF
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.lang.reflect.Type
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.Random


open class CustomerDashboardActivity : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: ActivityCustomerDashboardBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()

    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var customerGrowthGraph: ArrayList<CustomerGrowthData.Data> = ArrayList()
    var arrTopCustomerData: ArrayList<TopCustomerData.Data> = ArrayList()
    var customerSegmentGraph: ArrayList<CustomerSegmentData.Data> = ArrayList()

    var customerActive: ArrayList<ActiveCustomerGrowthData.Data> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0
    var mAdapter: TopCustomerAdapter? = null
    var mInactiveCustomer: AdminInActiveCustomerAdapter? = null
    var mNewCustomer:AdminNewActiveCustomerAdapter?=null
    var optionSelect_year: Int = 1
    var region_id = ""
    var count: Int = 0

    private var mDialog: Dialog? = null

    private var currentYear = 0
    private var yearSelected = 0
    private var monthSelected = 0
    private val shortMonthsCheckBox: CheckBox? = null

    lateinit var strObj: String
    lateinit var mList: ArrayList<String>
    var list: JsonArray = JsonArray()
    var arrNavigationWarehouse: java.util.ArrayList<Warehouse> = java.util.ArrayList()


    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Customer Dashboard")
        // setNavigationView()
        showFilterButton()

        baseBinding.btnFilter.setOnClickListener {
            if (count == 0) {
                count = 1
                binding.layDate.visibility = View.VISIBLE
            } else {
                count = 0
                binding.layDate.visibility = View.GONE
            }
        }
        mPreferenceManager = SharedPreferenceManager(this@CustomerDashboardActivity)

        db = DatabaseHandler(this@CustomerDashboardActivity)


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
                    this@CustomerDashboardActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // getRoutes(region_id)
                // getAdminRouteList()
                getWarehouseList()
            }
        }


        binding.layActiveCustomer.setOnClickListener {
            callActiveCustomerGrowth()
        }

        binding.layInActive.setOnClickListener {
            callInActiveCustomerGrowth()
        }

        binding.layNewCustomer.setOnClickListener {
            callNewCustomerGrowth()
        }


        binding.spMonthYear.setOnClickListener {
            /*  displayMonthYearPickerDialogFragment(
                  true,true
              )*/
            count = 0
            if (optionSelect_year == 1) {
                createDialogWithoutDateField()
            } else {
                displayMonthYearPickerDialogFragment(
                    true, true
                )
            }

        }
        val calendar = Calendar.getInstance()
        currentYear = calendar[Calendar.YEAR]
        yearSelected = currentYear
        monthSelected = calendar[Calendar.MONTH]


        binding.btnSync.setOnClickListener {
            db!!.clearGraph()
            val intent = Intent(this, DownloadingActivity::class.java)
            startActivity(intent)
        }
        /* updateViews()*/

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
                // callCustomerDashboard(monthSend, yearSelected)
                callCustomerGrowth()

            } else {
                count = 0
                binding.layDate.visibility = View.GONE
                binding.lblCurrentMonth.text = "Current\nMonth Sales"
                binding.lblPreviousMonth.text = "Previous\nMonth Sales"
                optionSelect_year = 2
                //callCustomerGrowth()
                updateViews()
            }
        }

        if (optionSelect_year == 1) {
            binding.spMonthYear.text = String.format(currentYear.toString())
            callCustomerDashboard(monthSend, yearSelected)
        } else {
            updateViews()
        }


    }

    override fun onValueSelected(e: Entry?, h: Highlight?) {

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

    private fun callCustomerDashboard(monthSend: Int, yearSelected: Int) {
        // shoProgressDialog()
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)

        System.out.println("Customer Figure-->" + jObj.toString())

        ApiClient.getClient(this)
            .getCustomerDashboard(jObj)
            .enqueue(object :
                Callback<CustomerDashboardData> {
                override fun onResponse(
                    call: Call<CustomerDashboardData>,
                    response: Response<CustomerDashboardData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data
                            binding.txtActiveCustomer.text = response.get(0).active_customer
                            binding.txtInactiveCustomer.text = response.get(0).inactive_customer
                            binding.txtTotalCustomer.text = response.get(0).total_customer
                            binding.txtNewCustomer.text = response.get(0).new_customer
                            binding.txtRetentionNo.text = response.get(0).retention_no
                            binding.txtRetentionRate.text = response.get(0).retention_rate
                        }
                    }
                    // dismisDialog()
                    callTopCustomerData()
                }

                override fun onFailure(call: Call<CustomerDashboardData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    callTopCustomerData()


                }
            })
    }

    private fun callTopCustomerData() {
        // shoProgressDialog()

        val jObj = JsonObject()
        /* jObj.addProperty("month", monthSend.toString())
         jObj.addProperty("year", yearSelected)*/
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("cust--> " + jObj.toString())

        ApiClient.getClient(this)
            .getTopCustomerDashboard(jObj)
            .enqueue(object :
                Callback<TopCustomerData> {
                override fun onResponse(
                    call: Call<TopCustomerData>,
                    response: Response<TopCustomerData>
                ) {

                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            //var response = response.body()!!.data
                            arrTopCustomerData.clear()
                            arrTopCustomerData =
                                (response.body()!!.data as ArrayList<TopCustomerData.Data>)

                            setUpRecycler()
                        }

                    }
                    dismisDialog()
                }

                override fun onFailure(call: Call<TopCustomerData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()


                }
            })
    }

    private fun setUpRecycler() {
        count = 0
        binding!!.rvTopCustomer.layoutManager =
            LinearLayoutManager(this@CustomerDashboardActivity, LinearLayoutManager.VERTICAL, false)
        mAdapter = TopCustomerAdapter(this@CustomerDashboardActivity, arrTopCustomerData)
        binding!!.rvTopCustomer.adapter = mAdapter

        callCustomerSegment()


    }

    //Customer Growth
    private fun callCustomerGrowth() {
        shoProgressDialog()
        count = 0
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("Growth-->" + jObj.toString())

        //var mURL = MyApplication.CUSTOMER_GROWTH
        ApiClient.getClient(this)
            .getCustomerGrowth(jObj)
            .enqueue(object :
                Callback<CustomerGrowthData> {
                override fun onResponse(
                    call: Call<CustomerGrowthData>,
                    response: Response<CustomerGrowthData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            customerGrowthGraph.clear()

                            for (hour_graph in response) {
                                customerGrowthGraph.add(hour_graph)
                            }
                        }


                    }
                    //dismisDialog()

                    setCustomerGrowth()

                }

                override fun onFailure(call: Call<CustomerGrowthData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun setCustomerGrowth() {

        val barDataSet = BarDataSet(movingCustGrowthData(), "")
        barDataSet.setDrawValues(true)
        val barData = BarData(barDataSet)
        binding.chartCustGrowth.setData(barData)
        binding.chartCustGrowth.invalidate() // refresh
        binding.chartCustGrowth.getAxisRight().setDrawGridLines(false)
        binding.chartCustGrowth.getAxisLeft().setDrawGridLines(false)
        binding.chartCustGrowth.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK

        val rightYAxis: YAxis = binding.chartCustGrowth.getAxisRight()
        rightYAxis.isEnabled = false
        binding.chartCustGrowth.setTouchEnabled(true)
        // binding.chartCustGrowth.legend.isEnabled = false

        binding.chartCustGrowth.getXAxis().setValueFormatter(MyAxisCustGrowthFormatter())

        val xAxis: XAxis = binding.chartCustGrowth.getXAxis()
        xAxis.labelCount = 11
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        //xAxis.labelRotationAngle = 90f
        binding.chartCustGrowth.getDescription().setEnabled(false)
        binding.chartCustGrowth.legend.isEnabled = false

        // updateViews()
        /*if (optionSelect_year == 1) {
          //  binding.spMonthYear.text = String.format(currentYear.toString())
            callCustomerDashboard(monthSend, yearSelected)
        } else {
            updateViews()
        }*/
        callCustomerDashboard(monthSend, yearSelected)
    }

    private fun movingCustGrowthData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        for (in_week in customerGrowthGraph.indices) {
            var check = customerGrowthGraph[in_week].customer_count.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    inner class MyAxisCustGrowthFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < customerGrowthGraph.size) {
                customerGrowthGraph[index].month_name
            } else {
                null
            }
        }
    }

    //Customer Segment
    private fun callCustomerSegment() {
        shoProgressDialog()
        count = 0
        val jObj = JsonObject()
        /* jObj.addProperty("month", monthSend)
         jObj.addProperty("year", yearSelected)*/
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("segment-->" + jObj.toString())

        ApiClient.getClient(this)
            .getCustomerSegmentData(jObj)
            .enqueue(object :
                Callback<CustomerSegmentData> {
                override fun onResponse(
                    call: Call<CustomerSegmentData>,
                    response: Response<CustomerSegmentData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("Monthly", "onResponse: ${response.body()}")
                        //  var response = response.body()!!.data
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            customerSegmentGraph.clear()

                            for (hour_graph in response) {
                                customerSegmentGraph.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()
                    setChartData()
                    /* if (optionSelect_year == 1) {
                         binding.chartCustSegmentBar.visibility = View.VISIBLE
                         binding.chartCustSegment.visibility = View.GONE
                         setCustomerSegmnet()
                     } else {
                         binding.chartCustSegmentBar.visibility = View.GONE
                         binding.chartCustSegment.visibility = View.VISIBLE
                         setChartData()
                     }*/

                }

                override fun onFailure(call: Call<CustomerSegmentData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    //BarChart Customer Segment
    private fun setCustomerSegmnet() {

        val barDataSet = BarDataSet(movingCustSegmentData(), "")
        barDataSet.setDrawValues(true)
        barDataSet.setColors(R.color.colorLightGreen)
        val barData = BarData(barDataSet)

        binding.chartCustSegmentBar.setData(barData)

        binding.chartCustSegmentBar.getAxisRight().setDrawGridLines(false)
        binding.chartCustSegmentBar.getAxisLeft().setDrawGridLines(false)
        binding.chartCustSegmentBar.getXAxis().setDrawGridLines(false)
        // scaling can now only be done on x- and y-axis separately
        binding.chartCustSegmentBar.setDragEnabled(false);
        binding.chartCustSegmentBar.setScaleEnabled(false);
        binding.chartCustSegmentBar.setPinchZoom(false)
        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK


        val rightYAxis: YAxis = binding.chartCustSegmentBar.getAxisRight()
        rightYAxis.isEnabled = false
        binding.chartCustSegmentBar.setTouchEnabled(true)

        binding.chartCustSegmentBar.getXAxis().setValueFormatter(MyAxisCustSegmentFormatter())

        val xAxis: XAxis = binding.chartCustSegmentBar.getXAxis()
        xAxis.labelCount = customerSegmentGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.labelRotationAngle = 90f
        binding.chartCustSegmentBar.getDescription().setEnabled(false)

        binding.chartCustSegmentBar.invalidate() // refresh


    }

    private fun movingCustSegmentData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        for (in_week in customerSegmentGraph.indices) {
            var check = customerSegmentGraph[in_week].total_customer
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales
    }

    inner class MyAxisCustSegmentFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < customerSegmentGraph.size) {
                customerSegmentGraph[index].customer_category_name
            } else {
                null
            }
        }
    }


    //Piechart Customer Segment
    fun setChartData() {
        binding.chartCustSegment.setUsePercentValues(true);
        binding.chartCustSegment.getDescription().setEnabled(false);
        binding.chartCustSegment.setExtraOffsets(15f, 5f, 5f, 5f);

        binding.chartCustSegment.setDragDecelerationFrictionCoef(0.95f);

        //binding.chartCustSegment.setCenterTextTypeface(tfLight);
        //binding.chartCustSegment.setCenterText(generateCenterSpannableText());

        binding.chartCustSegment.setDrawHoleEnabled(true);
        binding.chartCustSegment.setHoleColor(Color.WHITE);

        binding.chartCustSegment.setTransparentCircleColor(Color.WHITE);
        binding.chartCustSegment.setTransparentCircleAlpha(110);

        binding.chartCustSegment.setHoleRadius(58f);
        binding.chartCustSegment.setTransparentCircleRadius(61f);

        binding.chartCustSegment.setDrawCenterText(false);

        binding.chartCustSegment.setRotationAngle(0F);
        // enable rotation of the chartCustSegment by touch
        binding.chartCustSegment.setRotationEnabled(false)
        binding.chartCustSegment.setHighlightPerTapEnabled(false)

        // chartCustSegment.setUnit(" €");
        // chartCustSegment.setDrawUnitsInChart(true);

        // add a selection listener
        binding.chartCustSegment.setOnChartValueSelectedListener(this)

        binding.chartCustSegment.animateY(1400, Easing.EaseInOutQuad)
        // chartCustSegment.spin(2000, 0, 360);

        // chartCustSegment.spin(2000, 0, 360);
        val l: Legend = binding.chartCustSegment.getLegend()
        l.verticalAlignment = Legend.LegendVerticalAlignment.TOP
        l.horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
        l.orientation = Legend.LegendOrientation.VERTICAL
        l.setDrawInside(false)
        l.xEntrySpace = 7f
        l.yEntrySpace = 0f
        l.yOffset = 0f

        // entry label styling
        binding.chartCustSegment.setEntryLabelColor(Color.WHITE)
        // binding.chartCustSegment.setEntryLabelTypeface(tfRegular)
        binding.chartCustSegment.setDrawEntryLabels(false)
        binding.chartCustSegment.setEntryLabelTextSize(0f)

        setData(customerSegmentGraph.size, 100F)
    }

    private fun setData(count: Int, range: Float) {
        val entries: ArrayList<PieEntry> = ArrayList()
        val colors: ArrayList<Int> = ArrayList()

        for (cust in customerSegmentGraph) {
            // Add entries with proper labels
            entries.add(
                PieEntry(
                    cust.total_customer.toFloat(),
                    "${cust.customer_category_name} (${cust.total_customer})"
                )
            )

            // Generate random distinct colors
            val rnd = Random()
            val color = Color.argb(255, rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256))
            colors.add(color)
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.setDrawIcons(false)
        dataSet.sliceSpace = 3f // Space between slices
        dataSet.selectionShift = 5f // Increase shift when selected
        dataSet.colors = colors // Set random colors

        // Create PieData
        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter(binding.chartCustSegment)) // Display percentages
        data.setValueTextSize(12f) // Set text size
        data.setValueTextColor(Color.TRANSPARENT) // Set text color for values

        // Configure the PieChart
        binding.chartCustSegment.data = data
        binding.chartCustSegment.setUsePercentValues(false) // Show percentages
        binding.chartCustSegment.description.isEnabled = false // Disable description
        binding.chartCustSegment.isDrawHoleEnabled = true // Enable center hole
        binding.chartCustSegment.setHoleColor(Color.TRANSPARENT) // Center hole color
        binding.chartCustSegment.setTransparentCircleRadius(55f) // Transparent circle radius
        binding.chartCustSegment.setEntryLabelTextSize(12f) // Label text size
        binding.chartCustSegment.setEntryLabelColor(Color.BLACK) // Label text color

        // Animate the chart
        binding.chartCustSegment.animateY(1000)

        // Refresh the chart
        binding.chartCustSegment.invalidate()
    }

    private fun setData1(count: Int, range: Float) {
        val entries: ArrayList<PieEntry> = ArrayList()
        val colors: ArrayList<Int> = ArrayList()
        for (cust in customerSegmentGraph) {
            //    entries.add(PieEntry(cust.total_customer.toFloat(), cust.customer_category_name))
            entries.add(
                PieEntry(
                    cust.total_customer.toFloat(),
                    cust.customer_category_name + " (" + cust.total_customer + ")"
                )
            )

            //Color
            val rnd = Random()
            val color = Color.argb(255, rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256))
            colors.add(color)
        }
        val dataSet = PieDataSet(entries, "")
        dataSet.setDrawIcons(true)
        dataSet.sliceSpace = 2f
        dataSet.iconsOffset = MPPointF(0F, 40F)
        dataSet.selectionShift = 5f

        // add a lot of colors
        // colors.add(Color.parseColor("#FF0F0F"))
        dataSet.colors = colors
        //dataSet.setSelectionShift(0f);
        val data = PieData(dataSet)
        // data.setValueFormatter(PercentFormatter())
        data.setValueFormatter(PercentFormatter(binding.chartCustSegment)) // Display percentages
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.WHITE)
        // data.setValueTypeface(tfLight)
        binding.chartCustSegment.setData(data)
        binding.chartCustSegment.data.setDrawValues(false)


        // undo all highlights
        binding.chartCustSegment.highlightValues(null)
        binding.chartCustSegment.invalidate()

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

    var monthSend = 0
    private fun updateViews() {
        val month: String = DateFormatSymbols().getMonths().get(monthSelected)
        binding.spMonthYear.text = String.format("%s - %s", month, yearSelected)
        //textView!!.text = String.format("%s / %s", month, yearSelected)
        val sdf = SimpleDateFormat("MM", Locale.ENGLISH)
        // val formattedDate = sdf.format(sdf.parse(monthSelected))
        monthSend = monthSelected + 1
        binding.layDate.visibility = View.GONE
        callCustomerGrowth()
        // callCustomerDashboard(monthSend, yearSelected)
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
                // callCustomerDashboard(0, yearSelected)
                binding.layDate.visibility = View.GONE
                callCustomerGrowth()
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
                    callCustomerGrowth()
                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    callCustomerGrowth()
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
                    callCustomerGrowth()

                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    callCustomerGrowth()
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


    //Active Customer
    private fun callActiveCustomerGrowth() {
        shoProgressDialog()
        count = 0
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("Active Cust-->" + jObj.toString())

        //var mURL = MyApplication.CUSTOMER_GROWTH
        ApiClient.getClient(this)
            .getActiveCustomerGrowth(jObj)
            .enqueue(object :
                Callback<ActiveCustomerGrowthData> {
                override fun onResponse(
                    call: Call<ActiveCustomerGrowthData>,
                    response: Response<ActiveCustomerGrowthData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            customerActive.clear()

                            for (hour_graph in response) {
                                customerActive.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()
                    alert("Active Customer")

                }

                override fun onFailure(call: Call<ActiveCustomerGrowthData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    alert("Active Customer")

                }
            })
    }

    //InActive Customer
    private fun callInActiveCustomerGrowth() {
        shoProgressDialog()
        count = 0
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("InActive-->" + jObj.toString())

        //var mURL = MyApplication.CUSTOMER_GROWTH
        ApiClient.getClient(this)
            .getInActiveCustomerGrowth(jObj)
            .enqueue(object :
                Callback<ActiveCustomerGrowthData> {
                override fun onResponse(
                    call: Call<ActiveCustomerGrowthData>,
                    response: Response<ActiveCustomerGrowthData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            customerActive.clear()

                            for (hour_graph in response) {
                                customerActive.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()
                    alert("Inactive Customer")

                }

                override fun onFailure(call: Call<ActiveCustomerGrowthData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    alert("Inactive Customer")

                }
            })
    }


    //New Customer
    private fun callNewCustomerGrowth() {
        shoProgressDialog()
        count = 0
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("new cUST-->" + jObj.toString())

        //var mURL = MyApplication.CUSTOMER_GROWTH
        ApiClient.getClient(this)
            .getNewCustomerGrowth(jObj)
            .enqueue(object :
                Callback<ActiveCustomerGrowthData> {
                override fun onResponse(
                    call: Call<ActiveCustomerGrowthData>,
                    response: Response<ActiveCustomerGrowthData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            customerActive.clear()

                            for (hour_graph in response) {
                                customerActive.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()
                    alert("New Customer")

                }

                override fun onFailure(call: Call<ActiveCustomerGrowthData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    alert("New Customer")

                }
            })
    }

    fun alert(s: String) {
        val alertDialogBuilder = AlertDialog.Builder(this)
        alertDialogBuilder.setTitle("Alert")
            .setMessage("What action you want to perform?")
            .setCancelable(false)
            .setPositiveButton("View") { dialog, which ->
                dialog.dismiss()
                if(s=="New Customer"){
                    showNewCustomDialog(this,s)
                }else {
                    showCustomDialog(this, s)
                }

            }
            .setNegativeButton("Download") { dialog, which ->
                dialog.dismiss()

                if(s=="New Customer"){
                    generateNewCustomerPDF(this,customerActive,s)
                }else {
                    generateCustomerPDF(this,customerActive,s)
                }

            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun showNewCustomDialog(context: Context,title:String) {
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(R.layout.activity_new_route_customer, null)

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.show()

        // Access views if needed
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.rvMoving)
        val submitBtn = dialogView.findViewById<Button>(R.id.btn_confirm)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitleHead)
        val etSearch = dialogView.findViewById<EditText>(R.id.etSearch)

        tvTitle.text=title


        etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
                mInactiveCustomer!!.filter!!.filter(s)
            }
        })

        submitBtn.setOnClickListener {
            //Toast.makeText(context, "Submit Clicked", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        // Set adapter and data to RecyclerView if needed

        recyclerView.layoutManager =
            LinearLayoutManager(this@CustomerDashboardActivity, LinearLayoutManager.VERTICAL, false)
        mNewCustomer =
            AdminNewActiveCustomerAdapter(this@CustomerDashboardActivity, customerActive)
        recyclerView.adapter = mNewCustomer
        mNewCustomer!!.notifyDataSetChanged()
    }

    fun showCustomDialog(context: Context,title:String) {
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(R.layout.activity_inactive_route_customer, null)

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.show()

        // Access views if needed
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.rvMoving)
        val submitBtn = dialogView.findViewById<Button>(R.id.btn_confirm)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitleHead)
        val etSearch = dialogView.findViewById<EditText>(R.id.etSearch)

        tvTitle.text=title


        etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int
            ) {
                mInactiveCustomer!!.filter!!.filter(s)
            }
        })

        submitBtn.setOnClickListener {
            //Toast.makeText(context, "Submit Clicked", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        // Set adapter and data to RecyclerView if needed

        recyclerView.layoutManager =
            LinearLayoutManager(this@CustomerDashboardActivity, LinearLayoutManager.VERTICAL, false)
        mInactiveCustomer =
            AdminInActiveCustomerAdapter(this@CustomerDashboardActivity, customerActive)
        recyclerView.adapter = mInactiveCustomer
        mInactiveCustomer!!.notifyDataSetChanged()
    }

    //PDF

    /*  fun generateCustomerPDF(context: Context,title:String){
          val pdfDetails = CustomerPdfDetails(
              title,
              customerActive
          )

          val pdfConverter = CustomerPDFConverter()
          pdfConverter.createPdf(this, pdfDetails, this@CustomerDashboardActivity,binding.rvList)
      }*/
    fun generateCustomerPDF(
        context: Context,
        customerList: ArrayList<ActiveCustomerGrowthData.Data>,
        fileName: String
    ) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val rowHeight = 25
        val colWidths = listOf(100, 200, 120, 150)
        val totalTableWidth = colWidths.sum()
        val startX = (pageWidth - totalTableWidth) / 2 // Centered horizontally
        var y = 50

        val headers = listOf("Code", "Name", "Contact", "Route")

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 16f
            color = Color.WHITE
        }

        val titleTextPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            textSize = 18f
            color = Color.BLACK
            textAlign = Paint.Align.CENTER
        }

        val linePaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        val headerBgPaint = Paint().apply {
            color = Color.rgb(33, 150, 243) // Blue
            style = Paint.Style.FILL
        }

        fun startNewPage(): Pair<PdfDocument.Page, Canvas> {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.pages.size + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            return Pair(page, page.canvas)
        }

        var (page, canvas) = startNewPage()

        // Draw title
        canvas.drawText(fileName, (pageWidth / 2).toFloat(), y.toFloat(), titleTextPaint)
        y += 40 // Space after title

        // Draw header row
        var x = startX
        for ((index, header) in headers.withIndex()) {
            val cellRight = x + colWidths[index]

            // Background
            canvas.drawRect(
                x.toFloat(),
                (y - 20).toFloat(),
                cellRight.toFloat(),
                (y + 10).toFloat(),
                headerBgPaint
            )

            // Text
            canvas.drawText(header, x.toFloat() + 5, y.toFloat(), titlePaint)

            // Border
            canvas.drawRect(
                x.toFloat(),
                (y - 20).toFloat(),
                cellRight.toFloat(),
                (y + 10).toFloat(),
                linePaint
            )

            x = cellRight
        }

        y += rowHeight

        // Draw data rows
        for (customer in customerList) {
            if (y + rowHeight > pageHeight - 40) {
                pdfDocument.finishPage(page)
                val result = startNewPage()
                page = result.first
                canvas = result.second
                y = 50

                // Draw title again on new page
                canvas.drawText(fileName, (pageWidth / 2).toFloat(), y.toFloat(), titleTextPaint)
                y += 40

                // Draw header row again
                x = startX
                for ((index, header) in headers.withIndex()) {
                    val cellRight = x + colWidths[index]

                    canvas.drawRect(
                        x.toFloat(),
                        (y - 20).toFloat(),
                        cellRight.toFloat(),
                        (y + 10).toFloat(),
                        headerBgPaint
                    )

                    canvas.drawText(header, x.toFloat() + 5, y.toFloat(), titlePaint)

                    canvas.drawRect(
                        x.toFloat(),
                        (y - 20).toFloat(),
                        cellRight.toFloat(),
                        (y + 10).toFloat(),
                        linePaint
                    )

                    x = cellRight
                }

                y += rowHeight
            }

            x = startX
            val values = listOf(
                customer.customer_code,
                customer.customer_name,
                customer.contact_no,
                customer.route_name
            )

            for ((index, value) in values.withIndex()) {
                val cellRight = x + colWidths[index]

                // Text
                canvas.drawText(value, x.toFloat() + 5, y.toFloat(), textPaint)

                // Border
                canvas.drawRect(
                    x.toFloat(),
                    (y - 15).toFloat(),
                    cellRight.toFloat(),
                    (y + 10).toFloat(),
                    linePaint
                )

                x = cellRight
            }

            y += rowHeight
        }

        pdfDocument.finishPage(page)

        // Save and render
        val file = File(context.getExternalFilesDir(null), "$fileName.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        renderPdf(context, file)
    }

    fun generateNewCustomerPDF(
        context: Context,
        customerList: ArrayList<ActiveCustomerGrowthData.Data>,
        fileName: String
    ) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val rowHeight = 25
        val marginLeft = 30
        val marginRight = 30
        val availableWidth = pageWidth - marginLeft - marginRight

        // Equal column widths for 5 columns
        val numberOfColumns = 5
        val colWidth = availableWidth / numberOfColumns
        val colWidths = List(numberOfColumns) { colWidth }
        val startX = marginLeft
        var y = 50

        val headers = listOf("Code", "Name", "Contact", "Route", "Creation Date")

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
        }

        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            textSize = 18f
            color = Color.BLACK
            textAlign = Paint.Align.CENTER
        }

        val headerTextPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 14f
            color = Color.WHITE
        }

        val linePaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        val headerBgPaint = Paint().apply {
            color = Color.rgb(33, 150, 243) // Blue
            style = Paint.Style.FILL
        }

        fun startNewPage(): Pair<PdfDocument.Page, Canvas> {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdfDocument.pages.size + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            return Pair(page, page.canvas)
        }

        var (page, canvas) = startNewPage()

        // Draw title
        canvas.drawText(fileName, (pageWidth / 2).toFloat(), y.toFloat(), titlePaint)
        y += 40

        fun drawHeaderRow() {
            var x = startX
            for ((index, header) in headers.withIndex()) {
                val cellRight = x + colWidths[index]

                // Background
                canvas.drawRect(
                    x.toFloat(),
                    (y - 20).toFloat(),
                    cellRight.toFloat(),
                    (y + 10).toFloat(),
                    headerBgPaint
                )

                // Text
                canvas.drawText(header, x.toFloat() + 5, y.toFloat(), headerTextPaint)

                // Border
                canvas.drawRect(
                    x.toFloat(),
                    (y - 20).toFloat(),
                    cellRight.toFloat(),
                    (y + 10).toFloat(),
                    linePaint
                )

                x = cellRight
            }
            y += rowHeight
        }

        drawHeaderRow()

        for (customer in customerList) {
            if (y + rowHeight > pageHeight - 40) {
                pdfDocument.finishPage(page)
                val result = startNewPage()
                page = result.first
                canvas = result.second
                y = 50

                // Title on new page
                canvas.drawText(fileName, (pageWidth / 2).toFloat(), y.toFloat(), titlePaint)
                y += 40

                drawHeaderRow()
            }

            var x = startX
            val values = listOf(
                customer.customer_code,
                customer.customer_name,
                customer.contact_no,
                customer.route_name,
                customer.first_invoice_date
            )

            for ((index, value) in values.withIndex()) {
                val cellRight = x + colWidths[index]

                // Text
                canvas.drawText(value, x.toFloat() + 5, y.toFloat(), textPaint)

                // Border
                canvas.drawRect(
                    x.toFloat(),
                    (y - 15).toFloat(),
                    cellRight.toFloat(),
                    (y + 10).toFloat(),
                    linePaint
                )

                x = cellRight
            }

            y += rowHeight
        }

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(null), "$fileName.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        renderPdf(context, file)
    }






    fun generateCustomerPDF1(context: Context, customerList: ArrayList<ActiveCustomerGrowthData.Data>) {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = 16f
        titlePaint.color = Color.BLACK

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = 50

        // Draw table headers
        val headers = listOf("Code", "Name", "Contact", "Route")
        val colWidths = listOf(100, 200, 120, 150)
        var x = 30

        for ((index, header) in headers.withIndex()) {
            canvas.drawText(header, x.toFloat(), y.toFloat(), titlePaint)
            x += colWidths[index]
        }

        y += 30
        paint.textSize = 12f

        // Draw customer rows
        for (customer in customerList) {
            x = 30
            canvas.drawText(customer.customer_code, x.toFloat(), y.toFloat(), paint)
            x += colWidths[0]
            canvas.drawText(customer.customer_name, x.toFloat(), y.toFloat(), paint)
            x += colWidths[1]
            canvas.drawText(customer.contact_no, x.toFloat(), y.toFloat(), paint)
            x += colWidths[2]
            canvas.drawText(customer.route_name, x.toFloat(), y.toFloat(), paint)
            y += 25

            // Add new page if height exceeds
            if (y > 800) {
                pdfDocument.finishPage(page)
                val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, pdfDocument.pages.size + 1).create()
                val newPage = pdfDocument.startPage(newPageInfo)
                canvas.drawText("Continued...", 30f, 30f, titlePaint)
                y = 50
            }

        }

        pdfDocument.finishPage(page)

        /* // Save PDF to Downloads
         val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Customer_List.pdf")
         try {
             pdfDocument.writeTo(FileOutputStream(file))
             Toast.makeText(context, "PDF saved to Downloads", Toast.LENGTH_SHORT).show()
         } catch (e: Exception) {
             e.printStackTrace()
             Toast.makeText(context, "Failed to save PDF", Toast.LENGTH_SHORT).show()
         } finally {
             pdfDocument.close()
         }

         // Share it
         val uri = FileProvider.getUriForFile(
             context,
             context.packageName + ".provider", // <-- match your manifest!
             file
         )

         val shareIntent = Intent(Intent.ACTION_SEND).apply {
             type = "application/pdf"
             putExtra(Intent.EXTRA_STREAM, uri)
             addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
         }

         context.startActivity(Intent.createChooser(shareIntent, "Share Customer PDF"))*/
        val file = File(getExternalFilesDir(null), "Customer_List" + ".pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        // Toast.makeText(this, "PDF saved at ${file.absolutePath}", Toast.LENGTH_LONG).show()
        renderPdf(this, file)
    }

    private fun renderPdf(context: Context, filePath: File) {
        val uri = FileProvider.getUriForFile(
            context, context.applicationContext.packageName + ".provider", filePath
        )
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
        shareIntent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        shareIntent.type = "application/pdf"
        try {
            //context.startActivity(intent)
            context.startActivity(Intent.createChooser(shareIntent, "Invoice"))
        } catch (e: ActivityNotFoundException) {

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