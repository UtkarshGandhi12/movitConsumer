package com.elitesoft.salessystem.activity

import android.Manifest
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityCompetitorReportBinding
import com.elitesoft.salessystem.model.Competitior
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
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
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class CompetitorActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: ActivityCompetitorReportBinding
    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2

    var isImage1: Boolean = false
    var isImage2: Boolean = false
    var isImage3: Boolean = false
    var mImag1Path: String = ""
    var mImag2Path: String = ""
    var mImag3Path: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCompetitorReportBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(
            Intent(me, DashboardActivity::class.java).putExtra(
                "Type",
                "Home"
            )
        )
        finish()
    }

    private fun init() {

        setToolbarTitle("Competitor Details")
        mCompressor = FileCompressor(this)
        binding.btnLogin.setOnClickListener(this)
        binding.btnAddCompagin.setOnClickListener {
                selectImage()

        }


        binding.lytImg1.setOnClickListener {
            isImage1 = true
            isImage2 = false
            isImage3 = false
            selectImage()
        }

        binding.lytImg2.setOnClickListener {
            isImage1 = false
            isImage2 = true
            isImage3 = false
            selectImage()
        }

        binding.lytImg3.setOnClickListener {
            isImage1 = false
            isImage2 = false
            isImage3 = true
            selectImage()
        }
    }



    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnLogin -> {
                if (isValid()) {
                    //callLoginAPI()
                    var compNo= Utils.getCurrentDate()+Utils.getCurrentTime()
                    compNo=compNo.replace("-","")
                    compNo=compNo.replace(":","")

                    var mExpense: Competitior = Competitior()
                    mExpense.competitiorNo = compNo
                    mExpense.companyName = binding.edtCompnayName.text.toString()
                    mExpense.brandame = binding.edtBrand.text.toString()
                    mExpense.itemName = binding.edtItemName.text.toString()
                    mExpense.itemPrice = binding.edtPrice.text.toString()
                    mExpense.promotion = "1"
                    mExpense.note =binding.edtNotet.text.toString()
                    mExpense.image1 = mImag1Path
                    mExpense.image2 = mImag2Path
                    mExpense.image3 = mImag3Path
                    mExpense.route = ""

                    db!!.insertCompetitor(mExpense)

                    val transaction = Transaction()
                    transaction.tr_type = Constants.TRANSACTION_TYPES.TT_COMPETITIOR_REQUEST
                    transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
                    transaction.tr_customer_num = ""
                    transaction.tr_customer_name = ""
                    transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                    transaction.tr_invoice_id = ""
                    transaction.tr_order_id = compNo
                    transaction.tr_collection_id = ""
                    transaction.tr_pyament_id = ""
                    transaction.tr_printData = ""
                    transaction.tr_is_posted = "No"
                    db!!.insertTransaction(transaction)

                    //finish()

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
    }


    private fun isValid(): Boolean {

        if (binding.edtCompnayName.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Company Name!")
            return false
        } else if (binding.edtBrand.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Brand!")
            return false
        } else if (binding.edtItemName.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Item name!")
            return false
        } else if (binding.edtPrice.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Item price!")
            return false
        }/* else if (mPhotoFile == null || !mPhotoFile!!.exists()) {
            showSnackBar(this, "Please capture complain Image")
            return false
        }*/
        return true
    }

    private fun callLoginAPI() {
        showOnlyProgressDialog()
        var parts: MultipartBody.Part? = null
        // add dynamic amount
        Log.e("path",mPhotoFile!!.absolutePath)
            if (mPhotoFile!!.exists()) {
                parts = Utils.prepareFilePart("complaint_images",mPhotoFile)
            }

        ApiClient.getClient(this).postComititor(
            RequestBody.create(MediaType.parse("text/plain"), mPreferenceManager!!.getString(Constants.ROUTEID)),
            RequestBody.create(MediaType.parse("text/plain"), mPreferenceManager!!.getUserInfo()!!.data.salesman_id),
            RequestBody.create(MediaType.parse("text/plain"), binding.edtCompnayName.text.trim().toString()),
            RequestBody.create(MediaType.parse("text/plain"), binding.edtBrand.text.trim().toString()),
            RequestBody.create(MediaType.parse("text/plain"), binding.edtItemName.text.trim().toString()),
            RequestBody.create(MediaType.parse("text/plain"), binding.edtPrice.text.trim().toString()),
            RequestBody.create(MediaType.parse("text/plain"), "1"),
            RequestBody.create(MediaType.parse("text/plain"), binding.edtNotet.text.trim().toString()),
            RequestBody.create(MediaType.parse("text/plain"), "all"),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Latitude),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude),
            parts,
            parts,
            parts
            ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>
            ) {
                Log.e("response",response.body().toString())

                var mesg = response.body()!!.get("Message").asString
                Toast.makeText(this@CompetitorActivity,mesg,Toast.LENGTH_SHORT).show()

                dismissDialog()


            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()

                Utils.displayAlert(me, error.toString())
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)

            try {
                mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                if (isImage1) {
                    binding.icImg1.visibility = View.GONE
                    binding.icPhoto1.visibility = View.VISIBLE
                    binding.icPhoto1.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag1Path = mPhotoFile!!.absolutePath
                } else if (isImage2) {
                    binding.icImg2.visibility = View.GONE
                    binding.icPhoto2.visibility = View.VISIBLE
                    binding.icPhoto2.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag2Path = mPhotoFile!!.absolutePath
                } else {
                    binding.icImg3.visibility = View.GONE
                    binding.icPhoto3.visibility = View.VISIBLE
                    binding.icPhoto3.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag3Path = mPhotoFile!!.absolutePath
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
                } else if (isImage2) {
                    binding.icImg2.visibility = View.GONE
                    binding.icPhoto2.visibility = View.VISIBLE
                    binding.icPhoto2.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag2Path = mPhotoFile!!.absolutePath
                } else {
                    binding.icImg3.visibility = View.GONE
                    binding.icPhoto3.visibility = View.VISIBLE
                    binding.icPhoto3.setImageURI(Uri.fromFile(mPhotoFile))
                    mImag3Path = mPhotoFile!!.absolutePath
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
        val builder = AlertDialog.Builder(this@CompetitorActivity)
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