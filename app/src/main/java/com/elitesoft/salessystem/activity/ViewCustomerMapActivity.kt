package com.elitesoft.salessystem.activity

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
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
import com.elitesoft.salessystem.utils.MapWrapperLayout
import com.elitesoft.salessystem.utils.OnInfoWindowElemTouchListener
import com.elitesoft.salessystem.utils.Utils
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.InfoWindowAdapter
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson


class ViewCustomerMapActivity : BaseActivity() , OnMapReadyCallback{

    lateinit var binding: ActivityAllCustomerMapBinding
    private var mMap: GoogleMap? = null
    var allCustomer:CustomerData.Data ? =null

    private var infoWindow: ViewGroup? = null
    private var infoTitle: TextView? = null
    private var infoSnippet: TextView? = null
    private var infoButton: Button? = null
    private var infoCloseButton: Button? = null
    private var infoButtonListener: OnInfoWindowElemTouchListener? = null
    private var infoButtonListenerClose: OnInfoWindowElemTouchListener? = null
    private  var mMarker : Marker ?= null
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
        var id = intent.getIntExtra("mCus",0)
        db = DatabaseHandler(applicationContext)


        for (mCus in db!!.getAllCustomer()!!) {
            if (mCus.customerId == id) {
                allCustomer = mCus
            }
        }
//        for ( item in allCustomer){
//            Log.e("latlngs",item.latitude)}


        }

    override fun onMapReady(googleMap: GoogleMap?) {
        mMap = googleMap
        db = DatabaseHandler(applicationContext)




//            Log.e("latlng",allCustomer!!.latitude.toString())
//            var location = LatLng(
//              if (  allCustomer!!.latitude != null && allCustomer!!.latitude.isNotEmpty() ) allCustomer!!.latitude.toDouble() else 0.0,
//              if (  allCustomer!!.longitude != null && allCustomer!!.longitude.isNotEmpty()) allCustomer!!.longitude.toDouble() else 0.0)


//        var marker =     mMap!!.addMarker(MarkerOptions().position(location)
//            .title(allCustomer!!.customerCode+" "+allCustomer!!.customerName)
//        )
//            marker.showInfoWindow()
        //    mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 24f))


        setInfo()
    }

    private fun setInfo() {



        val mapWrapperLayout: MapWrapperLayout =
            findViewById<View>(R.id.map_relative_layout) as MapWrapperLayout

        // MapWrapperLayout initialization
        // 39 - default marker height
        // 20 - offset between the default InfoWindow bottom edge and it's content bottom edge

        // MapWrapperLayout initialization
        // 39 - default marker height
        // 20 - offset between the default InfoWindow bottom edge and it's content bottom edge
        mapWrapperLayout.init(mMap, getPixelsFromDp(this, 39 + 20))

        // We want to reuse the info window for all the markers,
        // so let's create only one class member instance

        // We want to reuse the info window for all the markers,
        // so let's create only one class member instance
        this.infoWindow = layoutInflater.inflate(R.layout.infowindow_customer, null) as ViewGroup
        this.infoTitle = infoWindow!!.findViewById(R.id.title) as TextView
        this.infoSnippet = infoWindow!!.findViewById(R.id.snippet) as TextView
        this.infoButton = infoWindow!!.findViewById(R.id.button) as Button
        this.infoCloseButton = infoWindow!!.findViewById(R.id.button2) as Button
        infoSnippet!!.visibility = View.GONE
        // Setting custom OnTouchListener which deals with the pressed state
        // so it shows up

        // Setting custom OnTouchListener which deals with the pressed state
        // so it shows up
        this.infoButtonListener = object : OnInfoWindowElemTouchListener(
            infoButton,
            resources.getDrawable(R.drawable.bg_bottom_rect_blue_round),
            resources.getDrawable(R.drawable.bg_bottom_rect_blue_round)
        ) {
            override fun onClickConfirmed(v: View?, marker: Marker) {
                // Here we can perform some action triggered after clicking the button
                mMarker = marker

                var mCustomer: CustomerData.Data? = null


                mCustomer = allCustomer
//                shopDialog(mCustomer!!,"open",0)
                var uespass =     Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                )
                if (!uespass){
//                    showPasswordDialog(mCustomer!!,"open",uespass)
                    return
                }

                setData(mCustomer!!,"open",uespass)

            }
        }
      this.infoButtonListenerClose = object : OnInfoWindowElemTouchListener(
          infoCloseButton,
            resources.getDrawable(R.drawable.bg_bottom_rect_blue_round),
            resources.getDrawable(R.drawable.bg_bottom_rect_blue_round)
        ) {
            override fun onClickConfirmed(v: View?, marker: Marker) {
                // Here we can perform some action triggered after clicking the button
                mMarker = marker
                var mCustomer: CustomerData.Data? = null


                mCustomer = allCustomer
                var uespass =     Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
//                    LatLng(25.0000,72.000)
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                )
                if (!uespass){
//                    showPasswordDialog(mCustomer!!,"close",uespass)
                    return
                }
                setData(mCustomer!!,"close",uespass)
            }
        }
        infoButton!!.setOnTouchListener(infoButtonListener)
        infoCloseButton!!.setOnTouchListener(infoButtonListenerClose)


        mMap!!.setInfoWindowAdapter(object : InfoWindowAdapter {
            override fun getInfoWindow(marker: Marker): View? {
                return null
            }

            override fun getInfoContents(marker: Marker): View {
                // Setting up the infoWindow with current's marker info
                infoTitle!!.setText(marker.title)
                infoSnippet!!.setText(marker.snippet)
                infoButtonListener!!.setMarker(marker)
                infoButtonListenerClose!!.setMarker(marker)

                // We must call this to set the current marker and infoWindow references
                // to the MapWrapperLayout
                mapWrapperLayout.setMarkerWithInfoWindow(marker, infoWindow)
                return infoWindow!!
            }
        })
    }

    fun getPixelsFromDp(context: Context, dp: Int): Int {
        val scale: Float = context.getResources().getDisplayMetrics().density
        return (dp * scale + 0.5f).toInt()
    }

    private fun showBottomDialog(mCustomer: CustomerData.Data) {

        var bottomSheetDialog: BottomSheetDialog = BottomSheetDialog(this@ViewCustomerMapActivity)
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
            btnSale!!.isClickable = false
            btnSale!!.isEnabled = false

            btnCollection!!.alpha = 0.5f
            btnCollection!!.isClickable = false
            btnCollection!!.isEnabled = false

            btnDelivery!!.alpha = 0.5f
            btnDelivery!!.isClickable = false
            btnDelivery!!.isEnabled = false

            btnExchange!!.alpha = 0.5f
            btnExchange!!.isClickable = false
            btnExchange!!.isEnabled = false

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

    private fun shopDialog(mCustomer: CustomerData.Data, isOpen: String,isVisited: Int) {
        val mCustomSpaceDialog: Dialog
        try {
            mCustomSpaceDialog = Dialog(applicationContext)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.shop_popup_view)

            mCustomSpaceDialog.findViewById<View>(R.id.rl_close).setOnClickListener {

                var uespass =     Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
//                    LatLng(25.0000,72.000)
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                )
                if (!uespass){
//                    showPasswordDialog(mCustomer,isOpen,uespass)
                    mCustomSpaceDialog.dismiss()
                    return@setOnClickListener
                }
                mCustomSpaceDialog.dismiss()
                setData(mCustomer,isOpen,uespass)
            }

            mCustomSpaceDialog.findViewById<View>(R.id.rl_open).setOnClickListener {
                var uespass =     Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                );
                if (!uespass){
//                    showPasswordDialog(mCustomer,isOpen,uespass)
                    mCustomSpaceDialog.dismiss()
                    return@setOnClickListener
                }
                mCustomSpaceDialog.dismiss()

                setData(mCustomer,isOpen,uespass)


            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setData(mCustomer: CustomerData.Data, isOpen: String, uespass: Boolean) {
        val mVisited = VisitedList()
        mVisited.customerId = mCustomer.customerId.toString()
        mVisited.customerCode = mCustomer.customerCode
//        mVisited.routeId = mCustomer.route_id
        mVisited.salesmanId = mPreferenceManager!!.getUserId()
//        mVisited.regionId = mCustomer.region_id
//        mVisited.subRegionId = mCustomer.sub_region_id
        mVisited.checkInTime = Utils.getCurrentTime()
        mVisited.checkOutime = Utils.getCurrentTime()
        mVisited.shopOpen = if (isOpen.equals("open")) "1" else "0"
        mVisited.usedPass =if (uespass) "0" else "1"
//        mVisited.planVisit =if (mType.equals("Plan"))"1" else "0"
        mVisited.planVisit = "0"
        mVisited.latitude = AppConstants.Latitude
        mVisited.longitude = AppConstants.Longitude
        mVisited.visitedOffId = Utils.getVisitNo(mCustomer.customerId.toString())
        db!!.insertVisitedCustomer(mVisited,  if (isOpen.equals("open")) "open" else "close")

        if (isOpen.equals("open")){
            showBottomDialog(mCustomer)
        }else{
            mMarker!!.hideInfoWindow();
        }
        Log.e("visited", Gson().toJson(mVisited))
    }

//    private fun showPasswordDialog(mCustomer: CustomerData.Data, isOpen: String, uespass: Boolean) {
//
//        val mCustomSpaceDialog: Dialog
//        try {
//            mCustomSpaceDialog = Dialog(applicationContext)
//            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//            mCustomSpaceDialog.show()
//            mCustomSpaceDialog.setCancelable(true)
//            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
//            mCustomSpaceDialog.setContentView(R.layout.password_dialog)
//
//            mCustomSpaceDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {
//                var etpass  = mCustomSpaceDialog.findViewById<EditText>(R.id.edtPassword).text.toString()
//                Log.e("passs",etpass)
//
//                Log.e("passs",mPreferenceManager!!.getString(Constants.SALESMAN_PASSWORD).toString())
//                if (!etpass.equals(mPreferenceManager!!.getString(Constants.SALESMAN_PASSWORD).toString())){
//                    Toast.makeText(applicationContext,"Entered wrong Password",Toast.LENGTH_LONG).show()
//                    return@setOnClickListener
//                }
//
//                setData(mCustomer,isOpen,uespass)
//                mCustomSpaceDialog.dismiss()
//            }
//
//            mCustomSpaceDialog.findViewById<View>(R.id.btn_cancel).setOnClickListener {
//                mCustomSpaceDialog.dismiss()
//                mPreferenceManager!!.mySharedPreference.edit().clear()
//                mPreferenceManager!!.setIsLogin("false")
//                mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
//                db!!.clearDatabase()
//
//                startActivity(Intent(applicationContext, LoginActivity::class.java).apply {
//                    this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                })
//
//            finish()
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//
//    }
}