package com.elitesoft.salessystem.fragment

import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.res.ColorStateList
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
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.DownloadingActivity
import com.elitesoft.salessystem.activity.managmentDashboard.RouteActivity
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.databinding.FragmentManagmentDashboardBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.OrderRouteGraphDailyData
import com.elitesoft.salessystem.model.OrderRouteGraphMonthData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.TotalOrderData
import com.elitesoft.salessystem.model.TotalOrderList
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.*


open class ManagmentOrderDashboardFragment : BaseActivity(), OnChartValueSelectedListener {

    lateinit var binding: FragmentManagmentDashboardBinding

    var regionNameList: ArrayList<String>? = ArrayList()
    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()


    var weeklyGraph: ArrayList<OrderRouteGraphWeekData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var DayGraph: ArrayList<OrderRouteGraphWeekData.Day> = ArrayList()

    /* var HourGraph: ArrayList<SalesGraphDailyData.Hour> = ArrayList()*/
    var HourGraph: ArrayList<OrderRouteGraphDailyData.Hour> = ArrayList()
    var monthGraph: ArrayList<OrderRouteGraphMonthData.Month> = ArrayList()
    var totalSales = 0.0
    var graph_Select = "0"
    var radio_selection = 0
    private var mDialog: Dialog? = null

    var region_id = ""


    var arrRouteWiseSales: ArrayList<TotalOrderList> = ArrayList()
    var arrRouteWiseDailySales: ArrayList<OrderRouteGraphDailyData.Data.TotalSalesDetails> =
        ArrayList()
    var arrRouteWiseWeekSales: ArrayList<OrderRouteGraphWeekData.Data.TotalSalesDetails> =
        ArrayList()
    var arrRouteWiseMonthSales: ArrayList<OrderRouteGraphMonthData.Data.TotalSalesDetails> =
        ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentManagmentDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Order Dashboard")
        setNavigationView()

        showFilterButton()

        binding.layRoute.visibility = View.GONE
        baseBinding.btnFilter.setOnClickListener {
            binding.layRoute.visibility = View.VISIBLE
        }
        mPreferenceManager = SharedPreferenceManager(this@ManagmentOrderDashboardFragment)

        db = DatabaseHandler(this@ManagmentOrderDashboardFragment)

        binding.tvGross.text="Gross Order"
        binding.tvNet.text="Net Order"

        binding.layRadioButton.visibility = View.VISIBLE
        // getRouteDailyGraph()
        getRigionList()
        binding.spRigionSelect.setOnClickListener {
            getRigion()
        }

        binding.spRouteSelect.setOnClickListener {
            if (region_id == "") {
                Toast.makeText(
                    this@ManagmentOrderDashboardFragment,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                getRoutes(region_id)
            }

        }

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            val text = if (R.id.rgYes == checkedId) "Yes" else "No"
            //Toast.makeText(applicationContext, text, Toast.LENGTH_SHORT).show()
            if (text == "Yes") {
                radio_selection = 1
                getRouteDailyGraph()
                /*  if (graph_Select == "1") {
                      getDailyGraph()
                  } else if (graph_Select == "2") {
                      getWeeklyGraph()
                  } else if (graph_Select == "3") {
                      getMonthGraph()
                  }*/

            } else {
                radio_selection = 2
                getRouteDailyGraphCancel()
            }
        }

