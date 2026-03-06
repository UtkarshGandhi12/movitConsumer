package com.elitesoft.salessystem.fragment

import android.Manifest
import android.app.ActionBar
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.DownloadingActivity
import com.elitesoft.salessystem.activity.MasterBankListActivity
import com.elitesoft.salessystem.activity.MasterBrandListActivity
import com.elitesoft.salessystem.activity.MasterCategoryListActivity
import com.elitesoft.salessystem.activity.MasterComplaintTypeActivity
import com.elitesoft.salessystem.activity.MasterDiscountListActivity
import com.elitesoft.salessystem.activity.MasterItemListActivity
import com.elitesoft.salessystem.activity.MasterLanguageListActivity
import com.elitesoft.salessystem.activity.MasterPaymentTermActivity
import com.elitesoft.salessystem.activity.MasterPricingListActivity
import com.elitesoft.salessystem.activity.MasterSubCategoryListActivity
import com.elitesoft.salessystem.activity.MasterTradingCenterListActivity
import com.elitesoft.salessystem.activity.ViewAttendanceMapActivity
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity.Companion.userInfo
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.FragmentDashboardBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.CheckVersionData
import com.elitesoft.salessystem.model.DailySalesData
import com.elitesoft.salessystem.model.Feed
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.ColorTemplate
import com.github.mikephil.charting.utils.MPPointF
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


open class DashboardFragment : Fragment(), OnChartValueSelectedListener {

    lateinit var binding: FragmentDashboardBinding

    private val TAG = "Van Sales"
    private val LICENSE_DIR_NAME = "license"

    //private val LICENSE_FILE_NAME = "efris_license.lic"
    private val LICENSE_FILE_NAME = "efris_license.lic"


    protected val parties = arrayOf(
        "Plan Visited", "Unplan Visited", "Closed Outlet"
    )

