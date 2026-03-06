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
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.model.BankData
import com.elitesoft.salessystem.model.BankDetails
import com.elitesoft.salessystem.model.CustomerData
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
import okio.Buffer
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.*


class CashDepositActivity : BaseActivity() {

    lateinit var binding: ActivityCashDepositeBinding
    var customerCode: String = ""
    var banKCode: String = ""
    var bankList: MutableList<String>? = ArrayList()
    var bankDetailsList: List<BankDetails.Results>? = ArrayList()
    var mCustomer: CustomerData.Data? = null
    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2
    var depositType = "0"
    var bank_name=""
    var arrBank: List<BankData.Data> = ArrayList()
    var bankCode: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        R.layout.activity_cash_deposite
        binding = ActivityCashDepositeBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Cash Deposit")
        //setNavigationView()
        //getBankName()
        getBank()
        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        mCompressor = FileCompressor(this)
        binding.btnAddCompagin.setOnClickListener {
            selectImage()

        }


        binding.lytPaymentType.setOnClickListener {
            showPaymentType()
        }
        binding.viewBankDeposit!!.visibility = View.VISIBLE
        binding.viewMobileMoney!!.visibility = View.GONE
        binding.viewBankAgent!!.visibility = View.GONE


        binding.btnDeposit.setOnClickListener {
            if (isValid()) {

                val alertDialogBuilder =
                    android.app.AlertDialog.Builder(this@CashDepositActivity)
                alertDialogBuilder
                    .setMessage("Are you sure you want to Deposit?")
                    .setCancelable(false)
                    .setPositiveButton("Yes",
                        DialogInterface.OnClickListener { dialog, which ->
                            dialog.dismiss()
                            var trip = mPreferenceManager!!.getString(Constants.TRIPID)
                            if (trip == "") {
                                Utils.displayAlert(
                                    this,
                                    "Your journey has not started , Please load the van and start your journey"
                                )
                            } else {
                                var cash_no = Utils.getCurrentTime()
                                cash_no = cash_no.replace(":", "")
                                //callDepositAPI()

                                db!!.addCashDeposit(
                                    cash_no,
                                    binding.edtRemark.text.trim().toString(),
                                    binding.edtDepositeAmount.text.trim().toString(),
                                    binding.edtDepositDate.text.trim().toString(),
                                    binding.edtAgentNumber.text.trim().toString(),
                                    binding.edtAgentName.text.trim().toString(),
                                    binding.edtRegisteredName.text.trim().toString(),
                                    binding.edtMobileNumber.text.trim().toString(),
                                    binding.edtMobileLine.text.trim().toString(),
                                    binding.edtAddress.text.trim().toString(),
                                    binding.edtBranch.text.trim().toString(),
                                    banKCode,
                                    depositType,
                                    mPhotoFile!!.absolutePath,
                                    bank_name,
                                    mPreferenceManager!!.getString(Constants.TRIPID).toString(),
                                    AppConstants.Latitude,
                                    AppConstants.Longitude
                                )


                                db!!.insertBankingReportCash(
                                    cash_no,
                                    binding.edtRemark.text.trim().toString(),
                                    binding.edtDepositeAmount.text.trim().toString(),
                                    binding.edtDepositDate.text.trim().toString(),
                                    binding.edtAgentNumber.text.trim().toString(),
                                    binding.edtAgentName.text.trim().toString(),
                                    binding.edtRegisteredName.text.trim().toString(),
                                    binding.edtMobileNumber.text.trim().toString(),
                                    binding.edtMobileLine.text.trim().toString(),
                                    binding.edtAddress.text.trim().toString(),
                                    binding.edtBranch.text.trim().toString(),
                                    bankCode,
                                    depositType,
                                    mPhotoFile!!.absolutePath,
                                    bank_name
                                )

                                val transaction = Transaction()
                                transaction.tr_type = Constants.TRANSACTION_TYPES.TT_CASH_DEPOSIT
                                transaction.tr_date_time =
                                    Utils.getCurrentDate() + " " + Utils.getCurrentTime()
                                transaction.tr_customer_num = cash_no
                                transaction.tr_customer_name = ""
                                transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                                transaction.tr_invoice_id = ""
                                transaction.tr_order_id = cash_no
                                transaction.tr_collection_id = ""
                                transaction.tr_pyament_id = ""
                                transaction.tr_printData = ""
                                transaction.tr_is_posted = "No"
                                db!!.insertTransaction(transaction)

                                Toast.makeText(
                                    this@CashDepositActivity,
                                    "Data Sent Successfully.",
                                    Toast.LENGTH_SHORT
                                ).show()

                               // clearAllData()
                                //startActivity(Intent(me, CashDepositActivity::class.java))
                                finish()

                            }
                        })
                    .setNegativeButton("No",
                        DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
                // create alert dialog
                // create alert dialog
                val alertDialog = alertDialogBuilder.create()
                // show it
                // show it
                alertDialog.show()

            }
        }
        binding.edtDepositDate.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)
            val dpd = android.app.DatePickerDialog(
                this,
                android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                    var text = String.format("%02d", dayOfMonth) + "-" + String.format(
                        "%02d",
                        monthOfYear + 1
                    ) + "-" + "$year"
                    binding.edtDepositDate.setText(text)
                },
                year,
                month,
                day
            )
            dpd.show()
        }


    }

    private fun setUpSpinner() {

        val dataAdapter = bankList?.let {
            ArrayAdapter<String>(
                applicationContext,
                R.layout.my_spinner_item, it
            )
        }
        dataAdapter!!.setDropDownViewResource(R.layout.my_spinner_item)
        binding.bankSpinner.adapter = dataAdapter

        binding.bankSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parentView: AdapterView<*>,
                selectedItemView: View,
                position: Int,
                id: Long
            ) {
                if (position != 0) {
                    bank_name=arrBank!![position - 1].bank_name.toString()
                    binding.edtBranch.setText(arrBank!![position - 1].branch)
                    binding.edtAccNumber.setText(arrBank!![position - 1].bank_account_number)
                    binding.edtAddress.setText(arrBank!![position - 1].address)
                    banKCode = arrBank!![position - 1].id.toString()
                    bankCode=arrBank!![position - 1].bank_code.toString()
                    System.out.println("bank--> "+banKCode)
                } else {
                    clearAllData()
                }
            }

            override fun onNothingSelected(parentView: AdapterView<*>) {
                // your code here
            }
        }
        binding.agentbankSpinner.adapter = dataAdapter

        binding.agentbankSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parentView: AdapterView<*>,
                    selectedItemView: View,
                    position: Int,
                    id: Long
                ) {
                    if (position != 0) {
                        bank_name=arrBank!![position - 1].bank_name.toString()
                        binding.edtagentBranch.setText(arrBank!![position - 1].branch)
                        binding.edtagentAccNumber.setText(arrBank!![position - 1].bank_account_number)
                        banKCode = arrBank!![position - 1].id.toString()
                    } else {
                        clearAllData()
                    }
                }

                override fun onNothingSelected(parentView: AdapterView<*>) {
                    // your code here
                }
            }
        binding.mobilebankSpinner.adapter = dataAdapter

        binding.mobilebankSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parentView: AdapterView<*>,
                    selectedItemView: View,
                    position: Int,
                    id: Long
                ) {
                    if (position != 0) {
                        bank_name=arrBank!![position - 1].bank_name.toString()
                        binding.edtMobileBranch.setText(arrBank!![position - 1].branch)
                        binding.edtMobileAccNumber.setText(arrBank!![position - 1].bank_account_number)
                        banKCode = arrBank!![position - 1].id.toString()
                    } else {
                        clearAllData()
                    }
                }

                override fun onNothingSelected(parentView: AdapterView<*>) {
                    // your code here
                }
            }

    }

    private fun getBank() {
        arrBank = ArrayList()
        arrBank = db!!.getAllBank()
        bankList!!.add("Select Bank")

        for (item in arrBank) {
            bankList!!.add(item.bank_code + "-" + item.bank_name)
        }
        setUpSpinner()

    }

    private fun getBankName() {

        Utils.showOnlyProgressDialog(this)
        var mWarehouseId = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.GET_BANK_DETAILS + mWarehouseId

        Log.e("request", mURL)
        ApiClient.getClient(this).getBankDetails(mURL)
            .enqueue(object : Callback<BankDetails> {
                override fun onResponse(
                    call: Call<BankDetails>,
                    response: Response<BankDetails>
                ) {
                    Log.e("response", Gson().toJson(response.body()))
                    if (response.isSuccessful) {

                        if (response.body()!!.API_Status == 1) {

                            bankList!!.add("Select Bank")
                            bankDetailsList = response.body()!!.Result
                            for (item in response.body()!!.Result) {
                                bankList!!.add(item.bank_code + "-" + item.bank_name)
                            }
                            setUpSpinner()

                        }
                    }

                    Utils.dismissDialog()


                }

                override fun onFailure(call: Call<BankDetails>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    Utils.dismissDialog()
                }
            })
    }

    private fun isValid(): Boolean {
        if (depositType.equals("0")) {
//            if (binding.edtBankName.text.toString().trim().isEmpty()) {
//                showSnackBar(this, "Please Enter bank name!")
//                return false
//            }
//            else
            if (binding.edtBranch.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter branch!")
                return false
            } else if (binding.edtAddress.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter address!")
                return false
            } else
                if (binding.edtDepositeAmount.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter deposit amunt")
                    return false
                } else if (binding.edtDepositDate.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter deposit date!")
                    return false
                } else if (binding.edtRemark.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter remark!")
                    return false
                } else if (mPhotoFile == null || !mPhotoFile!!.exists()) {
                    showSnackBar(this, "Please upload reciept")
                    return false
                }
        } else if (depositType.equals("1")) {
            if (binding.edtMobileLine.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter mobile line!")
                return false
            } else if (binding.edtMobileNumber.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter mobile number!")
                return false
            } else if (binding.edtRegisteredName.text.toString().trim().isEmpty()) {
                showSnackBar(this, "Please Enter registered name!")
                return false
            } else
                if (binding.edtDepositeAmount.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter deposit amunt")
                    return false
                } else if (binding.edtDepositDate.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter deposit date!")
                    return false
                } else if (binding.edtRemark.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter remark!")
                    return false
                } else if (mPhotoFile == null || !mPhotoFile!!.exists()) {
                    showSnackBar(this, "Please upload reciept")
                    return false
                }
        } else
            if (depositType.equals("2")) {
                if (binding.edtagentBranch.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter agent bank name!")
                    return false
                } else if (binding.edtAgentName.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter agent name!")
                    return false
                } else if (binding.edtAgentNumber.text.toString().trim().isEmpty()) {
                    showSnackBar(this, "Please Enter agent number!")
                    return false
                } else
                    if (binding.edtDepositeAmount.text.toString().trim().isEmpty()) {
                        showSnackBar(this, "Please Enter deposit amunt")
                        return false
                    } else if (binding.edtDepositDate.text.toString().trim().isEmpty()) {
                        showSnackBar(this, "Please Enter deposit date!")
                        return false
                    } else if (binding.edtRemark.text.toString().trim().isEmpty()) {
                        showSnackBar(this, "Please Enter remark!")
                        return false
                    } else if (mPhotoFile == null || !mPhotoFile!!.exists()) {
                        showSnackBar(this, "Please upload reciept")
                        return false
                    }
            }
        return true
    }

    private fun callDepositAPI() {
        showOnlyProgressDialog()
        var parts: MultipartBody.Part? = null
        // add dynamic amount
        Log.e("path", mPhotoFile!!.absolutePath)
        if (mPhotoFile!!.exists()) {
            parts = Utils.prepareFilePart("upload_receipt", mPhotoFile)
        }
        val map: HashMap<String, RequestBody> = HashMap()
        map["trip_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getString(Constants.TRIPID)
        )

        /* map["route_id"] = RequestBody.create(
             MediaType.parse("text/plain"),
             mPreferenceManager!!.getUserInfo()!!.data.route_id
         )*/
        map["route_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getString(Constants.ROUTEID)
        )
        map["region_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getString(Constants.REGIONID)
        )
        map["sub_region_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getString(Constants.SUB_REGIONID)
        )
        /*  map["warehouse_id"] = RequestBody.create(
              MediaType.parse("text/plain"),
              mPreferenceManager!!.getUserInfo()!!.data.warehouse_id.toString()
          )*/

        map["warehouse_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        )
        map["salesman_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getUserInfo()!!.data.salesman_id.toString()
        )
        try {
            map["vehicle_id"] = RequestBody.create(
                MediaType.parse("text/plain"),
                mPreferenceManager!!.getUserInfo()!!.data.vehicle_number.toString()
            )
        } catch (e: Exception) {
            map["vehicle_id"] = RequestBody.create(
                MediaType.parse("text/plain"),
                "0"
            )
        }
        map["currency_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getUserInfo()!!.data.currency_id.toString()


        )
        /*cash_no:String,
        remark: String,
        deposit_amount: String,
        deposit_date: String,
        agent_number: String,
        agent_name: String,
        registeres_name: String,
        mobile_number: String,
        mobile_line: String,
        address: String,
        branch: String,
        bank_name: String,
        deposit_type: String,
        upload_receipt: String*/

        map["remark"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtRemark.text.trim().toString()
        )
        map["deposit_amount"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtDepositeAmount.text.trim().toString()
        )
        map["deposit_date"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtDepositDate.text.trim().toString()
        )
        map["agent_number"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtAgentNumber.text.trim().toString()
        )
        map["agent_name"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtAgentName.text.trim().toString()
        )
        map["registeres_name"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtRegisteredName.text.trim().toString()
        )
        map["mobile_number"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtMobileNumber.text.trim().toString()
        )
        map["mobile_line"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtMobileLine.text.trim().toString()
        )
        map["address"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtAddress.text.trim().toString()
        )
        map["branch"] = RequestBody.create(
            MediaType.parse("text/plain"),
            binding.edtBranch.text.trim().toString()
        )
        map["bank_name"] = RequestBody.create(
            MediaType.parse("text/plain"),
            banKCode
        )
//        if (depositType.equals("0")) {
//            map["bank_name"] = RequestBody.create(
//                MediaType.parse("text/plain"),
//                binding.edtBankName.text.trim().toString()
//            )
//        } else {
//            map["bank_name"] = RequestBody.create(
//                MediaType.parse("text/plain"),
//                binding.edtAgentBankName.text.trim().toString()
//            )
//        }
        map["deposit_type"] = RequestBody.create(MediaType.parse("text/plain"), depositType)

        map["latitude"] = RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude)
        map["longitude"] = RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude)

        map.forEach { (key, value) ->
            println("Key: $key, Value: ${requestBodyToString(value)}")
        }
        println(map.toString())

        ApiClient.getClient(this).postSaveDeposit(
            map,
            parts
        ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>
            ) {
                Log.e("response", response.body().toString())

                var mesg = response.body()!!.get("Message").asString
                Toast.makeText(this@CashDepositActivity, mesg, Toast.LENGTH_SHORT).show()

                dismissDialog()
                startActivity(Intent(this@CashDepositActivity, DashboardActivity::class.java))
                finish()

            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()

                Utils.displayAlert(me, error.toString())
            }
        })
    }

    fun clearAllData() {
        binding.edtRemark.setText("")
        binding.edtDepositeAmount.setText("")
        binding.edtDepositDate.setText("")

        binding.edtAgentNumber.setText("")
        binding.edtAgentName.setText("")
        binding.edtRegisteredName.setText("")
        binding.edtMobileNumber.setText("")
        binding.edtMobileLine.setText("")
        binding.edtAddress.setText("")
        binding.edtBranch.setText("")
        binding.edtAccNumber.setText("")
        binding.edtMobileBranch.setText("")
        binding.edtMobileAccNumber.setText("")
        binding.edtagentBranch.setText("")
        binding.edtagentAccNumber.setText("")
        binding.bankSpinner.setSelection(0)
        binding.agentbankSpinner.setSelection(0)
        binding.mobilebankSpinner.setSelection(0)
    }

    private fun showPaymentType() {
        val items = arrayOf<CharSequence>("Bank Deposit", "Mobile Money", "Bank Agent")
        val builder = AlertDialog.Builder(this@CashDepositActivity)
        builder.setItems(items) { dialog, item ->
            if (items[item] == "Bank Deposit") {
                binding.viewBankDeposit.visibility = View.VISIBLE
                binding.viewMobileMoney.visibility = View.GONE
                binding.viewBankAgent.visibility = View.GONE
                binding.txtPaymentType.text = "Bank Deposit"
                depositType = "0"
                clearAllData()

                binding.lblBankname.visibility = View.VISIBLE
                binding.layBankname.visibility = View.VISIBLE
                binding.lblbankBranch.visibility = View.VISIBLE
                binding.laybankBranch.visibility = View.VISIBLE
                binding.lblBankBranch1.visibility = View.VISIBLE
                binding.layBankBranch1.visibility = View.VISIBLE

            } else if (items[item] == "Mobile Money") {
                binding.viewBankDeposit.visibility = View.GONE
                binding.viewMobileMoney.visibility = View.VISIBLE
                binding.viewBankAgent.visibility = View.GONE
                binding.txtPaymentType.text = "Mobile Money"
                depositType = "1"
                clearAllData()

                binding.lblBankname.visibility = View.GONE
                binding.layBankname.visibility = View.GONE
                binding.lblbankBranch.visibility = View.GONE
                binding.laybankBranch.visibility = View.GONE
                binding.lblBankBranch1.visibility = View.GONE
                binding.layBankBranch1.visibility = View.GONE
            } else {
                binding.viewBankDeposit.visibility = View.GONE
                binding.viewMobileMoney.visibility = View.GONE
                binding.viewBankAgent.visibility = View.VISIBLE
                binding.txtPaymentType.text = "Bank Agent"
                depositType = "2"
                clearAllData()

                binding.lblBankname.visibility = View.VISIBLE
                binding.layBankname.visibility = View.VISIBLE
                binding.lblbankBranch.visibility = View.VISIBLE
                binding.laybankBranch.visibility = View.VISIBLE
                binding.lblBankBranch1.visibility = View.VISIBLE
                binding.layBankBranch1.visibility = View.VISIBLE
            }

            dialog.dismiss()
        }
        builder.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
            try {
                mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                binding.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            binding.layoutImage.visibility = View.GONE
            binding.btnAddCompagin.visibility = View.VISIBLE
            binding.selectedImage.visibility = View.VISIBLE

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
                binding.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            binding.layoutImage.visibility = View.GONE

            binding.selectedImage.visibility = View.VISIBLE
            binding.btnAddCompagin.visibility = View.VISIBLE

        }
    }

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

    private fun selectImage() {
        val items = arrayOf<CharSequence>("Take Photo", "Cancel")
        val builder = AlertDialog.Builder(this@CashDepositActivity)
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

    fun requestBodyToString(requestBody: RequestBody?): String {
        return try {
            val buffer = Buffer()
            requestBody?.writeTo(buffer)
            buffer.readString(Charset.forName("UTF-8"))
        } catch (e: Exception) {
            "Unable to convert RequestBody to string"
        }
    }
}