package com.elitesoft.salessystem.merchandiser

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.CompoundButton
import android.widget.Toast
import androidx.core.graphics.drawable.DrawableCompat
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.LoginActivity
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.Constants.IS_DATA_SYNCING
import com.elitesoft.salessystem.databinding.ActivityDashboardBinding
import com.elitesoft.salessystem.databinding.MechandiserDashboardBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.BackgroundSync
import com.elitesoft.salessystem.utils.Utils
import com.github.mikephil.charting.charts.LineChart
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*


class MechandiserDashboardActivity : BaseActivity(), OnItemClickListener {
    lateinit var binding: MechandiserDashboardBinding
    private var chart: LineChart? = null
    private var isFilled = false
    private val hasLabels = false
    private var isCubic = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MechandiserDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()

    }
    private fun init() {

        setToolbarTitle("Dashboard")
        setNavigationView()
        tabClick();
        chart = binding.chart

        // Generate some random values.
//        generateValues()
        isCubic = !isCubic
        isFilled = !isFilled

//        generateData()

        // Disable viewport recalculations, see toggleCubic() method for more info.

        // Disable viewport recalculations, see toggleCubic() method for more info.
//        chart!!.isViewportCalculationEnabled = false

//        resetViewport()

        //showTutorial();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this, BackgroundSync::class.java))
        } else {
            startService(Intent(this, BackgroundSync::class.java))
        }

        binding.btnBeginTrip.setOnClickListener {
            startTrip()
        }

        if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                .equals("1", ignoreCase = true)
        ) {
            binding.lytTrip.visibility = View.GONE
            binding.btnBeginTrip.visibility = View.GONE
        }
//        getMustStockPercent()
//        getShelfTockPercent()
//        getPlanoGramPercentage()
//        getVisitedPercange()
//        getMyProgressPercentage()
        setCurDate()

        checkPermision()
    }

    private fun setCurDate() {
        val c: Date = Calendar.getInstance().getTime()
        val df = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault())
        val formattedDate: String = df.format(c)
        binding.currentDate.setText(formattedDate)
    }

