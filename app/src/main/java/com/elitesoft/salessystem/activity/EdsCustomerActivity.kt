package com.elitesoft.salessystem.activity

import android.Manifest
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityAddEdsCustomerBinding
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.BackgroundSync
import com.elitesoft.salessystem.sync.SyncData
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.QrScannerActivity
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date

class EdsCustomerActivity : BaseActivity() {

    lateinit var binding: ActivityAddEdsCustomerBinding
    val syncDataInstance = SyncData()

    var bmpSign: Bitmap? = null
    var strDigitSign: File? = null
    var mCustomerNo: String = ""
    var arrPaymentTerm: ArrayList<PaymentTermData.Data> = ArrayList()
    var arrTredingData: ArrayList<EDSTredingData.Data> = ArrayList()
    var arrLanguageData: ArrayList<LanguageData.Data> = ArrayList()
    var arrCategoryData: ArrayList<CategoryData.Data> = ArrayList()
    var arrSubCategoryData: ArrayList<SubCategoryData.Data> = ArrayList()
    var arrWarehouseData: ArrayList<WarehouseData.Data> = ArrayList()
    var arrRouteData: ArrayList<EDSRouteData.Data> = ArrayList()

    var arrEfris = arrayOfNulls<String>(0)
    var arrTerm = arrayOfNulls<String>(0)
    var arrTred = arrayOfNulls<String>(0)
    var arrWarehouse = arrayOfNulls<String>(0)
    var arrEdsRoute = arrayOfNulls<String>(0)
    var arrEstimatedScale = arrayOfNulls<String>(0)
    var arrlanguage: java.util.ArrayList<String>? = java.util.ArrayList()

    //var arrlanguage = arrayOfNulls<String>(0)
    var arrCategory = arrayOfNulls<String>(0)
    var arrSubCategory = arrayOfNulls<String>(0)
    var mRouteId = ""
    var mCountryId = ""
    var mCustomerType = ""
    var mPaymentTermId = ""
    var mCategoryId = ""
    var mSubCategoryId = ""
    var mlanguageId = ""
    var mTredingId = ""
    var mWarehouseId = ""
    var mRegion = ""
    var mSubRegion = ""
    var mCity = ""
    var meftype = ""
    var emmail = ""
    var isSyncFailed: Boolean = false

    var locationManager: LocationManager? = null

    private var builder: AlertDialog.Builder? = null

    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2

    var isImage1: Boolean = false

