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
import com.elitesoft.salessystem.databinding.ActivityExpenseAddBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.Utils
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
import java.util.*
import kotlin.collections.ArrayList

class ExpenseAddActivity : BaseActivity() {

    lateinit var binding: ActivityExpenseAddBinding
    var expenseNo: String = ""
    var expenseTypeId: String = ""
    var expenseDate: String = ""
    var expRoute: String = ""
    var arrExpenseType: ArrayList<Expense> = ArrayList()
    var arrExpenseRoute: List<RouteData.Data> = ArrayList()
    private var builder: AlertDialog.Builder? = null
    var arrExpense = arrayOfNulls<String>(2)
    var arrRoute = arrayOfNulls<String>(2)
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
        binding = ActivityExpenseAddBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Add Expense")
        mCompressor = FileCompressor(this)
        try {
           /* expenseNo =
                Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.EXPENSE_FROM_LAST).toString(),
                    "expense"
                )*/
            expenseNo=db!!.generateExpenseNumber()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(applicationContext, "Expense ID not found!", Toast.LENGTH_SHORT).show()
        }
        binding.edtExNo.setText(expenseNo)

        getRouteList()

        arrExpenseType.clear()
        arrExpenseType = db!!.getAllExpenseType()
        var i = 0
        arrExpense = arrayOfNulls<String>(arrExpenseType.size)
        for (mExp in arrExpenseType) {
            arrExpense[i] = mExp.expenseType.toString()
            i++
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

        binding.btnAdd.setOnClickListener {

            if (isValid()) {

                var trip = mPreferenceManager!!.getString(Constants.TRIPID)
                if (trip == "") {
                    Utils.displayAlert(
                        this,
                        "Your journey has not started , Please load the van and start your journey"
                    )
                }else {

                    mPreferenceManager!!.setString(Constants.EXPENSE_FROM_LAST, expenseNo)


                    var mExpense: Expense = Expense()
                    mExpense.expenseNo = expenseNo
                    mExpense.expenseType = binding.txtExType.text.toString()
                    mExpense.expenseTypeId = expenseTypeId
                    mExpense.date = expenseDate + " " + Utils.getCurrentTime()
                    mExpense.amount = binding.edtAmount.text.toString()
                    mExpense.comment = binding.edtComment.text.toString()
                    mExpense.currency = mPreferenceManager!!.getUserInfo()!!.data.currency_id
                    mExpense.image1 = mImag1Path
                    mExpense.image2 = mImag2Path
                    mExpense.image3 = mImag3Path
                    mExpense.route = expRoute
                    mExpense.tripId = mPreferenceManager!!.getString(Constants.TRIPID)

                    db!!.insertExpense(mExpense)

                    val transaction = Transaction()
                    transaction.tr_type = Constants.TRANSACTION_TYPES.TT_EXPENSE_REQUEST
                    transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
                    transaction.tr_customer_num = ""
                    transaction.tr_customer_name = ""
                    transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                    transaction.tr_invoice_id = expenseNo
                    transaction.tr_order_id = expenseNo
                    transaction.tr_expense_id = expenseNo
                    transaction.tr_collection_id = ""
                    transaction.tr_pyament_id = ""
                    transaction.tr_printData = ""
                    transaction.tr_is_posted = "No"
                    db!!.insertTransaction(transaction)

                    finish()
                }
            }

        }

        binding.lytType.setOnClickListener {
            // setup the alert builder

            builder = AlertDialog.Builder(this@ExpenseAddActivity)
            builder!!.setTitle("Select Expense Type")
            builder!!.setItems(arrExpense,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtExType.text = arrExpenseType.get(which).expenseType
                    expenseTypeId = arrExpenseType.get(which).expenseTypeId!!

                })

            // create and show the alert dialog

            // create and show the alert dialog
            val dialog = builder!!.create()
            dialog.show()
        }

        binding.lytDate.setOnClickListener {
            showDateDialog()
        }

        binding.lytRoute.setOnClickListener {

            builder = AlertDialog.Builder(this@ExpenseAddActivity)
            builder!!.setTitle("Select Expense Route")
            builder!!.setItems(arrRoute,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtExRoute.text = arrExpenseRoute.get(which).route_name
                    expRoute = arrExpenseRoute.get(which).routeId!!.toString()

                })

            // create and show the alert dialog

            // create and show the alert dialog
            val dialog = builder!!.create()
            dialog.show()

        }
    }

    private fun showDateDialog() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                binding.txtExDate.text = "$year-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + String.format("%02d", dayOfMonth)
                expenseDate = "$year-" + String.format(
                    "%02d",
                    monthOfYear + 1
                ) + "-" + String.format("%02d", dayOfMonth)

            },
            year,
            month,
            day
        )

        dpd.show()
    }

    private fun isValid(): Boolean {

        if (binding.edtAmount.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Expense Amount!")
            return false
        } else if (binding.edtComment.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Comment!")
            return false
        } else if (expenseDate.isEmpty()) {
            showSnackBar(this, "Please Enter Expense date!")
            return false
        } else if (expenseTypeId.isEmpty()) {
            showSnackBar(this, "Please Select Expense type!")
            return false
        }/* else if (expRoute.isEmpty()) {
            showSnackBar(this, "Please Select Expense Route!")
            return false
        }*/else if(expenseNo=="0"){
            showSnackBar(this, "Please Generate Proper Expense Number!")
            return false
        }
        return true
    }

    private fun selectImage() {
        /*val items = arrayOf<CharSequence>("Take Photo", "Choose from Library", "Cancel")*/
        val items = arrayOf<CharSequence>("Take Photo", "Cancel")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this@ExpenseAddActivity)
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
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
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

    private fun getRouteList() {

        Log.e("plancustomer", "Route List")

        showOnlyProgressDialog()

        var mSalesManId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        var mURL = MyApplication.ROUTE_LIST + mSalesManId

        ApiClient.getClient(this).getSalesmanROuteList(mURL)
            .enqueue(object : Callback<RouteData> {
                override fun onResponse(
                    call: Call<RouteData>,
                    response: Response<RouteData>
                ) {

                    dismissDialog()
                    if (response.isSuccessful) {
                        arrExpenseRoute = ArrayList()
                        arrExpenseRoute = response.body()!!.data
                    }

                    getRouteName()
                }

                override fun onFailure(call: Call<RouteData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")\
                    dismissDialog()

                    getRouteName()
                }
            })
    }

    private fun getRouteName() {
        var i = 0
        arrRoute = arrayOfNulls<String>(arrExpenseRoute.size)
        for (mExp in arrExpenseRoute) {
            arrRoute[i] = mExp.route_name
            i++
        }
    }

}