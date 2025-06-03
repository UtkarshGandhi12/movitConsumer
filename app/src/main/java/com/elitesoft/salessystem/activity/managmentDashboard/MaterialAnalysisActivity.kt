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
import com.elitesoft.salessystem.adapter.TopMovingProductAdapter
import com.elitesoft.salessystem.adapter.TopNonMovingProductAdapter
import com.elitesoft.salessystem.adapter.TopProductAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMaterialanalisysDashboardBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.TopCategoryData
import com.elitesoft.salessystem.model.TopMovingProductData
import com.elitesoft.salessystem.model.TopNonMovingProductData
import com.elitesoft.salessystem.model.TopProductData
import com.elitesoft.salessystem.model.TopRegionData
import com.elitesoft.salessystem.model.TopRouteData
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.dewinjm.monthyearpicker.MonthFormat
import com.github.dewinjm.monthyearpicker.MonthYearPickerDialogFragment
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.ViewPortHandler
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
import kotlin.math.ln
import kotlin.math.pow


open class MaterialAnalysisActivity : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: ActivityMaterialanalisysDashboardBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var regionNameGraph: ArrayList<TopRegionData.Data> = ArrayList()
    var routeNameGraph: ArrayList<TopRouteData.Data> = ArrayList()
    var movingProductGraph: ArrayList<TopMovingProductData.Data> = ArrayList()
    var nonmovingProductGraph: ArrayList<TopNonMovingProductData.Data> = ArrayList()

    var topCategoryGraph: ArrayList<TopCategoryData.Data> = ArrayList()
    var topProductGraph: ArrayList<TopProductData.Data> = ArrayList()

    var mAdapter: TopMovingProductAdapter? = null
    var nonMovingmAdapter: TopNonMovingProductAdapter? = null
    var topProductmAdapter: TopProductAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0
    var count: Int = 0

    private var mDialog: Dialog? = null

    private var currentYear = 0
    private var yearSelected = 0
    private var monthSelected = 0
    private val textView: TextView? = null
    private val shortMonthsCheckBox: CheckBox? = null

    var arrNavigationWarehouse: java.util.ArrayList<Warehouse> = java.util.ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMaterialanalisysDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Material Analysis")
        //setNavigationView()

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
        mPreferenceManager = SharedPreferenceManager(this@MaterialAnalysisActivity)

        db = DatabaseHandler(this@MaterialAnalysisActivity)

        //  getRigionList()
       // getAdminRigionList()

        arrNavigationWarehouse.clear()
        arrNavigationWarehouse = db!!.getMenuWarehouse()


        if (optionSelect_year == 1) {
            binding.spMonthYear.text = String.format(currentYear.toString())
            callMovingProduct()
        } else {
            updateViews()
        }

        binding.spRigionSelect.setOnClickListener {
            // getAdminRouteList()
            //getRigion()
            getWarehouse()
        }

        binding.spRouteSelect.setOnClickListener {
            // getRoutes("")
            if (region_id == "") {
                Toast.makeText(
                    this@MaterialAnalysisActivity,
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

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            val text = if (R.id.rgYes == checkedId) "Yes" else "No"
            if (text == "Yes") {
                count = 0
                binding.lblCurrentMonth.text = "Current\n Year Sales"
                binding.lblPreviousMonth.text = "Previous\n Year Sales"
                binding.layNonthis.text = "Current\n Year Sales"
                binding.layNonPrevi.text = "Previous\n Year Sales"
                binding.layProductthis.text = "Previous\n Year Sales"
                binding.layProductPrevi.text="Previous\n Year Sales"
                optionSelect_year = 1
                binding.spMonthYear.text = String.format(currentYear.toString())
                yearSelected = currentYear
                callMovingProduct()

            } else {
                count = 0
                binding.lblCurrentMonth.text = "Current\n Month Sales"
                binding.lblPreviousMonth.text = "Previous\n Month Sales"
                binding.layNonthis.text = "Current\n Month Sales"
                binding.layNonPrevi.text = "Previous\n Month Sales"
                binding.layProductthis.text = "Current\n Month Sales"
                binding.layProductPrevi.text="Previous\n Month Sales"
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

    }

    override fun onNothingSelected() {
        Log.i("PieChart", "nothing selected");
    }

    private fun getWarehouse() {
        regionNameList!!.clear()
        for (routeData in arrNavigationWarehouse) {
            regionNameList!!.add(routeData.code!!)
        }
        getRegionSearch()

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
                // getAdminRouteList()
                // Dismiss dialog
                deleteDialog.dismiss()

                if (optionSelect_year == 1) {
                    createDialogWithoutDateField()
                } else {
                    displayMonthYearPickerDialogFragment(
                        true, true
                    )
                }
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


    //Moving Product

    private fun callMovingProduct() {
        binding.layDate.visibility = View.GONE
        count = 0
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        val array = arrayOf(region_id)
        val jsonArray = JsonArray()
        array.forEach { jsonArray.add(it) }
        jObj.add("region", jsonArray)
        //  jObj.add("route",list)
        System.out.println("Growth Moving-->" + jObj.toString())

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
                        movingProductGraph.clear()
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            movingProductGraph.clear()

                            for (hour_graph in response) {
                                movingProductGraph.add(hour_graph)
                            }
                        }


                    }
                    //  dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<TopMovingProductData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setUpRecycler()

                }
            })
    }

    private fun setUpRecycler() {
        binding!!.rvMoving.isNestedScrollingEnabled = false
        binding!!.rvMoving.suppressLayout(true)
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@MaterialAnalysisActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = TopMovingProductAdapter(this@MaterialAnalysisActivity, movingProductGraph)

        binding!!.rvMoving.adapter = mAdapter
        callNonMovingProduct()


    }


    //NonMoving Product

    private fun callNonMovingProduct() {
        //shoProgressDialog()
        count = 0
        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        val array = arrayOf(region_id)
        val jsonArray = JsonArray()
        array.forEach { jsonArray.add(it) }
        jObj.add("region", jsonArray)

        System.out.println("non-->"+jObj.toString())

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
                        nonmovingProductGraph.clear()
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            nonmovingProductGraph.clear()

                            for (hour_graph in response) {
                                nonmovingProductGraph.add(hour_graph)
                            }
                        }


                    }
                    // dismisDialog()

                    setUpNonMovingRecycler()

                }

                override fun onFailure(call: Call<TopNonMovingProductData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun setUpNonMovingRecycler() {
        binding!!.rvNonMoving.isNestedScrollingEnabled = false
        binding!!.rvNonMoving.suppressLayout(true)
        binding!!.rvNonMoving.layoutManager =
            LinearLayoutManager(
                this@MaterialAnalysisActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        nonMovingmAdapter =
            TopNonMovingProductAdapter(this@MaterialAnalysisActivity, nonmovingProductGraph)

        binding!!.rvNonMoving.adapter = nonMovingmAdapter

        callTopCategory()

    }

    //Category
    private fun callTopCategory() {
        // shoProgressDialog()

        val jObj = JsonObject()
        /*  jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
          if (optionSelect_year == 1) {
              jObj.addProperty("month", "")
          } else {
              jObj.addProperty("month", monthSend.toString())
          }
          jObj.addProperty("year", yearSelected)*/
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        val array = arrayOf(region_id)
        val jsonArray = JsonArray()
        array.forEach { jsonArray.add(it) }
        jObj.add("region", jsonArray)
        //  jObj.add("route",list)
        System.out.println("Top-->" + jObj.toString())

        ApiClient.getClient(this)
            .getProductTopCategory(jObj)
            .enqueue(object :
                Callback<TopCategoryData> {
                override fun onResponse(
                    call: Call<TopCategoryData>,
                    response: Response<TopCategoryData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            topCategoryGraph.clear()

                            for (hour_graph in response) {
                                topCategoryGraph.add(hour_graph)
                            }
                        }
                        topCategoryGraph.reverse()


                    }
                    dismisDialog()

                    setNonMovingProduct()

                }

                override fun onFailure(call: Call<TopCategoryData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setNonMovingProduct()

                }
            })
    }

    private fun setNonMovingProduct() {

        val xAxis: XAxis = binding.chartRegion.getXAxis()
        xAxis.labelCount = topCategoryGraph.size

        // Reverse the data entries and re-index them
        val reversedEntries = nonmovingProductData().reversed().mapIndexed { index, entry ->
            BarEntry(index.toFloat(), entry.y)
        }

// Reverse the x-axis labels
        val reversedXAxisLabels = MyAxisNonMovingProductFormatter().values.reversed()

        val barDataSet = BarDataSet(nonmovingProductData(), "")
        barDataSet.setDrawValues(true)
        val barData = BarData(barDataSet)
        binding.chartRegion.setData(barData)

        // barData.barWidth = 0.4f
        binding.chartRegion.getAxisRight().setDrawGridLines(false)
        binding.chartRegion.getAxisLeft().setDrawGridLines(false)
        binding.chartRegion.getXAxis().setDrawGridLines(false)
        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.BLACK
        binding.chartRegion.legend.isEnabled = false

        val rightYAxis: YAxis = binding.chartRegion.getAxisRight()
        rightYAxis.isEnabled = false
        //binding.chartRegion.setTouchEnabled(true)

        val leftYAxis: YAxis = binding.chartRegion.getAxisLeft()
        leftYAxis.spaceBottom = 0f
        // leftYAxis.setSpaceTop(25f);
        leftYAxis.setAxisMinimum(0f);
        leftYAxis.resetAxisMaximum()
        leftYAxis.setLabelCount(6, true)
        leftYAxis.textSize = 8f
        // mBarChart.getAxisLeft().setGranularity(100f);

        // leftYAxis.isGranularityEnabled=true

        binding.chartRegion.getXAxis()
            .setValueFormatter(MyAxisNonMovingProductFormatter())
        // xAxis.valueFormatter = IndexAxisValueFormatter(reversedXAxisLabels)
        binding.chartRegion.setExtraOffsets(20f, 10f, 10f, 10f) // Adjust the offsets as needed

        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.labelRotationAngle = 30f
        // xAxis.labelRotationAngle = -45f
        // xAxis.granularity = 1f
        xAxis.textSize = 8f // Set the desired text size in float (e.g., 12f)
        binding.chartRegion.getDescription().setEnabled(false)
        binding.chartRegion.notifyDataSetChanged()
        binding.chartRegion.invalidate() // refresh

        callTopProduct()
    }

    fun getFormatedNumber(count: Long): String {
        if (count < 1000) return "" + count
        val exp = (ln(count.toDouble()) / ln(1000.0)).toInt()
        return String.format("%.1f %c", count / 1000.0.pow(exp.toDouble()), "kMGTPE"[exp - 1])
    }

    private fun nonmovingProductData(): ArrayList<BarEntry> {
        val sales = ArrayList<BarEntry>()
        sales.clear()
        for (in_week in topCategoryGraph.indices) {
            var check = topCategoryGraph[in_week].current_month_sale.replace(",", "")
            sales.add(BarEntry(in_week.toFloat(), check!!.toFloat()))


        }

        return sales
    }

    inner class MyAxisNonMovingProductFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < topCategoryGraph.size) {
                topCategoryGraph[index].category_name
            } else {
                null
            }
        }
    }

    //Product
    private fun callTopProduct() {
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mPreferenceManager!!.getString(Constants.SALESMAN_ID))
        if (optionSelect_year == 1) {
            jObj.addProperty("month", "")
        } else {
            jObj.addProperty("month", monthSend.toString())
        }
        jObj.addProperty("year", yearSelected)
        val array = arrayOf(region_id)
        val jsonArray = JsonArray()
        array.forEach { jsonArray.add(it) }
        jObj.add("region", jsonArray)
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getTopProduct(jObj)
            .enqueue(object :
                Callback<TopProductData> {
                override fun onResponse(
                    call: Call<TopProductData>,
                    response: Response<TopProductData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")
                        if (response.body()!!.data!!.isNotEmpty()) {
                            var response = response.body()!!.data

                            topProductGraph.clear()

                            for (hour_graph in response) {
                                topProductGraph.add(hour_graph)
                            }
                        }


                    }
                    dismisDialog()

                    setUpNonProductRecycler()

                }

                override fun onFailure(call: Call<TopProductData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()

                }
            })
    }

    private fun setUpNonProductRecycler() {
        binding!!.rvProduct.isNestedScrollingEnabled = false
        binding!!.rvProduct.suppressLayout(true)
        binding!!.rvProduct.layoutManager =
            LinearLayoutManager(
                this@MaterialAnalysisActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        topProductmAdapter =
            TopProductAdapter(this@MaterialAnalysisActivity, topProductGraph)

        binding!!.rvProduct.adapter = topProductmAdapter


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
        count = 0
        val month: String = DateFormatSymbols().getMonths().get(monthSelected)
        binding.spMonthYear.text = String.format("%s - %s", month, yearSelected)
        monthSend = monthSelected + 1
        callMovingProduct()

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
                callMovingProduct()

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
                        callMovingProduct()
                    } else {
                        updateViews()
                    }


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    if (optionSelect_year == 1) {
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callMovingProduct()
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
                        callMovingProduct()
                    } else {
                        updateViews()
                    }


                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
                    if (optionSelect_year == 1) {
                        binding.spMonthYear.text = String.format(currentYear.toString())
                        callMovingProduct()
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