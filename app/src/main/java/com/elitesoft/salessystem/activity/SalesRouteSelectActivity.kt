package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SalesRouteSelectActivity : BaseActivity() {

    lateinit var binding: ActivitySelectionRouteBinding

    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var routeNameList: java.util.ArrayList<String>? = java.util.ArrayList()
    var region_id: String = ""
    var region_name: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectionRouteBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Route Selection")

        arrDataRoute.clear()
        arrDataRoute = db!!.getAllSalesRoutes()


        binding.spRouteSelect.setOnClickListener {
            getRoutes()

        }

        binding.btnConfirm.setOnClickListener {
            if (region_id == "") {
                Toast.makeText(
                    this@SalesRouteSelectActivity,
                    "Please Select Route.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                routeConfirm()


            }
        }


    }

    private fun getRoutes() {
        routeNameList!!.clear()
        for (routeData in arrDataRoute) {
            if (routeNameList!!.isNotEmpty()) {
                if (routeNameList!!.contains(routeData.route_name!!)) {

                } else {
                    routeNameList!!.add(routeData.route_name!!)
                }
            } else {
                routeNameList!!.add(routeData.route_name!!)
            }

        }
        getRoutesSearch()

    }

    private fun getRoutesSearch() {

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

        bindingDialog.editText.setHint("Select Route")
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
                region_id = ""
                for (select_id in arrDataRoute) {
                    if (adapter.getItem(position) == select_id.route_name) {
                        region_id = select_id.routeId.toString()
                        region_name = select_id.route_name.toString()
                    }
                }

                // Dismiss dialog
                deleteDialog.dismiss()
            }

        deleteDialog.show()
    }

    private fun callNextActivity() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        val jObj = JsonObject()

        jObj.addProperty("salesman_id", mSalesmanId.toString())
        jObj.addProperty("route_id", region_id)
        System.out.println("Growth-->" + jObj.toString())

        ApiClient.getClient(this)
            .getRouteSend(jObj)
            .enqueue(object :
                Callback<RoutePostData> {
                override fun onResponse(
                    call: Call<RoutePostData>,
                    response: Response<RoutePostData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")

                        if (response.body()!!.status == 1) {
                            mPreferenceManager!!.setString(
                                Constants.ROUTEID,
                                response.body()!!.data.id.toString()
                            )


                            mPreferenceManager!!.setString(
                                Constants.ROUTENAME,
                                response.body()!!.data.route_name.toString()
                            )

                            mPreferenceManager!!.setString(
                                Constants.ROUTEDESCRIPTION,
                                response.body()!!.data.route_description.toString()
                            )

                            mPreferenceManager!!.setString(
                                Constants.WAREHOUSE_ID,
                                response.body()!!.data.warehouse_id.toString()
                            )

                            mPreferenceManager!!.setString(
                                Constants.REGIONID,
                                response.body()!!.data.region_id.toString()
                            )

                            mPreferenceManager!!.setString(
                                Constants.SUB_REGIONID,
                                response.body()!!.data.sub_region_id.toString()
                            )

                            mPreferenceManager!!.setString(
                                Constants.DISTRIBUTORID,
                                response.body()!!.data.distibutor_id.toString()
                            )
                            startActivity(
                                Intent(
                                    this@SalesRouteSelectActivity,
                                    DownloadingActivity::class.java
                                )
                            )
                        } else {
                            logoutPopup()
                        }


                    }
                }

                override fun onFailure(call: Call<RoutePostData>, error: Throwable) {
                    // Fail to Post
                    System.out.println("error--> " + error.message)
                    logoutPopup()


                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
        mPreferenceManager!!.mySharedPreference.edit().clear()
        mPreferenceManager!!.setIsLogin("false")
        mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
        db!!.clearDatabase()
        db!!.deleteMenuItem()

        startActivity(
            Intent(
                this@SalesRouteSelectActivity,
                LoginActivity::class.java
            ).apply {
                this.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })

        finish()
    }

    private fun getLogout() {

        Log.e("API CALL", "RReason Call")

        var mURL = MyApplication.LOGOUT_DATA + mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        System.out.println("log--> " + mURL)

        ApiClient.getClient(this).getLogout(mURL)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RReason res")
                        mPreferenceManager!!.mySharedPreference.edit().clear()
                        mPreferenceManager!!.setIsLogin("false")
                        mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
                        db!!.clearDatabase()
                        db!!.deleteMenuItem()

                        startActivity(
                            Intent(
                                this@SalesRouteSelectActivity,
                                LoginActivity::class.java
                            ).apply {
                                this.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            })

                        finish()
                    }

                    //  getExpenseTypeList()
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    // getExpenseTypeList()
                    mPreferenceManager!!.mySharedPreference.edit().clear()
                    mPreferenceManager!!.setIsLogin("false")
                    mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
                    db!!.clearDatabase()
                    db!!.deleteMenuItem()
                    startActivity(
                        Intent(
                            this@SalesRouteSelectActivity,
                            LoginActivity::class.java
                        ).apply {
                            this.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })

                    finish()
                }
            })
    }

    private fun logoutPopup() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Logout?")
        builder.setMessage("This Route Already Assigned with Different Salesman")
        builder.setPositiveButton(
            "OK"
        ) { dialog, _ ->
            dialog.cancel()
            getLogout()

        }
        builder.show()
    }


    private fun routeConfirm() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Confirmation")
        builder.setMessage("Are you sure you want to go with this route")
        builder.setPositiveButton(
            "Yes"
        ) { dialog, _ ->
            dialog.cancel()
            callNextActivity()

        }

        builder.setNegativeButton(
            "No"
        ) { dialog, _ ->
            dialog.cancel()

        }
        builder.show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {

            android.R.id.home -> {
                mPreferenceManager!!.mySharedPreference.edit().clear()
                mPreferenceManager!!.setIsLogin("false")
                mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
                db!!.clearDatabase()
                db!!.deleteMenuItem()

                startActivity(
                    Intent(
                        this@SalesRouteSelectActivity,
                        LoginActivity::class.java
                    ).apply {
                        this.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })

                finish()


                return true
            }
        }
        return false
    }

}