package com.elitesoft.salessystem.activity

import android.Manifest
import android.app.AlertDialog
import android.app.Dialog
import android.app.SearchManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.*
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.SearchView
import androidx.core.content.FileProvider
import androidx.core.view.MenuItemCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.DeliveryAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityDeliveryListBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.DeliveryData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.VisitedList
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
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
import java.io.FileOutputStream
import java.io.IOException
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class AllDeliveryListActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityDeliveryListBinding

    //    var customerCode: String = ""
//    var mCustomer: CustomerData.Data? = null
    var allDelivery: ArrayList<Order> = ArrayList()
    private var mAdapter: DeliveryAdapter? = null
    var bmpSign: Bitmap? = null
    var deliveryId = ""
    var strDigitSign: File? = null
    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2
    var imageDialogbinding: DialogCustImageBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeliveryListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        mCompressor = FileCompressor(this)
        init()

    }

    private fun init() {
        setToolbarTitle("Delivery List")
        setNavigationView()


        binding.btnRefresh.setOnClickListener {

            getDeliveryList()

        }
    }

    private fun getData() {
        allDelivery.clear()
        allDelivery = db!!.getAllDeliveryList()


        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)
        mAdapter = DeliveryAdapter(this, allDelivery, db)

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@AllDeliveryListActivity)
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
        val viewSign: SignaturePad = dialog.findViewById(R.id.signature)

        btn_cancel.setOnClickListener {
            dialog.dismiss()
        }

        btn_save.setOnClickListener {
            dialog.dismiss()

            if (!viewSign.isEmpty()) {

                bmpSign = viewSign.signatureBitmap

                val task =
                    getAsyncTask(this@AllDeliveryListActivity)
                task.execute("")
            } else {
                val alertDialogBuilder = AlertDialog.Builder(this@AllDeliveryListActivity)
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


    private fun getDeliveryList() {

        showOnlyProgressDialog()

        Log.e("API CALL", "Delivery Call")

        var mROuteId = mPreferenceManager!!.getUserId()

        var mURL = MyApplication.DELIVERY_LIST + mROuteId
        Log.e("API mURL", mURL)
        ApiClient.getClient(this).getDeliveryList(mURL)
            .enqueue(object : Callback<DeliveryData> {
                override fun onResponse(
                    call: Call<DeliveryData>,
                    response: Response<DeliveryData>
                ) {
                    Log.e("API delivery", Gson().toJson(response))
                    if (response.isSuccessful) {
                        db!!.clearDeliveryList()

                        if (response.body()!!.status == 1) {
                            db!!.insertDelivery(response.body()!!.data)
                        }
                    }

                    dismissDialog()
                    getData()
                }

                override fun onFailure(call: Call<DeliveryData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismissDialog()
                }
            })
    }

    class getAsyncTask internal constructor(context: AllDeliveryListActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<AllDeliveryListActivity> =
            WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()
            activity!!.showCustomerImageCapture()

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
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
        val mFileName = "SalesSystem_" + timeStamp + "_"
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val mFile = File.createTempFile(mFileName, ".png", storageDir)
        return mFile
    }

    fun saveImage(signature: Bitmap) {

        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        var mFilePath = "load_$timeStamp.png"

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
//        if (!storageDir!!.exists()) {
//            if (!storageDir!!.mkdirs()) {
////                return
//            }
//        }

        val file = createImageFile()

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

    fun showCustomerImageCapture() {

        val dialog = Dialog(this@AllDeliveryListActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
//        dialog.setContentView(R.layout.dialog_cust_image)

        val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        imageDialogbinding = DialogCustImageBinding.inflate(inflater)
        dialog.setContentView(imageDialogbinding!!.root)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()
//        val btn_save = dialog.findViewById<View>(R.id.btn_save) as Button
//        val btn_cancel = dialog.findViewById<View>(R.id.btn_Cancel) as Button
//        val imgview = dialog.findViewById<View>(R.id.btnAddImage) as ImageView

        imageDialogbinding!!.btnAddImage.setOnClickListener {
            selectImage()
        }

        imageDialogbinding!!.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        imageDialogbinding!!.btnSave.setOnClickListener {
            dialog.dismiss()
            uploadImages()

        }
    }

    private fun selectImage() {
        val items = arrayOf<CharSequence>("Take Photo", "Choose from Library", "Cancel")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this@AllDeliveryListActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Take Photo") {
                requestStoragePermission(true)
            } else if (items[item] == "Choose from Library") {
                requestStoragePermission(false)
            } else if (items[item] == "Cancel") {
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)

            try {
                mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                imageDialogbinding!!.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            imageDialogbinding!!.layoutImage.visibility = View.GONE
            imageDialogbinding!!.btnAddImage.visibility = View.VISIBLE
            imageDialogbinding!!.selectedImage.visibility = View.VISIBLE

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
                imageDialogbinding!!.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            imageDialogbinding!!.layoutImage.visibility = View.GONE

            imageDialogbinding!!.selectedImage.visibility = View.VISIBLE
            imageDialogbinding!!.btnAddImage.visibility = View.VISIBLE

        }
    }


    /**
     * Capture image from camera
     */
    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (takePictureIntent.resolveActivity(packageManager) != null) {
            // Create the File where the photo should go
            var photoFile: File? = null
            try {
                photoFile = createImageFile()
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
        }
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

    private fun uploadImages() {
        showOnlyProgressDialog()
        var parts: MultipartBody.Part? = null
        var signparts: MultipartBody.Part? = null
        // add dynamic amount
        Log.e("deliveryId", deliveryId)
        if (mPhotoFile!!.exists()) {
            parts = Utils.prepareFilePart("clicked_photo", mPhotoFile)
        }
        if (strDigitSign!!.exists()) {
            signparts = Utils.prepareFilePart("sign", strDigitSign)
        }
        ApiClient.getClient(this).postDeliveryImages(
            RequestBody.create(MediaType.parse("text/plain"), deliveryId),
            RequestBody.create(MediaType.parse("text/plain"), Utils.getCurrentTime()),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Latitude),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude),
            parts,
            signparts
        ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>
            ) {
                Log.e("response", response.body().toString())

                var mesg = response.body()!!.get("Message").asString
                Toast.makeText(this@AllDeliveryListActivity, mesg, Toast.LENGTH_SHORT).show()
                db!!.updateDelvieryLoadStatus(deliveryId)
                dismissDialog()


            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()

                Utils.displayAlert(me, error.toString())
            }
        })
    }

    override fun onItemsClick(position: Int, tag: String) {
        var mData = allDelivery[getDeliveryPosition(tag)]
        if (mData.status != "1") {
            var orderItemList = db!!.getAllDeliveryItem(mData.orderNo!!)

            /*  startActivity(
                  Intent(
                      this@AllDeliveryListActivity,
                      OrderConfirmActivity::class.java
                  ).apply {
                      this.putExtra("orderItemList", Gson().toJson(orderItemList))
                      this.putExtra("Type", "AllDelivery")
                      this.putExtra("loadStatus", mData.loadStatus)
                      this.putExtra("deliveryNo", mData.orderType)
                      this.putExtra("customerCode", mData.customerId)
                  })*/

            shopDialog(mData, 0)

        }

    }

    fun getDeliveryPosition(mOrderNo: String): Int {
        var mPosition = 0

        for (mData in allDelivery!!) {
            if (mOrderNo == mData.orderNo) {
                mPosition = allDelivery.indexOf(mData)
                break
            }
        }
        return mPosition;
    }

    //Open Customer

    private fun shopDialog(mCustomer: Order, isVisited: Int) {
        val mCustomSpaceDialog: Dialog
        try {
            mCustomSpaceDialog = Dialog(this@AllDeliveryListActivity)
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
    private fun shopCloseDialog(mCustomer: Order, isOpen: String, uespass: Boolean) {
        val mCustomSpaceDialog: Dialog
        try {


            mCustomSpaceDialog = Dialog(this)
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.close_popup_view)

            edt_comment = mCustomSpaceDialog.findViewById(R.id.edt_comment) as EditText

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

    private fun setData(mCustomer: Order, isOpen: String, uespass: Boolean) {
        var visitedId = Utils.getVisitNo(mCustomer.customerId.toString())
        val mVisited = VisitedList()
        mVisited.customerId = mCustomer.customerId.toString()
        mVisited.customerCode = mCustomer.custCode
        mVisited.routeId = mCustomer.routeId
        mVisited.salesmanId = mPreferenceManager!!.getUserId()
        mVisited.regionId = mCustomer.regionId
        mVisited.subRegionId = mCustomer.subregionId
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

        if (isOpen.equals("open")) {
            startActivity(
                Intent(this@AllDeliveryListActivity, CustomerDetailActivity::class.java)
                    .putExtra("customer_code", mCustomer.custCode)
                    .putExtra("visitedId", visitedId)
            )
//            showBottomDialog(mCustomer)
        }//1026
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
                callPostVisitAPI(jObj!!)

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
                    sendBroadcast(this@AllDeliveryListActivity.intent)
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