    var db: DatabaseHandler? = null
    var transactionList: ArrayList<Transaction> = ArrayList()
    var feedList: ArrayList<Feed> = ArrayList()
    var brandList: ArrayList<Brand> = ArrayList()
    var totalSales = 0.0
    var mPreferenceManager: SharedPreferenceManager? = null
    var allItemList: ArrayList<Item> = ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_dashboard, container, false
        )

        db = DatabaseHandler(requireContext())
        mPreferenceManager = SharedPreferenceManager(requireContext())

        setChartData()
        // setTransactionData()
        setUpRecycler()
        setBrandData()
        setAnyalysisData()
        setBarData()
        setRouteSuccessRate()

       // checkPermission()
        copyLicense()

        if (Utils.isNetworkAvailable(requireContext())) {
            getCheckVersion()
        }

        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllNewDiscount()

        if (userInfo!!.data.login_type == "salesman_login") {
            if (allItemList.isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Discount data is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterDiscountListActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
                // Utils.displayAlert(requireContext(),"Discount data is not download please download from master data.")
            } else if (db!!.getAllItemList().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Material data is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(Intent(requireContext(), MasterItemListActivity::class.java))
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getAllNewPrice().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Pricing plan data is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterPricingListActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getAllBrand().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Brand data is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(Intent(requireContext(), MasterBrandListActivity::class.java))
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getAllExpenseType().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Expense type is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(Intent(requireContext(), MasterBrandListActivity::class.java))
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getLanguageList().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Language is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterLanguageListActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getCategoryDataList().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Category is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterCategoryListActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getAllSubCategoryDataList().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Sub-Category is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterSubCategoryListActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getTradingList().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Tradingcenter is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterTradingCenterListActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getAllComplaintType().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Complaint type  is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterComplaintTypeActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getAllBank().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Bank list is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(Intent(requireContext(), MasterBankListActivity::class.java))
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            } else if (db!!.getPaymentTermDataList().isEmpty()) {
                val alertDialogBuilder = AlertDialog.Builder(requireContext())
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Payment Term is not download please download or sync data from master data.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Ok"
                    ) { dialog, which ->
                        dialog.dismiss()
                        startActivity(
                            Intent(
                                requireContext(),
                                MasterPaymentTermActivity::class.java
                            )
                        )
                    }
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                alertDialog.show()
            }
        }

        binding.btnSync.visibility = View.GONE
        binding.btnSync.setOnClickListener {
            db!!.deleteCustomerItem()
            val intent = Intent(context, DownloadingActivity::class.java)
            startActivity(intent)
        }

        binding.btnPlan.setOnClickListener {
            binding.viewPlan.visibility = View.VISIBLE
            binding.viewActivity.visibility = View.GONE
            binding.viewAnalysis.visibility = View.GONE
            binding.imgPlan.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.colorPrimary))
            binding.imgActivity.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.black))
            binding.imgAnalysis.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.black))
            binding.txtPlan.setTextColor(resources.getColor(R.color.colorPrimary))
            binding.txtActivity.setTextColor(resources.getColor(R.color.colorText))
            binding.txtAnalysis.setTextColor(resources.getColor(R.color.colorText))
        }

        binding.btnActivity.setOnClickListener {
            binding.viewPlan.visibility = View.GONE
            binding.viewActivity.visibility = View.VISIBLE
            binding.viewAnalysis.visibility = View.GONE
            binding.imgPlan.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.black))
            binding.imgActivity.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.colorPrimary))
            binding.imgAnalysis.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.black))
            binding.txtPlan.setTextColor(resources.getColor(R.color.colorText))
            binding.txtActivity.setTextColor(resources.getColor(R.color.colorPrimary))
            binding.txtAnalysis.setTextColor(resources.getColor(R.color.colorText))
        }
        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("25")) {
            binding.btnAnalysis.visibility = View.GONE
        }

        binding.btnAnalysis.setOnClickListener {
            binding.viewPlan.visibility = View.GONE
            binding.viewActivity.visibility = View.GONE
            binding.viewAnalysis.visibility = View.VISIBLE
            binding.imgPlan.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.black))
            binding.imgActivity.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.black))
            binding.imgAnalysis.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.colorPrimary))
            binding.txtPlan.setTextColor(resources.getColor(R.color.colorText))
            binding.txtActivity.setTextColor(resources.getColor(R.color.colorText))
            binding.txtAnalysis.setTextColor(resources.getColor(R.color.colorPrimary))

        }

        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("2")) {
            var route_name = mPreferenceManager!!.getString(Constants.ROUTENAME)
            var route_description = mPreferenceManager!!.getString(Constants.ROUTEDESCRIPTION)
            binding.routeNameText.text = route_name
            binding.routeDescTv.text = route_description
        } else {
            binding.routeNameText.text = mPreferenceManager!!.getUserInfo()!!.data.route_name
            binding.routeDescTv.text = mPreferenceManager!!.getUserInfo()!!.data.route_description
        }

        binding.btnMap.setOnClickListener {
            startActivity(
                Intent(requireContext(), ViewAttendanceMapActivity::class.java)
                    .putExtra("mCus", "")
            )
        }

        binding.spMonthYear.setOnClickListener {
            showDatePickerDialog(binding.spMonthYear)
        }

        return binding.root
    }

    //Daily Sales
    private fun showDatePickerDialog(editText: TextView) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireActivity(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "${selectedDay}-${selectedMonth + 1}-${selectedYear}"
                editText.setText(selectedDate)
                callDailySales()
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun callDailySales() {
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("from_date", binding.spMonthYear.text.toString())
        jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
        jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
        System.out.println("route--> " + jObj.toString())


        ApiClient.getClient(requireContext())
            .getDailySalesData(jObj)
            .enqueue(object :
                Callback<DailySalesData> {
                override fun onResponse(
                    call: Call<DailySalesData>,
                    response: Response<DailySalesData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.isSuccessful) {
                            var response = response.body()!!.data
                            binding.txtDailySales.text = response.total_sale
                            binding.txtDailyOrder.text = response.total_order
                            binding.txtDailyCollection.text = response.total_collection
                            binding.txtDailyExpense.text = response.total_expense
                            binding.txtDailyReturn.text = response.total_return
                        }

                    }
                    dismisDialog()


                }

                override fun onFailure(call: Call<DailySalesData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    System.out.println("Error--> " + error.toString())

                }
            })
    }

    private var mDialog: Dialog? = null
    private fun shoProgressDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                return
            }
            mDialog = Dialog(requireContext())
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

    @RequiresApi(Build.VERSION_CODES.M)
    private fun setBarData() {
        var MAX_X_VALUE = 5
        var MAX_Y_VALUE = 50f
        var MIN_Y_VALUE = 5f
        var STACK_1_LABEL = ""
        var STACK_2_LABEL = ""

        var SET_LABEL = ""
        binding.fragmentStackedbarchartChart.setDrawGridBackground(false)
        binding.fragmentStackedbarchartChart.setDrawValueAboveBar(false)

        binding.fragmentStackedbarchartChart.getDescription().setEnabled(false)

        var xAxis = binding.fragmentStackedbarchartChart.getXAxis()
        xAxis.setGranularity(1f)
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.isGranularityEnabled = true
        xAxis.valueFormatter = object : ValueFormatter() {

            override fun getFormattedValue(value: Float): String {
                when (value.toInt()) {
                    //write your logic here
                    0 -> return "8 AM"
                    1 -> return "10 AM"
                    2 -> return "12 PM"
                    3 -> return "2 PM"
                    4 -> return "4 PM"
                    5 -> return "6 PM"
                    6 -> return "8 PM"
                    7 -> return "10 PM"
                }
                return "8 PM"
            }
        }


        var leftAxis = binding.fragmentStackedbarchartChart.getAxisLeft()
        leftAxis.setDrawGridLines(false)

        /* leftAxis.valueFormatter = object : ValueFormatter() {

             override fun getFormattedValue(value: Float): String {
                 Log.e("Chart Vale:",value.toString())
                 when (value.toInt()) {
                     //write your logic here
                     0 -> return "0"
                     10 -> return "15 k"
                     20 -> return "30 k"
                     30 -> return "45 k"
                     40 -> return "60 k"
                     50 -> return "75 k"
                     60 -> return "80 k"
                     70 -> return "90 k"
                 }
                 return "10 k"
             }
         }*/
        var rightAxis = binding.fragmentStackedbarchartChart.getAxisRight()
        rightAxis.setDrawGridLines(false)
        rightAxis.setDrawLabels(false)


        var values: ArrayList<BarEntry> = ArrayList()

        //var m1St = db!!.getTimeOrderAmount("1")
        var m2St = db!!.getTimeOrderAmount("2")
        var m3St = db!!.getTimeOrderAmount("3")
        var m4St = db!!.getTimeOrderAmount("4")
        var m5St = db!!.getTimeOrderAmount("5")
        var m6St = db!!.getTimeOrderAmount("6")
        var m7St = db!!.getTimeOrderAmount("7")
        var m8St = db!!.getTimeOrderAmount("8")

        // values.add(BarEntry(0.toFloat(), floatArrayOf(Math.max(m1St.toFloat(), 0f))))
        /*  values.add(BarEntry(0.toFloat(), (m2St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(1.toFloat(), (m3St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(2.toFloat(), (m4St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(3.toFloat(), (m5St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(4.toFloat(),(m6St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(5.toFloat(), (m7St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(6.toFloat(), (m8St.toDouble() / 1000000.0).toFloat()))
          values.add(BarEntry(7.toFloat(), (m8St.toDouble() / 1000000.0).toFloat()))*/
        // values.add(BarEntry(0.toFloat(), floatArrayOf(Math.max(m1St.toFloat(), 0f))))
        values.add(BarEntry(0.toFloat(), (m2St.toDouble()).toFloat()))
        values.add(BarEntry(1.toFloat(), (m3St.toDouble()).toFloat()))
        values.add(BarEntry(2.toFloat(), (m4St.toDouble()).toFloat()))
        values.add(BarEntry(3.toFloat(), (m5St.toDouble()).toFloat()))
        values.add(BarEntry(4.toFloat(), (m6St.toDouble()).toFloat()))
        values.add(BarEntry(5.toFloat(), (m7St.toDouble()).toFloat()))
        values.add(BarEntry(6.toFloat(), (m8St.toDouble()).toFloat()))
        values.add(BarEntry(7.toFloat(), (m8St.toDouble()).toFloat()))
        val set1 = BarDataSet(values, SET_LABEL)

        set1.setColors(
            *intArrayOf(
                Color.parseColor("#479DBD")
            )
        )
        set1.stackLabels = arrayOf(STACK_1_LABEL)

        val dataSets: ArrayList<IBarDataSet> = ArrayList()
        dataSets.add(set1)


        val data = BarData(dataSets)
        data.setValueTextSize(8f);
        binding.fragmentStackedbarchartChart.setData(data);
        binding.fragmentStackedbarchartChart.invalidate()
        data.setValueTextColor(requireActivity().getColor(R.color.white))

    }

    fun setAnyalysisData() {

        var mTotalSale = db!!.getTotalSale()
        binding.txtSales.text =
            "" + Utils.getCurrencyFormate(requireActivity(), mTotalSale.toFloat())

        var mTotalInvoice = db!!.getTotalInvoice()
        binding.txtInvoice.text =
            "" + Utils.getCurrencyFormate(requireActivity(), mTotalInvoice.toFloat())

        var mTotalReturn = db!!.getTotalReturn()
        binding.txtReturn.text =
            "" + Utils.getCurrencyFormate(requireActivity(), mTotalReturn.toFloat())

        var mTotalExpense = db!!.getTotalExpense()
        binding.txtExpenses.text =
            "" + Utils.getCurrencyFormate(requireActivity(), mTotalExpense.toFloat())

        var mTotalCRSale = db!!.getTotalCreditSale()
        binding.txtDeposit.text =
            "" + Utils.getCurrencyFormate(requireActivity(), mTotalCRSale.toFloat())

        var mTotalCollection = db!!.getTotalCollection()
        binding.txtCollection.text =
            "" + Utils.getCurrencyFormate(requireActivity(), mTotalCollection.toFloat())

    }

    fun setTransactionData() {
        transactionList = ArrayList()
        feedList = ArrayList()

        transactionList = db!!.getAllTransactions()

        Collections.sort(
            transactionList
        ) { o1, o2 ->
            val format = SimpleDateFormat("dd-MM-yyyy")
            var mm: Date? = null
            var nn: Date? = null
            try {
                mm = format.parse(o1!!.tr_date_time)
                nn = format.parse(o2!!.tr_date_time)
            } catch (e: ParseException) {
                e.printStackTrace()
            }
            nn!!.compareTo(mm)
        }

//        Collections.sort(
//            transactionList
//        ) { o1, o2 ->
//            val format = SimpleDateFormat("yyyy-MM-dd hh:mm")
//            var mm: Date? = null
//            var nn: Date? = null
//            try {
//                mm = format.parse(o1!!.tr_date_time)
//                nn = format.parse(o2!!.tr_date_time)
//            } catch (e: ParseException) {
//                e.printStackTrace()
//            }
//            nn!!.compareTo(mm)
//        }

        for (i in 0 until transactionList.size) {
            val feed = Feed()

            var isCOntai = false

            when (transactionList[i].tr_type) {
                Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> {
                    isCOntai = true
                }

                Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> {
                    isCOntai = true
                }

                Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> {
                    isCOntai = true
                }

                Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> {
                    isCOntai = true
                }

                Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> {
                    isCOntai = true
                }

                Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> {
                    isCOntai = true
                }
            }

            if (isCOntai) {
                if (i == 0) {
                    val date = transactionList[i].tr_date_time!!.substring(0, 10)
                    val time = Utils.getStringDate(date)
                    feed.type = 1
                    feed.date = time
                    feedList.add(feed)
                    addFeedData(transactionList[i])
                } else {
                    val date = transactionList[i].tr_date_time!!.substring(0, 10)
                    val prdate = transactionList[(i - 1)].tr_date_time!!.substring(0, 10)
                    var isSame = false
                    isSame = prdate.equals(date, ignoreCase = true)
                    if (isSame) {
                        addFeedData(transactionList[i])
                    } else {
                        val mDate = transactionList[i].tr_date_time!!.substring(0, 10)
                        val time = Utils.getStringDate(mDate)
                        feed.type = 1
                        feed.date = time
                        feedList.add(feed)
                        addFeedData(transactionList[i])
                    }
                }
            }

        }
    }

    private fun addFeedData(mTransaction: Transaction) {
        val feed = Feed()
        feed.type = 2
        Log.e("Date", mTransaction.tr_date_time.toString())
        //val mDate = mTransaction.tr_date_time!!.substring(11, 16)
        val mDate = mTransaction.tr_date_time!!
        //val time = Utils.getStringDate(mDate)
        feed.desc = mDate
        feed.inv_type = mTransaction.tr_type
        when (mTransaction.tr_type) {
            Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> {
                feed.name = mTransaction.tr_customer_name
                feed.value = Utils.getCurrencyFormate2(
                    requireActivity(),
                    db!!.getCollectionAmoumt(mTransaction.tr_collection_id!!).toDouble()
                )
                feed.inv_no = "Collection No: " + mTransaction.tr_collection_id
            }

            Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> {
                feed.name = mTransaction.tr_customer_name
                feed.value = Utils.getCurrencyFormate2(
                    requireActivity(),
                    db!!.getInvoiceAmoumt(mTransaction.tr_invoice_id!!).toDouble()
                )
                feed.inv_no = "Invoice No: " + mTransaction.tr_invoice_id
            }

            Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> {
                feed.name = mTransaction.tr_customer_name
                feed.value = Utils.getCurrencyFormate2(
                    requireActivity(),
                    db!!.getInvoiceAmoumt(mTransaction.tr_invoice_id!!).toDouble()
                )
                feed.inv_no = "Invoice No: " + mTransaction.tr_invoice_id
            }

            Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> {
                feed.name = mTransaction.tr_customer_name
                feed.value = Utils.getCurrencyFormate2(
                    requireActivity(),
                    db!!.getInvoiceAmoumt(mTransaction.tr_invoice_id!!).toDouble()
                )
                feed.inv_no = "Sample Invoice No: " + mTransaction.tr_invoice_id
            }

            Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> {
                feed.name = mTransaction.tr_customer_name
                feed.value = Utils.getCurrencyFormate2(
                    requireActivity(),
                    db!!.getOrderAmoumt(mTransaction.tr_order_id!!).toDouble()
                )
                feed.inv_no = "Order No: " + mTransaction.tr_order_id
            }

            Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> {
                feed.name = mTransaction.tr_customer_name
                feed.value = Utils.getCurrencyFormate2(
                    requireActivity(),
                    db!!.getReturnAmoumt(mTransaction.tr_order_id!!).toDouble()
                )
                feed.inv_no = "Return No: " + mTransaction.tr_order_id
            }
        }
        feedList.add(feed)
    }

    private fun setSuccessRate(mRate: Int) {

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

    private fun setCompRate(mRate: Int) {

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

    private fun setRouteSuccessRate() {

        binding.txtCheckIn.text = mPreferenceManager!!.getString(AppConstants.CHECK_IN)
        binding.txtTime.text = mPreferenceManager!!.getString(AppConstants.CHECK_IN_TIME)

        try {
            var str_lat = Utils.fourDigit(
                mPreferenceManager!!.getString(AppConstants.CHECK_IN_LATITUDE)!!.toFloat()
            )
            var str_lng = Utils.fourDigit(
                mPreferenceManager!!.getString(AppConstants.CHECK_IN_LONGITUDE)!!.toFloat()
            )
            binding.txtLocation.text =
                str_lat.toString() + "\n" + str_lng.toString()

        } catch (e: Exception) {

        }


        var totalPlanned = db!!.getPlanCustomerTotalCount()//1 open visit customer
        var plannedVisit = db!!.getPlanOpenVisitCount("1")
        var closedVisit = db!!.getPlanCloseVisitCount("0")
        if (plannedVisit > totalPlanned) {
            plannedVisit = totalPlanned
        }
        var mPending = totalPlanned - plannedVisit - closedVisit

        var totalInvoice = db!!.getTotalSold()
        binding.txtSold.text = totalInvoice.toString()
        binding.txtTotalPlan.text = totalPlanned.toString()
        binding.txtPlanVisit.text = plannedVisit.toString()
        binding.txtPendingVisit.text = mPending.toString()
        binding.txtClosedVisit.text = closedVisit.toString()

        if (totalPlanned > 0) {
            var mProductRate = ((plannedVisit.toDouble() / totalPlanned.toDouble()) * 100)
            setCompRate(mProductRate.toInt())
        } else {
            setCompRate(0)
        }

        if (plannedVisit > 0) {
            var mSuccessRate = ((totalInvoice.toDouble() / plannedVisit.toDouble()) * 100)
            setSuccessRate(mSuccessRate.toInt())
        } else {
            setSuccessRate(0)
        }
    }

    fun setBrandData() {

        try {
            totalSales = db!!.getTotalSale()
        }catch (e:Exception){
            e.toString()
        }

        brandList = ArrayList()
        brandList = db!!.getAllBrand()


//        binding.chartBrand.setUsePercentValues(true);
//        binding.chartBrand.description.isEnabled = false;
//        binding.chartBrand.setExtraOffsets(15f, 10f, 5f, 5f);
//
//        binding.chartBrand.dragDecelerationFrictionCoef = 0.95f;
//
//        binding.chartBrand.setFitBars(true)
//        binding.chartBrand.animateY(5000)
//        binding.chartBrand.setHighlightPerTapEnabled(false);
//
//        // chart.setUnit(" €");
//        // chart.setDrawUnitsInChart(true);
//
//        binding.chartBrand.animateY(1400, Easing.EaseInOutQuad)
//        // chart.spin(2000, 0, 360);
//
//        // chart.spin(2000, 0, 360);
//        val l: Legend = binding.chartBrand.getLegend()
//        l.verticalAlignment = Legend.LegendVerticalAlignment.TOP
//        l.horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
//        l.orientation = Legend.LegendOrientation.VERTICAL
//        l.setDrawInside(false)
//        l.xEntrySpace = 7f
//        l.yEntrySpace = 0f
//        l.yOffset = 0f

        // entry label styling

        // entry label styling
//        binding.chartBrand.setEntryLabelColor(Color.WHITE)
//        // binding.chart.setEntryLabelTypeface(tfRegular)
//        binding.chartBrand.setDrawEntryLabels(false)
//        binding.chartBrand.setEntryLabelTextSize(0f)

        //setBrandData(100F)
        // setUpLineChart()
        try {
            setUpLineChart()
            setDataToLineChart()
        } catch (e: Exception) {
            e.toString()
        }
    }

    fun setChartData() {
        binding.chart.setUsePercentValues(true);
        binding.chart.getDescription().setEnabled(false);
        binding.chart.setExtraOffsets(15f, 10f, 5f, 5f);

        binding.chart.setDragDecelerationFrictionCoef(0.95f);

        //binding.chart.setCenterTextTypeface(tfLight);
        //binding.chart.setCenterText(generateCenterSpannableText());

        binding.chart.setDrawHoleEnabled(true);
        binding.chart.setHoleColor(Color.WHITE);

        binding.chart.setTransparentCircleColor(Color.WHITE);
        binding.chart.setTransparentCircleAlpha(110);

        binding.chart.setHoleRadius(58f);
        binding.chart.setTransparentCircleRadius(61f);

        binding.chart.setDrawCenterText(false);

        binding.chart.setRotationAngle(0F);
        // enable rotation of the chart by touch
        binding.chart.setRotationEnabled(false)
        binding.chart.setHighlightPerTapEnabled(false)

        // chart.setUnit(" €");
        // chart.setDrawUnitsInChart(true);

        // add a selection listener
        binding.chart.setOnChartValueSelectedListener(this)

        binding.chart.animateY(1400, Easing.EaseInOutQuad)
        // chart.spin(2000, 0, 360);

        // chart.spin(2000, 0, 360);
        val l: Legend = binding.chart.getLegend()
        l.verticalAlignment = Legend.LegendVerticalAlignment.TOP
        l.horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
        l.orientation = Legend.LegendOrientation.VERTICAL
        l.setDrawInside(false)
        l.xEntrySpace = 7f
        l.yEntrySpace = 0f
        l.yOffset = 0f

        // entry label styling
        binding.chart.setEntryLabelColor(Color.WHITE)
        // binding.chart.setEntryLabelTypeface(tfRegular)
        binding.chart.setDrawEntryLabels(false)
        binding.chart.setEntryLabelTextSize(0f)

        setData(3, 100F)
    }


    override fun onValueSelected(e: Entry?, h: Highlight?) {
        if (e == null) return;
        Log.i(
            "VAL SELECTED",
            "Value: " + e.getY() + ", index: " + h!!.getX() + ", DataSet index: " + h!!.getDataSetIndex()
        );
    }

    override fun onNothingSelected() {
        Log.i("PieChart", "nothing selected");
    }

    private fun setData(count: Int, range: Float) {
        val entries: ArrayList<PieEntry> = ArrayList()

        Log.e("visited", db!!.getOpenVisitCount("1").toString())
        Log.e("closed", db!!.getOpenVisitCount("0").toString())

        Log.e(
            "unvisited",
            (db!!.getPlanCustomerTotalCount() - db!!.getPlanOpenVisitCount("1")).toString()
        )
        entries.add(PieEntry(db!!.getOpenVisitCount("1").toFloat(), parties[0]))
        entries.add(PieEntry(db!!.getUnPlanOpenVisitCount("1").toFloat(), parties[1]))
        entries.add(PieEntry(db!!.getOpenVisitCount("0").toFloat(), parties[2]))
        val dataSet = PieDataSet(entries, "")
        dataSet.setDrawIcons(false)
        dataSet.sliceSpace = 3f
        dataSet.iconsOffset = MPPointF(0F, 40F)
        dataSet.selectionShift = 5f

        // add a lot of colors
        val colors: ArrayList<Int> = ArrayList()
        colors.add(Color.parseColor("#A0D063"))
        colors.add(Color.parseColor("#FF0F0F"))
        colors.add(Color.parseColor("#304099"))
        dataSet.colors = colors
        //dataSet.setSelectionShift(0f);
        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter())
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.WHITE)
        // data.setValueTypeface(tfLight)
        binding.chart.setData(data)

        // undo all highlights
        binding.chart.highlightValues(null)
        binding.chart.invalidate()
    }

    private fun setUpLineChart() {
        try {
            with(binding.chartBrand) {


                axisRight.isEnabled = false
                animateX(600, Easing.EaseInSine)

                description.isEnabled = false

                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.valueFormatter = MyAxisHourFormatter()
                xAxis.labelRotationAngle = 30f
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
        } catch (e: java.lang.Exception) {
            e.toString()
        }


    }

    var graph_lbel: String = ""
    private fun setDataToLineChart() {

        try {

            val weekOneSales = LineDataSet(week1(), graph_lbel)
            weekOneSales.lineWidth = 3f
            weekOneSales.valueTextSize = 12f
            weekOneSales.mode = LineDataSet.Mode.HORIZONTAL_BEZIER
            weekOneSales.color = ContextCompat.getColor(requireContext(), R.color.colorButton)
            weekOneSales.valueTextColor =
                ContextCompat.getColor(requireContext(), R.color.colorButton)
            weekOneSales.enableDashedLine(0F, 0F, 0F)

            val dataSet = ArrayList<ILineDataSet>()
            dataSet.add(weekOneSales)

            val lineData = LineData(dataSet)
            binding.chartBrand.data = lineData
            binding.chartBrand.data.isHighlightEnabled = true
            binding.chartBrand.setOnChartValueSelectedListener(this)


            binding.chartBrand.invalidate()
        } catch (e: java.lang.Exception) {
            e.toString()
        }
    }

    inner class MyAxisHourFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < brandList.size) {
                brandList[index].name
            } else {
                null
            }
        }
    }

    private fun week1(): ArrayList<Entry> {
        val sales = ArrayList<Entry>()

        for (mBrand in brandList.indices) {
            var mBrandSale = db!!.getTotalBrandSale(brandList[mBrand].brandId.toString())
            var mPerc = (mBrandSale / totalSales) * 100
            sales.add(Entry(mBrand.toFloat(), mBrandSale.toFloat()))
        }


        return sales
    }

    private fun setBrandData(range: Float) {
        val entries: ArrayList<BarEntry> = ArrayList()
        val colors: ArrayList<Int> = ArrayList()

        // NOTE: The order of the entries when being added to the entries array determines their position around the center of
        // the chart.
        //  Log.e("list",""+brandList[0].brandId+"  "+totalSales)


        /*   for (mBrand in brandList) {


               var mBrandSale = db!!.getTotalBrandSale(mBrand.brandId.toString())
               System.out.println("checkB-->"+mBrandSale)
               var mPerc = (mBrandSale / totalSales) * 100


               entries.add(BarEntry(mPerc.toFloat(), 100F))
   //            entries.add(
   //                BarEntry(
   //                    mPerc.toFloat(),
   //                    0F
   //                )
   //            )

   //            entries.add(
   //                PieEntry(
   //                    (Math.random() * range + range / 5).toFloat(),
   //                    mBrand.name
   //                )
   //            )
               colors.add(
                   Utils.getMaterialColor(
                       requireContext(), "300"
                   )
               )
           }
   */
        val dataSet = BarDataSet(entries, "Value")
        dataSet.setDrawIcons(false)
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS, 0)
        dataSet.iconsOffset = MPPointF(0F, 40F)


        // add a lot of colors
        dataSet.colors = colors
        //dataSet.setSelectionShift(0f);
        val data = BarData(dataSet)
        data.setValueFormatter(PercentFormatter())
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.WHITE)
        // data.setValueTypeface(tfLight)
        /* binding.chartBrand.data = data
         binding.chartBrand.animateY(5000)*/
