package com.elitesoft.salessystem.activity

import android.Manifest
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Build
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
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityAddCustomerBinding
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date

class EditCustomerActivity : BaseActivity() {

    lateinit var binding: ActivityAddCustomerBinding
    var mCustomerNo: String = ""
    var arrPaymentTerm: ArrayList<PaymentTermData.Data> = ArrayList()
    var arrTredingData: ArrayList<TredingData.Data> = ArrayList()
    var arrLanguageData: ArrayList<LanguageData.Data> = ArrayList()
    var arrCategoryData: ArrayList<CategoryData.Data> = ArrayList()
    var arrTerm = arrayOfNulls<String>(0)
    var arrTred = arrayOfNulls<String>(0)
    var arrlanguage = arrayOfNulls<String>(0)
    var arrCategory = arrayOfNulls<String>(0)
    var mRouteId = ""
    var mCountryId = ""
    var mCustomerType = ""
    var mPaymentTermId = ""
    var mCategoryId = ""
    var mlanguageId = ""
    var mTredingId = ""
    var mRegion = ""
    var mSubRegion = ""
    var mCity = ""
    var meftype = ""
    var meStatus = ""
    var mSubCategoryId = ""
    var customerObj: CustomerData.Data? = null
    var customerCode: String? = null
    private var builder: AlertDialog.Builder? = null
    var arrEfris = arrayOfNulls<String>(0)
    var arrCustStatus = arrayOfNulls<String>(0)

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
    }

    private fun init() {
        setToolbarTitle("Update Customer1")

        mRouteId = mPreferenceManager!!.getString(Constants.ROUTEID).toString()
        mCountryId = mPreferenceManager!!.getUserInfo()!!.data.country_id
        mCustomerType = mPreferenceManager!!.getUserInfo()!!.data.customer_type.toString()
        mRegion = mPreferenceManager!!.getString(Constants.REGIONID).toString()
        mSubRegion = mPreferenceManager!!.getString(Constants.SUB_REGIONID).toString()
        if (mPreferenceManager!!.getUserInfo()!!.data.city_id != null) {
            mCity = mPreferenceManager!!.getUserInfo()!!.data.city_id.toString()
        } else {
            mCity = ""
        }
        customerCode = intent.getStringExtra("customer_code")
        if (intent.getStringExtra("type").equals("Pending")) {
            customerObj = db!!.getPendingCustomerDetail(customerCode!!)
        } else {
            customerObj = db!!.getCustomerDetail(customerCode!!)
        }

        Log.e("customer", Gson().toJson(customerObj))
        binding.custStatus.visibility = View.VISIBLE

        getPaymentData()
        getlanguageData()
        getTredData()
        getCategoryData()
        getEFrISData()
        getCustStatusData()

        mCustomerNo = customerCode.toString()
//        binding.edtOutlet.text.toString(),
//        binding.edtOwenr.text.toString(),
        binding.edtOutlet.setText(customerObj!!.customerName.toString())
        binding.edtOwenr.setText(customerObj!!.customerName.toString())
        binding.edtEmail.setText(customerObj!!.email.toString())
        binding.edtMobile.setText(customerObj!!.phone.toString())
        binding.edtTin.setText(customerObj!!.tin_no.toString())
        binding.edtAddress.setText(customerObj!!.address.toString())
        binding.edtCustNumber.text = mCustomerNo
        binding.txtLanguage.text = customerObj!!.language_name

        binding.lytImg1.setOnClickListener {
            isImage1 = true
            selectImage()
        }


        binding.lytPaymentTerm.setOnClickListener {
            builder = AlertDialog.Builder(this@EditCustomerActivity)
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

        binding.lytCategory.setOnClickListener {
            try {
                builder = AlertDialog.Builder(this@EditCustomerActivity)
                builder!!.setTitle("Select Customer Category")
                builder!!.setItems(arrCategory,
                    DialogInterface.OnClickListener { dialog, which ->
                        binding.txtCategory.text = arrCategoryData.get(which).customer_category_name
                        mCategoryId = arrCategoryData.get(which).id!!.toString()

                    })

                // create and show the alert dialog

                // create and show the alert dialog
                val dialog = builder!!.create()
                dialog.show()
            }catch (e:Exception){}
        }

        if (binding.txtEFType.text.toString().trim() == "B2B") {
            meftype = "1"
        }   else if (binding.txtEFType.text.toString().trim() == "B2C") {
            meftype = "2"
        } else {
            meftype = "3"
        }

        binding.lytEfrtype.setOnClickListener {
            try {
                builder = AlertDialog.Builder(this@EditCustomerActivity)
                builder!!.setTitle("Select EFRIS Customer Type")
                builder!!.setItems(arrEfris,
                    DialogInterface.OnClickListener { dialog, which ->
                        binding.txtEFType.text = arrEfris[which]
                       // meftype = arrEfris[which]!!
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
            }catch (e:java.lang.Exception){}
        }

        binding.lytStatus.setOnClickListener {
            builder = AlertDialog.Builder(this@EditCustomerActivity)
            builder!!.setTitle("Select Customer Status")
            builder!!.setItems(arrCustStatus,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtStatus.text = arrCustStatus[which]
                    meStatus = arrCustStatus[which]!!
                })

            val dialog = builder!!.create()
            dialog.show()
        }

        binding.lytLanguage.setOnClickListener {
            builder = AlertDialog.Builder(this@EditCustomerActivity)
            builder!!.setTitle("Select Language")
            builder!!.setItems(arrlanguage,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtLanguage.text = arrLanguageData.get(which).language_name
                    mlanguageId = arrLanguageData.get(which).id!!.toString()
                })

            // create and show the alert dialog
            // create and show the alert dialog

            val dialog = builder!!.create()
            dialog.show()
        }

        for (i in 0 until arrTredingData.size) {
            if (customerObj!!.trading_center_id.equals(arrTredingData.get(i).id.toString())) {
                binding.txtTreding.text =
                    arrTredingData.get(i)!!.trading_center_code + " - " + arrTredingData.get(i)!!.trading_name
                mTredingId = customerObj!!.trading_center_id
            }
        }

        for (i in 0 until arrLanguageData.size) {
            if (customerObj!!.language_id.equals(arrLanguageData.get(i).id.toString())) {
                binding.txtLanguage.text = arrLanguageData.get(i)!!.language_name
                mlanguageId = customerObj!!.language_id
            }
        }

        for (i in 0 until arrCategoryData.size) {
            if (customerObj!!.customer_category_id.equals(arrCategoryData.get(i).id.toString())) {
                binding.txtCategory.text = arrCategoryData.get(i).customer_category_name
                mCategoryId = customerObj!!.customer_category_id
            }
        }


        for (i in 0 until arrLanguageData.size) {
            if (customerObj!!.language_id.equals(arrLanguageData.get(i).id.toString())) {
                binding.txtLanguage.text = arrLanguageData.get(i).language_name
                mlanguageId = customerObj!!.language_id
            }
        }
        for (i in 0 until arrPaymentTerm.size) {
            if (customerObj!!.customerType.equals(arrPaymentTerm.get(i).id.toString())) {
                binding.txtPaymentTerm.text = arrPaymentTerm!!.get(i).payment_term
                mPaymentTermId = customerObj!!.customerType

                binding.edtLimit.setText(customerObj!!.credit_limit.toString())
                binding.edtCreditDay.setText(customerObj!!.credit_days.toString())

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
            }
        }

        if (customerObj!!.efris_category == "1") {
            binding.txtEFType.text = arrEfris[0]
            meftype = arrEfris[0]!!
        } else if (customerObj!!.efris_category == "2") {
            binding.txtEFType.text = arrEfris[1]
            meftype = arrEfris[1]!!
        } else if (customerObj!!.efris_category == "3") {
            binding.txtEFType.text = arrEfris[2]
            meftype = arrEfris[2]!!
        } else {
            binding.txtEFType.text = arrEfris[0]
            meftype = arrEfris[0]!!
        }

        binding.lytTreding.setOnClickListener {
            builder = AlertDialog.Builder(this@EditCustomerActivity)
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

        binding.btnAdd.setText("Update Customer")
//        binding.txtLanguage.text =customerObj!!.l


        binding.btnAdd.setOnClickListener {

            if (isValid()) {

                db!!.addCustomer(
                    customerObj!!.customerId.toString(),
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
                    "Edit",
                    meftype,
                    binding.txtTreding.text.toString(),
                    binding.txtLanguage.text.toString(),
                    mImag1Path,
                    meStatus,
                    mSubCategoryId,
                    mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
                )

                //set Order Last Number
               // mPreferenceManager!!.setString(Constants.CUSTOMER_FROM_LAST, mCustomerNo)

                /* startActivity(
                     Intent(me, DashboardActivity::class.java).putExtra(
                         "Type",
                         "Customer"
                     )
                 )*/
                Toast.makeText(this, "Customer updated Successfully!", Toast.LENGTH_SHORT).show()
                CustomerDetailActivity.completedTask++
                finish()
            }


        }
    }

    private fun getEFrISData() {
        arrEfris = arrayOfNulls<String>(3)
        arrEfris[0] = "B2B"
        arrEfris[1] = "B2C"
        arrEfris[2] = "B2G"
    }

    private fun getCustStatusData() {
        arrCustStatus = arrayOfNulls<String>(2)
        arrCustStatus[0] = "Active"
        arrCustStatus[1] = "Inactive"
    }


    private fun getPaymentData() {
        arrPaymentTerm.clear()
        arrPaymentTerm = db!!.getPaymentTermDataList()
        arrTerm = arrayOfNulls<String>(0)
        arrTerm = arrayOfNulls<String>(arrPaymentTerm.size)
        var i = 0
        if (arrPaymentTerm.isNotEmpty()) {
            for (mExp in arrPaymentTerm) {
                arrTerm[i] = mExp.payment_term.toString()
                i++
            }
        }
    }

    private fun getlanguageData() {
        arrLanguageData.clear()
        arrLanguageData = db!!.getLanguageList()
        arrlanguage = arrayOfNulls<String>(0)
        arrlanguage = arrayOfNulls<String>(arrLanguageData.size)
        var i = 0
        if (arrLanguageData.isNotEmpty()) {
            for (mExp in arrLanguageData) {
                arrlanguage[i] = mExp.language_name.toString()
                i++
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
        }catch (e:java.lang.Exception){}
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
        val builder = AlertDialog.Builder(this@EditCustomerActivity)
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