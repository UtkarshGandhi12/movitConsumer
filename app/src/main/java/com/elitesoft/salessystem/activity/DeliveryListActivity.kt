package com.elitesoft.salessystem.activity

import android.Manifest
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.AsyncTask
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityDeliveryListBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.databinding.RowDeliveryListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.DeliveryData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.Gson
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

class DeliveryListActivity : BaseActivity() {

    lateinit var binding: ActivityDeliveryListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allDelivery: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null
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

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        binding.btnRefresh.setOnClickListener {

            getDeliveryList()

        }
    }

    private fun getData() {
        allDelivery.clear()
        allDelivery = db!!.getAllCustomerDeliveryList(mCustomer!!.customerId.toString())
        Log.e("data", Gson().toJson(allDelivery))

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allDelivery!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowDeliveryListItemBinding) {
                    val mData = allDelivery!![position]
                    (holder.binding as RowDeliveryListItemBinding).item = mData

                    if (mData.status != "1") {
                        (holder.binding as RowDeliveryListItemBinding).imgVerified.visibility =
                            View.GONE
                    } else {
                        (holder.binding as RowDeliveryListItemBinding).imgVerified.visibility =
                            View.VISIBLE
                    }


                    holder.binding.executePendingBindings()

                    (holder.binding as RowDeliveryListItemBinding).tvOrderDate.text =
                        "Delivery Amount : " + Utils.getCurrency(this@DeliveryListActivity) + " " + Utils.getCurrencyFormate(
                            this@DeliveryListActivity!!,
                            mData.total!!.toFloat()
                        )

                    holder.binding.root.setOnClickListener {


                        /*  if (mData.status == "Pending") {
                              var orderItemList = db!!.getAllDeliveryItem(mData.orderNo!!)
                              if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("25")||mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("1")){
                                  deliveryId = mData.orderType.toString()
                                  if (!mData.loadStatus!!.toLowerCase().equals("delivered")){
                                      showCustomerSignCapture()
                                  }else{
                                      Toast.makeText(this@DeliveryListActivity,"Order already delivered",Toast.LENGTH_SHORT).show()
                                  }

                              }else
                              {
                                  startActivity(
                                      Intent(
                                          this@DeliveryListActivity,
                                          OrderConfirmActivity::class.java
                                      ).apply {
                                          this.putExtra("orderItemList", Gson().toJson(orderItemList))
                                          this.putExtra("Type", "Delivery")
                                          this.putExtra("deliveryNo", mData.orderNo)
                                          this.putExtra("customerCode", customerCode)
                                      })
                              }
                          }*/

                        System.out.println("status--> " + mData.status)
                        if (mData.status != "1") {
                            var orderItemList = db!!.getAllDeliveryItem(mData.orderNo!!)
                            if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("2") || mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals(
                                    "25"
                                ) || mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals(
                                    "1"
                                )
                            ) {
                                deliveryId = mData.orderType.toString()
                                if (!mData.loadStatus!!.toLowerCase().equals("delivered")) {
                                    //showCustomerSignCapture()
                                    startActivity(
                                        Intent(
                                            this@DeliveryListActivity,
                                            OrderConfirmActivity::class.java
                                        ).apply {
                                            this.putExtra(
                                                "orderItemList",
                                                Gson().toJson(orderItemList)
                                            )
                                            this.putExtra("Type", "AllDelivery")
                                            this.putExtra("loadStatus", mData.loadStatus)
                                            this.putExtra("deliveryNo", mData.orderType)
                                            this.putExtra("customerCode", mData.customerId)

                                        })
                                } else {
                                    Toast.makeText(
                                        this@DeliveryListActivity,
                                        "Order already delivered",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }

                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_delivery_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@DeliveryListActivity)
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
                    getAsyncTask(this@DeliveryListActivity)
                task.execute("")
            } else {
                val alertDialogBuilder = AlertDialog.Builder(this@DeliveryListActivity)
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

    private fun getDeliveryList() {

        showOnlyProgressDialog()

        Log.e("API CALL", "Delivery Call")

        var mROuteId = mPreferenceManager!!.getUserId()
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        var mURL = MyApplication.DELIVERY_LIST + mSalesmanId

        ApiClient.getClient(this).getDeliveryList(mURL)
            .enqueue(object : Callback<DeliveryData> {
                override fun onResponse(
                    call: Call<DeliveryData>,
                    response: Response<DeliveryData>
                ) {
                    Log.e("API delivery", Gson().toJson(response))
                    if (response.isSuccessful) {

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

    class getAsyncTask internal constructor(context: DeliveryListActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<DeliveryListActivity> =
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

        val dialog = Dialog(this@DeliveryListActivity)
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
        val builder = androidx.appcompat.app.AlertDialog.Builder(this@DeliveryListActivity)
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
                Toast.makeText(this@DeliveryListActivity, mesg, Toast.LENGTH_SHORT).show()
                db!!.updateDelvieryLoadStatus(deliveryId)


                dismissDialog()
            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()

                Utils.displayAlert(me, error.toString())
            }
        })
    }
}