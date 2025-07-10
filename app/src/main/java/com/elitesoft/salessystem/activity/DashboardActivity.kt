package com.elitesoft.salessystem.activity

import android.Manifest
import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityDashboardBinding
import com.elitesoft.salessystem.fragment.CustomerFragment
import com.elitesoft.salessystem.fragment.DashboardFragment
import com.elitesoft.salessystem.fragment.DataPostingFragment
import com.elitesoft.salessystem.fragment.ManagmentDashboardFragment
import com.elitesoft.salessystem.fragment.VanStockFragment
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.BackgroundSync
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonObject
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
import java.util.*

class DashboardActivity : BaseActivity() {

    lateinit var binding: ActivityDashboardBinding
    var bmpSign: Bitmap? = null
    var strDigitSign: File? = null

    var locationManager: LocationManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        checkPermision()
        init()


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

//        val args = intent.extras
//        if (args != null && args.containsKey("SyncValue")) {
//            val isSyncFailed = args.getBoolean("SyncValue")
//            setFragment(CustomerFragment().newInstance(isSyncFailed))
//            Log.d("faukd", "onCreateView: $isSyncFailed")
//        }

        val args = intent.extras
        if (args != null) {
            if (args.containsKey("SyncValue")) {
                val isSyncFailed = args.getBoolean("SyncValue")
                setFragment(CustomerFragment().newInstance(isSyncFailed))
                Log.d("faukd", "onCreateView: SyncValue found, isSyncFailed=$isSyncFailed")
            } else {
                Log.d("faukd", "onCreateView: SyncValue not found in extras")
            }
        } else {
            Log.d("faukd", "onCreateView: No extras found in intent")
        }

//        val args = intent.extras
//        val isSyncFailed = args?.getBoolean("SyncValue")
//        if (isSyncFailed!=null){
//            setFragment(CustomerFragment().newInstance(isSyncFailed!!))
//        }
//        Log.d("faukd", "onCreateView: $isSyncFailed")
    }

    fun callbackFunctionExchange() {
        hideMapButton()
        hideQRButton()
        setToolbarTitle("Activity Trail")
        setFragment(DataPostingFragment())
    }

    private fun init() {
        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("26")) {
            setToolbarTitle("Sales Dashboard")
        } else {
            setToolbarTitle("Dashboard")
        }

        setNavigationView()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this@DashboardActivity, BackgroundSync::class.java))
        } else {
            startService(Intent(this@DashboardActivity, BackgroundSync::class.java))
        }

        if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                .equals("1", ignoreCase = true)
        ) {
            binding.lytTrip.visibility = View.GONE
            binding.btnBeginTrip.visibility = View.GONE
        }

        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("26")) {
            binding.btnBeginTrip.visibility = View.GONE
        } else {
            binding.btnBeginTrip.visibility = View.VISIBLE
        }
        binding.btnBeginTrip.setOnClickListener {
            showCustomerSignCapture()
        }

        if (intent.getStringExtra("Type") != null) {

            if (intent.getStringExtra("Type") == "Customer") {
                setToolbarTitle("Customer")
                binding.navigation.menu.getItem(2).isCheckable = true
                binding.navigation.menu.getItem(0).isCheckable = false
                setFragment(CustomerFragment())
                showMapButton()
                showQRButton()
            } else if (intent.getStringExtra("Type") == "Activity Trail") {
                if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                        .equals("1", ignoreCase = true)
                ) {
                    hideMapButton()
                    hideQRButton()
                    setToolbarTitle("Activity Trail")
                    setFragment(DataPostingFragment())
                }
                true
            } else {
                binding.navigation.menu.getItem(0).isCheckable = true

                if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("26")) {
                    binding.navigation.visibility = View.GONE
                    setFragment(ManagmentDashboardFragment())
                } else {
                    setFragment(DashboardFragment())
                }
                hideMapButton()
                hideQRButton()
            }
        } else {
            binding.navigation.menu.getItem(0).isCheckable = true

            if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("26")) {
                binding.navigation.visibility = View.GONE
                setToolbarTitle("Sales Dashboard")
                setFragment(ManagmentDashboardFragment())
            } else {
                setFragment(DashboardFragment())
            }
            //
            hideMapButton()
            hideQRButton()
        }

        binding.navigation.setOnNavigationItemSelectedListener { menu ->

            when (menu.itemId) {

                R.id.action_home -> {
                    hideMapButton()
                    hideQRButton()
                    setToolbarTitle("Dashboard")
                    /* setFragment(DashboardFragment())*/
                    if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("26")) {
                        binding.navigation.visibility = View.GONE
                        setFragment(ManagmentDashboardFragment())
                    } else {
                        setFragment(DashboardFragment())
                    }
                    true
                }

                R.id.action_customer -> {
                    if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                            .equals("1", ignoreCase = true)
                    ) {
                        if (mPreferenceManager!!.getString(AppConstants.APP_NEW_VERSION) == BuildConfig.VERSION_NAME) {
                            showMapButton()
                            showQRButton()
                            setToolbarTitle("Customer")
                            setFragment(CustomerFragment())
                        } else {
                            Utils.displayAlert(
                                this,
                                "You Are Using Old Version Of Application"
                            )
                        }

                    }
                    true
                }


                R.id.action_stock -> {
                    if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                            .equals("1", ignoreCase = true)
                    ) {
                        hideMapButton()
                        hideQRButton()
                        setToolbarTitle("Van Stock")
                        setFragment(VanStockFragment())
                    }
                    true
                }

                R.id.action_activity -> {
                    if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                            .equals("1", ignoreCase = true)
                    ) {
                        hideMapButton()
                        hideQRButton()
                        setToolbarTitle("Activity Trail")
                        setFragment(DataPostingFragment())
                    }
                    true
                }

                else -> false
            }
        }
    }

    fun setFragment(fr: Fragment) {
        val frag = supportFragmentManager.beginTransaction()
        frag.setCustomAnimations(
            R.anim.slide_in_left,
            R.anim.slide_out_right,
            R.anim.slide_in_right,
            R.anim.slide_out_left
        )
        frag.replace(R.id.fragment, fr)
        frag.commit()
    }

    fun checkPermision() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                10
            )
        } else if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) !== PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                10
            )
        } else {
            if (!Utils.canGetLocation) {
                Utils.initialiseLocationVariables(
                    this@DashboardActivity,
                    object : Utils.LocationUpdate {
                        override fun onLocationDetect(isDetect: Boolean) {
                            if (isDetect) {


                            }
                        }
                    })
                Utils.startLocationUpdates(this@DashboardActivity)
            }
        }
    }

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@DashboardActivity)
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
                    getAsyncTask(this@DashboardActivity)
                task.execute("")
            } else {
                val alertDialogBuilder = AlertDialog.Builder(this@DashboardActivity)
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


    class getAsyncTask internal constructor(context: DashboardActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<DashboardActivity> =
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

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this@DashboardActivity, BackgroundSync::class.java))
        } else {
            startService(Intent(this@DashboardActivity, BackgroundSync::class.java))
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

                startActivity(Intent(this@DashboardActivity, DashboardActivity::class.java))
                finish()
            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()
                Utils.displayAlert(me, error.toString())
            }
        })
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
}