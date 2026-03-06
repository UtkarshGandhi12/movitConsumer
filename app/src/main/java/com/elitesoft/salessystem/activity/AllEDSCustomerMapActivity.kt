package com.elitesoft.salessystem.activity

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityAllCustomerMapBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.VisitedList
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.MapWrapperLayout
import com.elitesoft.salessystem.utils.OnInfoWindowElemTouchListener
import com.elitesoft.salessystem.utils.Utils
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.InfoWindowAdapter
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.URL


class AllEDSCustomerMapActivity : BaseActivity(), OnMapReadyCallback {

    lateinit var binding: ActivityAllCustomerMapBinding
    private var mMap: GoogleMap? = null
    var allCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var customerObj: CustomerData.Data? = null

    var reason: String = ""
    lateinit var edt_comment: EditText

    private var infoWindow: ViewGroup? = null
    private var infoTitle: TextView? = null
    private var infoSnippet: TextView? = null
    private var infoButton: Button? = null
    private var infoCloseButton: Button? = null
    private var infoButtonListener: OnInfoWindowElemTouchListener? = null
    private var infoButtonListenerClose: OnInfoWindowElemTouchListener? = null
    private var mMarker: Marker? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllCustomerMapBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Customer")
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment!!.getMapAsync(this)
        allCustomer = ArrayList()
        db = DatabaseHandler(applicationContext)
        allCustomer = db!!.getAllCustomer()
        System.out.println("cusM->"+allCustomer.size)

//        for ( item in allCustomer){
//            Log.e("latlngs",item.latitude)}




    }

    override fun onMapReady(googleMap: GoogleMap?) {
        mMap = googleMap
        db = DatabaseHandler(applicationContext)

        addMarkersToMap()

        //setInfo()
    }

    fun addMarkersToMap(){
        val latLngList = mutableListOf<LatLng>()
        allCustomer = db!!.getAllCustomer()




        allCustomer.forEachIndexed { index, item ->

//

//            Log.e("latlng",item.latitude.toString())
            var location = LatLng(
                if (item.latitude != null && item.latitude.isNotEmpty()) item.latitude.toDouble() else 0.0,
                if (item.longitude != null && item.longitude.isNotEmpty()) item.longitude.toDouble() else 0.0
            )
            System.out.println("pp--> "+item.customer_business_type)


            if (item.latitude != null && item.latitude.isNotEmpty() &&item.latitude.toDouble()!=0.0){

                 if(item.customer_business_type=="EDS") {

                    System.out.println("location--> "+item.latitude+","+item.longitude)
                    latLngList.add(location)
                     mMap!!.addMarker(
                         MarkerOptions().position(location)
                             .title(item.customerCode + " " + item.customerName)
                             .snippet(item.customerId.toString())
                     )


                }
               // latLngList.reverse()

                //  marker.showInfoWindow()
                mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 18f))
            }


            mMap!!.setOnMarkerClickListener { clickedMarker ->
                if (mPreferenceManager!!.getString(Constants.SALESMAN_ID) == clickedMarker.snippet.toString()) {

                } else {
                    shopDialog(clickedMarker)
                }
                true // Return true to indicate that we have handled the event
            }

            //Polyline



        }

