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


class ViewCustomerShopMapActivity : BaseActivity(), OnMapReadyCallback {

    lateinit var binding: ActivityAllCustomerMapBinding
    private var mMap: GoogleMap? = null
    var allCustomer: CustomerData.Data? = null

    var custLat: String = ""
    var custLong: String = ""
    var customerObj: CustomerData.Data? = null
    var customerCode: String? = null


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

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment!!.getMapAsync(this)
        var id = intent.getIntExtra("mCus", 0)
        db = DatabaseHandler(applicationContext)

        custLat = intent.getStringExtra("mCusLat").toString()
        custLong = intent.getStringExtra("mCusLong").toString()

        customerCode = intent.getStringExtra("customer_code")
        customerObj = db!!.getCustomerDetail(customerCode!!)

        if (custLat == "") {
            custLat = "0.0"
        }
        if (custLong == "") {
            custLong = "0.0"
        }
        try {
            setToolbarTitle(customerObj!!.customerName)
        } catch (e: Exception) {
            var name=intent.getStringExtra("customer_name")
            setToolbarTitle(name!!)
        }

    }

    override fun onMapReady(googleMap: GoogleMap?) {
        mMap = googleMap
        db = DatabaseHandler(applicationContext)


        val sydney = LatLng(custLat!!.toDouble(), custLong!!.toDouble())

        val marker = MarkerOptions().position(sydney).title("Customer location.")
        //set custom icon

        //add marker
        mMap!!.addMarker(marker)

        mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 16f))


//            Log.e("latlng",allCustomer!!.latitude.toString())
//            var location = LatLng(
//              if (  allCustomer!!.latitude != null && allCustomer!!.latitude.isNotEmpty() ) allCustomer!!.latitude.toDouble() else 0.0,
//              if (  allCustomer!!.longitude != null && allCustomer!!.longitude.isNotEmpty()) allCustomer!!.longitude.toDouble() else 0.0)


//        var marker =     mMap!!.addMarker(MarkerOptions().position(location)
//            .title(allCustomer!!.customerCode+" "+allCustomer!!.customerName)
//        )
//            marker.showInfoWindow()
        //    mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 24f))


    }


    fun getPixelsFromDp(context: Context, dp: Int): Int {
        val scale: Float = context.getResources().getDisplayMetrics().density
        return (dp * scale + 0.5f).toInt()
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