        binding.layDaily.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
        binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)
        binding.layDaily.setOnClickListener {
            binding.layDaily.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layWeek.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.white))
            binding.lblWeek.setTextColor(getResources().getColor(R.color.black))
            binding.lblMonth.setTextColor(getResources().getColor(R.color.black))

            graph_Select = "1"
            route_select = 1
            getDailyGraph()
        }

        binding.layWeek.setOnClickListener {
            binding.layDaily.setBackgroundResource(R.drawable.bg_graph_rect_full)
            binding.layWeek.setBackgroundResource(R.drawable.bg_graph_button)
            binding.layMonthly.setBackgroundResource(R.drawable.bg_graph_rect_full)

            binding.lblDaily.setTextColor(getResources().getColor(R.color.black))
            binding.lblWeek.setTextColor(getResources().getColor(R.color.white))
            binding.lblMonth.setTextColor(getResources().getColor(R.color.black))
            graph_Select = "2"
            route_select = 2
            getWeeklyGraph()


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
            getMonthGraph()
        }


        binding.btnSync.setOnClickListener {
            db!!.clearGraph()
            val intent = Intent(this, DownloadingActivity::class.java)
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
        binding.routeNameText.text = mPreferenceManager!!.getUserInfo()!!.data.route_name
        binding.routeDescTv.text = mPreferenceManager!!.getUserInfo()!!.data.route_description

    }


    override fun onValueSelected(e: Entry?, h: Highlight?) {
        if (e == null) return;
        Log.i(
            "VAL SELECTED",
            "Value: " + e.getY() + ", index: " + h!!.getX() + ", DataSet index: " + h!!.getDataSetIndex()
        );
        /* var str_value=e.data
         binding.chartBrand.highlightValues(e.data);*/
        binding.chartBrand.setTouchEnabled(true)
        binding.chartBrand.setDrawMarkers(true)
        binding.chartBrand.highlightValue(h);
        /*var highligts= arrayOf(binding.chartBrand.data.dataSets.size)

          for (j in 0 until binding.chartBrand.data.dataSets.size) {
              val iDataSet: IDataSet<*> = binding.chartBrand.getData().getDataSets().get(j)
              for (i in (iDataSet as LineDataSet).values.indices) {
                  if ((iDataSet as LineDataSet).values[i].x == e.x) {
                      highligts[j] = Highlight(e.x, e.y, j)
                  }
              }
          }*/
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
                System.out.println("check-->" + region_id)

                getRoutes(region_id)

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
        i.putExtra("graph", graph_Select)
        startActivityForResult(i, 1);

    }

    lateinit var strObj: String
    lateinit var mList: ArrayList<String>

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

                graph_Select = data!!.getStringExtra("graph").toString()
                binding.spRouteSelect.text = str_name.toString()
                RouteData()


            }
        }
    }

    private fun RouteData() {
        binding.layRoute.visibility = View.GONE
        if (graph_Select == "1") {
            arrRouteWiseDailySales = ArrayList()
            arrRouteWiseDailySales.clear()

            var total: Double = 0.0
            var net_sale: Double = 0.0
            var discount: Double = 0.0
            var tax: Double = 0.0

            for (mTotal in mList) {
                arrRouteWiseDailySales =
                    db!!.getRouteDailyGraph(mTotal)
                for (arr in arrRouteWiseDailySales) {
                    total += arr.total.toDouble()
                    net_sale += arr.total_vat.toDouble()
                    discount += arr.total_discount.toDouble()
                    tax += arr.net_total_amount.toDouble()
                }

            }
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        total
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        net_sale.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        tax.toDouble()
                    )

            } catch (e: Exception) {
                binding.layGrossSale.text = "N/A"
                binding.layNetSale.text = "N/A"

                binding.txtDiscount.text = "N/A"

                binding.txtTax.text = "N/A"
            }

        } else if (graph_Select == "2") {
            arrRouteWiseWeekSales = ArrayList()
            arrRouteWiseWeekSales.clear()

            var total: Double = 0.0
            var net_sale: Double = 0.0
            var discount: Double = 0.0
            var tax: Double = 0.0

            for (mTotal in mList) {
                arrRouteWiseWeekSales = db!!.getRouteWeekGraph(mTotal)
                for (arr in arrRouteWiseWeekSales) {
                    total += arr.total.toDouble()
                    net_sale += arr.total_vat.toDouble()
                    discount += arr.total_discount.toDouble()
                    tax += arr.net_total_amount.toDouble()
                }

            }

            binding.layGrossSale.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    total
                )
            binding.layNetSale.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    net_sale.toDouble()
                )

            binding.txtDiscount.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    discount.toDouble()
                )

            binding.txtTax.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    tax.toDouble()
                )


        } else if (graph_Select == "3") {
            arrRouteWiseMonthSales = ArrayList()
            arrRouteWiseMonthSales.clear()


            var total: Double = 0.0
            var net_sale: Double = 0.0
            var discount: Double = 0.0
            var tax: Double = 0.0

            for (mTotal in mList) {
                arrRouteWiseMonthSales = db!!.getRouteMonthGraph(mTotal)
                for (arr in arrRouteWiseMonthSales) {
                    total += arr.total.toDouble()
                    net_sale += arr.total_vat.toDouble()
                    discount += arr.total_discount.toDouble()
                    tax += arr.net_total_amount.toDouble()
                }

            }

            binding.layGrossSale.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    total
                )
            binding.layNetSale.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    net_sale.toDouble()
                )

            binding.txtDiscount.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    discount.toDouble()
                )

            binding.txtTax.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    tax.toDouble()
                )

        } else {
            arrRouteWiseSales = ArrayList()
            arrRouteWiseSales.clear()

            var total: Double = 0.0
            var net_sale: Double = 0.0
            var discount: Double = 0.0
            var tax: Double = 0.0

            for (mTotal in mList) {
                arrRouteWiseSales = db!!.getTotalOrder(mTotal)
                for (arr in arrRouteWiseSales) {
                    total += arr.total!!.toDouble()
                    net_sale += arr.total_vat!!.toDouble()
                    discount += arr.total_discount!!.toDouble()
                    tax += arr.net_total_amount!!.toDouble()
                }

            }

            binding.layGrossSale.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    total
                )
            binding.layNetSale.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    net_sale.toDouble()
                )

            binding.txtDiscount.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    discount.toDouble()
                )

            binding.txtTax.text =
                Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                    this,
                    tax.toDouble()
                )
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

                arrRouteWiseSales = ArrayList()
                arrRouteWiseSales.clear()



                if (adapter.getItem(position) == "Select All") {
                    if (graph_Select == "1") {
                        var daily = db!!.getDailyGraph("OrderDaily")
                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    daily.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    daily.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    daily.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    daily.get(0).total_vat.toDouble()
                                )


                        } catch (e: Exception) {
                            binding.layGrossSale.text = "N/A"
                            binding.layNetSale.text = "N/A"

                            binding.txtDiscount.text = "N/A"

                            binding.txtTax.text = "N/A"
                        }
                    } else if (graph_Select == "2") {
                        var weeklyGraph = db!!.getWeeklyGraph("OrderWeek")
                        try {

                            binding.layGrossSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).total_vat.toDouble()
                                )


                        } catch (e: java.lang.Exception) {

                        }
                    } else if (graph_Select == "3") {
                        var weeklyGraph = db!!.getWeeklyGraph("OrderMonth")
                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    weeklyGraph.get(0).total_vat.toDouble()
                                )


                        } catch (e: Exception) {

                        }
                    }
                } else {

                    for (vendorlist in arrDataRoute!!) {
                        if (vendorlist.route_name.equals(adapter.getItem(position))) {
                            route_id = vendorlist.routeId!!.toInt()
                            break
                        }

                    }


                    if (route_select == 0) {
                        arrRouteWiseSales = ArrayList()
                        arrRouteWiseSales.clear()
                        arrRouteWiseSales = db!!.getTotalOrder(route_id.toString())
                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    arrRouteWiseSales.get(0).total!!.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    arrRouteWiseSales.get(0).net_total_amount!!.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    arrRouteWiseSales.get(0).total_discount!!.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                    this,
                                    arrRouteWiseSales.get(0).total_vat!!.toDouble()
                                )

                        } catch (e: Exception) {
                            binding.layGrossSale.text = "N/A"
                            binding.layNetSale.text = "N/A"

                            binding.txtDiscount.text = "N/A"

                            binding.txtTax.text = "N/A"
                        }

                    } else {

                        if (graph_Select == "1") {
                            arrRouteWiseDailySales = ArrayList()
                            arrRouteWiseDailySales.clear()

                            arrRouteWiseDailySales = db!!.getRouteDailyGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseDailySales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseDailySales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseDailySales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseDailySales.get(0).total_vat!!.toDouble()
                                    )

                            } catch (e: Exception) {
                                binding.layGrossSale.text = "N/A"
                                binding.layNetSale.text = "N/A"

                                binding.txtDiscount.text = "N/A"

                                binding.txtTax.text = "N/A"
                            }

                        } else if (graph_Select == "2") {
                            arrRouteWiseWeekSales = ArrayList()
                            arrRouteWiseWeekSales.clear()

                            arrRouteWiseWeekSales = db!!.getRouteWeekGraph(route_id.toString())


                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseWeekSales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseWeekSales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseWeekSales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseWeekSales.get(0).total_vat!!.toDouble()
                                    )

                            } catch (e: Exception) {
                                binding.layGrossSale.text = "N/A"
                                binding.layNetSale.text = "N/A"

                                binding.txtDiscount.text = "N/A"

                                binding.txtTax.text = "N/A"
                            }

                        } else if (graph_Select == "3") {
                            arrRouteWiseMonthSales = ArrayList()
                            arrRouteWiseMonthSales.clear()

                            arrRouteWiseMonthSales = db!!.getRouteMonthGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseMonthSales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseMonthSales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseMonthSales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(
                                        this,
                                        arrRouteWiseMonthSales.get(0).total_vat!!.toDouble()
                                    )

                            } catch (e: Exception) {
                                binding.layGrossSale.text = "N/A"
                                binding.layNetSale.text = "N/A"

                                binding.txtDiscount.text = "N/A"

                                binding.txtTax.text = "N/A"
                            }

                        }
                    }
                }
                // Dismiss dialog
                deleteDialog.dismiss()
            }

        deleteDialog.show()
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
                xAxis.valueFormatter = MyAxisHourFormatter()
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

    inner class MyAxisMonthFormatter : IndexAxisValueFormatter() {

        override fun getAxisLabel(value: Float, axis: AxisBase?): String? {
            val index = value.toInt()
            return if (index < monthGraph.size) {
                monthGraph[index].month_name
            } else {
                null
            }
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
        weekOneSales.color = ContextCompat.getColor(this, R.color.colorButton)
        weekOneSales.valueTextColor = ContextCompat.getColor(this, R.color.colorButton)
        weekOneSales.enableDashedLine(0F, 0F, 0F)

        val dataSet = ArrayList<ILineDataSet>()
        dataSet.add(weekOneSales)

        val lineData = LineData(dataSet)
        binding.chartBrand.data = lineData
        binding.chartBrand.data.isHighlightEnabled = true
        binding.chartBrand.setOnChartValueSelectedListener(this)



        binding.chartBrand.invalidate()
    }

    private fun week1(): ArrayList<Entry> {
        val sales = ArrayList<Entry>()
        if (graph_Select == "1") {
            for (in_week in HourGraph.indices) {
                sales.add(Entry(in_week.toFloat(), HourGraph[in_week].footer_total.toFloat()))
            }
        } else if (graph_Select == "2") {
            for (in_week in DayGraph.indices) {
                sales.add(Entry(in_week.toFloat(), DayGraph[in_week].footer_total.toFloat()))
            }
        } else {
            for (in_week in monthGraph.indices) {
                sales.add(Entry(in_week.toFloat(), monthGraph[in_week].footer_total.toFloat()))
            }
        }


        return sales
    }

    private fun getTotalOrderGraph() {

        var daily = db!!.getTotalGraph("TotalOrder")

        if (binding.spRouteSelect.text == "") {
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).total_vat.toDouble()
                    )


            } catch (e: Exception) {
                binding.layGrossSale.text = "N/A"
                binding.layNetSale.text = "N/A"

                binding.txtDiscount.text = "N/A"

                binding.txtTax.text = "N/A"
            }
        } else {
            RouteData()
        }

    }

    private fun getDailyGraph() {

        var daily = db!!.getDailyGraph("OrderDaily")
        var dailyGraph = db!!.getRouteDailyDataGraph("Daily")

        HourGraph.clear()

        for (hour_graph in dailyGraph) {
            HourGraph.add(hour_graph)
        }

        setUpLineChart()
        setDataToLineChart()


        if (binding.spRouteSelect.text == "") {
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        daily.get(0).total_vat.toDouble()
                    )


            } catch (e: Exception) {
                binding.layGrossSale.text = "N/A"
                binding.layNetSale.text = "N/A"

                binding.txtDiscount.text = "N/A"

                binding.txtTax.text = "N/A"
            }
        } else {
            RouteData()
        }

    }


    var mURL: String = ""

    private fun getWeeklyGraph() {

        Log.e("API CALL", "WEEK Call")

        var weeklyGraph = db!!.getWeeklyGraph("OrderWeek")
        var monthlyGraph = db!!.getRouteWeekDataGraph("Week")


        DayGraph.clear()

        for (day_graph in monthlyGraph) {
            DayGraph.add(day_graph)
        }
        setUpLineChart()
        setDataToLineChart()
        if (binding.spRouteSelect.text == "") {
            try {

                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).total_vat.toDouble()
                    )


            } catch (e: java.lang.Exception) {

            }
        } else {
            RouteData()
        }


    }

    private fun getMonthGraph() {

        Log.e("API CALL", "GRAPH Call")

        var weeklyGraph = db!!.getWeeklyGraph("OrderMonth")
        var monthlyGraph = db!!.getRouteMonthDataGraph("Month")
        monthGraph.clear()

        for (day_graph in monthlyGraph) {
            monthGraph.add(day_graph)
        }
        setUpLineChart()
        setDataToLineChart()
        if (binding.spRouteSelect.text == "") {
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(this) + " " + Utils.getCurrencyFormate2(
                        this,
                        weeklyGraph.get(0).total_vat.toDouble()
                    )


            } catch (e: Exception) {

            }
        } else {
            RouteData()
        }

    }

    private fun getRouteDailyGraph() {
        shoProgressDialog()

        if (graph_Select == "0") {

        } else {
            db!!.clearOrderGraphNew()
        }

        Log.e("API CALL", "RDAILY Call")

        var mURL = MyApplication.SALES_ROUTE_GRAPH_DAILY

        ApiClient.getClient(this).getRouteDailyGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphDailyData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphDailyData>,
                    response: Response<OrderRouteGraphDailyData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RoutedGraph rs")

                        if (response.body()!!.status == 1) {

                            db!!.insertRouteGraphDaily(
                                response.body()!!.hour,
                                response.body()!!.data,
                                response.body()!!.weeklydata
                            )

                        }
                    }
                    getRouteWeekGraph()

                }

                override fun onFailure(call: Call<OrderRouteGraphDailyData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteWeekGraph()
                }
            })
    }


    //Week

    private fun getRouteWeekGraph() {

        Log.e("API CALL", "RWeek Call")

        var mURL = MyApplication.ORDER_ROUTE_GRAPH_WEEKLY

        ApiClient.getClient(this).getRouteWeekGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphWeekData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphWeekData>,
                    response: Response<OrderRouteGraphWeekData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "OrderWeek rs")

                        if (response.body()!!.status == 1) {

                            db!!.insertRouteGraphWeek(
                                response.body()!!.day,
                                response.body()!!.data,
                                response.body()!!.weeklydata
                            )

                        }
                    }
                    getRouteMonthGraph()

                }

                override fun onFailure(call: Call<OrderRouteGraphWeekData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteMonthGraph()
                }
            })
    }


    private fun getRouteMonthGraph() {

        Log.e("API CALL", "RMonth Call")

        var mURL = MyApplication.ORDER_ROUTE_GRAPH_MONTHLY

        ApiClient.getClient(this).getRouteMonthGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphMonthData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthData>,
                    response: Response<OrderRouteGraphMonthData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "OrderMonth rs")

                        if (response.body()!!.status == 1) {
                            db!!.insertRouteGraphMonth(
                                response.body()!!.month,
                                response.body()!!.data,
                                response.body()!!.weeklydata
                            )

                        }
                    }
                    getTotalOrder()

                }

                override fun onFailure(call: Call<OrderRouteGraphMonthData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getTotalOrder()
                }
            })
    }

    private fun getTotalOrder() {

        Log.e("API CALL", "TotalOrder Call")

        var mURL = MyApplication.ROUTE_TOTAL_ORDER

        ApiClient.getClient(this).getTotalOrder(mURL)
            .enqueue(object : Callback<TotalOrderData> {
                override fun onResponse(
                    call: Call<TotalOrderData>,
                    response: Response<TotalOrderData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Order res")

                        if (response.body()!!.status == 1) {

                            db!!.insertTotalOrderRouteWise(
                                response.body()!!.data,
                                response.body()!!.final_Total
                            )

                        }
                    }
                    dismisDialog()

                    // launchScreen()
                    if (radio_selection == 1) {
                        if (graph_Select == "1") {
                            getDailyGraph()
                        } else if (graph_Select == "2") {
                            getWeeklyGraph()
                        } else if (graph_Select == "3") {
                            getMonthGraph()
                        } else {
                            getTotalOrderGraph()
                        }
                    } else {
                        //  getDailyGraph()
                        getTotalOrderGraph()
                    }

                }

                override fun onFailure(call: Call<TotalOrderData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    if (radio_selection == 1) {
                        /* if (graph_Select == "1") {
                             getDailyGraph()
                         } else if (graph_Select == "2") {
                             getWeeklyGraph()
                         } else if (graph_Select == "3") {
                             getMonthGraph()
                         }*/
                        getTotalOrderGraph()
                    } else {
                        // getDailyGraph()
                        getTotalOrderGraph()
                    }
                }
            })
    }

    private fun getRouteDailyGraphCancel() {
        shoProgressDialog()

        // db!!.clearOrderGraph()

        Log.e("API CALL", "RDAILY Call")

        var mURL = MyApplication.SALES_ROUTE_GRAPH_DAILY_CANCEL

        ApiClient.getClient(this).getRouteDailyGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphDailyData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphDailyData>,
                    response: Response<OrderRouteGraphDailyData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RoutedGraph rs")

                        if (response.body()!!.status == 1) {
                            if (response.body()!!.data.isEmpty()) {
                                binding.layGrossSale.text = "N/A"
                                binding.layNetSale.text = "N/A"

                                binding.txtDiscount.text = "N/A"

                                binding.txtTax.text = "N/A"

                            } else {
                                db!!.deleteWeekHeaderData("OrderDaily")
                                db!!.deleteWeekData("Daily")
                                db!!.deleteWeekRouteData("Daily")
                                db!!.insertRouteGraphDaily(
                                    HourGraph,
                                    response.body()!!.data,
                                    response.body()!!.weeklydata
                                )
                            }


                        }
                    }

                    getRouteWeekCancelGraph()


                }

                override fun onFailure(call: Call<OrderRouteGraphDailyData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteWeekCancelGraph()
                }
            })
    }

    private fun getRouteWeekCancelGraph() {

        Log.e("API CALL", "RWeek Call")

        var mURL = MyApplication.SALES_ROUTE_GRAPH_WEEK_CANCEL

        ApiClient.getClient(this).getRouteWeekGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphWeekData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphWeekData>,
                    response: Response<OrderRouteGraphWeekData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "OrderWeek rs")

                        if (response.body()!!.status == 1) {
                            if (response.body()!!.data.isEmpty()) {
                                binding.layGrossSale.text = "N/A"
                                binding.layNetSale.text = "N/A"
                                binding.txtDiscount.text = "N/A"
                                binding.txtTax.text = "N/A"
                            } else {
                                db!!.deleteWeekHeaderData("OrderWeek")
                                db!!.deleteWeekData("Week")
                                db!!.deleteWeekRouteData("Week")
                                db!!.insertRouteGraphWeek(
                                    DayGraph,
                                    response.body()!!.data,
                                    response.body()!!.weeklydata
                                )
                            }


                        }
                    }

                    getRouteMonthCancelGraph()

                }

                override fun onFailure(call: Call<OrderRouteGraphWeekData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteMonthCancelGraph()
                }
            })
    }

    private fun getRouteMonthCancelGraph() {

        Log.e("API CALL", "RMonth Call")

        var mURL = MyApplication.SALES_ROUTE_GRAPH_MONTH_CANCEL

        ApiClient.getClient(this).getRouteMonthGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphMonthData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthData>,
                    response: Response<OrderRouteGraphMonthData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "OrderMonth rs")

                        if (response.body()!!.status == 1) {

                            if (response.body()!!.data.isEmpty()) {
                                binding.layGrossSale.text = "N/A"
                                binding.layNetSale.text = "N/A"
                                binding.txtDiscount.text = "N/A"
                                binding.txtTax.text = "N/A"
                            } else {
                                db!!.deleteWeekHeaderData("OrderMonth")
                                db!!.deleteWeekData("Month")
                                db!!.deleteWeekRouteData("Month")
                                db!!.insertRouteGraphMonth(
                                    monthGraph,
                                    response.body()!!.data,
                                    response.body()!!.weeklydata
                                )
                            }

                        }
                    }
                    dismisDialog()
                    if (graph_Select == "1") {
                        getDailyGraph()
                    } else if (graph_Select == "2") {
                        getWeeklyGraph()
                    } else if (graph_Select == "3") {
                        getMonthGraph()
                    }

                }

                override fun onFailure(call: Call<OrderRouteGraphMonthData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    if (graph_Select == "1") {
                        getDailyGraph()
                    } else if (graph_Select == "2") {
                        getWeeklyGraph()
                    } else if (graph_Select == "3") {
                        getMonthGraph()
                    }
                }
            })
    }

    private fun getRigionList() {
        db!!.clearOrderGraph()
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
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    System.out.println("Error-->" + error.toString())
                    getRouteList()
                }
            })
    }

    private fun getRouteList() {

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
                    getRouteDailyGraph()
                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")

                    getRouteDailyGraph()
                }
            })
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
}