/*

        // Move the camera to the first location
        if (latLngList.isNotEmpty()) {
            val firstLocation = latLngList.first()
            mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(firstLocation, 14f))
        }*/
    }

    fun resizeMarkerIcon(context: Context, resId: Int, width: Int, height: Int): BitmapDescriptor {
        val bitmap = BitmapFactory.decodeResource(context.resources, resId)
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, width, height, false)
        return BitmapDescriptorFactory.fromBitmap(scaledBitmap)
    }



    fun getPixelsFromDp(context: Context, dp: Int): Int {
        val scale: Float = context.getResources().getDisplayMetrics().density
        return (dp * scale + 0.5f).toInt()
    }

    private fun showBottomDialog(mCustomer: CustomerData.Data) {

        var bottomSheetDialog: BottomSheetDialog = BottomSheetDialog(this@AllEDSCustomerMapActivity)
        bottomSheetDialog.setContentView(R.layout.bottom_customer_item_popup)

        val btnSale = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnSale)
        val btnOrder = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnOrder)
        val btnDelivery = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnDelivery)
        val btnCollection = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnCollection)
        val btnReturn = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnReturn)
        val btnExchange = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnExchange)
        val btnComplaint = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnComplain)
        val btnSurvey = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnSurvey)


        var allItemList: ArrayList<ItemData.Data> = ArrayList()
        allItemList = db!!.getAllVanStockSaleItem()

        if (allItemList.isEmpty()) {
            btnSale!!.alpha = 0.5f
            btnSale.isClickable = false
            btnSale.isEnabled = false

            btnCollection!!.alpha = 0.5f
            btnCollection.isClickable = false
            btnCollection.isEnabled = false

            btnDelivery!!.alpha = 0.5f
            btnDelivery.isClickable = false
            btnDelivery.isEnabled = false
            btnExchange!!.alpha = 0.5f
            btnExchange.isClickable = false
            btnExchange.isEnabled = false

        }

        btnSale!!.setOnClickListener {
            startActivity(
                Intent(applicationContext, InvoiceListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnOrder!!.setOnClickListener {
            applicationContext.startActivity(
                Intent(applicationContext, OrderListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnDelivery!!.setOnClickListener {
            applicationContext.startActivity(
                Intent(applicationContext, DeliveryListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnCollection!!.setOnClickListener {
            applicationContext.startActivity(
                Intent(applicationContext, CollectionListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnReturn!!.setOnClickListener {
            applicationContext.startActivity(
                Intent(applicationContext, ReturnListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnExchange!!.setOnClickListener {

        }

        btnComplaint!!.setOnClickListener {

        }

        btnSurvey!!.setOnClickListener {
            applicationContext.startActivity(
                Intent(applicationContext, SurveyListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun shopDialog(mCustomer: Marker) {
        val mCustomSpaceDialog: Dialog
        try {
            mCustomSpaceDialog = Dialog(this)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.shop_popup_view_map)
            //  Log.e("visit customer", Gson().toJson(mCustomer))

            mCustomSpaceDialog.findViewById<TextView>(R.id.txtCustomerName).setText(mCustomer.title)

            mCustomSpaceDialog.findViewById<View>(R.id.rl_open).setOnClickListener {

                mCustomSpaceDialog.dismiss()
                setData(mCustomer.title, "open", mCustomer.snippet)


            }

            mCustomSpaceDialog.findViewById<View>(R.id.rl_close).setOnClickListener {

                mCustomSpaceDialog.dismiss()
                shopCloseDialog(mCustomer.title, "close", mCustomer.snippet)

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun shopCloseDialog(mCustomer: String, isOpen: String, uespass: String) {
        val mCustomSpaceDialog: Dialog
        try {


            mCustomSpaceDialog = Dialog(this)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.close_popup_view)

            edt_comment = mCustomSpaceDialog.findViewById(R.id.edt_comment) as EditText

            val splitString = mCustomer.split(" ")
            val firstPart = splitString[0] // Get the first part
            customerObj = db!!.getCustomerDetail(firstPart!!)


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

    private fun setData(mCustomer: String, isOpen: String, snippet: String) {

        var visitedId = Utils.getVisitNo(snippet)

        val splitString = mCustomer.split(" ")
        val firstPart = splitString[0] // Get the first part
        customerObj = db!!.getCustomerDetail(firstPart!!)
        val mVisited = VisitedList()
        mVisited.customerId = snippet
        mVisited.customerCode = customerObj!!.customerCode
        mVisited.routeId = customerObj!!.route_id
        mVisited.salesmanId = mPreferenceManager!!.getUserId()
        mVisited.regionId = customerObj!!.region_id
        mVisited.subRegionId = customerObj!!.sub_region_id
        mVisited.checkInTime = Utils.getCurrentTime()
        mVisited.checkOutime = Utils.getCurrentTime()
        mVisited.shopOpen = if (isOpen.equals("open")) "1" else "0"
        mVisited.usedPass = "0"
        mVisited.planVisit = "1"
        mVisited.latitude = AppConstants.Latitude
        mVisited.longitude = AppConstants.Longitude
        mVisited.visitedOffId = visitedId
        mVisited.reason = ""
        db!!.insertVisitedCustomer(mVisited, if (isOpen.equals("open")) "open" else "close")

        if (isOpen.equals("open")) {
            startActivity(
                Intent(this, CustomerDetailActivity::class.java)
                    .putExtra("customer_code", firstPart)
                    .putExtra("visitedId", visitedId)
            )
//            showBottomDialog(mCustomer)
        }//1026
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


    private fun decodePolyline(encoded: String): List<LatLng> {
        val poly = mutableListOf<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].toInt() - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else (result shr 1)
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].toInt() - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else (result shr 1)
            lng += dlng

            val latLng = LatLng((lat.toDouble() / 1E5), (lng.toDouble() / 1E5))
            poly.add(latLng)
        }
        return poly
    }
}