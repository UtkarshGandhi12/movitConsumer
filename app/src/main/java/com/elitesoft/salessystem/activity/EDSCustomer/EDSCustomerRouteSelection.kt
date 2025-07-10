package com.elitesoft.salessystem.activity.EDSCustomer

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityEdsRouteSelectionBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.EDSRouteData
import com.elitesoft.salessystem.model.VisitedList
import com.elitesoft.salessystem.model.WarehouseData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EDSCustomerRouteSelection : BaseActivity() {

    lateinit var binding: ActivityEdsRouteSelectionBinding

    var arrWarehouseData: ArrayList<WarehouseData.Data> = ArrayList()
    var arrRouteData: ArrayList<EDSRouteData.Data> = ArrayList()


    var arrWarehouse = arrayOfNulls<String>(0)
    var arrEdsRoute = arrayOfNulls<String>(0)
    private var builder: AlertDialog.Builder? = null
    var mWarehouseId = ""
    var mRouteId = ""
    private lateinit var scanner: GmsBarcodeScanner
    var allCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var cust_code: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEdsRouteSelectionBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        db = DatabaseHandler(this)

        init()
    }

    private fun init() {
        setToolbarTitle("Route Selection")
        hideAddButton()
        setNavigationView()
        getWarehouse()


        binding.lytWarehouse.setOnClickListener {
            builder = AlertDialog.Builder(this@EDSCustomerRouteSelection)
            builder!!.setTitle("Select Warehouse")
            builder!!.setItems(arrWarehouse,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtWarehouse.text =
                        arrWarehouseData[which].warehouse_code!!.toString() + " - " + arrWarehouseData.get(
                            which
                        ).warehouse_name
                    mWarehouseId = arrWarehouseData[which].id!!.toString()
                    getRoute(mWarehouseId)

                })

            val dialog = builder!!.create()
            dialog.show()
        }
        binding.lytRoute.setOnClickListener {
            builder = AlertDialog.Builder(this@EDSCustomerRouteSelection)
            builder!!.setTitle("Select Route")
            builder!!.setItems(arrEdsRoute,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtRoute.text =
                        arrRouteData[which].route_code!!.toString() + " - " + arrRouteData.get(
                            which
                        ).route_name
                    mRouteId = arrRouteData[which].id!!.toString()

                })

            val dialog = builder!!.create()
            dialog.show()
        }

        binding.btnSubmit.setOnClickListener {
            //getCustomerList()
            mPreferenceManager!!.setString(
                Constants.EDS_ROUTE_ID,
                mRouteId
            )
            mPreferenceManager!!.setString(
                Constants.EDS_WAREHOUSE_ID,
                mWarehouseId
            )

            startActivity(
                Intent(me, EDSDashboardActivity::class.java).putExtra("Type", "Customer")
                    .putExtra("RouteId", mRouteId)
            )

        }
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        scanner = GmsBarcodeScanning.getClient(this, options)

        binding.btnScanQr.setOnClickListener {
            startScanning()
        }

    }

    private fun startScanning() {
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val rawValue = barcode.rawValue
                // cust_code=rawValue.toString()
                cust_code = "CUS00155"

                var mCustomer: CustomerData.Data? = null

                for (mCus in allCustomer!!) {
                    if (mCus.customerCode == cust_code) {
                        mCustomer = mCus
                    }
                    if (mCustomer != null) {
                        /* startActivity(
                             Intent(this, EditEdsCustomerActivity::class.java)
                                 .putExtra("customer_code", mCustomer!!.customerCode)
                                 .putExtra("type", "Pending")
                         )*/

                        setData(mCustomer, "open", true)
                    } else {
                        Toast.makeText(this, "Route customer not found", Toast.LENGTH_SHORT).show()

                    }
                }
                /* var uespass = Utils.getDistance(
                     db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                     LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                 )

                 if (mCustomer != null) {
                     setData(mCustomer, "open", uespass)
                 }*/
                // Handle the scanned QR code data here
                // Toast.makeText(this, "Scanned: $rawValue", Toast.LENGTH_SHORT).show()

            }
            .addOnCanceledListener {
                Toast.makeText(this, "Scanning canceled", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Scanning failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getWarehouse() {
        arrWarehouseData.clear()
        arrWarehouseData = db!!.getEDSWarehouseList()
        arrWarehouse = arrayOfNulls<String>(0)
        arrWarehouse = arrayOfNulls<String>(arrWarehouseData.size)
        var i = 0
        if (arrWarehouseData.isNotEmpty()) {
            for (mExp in arrWarehouseData) {
                arrWarehouse[i] = mExp.warehouse_code + " - " + mExp.warehouse_name.toString()
                i++
            }
        }
    }

    private fun getRoute(mWarehouse: String) {
        arrRouteData.clear()
        arrRouteData = db!!.getEDSRouteList(mWarehouse)
        arrEdsRoute = arrayOfNulls<String>(0)
        arrEdsRoute = arrayOfNulls<String>(arrRouteData.size)
        var i = 0
        if (arrRouteData.isNotEmpty()) {
            for (mExp in arrRouteData) {
                arrEdsRoute[i] = mExp.route_code + " - " + mExp.route_name.toString()
                i++
            }
        }
    }

    private fun getCustomerList() {
        Utils.showOnlyProgressDialog(this)
        Log.e("insertcustomer", "CUstomer Call")

        var mURL = MyApplication.EDS_ROUTE_ALL_CUSTOMER_LIST + mRouteId
        System.out.println("URL--> " + mURL)

        try {

            ApiClient.getClient(this).getRouteCustomerList(mURL)
                .enqueue(object : Callback<CustomerData> {
                    override fun onResponse(
                        call: Call<CustomerData>, response: Response<CustomerData>,
                    ) {

                        Log.e("counstomer_res", response.toString())
                        Log.e("counstomer_res", response.body().toString())
                        if (response.body() != null) {

                            if (response.isSuccessful) {
                                db!!.deleteCustomer()
                                Log.e(
                                    "insertcustomer",
                                    response.body()
                                        .toString() + "/" + mRouteId
                                )
                                if (response.body()!!.status == 1) {
                                    db!!.insertCustomer(response.body()!!.data)
                                }
                            }
                        }


                        Utils.dismissDialog()
                        //All Cust Count
                        allCustomer = ArrayList()
                        allCustomer.clear()
                        allCustomer = db!!.getAllCustomer()

                        showAlertPrintDialog()

                    }

                    override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                        //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                        Utils.dismissDialog()
                        showAlertPrintDialog()
                        // getPlannedCustomerList()
                    }
                })

        } catch (e: Exception) {
            Log.e("counstomer_e", e.toString())

        }
    }

    private fun showAlertPrintDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("")
        builder.setMessage("Do you want to scan customer QR?")

        // Add the positive button
        builder.setPositiveButton("Yes") { dialog, which ->
            // Action for the OK button

            startScanning()

        }

        // Add the negative button
        builder.setNegativeButton("No") { dialog, which ->
            // Action for the Cancel button
            startActivity(
                Intent(me, EDSDashboardActivity::class.java).putExtra("Type", "Customer")
                    .putExtra("RouteId", mRouteId)
            )
            dialog.dismiss()
        }

        // Display the dialog
        val dialog: android.app.AlertDialog = builder.create()
        dialog.show()
    }


    private fun setData(mCustomer: CustomerData.Data, isOpen: String, uespass: Boolean) {
        var visitedId = Utils.getVisitNo(mCustomer.customerId.toString())
        val mVisited = VisitedList()
        mVisited.customerId = mCustomer.customerId.toString()
        mVisited.customerCode = mCustomer.customerCode
        mVisited.routeId = mCustomer.route_id
        mVisited.salesmanId = mPreferenceManager!!.getUserId()
        mVisited.regionId = mCustomer.region_id
        mVisited.subRegionId = mCustomer.sub_region_id
        mVisited.checkInTime = Utils.getCurrentTime()
        mVisited.checkOutime = Utils.getCurrentTime()
        mVisited.shopOpen = "1"
        mVisited.usedPass = "0"
        mVisited.planVisit = "1"
        mVisited.latitude = AppConstants.Latitude
        mVisited.longitude = AppConstants.Longitude
        mVisited.visitedOffId = visitedId
        mVisited.reason = ""
        db!!.insertVisitedCustomer(mVisited, if (isOpen.equals("open")) "open" else "close")


        startActivity(
            Intent(this, EDSCustomerDetailActivity::class.java)
                .putExtra("customer_code", mCustomer.customerCode)
                .putExtra("visitedId", visitedId)
        )
//            showBottomDialog(mCustomer)

        /*else {
            db!!.updateRoutePlanPost(visitedId!!, "0")
            val jObj = getVisitForPost()
            callPostVisitAPI(jObj!!)
            System.out.println("job-->"+jObj.toString())
        }*/
        Log.e("visited", Gson().toJson(mVisited))
        if (isOpen.equals("close")) {


            Handler().postDelayed({
                db!!.updateRoutePlanPost(visitedId!!, "0")
                val jObj = getVisitForPost()
                if (Utils.isNetworkAvailable(this)) {
                    callPostVisitAPI(jObj!!)
                }

            }, 4000)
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
                    sendBroadcast(intent)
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