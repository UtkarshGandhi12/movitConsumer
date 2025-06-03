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
import android.view.ViewGroup
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.DownloadingActivity
import com.elitesoft.salessystem.activity.managmentDashboard.RouteActivity
import com.elitesoft.salessystem.adapter.RouteAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.DialogSearchableRouteBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.databinding.FragmentManagmentDashboardBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.SalesGraphData
import com.elitesoft.salessystem.model.SalesGraphMonthData
import com.elitesoft.salessystem.model.TotalSalesData
import com.elitesoft.salessystem.model.TotalSalesList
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
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.*
import kotlin.collections.ArrayList


open class ManagmentDashboardFragment : Fragment(), OnChartValueSelectedListener {

    lateinit var binding: FragmentManagmentDashboardBinding
    private var mDialog: Dialog? = null

    var region_id = ""


    var db: DatabaseHandler? = null

    var mAdapter: RouteAdapter? = null

    var weeklyGraph: ArrayList<SalesGraphData.Data> = ArrayList()
    var DailyGraph: ArrayList<SalesGraphDailyData.Data> = ArrayList()
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()

    var DayGraph: ArrayList<SalesGraphData.Day> = ArrayList()
    var HourGraph: ArrayList<SalesGraphDailyData.Hour> = ArrayList()
    var monthGraph: ArrayList<SalesGraphMonthData.Month> = ArrayList()
    var totalSales = 0.0
    var mPreferenceManager: SharedPreferenceManager? = null
    var graph_Select = "0"

    var arrRouteWiseSales: ArrayList<TotalSalesList> = ArrayList()
    var routeNameList: ArrayList<String>? = ArrayList()

    var regionNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var route_select: Int = 0

