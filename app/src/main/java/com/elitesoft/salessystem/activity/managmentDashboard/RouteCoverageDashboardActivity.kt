package com.elitesoft.salessystem.activity.managmentDashboard

import android.annotation.SuppressLint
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
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityRoutecoverageDashboardBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminBrandwiseGraphData
import com.elitesoft.salessystem.model.AdminMaterialwiseGraphData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.ProductPlanWeeklyData
import com.elitesoft.salessystem.model.ProductivityData
import com.elitesoft.salessystem.model.ProductivityMonthlyData
import com.elitesoft.salessystem.model.ProductivityWeeklyData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.dewinjm.monthyearpicker.MonthFormat
import com.github.dewinjm.monthyearpicker.MonthYearPickerDialogFragment
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.MPPointF
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.text.DateFormatSymbols
import java.util.*


open class RouteCoverageDashboardActivity : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: ActivityRoutecoverageDashboardBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var region_id = ""

    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var regionNameGraph: ArrayList<ProductivityData.Data> = ArrayList()

    var arrNavigationWarehouse: java.util.ArrayList<Warehouse> = java.util.ArrayList()


    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var optionSelect_year: Int = 1
    var count: Int = 0

    private var mDialog: Dialog? = null

    private var currentYear = 0
    private var yearSelected = 0
    private var monthSelected = 0
    private val shortMonthsCheckBox: CheckBox? = null
    var str_choosen: String = ""
    var brandwiseName: ArrayList<AdminMaterialwiseGraphData.Data> = ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoutecoverageDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Route Coverage")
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

        mPreferenceManager = SharedPreferenceManager(this@RouteCoverageDashboardActivity)

        db = DatabaseHandler(this@RouteCoverageDashboardActivity)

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
                    this@RouteCoverageDashboardActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // getRoutes(region_id)
                // getAdminRouteList()
                getWarehouseList()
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
        val calendar = Calendar.getInstance()
        currentYear = calendar[Calendar.YEAR]
        yearSelected = currentYear
        monthSelected = calendar[Calendar.MONTH]

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            var text = ""
            if (R.id.rgYes == checkedId) {
                text = "Yes"
                str_choosen = "Yearly"
            } else if (R.id.rgNo == checkedId) {
                text = "No"
                str_choosen = "Monthly"
            } else if (R.id.rgWeekly == checkedId) {
                text = "Weekly"
                str_choosen = "Weekly"
            } else {
                text = "Daily"
                str_choosen = "daily"
            }

            if (text == "Yes") {
                count = 0
                binding.chartProductivity.visibility = View.VISIBLE
                binding.chartMonthlyProductivity.visibility = View.GONE
                binding.layMonthlProduct.visibility = View.GONE
                binding.layMonthlProduct1.visibility = View.GONE
                binding.titleMonth.visibility = View.VISIBLE
                binding.layMonthYear.visibility = View.VISIBLE
                binding.layPlan.visibility = View.GONE
                binding.layPro.visibility = View.VISIBLE
                optionSelect_year = 1
                binding.spMonthYear.text = String.format(currentYear.toString())
                callYearlyProduct(monthSend, yearSelected)
                //createDialogWithoutDateField()

            } else if (text == "No") {
                count = 0
                binding.chartProductivity.visibility = View.GONE
                binding.chartMonthlyProductivity.visibility = View.GONE
                binding.layMonthlProduct.visibility = View.VISIBLE
                binding.layMonthlProduct1.visibility = View.VISIBLE
                binding.titleMonth.visibility = View.VISIBLE
                binding.layMonthYear.visibility = View.VISIBLE
                binding.layPlan.visibility = View.GONE
                binding.layPro.visibility = View.VISIBLE
                optionSelect_year = 2
                updateViews()
            } else if (text == "Weekly") {
                count = 0
                binding.chartProductivity.visibility = View.GONE
                binding.chartMonthlyProductivity.visibility = View.GONE
                binding.layMonthlProduct.visibility = View.VISIBLE
                binding.layMonthlProduct1.visibility = View.GONE
                binding.titleMonth.visibility = View.GONE
                binding.layMonthYear.visibility = View.GONE
                binding.layPlan.visibility = View.VISIBLE
                binding.layPro.visibility = View.VISIBLE
                optionSelect_year = 3

                callWeeklyProduct()
            } else {
                binding.chartProductivity.visibility = View.GONE
                binding.chartMonthlyProductivity.visibility = View.GONE
                binding.layMonthlProduct.visibility = View.GONE
                binding.layMonthlProduct1.visibility = View.GONE
                binding.titleMonth.visibility = View.GONE
                binding.layMonthYear.visibility = View.GONE
                binding.layPlan.visibility = View.GONE
                binding.layPro.visibility = View.GONE


                //callBrandwiseGaph()
            }
        }
        /* if (optionSelect_year == 1) {
             binding.chartProductivity.visibility = View.VISIBLE
             binding.chartMonthlyProductivity.visibility = View.GONE
             binding.spMonthYear.text = String.format(currentYear.toString())
             callYearlyProduct(monthSend, yearSelected)
         } else {
             binding.chartProductivity.visibility = View.GONE
             binding.chartMonthlyProductivity.visibility = View.VISIBLE
             updateViews()
         }*/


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
                } else if (optionSelect_year == 2) {
                    displayMonthYearPickerDialogFragment(
                        true, true
                    )
                } else {
                    callWeeklyProduct()
                }


            }
        }
    }

    private fun callYearlyProduct(monthSend: Int, yearSelected: Int) {
        binding.layDate.visibility = View.GONE
        count = 0
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        jObj.addProperty("month", "")
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("route--> " + jObj.toString())


        ApiClient.getClient(this)
            .getProductivityData(jObj)
            .enqueue(object :
                Callback<ProductivityData> {
                override fun onResponse(
                    call: Call<ProductivityData>,
                    response: Response<ProductivityData>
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
                    dismisDialog()
                    setRegion()

                }

                override fun onFailure(call: Call<ProductivityData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    var product_rate = ""
    var success_rate = ""
    var incompletion_rate = ""
    var closure_rate = ""
    private fun callMonthlyProduct(monthSend: Int, yearSelected: Int) {
        binding.layDate.visibility = View.GONE
        count = 0
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        jObj.addProperty("month", monthSend)
        jObj.addProperty("year", yearSelected)
        jObj.add("route", list)
        System.out.println("month-->"+jObj.toString())

        ApiClient.getClient(this)
            .getProductivityMonthData(jObj)
            .enqueue(object :
                Callback<ProductivityMonthlyData> {
                override fun onResponse(
                    call: Call<ProductivityMonthlyData>,
                    response: Response<ProductivityMonthlyData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("Monthly", "onResponse: ${response.body()}")
                        var response = response.body()!!.data

                        product_rate = response.productivity_rate.replace("%", "")
                        success_rate = response.success_rate.replace("%", "")
                        incompletion_rate = response.route_incompletion.replace("%", "")
                        closure_rate = response.closed_rate.replace("%", "")


                    }
                    dismisDialog()
                    //setChartData()
                    setCompRate(product_rate.toFloat())
                    setSuccessRate(success_rate.toFloat())
                    setIncompletionRate(incompletion_rate.toFloat())
                    setClosureRate(closure_rate.toFloat())
                    //callBrandwiseGaph()

                }

                override fun onFailure(call: Call<ProductivityMonthlyData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    //callBrandwiseGaph()

                }
            })
    }

    private fun callWeeklyProduct() {
        binding.layDate.visibility = View.GONE
        count = 0
        shoProgressDialog()

        val jObj = JsonObject()
        /* jObj.addProperty("month", "")
         jObj.addProperty("year", yearSelected)*/
        jObj.add("route", list)
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        System.out.println("route--> " + jObj.toString())


        ApiClient.getClient(this)
            .getProductivityWeeklyData(jObj)
            .enqueue(object :
                Callback<ProductivityWeeklyData> {
                override fun onResponse(
                    call: Call<ProductivityWeeklyData>,
                    response: Response<ProductivityWeeklyData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        var response = response.body()!!.data

                        product_rate = response.productivity_rate.replace("%", "")
                        success_rate = response.success_rate.replace("%", "")


                    }
                    dismisDialog()
                    setCompRate(product_rate.toFloat())
                    setSuccessRate(success_rate.toFloat())
                    callWeeklyPlanProduct()

                }

                override fun onFailure(call: Call<ProductivityWeeklyData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun callWeeklyPlanProduct() {
        shoProgressDialog()

        val jObj = JsonObject()
        /* jObj.addProperty("month", "")
         jObj.addProperty("year", yearSelected)*/
        jObj.add("route", list)
        System.out.println("route--> " + jObj.toString())


        ApiClient.getClient(this)
            .getProductPlanWeeklyData(jObj)
            .enqueue(object :
                Callback<ProductPlanWeeklyData> {
                override fun onResponse(
                    call: Call<ProductPlanWeeklyData>,
                    response: Response<ProductPlanWeeklyData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        var response = response.body()!!.data

                        binding.txtTotalPlan.text = response.planned_outlet.toString()
                        binding.txtPlanVisit.text = response.planned_visit.toString()
                        binding.txtPendingVisit.text = response.pending_visit.toString()
                        binding.txtClosedVisit.text = response.outlet_closed.toString()
                        binding.txtSold.text = response.outlet_sold.toString()
                    }
                    dismisDialog()
                    //callBrandwiseGaph()


                }

                override fun onFailure(call: Call<ProductPlanWeeklyData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    // callBrandwiseGaph()

                }
            })
    }

    private fun setCompRate(mRate: Float) {

        binding.txtPRate.text = "$mRate%"

        binding.circularProgressBar.apply {
            // Set Progress
            progress = mRate.toFloat()
            // or with animation

            // Set Progress Max
            progressMax = 100f

//            // Set ProgressBar Color
            progressBarColor = resources.getColor(R.color.colorComp)

            backgroundProgressBarColor = resources.getColor(R.color.ratePrg)
            progressBarWidth = 16f // in DP
            backgroundProgressBarWidth = 16f // in DP

            // Other
            roundBorder = true
            startAngle = 0f
            progressDirection = CircularProgressBar.ProgressDirection.TO_RIGHT
        }
    }

    private fun setSuccessRate(mRate: Float) {

        binding.txtSRate.text = "$mRate%"

        binding.circularProgressBar1.apply {
            // Set Progress
            progress = mRate.toFloat()
            // or with animation

            // Set Progress Max
            progressMax = 100f

//            // Set ProgressBar Color
            progressBarColor = resources.getColor(R.color.colorscc)

            backgroundProgressBarColor = resources.getColor(R.color.ratePrg)
            progressBarWidth = 16f // in DP
            backgroundProgressBarWidth = 16f // in DP

            // Other
            roundBorder = true
            startAngle = 0f
            progressDirection = CircularProgressBar.ProgressDirection.TO_RIGHT
        }
    }

    private fun setIncompletionRate(mRate: Float) {

        binding.txtIncompletionRate.text = "$mRate%"

        binding.circularProgressIncompletion.apply {
            // Set Progress
            progress = mRate.toFloat()
            // or with animation

            // Set Progress Max
            progressMax = 100f

//            // Set ProgressBar Color
            progressBarColor = resources.getColor(R.color.colorGraphCust)

            backgroundProgressBarColor = resources.getColor(R.color.ratePrg)
            progressBarWidth = 16f // in DP
            backgroundProgressBarWidth = 16f // in DP

            // Other
            roundBorder = true
            startAngle = 0f
            progressDirection = CircularProgressBar.ProgressDirection.TO_RIGHT
        }
    }

    private fun setClosureRate(mRate: Float) {

        binding.txtClosureRate.text = "$mRate%"

        binding.circularClosureRate.apply {
            // Set Progress
            progress = mRate.toFloat()
            // or with animation

            // Set Progress Max
            progressMax = 100f

//            // Set ProgressBar Color
            progressBarColor = resources.getColor(R.color.colorlightPurple)

            backgroundProgressBarColor = resources.getColor(R.color.ratePrg)
            progressBarWidth = 16f // in DP
            backgroundProgressBarWidth = 16f // in DP

            // Other
            roundBorder = true
            startAngle = 0f
            progressDirection = CircularProgressBar.ProgressDirection.TO_RIGHT
        }
    }

    fun setChartData() {
        binding.chartMonthlyProductivity.setUsePercentValues(true);
        binding.chartMonthlyProductivity.getDescription().setEnabled(false);
        binding.chartMonthlyProductivity.setExtraOffsets(15f, 10f, 5f, 5f);

        binding.chartMonthlyProductivity.setDragDecelerationFrictionCoef(0.95f);

        //binding.chartMonthlyProductivity.setCenterTextTypeface(tfLight);
        //binding.chartMonthlyProductivity.setCenterText(generateCenterSpannableText());

        binding.chartMonthlyProductivity.setDrawHoleEnabled(true);
        binding.chartMonthlyProductivity.setHoleColor(Color.WHITE);

        binding.chartMonthlyProductivity.setTransparentCircleColor(Color.WHITE);
        binding.chartMonthlyProductivity.setTransparentCircleAlpha(110);

        binding.chartMonthlyProductivity.setHoleRadius(58f);
        binding.chartMonthlyProductivity.setTransparentCircleRadius(61f);

        binding.chartMonthlyProductivity.setDrawCenterText(false);

        binding.chartMonthlyProductivity.setRotationAngle(0F);
        // enable rotation of the chartMonthlyProductivity by touch
        binding.chartMonthlyProductivity.setRotationEnabled(false)
        binding.chartMonthlyProductivity.setHighlightPerTapEnabled(false)

        // chartMonthlyProductivity.setUnit(" €");
        // chartMonthlyProductivity.setDrawUnitsInChart(true);

        // add a selection listener
        binding.chartMonthlyProductivity.setOnChartValueSelectedListener(this)

        binding.chartMonthlyProductivity.animateY(1400, Easing.EaseInOutQuad)
        // chartMonthlyProductivity.spin(2000, 0, 360);

        // chartMonthlyProductivity.spin(2000, 0, 360);
        val l: Legend = binding.chartMonthlyProductivity.getLegend()
        l.verticalAlignment = Legend.LegendVerticalAlignment.TOP
        l.horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
        l.orientation = Legend.LegendOrientation.VERTICAL
        l.setDrawInside(false)
        l.xEntrySpace = 7f
        l.yEntrySpace = 0f
        l.yOffset = 0f

        // entry label styling
        binding.chartMonthlyProductivity.setEntryLabelColor(Color.WHITE)
        // binding.chartMonthlyProductivity.setEntryLabelTypeface(tfRegular)
        binding.chartMonthlyProductivity.setDrawEntryLabels(false)
        binding.chartMonthlyProductivity.setEntryLabelTextSize(0f)

        setData(2, 100F)
    }

    private fun setData(count: Int, range: Float) {
        val entries: ArrayList<PieEntry> = ArrayList()
        entries.add(PieEntry(product_rate.toFloat(), "Productivity Rate"))
        entries.add(PieEntry(success_rate.toFloat(), "Success Rate"))
        val dataSet = PieDataSet(entries, "")
        dataSet.setDrawIcons(false)
        dataSet.sliceSpace = 3f
        dataSet.iconsOffset = MPPointF(0F, 40F)
        dataSet.selectionShift = 5f

        // add a lot of colors
        val colors: ArrayList<Int> = ArrayList()
        colors.add(Color.parseColor("#A0D063"))
        colors.add(Color.parseColor("#FF0F0F"))
        dataSet.colors = colors
        //dataSet.setSelectionShift(0f);
        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter())
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.WHITE)
        // data.setValueTypeface(tfLight)
        binding.chartMonthlyProductivity.setData(data)

        // undo all highlights
        binding.chartMonthlyProductivity.highlightValues(null)
        binding.chartMonthlyProductivity.invalidate()
    }

    private fun setRegion() {

        val barDataSet = BarDataSet(week1(), "Success Rate")
        barDataSet.setDrawValues(true)
        barDataSet.setColors(Color.parseColor("#A0D063"));
        val barDataSet1 = BarDataSet(week2(), "Productivity Rate")
        barDataSet1.setDrawValues(true)
        barDataSet1.setColors(Color.parseColor("#DF8142"));
        val barData = BarData(barDataSet, barDataSet1)
        binding.chartProductivity.setData(barData)
        // barData.barWidth = 0.3f

        binding.chartProductivity.getAxisRight().setDrawGridLines(false)
        binding.chartProductivity.getAxisLeft().setDrawGridLines(false)
        binding.chartProductivity.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chartMonthlyProductivity text
        barDataSet.valueTextColor = Color.BLACK

        val rightYAxis: YAxis = binding.chartProductivity.getAxisRight()
        rightYAxis.isEnabled = false
        // binding.chartProductivity.setTouchEnabled(true)

        val leftYAxis: YAxis = binding.chartProductivity.getAxisLeft()
        leftYAxis.isEnabled = true
        leftYAxis.spaceBottom = 0f

        binding.chartProductivity.getXAxis().setValueFormatter(MyAxisHourFormatter())

        val xAxis: XAxis = binding.chartProductivity.getXAxis()
        xAxis.labelCount = regionNameGraph.size
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        //  xAxis.isAvoidFirstLastClippingEnabled
        // xAxis.isCenterAxisLabelsEnabled
        // xAxis.labelRotationAngle = 30f
        binding.chartProductivity.getDescription().setEnabled(false)
        //  xAxis.granularity = 1f;
        // xAxis.setCenterAxisLabels(true);
        // xAxis.isGranularityEnabled = true;
        val groupSpace = 0.1f
        val barSpace = 0.02f
        val barWidth = 0.43f
//IMPORTANT *****
        barData.barWidth = barWidth;

        binding.chartProductivity.getXAxis().axisMinimum = 0f;
        binding.chartProductivity.setVisibleXRangeMinimum(12f)
        /*  binding.chartProductivity.getXAxis().axisMaximum =
              0 + binding.chartProductivity.barData.getGroupWidth(groupSpace, barSpace) * groupCount;*/
        binding.chartProductivity.groupBars(
            0f,
            groupSpace,
            barSpace
        ); // perform the "explicit" grouping
        //***** IMPORTANT


        // Configure grouping


        /* barData.barWidth = barWidth
         binding.chartProductivity.xAxis.axisMinimum = 0f
         binding.chartProductivity.xAxis.axisMaximum = 0f + binding.chartProductivity.barData.getGroupWidth(groupSpace, barSpace) * months.size
         binding.chartProductivity.groupBars(0f, groupSpace, barSpace)*/
        binding.chartProductivity.invalidate() // refresh

        //callBrandwiseGaph()


    }


    private fun week1(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        sales.clear()
        for (in_week in regionNameGraph.indices) {
            var check = regionNameGraph[in_week].success_rate.replace("%", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }
        return sales
    }

    private fun week2(): ArrayList<BarEntry> {
        val sales1 = ArrayList<BarEntry>()
        sales1.clear()
        for (in_week in regionNameGraph.indices) {
            var check = regionNameGraph[in_week].productivity_rate.replace("%", "")
            sales1.add(BarEntry(in_week.toFloat(), check!!.toFloat()))
        }

        return sales1
    }

    inner class MyAxisHourFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < regionNameGraph.size) {
                regionNameGraph[index].month_name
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
                if (customTitle) getString(R.string.custom_title).uppercase(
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
        callMonthlyProduct(monthSend, yearSelected)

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
                callYearlyProduct(0, value)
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
                        binding.chartProductivity.visibility = View.VISIBLE
                        binding.chartMonthlyProductivity.visibility = View.GONE
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callYearlyProduct(monthSend, yearSelected)
                    } else {
                        binding.chartProductivity.visibility = View.GONE
                        binding.chartMonthlyProductivity.visibility = View.VISIBLE
                        updateViews()
                    }

                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    if (optionSelect_year == 1) {
                        binding.chartProductivity.visibility = View.VISIBLE
                        binding.chartMonthlyProductivity.visibility = View.GONE
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callYearlyProduct(monthSend, yearSelected)
                    } else {
                        binding.chartProductivity.visibility = View.GONE
                        binding.chartMonthlyProductivity.visibility = View.VISIBLE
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
                        binding.chartProductivity.visibility = View.VISIBLE
                        binding.chartMonthlyProductivity.visibility = View.GONE
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callYearlyProduct(monthSend, yearSelected)
                    } else {
                        binding.chartProductivity.visibility = View.GONE
                        binding.chartMonthlyProductivity.visibility = View.VISIBLE
                        updateViews()
                    }


                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    if (optionSelect_year == 1) {
                        binding.chartProductivity.visibility = View.VISIBLE
                        binding.chartMonthlyProductivity.visibility = View.GONE
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callYearlyProduct(monthSend, yearSelected)
                    } else {
                        binding.chartProductivity.visibility = View.GONE
                        binding.chartMonthlyProductivity.visibility = View.VISIBLE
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