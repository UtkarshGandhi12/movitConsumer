package com.elitesoft.salessystem.activity

import android.Manifest
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityAddCustomerBinding
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.SyncData
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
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
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date

class AddCustomerActivity : BaseActivity() {

    lateinit var binding: ActivityAddCustomerBinding
    val syncDataInstance = SyncData()
    var mCustomerNo: String = ""
    var arrPaymentTerm: ArrayList<PaymentTermData.Data> = ArrayList()
    var arrTredingData: ArrayList<TredingData.Data> = ArrayList()
    var arrLanguageData: ArrayList<LanguageData.Data> = ArrayList()
    var arrCategoryData: ArrayList<CategoryData.Data> = ArrayList()
    var arrSubCategoryData: ArrayList<SubCategoryData.Data> = ArrayList()

    var arrEfris = arrayOfNulls<String>(0)
    var arrTerm = arrayOfNulls<String>(0)
    var arrTred = arrayOfNulls<String>(0)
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCustomerBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
        onClick(isSyncFailed)

        binding.custSubCat.visibility = View.VISIBLE

        binding.lytImg1.setOnClickListener {
            isImage1 = true
            selectImage()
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

    private fun init() {
        setToolbarTitle("Add Customer")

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
        getTredData()
        getCategoryData()
        getEFrISData()

        try {
           /* mCustomerNo =
                Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.CUSTOMER_FROM_LAST).toString(),
                    "customer"
                )*/
            mCustomerNo=db!!.generateCustomerNumber()
        } catch (e: Exception) {

        }

        binding.edtCustNumber.text = mCustomerNo


        binding.lytPaymentTerm.setOnClickListener {
            builder = AlertDialog.Builder(this@AddCustomerActivity)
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
            builder = AlertDialog.Builder(this@AddCustomerActivity)
            builder!!.setTitle("Select EFRIS Customer Type")
            builder!!.setItems(arrEfris,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtEFType.text = arrEfris[which]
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

        binding.lytCategory.setOnClickListener {
            try {
                builder = AlertDialog.Builder(this@AddCustomerActivity)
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
            } catch (e: java.lang.Exception) {
            }
        }

        binding.lytSubCategory.setOnClickListener {
            try {
                builder = AlertDialog.Builder(this@AddCustomerActivity)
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
            } catch (e: java.lang.Exception) {
            }
        }

        binding.btnAdd.setOnClickListener {

            if (isValid()) {

                db!!.addCustomer(
                    "0",
                    mCustomerNo,
                    binding.edtOutlet.text.toString(),
                    binding.edtOwenr.text.toString(),
                    binding.edtEmail.text.toString(),
                    binding.edtMobile.text.toString(),
                    binding.edtTin.text.toString(),
                    binding.edtAddress.text.toString(),
                    mRegion,
                    mSubRegion,
                    mCity,
                    mCountryId,
                    binding.edtCreditDay.text.toString(),
                    binding.edtLimit.text.toString(),
                    mPaymentTermId,
                    mlanguageId,
                    mCategoryId,
                    mTredingId,
                    mPreferenceManager!!.getString(Constants.ROUTEID)!!,
                    "add",
                    meftype,
                    binding.txtTreding.text.toString(),
                    binding.txtLanguage.text.toString(),
                    mImag1Path,
                    "Active",
                    mSubCategoryId,
                    mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
                )

                //set Order Last Number
                mPreferenceManager!!.setString(Constants.CUSTOMER_FROM_LAST, mCustomerNo)

                val transaction = Transaction()
                transaction.tr_type = Constants.TRANSACTION_TYPES.TT_CUSTOMER_REQUEST
                transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
                transaction.tr_customer_num = mCustomerNo
                transaction.tr_customer_name = binding.edtOutlet.text.toString().trim()
                transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                transaction.tr_invoice_id = ""
                transaction.tr_order_id = mCustomerNo
                transaction.tr_collection_id = ""
                transaction.tr_pyament_id = ""
                transaction.tr_printData = ""
                transaction.tr_is_posted = "No"
                db!!.insertTransaction(transaction)

                Toast.makeText(this, "Customer added Successfully!", Toast.LENGTH_SHORT).show()
                startActivity(
                    Intent(me, DashboardActivity::class.java).putExtra(
                        "Type",
                        "Customer"
                    )
                )
                finish()
                /*
                                val jObj = getCustomerForPost()
                                callCustomerWithImageAPI(jObj!!)*/
                //callCustomerAPI(jObj!!)

            }
        }


        binding.lytLanguage.setOnClickListener {
            try {
                builder = AlertDialog.Builder(this@AddCustomerActivity)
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
                builder!!.setAdapter(
                    adapter,
                    DialogInterface.OnClickListener { dialogInterface, i ->
                        binding.txtLanguage.text = arrLanguageData.get(i).language_name
                        mlanguageId = arrLanguageData.get(i).id!!.toString()

                    })

                // create and show the alert dialog
                // create and show the alert dialog

                val dialog = builder!!.create()
                dialog.show()
            } catch (e: java.lang.Exception) {
            }
        }

        binding.lytTreding.setOnClickListener {
            try {
                builder = AlertDialog.Builder(this@AddCustomerActivity)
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
            } catch (e: Exception) {
            }
        }


    }

    var locationListenerGPS: LocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val latitude = location.latitude
            val longitude = location.longitude
            AppConstants.Latitude = latitude.toString()
            AppConstants.Longitude = longitude.toString()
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

    private fun getTredData() {
        try {
            arrTredingData.clear()
            arrTredingData = db!!.getTradingList()
            arrTred = arrayOfNulls<String>(0)
            arrTred = arrayOfNulls<String>(arrTredingData.size)
            var i = 0
            if (arrTredingData.isNotEmpty()) {
                for (mExp in arrTredingData) {
                    arrTred[i] = mExp.trading_center_code + " - " + mExp.trading_name.toString()
                    i++
                }
            }
        } catch (e: Exception) {
        }
    }


    private fun getCategoryData() {
        try {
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
        } catch (e: Exception) {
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
        } else if (binding.txtEFType.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Select EFRIS Customer Type")
            return false
        }/*else if (mPaymentTermId != "3") {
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

    private fun selectImage() {
        /*  val items = arrayOf<CharSequence>("Take Photo", "Choose from Library", "Cancel")*/
        val items = arrayOf<CharSequence>("Take Photo", "Cancel")
        val builder = AlertDialog.Builder(this@AddCustomerActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Take Photo") {
                requestStoragePermission(true)
            } /*else if (items[item] == "Choose from Library") {
                requestStoragePermission(false)
            }*/ else if (items[item] == "Cancel") {
                dialog.dismiss()
            }
        }
        builder.show()
    }

    /**
     * Requesting multiple permissions (storage and camera) at once
     * This uses multiple permission model from dexter
     * On permanent denial opens settings dialog
     */
    private fun requestStoragePermission(isCamera: Boolean) {

        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }

        Dexter.withActivity(this)
            .withPermissions(permissions)
            .withListener(object : MultiplePermissionsListener {

                override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                    if (report.areAllPermissionsGranted()) {
                        if (isCamera) {
                            dispatchTakePictureIntent()
                        } else {
                            dispatchGalleryIntent()
                        }
                    }

                    if (report.isAnyPermissionPermanentlyDenied) {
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
            .withErrorListener {
                Toast.makeText(this, "Permission error", Toast.LENGTH_SHORT).show()
            }
            .check()
    }
    private fun requestStoragePermission1(isCamera: Boolean) {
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

}