    var arrRouteWiseDailySales: ArrayList<SalesGraphDailyData.SaleTotal.TotalSalesDetails> =
        ArrayList()
    var arrRouteWiseWeekSales: ArrayList<SalesGraphData.SaleTotal.TotalSalesDetails> =
        ArrayList()
    var arrRouteWiseMonthSales: ArrayList<SalesGraphMonthData.SaleTotal.TotalSalesDetails> =
        ArrayList()

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_managment_dashboard, container, false
        )

        db = DatabaseHandler(requireContext())
        mPreferenceManager = SharedPreferenceManager(requireContext())
        //getTotalSales()
        getRigionList()

        /* getDailyGraphApi()*/


        binding.spRouteSelect.setOnClickListener {
            if (region_id == "") {
                Toast.makeText(requireContext(), "Please Select Region.", Toast.LENGTH_LONG).show()
            } else {
                getRoutes(region_id)
            }

        }


        binding.spRigionSelect.setOnClickListener {
            getRigion()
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
            // getDailyGraphApi()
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

        binding.btnSync.visibility = View.GONE
        binding.btnSync.setOnClickListener {
            db!!.clearGraph()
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
        binding.routeNameText.text = mPreferenceManager!!.getUserInfo()!!.data.route_name
        binding.routeDescTv.text = mPreferenceManager!!.getUserInfo()!!.data.route_description

        return binding.root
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
        /* arrDataRegion = ArrayList()
         arrDataRegion.clear()
         arrDataRegion = db!!.getAllRegion()*/
        regionNameList!!.clear()
        for (routeData in arrDataRegion) {
            regionNameList!!.add(routeData.region_name!!)
        }
        getRegionSearch()

    }

    private fun getRegionSearch() {

        val factory = LayoutInflater.from(context)
        val bindingDialog: DialogSearchableSpinnerBinding =
            DataBindingUtil.inflate(
                factory,
                R.layout.dialog_searchable_spinner,
                null,
                false
            )

        val deleteDialogView: View = bindingDialog.root

        val deleteDialog: AlertDialog = AlertDialog.Builder(context).create()
        deleteDialog.setView(deleteDialogView)
        deleteDialog.setCancelable(false)

        val adapter = ArrayAdapter(
            requireContext(),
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

                arrRouteWiseSales = ArrayList()
                arrRouteWiseSales.clear()

                if (adapter.getItem(position) == "Select All") {
                    if (graph_Select == "1") {
                        var daily = db!!.getDailyGraph("Daily")

                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).total_vat.toDouble()
                                )

                        } catch (e: Exception) {
                            binding.layGrossSale.text = "N/A"
                            binding.layNetSale.text = "N/A"

                            binding.txtDiscount.text = "N/A"

                            binding.txtTax.text = "N/A"
                        }
                    } else if (graph_Select == "2") {
                        var weeklyGraph = db!!.getWeeklyGraph("Weekly")
                        try {

                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total_vat.toDouble()
                                )

                        } catch (e: java.lang.Exception) {

                        }
                    } else if (graph_Select == "3") {
                        var weeklyGraph = db!!.getWeeklyGraph("Monthly")
                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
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
                        arrRouteWiseSales = db!!.getTotalSales(route_id.toString())

                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    arrRouteWiseSales.get(0).total!!.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    arrRouteWiseSales.get(0).net_total_amount!!.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    arrRouteWiseSales.get(0).total_discount!!.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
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

                            arrRouteWiseDailySales =
                                db!!.getRouteDailySalesGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseDailySales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseDailySales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseDailySales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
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

                            arrRouteWiseWeekSales = db!!.getRouteWeekSalesGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseWeekSales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseWeekSales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseWeekSales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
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

                            arrRouteWiseMonthSales =
                                db!!.getRouteMonthSalesGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseMonthSales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseMonthSales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseMonthSales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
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

    private fun getRoutes(region_id: String) {
        arrDataRoute = ArrayList()
        arrDataRoute.clear()
        arrDataRoute = db!!.getAllRoutes(region_id)
        routeNameList!!.clear()
        routeNameList!!.add("Select All")
        for (routeData in arrDataRoute) {
            routeNameList!!.add(routeData.route_name!!)
        }

        val i = Intent(activity, RouteActivity::class.java)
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

        if (graph_Select == "1") {
            arrRouteWiseDailySales = ArrayList()
            arrRouteWiseDailySales.clear()

            var total: Double = 0.0
            var net_sale: Double = 0.0
            var discount: Double = 0.0
            var tax: Double = 0.0

            for (mTotal in mList) {
                arrRouteWiseDailySales =
                    db!!.getRouteDailySalesGraph(mTotal)
                for (arr in arrRouteWiseDailySales) {
                    total += arr.total.toDouble()
                    net_sale += arr.total_vat.toDouble()
                    discount += arr.total_discount.toDouble()
                    tax += arr.net_total_amount.toDouble()
                }

            }
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        total
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        net_sale.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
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
                arrRouteWiseWeekSales = db!!.getRouteWeekSalesGraph(mTotal)
                for (arr in arrRouteWiseWeekSales) {
                    total += arr.total.toDouble()
                    net_sale += arr.total_vat.toDouble()
                    discount += arr.total_discount.toDouble()
                    tax += arr.net_total_amount.toDouble()
                }

            }

            binding.layGrossSale.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    total
                )
            binding.layNetSale.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    net_sale.toDouble()
                )

            binding.txtDiscount.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    discount.toDouble()
                )

            binding.txtTax.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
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
                arrRouteWiseMonthSales = db!!.getRouteMonthSalesGraph(mTotal)
                for (arr in arrRouteWiseMonthSales) {
                    total += arr.total.toDouble()
                    net_sale += arr.total_vat.toDouble()
                    discount += arr.total_discount.toDouble()
                    tax += arr.net_total_amount.toDouble()
                }

            }

            binding.layGrossSale.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    total
                )
            binding.layNetSale.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    net_sale.toDouble()
                )

            binding.txtDiscount.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    discount.toDouble()
                )

            binding.txtTax.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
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
                arrRouteWiseSales = db!!.getTotalSales(mTotal)
                for (arr in arrRouteWiseSales) {
                    total += arr.total!!.toDouble()
                    net_sale += arr.total_vat!!.toDouble()
                    discount += arr.total_discount!!.toDouble()
                    tax += arr.net_total_amount!!.toDouble()
                }

            }

            binding.layGrossSale.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    total
                )
            binding.layNetSale.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    net_sale.toDouble()
                )

            binding.txtDiscount.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    discount.toDouble()
                )

            binding.txtTax.text =
                Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                    requireActivity(),
                    tax.toDouble()
                )
        }
    }

    private fun getRouteSearch() {

        val factory = LayoutInflater.from(context)
        val bindingDialog: DialogSearchableSpinnerBinding =
            DataBindingUtil.inflate(
                factory,
                R.layout.dialog_searchable_spinner,
                null,
                false
            )

        val deleteDialogView: View = bindingDialog.root

        val deleteDialog: AlertDialog = AlertDialog.Builder(context).create()
        deleteDialog.setView(deleteDialogView)
        deleteDialog.setCancelable(false)

        val adapter = ArrayAdapter(
            requireContext(),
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
                        var daily = db!!.getDailyGraph("Daily")

                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    daily.get(0).total_vat.toDouble()
                                )

                        } catch (e: Exception) {
                            binding.layGrossSale.text = "N/A"
                            binding.layNetSale.text = "N/A"

                            binding.txtDiscount.text = "N/A"

                            binding.txtTax.text = "N/A"
                        }
                    } else if (graph_Select == "2") {
                        var weeklyGraph = db!!.getWeeklyGraph("Weekly")
                        try {

                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total_vat.toDouble()
                                )

                        } catch (e: java.lang.Exception) {

                        }
                    } else if (graph_Select == "3") {
                        var weeklyGraph = db!!.getWeeklyGraph("Monthly")
                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).net_total_amount.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    weeklyGraph.get(0).total_discount.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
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
                        arrRouteWiseSales = db!!.getTotalSales(route_id.toString())

                        try {
                            binding.layGrossSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    arrRouteWiseSales.get(0).total!!.toDouble()
                                )
                            binding.layNetSale.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    arrRouteWiseSales.get(0).net_total_amount!!.toDouble()
                                )

                            binding.txtDiscount.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
                                    arrRouteWiseSales.get(0).total_discount!!.toDouble()
                                )

                            binding.txtTax.text =
                                Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                    requireActivity(),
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

                            arrRouteWiseDailySales =
                                db!!.getRouteDailySalesGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseDailySales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseDailySales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseDailySales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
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

                            arrRouteWiseWeekSales = db!!.getRouteWeekSalesGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseWeekSales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseWeekSales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseWeekSales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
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

                            arrRouteWiseMonthSales =
                                db!!.getRouteMonthSalesGraph(route_id.toString())

                            try {
                                binding.layGrossSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseMonthSales.get(0).total!!.toDouble()
                                    )
                                binding.layNetSale.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseMonthSales.get(0).net_total_amount!!.toDouble()
                                    )

                                binding.txtDiscount.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
                                        arrRouteWiseMonthSales.get(0).total_discount!!.toDouble()
                                    )

                                binding.txtTax.text =
                                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                                        requireActivity(),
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
        weekOneSales.color = ContextCompat.getColor(requireContext(), R.color.colorButton)
        weekOneSales.valueTextColor = ContextCompat.getColor(requireContext(), R.color.colorButton)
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

    private fun getTotalyGraph() {
        /* arrRouteWiseSales = ArrayList()
         arrRouteWiseSales.clear()
         arrRouteWiseSales = db!!.getTotalSalesData()*/

        var totalSales = db!!.getDailyGraph("TotalSales")

        if (binding.spRouteSelect.text == "") {
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        totalSales.get(0).total!!.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        totalSales.get(0).net_total_amount!!.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        totalSales.get(0).total_discount!!.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        totalSales.get(0).total_vat!!.toDouble()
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
        var daily = db!!.getDailyGraph("Daily")
        var dailyGraph = db!!.getDailyDataGraph()

        HourGraph.clear()

        for (hour_graph in dailyGraph) {
            HourGraph.add(hour_graph)
        }

        setUpLineChart()
        setDataToLineChart()

        if (binding.spRouteSelect.text == "") {
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        daily.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        daily.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        daily.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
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


        var monthlyGraph = db!!.getWeeklyDataGraph()
        DayGraph.clear()

        for (day_graph in monthlyGraph) {
            DayGraph.add(day_graph)
        }

        var weeklyGraph = db!!.getWeeklyGraph("Weekly")

        setUpLineChart()
        setDataToLineChart()

        if (binding.spRouteSelect.text == "") {
            try {

                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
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

        var monthlyGraph = db!!.getMonthlyDataGraph()
        monthGraph.clear()

        for (day_graph in monthlyGraph) {
            monthGraph.add(day_graph)
        }
        var weeklyGraph = db!!.getWeeklyGraph("Monthly")
        setUpLineChart()
        setDataToLineChart()

        if (binding.spRouteSelect.text == "") {
            try {
                binding.layGrossSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).total.toDouble()
                    )
                binding.layNetSale.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).net_total_amount.toDouble()
                    )

                binding.txtDiscount.text =
                    Utils.getCurrencyGraph(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).total_discount.toDouble()
                    )

                binding.txtTax.text =
                    Utils.getCurrency(requireActivity()) + " " + Utils.getCurrencyFormate2(
                        requireActivity(),
                        weeklyGraph.get(0).total_vat.toDouble()
                    )


            } catch (e: Exception) {

            }
        } else {
            RouteData()
        }


    }

    private fun getTotalSales() {

        shoProgressDialog()

        Log.e("API CALL", "TotalSales Call")

        var mURL = MyApplication.ROUTE_TOTAL_SALE

        ApiClient.getClient(requireContext()).getTotalSales(mURL)
            .enqueue(object : Callback<TotalSalesData> {
                override fun onResponse(
                    call: Call<TotalSalesData>,
                    response: Response<TotalSalesData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Total res")

                        if (response.body()!!.status == 1) {

                            db!!.insertTotalSaleRouteWise(
                                response.body()!!.data,
                                response.body()!!.final_Total
                            )

                        }
                    }
                    getDailyGraphApi()

                }

                override fun onFailure(call: Call<TotalSalesData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getDailyGraphApi()
                }
            })
    }

    private fun getDailyGraphApi() {

        Log.e("API CALL", "DAILY Call")

        var mURL = MyApplication.SALES_GRAPH_DAILY

        ApiClient.getClient(requireContext()).getDailyGrpahList(mURL)
            .enqueue(object : Callback<SalesGraphDailyData> {
                override fun onResponse(
                    call: Call<SalesGraphDailyData>,
                    response: Response<SalesGraphDailyData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Graph res")

                        if (response.body()!!.status == 1) {

                            db!!.insertGraphDailyType(
                                response.body()!!.hour,
                                response.body()!!.data,
                                response.body()!!.sale_total
                            )

                        }
                    }
                    getWeeklyGraphApi()

                }

                override fun onFailure(call: Call<SalesGraphDailyData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getWeeklyGraphApi()
                }
            })
    }

    private fun getWeeklyGraphApi() {

        Log.e("API CALL", "WEEK Call")

        var mURL = MyApplication.SALES_GRAPH_LIST

        ApiClient.getClient(requireContext()).getWeeklyGrpahList(mURL)
            .enqueue(object : Callback<SalesGraphData> {
                override fun onResponse(
                    call: Call<SalesGraphData>,
                    response: Response<SalesGraphData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "SAles")

                        if (response.body()!!.status == 1) {

                            db!!.insertGraphWeeklyType(
                                response.body()!!.day,
                                response.body()!!.data,
                                response.body()!!.sale_total
                            )

                        }
                    }
                    getMonthGraphApi()

                }

                override fun onFailure(call: Call<SalesGraphData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getMonthGraphApi()
                }
            })
    }

    private fun getMonthGraphApi() {

        Log.e("API CALL", "GRAPH Call")

        var mURL = MyApplication.SALES_GRAPH_MONTHLY

        ApiClient.getClient(requireContext()).getMonthGrpahList(mURL)
            .enqueue(object : Callback<SalesGraphMonthData> {
                override fun onResponse(
                    call: Call<SalesGraphMonthData>,
                    response: Response<SalesGraphMonthData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Graph res")
                        if (response.body()!!.status == 1) {
                            db!!.insertGraphMonthlyType(
                                response.body()!!.month,
                                response.body()!!.data,
                                response.body()!!.sale_total
                            )

                        }

                    }
                    dismisDialog()
                    getTotalyGraph()
                }

                override fun onFailure(call: Call<SalesGraphMonthData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()
                    getTotalyGraph()
                }
            })
    }

    private fun getRigionList() {
        db!!.clearGraphSales()
        shoProgressDialog()
        Log.e("API CALL", "Rigion List Call")

        var mURL = MyApplication.GRAPH_RIGION_LIST

        ApiClient.getClient(requireContext()).getRigionListData(mURL)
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
        BaseActivity.userInfo = mPreferenceManager!!.getUserInfo()

        var mURL = MyApplication.GRAPH_ROUTE_LIST

        ApiClient.getClient(requireContext()).getRouteListData(mURL)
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
                    getTotalSales()
                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")

                    getTotalSales()
                }
            })
    }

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

}