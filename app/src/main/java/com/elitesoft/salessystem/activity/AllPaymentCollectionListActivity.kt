package com.elitesoft.salessystem.activity

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.SearchManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuItemCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.PaymentCollectiionAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityDeliveryListBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.OutstandingData
import com.elitesoft.salessystem.model.PaymentCollection
import com.elitesoft.salessystem.model.PaymentCollectionData
import com.elitesoft.salessystem.model.ShopCloseReasonData
import com.elitesoft.salessystem.model.VisitedList
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllPaymentCollectionListActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityDeliveryListBinding

    var allDelivery: ArrayList<PaymentCollection> = ArrayList()
    private var mAdapter: PaymentCollectiionAdapter? = null

    var customerObj: CustomerData.Data? = null

    var deliveryId = ""

    var imageDialogbinding: DialogCustImageBinding? = null

    var arrPaymentTerm: ArrayList<ShopCloseReasonData.Data> = ArrayList()
    var arrTerm = arrayOfNulls<String>(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeliveryListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()

    }

    private fun init() {
        setToolbarTitle("Payment & Collection List")
        setNavigationView()

        getShopCloseReason()

        binding.btnRefresh.setOnClickListener {
            getOutstandingList()
            //getPaymentCollection()

        }
    }

    private fun getData() {
        allDelivery.clear()
        allDelivery = db!!.getAllPaymentCollection()

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)
        mAdapter = PaymentCollectiionAdapter(this, allDelivery, db)

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }


    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_item, menu)
        val color: Int
        color = resources.getColor(R.color.colorWhite)


        val searchView: SearchView =
            MenuItemCompat.getActionView(menu!!.findItem(R.id.action_search)) as SearchView
        val searchManager = getSystemService(Context.SEARCH_SERVICE) as SearchManager
        searchView.setSearchableInfo(searchManager.getSearchableInfo(componentName))
        searchView.setIconifiedByDefault(true)
        val searchEditText =
            searchView.findViewById(androidx.appcompat.R.id.search_src_text) as EditText
        searchEditText.hint = "Search"

        searchEditText.setTextColor(color)
        searchEditText.setHintTextColor(color)

        val searchIcon =
            searchView.findViewById(androidx.appcompat.R.id.search_button) as ImageView
        searchIcon
            .setImageResource(R.drawable.ic_search)

        val searchClose =
            searchView.findViewById(androidx.appcompat.R.id.search_close_btn) as ImageView
        searchClose.imageTintList =
            ColorStateList.valueOf(color)