    var mImag1Path: String = ""
    private lateinit var scanner: GmsBarcodeScanner


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEdsCustomerBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
        onClick(isSyncFailed)
        setNavigationView()


        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        locationManager!!.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            500, 2f, locationListenerGPS
        )

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Request location permissions
        getLastKnownLocation()

        binding.custSubCat.visibility = View.VISIBLE

        binding.lytImg1.setOnClickListener {
            isImage1 = true
            selectImage()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this@EdsCustomerActivity, BackgroundSync::class.java))
        } else {
            startService(Intent(this@EdsCustomerActivity, BackgroundSync::class.java))
        }

        if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                .equals("1", ignoreCase = true)
        ) {
            binding.lytTrip.visibility = View.GONE
            binding.btnBeginTrip.visibility = View.GONE
        }

        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
            binding.btnBeginTrip.visibility = View.VISIBLE
        } else {
            binding.btnBeginTrip.visibility = View.GONE
        }

        binding.btnBeginTrip.setOnClickListener {
            showCustomerSignCapture()
        }

        binding.layname.visibility = View.GONE
        binding.layedtCustName.visibility = View.GONE
        setRouteSuccessRate()

        binding.btnMap.setOnClickListener {
            startActivity(
                Intent(this@EdsCustomerActivity, ViewAttendanceMapActivity::class.java)
                    .putExtra("mCus", "")
            )
        }


    }


    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private fun getLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val latitude = location.latitude
                val longitude = location.longitude
                AppConstants.Latitude = latitude.toString()
                AppConstants.Longitude = longitude.toString()

                //Toast.makeText(this, "Lat: $latitude, Long: $longitude", Toast.LENGTH_LONG).show()
            } else {
                //  Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            // Toast.makeText(this, "Failed to get location: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun callCustomerWithImageAPI(jObj: JsonObject) {
        Log.e("CustomerBody", jObj.toString() + " ")
        jObj.remove("modify_type")

        val customer_code: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_code").asString)
        val customer_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_name").asString)
        val outlet_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("outlet_name").asString)
        val contact_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("contact_no").asString)

        val payment_term: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("payment_term").asString)
        val credit_limit: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_limit").asString)
        val credit_days: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_days").asString)
        val region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("region").asString)
        val sub_region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("sub_region").asString)
        val trading_center_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("trading_center_id").asString
            )
        val address: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("address").asString)
        val country: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("country").asString)
        val city: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("city").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val customer_category: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_category").asString
            )
        val tin_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("tin_no").asString)
        val customer_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_id").asString)
        val efris_category: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("efris_category").asString)
        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val trip_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
        val warehouse: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val distributor_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributor_id").asString)
        val sub_cat_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_sub_category").asString
            )
        val language: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("language").asString)
        val email: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("email").asString)
        val owner_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("owner_name").asString)
        var parts: MultipartBody.Part? = null

        // add dynamic amount
        if (jObj.get("image").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("image").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("image", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("image", file)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postCustomerWithImage(
                customer_code,
                customer_name,
                outlet_name,
                contact_no,
                payment_term,
                credit_limit,
                credit_days,
                region,
                sub_region,
                trading_center_id,
                address,
                country,
                city,
                str_latitude,
                str_longitude,
                customer_category,
                tin_no,
                customer_id,
                efris_category,
                route_id,
                trip_id,
                warehouse,
                salesman_id,
                distributor_id,
                sub_cat_id,
                language,
                email,
                owner_name,
                parts
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        Log.d("addCoustomer", "${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")

                                // Fail to Post
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
                        Log.d("addCoustomerElse", "onResponse: ${response.message()}")
//                        Log.e("orderfail", response.errorBody()!!.string())
                        if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                        } else {
                            // Fail to Post

                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                            db!!.updateCustomerTransaction(
                                jObj["customer_code"].asString,
                                "2",
                                "Error while validating"
                            )
//                            var isSyncFailed: Boolean = false
//
//                            isSyncFailed = true
//                            onClick(isSyncFailed)

                        }

                    }
                    Constants.isCustomerSync = false
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post

                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                    db!!.updateCustomerTransaction(
                        jObj["customer_code"].asString,
                        "2",
                        "API Fail"
                    )
                    isSyncFailed = true
                    Log.d("isSyncFailed", "onResponse: $isSyncFailed")
                    //onClick(isSyncFailed)
                    Constants.isCustomerSync = false
                    // sendBroadcast(intent)
                }
            })
    }

    fun callCustomerAPI(jObj: JsonObject) {
        Log.e("CustomerBody", jObj.toString() + " ")
        jObj.remove("modify_type")
        ApiClient.getClient(this)
            .postCustomer(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>,
                ) {
                    if (response.isSuccessful) {

                        Log.d("addCoustomer", "${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")

                                // Fail to Post
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
                        Log.d("addCoustomerElse", "onResponse: ${response.message()}")
//                        Log.e("orderfail", response.errorBody()!!.string())
                        if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                        } else {
                            // Fail to Post

                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                            db!!.updateCustomerTransaction(
                                jObj["customer_code"].asString,
                                "2",
                                "Error while validating"
                            )
//                            var isSyncFailed: Boolean = false
//
//                            isSyncFailed = true
//                            onClick(isSyncFailed)

                        }

                    }
                    Constants.isCustomerSync = false
                    //sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    Log.d("addCoustomerElse", "onResponse: ${error.message}")

                    // Fail to Post

                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                    db!!.updateCustomerTransaction(
                        jObj["customer_code"].asString,
                        "2",
                        "API Fail"
                    )
                    isSyncFailed = true
                    Log.d("isSyncFailed", "onResponse: $isSyncFailed")
                    //onClick(isSyncFailed)
                    Constants.isCustomerSync = false
                    // sendBroadcast(intent)
                }
            })
    }

    private fun getPaymentData() {
        arrPaymentTerm.clear()
        arrPaymentTerm = db!!.getPaymentTermDataList()
        arrTerm = arrayOfNulls<String>(arrPaymentTerm.size)
        //  arrTerm = arrayOfNulls<String>(0)
        var i = 0
        if (arrPaymentTerm.isNotEmpty()) {
            for (mExp in arrPaymentTerm) {
                arrTerm[i] = mExp.payment_term.toString()
                i++
            }
        }
    }

    private fun getEFrISData() {
        arrEfris = arrayOfNulls<String>(3)
        arrEfris[0] = "B2B"
        arrEfris[1] = "B2C"
        arrEfris[2] = "B2G"
    }

    private fun getEstimatedScale() {
        arrEstimatedScale = arrayOfNulls<String>(5)
        arrEstimatedScale[0] = "Below 100k"
        arrEstimatedScale[1] = "Btn 200k- 500k"
        arrEstimatedScale[2] = "Btn 500k- 2M"
        arrEstimatedScale[3] = "Btn 2M- 5M"
        arrEstimatedScale[4] = "Above 5M"
    }

    private fun init() {
        setToolbarTitle("EDS Customer")

        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        locationManager!!.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            500, 2f, locationListenerGPS
        )


        mRouteId = mPreferenceManager!!.getString(Constants.ROUTEID).toString()
        mCountryId = mPreferenceManager!!.getUserInfo()!!.data.country_id
        mCustomerType = mPreferenceManager!!.getUserInfo()!!.data.customer_type.toString()
        /* mRegion = mPreferenceManager!!.getUserInfo()!!.data.region_id.toString()*/
        mRegion = mPreferenceManager!!.getString(Constants.REGIONID).toString()
        mSubRegion = mPreferenceManager!!.getString(Constants.SUB_REGIONID).toString()
        if (mPreferenceManager!!.getUserInfo()!!.data.city_id != null) {
            mCity = mPreferenceManager!!.getUserInfo()!!.data.city_id.toString()
        } else {
            mCity = ""
        }
        getPaymentData()
        getlanguageData()
        // getTredData(mRouteId)
        getCategoryData()
        getEFrISData()
        getWarehouse()
        getEstimatedScale()


        if (Utils.isNetworkAvailable(this@EdsCustomerActivity)) {
            getCheckVersion()
        }

        /* mCustomerNo =
             Utils.getLastIndex(
                 mPreferenceManager!!.getString(Constants.CUSTOMER_FROM_LAST).toString(), "customer"
             )*/
        mCustomerNo = db!!.generateCustomerNumber()

        binding.edtCustNumber.text = mCustomerNo


        binding.lytPaymentTerm.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Payment Term")
            builder!!.setItems(arrTerm,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtPaymentTerm.text = arrPaymentTerm.get(which).payment_term
                    mPaymentTermId = arrPaymentTerm.get(which).id!!.toString()

                    if (mPaymentTermId != "3") {
                        binding.lytLimit.visibility = View.VISIBLE
                        binding.lytDays.visibility = View.VISIBLE
                        binding.txtDays.visibility = View.VISIBLE
                        binding.txtLimit.visibility = View.VISIBLE
                    } else {
                        binding.lytLimit.visibility = View.GONE
                        binding.lytDays.visibility = View.GONE
                        binding.txtDays.visibility = View.GONE
                        binding.txtLimit.visibility = View.GONE
                    }

                })

            // create and show the alert dialog
            // create and show the alert dialog

            val dialog = builder!!.create()
            dialog.show()
        }

        binding.lytEfrtype.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select EFRIS Customer Type")
            builder!!.setItems(arrEfris,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtEFType.text = arrEfris[which]
                    // meftype=arrEfris[which].toString()
                    if (which == 0) {
                        meftype = "1"
                    } else if (which == 1) {
                        meftype = "2"
                    } else {
                        meftype = "3"
                    }
                })

            // create and show the alert dialog
            // create and show the alert dialog

            val dialog = builder!!.create()
            dialog.show()
        }

        binding.layEdtstock.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Estimated Stock Holding UGX")
            builder!!.setItems(arrEstimatedScale,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.edtStockHolding.text = arrEstimatedScale[which]
                })

            // create and show the alert dialog
            val dialog = builder!!.create()
            dialog.show()
        }

        binding.layEdtRevnue.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Estimated Monthly Revenue")
            builder!!.setItems(arrEstimatedScale,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.edtStockRevenue.text = arrEstimatedScale[which]
                })

            // create and show the alert dialog
            val dialog = builder!!.create()
            dialog.show()
        }

        binding.lytCategory.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Customer Category")
            builder!!.setItems(arrCategory,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtCategory.text = arrCategoryData.get(which).customer_category_name
                    binding.txtSubCategory.text = ""
                    mCategoryId = arrCategoryData.get(which).id!!.toString()
                    getSubCategoryData(mCategoryId)

                })

            // create and show the alert dialog

            // create and show the alert dialog
            val dialog = builder!!.create()
            dialog.show()
        }

        binding.lytSubCategory.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Customer Sub Category")
            builder!!.setItems(arrSubCategory,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtSubCategory.text =
                        arrSubCategoryData.get(which).customer_sub_category_name
                    mSubCategoryId = arrSubCategoryData.get(which).sub_category_id!!.toString()

                })

            // create and show the alert dialog

            // create and show the alert dialog
            val dialog = builder!!.create()
            dialog.show()
        }

        binding.btnAdd.setOnClickListener {

            if(binding.txtEstimatedque.text.toString()=="Select Estimated Revenue and Stockholding Scale"){
                binding.txtEstimatedque.text=""
            }

            if (isValid()) {

                db!!.edsAddCustomer(
                    "0",
                    mCustomerNo,
                    binding.edtOutlet.text.toString(),
                    binding.edtMobile.text.toString(),
                    binding.edtOutlet.text.toString(),
                    binding.edtOwenr.text.toString(),
                    binding.edtOwnerPh.text.toString(),
                    mCategoryId,
                    mSubCategoryId,
                    meftype,
                    binding.edtTin.text.toString(),
                    binding.edtOutletTagNo.text.toString(),
                    binding.edtStockHolding.text.toString(),
                    binding.edtStockRevenue.text.toString(),
                    binding.edtEmail.text.toString(),
                    binding.edtAddress.text.toString(),
                    mRegion,
                    mSubRegion,
                    mCity,
                    mCountryId ?: "0",
                    binding.edtCreditDay.text.toString(),
                    binding.edtLimit.text.toString(),
                    mPaymentTermId,
                    mlanguageId,
                    mTredingId,
                    // mPreferenceManager!!.getString(Constants.ROUTEID)!!,
                    mRouteId,
                    "edsadd",
                    binding.txtTreding.text.toString(),
                    binding.txtLanguage.text.toString(),
                    mImag1Path,
                    "Active",
                    binding.edtEdsComment.text.toString(),
                    binding.edtEdsCustCode.text.toString(),
                    mWarehouseId,
                    binding.txtEstimatedque.text.toString()

                )

                //set Order Last Number
                mPreferenceManager!!.setString(Constants.CUSTOMER_FROM_LAST, mCustomerNo)

                val transaction = Transaction()
                transaction.tr_type = Constants.TRANSACTION_TYPES.TT_EDS_CUSTOMER_REQUEST
                transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
                transaction.tr_customer_num = mCustomerNo
                transaction.tr_customer_name = binding.edtCustName.text.toString().trim()
                transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                transaction.tr_invoice_id = ""
                transaction.tr_order_id = mCustomerNo
                transaction.tr_collection_id = ""
                transaction.tr_pyament_id = ""
                transaction.tr_printData = ""
                transaction.tr_is_posted = "No"
                db!!.insertTransaction(transaction)

                Toast.makeText(this, "Customer added Successfully!", Toast.LENGTH_SHORT).show()
                if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                    startActivity(Intent(me, EdsCustomerActivity::class.java))
                    finish()
                } else {
                    startActivity(
                        Intent(me, DashboardActivity::class.java).putExtra(
                            "Type",
                            "Home"
                        )
                    )
                    finish()
                }
            }
        }

        /*  val options = GmsBarcodeScannerOptions.Builder()
              .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
              .build()

          scanner = GmsBarcodeScanning.getClient(this, options)*/

        binding.txtScanCode.setOnClickListener {
            /* if (!checkCameraPermission()) {
                 ActivityCompat.requestPermissions(
                     this,
                     arrayOf(Manifest.permission.CAMERA),
                     101
                 )
                 return@setOnClickListener
             }
             initScanner()
             startScanning()*/
            startActivityForResult(
                Intent(this, QrScannerActivity::class.java),
                200
            )
        }


        binding.lytLanguage.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Language")
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1, arrlanguage!!
            )
            /* builder!!.setItems(arrlanguage,
                 DialogInterface.OnClickListener { dialog, which ->
                     binding.txtLanguage.text = arrLanguageData.get(which).language_name
                     mlanguageId = arrLanguageData.get(which).id!!.toString()
                 })*/
            builder!!.setAdapter(adapter, DialogInterface.OnClickListener { dialogInterface, i ->
                binding.txtLanguage.text = arrLanguageData.get(i).language_name
                mlanguageId = arrLanguageData.get(i).id!!.toString()

            })

            // create and show the alert dialog
            // create and show the alert dialog

            val dialog = builder!!.create()
            dialog.show()
        }




        binding.lytWarehouse.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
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
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Route")
            builder!!.setItems(arrEdsRoute,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtRoute.text =
                        arrRouteData[which].route_code!!.toString() + " - " + arrRouteData.get(
                            which
                        ).route_name
                    mRouteId = arrRouteData[which].id!!.toString()
                    getTredData(mRouteId)

                })

            val dialog = builder!!.create()
            dialog.show()
        }

        binding.lytTreding.setOnClickListener {
            builder = AlertDialog.Builder(this@EdsCustomerActivity)
            builder!!.setTitle("Select Treding Center")
            builder!!.setItems(arrTred,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtTreding.text =
                        arrTredingData[which].trading_center_code!!.toString() + " - " + arrTredingData.get(
                            which
                        ).trading_name
                    mTredingId = arrTredingData[which].id!!.toString()

                })

            val dialog = builder!!.create()
            dialog.show()
        }


    }

    var locationListenerGPS: LocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val latitude = location.latitude
            val longitude = location.longitude
            /* AppConstants.Latitude = latitude.toString()
             AppConstants.Longitude = longitude.toString()*/
            val msg =
                "New Latitude: " + AppConstants.Latitude.toString() + "New Longitude: " + AppConstants.Longitude
            Log.e("Location Fetch:", msg)
            //Toast.makeText(CustomerDetailActivity.this, msg, Toast.LENGTH_LONG).show();
        }

        override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    fun onClick(isSyncFailed: Boolean) {


    }

    private fun initScanner() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        scanner = GmsBarcodeScanning.getClient(this, options)
    }


    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun onRequestPermissionsResult1(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                initScanner()
                startScanning()   // ✅ START SCAN AFTER GRANT
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required to scan QR code",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun startScanning() {
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val rawValue = barcode.rawValue

                if (rawValue.isNullOrEmpty()) {
                    Toast.makeText(this, "Invalid QR Code", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                if (db!!.checkEDSCode(rawValue)) {
                    Utils.displayAlert(
                        this@EdsCustomerActivity,
                        "EDS code already linked to another customer. Please scan a different QR code."
                    )
                } else {
                    binding.edtEdsCustCode.setText(rawValue)
                    binding.edtEdsCustCode.isFocusable = false
                    binding.edtEdsCustCode.isClickable = false
                }
            }
            .addOnCanceledListener {
                Toast.makeText(this, "Scanning canceled", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.e("QR_SCAN_ERROR", e.message ?: "Unknown error", e)
                Toast.makeText(this, "Scanning failed", Toast.LENGTH_SHORT).show()
            }
    }


    private fun startScanning1() {
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val rawValue = barcode.rawValue
                var check_db = db!!.checkEDSCode(rawValue.toString())
                if (db!!.checkEDSCode(rawValue.toString())) {
                    Utils.displayAlert(
                        this@EdsCustomerActivity,
                        "EDS code already linked to another customer. Please scan a different QR code."
                    )

                } else {
                    binding.edtEdsCustCode.setText(rawValue.toString())
                    binding.edtEdsCustCode.isFocusable = false
                    binding.edtEdsCustCode.isClickable = false
                }

            }
            .addOnCanceledListener {
                Toast.makeText(this, "Scanning canceled", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Scanning failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    fun getCustomerForPost(): JsonObject? {

        var jObj = JsonObject()

        try {
            jObj = db!!.getPostCustomerDetail()
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty(
                "distributor_id",
                mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }


    private fun getlanguageData() {
        arrLanguageData.clear()
        arrLanguageData = db!!.getLanguageList()
        /* arrlanguage = arrayOfNulls<String>(0)
         arrlanguage = arrayOfNulls<String>(arrLanguageData.size)*/
        var i = 0
        arrlanguage!!.clear()
        if (arrLanguageData.isNotEmpty()) {
            for (mExp in arrLanguageData) {
                /*  arrlanguage[i] = mExp.language_name.toString()
                  i++*/
                if (arrlanguage!!.isNotEmpty()) {
                    if (arrlanguage!!.contains(mExp.language_name)) {

                    } else {
                        arrlanguage!!.add(mExp.language_name)
                    }

                } else {
                    arrlanguage!!.add(mExp.language_name)
                }
            }
        }
    }

    private fun getTredData(mRouteId: String) {
        // System.out.println("Id--> "+mRouteId)
        arrTredingData.clear()
        arrTredingData = db!!.getEDSTradingList(mRouteId)
        // System.out.println("Size--> "+arrTredingData.size)
        arrTred = arrayOfNulls<String>(0)
        arrTred = arrayOfNulls<String>(arrTredingData.size)
        var i = 0
        if (arrTredingData.isNotEmpty()) {
            for (mExp in arrTredingData) {
                arrTred[i] = mExp.trading_center_code + " - " + mExp.trading_name.toString()
                i++
            }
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


    private fun getCategoryData() {
        arrCategoryData.clear()
        arrCategoryData = db!!.getCategoryDataList()
        arrCategory = arrayOfNulls<String>(0)
        arrCategory = arrayOfNulls<String>(arrCategoryData.size)
        var i = 0
        if (arrCategoryData.isNotEmpty()) {
            for (mExp in arrCategoryData) {
                arrCategory[i] = mExp.customer_category_name.toString()
                i++
            }
        }
    }

    private fun getSubCategoryData(mCategoryId: String) {
        arrSubCategoryData.clear()
        arrSubCategoryData = db!!.getSubCategoryDataList(mCategoryId)
        arrSubCategory = arrayOfNulls<String>(0)
        arrSubCategory = arrayOfNulls<String>(arrSubCategoryData.size)
        var i = 0
        if (arrSubCategoryData.isNotEmpty()) {
            for (mExp in arrSubCategoryData) {
                arrSubCategory[i] = mExp.customer_sub_category_name.toString()
                i++
            }
        }
    }

    private fun isValid(): Boolean {

        if (binding.edtOutlet.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Outlet name!")
            return false
        } else if (binding.edtOwenr.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter owner name!")
            return false
        } else if (binding.edtAddress.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter address!")
            return false
        } else if (binding.edtMobile.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Mobile Number!")
            return false
        } else if (binding.edtMobile.text.toString().trim().length != 10) {
            showSnackBar(this, "Please enter a valid 10-digit mobile number!")
            return false
        } else if (db!!.checkEDSMobileCheck(binding.edtMobile.text.toString())) {
            showSnackBar(this, "Mobile Number Already Exists.")
            return false
        } else if (mPaymentTermId.isEmpty()) {
            showSnackBar(this, "Please Select Payment Term")
            return false
        } else if (mTredingId.isEmpty()) {
            showSnackBar(this, "Please Select Treding Center")
            return false
        } else if (mlanguageId.isEmpty()) {
            showSnackBar(this, "Please Select Language")
            return false
        } else if (mCategoryId.isEmpty()) {
            showSnackBar(this, "Please Select Customer Category")
            return false
        } else if (db!!.checkEDSCode(binding.edtEdsCustCode.text.toString())) {
            showSnackBar(
                this,
                "EDS code already linked to another customer. Please scan a different QR code"
            )
            return false
        } else if (binding.edtStockHolding.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Estimated Stock Holding UGX")
            return false
        } else if (binding.edtStockRevenue.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Estimated Monthly Revenue")
            return false
        }


        /*else if (mPaymentTermId != "3") {
            if (binding.edtLimit.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter credit Limit")
                return false
            } else if (binding.edtCreditDay.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter Credit Days")
                return false
            }
        }*/
        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)

            try {
                //  mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                if (isImage1) {
                    binding.icImg1.visibility = View.GONE
                    binding.icPhoto1.visibility = View.VISIBLE
                    binding.icPhoto1.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag1Path = mPhotoFile!!.absolutePath
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }

        } else if (requestCode == REQUEST_GALLERY_PHOTO && resultCode == RESULT_OK) {
            val selectedImage = data!!.data
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)
            try {
                mPhotoFile = mCompressor!!.compressToFile(
                    File(
                        Utils.getRealPathFromUri(
                            this,
                            selectedImage!!
                        )
                    )
                )
                if (isImage1) {
                    binding.icImg1.visibility = View.GONE
                    binding.icPhoto1.visibility = View.VISIBLE
                    binding.icPhoto1.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag1Path = mPhotoFile!!.absolutePath
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }

        } else if (requestCode == 200 && resultCode == RESULT_OK) {
            val qrValue = data?.getStringExtra("QR_RESULT") ?: return

            if (db!!.checkEDSCode(qrValue)) {
                Utils.displayAlert(
                    this,
                    "EDS code already linked to another customer. Please scan a different QR code."
                )
            } else {
                binding.edtEdsCustCode.setText(qrValue)
                binding.edtEdsCustCode.isFocusable = false
                binding.edtEdsCustCode.isClickable = false
            }
        }
    }

    /**
     * Capture image from camera
     */
    /**
     * Capture image from camera
     */
    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent("android.media.action.IMAGE_CAPTURE")
        takePictureIntent.putExtra("android.intent.extra.USE_FRONT_CAMERA", false)
        // takePictureIntent.putExtra("android.intent.extras.CAMERA_FACING", CameraCharacteristics.LENS_FACING_EXTERNAL)
        // val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        //     if (takePictureIntent.resolveActivity(packageManager) != null) {
        // Create the File where the photo should go
        var photoFile: File? = null
        try {
            photoFile = createImageFile(true)
        } catch (ex: IOException) {
            ex.printStackTrace()
            // Error occurred while creating the File
        }
        if (photoFile != null) {
            val photoURI = FileProvider.getUriForFile(
                this,
                BuildConfig.APPLICATION_ID + ".provider",
                photoFile
            )
            mPhotoFile = photoFile
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            startActivityForResult(takePictureIntent, TAKE_PHOTO_REQUEST)
        }
        //  }
    }

    /**
     * Select image fro gallery
     */
    private fun dispatchGalleryIntent() {
        val pickPhoto = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        pickPhoto.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivityForResult(pickPhoto, REQUEST_GALLERY_PHOTO)
    }

    @Throws(IOException::class)
    private fun createImageFile(isCmera: Boolean): File {
        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
        var mFileName = ""
        if (isCmera) {
            mFileName = "SalesSystem_" + timeStamp + "_"
        } else {
            mFileName = "SalesSystems_" + timeStamp + "_"
        }

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val mFile = File.createTempFile(mFileName, ".png", storageDir)
        return mFile
    }

    private val CAMERA_PERMISSION_REQUEST = 201
    private fun selectImage() {
        /*  val items = arrayOf<CharSequence>("Take Photo", "Choose from Library", "Cancel")*/
        val items = arrayOf<CharSequence>("Take Photo", "Cancel")
        val builder = AlertDialog.Builder(this@EdsCustomerActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Take Photo") {
                // requestStoragePermission(true)
                requestCameraPermission()
            } /*else if (items[item] == "Choose from Library") {
                requestStoragePermission(false)
            }*/ else if (items[item] == "Cancel") {
                dialog.dismiss()
            }
        }
        builder.show()
    }

    // ===============================
    // CAMERA PERMISSION (ANDROID 14 SAFE)
    // ===============================

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            dispatchTakePictureIntent()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                dispatchTakePictureIntent()
            } else {
                showSettingsDialog()
            }
        }
    }

    /**
     * Requesting multiple permissions (storage and camera) at once
     * This uses multiple permission model from dexter
     * On permanent denial opens settings dialog
     */
    private fun requestStoragePermission(isCamera: Boolean) {
        Dexter.withActivity(this)
            .withPermissions(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA
            )
            .withListener(object : MultiplePermissionsListener {
                override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                    // check if all permissions are granted
                    if (report.areAllPermissionsGranted()) {
                        if (isCamera) {
                            dispatchTakePictureIntent()
                        } else {
                            dispatchGalleryIntent()
                        }
                    }
                    // check for permanent denial of any permission
                    if (report.isAnyPermissionPermanentlyDenied) {
                        // show alert dialog navigating to Settings
                        showSettingsDialog()
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    permissions: List<PermissionRequest>,
                    token: PermissionToken
                ) {
                    token.continuePermissionRequest()
                }
            })
            .withErrorListener { error ->
                Toast.makeText(applicationContext, "Error occurred! ", Toast.LENGTH_SHORT)
                    .show()
            }
            .onSameThread()
            .check()
    }

    /**
     * Showing Alert Dialog with Settings option
     * Navigates user to app settings
     * NOTE: Keep proper title and message depending on your app
     */
    private fun showSettingsDialog() {
        val builder = AlertDialog.Builder(this)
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

    var new_version: String = ""
    private fun getCheckVersion() {

        Log.e("API CALL", "CheckVersion Call")
        var mWarehouse_id = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.VERSION_CHECK + mWarehouse_id


        ApiClient.getClient(this).getVersion(mURL)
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
                                        this@EdsCustomerActivity,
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


    fun showCustomerSignCapture() {

        val dialog = Dialog(this@EdsCustomerActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_cust_sign)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()
        val btn_save = dialog.findViewById<View>(R.id.btn_save) as Button
        val btn_cancel = dialog.findViewById<View>(R.id.btn_Cancel) as Button
        btn_cancel.visibility = View.GONE
        val viewSign: SignaturePad = dialog.findViewById(R.id.signature)

        btn_cancel.setOnClickListener {
            dialog.dismiss()
        }

        btn_save.setOnClickListener {
            dialog.dismiss()

            if (!viewSign.isEmpty()) {

                bmpSign = viewSign.signatureBitmap
                val task =
                    getAsyncTask(this@EdsCustomerActivity)
                task.execute("")
            } else {
                val alertDialogBuilder = android.app.AlertDialog.Builder(this@EdsCustomerActivity)
                alertDialogBuilder
                    .setMessage("Please add signature before proceed!")
                    .setCancelable(false)
                    .setPositiveButton("OK",
                        DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
                // create alert dialog
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                // show it
                alertDialog.show()
            }
        }
    }


    class getAsyncTask internal constructor(context: EdsCustomerActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<EdsCustomerActivity> =
            WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()
            activity!!.uploadAttandance()

        }

        override fun doInBackground(vararg params: String?): String? {

            val activity = activityReference.get()

            activity!!.saveImage(activity!!.bmpSign!!)

            return ""
        }

        override fun onPreExecute() {
            super.onPreExecute()
            val activity = activityReference.get()
            if (activity != null) {
                activity!!.showOnlyProgressDialog()
            }
        }
    }


    fun saveImage(signature: Bitmap) {

        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        var mFilePath = "attan_$timeStamp.png"

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
//        if (!storageDir!!.exists()) {
//            if (!storageDir!!.mkdirs()) {
////                return
//            }
//        }

        val file = createImageFile(false)

        //Store Path
        strDigitSign = file
        try {

            // save the signature
            val out = FileOutputStream(file)
            signature.compress(Bitmap.CompressFormat.PNG, 90, out)
            out.flush()
            out.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun uploadAttandance() {

        var signparts: MultipartBody.Part? = null
        if (strDigitSign!!.exists()) {
            signparts = Utils.prepareFilePart("sign", strDigitSign)
        }

        showOnlyProgressDialog()
        ApiClient.getClient(this).postAttandance(
            RequestBody.create(MediaType.parse("text/plain"), mPreferenceManager!!.getUserId()),
            RequestBody.create(MediaType.parse("text/plain"), Utils.getCurrentDate()),
            RequestBody.create(MediaType.parse("text/plain"), Utils.get24CurrentTime()),
            RequestBody.create(
                MediaType.parse("text/plain"),
                mPreferenceManager!!.getString(Constants.ROUTEID)
            ),
            RequestBody.create(
                MediaType.parse("text/plain"),
                mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
            ),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Latitude),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude),
            signparts
        ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>,
            ) {
                Log.e("response", response.body().toString())

                dismissDialog()

                var mesg = response.body()!!.get("Message").asString
                mPreferenceManager!!.setString(AppConstants.IS_STARTDAY, "1")
                binding.lytTrip.visibility = View.GONE
                binding.btnBeginTrip.visibility = View.GONE
                mPreferenceManager!!.setString(AppConstants.CHECK_IN, "Checked-In")
                mPreferenceManager!!.setString(AppConstants.CHECK_IN_TIME, Utils.get24CurrentTime())
                mPreferenceManager!!.setString(
                    AppConstants.CHECK_IN_LATITUDE,
                    AppConstants.Latitude
                )
                mPreferenceManager!!.setString(
                    AppConstants.CHECK_IN_LONGITUDE,
                    AppConstants.Longitude
                )

                startActivity(Intent(this@EdsCustomerActivity, EdsCustomerActivity::class.java))
                finish()
            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()
                Utils.displayAlert(me, error.toString())
            }
        })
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
    }
}