//    private fun getMyProgressPercentage() {
//        var day: String? = null
//        var weekNumber: String? = null
//        var myvisit: ArrayList<MyVisitedList> = ArrayList()
//        myvisit = db!!.getMyAllActivity()
//        //var sequenceCustomerList: ArrayList<CustomerData.DataCustomer> = ArrayList()
//        day = Utils.getCurrentTimeInPattern("EEEE")
//        weekNumber = "week${Utils.getWeekNumberOfMonth()}"
//        var sequenceCustomerList = db!!.getSequnceCustomerSize(day!!, weekNumber!!)
//        Log.e("myVisit", Gson().toJson(myvisit))
//        var ttl: Float = (myvisit.size.toFloat() / (14 * sequenceCustomerList.toFloat())) * 100
//        var total = (visit.toFloat() + plano.toFloat() + shelf.toFloat() + must.toFloat()) / 4
//        if (sequenceCustomerList > 0) {
//            binding.myProgressText.setText(String.format("%.2f", ttl) + " %")
//        } else {
//            binding.myProgressText.setText("0 %")
//        }
//
//        setDailyData(total);
//    }
//
//    private fun getVisitedPercange() {
//        var allData: ArrayList<VisitedList> = ArrayList()
//        var allDataSorted: ArrayList<VisitedList> = ArrayList()
//        //var sequenceCustomerList: ArrayList<CustomerData.DataCustomer> = ArrayList()
//        var day: String? = null
//        var weekNumber: String? = null
//        day = Utils.getCurrentTimeInPattern("EEEE")
//        weekNumber = "week${Utils.getWeekNumberOfMonth()}"
//        allData = db!!.getPostVisitAll()
//        allDataSorted = clearListFromDuplicateF(allData) as ArrayList<VisitedList>
//        var sequenceCustomerList = db!!.getSequnceCustomerSize(day!!, weekNumber!!)
//        if (sequenceCustomerList > 0) {
//            var prcnt: Float =
//                (allDataSorted.size.toFloat() / sequenceCustomerList.toFloat()) * 100
//            binding.visitedPlannedText.setText(String.format("%.2f", prcnt) + " %")
//            visit = prcnt
//        } else {
//            binding.visitedPlannedText.setText("0.0 %")
//            visit = 0f
//        }
//
//    }
//
//    @SuppressLint("SetTextI18n")
//    private fun getPlanoGramPercentage() {
//
//        var allData: ArrayList<Planogram> = ArrayList()
//        allData = db!!.getAllPlanogram()
//        if (allData.size > 0) {
//            var postPlanogram: ArrayList<Planogram> = ArrayList()
//            postPlanogram = db!!.getAllPostedPlanogram()
//            var prcnt: Float = (postPlanogram.size.toFloat() / allData.size.toFloat()) * 100
//            binding.planogramComText.setText(String.format("%.2f", prcnt) + " %")
//            plano = prcnt
//        } else {
//            binding.planogramComText.setText("0.0 %")
//            plano = 0f
//        }
//
//    }
//
//
//    private fun getShelfTockPercent() {
//        var totalCap = 0.0
//        var totalSal = 0.0
//        var shelfStockPrcnt = 0.0
//        var itemsList: ArrayList<FieldStockSummaryModel> = ArrayList()
//        var itemsCustomerList: ArrayList<FieldStockSummaryModel> = ArrayList()
//        itemsList = db!!.getShelfStockPostItemList()
//        itemsCustomerList =
//            clearListFromDuplicateFirstName(itemsList) as ArrayList<FieldStockSummaryModel>
//        for (data in itemsCustomerList!!) {
//            totalCap = 0.0
//            totalSal = 0.0
//            for (dataItem in itemsList!!) {
//                if (data.customerId.equals(dataItem.customerId)) {
//                    totalCap = totalCap + dataItem.capecity!!.toDouble()
//                    totalSal = totalSal + dataItem.saleAbleQty!!.toDouble()
//                }
//            }
//
//            var prcnt: Float = (totalSal.toFloat() / totalCap.toFloat()) * 100
//            shelfStockPrcnt = shelfStockPrcnt + prcnt
//
//        }
//
//        if (itemsCustomerList.size > 0) {
//            binding.shelfStockPrcntText.setText(
//                String.format(
//                    "%.2f",
//                    (shelfStockPrcnt / itemsCustomerList.size)
//                ) + " %"
//            )
//
//            shelf = ((shelfStockPrcnt / itemsCustomerList.size).toFloat())
//        } else {
//            binding.shelfStockPrcntText.setText(
//                "0.0 %"
//            )
//
//        }
//
//    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        val color: Int
        color = resources.getColor(R.color.colorWhite)

        var drawable =
            menu!!.findItem(R.id.action_logout).icon

        drawable = DrawableCompat.wrap(drawable!!)
        DrawableCompat.setTint(drawable, color)
        menu!!.findItem(R.id.action_logout).icon = drawable
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_logout -> {
                logoutPopup()
                return true
            }
        }
        return false
    }

    private fun logoutPopup() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Logout?")
        builder.setMessage("Are you sure you want to logout?")
        builder.setPositiveButton(
            "Yes"
        ) { dialog, _ ->
            dialog.cancel()

            if (mPreferenceManager!!.getString(AppConstants.IS_ENDDAY)
                    .equals("1", ignoreCase = true)
            ) {

//                var allPricePost = db!!.getAllPricePosted()
//                db!!.insertPostePortfolio(allPricePost)
//
//                mPreferenceManager!!.mySharedPreference.edit().clear()
//                mPreferenceManager!!.setIsLogin("false")
//                mPreferenceManager!!.setString(AppConstants.IS_STARTDAY, "0")
//                mPreferenceManager!!.setString(AppConstants.IS_DATA_SYNCING, "false")
                db!!.clearDatabase()
                db!!.deleteMenuItem()
                startActivity(Intent(this, LoginActivity::class.java).apply {
                    this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            } else {
//                mPreferenceManager!!.setIsLogin("false")
//                mPreferenceManager!!.setString(AppConstants.IS_DATA_SYNCING, "false")
                startActivity(Intent(this, LoginActivity::class.java).apply {
                    this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            }

        }
        builder.setNegativeButton(
            "No"
        ) { dialog, _ ->
            dialog.cancel()
        }
        builder.show()
    }

//    private fun getMustStockPercent() {
//        var totalCap = 0.0
//        var totalSal = 0.0
//        var shelfStockPrcnt = 0.0
//        var itemsList: ArrayList<FieldStockSummaryModel> = ArrayList()
//        var itemsSelectedList: ArrayList<FieldStockSummaryModel> = ArrayList()
//        var itemsCustomerList: ArrayList<FieldStockSummaryModel> = ArrayList()
//        var salesmanItemLis: ArrayList<ItemData.Data> = ArrayList()
//        itemsList = db!!.getShelfStockPostItemList()
//        salesmanItemLis = db!!.getAllCUstomerItem(mPreferenceManager!!.getUserId()!!)
//        Log.e("itemList_S", Gson().toJson(salesmanItemLis))
//
//        for (salesData in salesmanItemLis!!) {
//            for (dataItem in itemsList!!) {
//                if (salesData.id.toString().equals(dataItem.itemId)) {
//                    itemsSelectedList.add(dataItem)
//                }
//            }
//        }
//        Log.e("itemList_c", Gson().toJson(itemsSelectedList))
//        itemsCustomerList =
//            clearListFromDuplicateFirstName(itemsSelectedList) as ArrayList<FieldStockSummaryModel>
//        for (data in itemsCustomerList!!) {
//            totalCap = 0.0
//            totalSal = 0.0
//            for (dataItem in itemsSelectedList!!) {
//                if (data.customerId.equals(dataItem.customerId)) {
//                    totalCap = totalCap + dataItem.capecity!!.toDouble()
//                    totalSal = totalSal + dataItem.saleAbleQty!!.toDouble()
//                }
//            }
//            var prcnt: Float = (totalSal.toFloat() / totalCap.toFloat()) * 100
//            shelfStockPrcnt = shelfStockPrcnt + prcnt
//
//        }
//        if (itemsCustomerList.size > 0) {
//
//            binding.mustStockText.setText(
//                String.format(
//                    "%.2f", (shelfStockPrcnt / itemsCustomerList.size)
//                ) + " %"
//            )
//
//            must = ((shelfStockPrcnt / itemsCustomerList.size).toFloat())
//        } else {
//            binding.mustStockText.setText(
//                "0.0 %"
//            )
//        }
//
//    }

//    private fun clearListFromDuplicateFirstName(list1: List<FieldStockSummaryModel>): List<FieldStockSummaryModel>? {
//        val cleanMap: MutableMap<String?, FieldStockSummaryModel> =
//            LinkedHashMap<String?, FieldStockSummaryModel>()
//        for (i in list1.indices) {
//            cleanMap[list1[i].customerId] = list1[i]
//        }
//        return ArrayList<FieldStockSummaryModel>(cleanMap.values)
//    }
//
//    private fun clearListFromDuplicateF(list1: List<VisitedList>): List<VisitedList>? {
//        val cleanMap: MutableMap<String?, VisitedList> =
//            LinkedHashMap<String?, VisitedList>()
//        for (i in list1.indices) {
//            cleanMap[list1[i].customerId] = list1[i]
//        }
//        return ArrayList<VisitedList>(cleanMap.values)
//    }

    private fun startTrip() {
        mPreferenceManager!!.setString(AppConstants.IS_STARTDAY, "1")
                                        binding.lytTrip.visibility = View.GONE
                                binding.btnBeginTrip.visibility = View.GONE
//        showOnlyProgressDialog()
//
//        val jObj = JsonObject()
//        jObj.addProperty("route_id", "")
//        jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
//        jObj.addProperty("trip_start", Utils.getCurrentDate() + " " + Utils.getCurrentTime())
//        jObj.addProperty("trip_start_date", Utils.getCurrentDate())
//        jObj.addProperty("trip_start_time", Utils.getCurrentTime())
//        jObj.addProperty("trip_end", Utils.getCurrentDate() + " " + Utils.getCurrentTime())
//        jObj.addProperty("trip_end_date", Utils.getCurrentDate())
//        jObj.addProperty("trip_end_time", Utils.getCurrentTime())
//        jObj.addProperty("trip_status", "1")
//        jObj.addProperty("trip_from", "1")
//
//        ApiClient.getClient(this)
//            .postBeginDay(
//                "Bearer ${mPreferenceManager!!.getString(AppConstants.TOKEN)}",
//                MyApplication.X_DOMAIN, jObj
//            )
//            .enqueue(object : Callback<JsonObject> {
//                override fun onResponse(
//                    call: Call<JsonObject>,
//                    response: Response<JsonObject>
//                ) {
//                    Utils.logData(
//                        this@DashboardActivity,
//                        "Trip Response$response"
//                    )
//                    dismissDialog()
//
//                    if (response.isSuccessful) {
//                        if (response.body()!!["status"].asBoolean) {
//                            var mJobj = response.body()!!["data"].asJsonObject
//                            if (mJobj.has("id")) {
//                                mPreferenceManager!!.setTripId(
//                                    mJobj.get("id").asInt.toString()
//                                )
//                            } else {
//                                mPreferenceManager!!.setTripId("0")
//                            }
//                            mPreferenceManager!!.setString(AppConstants.IS_STARTDAY, "1")
//                            if (mPreferenceManager!!.getFTokenId()!! == "2" || mPreferenceManager!!.getFTokenId()!! == "3") {
//                                startActivity(Intent(me, ManageInventoryActivity::class.java))
//                                finish()
//                            } else {
//                                binding.lytTrip.visibility = View.GONE
//                                binding.btnBeginTrip.visibility = View.GONE
//                            }
//                            setNavigationView(mPreferenceManager!!.getFTokenId()!!)
//                        } else {
//                            Toast.makeText(
//                                applicationContext,
//                                "Error while begin trip",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//                    } else {
//                        Toast.makeText(
//                            applicationContext,
//                            "Error while begin trip",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//
//                }
//
//                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
//                    dismissDialog()
//                    //Utils.logData(this@DownloadingDataActivity, "Journey Plan Response")
//                    Toast.makeText(applicationContext, "Error while begin trip", Toast.LENGTH_SHORT)
//                        .show()
//                }
//            })
    }


    override fun onItemsClick(position: Int, tag: String) {

    }

    override fun onResume() {
        super.onResume()
    }

//    private fun setDailyData(total: Float) {
//        binding.circularProgressBar.apply {
//            // Set Progress
//            progress = total
//            // or with animation
//
//            // Set Progress Max
//            progressMax = 100f
//
////            // Set ProgressBar Color
//            progressBarColor = resources.getColor(R.color.colorPrimary)
//
//            backgroundProgressBarColor = resources.getColor(R.color.white_200)
//            progressBarWidth = 7f // in DP
//            backgroundProgressBarWidth = 3f // in DP
//
//            // Other
//            roundBorder = true
//            startAngle = 0f
//            progressDirection = CircularProgressBar.ProgressDirection.TO_RIGHT
//        }
//    }

//    private fun generateValues() {
//        for (i in 0 until maxNumberOfLines) {
//            for (j in 0 until numberOfPoints) {
//                randomNumbersTab[i][j] = Math.random().toFloat() * 100f
//            }
//        }
//
//    }

//    private fun resetViewport() {
//
//        // Reset viewport height range to (0,100)
//        val v = Viewport(chart!!.maximumViewport)
//        v.bottom = 7f
//        v.top = 100f
//        v.left = 0f
//        v.right = numberOfPoints - 1.toFloat()
//        chart!!.maximumViewport = v
//        chart!!.currentViewport = v
//    }

    private fun tabClick() {
        binding.DailyView.setOnClickListener {
            binding.DailyView.background = resources.getDrawable(R.drawable.rounded_tab_border)
            binding.weeklyView.background = resources.getDrawable(R.drawable.rounded_tab_fill)
            binding.monthlyView.background = resources.getDrawable(R.drawable.rounded_tab_fill)
            binding.dailyDetailView.visibility = View.VISIBLE
            binding.weeklyDetailView.visibility = View.GONE
            binding.textDaily.setTextColor(resources.getColor(R.color.colorPrimary))
            binding.textMonthly.setTextColor(resources.getColor(R.color.black))
            binding.textWeekly.setTextColor(resources.getColor(R.color.black))

        }
        binding.weeklyView.setOnClickListener {
            binding.dailyDetailView.visibility = View.GONE
            binding.weeklyDetailView.visibility = View.VISIBLE
            binding.weeklyView.background = resources.getDrawable(R.drawable.rounded_tab_border)
            binding.monthlyView.background = resources.getDrawable(R.drawable.rounded_tab_fill)
            binding.DailyView.background = resources.getDrawable(R.drawable.rounded_tab_fill)
            binding.textDaily.setTextColor(resources.getColor(R.color.black))
            binding.textMonthly.setTextColor(resources.getColor(R.color.black))
            binding.textWeekly.setTextColor(resources.getColor(R.color.colorPrimary))
        }
        binding.monthlyView.setOnClickListener {
            binding.monthlyView.background = resources.getDrawable(R.drawable.rounded_tab_border)
            binding.DailyView.background = resources.getDrawable(R.drawable.rounded_tab_fill)
            binding.weeklyView.background = resources.getDrawable(R.drawable.rounded_tab_fill)
            binding.textDaily.setTextColor(resources.getColor(R.color.black))
            binding.textMonthly.setTextColor(resources.getColor(R.color.colorPrimary))
            binding.textWeekly.setTextColor(resources.getColor(R.color.black))
        }

    }

    override fun onPause() {
        super.onPause()
    }

//    private fun generateData() {
//        val lines: MutableList<Line> =
//            java.util.ArrayList()
//        for (i in 0 until numberOfLines) {
//            val values: MutableList<PointValue> =
//                java.util.ArrayList()
//            for (j in 0 until numberOfPoints) {
//                values.add(PointValue(j.toFloat(), randomNumbersTab.get(i).get(j)))
//            }
//            val line = Line(values)
//            line.color = resources.getColor(R.color.colorPrimary)
//            line.shape = shape
//            line.isCubic = isCubic
//            line.isFilled = isFilled
//            line.setHasLabels(hasLabels)
//            line.setHasLabelsOnlyForSelected(hasLabelForSelected)
//            line.setHasLines(hasLines)
//            line.setHasPoints(hasPoints)
//            if (pointsHaveDifferentColor) {
//                line.pointColor = ChartUtils.COLORS[(i + 1) % ChartUtils.COLORS.size]
//            }
//            lines.add(line)
//        }
//        data = LineChartData(lines)
//        if (hasAxes) {
//            val axisX = Axis()
//            val axisY =
//                Axis().setHasLines(true)
//            if (hasAxesNames) {
//                axisX.name = " "
//                axisY.name = " "
//            }
//            data.setAxisXBottom(axisX)
//            data.setAxisYLeft(axisY)
//        } else {
//            data.setAxisXBottom(null)
//            data.setAxisYLeft(null)
//        }
//        data.setBaseValue(Float.NEGATIVE_INFINITY)
//        chart!!.lineChartData = data
//    }

    fun checkPermision() {
        if (!Utils.canGetLocation) {
            Utils.initialiseLocationVariables(
                this@MechandiserDashboardActivity,
                object : Utils.LocationUpdate {
                    override fun onLocationDetect(isDetect: Boolean) {
                        if (isDetect) {

                        }
                    }
                })
            Utils.startLocationUpdates(this@MechandiserDashboardActivity)
        }
    }


}