//        val closeButton: View? = searchView.findViewById(androidx.appcompat.R.id.search_close_btn)
//        closeButton?.setOnClickListener {
//            Log.e("close","closss"+itemsListTwo!!.size)
//
//
////            itemsList!!.clear()
////            itemsList!!.addAll(itemsListTwo!!)
////            Log.e("close",itemsList!!.size.toString()+"--"+Gson().toJson(itemsList))
////            setUpRecycler()
//            mAdapter!!.notifyDataSetChanged()
//            searchView.setQuery("", false)
//        }


        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(s: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(s: String?): Boolean {
                mAdapter!!.filter!!.filter(s)
                return false
            }
        })

        return super.onCreateOptionsMenu(menu)
    }

    private fun getOutstandingList() {
        showOnlyProgressDialog()
        Log.e("API CALL", "Outstanding Call")

        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
//        var mCustomer = db!!.getCustomerIdForOrder("mCustomerId")
//
//        var customerId = mCustomer!!.toString()

        var mURL = MyApplication.OUTSTANDING_LIST + mSalesmanId

        ApiClient.getClient(this).getOutstandingList(mURL)
            .enqueue(object : Callback<OutstandingData> {
                override fun onResponse(
                    call: Call<OutstandingData>,
                    response: Response<OutstandingData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", Gson().toJson(response.body()!!))
                        if (response.body()!!.status == 1) {
                            db!!.deleteOutstanding()
                            db!!.insertOutstanding(response.body()!!.data)
                        }
                    }

                    getPaymentCollection()

                }

                override fun onFailure(call: Call<OutstandingData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getPaymentCollection()
                }
            })
    }

    private fun getPaymentCollection() {
        // showOnlyProgressDialog()

        Log.e("API CALL", "PaymentCollection Call")

        var mURL = MyApplication.PAYMENT_COLLECTION + userInfo!!.data.route_id

        ApiClient.getClient(this).getPaymentCollection(mURL)
            .enqueue(object : Callback<PaymentCollectionData> {
                override fun onResponse(
                    call: Call<PaymentCollectionData>,
                    response: Response<PaymentCollectionData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("PayColl CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.clearPaymentList()
                            db!!.insertPaymentCollection(response.body()!!.data)

                        }

                    }
                    dismissDialog()
                    getData()
                }

                override fun onFailure(call: Call<PaymentCollectionData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismissDialog()
                }
            })
    }


    /**
     * Showing Alert Dialog with Settings option
     * Navigates user to app settings
     * NOTE: Keep proper title and message depending on your app
     */
    private fun showSettingsDialog() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Need Permissions")
        builder.setMessage(
            "This app needs permission to use this feature. You can grant them in app settings."
        )
        builder.setPositiveButton("GOTO SETTINGS") { dialog, which ->
            dialog.cancel()
            openSettings()
        }
        builder.setNegativeButton("Cancel") { dialog, which -> dialog.cancel() }
        builder.show()
    }

    // navigating user to app settings
    private fun openSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", packageName, null)
        intent.data = uri
        startActivityForResult(intent, 101)
    }


    @SuppressLint("SuspiciousIndentation")
    override fun onItemsClick(position: Int, tag: String) {
        var mData = allDelivery[getDeliveryPosition(tag)]
        customerObj = db!!.getCustomerDetail(mData!!.customer_code.toString())

        shopDialog(customerObj, 0)


    }

    fun getDeliveryPosition(mOrderNo: String): Int {
        var mPosition = 0

        for (mData in allDelivery!!) {
            if (mOrderNo == mData.customer_code) {
                mPosition = allDelivery.indexOf(mData)
                break
            }
        }
        return mPosition;
    }

    //Open Customer

    private fun shopDialog(mCustomer: CustomerData.Data?, isVisited: Int) {
        val mCustomSpaceDialog: Dialog
        try {
            mCustomSpaceDialog = Dialog(this@AllPaymentCollectionListActivity)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.shop_popup_view)
            Log.e("visit customer", Gson().toJson(mCustomer))
            mCustomSpaceDialog.findViewById<View>(R.id.rl_close).setOnClickListener {

                var uespass = Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
//                    LatLng(25.0000,72.000)
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                )
                /*  if (!uespass) {
                      showPasswordDialog(mCustomer, "close", uespass)
                      mCustomSpaceDialog.dismiss()
                      return@setOnClickListener
                  }*/
                mCustomSpaceDialog.dismiss()
                setData(mCustomer, "close", uespass)
            }

            mCustomSpaceDialog.findViewById<View>(R.id.rl_open).setOnClickListener {
                var uespass = Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                );
                /* if (!uespass) {
                     showPasswordDialog(mCustomer, "open", uespass)
                     mCustomSpaceDialog.dismiss()
                     return@setOnClickListener
                 }*/
                mCustomSpaceDialog.dismiss()

                setData(mCustomer, "open", uespass)


            }

            mCustomSpaceDialog.findViewById<View>(R.id.rl_close).setOnClickListener {
                var uespass = Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                );
                /* if (!uespass) {
                     showPasswordDialog(mCustomer, "close", uespass)
                     mCustomSpaceDialog.dismiss()
                     return@setOnClickListener
                 }*/
                mCustomSpaceDialog.dismiss()

                // setData(mCustomer, "close", uespass)
                shopCloseDialog(mCustomer, "close", uespass)

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var reason: String = ""
    lateinit var edt_comment: EditText
    lateinit var lytReason: LinearLayout
    lateinit var tvShopCloseReason: TextView
    var mPaymentTermId = ""
    private var builder: androidx.appcompat.app.AlertDialog.Builder? = null
    private fun shopCloseDialog(mCustomer: CustomerData.Data?, isOpen: String, uespass: Boolean) {
        val mCustomSpaceDialog: Dialog
        try {


            mCustomSpaceDialog = Dialog(this)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.close_popup_view)

            edt_comment = mCustomSpaceDialog.findViewById(R.id.edt_comment) as EditText
            lytReason = mCustomSpaceDialog.findViewById(R.id.lytShopclose) as LinearLayout
            tvShopCloseReason = mCustomSpaceDialog.findViewById(R.id.txtShopCloseReason) as TextView

            lytReason.setOnClickListener {
                builder =
                    androidx.appcompat.app.AlertDialog.Builder(this@AllPaymentCollectionListActivity)
                builder!!.setTitle("Select Shop Close Reason")
                builder!!.setItems(arrTerm,
                    DialogInterface.OnClickListener { dialog, which ->
                        tvShopCloseReason.text = arrPaymentTerm.get(which).resonName
                        mPaymentTermId = arrPaymentTerm.get(which).id!!.toString()
                        val selectedReason =
                            arrPaymentTerm[which].resonName.trim().replace("\u2060", "")
                        if (selectedReason.equals("Other", ignoreCase = true)) {
                            edt_comment.visibility = View.VISIBLE
                        } else {
                            edt_comment.visibility = View.GONE
                        }

                        /*  if(arrPaymentTerm.get(which).resonName.toString()=="Other"){
                              edt_comment.visibility=View.VISIBLE
                          }else{
                              edt_comment.visibility=View.GONE
                          }*/

                    })

                // create and show the alert dialog
                // create and show the alert dialog

                val dialog = builder!!.create()
                dialog.show()
            }

            mCustomSpaceDialog.findViewById<View>(R.id.btn_cancel).setOnClickListener {

                mCustomSpaceDialog.dismiss()
            }

            mCustomSpaceDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {
                reason = edt_comment.text.toString()
                setData(mCustomer, "close", uespass)
                mCustomSpaceDialog.dismiss()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getShopCloseReason() {
        arrPaymentTerm.clear()
        arrPaymentTerm = db!!.getAllShopCloseReason()
        arrTerm = arrayOfNulls<String>(arrPaymentTerm.size)
        //  arrTerm = arrayOfNulls<String>(0)
        var i = 0
        if (arrPaymentTerm.isNotEmpty()) {
            for (mExp in arrPaymentTerm) {
                arrTerm[i] = mExp.resonName.toString()
                i++
            }
        }
    }

    private fun setData(mCustomer: CustomerData.Data?, isOpen: String, uespass: Boolean) {

        try {
            var visitedId = Utils.getVisitNo(mCustomer!!.customerId.toString())
            val mVisited = VisitedList()
            mVisited.customerId = mCustomer!!.customerId.toString()
            mVisited.customerCode = mCustomer!!.customerCode
            mVisited.routeId = mCustomer.route_id
            mVisited.salesmanId = mPreferenceManager!!.getUserId()
            mVisited.regionId = mCustomer.region_id
            mVisited.subRegionId = mCustomer.sub_region_id
            mVisited.checkInTime = Utils.getCurrentTime()
            mVisited.checkOutime = Utils.getCurrentTime()
            mVisited.shopOpen = if (isOpen.equals("open")) "1" else "0"
            mVisited.usedPass = if (uespass) "0" else "1"
            /*  mVisited.planVisit = if (mType.equals("Plan")) "1" else "0"*/
            mVisited.planVisit = "1"
            mVisited.latitude = AppConstants.Latitude
            mVisited.longitude = AppConstants.Longitude
            mVisited.visitedOffId = visitedId
            mVisited.reason = reason
            db!!.insertVisitedCustomer(mVisited, if (isOpen.equals("open")) "open" else "close")

            Log.e("visited", Gson().toJson(mVisited))
            if (isOpen.equals("close")) {


                Handler().postDelayed({
                    db!!.updateRoutePlanPost(visitedId!!, "0")
                    val jObj = getVisitForPost()
                    callPostVisitAPI(jObj!!)

                }, 4000)
            }

            if (isOpen.equals("open")) {
                startActivity(
                    Intent(
                        this@AllPaymentCollectionListActivity,
                        CustomerDetailActivity::class.java
                    )
                        .putExtra("customer_code", mCustomer.customerCode)
                        .putExtra("visitedId", visitedId)
                )
//            showBottomDialog(mCustomer)
            }
        } catch (e: Exception) {
            Utils.displayAlert(
                this@AllPaymentCollectionListActivity,
                "This customer belongs to other route."
            )
        }


    }

    var mVisitId: String? = null

    private fun callPostVisitAPI(jObj: JsonObject) {
        Log.e("Visit Body", jObj.toString())
        ApiClient.getClient(this)
            .postVisit(
                jObj
            )
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Visit Body Response", response.body().toString())

                        if (response.body() != null) {
                            val planningId = response.body()!!.getAsJsonPrimitive("Planing_id")
                            if (planningId != null) {
                                mVisitId = planningId.asString
                                db!!.updateVisitPost(
                                    jObj["id"].asString, "1", mVisitId.toString()
                                )
                            }
                        }
                    }
                    Constants.isVisitSync = false
                    sendBroadcast(this@AllPaymentCollectionListActivity.intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    db!!.updateVisitPost(jObj["id"].asString, "2", "")
                    Constants.isVisitSync = false
                }
            })
    }

    private fun getVisitForPost(): JsonObject? {

        val jObj = JsonObject()
        val adapterSize = db!!.getPlanCustomerTotalCount()

        val mComplain = db!!.getPostCloseVisit()
        val orderNo =
            mComplain.visitedOffId // Replace with the order number you want to fetch status for
        var status: String? = null
        if (orderNo != null) {
            status = db!!.getStatusForOrder(orderNo).toString()
        }

        try {

            jObj.addProperty("total_planned_customer", "$adapterSize")
            jObj.addProperty("sold_customer", status)
            jObj.addProperty("customer_id", mComplain.customerId)
            jObj.addProperty("route_id", mComplain.routeId)
            jObj.addProperty("lat", mComplain.latitude)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("long", mComplain.longitude)
            jObj.addProperty("region_id", mComplain.regionId)
            jObj.addProperty("sub_region_id", mComplain.subRegionId)
            jObj.addProperty("check_in_time", mComplain.checkInTime)
            jObj.addProperty("check_out_time", mComplain.checkOutime)
            jObj.addProperty("shop_open", mComplain.shopOpen)
            jObj.addProperty("plan_visite", mComplain.planVisit)
            jObj.addProperty("used_pass ", mComplain.usedPass)
            jObj.addProperty("id", mComplain.visitedOffId)
            jObj.addProperty("reason", mComplain.reason)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }
}