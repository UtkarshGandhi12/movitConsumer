package com.elitesoft.salessystem.activity.Complain

import android.Manifest
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StrictMode
import android.os.StrictMode.VmPolicy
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
import com.elitesoft.salessystem.activity.CustomerDetailActivity
import com.elitesoft.salessystem.adapter.ComplaintImagePagerAdaptor
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityAddComplainBinding
import com.elitesoft.salessystem.model.Complaint
import com.elitesoft.salessystem.model.ComplaintType
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*


class AddComplainActivity : BaseActivity() {

    lateinit var binding: ActivityAddComplainBinding
    private var countPlus = 0
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2
    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    var arrImage = ArrayList<String>()
    private var arrCData: Array<String>? = null
    private var arrCIdData: Array<String>? = null
    private var arrIData: Array<String>? = null
    private var arrIIdData: Array<String>? = null
    var allItemList: ArrayList<ItemData.Data> = ArrayList()

    var allComplaintType: ArrayList<ComplaintType> = ArrayList()
    private var arrComTypeData: Array<String>? = null
    private var arrComIdData: Array<String>? = null

    var categoryId: String = ""
    var itemId: String = ""
    var complaintTypeId: String = ""
    var customerCode: String? = null
    var customerObj: CustomerData.Data? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddComplainBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        val builder = VmPolicy.Builder()
        StrictMode.setVmPolicy(builder.build())
        init()
        setClickEvent()
    }

    private fun init() {
        setToolbarTitle("Add Complaint")

        mCompressor = FileCompressor(this)
        customerCode = intent.getStringExtra("customer_code")
        customerObj = db!!.getCustomerDetail(customerCode!!)

        binding.stepView.setStepsNumber(3)
        binding.stepView.go(countPlus, true)
        binding.tvTitle.text = "Capture Image"

        allItemList = db!!.getAllItemList()
    }

    private fun setClickEvent() {

        binding.btnBack.setOnClickListener {
            if (countPlus == 2) {
                binding.viewCaptureImage.visibility = View.GONE
                binding.viewAddFeedback.visibility = View.VISIBLE
                binding.viewReview.visibility = View.GONE
                binding.tvTitle.text = "Add your complaint"
                countPlus--
                binding.stepView.go(countPlus, true)
            } else if (countPlus == 1) {
                binding.viewCaptureImage.visibility = View.VISIBLE
                binding.viewAddFeedback.visibility = View.GONE
                binding.viewReview.visibility = View.GONE
                binding.tvTitle.text = "Capture Image"
                countPlus--
                binding.stepView.go(countPlus, true)
            }
        }

        binding.layoutType.setOnClickListener {
            allComplaintType = ArrayList()
            allComplaintType.clear()
            allComplaintType = db!!.getAllComplaintType()


            var arrCUrData: ArrayList<String> = ArrayList()
            var arrCSUData: ArrayList<String> = ArrayList()
            for (mCData in allComplaintType) {
                arrCUrData.add(mCData.complaint_type_code!!+"-"+mCData.complaint_type_name!!)
                arrCSUData.add(mCData.complaint_type_id!!.toString())
            }
            arrComTypeData = arrCUrData.toArray(arrayOfNulls<String>(arrCUrData.size))
            arrComIdData = arrCSUData.toArray(arrayOfNulls<String>(arrCSUData.size))

            val builder = AlertDialog.Builder(this@AddComplainActivity)
            builder.setTitle("Select Complaint Type")
            builder.setItems(arrComTypeData) { dialog, which ->
                Log.e("value is", "" + which)
                binding.txtComType.text = arrComTypeData?.get(which) ?: ""
                complaintTypeId = arrComIdData?.get(which) ?: ""

            }
            builder.show()
        }


        binding.btnNext.setOnClickListener {
            if (countPlus == 0) {
                binding.viewCaptureImage.visibility = View.GONE
                binding.viewAddFeedback.visibility = View.VISIBLE
                binding.tvTitle.text = "Add your complaint"
                countPlus++
                binding.stepView.go(countPlus, true)
                binding.btnBack.visibility = View.VISIBLE
            } else if (countPlus == 1) {
                binding.viewCaptureImage.visibility = View.GONE
                binding.viewAddFeedback.visibility = View.GONE
                binding.viewReview.visibility = View.VISIBLE
                countPlus++
                binding.stepView.go(countPlus, true)
                binding.btnNext.setImageResource(R.drawable.ic_check_white)
                binding.tvTitle.text = "Review complaint"
                setReviewData()
            } else {

                val alertDialogBuilder =
                    android.app.AlertDialog.Builder(this@AddComplainActivity)
                alertDialogBuilder.setTitle("Alert")
                    .setMessage("Are you sure you want to submit complaint?")
                    .setCancelable(false)
                    .setPositiveButton(
                        "Yes"
                    ) { dialog, which ->
                        //strUnloadDate = UtilApp.getUnloadDate()
                        //Settings.setString(AppConstants.UNLOAD_DATE, strUnloadDate)

                        addComplaint()
                    }.setNegativeButton(
                        "No"
                    ) { dialog, which -> dialog.dismiss() }

                alertDialogBuilder.show()


            }
        }

        binding.layoutImage.setOnClickListener {
            selectImage()
        }

        binding.btnAddCompagin.setOnClickListener {
            if (arrImage.size < 1) {
                selectImage()
            } else {
                Toast.makeText(
                    applicationContext,
                    "You can upload max 1 images",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.layoutBrand.setOnClickListener {
            showCategoryDialog()
        }

        binding.layoutItem.setOnClickListener {
            if (categoryId.isNotEmpty()) {
                showItemDialog()
            }
        }

        var arrCategoryList = db!!.getAllBrand()
        var arrUrData: ArrayList<String> = ArrayList()
        var arrSUData: ArrayList<String> = ArrayList()
        for (mCData in arrCategoryList) {
            arrUrData.add(mCData.name!!)
            arrSUData.add(mCData.brandId!!.toString())
        }
        arrCData = arrUrData.toArray(arrayOfNulls<String>(arrUrData.size))
        arrCIdData = arrSUData.toArray(arrayOfNulls<String>(arrSUData.size))

    }

    private fun setReviewData() {

        val viewPagerAdapter = ComplaintImagePagerAdaptor(me, arrImage)
        binding.mRviewPager.adapter = viewPagerAdapter
        binding.dotRindicators.setViewPager(binding.mRviewPager)

        binding.tvAbout.text = binding.edtAbout.text.toString()
        binding.tvBrand.text = binding.txtBrand.text.toString()
        binding.tvItem.text = binding.txtItem.text.toString()
        binding.tvComplaint.text = binding.edtComplaint.text.toString()
    }

    private fun addComplaint() {

       /* var complaint_no =
            Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.COMPLAINT_FROM_LAST).toString(),
                "complaint"
            )*/

        var complaint_no=db!!.generateComplainNumber()

        var mComplaint = Complaint()
        mComplaint.complaintId = complaint_no
        mComplaint.category = categoryId
        mComplaint.customerId = customerObj!!.customerId!!.toString()
        mComplaint.title = binding.edtAbout.text.toString()
        mComplaint.description = binding.edtComplaint.text.toString()
        mComplaint.item = itemId
        mComplaint.itemName = binding.tvItem.text.toString()
        mComplaint.categoryName = binding.tvBrand.text.toString()
        mComplaint.status = "Open"
        mComplaint.responded_msg=""
        mComplaint.responded_date=""
        mComplaint.complaint_type_id=complaintTypeId
        mComplaint.complaint_type_name=binding.txtComType.text.toString()
        var strImages = ""
        if (arrImage.size > 0) {
            for (mData in arrImage) {
                if (strImages.isEmpty()) {
                    strImages = mData
                } else {
                    strImages = "$strImages,$mData"
                }
            }
        }
        mComplaint.images = strImages

        db!!.insertComplaint(mComplaint)

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_COMPLAINT_FEEDBACK
        transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = customerCode
        transaction.tr_customer_name = customerObj!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = mComplaint.complaintId
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = ""
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)

        //   db!!.updateCustomerTransaction(customerObj!!.userDetail!!.id.toString(), "Sales")

        db!!.updateCustomerTransaction(
            customerObj!!.customerId!!.toString(),
            "Sales",
            "API Fail"
        )
        //set Complaint Last Number
        mPreferenceManager!!.setString(Constants.COMPLAINT_FROM_LAST, complaint_no)
        CustomerDetailActivity.completedTask++
        finish()
    }

    private fun showCategoryDialog() {

        val builder = AlertDialog.Builder(this@AddComplainActivity)
        builder.setTitle("Select Brand")
        builder.setItems(arrCData) { dialog, which ->
            Log.e("value is", "" + which)
            binding.txtBrand.text = arrCData?.get(which) ?: ""
            categoryId = arrCIdData?.get(which) ?: ""
            getAllItem()
        }
        builder.show()
    }

    private fun showItemDialog() {

        val builder = AlertDialog.Builder(this@AddComplainActivity)
        builder.setTitle("Select Item")
        builder.setItems(arrIData) { dialog, which ->
            Log.e("value is", "" + which)
            binding.txtItem.text = arrIData?.get(which) ?: ""
            itemId = arrIIdData?.get(which) ?: ""
        }
        builder.show()
    }


    private fun getAllItem() {

        var arrItem = getBrandItem(categoryId)
        var arrUrData: ArrayList<String> = ArrayList()
        var arrSUData: ArrayList<String> = ArrayList()
        for (mData in arrItem!!) {
            arrUrData.add(mData.itemName)
            arrSUData.add(mData.itemId.toString())
        }
        arrIData = arrUrData.toArray(arrayOfNulls<String>(arrUrData.size))
        arrIIdData = arrSUData.toArray(arrayOfNulls<String>(arrSUData.size))

    }

    private fun getBrandItem(catId: String): ArrayList<ItemData.Data>? {
        val arrMItem = ArrayList<ItemData.Data>()
        for (i in allItemList!!) {
            if (i.brandId.toString() == catId) {
                arrMItem.add(i)
            }
        }
        return arrMItem
    }


    /**
     * Create file with current timestamp name
     * @throws IOException
     */
    @Throws(IOException::class)
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
        val mFileName = "SFA_" + timeStamp + "_"
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val mFile = File.createTempFile(mFileName, ".png", storageDir)
        return mFile
    }

    /**
     * Capture image from camera
     */
    private fun dispatchTakePictureIntent() {
      //  val takePictureIntent = Intent("android.media.action.IMAGE_CAPTURE")
        //takePictureIntent.putExtra("android.intent.extra.USE_FRONT_CAMERA", false)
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

    fun defaultpackage() {
        val packageManager: PackageManager = getPackageManager()
        val list = packageManager
            .getInstalledApplications(PackageManager.GET_UNINSTALLED_PACKAGES)
        for (n in list.indices) {
            if (list[n].flags and ApplicationInfo.FLAG_SYSTEM == 1) {
                if (list[n].loadLabel(packageManager).toString()
                        .equals("Camera", ignoreCase = true)
                ) {
                    var defaultCameraPackage = list[n].packageName
                    Log.e("package", "" + defaultCameraPackage)
                    break
                }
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
            try {
                mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            binding.layoutImage.visibility = View.GONE
            binding.layoutPager.visibility = View.VISIBLE
            binding.viewPager.visibility = View.VISIBLE
            binding.btnAddCompagin.visibility = View.VISIBLE
            arrImage.add(filePat)
            val viewPagerAdapter = ComplaintImagePagerAdaptor(me, arrImage)
            binding.viewPager.adapter = viewPagerAdapter
            binding.dotsIndicators.setViewPager(binding.viewPager)
        } else if (requestCode == REQUEST_GALLERY_PHOTO && resultCode == RESULT_OK) {
            val selectedImage = data!!.data
            try {
                mPhotoFile = mCompressor!!.compressToFile(
                    File(
                        Utils.getRealPathFromUri(
                            this,
                            selectedImage!!
                        )
                    )
                )
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            binding.layoutImage.visibility = View.GONE
            binding.layoutPager.visibility = View.VISIBLE
            binding.viewPager.visibility = View.VISIBLE
            binding.btnAddCompagin.visibility = View.VISIBLE
            arrImage.add(filePat)
            val viewPagerAdapter = ComplaintImagePagerAdaptor(me, arrImage)
            binding.viewPager.adapter = viewPagerAdapter
            binding.dotsIndicators.setViewPager(binding.viewPager)
        }
    }

    /**
     * Alert dialog for capture or select from galley
     */
    private fun selectImage() {
        val items = arrayOf<CharSequence>("Take Photo", "Cancel")
        val builder = AlertDialog.Builder(this@AddComplainActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Take Photo") {
                requestStoragePermission(true)
            } /*else if (items[item] == "Choose from Library") {
                requestStoragePermission(false)
            } */ else if (items[item] == "Cancel") {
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