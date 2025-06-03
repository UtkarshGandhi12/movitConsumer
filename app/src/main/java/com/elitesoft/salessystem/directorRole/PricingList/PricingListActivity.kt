package com.elitesoft.salessystem.directorRole.PricingList

import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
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
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.managmentDashboard.RouteActivity
import com.elitesoft.salessystem.adapter.AdminRouteCustomerListAdapter
import com.elitesoft.salessystem.adapter.AdminRouteSalesmanListAdapter
import com.elitesoft.salessystem.adapter.AdminRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityAdminPricingListBinding
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCustomerBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.AdminCustomerListData
import com.elitesoft.salessystem.model.AdminPricingPlanData
import com.elitesoft.salessystem.model.AdminSalesmenListData
import com.elitesoft.salessystem.model.AdminVehicleListData
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.util.*


open class PricingListActivity : BaseActivity() {

    lateinit var binding: ActivityAdminPricingListBinding

    var arrDataRegion: ArrayList<RigionListData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var optionSelect_year: Int = 1
    var region_id = ""

    var arrDataRoute: ArrayList<RouteList> = ArrayList()

    var mAdapter: AdminRoutePricingPlanAdapter? = null

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""

    var customerList: ArrayList<AdminPricingPlanData.Data> = ArrayList()

    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminPricingListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Pricing Plan")
        //setNavigationView()

      //  showFilterButton()

        binding.layRoute.visibility = View.GONE
      /*  baseBinding.btnFilter.setOnClickListener {
            binding.layRoute.visibility = View.VISIBLE
        }*/
        mPreferenceManager = SharedPreferenceManager(this@PricingListActivity)

        db = DatabaseHandler(this@PricingListActivity)

        //getRigionList()
        //getAdminRigionList()
        callRouteCustomerList()

        binding.spRigionSelect.setOnClickListener {
            getRigion()
        }

        binding.spRouteSelect.setOnClickListener {
            // getRoutes("")
            if (region_id == "") {
                Toast.makeText(
                    this@PricingListActivity,
                    "Please Select Region.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                //getRoutes(region_id)
                getAdminRouteList()
            }
        }

        binding.layFromDate.setOnClickListener {
            showDilveryDialog(binding.textFromDate)
        }

        binding.layToDate.setOnClickListener {
            showDilveryDialog(binding.txtTodate)
        }

        binding.btnConfirm.setOnClickListener {
            binding.layRoute.visibility = View.GONE
            callRouteCustomerList()
        }


    }

    @SuppressLint("SetTextI18n")
    private fun showDilveryDialog(textDate: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textDate.text = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
                fromDates = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + "$year"
            },
            year,
            month,
            day
        )
        // dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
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


                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismisDialog()


                }
            })
    }

    //

    private fun callRouteCustomerList() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        binding.layRoute.visibility = View.GONE
        shoProgressDialog()

        val jObj = JsonObject()
        jObj.addProperty("user_id", mSalesmanId)

        System.out.println("RouteList-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRoutePriceList(jObj)
            .enqueue(object :
                Callback<AdminPricingPlanData> {
                override fun onResponse(
                    call: Call<AdminPricingPlanData>,
                    response: Response<AdminPricingPlanData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("reRoute", "onResponse: ${response.body()}")

                        var response = response.body()!!.data



                        customerList.clear()
                        for (day_graph in response) {
                            customerList.add(day_graph)
                        }

                    }
                    dismisDialog()

                    setUpRecycler()

                }

                override fun onFailure(call: Call<AdminPricingPlanData>, error: Throwable) {
                    // Fail to Post
                    dismisDialog()
                    setUpRecycler()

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


                }

                override fun onFailure(call: Call<RigionListData>, error: Throwable) {
                    // getAdminRouteList()
                    dismisDialog()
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
                            db!!.insertAdminRouteList(response.body()!!.data,region_id)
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

    private fun setUpRecycler() {
        /*  binding!!.rvMoving.isNestedScrollingEnabled = false
          binding!!.rvMoving.suppressLayout(true)*/
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@PricingListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = AdminRoutePricingPlanAdapter(this@PricingListActivity, customerList)

        binding!!.rvMoving.adapter = mAdapter


    }
}