//
//        // undo all highlights
//        binding.chartBrand.highlightValues(null)
//        binding.chartBrand.invalidate()
    }

    inner class FeedAdapter(
        val context: Context, var mList: ArrayList<Feed>
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        override fun getItemViewType(position: Int): Int {
            return mList[position].type
        }

        override fun onCreateViewHolder(
            parent: ViewGroup, viewType: Int
        ): RecyclerView.ViewHolder {

            if (viewType == 2) {
                return View1ViewHolder(
                    LayoutInflater.from(context)
                        .inflate(R.layout.row_item_feed_progress, parent, false)
                )
            }
            return View2ViewHolder(
                LayoutInflater.from(context).inflate(R.layout.row_feed_header, parent, false)
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (mList[position].type === 2) {
                (holder as View1ViewHolder).bind(position)
            } else {
                (holder as View2ViewHolder).bind(position)
            }
        }

        override fun getItemCount() = mList.size

        private inner class View1ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            var txtTime: TextView = itemView.findViewById(R.id.txtTime)
            var txtInvoiceNo: TextView = itemView.findViewById(R.id.txtInvoiceNo)
            var txtName: TextView = itemView.findViewById(R.id.txtName)
            var txtValue: TextView = itemView.findViewById(R.id.txtValue)
            var ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
            fun bind(position: Int) {
                val recyclerViewModel = mList[position]
                txtTime.text = recyclerViewModel.desc
                txtInvoiceNo.text = recyclerViewModel.inv_no
                txtName.text = recyclerViewModel.name
                txtValue.text = recyclerViewModel.value

                when (recyclerViewModel.inv_type) {
                    Constants.TRANSACTION_TYPES.TT_COLLECTION_REQUEST -> ivIcon.setImageResource(
                        R.drawable.icon_fan_shop_set
                    )

                    Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST -> ivIcon.setImageResource(
                        R.drawable.icon_fan_discount_sel
                    )

                    Constants.TRANSACTION_TYPES.TT_DIRECT_INVOICE_REQUEST -> ivIcon.setImageResource(
                        R.drawable.icon_fan_discount_sel
                    )

                    Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST -> ivIcon.setImageResource(
                        R.drawable.icon_fan_discount_sel
                    )

                    Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST -> ivIcon.setImageResource(
                        R.drawable.icon_fan_order_sel
                    )

                    Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST -> ivIcon.setImageResource(
                        R.drawable.icon_fan_discount_sel
                    )

                    else -> {
                    }
                }
            }
        }

        private inner class View2ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            var tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
            fun bind(position: Int) {
                val recyclerViewModel = mList[position]
                tvTitle.text = recyclerViewModel.date
            }
        }

    }

    private fun setUpRecycler() {
        binding.rvOperation.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvOperation.adapter = FeedAdapter(requireContext(), feedList!!)
    }

    /**
     * 申请SD卡的写权限
     */
    open fun checkPermission() {
        var hasSDPermmission = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val writePermission =
                requireActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            if (writePermission != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf<String>(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    100
                )
            } else {
                hasSDPermmission = true
            }
        } else {
            //android 6.0以下默认已经授予了sd卡权限
            hasSDPermmission = true
        }
        if (hasSDPermmission) {
            try {
                copyLicense()
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }
        Log.v(
            TAG,
            "android version: " + Build.VERSION.SDK_INT + ", hasSDPermmission = " + hasSDPermmission
        )
    }

    /**
     * 当apk包中的配置项targetSdkVersion大于28以后，已经不能随意往sdcard根目录下写文件了，只允许在sdcard的固定目录下写文件，这个固定目录可以
     * 通过Context.getExternalFilesDir()方法获取，得到的目录是"/storage/emulated/0/Android/data/应用程序包名/files"，
     * 另外"/storage/emulated/0"目录其实就是"/sdcard"目录，所以下面的操作就是将license文件写入这个目录下，只有在这个目录下SO库才能读取到
     * "/storage/emulated/0/Android/data/com.example.sodemo/files/license/efris_license.lic"
     * 这个目录中的"com.example.sodemo"就是我们这个程序的包名
     */
    @Throws(IOException::class)
    open fun copyLicense1() {
        val licenseDir: File? =
            requireActivity().getExternalFilesDir(LICENSE_DIR_NAME)
        val outFileName = File(licenseDir!!.absolutePath + "/" + LICENSE_FILE_NAME)
        if (outFileName.exists()) {
            //outFileName.delete();
            Log.d(TAG, "license file exists!")
            return
        }
        val myOutput: OutputStream = FileOutputStream(outFileName)
        val myInput: InputStream = requireActivity().getAssets().open(LICENSE_FILE_NAME)
        val buffer = ByteArray(1024)
        var length: Int
        while (myInput.read(buffer).also { length = it } > 0) {
            myOutput.write(buffer, 0, length)
        }
        Log.d(TAG, "copy license done " + outFileName.absoluteFile)
        myOutput.flush()
        myOutput.close()
        myInput.close()


    }


    /**
     * Copies license file from assets to app-private external storage.
     * No storage permission required (Android 10+ scoped storage).
     */
    open fun copyLicense() {
        try {
            val context = requireContext()

            val licenseDir = context.getExternalFilesDir(LICENSE_DIR_NAME)
                ?: throw IOException("External storage not available")

            if (!licenseDir.exists() && !licenseDir.mkdirs()) {
                throw IOException("Failed to create license directory")
            }

            val licenseFile = File(licenseDir, LICENSE_FILE_NAME)

            if (licenseFile.exists()) {
                Log.d(TAG, "License already exists: ${licenseFile.absolutePath}")
                return
            }

            context.assets.open(LICENSE_FILE_NAME).use { input ->
                FileOutputStream(licenseFile).use { output ->
                    input.copyTo(output)
                }
            }

            Log.d(TAG, "License copied successfully → ${licenseFile.absolutePath}")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to copy license", e)
        }
    }

    var new_version: String = ""
    private fun getCheckVersion() {

        Log.e("API CALL", "CheckVersion Call")
        var mWarehouse_id = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.VERSION_CHECK + mWarehouse_id

        ApiClient.getClient(requireContext()).getVersion(mURL)
            .enqueue(object : Callback<CheckVersionData> {
                override fun onResponse(
                    call: Call<CheckVersionData>,
                    response: Response<CheckVersionData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", Gson().toJson(response.body()!!.data))
                        try {
                            if (response.body()!!.status == 1) {
                                new_version = response.body()!!.data.get(0).current_app_version
                                mPreferenceManager!!.setString(
                                    AppConstants.APP_NEW_VERSION,
                                    new_version
                                )

                                if (new_version != BuildConfig.VERSION_NAME) {
                                    Utils.displayAlert(
                                        requireContext(),
                                        "You Are Using Old Version Of Application"
                                    )
                                }
                            }
                        } catch (e: Exception) {
                        }
                    }


                }

                override fun onFailure(call: Call<CheckVersionData>, error: Throwable) {
                    //  Utils.logData(requireContext(), "Order Type Failed")

                }
            })
    }

}