package com.elitesoft.salessystem.activity

import DiscountData
import DiscountNewData
import android.Manifest
import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.drawable.ColorDrawable
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.*
import android.print.*
import android.provider.MediaStore
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aisino.taxcode.skm
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.exchange.AddExchangeActivity
import com.elitesoft.salessystem.activity.exchange.ExchangeConfirmActivity
import com.elitesoft.salessystem.activity.exchange.ExchangeSalesActivity
import com.elitesoft.salessystem.activity.sample.SampleSaleActivity
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityOrderConfirmBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.databinding.ItemPrintAdapterBinding
import com.elitesoft.salessystem.databinding.RowPreviewItemBinding
import com.elitesoft.salessystem.interfaces.OnSearchableDialog
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.printer.PrintLog
import com.elitesoft.salessystem.printer.TanzaniaPrintLog
import com.elitesoft.salessystem.printer.TanzaniaPrintLogDisplay
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.sync.SyncData.Companion.TAG
import com.elitesoft.salessystem.utils.FileCompressor
import com.elitesoft.salessystem.utils.PrinterHelper
import com.elitesoft.salessystem.utils.PrinterHelperDisplay
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.ref.WeakReference
import java.lang.reflect.Type
import java.text.SimpleDateFormat
import java.util.*


class OrderConfirmActivity : BaseActivity() {

    lateinit var binding: ActivityOrderConfirmBinding
    var mType: String = ""
    var orderItemsList: ArrayList<ItemData.Data> = ArrayList()
    var returnItemsList: ArrayList<ItemData.Data> = ArrayList()
    var orderViewItemsList: ArrayList<ItemData.Data> = ArrayList()
    private var mAdapter: CommonAdapter<ItemData.Data>? = null
    var orderAmt: Float = 0f
    var vatAmt: Double = 0.0
    var netAmt: Double = 0.0
    var grossAmt: Double = 0.0
    var exciseAmt: Float = 0f
    var itemDiscountAmt: Double = 0.0
    var basisAmount: Double = 0.0
    var discountAmt: Double = 0.0
    var totalAmt: Double = 0.0
    var loadNo: String = ""
    var invoiceNo:String=""
    var orderDate: String = Utils.getCurrentTimeInPattern("yyyy-MM-dd")
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var deliveryNo: String = ""
    var delveryDates: String = ""
    var orderdate: String = ""
    var bmpSign: Bitmap? = null
    var imageDialogbinding: DialogCustImageBinding? = null
    var strDigitSign: File? = null
    var mPhotoFile: File? = null
    var mCompressor: FileCompressor? = null
    var isDiscountApplied = false
    private val TAKE_PHOTO_REQUEST = 1
    private val REQUEST_GALLERY_PHOTO = 2
    var printer_configue: String = ""
    var draft_invoice: String = "0"

    private var jsonArray: JSONArray? = null

    private var DEVICE_NUMBER = ""

    private var mURAInvNo: String? = ""
    private var mVEFCode: String? = ""
    private var mDeviceId: String? = ""
    private var mQRCode: String? = ""
    private var mInvoiceType: String? = "No"
    private var mInvoiceDrft: String? = ""
    var mReturnType: String? = ""
    var minvoiceReturnId: String? = ""
    var invoice_payment: String = "0"
    var select_option: String = "0"

    var isImage1: Boolean = false
    var isImage2: Boolean = false

    var mImag1Path: String = ""
    var mImag2Path: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderConfirmBinding.inflate(
            LayoutInflater.from(this), baseBinding.frameContainer, true
        )
        init()
    }

    fun callbackFunctionExchange() {
        //finish()
        /* if(mType=="ReturnInvoice"){
             ReturnWithInvoiceItemActivity.isOrderCreated = true
         }else{
             AddStockActivity.isOrderCreated = true
         }*/
        finish()
    }

    fun callbackFunction() {
        //finish()
        /* if(mType=="ReturnInvoice"){
             ReturnWithInvoiceItemActivity.isOrderCreated = true
         }else{
             AddStockActivity.isOrderCreated = true
         }*/
        finish()
    }

    fun callbackFunctionPrint() {
        //finish()
        /* if(mType=="ReturnInvoice"){
             ReturnWithInvoiceItemActivity.isOrderCreated = true
         }else{
             AddStockActivity.isOrderCreated = true
         }*/
        dismisDialog()
    }

    fun callback() {
        //finish()
        var mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())
        if (mCustomerType == "3") {/* callPaymentActivity()*/
            callDirectPaymentActivity(mOrder_callback)
        } else {


            Thread { // Prepare the looper before creating the handler
                Looper.prepare()

                // Now create the handler
                val handler: Handler = object : Handler(Looper.myLooper()!!) {
                    override fun handleMessage(msg: Message) {
                        // Handle your message here
                    }
                }

                // You can now use the handler to post messages or runnables
                handler.post {
                    // Your code here

                    if (invoice_payment == "1") {
                        callDirectPaymentActivity(mOrder_callback)
                    } else {
                        db!!.insertInvoice(mOrder_callback, orderItemsList)

                        db!!.markForInvoicePost(loadNo)

                        val transaction = Transaction()
                        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST
                        transaction.tr_date_time = orderdate
                        transaction.tr_date_delivery = delveryDates
                        transaction.tr_customer_num = mCustomer!!.customerCode
                        transaction.tr_customer_name = mCustomer!!.customerName
                        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                        transaction.tr_invoice_id = loadNo
                        transaction.tr_order_id = ""
                        transaction.tr_collection_id = ""
                        transaction.tr_pyament_id = ""
                        transaction.tr_printData = ""
                        transaction.tr_is_posted = "No"
                        db!!.insertTransaction(transaction)

                        db!!.addOutstanding(
                            loadNo,
                            "",
                            Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                            mCustomer!!.customerId.toString(),
                            totalAmt.toString()
                        )
                        // }
                        finish()
                    }

                    /*   val alertDialogBuilder = AlertDialog.Builder(this@OrderConfirmActivity)
                       alertDialogBuilder.setTitle("Alert")
                           .setMessage("Do you want to collect the payment?")
                           .setCancelable(false)
                           .setPositiveButton("Yes") { dialog, which ->
                               dialog.dismiss()
                               callDirectPaymentActivity(mOrder_callback)
                           }
                           .setNegativeButton("No") { dialog, which ->

                               var outStand =
                                   db!!.getCustomerTotalOutstandingAmt(mCustomer!!.customerId.toString())

                               var creditlint = 0.0
                               try {
                                   creditlint = mCustomer!!.credit_limit.toDouble()
                               } catch (e: Exception) {
                                   creditlint = 0.0
                               }
                               System.out.println("amount--> " + creditlint)

                               var total = outStand.toDouble() + totalAmt


                               if (creditlint.toDouble() == 0.0) {

                                   displayCreditlimitAlert(
                                       this@OrderConfirmActivity,
                                       "Your Creditlimit is over pay cash or terminate the transection",
                                       mOrder_callback
                                   )
                               } else if (creditlint.toDouble() <= total) {
                                   displayCreditlimitAlert(
                                       this@OrderConfirmActivity,
                                       "Your Creditlimit is over pay cash or terminate the transection",
                                       mOrder_callback
                                   )
                               } else {
                                   db!!.insertInvoice(mOrder_callback, orderItemsList)

                                   db!!.markForInvoicePost(loadNo)

                                   val transaction = Transaction()
                                   transaction.tr_type = Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST
                                   transaction.tr_date_time = orderdate
                                   transaction.tr_date_delivery = delveryDates
                                   transaction.tr_customer_num = mCustomer!!.customerCode
                                   transaction.tr_customer_name = mCustomer!!.customerName
                                   transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                                   transaction.tr_invoice_id = loadNo
                                   transaction.tr_order_id = ""
                                   transaction.tr_collection_id = ""
                                   transaction.tr_pyament_id = ""
                                   transaction.tr_printData = ""
                                   transaction.tr_is_posted = "No"
                                   db!!.insertTransaction(transaction)

                                   db!!.addOutstanding(
                                       loadNo,
                                       "",
                                       Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                                       mCustomer!!.customerId.toString(),
                                       totalAmt.toString()
                                   )
                                   // }
                                   dialog.dismiss()
                                   finish()
                               }

                           }
                       // create alert dialog
                       var alertDialog = alertDialogBuilder.create()
                       // show it
                       alertDialog.show()*/
                }

                // Start the loop
                Looper.loop()
            }.start()
        }

    }

    private fun init() {
        mType = intent.getStringExtra("Type")!!
        mCompressor = FileCompressor(this)
        if (mType == "Stock") {
            setToolbarTitle("Product Request")
            binding.layDiscountStock.visibility = View.GONE
        } else if (mType == "Order") {
            setToolbarTitle("Order Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
        } else if (mType == "Return") {
            setToolbarTitle("Return Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
            mReturnType = intent.getStringExtra("returnType").toString()
            if (mReturnType == "ReturnFDN") {
                mReturnType = "fdn"
                minvoiceReturnId = intent.getStringExtra("invoiceReturnId").toString()
            }
        } else if (mType == "ReturnInvoice") {
            setToolbarTitle("Return Against Invoice Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
        } else if (mType == "Exchange") {
            setToolbarTitle("Invoice Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
            val strObj = intent!!.getStringExtra("returnItemList")
            val listOfUomrType: Type = object : TypeToken<List<ItemData.Data?>?>() {}.type
            returnItemsList = Gson().fromJson(strObj, listOfUomrType)

        } else if (mType == "Sale") {
            setToolbarTitle("Invoice Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)
            try {
                draft_invoice = intent.getStringExtra("orderNo") ?: ""
                mInvoiceDrft = intent.getStringExtra("invoiceType").toString()
            } catch (e: Exception) {
                draft_invoice = "0"
            }
            System.out.println("draft--> " + draft_invoice)

        } else if (mType == "SampleSale") {
            setToolbarTitle("Sample Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)

        } else if (mType == "Delivery") {
            setToolbarTitle("Delivery Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            deliveryNo = intent.getStringExtra("deliveryNo").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)

        } else if (mType == "AllDelivery") {
            setToolbarTitle("Delivery Preview")
            customerCode = intent.getStringExtra("customerCode").toString()
            deliveryNo = intent.getStringExtra("deliveryNo").toString()
            mCustomer = db!!.getCustomerDetail(customerCode)

        } else {
            setToolbarTitle("Add Depot Supply")
        }

        val strObj = intent!!.getStringExtra("orderItemList")
        val listOfUomType: Type = object : TypeToken<List<ItemData.Data?>?>() {}.type

        orderItemsList = Gson().fromJson(strObj, listOfUomType)
        printer_configue = mPreferenceManager!!.getString(Constants.PRINTER_CONFIGURE).toString()
        System.out.println("check-->" + printer_configue)

        orderViewItem()
        if (mPreferenceManager!!.getString(AppConstants.CUSTOMER_WISE_DISCOUNT) == "0") {
            calculateOrderPrice()
        } else {
            if (mType == "Sale" || mType == "Order") {
                calculateOrderPriceDiscount()
            } else {
                calculateOrderPrice()
            }
        }

        setUpRecycler()

        binding.txtTotalItemSelect.text = orderItemsList.size.toString()

        if (mType == "SampleSale") {
            binding.lytGross.visibility = View.GONE
            binding.lytTotal.visibility = View.GONE
        }

        if (mType == "Return" || mType == "Sale" || mType == "Exchange" || mType == "ReturnInvoice") {
            mDeviceId = getIMEIDeviceId(this@OrderConfirmActivity)
            if (mDeviceId != null) {
                Log.e("EFRIS DediveId", mDeviceId!!)
            }

            var str_item_name: String = ""

            str_item_name = orderItemsList.get(0).itemName
            str_item_name = str_item_name.replace("-", "")
            str_item_name = str_item_name.replace(" ", "")

            if (str_item_name.length > 22) {
                str_item_name = str_item_name.substring(0, 20)
            }

            if (mPreferenceManager!!.getString(Constants.FDN_INTEGRATE) == "1") {
                //URA Distribute
                DEVICE_NUMBER = mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN).toString()
                System.out.println("tin-->" + DEVICE_NUMBER)

                mURAInvNo = skm.GetInvoiceNumber(DEVICE_NUMBER)
                Log.e("EFRIS Invoice No", mURAInvNo!!)
                mPreferenceManager!!.setString(Constants.FDN_NO, mURAInvNo.toString())

                mVEFCode = skm.GetVerificationCode(mURAInvNo)
                Log.e("EFRIS VEri Code:", mVEFCode!!)

                mQRCode = skm.GetInvoiceQRCode(
                    "1",
                    Utils.getCurrentDateQRCODE(),
                    mURAInvNo,
                    "" + Math.round(totalAmt),
                    "" + Math.round(vatAmt),
                    mDeviceId,
                    mURAInvNo,
                    mCustomer!!.tin_no,
                    mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME),
                    mCustomer!!.customerName,
                    str_item_name
                )
            }

            Log.e("EFRIS QRCode", mQRCode!!)
        }

        if (mType == "Sale") {
            binding.btnPrint.visibility = View.VISIBLE
            binding.btnDraft.visibility = View.VISIBLE
            binding.txtPrint.text = "Print"
        } else if (mType == "Return") {
            binding.btnImage.visibility = View.VISIBLE
        } else {
            binding.btnPrint.visibility = View.GONE
            binding.btnImage.visibility = View.GONE
            binding.btnDraft.visibility = View.GONE
        }
        binding.btnPrint.setOnClickListener {
            showAlertPrintDialog("1")
        }

        binding.btnDraft.setOnClickListener {
            showDraftAlertDialog("0")
        }
        binding.btnImage.setOnClickListener {
            // selectImage()
            uploadReturnImage()
        }
        binding.btnProceed.setOnClickListener {

            if (mType == "Stock") {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                orderDate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year"
                showStockPreview()
                // insertStockRequest()
            } else if (mType == "Order") {
                //popUp screen for confirmation
                displayAlertOrder(
                    this@OrderConfirmActivity, "Are you sure you want to confirm this  order?"
                )

            } else if (mType == "Return") {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                orderdate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year"


                showOrderPreview("Return", orderdate, "")
                //insertReturnRequest()
            } else if (mType == "ReturnInvoice") {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                orderdate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year"


                showOrderPreview("ReturnInvoice", orderdate, "")
                //insertReturnRequest()
            } else if (mType == "Sale") {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)
                val hr = c.get(Calendar.HOUR_OF_DAY)
                val min = c.get(Calendar.MINUTE)
                val sec = c.get(Calendar.SECOND)

                orderdate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year" + " " + hr + ":" + min + ":" + sec
                //  insertInvoiceRequest()
                showOrderPreview("Sale", orderdate, "")
            } else if (mType == "SampleSale") {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)
                val hr = c.get(Calendar.HOUR_OF_DAY)
                val min = c.get(Calendar.MINUTE)
                val sec = c.get(Calendar.SECOND)

                orderdate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year" + " " + hr + ":" + min + ":" + sec
                insertSampleRequest()
            } else if (mType == "Return") {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                orderdate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year"


                showOrderPreview("Return", orderdate, "")
                //insertReturnRequest()
            } else if (mType == "Exchange") {/*  val c = Calendar.getInstance()
                  val year = c.get(Calendar.YEAR)
                  val month = c.get(Calendar.MONTH)
                  val day = c.get(Calendar.DAY_OF_MONTH)
                  val hr = c.get(Calendar.HOUR_OF_DAY)
                  val min = c.get(Calendar.MINUTE)
                  val sec = c.get(Calendar.SECOND)

                  orderdate = String.format("%02d", day) + "-" + String.format(
                      "%02d",
                      month + 1
                  ) + "-" + "$year" + " " + hr + ":" + min + ":" + sec
                  insertInvoiceRequest()*/
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                orderdate = String.format("%02d", day) + "-" + String.format(
                    "%02d", month + 1
                ) + "-" + "$year"
                calculateReturnPrice()
                if (return_total == invoice_total) {/* insertExchangeReturnRequest("0")*/
                    showOrderPreview("Exchange", "", "")
                } else {
                    Toast.makeText(
                        this, "Invoice amount must be same as return amount.", Toast.LENGTH_SHORT
                    ).show()
                }


                //showOrderPreview("Return", orderdate, "")
            } else if (mType == "Delivery") {
                if (checkStockAavilable()) {
                    showOrderPreview("Invoice", "", "")
                    //insertInvoiceRequest()
                } else {
                    Toast.makeText(this, "Stock not available", Toast.LENGTH_SHORT).show()
                }

            } else if (mType == "AllDelivery") {
                if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("2") || mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals(
                        "25"
                    ) || mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals(
                        "1"
                    )
                ) {
//                deliveryId = mData.orderType.toString()
                    if (!intent.getStringExtra("loadStatus").toString().toLowerCase()
                            .equals("delivered")
                    ) {
                        var qrCode = db!!.getDeliveryINvoiceQR(deliveryNo)/*if (qrCode.isEmpty()) {
                            displayAlert(
                                this,
                                "FDN Number is not generated yet. Please contact Account Manager."
                            )
                        } else {
                            showCustomerSignCapture()
                        }*/
                        showCustomerSignCapture()
                        //addVariance()

                    } else {
                        Toast.makeText(
                            this@OrderConfirmActivity, "Order already delivered", Toast.LENGTH_SHORT
                        ).show()
                    }

                }

            } else {
                Utils.dialogPrint(this, object : OnSearchableDialog {

                    override fun onItemSelected(selection: String?) {

                        if (selection.equals("yes", ignoreCase = true)) {

                            val invoiceLayout = Dialog(this@OrderConfirmActivity)
                            invoiceLayout.requestWindowFeature(Window.FEATURE_NO_TITLE)
                            invoiceLayout.setContentView(R.layout.activity_invoice_print)
                            val view = invoiceLayout.findViewById<LinearLayout>(R.id.invoiceLayout)

                            // Create a PrintDocumentAdapter

                            val printAdapter: PrintDocumentAdapter =
                                object : PrintDocumentAdapter() {
                                    @RequiresApi(Build.VERSION_CODES.N)
                                    override fun onWrite(
                                        pages: Array<PageRange?>?,
                                        destination: ParcelFileDescriptor,
                                        cancellationSignal: CancellationSignal?,
                                        callback: WriteResultCallback,
                                    ) {
                                        try {
                                            // Create a PDF document and write the invoice to it
                                            val document = PdfDocument()
                                            val pageInfo: PdfDocument.PageInfo =
                                                PdfDocument.PageInfo.Builder(
                                                    view.getWidth(), view.getHeight(), 1
                                                ).create()

                                            val page: PdfDocument.Page =
                                                document.startPage(pageInfo)
                                            val canvas: Canvas = page.getCanvas()
                                            view.draw(canvas)
                                            document.finishPage(page)

                                            // Write the PDF document to the destination file descriptor
                                            val outputStream =
                                                FileOutputStream(destination.fileDescriptor)
                                            document.writeTo(outputStream)
                                            document.close()

                                            // Notify the system that the write was successful
                                            callback.onWriteFinished(pages)
                                        } catch (e: IOException) {
                                            Log.e(TAG, "Error writing invoice", e)
                                            callback.onWriteFailed("Error writing invoice")
                                        }
                                    }

                                    override fun onLayout(
                                        oldAttributes: PrintAttributes,
                                        newAttributes: PrintAttributes,
                                        cancellationSignal: CancellationSignal?,
                                        callback: LayoutResultCallback,
                                        extras: Bundle?,
                                    ) {
                                        // Respond to layout requests
                                        callback.onLayoutFinished(
                                            PrintDocumentInfo.Builder("invoice.pdf")
                                                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                                                .build(), newAttributes != oldAttributes
                                        )
                                    }
                                }

// Get a reference to the PrintManager service

// Get a reference to the PrintManager service
                            val printManager = getSystemService(PRINT_SERVICE) as PrintManager

// Print the invoice

// Print the invoice
                            printManager.print("Invoice", printAdapter, null)

//                        val `object` = PrintLog(
//                            this@OrderConfirmActivity,
//                            this@OrderConfirmActivity
//                        )
//                        `object`.execute("", jsonArray)

                            AddStockActivity.isOrderCreated = true
                            //CustomerDetailActivity.OrderCount++
                            finish()
                        } else {
                            AddStockActivity.isOrderCreated = true
                            //CustomerDetailActivity.OrderCount++
                            finish()
                        }
                    }
                })
            }

        }

    }

    lateinit var icPhoto1: ImageView
    lateinit var icPhoto2: ImageView

    lateinit var img1: ImageView
    lateinit var img2: ImageView

    fun uploadReturnImage() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.activity_upload_photo, null)

        val alertDialog = AlertDialog.Builder(this).setView(dialogView)
            .setCancelable(false) // Optional: prevent dismissal on outside touch
            .create()

// Example: Access views from dialogView
        val btnSubmit = dialogView.findViewById<TextView>(R.id.btnSubmitImage)
        img1 = dialogView.findViewById<ImageView>(R.id.icImg1)
        img2 = dialogView.findViewById<ImageView>(R.id.icImg2)
        var lytImg1 = dialogView.findViewById<FrameLayout>(R.id.lytImg1)
        var lytImg2 = dialogView.findViewById<FrameLayout>(R.id.lytImg2)

        icPhoto1 = dialogView.findViewById<ImageView>(R.id.icPhoto1)
        icPhoto2 = dialogView.findViewById<ImageView>(R.id.icPhoto2)
// Add more references as needed...

        lytImg1.setOnClickListener {
            isImage1 = true
            isImage2 = false
            selectImage()
        }

        lytImg2.setOnClickListener {
            isImage1 = false
            isImage2 = true
            selectImage()
        }

// Set actions
        btnSubmit.setOnClickListener {
            // Handle submission logic
            alertDialog.dismiss()
        }

// Finally, show the dialog
        alertDialog.show()

    }

    var allStockList: ArrayList<Order> = ArrayList()
    fun showStockPreview() {
        val dialog = Dialog(this@OrderConfirmActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_stock_print)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()

        val rvList = dialog.findViewById<View>(R.id.rv_printInvoiceItem) as RecyclerView
        val tvTotal = dialog.findViewById<View>(R.id.tv_totalAmount) as TextView
        val tvDisc = dialog.findViewById<View>(R.id.tv_discount) as TextView
        val txt_discount = dialog.findViewById<View>(R.id.txt_discount) as TextView
        val tvVat = dialog.findViewById<View>(R.id.tv_vat) as TextView
        val tvGross = dialog.findViewById<View>(R.id.tv_grossTotal) as TextView
        val btnCancel = dialog.findViewById<View>(R.id.btnCancel) as LinearLayout
        val btnSubmit = dialog.findViewById<View>(R.id.btnProceed) as LinearLayout
        val btnProceed = dialog.findViewById<View>(R.id.btnNotPrint) as LinearLayout

        val tvCompanyName = dialog.findViewById<View>(R.id.tv_companyName) as TextView
        val tvCust = dialog.findViewById<View>(R.id.tv_salesmanName) as TextView
        val tvPhone = dialog.findViewById<View>(R.id.tv_salesmanNo) as TextView
        val tvROute = dialog.findViewById<View>(R.id.tv_route) as TextView
        val tvTitle = dialog.findViewById<View>(R.id.tvTitle) as TextView
        val tvOrderNo = dialog.findViewById<View>(R.id.tv_orderNumber) as TextView
        val tvorderDate = dialog.findViewById<View>(R.id.tv_orderDate) as TextView


        tvDisc.visibility = View.GONE
        txt_discount.visibility = View.GONE


        /* tvCompanyName.text =
             mPreferenceManager!!.getString(Constants.COMPANY_NAME) + "\n" + mPreferenceManager!!.getString(
                 Constants.C_ADDRESS
             ) + "\nTIN number:" + mPreferenceManager!!.getString(Constants.C_TRN) + "\nEmail:" + mPreferenceManager!!.getString(
                 Constants.C_EMAIL
             )*/

        tvCompanyName.text =
            mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME) + "\n" + mPreferenceManager!!.getString(
                Constants.DISTIBUTOR_ADDRESS
            ) + "\nTIN number:" + mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN) + "\nEmail:" + mPreferenceManager!!.getString(
                Constants.DISTIBUTOR_EMAIL
            ) + "\nContact No: " + mPreferenceManager!!.getString(Constants.DISTIBUTOR_PHONE)

        tvROute.text = mPreferenceManager!!.getString(Constants.ROUTENAME)


        tvTitle.text = "STOCK REQUEST"

        tvCust.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
        tvPhone.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_code

        allStockList = ArrayList()
        allStockList.clear()
        allStockList = db!!.getAllLoadRequestList()
        loadNo = ""
        System.out.println("stock-> " + db!!.getBiggestLoadNumber())

       /* if (loadNo.isEmpty()) {
            try {
                if (db!!.getBiggestLoadNumber()!!.isNotEmpty()) {
                    mPreferenceManager!!.setString(
                        Constants.LOAD_FROM_LAST,
                        db!!.getBiggestLoadNumber()
                    )
                }
            } catch (e: Exception) {
            }
            if (db!!.checkLoadNoExist(
                    mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString()
                )
            ) {
                loadNo = Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString(), "load"
                )
            } else {
                if (!mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString()
                        .isNullOrEmpty()
                ) loadNo = Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString(), "load"
                )
            }
        } else {
            loadNo = "0"
            loadNo = Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString(), "load"
            )
        }*/
        loadNo = db!!.generateStockNumber()


        tvOrderNo.text = loadNo
        tvorderDate.text = orderDate

        btnCancel.setOnClickListener {
            dialog.dismiss()
            binding.btnProceed.visibility = View.VISIBLE
        }

        btnProceed.setOnClickListener {
            btnProceed.visibility = View.GONE
            btnSubmit.visibility = View.GONE
            dialog.dismiss()
            shoProgressDialog()


            Handler().postDelayed({
                insertStockRequest("0",loadNo)
            }, 300)
        }

        btnSubmit.setOnClickListener {
            btnProceed.visibility = View.GONE
            btnSubmit.visibility = View.GONE
            dialog.dismiss()
            shoProgressDialog()

            Handler().postDelayed({
                insertStockRequest("1",loadNo)
            }, 300)
        }

        rvList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        var mAdapter = object : CommonAdapter<ItemData.Data>(orderViewItemsList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is ItemPrintAdapterBinding) {

                    val mItemData = orderViewItemsList[position]

                    (holder.binding as ItemPrintAdapterBinding).tvName.text = mItemData.itemName
                    (holder.binding as ItemPrintAdapterBinding).tvUnitUOM.text =
                        mItemData.itemSelectUOM[0].uomQty + " " + mItemData.itemSelectUOM[0].uomType

                    (holder.binding as ItemPrintAdapterBinding).tvUnitPrice.text =
                        Utils.getCurrencyFormate(
                            this@OrderConfirmActivity!!,
                            mItemData.itemSelectUOM[0].uomPrice.toFloat()
                        )

                    (holder.binding as ItemPrintAdapterBinding).totalAmount.text =
                        Utils.getCurrencyFormate(
                            this@OrderConfirmActivity!!,
                            mItemData.itemSelectUOM[0].totalAmt.toFloat()
                        )

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.item_print_adapter
            }
        }

        rvList.adapter = mAdapter


        tvTotal.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
        tvVat.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        tvDisc.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        tvGross.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

    }

    @RequiresApi(Build.VERSION_CODES.M)
    fun showOrderPreview(mType: String, mOrderDate: String, mDeliveryDate: String) {
        val dialog = Dialog(this@OrderConfirmActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_invoice_print)

        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val width: Int
        width = manager.defaultDisplay.width
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = width
        dialog.window!!.attributes = lp
        dialog.setCancelable(false)
        dialog.show()

        val rvList = dialog.findViewById<View>(R.id.rv_printInvoiceItem) as RecyclerView
        val tvTotal = dialog.findViewById<View>(R.id.tv_totalAmount) as TextView
        val tvDisc = dialog.findViewById<View>(R.id.tv_discount) as TextView
        val tvVat = dialog.findViewById<View>(R.id.tv_vat) as TextView
        val tvGross = dialog.findViewById<View>(R.id.tv_grossTotal) as TextView
        val btnCancel = dialog.findViewById<View>(R.id.btnCancel) as LinearLayout
        val btnSubmit = dialog.findViewById<View>(R.id.btnProceed) as LinearLayout
        val btnProceed = dialog.findViewById<View>(R.id.btnNotPrint) as LinearLayout

        val tvCompanyName = dialog.findViewById<View>(R.id.tv_companyName) as TextView
        val tvCust = dialog.findViewById<View>(R.id.tv_customerName) as TextView
        val tvAddress = dialog.findViewById<View>(R.id.tvAddress) as TextView
        val tvPhone = dialog.findViewById<View>(R.id.tv_phoneNumber) as TextView
        val tvROute = dialog.findViewById<View>(R.id.tv_route) as TextView
        val tvTitle = dialog.findViewById<View>(R.id.tvTitle) as TextView
        val titleOrderNo = dialog.findViewById<View>(R.id.titleORNo) as TextView
        val tvOrderNo = dialog.findViewById<View>(R.id.tv_orderNumber) as TextView
        val titleORDate = dialog.findViewById<View>(R.id.titleORDate) as TextView
        val titleORDDate = dialog.findViewById<View>(R.id.titleORDDate) as TextView
        val titleSalesman = dialog.findViewById<View>(R.id.titleSalesman) as TextView
        val lytQR = dialog.findViewById<View>(R.id.lytQr) as LinearLayout
        val tvorderDate = dialog.findViewById<View>(R.id.tv_orderDate) as TextView
        val tvDDate = dialog.findViewById<View>(R.id.tv_deliveryDate) as TextView
        val tvSalesman = dialog.findViewById<View>(R.id.tv_salesMan) as TextView
        val imgQR = dialog.findViewById<View>(R.id.imgQR) as ImageView


        /*tvCompanyName.text =
            mPreferenceManager!!.getString(Constants.COMPANY_NAME) + "\n" + mPreferenceManager!!.getString(
                Constants.C_ADDRESS
            ) + "\nTIN number:" + mPreferenceManager!!.getString(Constants.C_TRN) + "\nEmail:" + mPreferenceManager!!.getString(
                Constants.C_EMAIL
            )*/

        tvCompanyName.text =
            mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME) + "\n" + mPreferenceManager!!.getString(
                Constants.DISTIBUTOR_ADDRESS
            ) + "\nTIN number:" + mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN) + "\nEmail:" + mPreferenceManager!!.getString(
                Constants.DISTIBUTOR_EMAIL
            ) + "\nContact No: " + mPreferenceManager!!.getString(Constants.DISTIBUTOR_PHONE)

        tvROute.text = mPreferenceManager!!.getString(Constants.ROUTENAME)

        if (mType == "Order") {

            tvTitle.text = "SALES ORDER"

            tvCust.text = mCustomer!!.customerName
            tvAddress.text = mCustomer!!.address
            tvPhone.text = mCustomer!!.phone

           /* loadNo = Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString(), "order"
            )*/
            loadNo = db!!.generateOrderNumber()

            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mDeliveryDate

            tvSalesman.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
        } else if (mType == "Return") {

            tvTitle.text = "RETURN ORDER"

            tvCust.text = mCustomer!!.customerName
            tvAddress.text = mCustomer!!.address
            tvPhone.text = mCustomer!!.phone

           /* loadNo = Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString(), "return"
            )*/
            loadNo = db!!.generateReturnNumber()

            titleOrderNo.text = "Return No: "
            titleORDate.text = "Return Date: "
            titleORDDate.text = "Salesman: "

            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            titleSalesman.visibility = View.GONE
            tvSalesman.visibility = View.GONE
        } else if (mType == "ReturnInvoice") {

            tvTitle.text = "RETURN ORDER"

            tvCust.text = mCustomer!!.customerName
            tvAddress.text = mCustomer!!.address
            tvPhone.text = mCustomer!!.phone

            /*loadNo = Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString(), "return"
            )*/
            loadNo = db!!.generateReturnNumber()

            titleOrderNo.text = "Return No: "
            titleORDate.text = "Return Date: "
            titleORDDate.text = "Salesman: "

            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            titleSalesman.visibility = View.GONE
            tvSalesman.visibility = View.GONE
        } else if (mType == "Sale") {

            tvTitle.text = "INVOICE"

            try {
                tvCust.text = mCustomer!!.customerName
                tvAddress.text = mCustomer!!.address
                tvPhone.text = mCustomer!!.phone
            } catch (e: Exception) {
                e.toString()
            }

            titleOrderNo.text = "Invoice No: "
            titleORDate.text = "Invoice Date: "
            titleORDDate.text = "Salesman: "
            titleSalesman.text = "FDN Number: "

            System.out.println(
                "invoice-->" + mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST)
                    .toString()
            )


            /* loadNo = Utils.getLastIndex(
                 mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(), "invoice"
             )*/
            if (draft_invoice == "") {
                /*loadNo = Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                    "invoice"
                )*/
                loadNo = db!!.generateInvoiceNumber()
            } else {
                loadNo = draft_invoice

            }


            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            tvSalesman.text = mURAInvNo



            if (mPreferenceManager!!.getString(Constants.FDN_INTEGRATE) == "1") {
                titleSalesman.text = "FDN Number: "
                lytQR.visibility = View.VISIBLE
                val qrCodeBitmap = generateQRCode(mQRCode!!)
                imgQR.setImageBitmap(qrCodeBitmap)
            } else {
                titleSalesman.text = ""
            }


        } else if (mType == "Exchange") {
            //insertExchangeReturnRequest("0")
            tvTitle.text = "Exchange"

            tvCust.text = mCustomer!!.customerName
            tvAddress.text = mCustomer!!.address
            tvPhone.text = mCustomer!!.phone


            titleOrderNo.text = "Invoice No: "
            titleORDate.text = "Invoice Date: "
            titleORDDate.text = "Salesman: "
            titleSalesman.text = "FDN Number: "


            loadNo = db!!.generateInvoiceNumber()
            invoiceNo= loadNo

           /* loadNo = Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                "invoice"
            )
*/



            tvOrderNo.text = loadNo
            tvorderDate.text = mOrderDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            tvSalesman.text = mURAInvNo
            lytQR.visibility = View.GONE
            titleSalesman.visibility = View.GONE
            tvSalesman.visibility = View.GONE

            val qrCodeBitmap = generateQRCode(mQRCode!!)
            imgQR.setImageBitmap(qrCodeBitmap)
        } else {
            tvTitle.text = "TAX INVOICE"

            var invN0 = db!!.getDeliveryInvoiceNo(deliveryNo)
            var invDate = db!!.getDeliveryInvoiceDate(deliveryNo)
            var custName = db!!.getDeliveryCustomernName(deliveryNo)
            var address = db!!.getDeliveryCustomernAddress(deliveryNo)
            var contact = db!!.getDeliveryCustomernContact(deliveryNo)
            var country = db!!.getDeliveryCustomernCountry(deliveryNo)
            var fdn = db!!.getDeliveryINvoiceFDN(deliveryNo)
            var qrCode = db!!.getDeliveryINvoiceQR(deliveryNo)
            var routeName = db!!.getDeliveryCustomernRoute(deliveryNo)


            tvROute.text = routeName

            var mAddress = "$address, $country"
            tvCust.text = custName
            tvAddress.text = mAddress
            tvPhone.text = contact

            titleOrderNo.text = "Invoice No: "
            titleORDate.text = "Invoice Date: "
            titleORDDate.text = "Salesman: "
            titleSalesman.text = "FDN Number: "


            tvOrderNo.text = invN0
            tvorderDate.text = invDate
            tvDDate.text = mPreferenceManager!!.getUserInfo()!!.data.salesman_name
            tvSalesman.text = fdn
            lytQR.visibility = View.GONE


        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
            binding.btnProceed.visibility = View.VISIBLE
        }

        btnProceed.setOnClickListener {
            btnProceed.visibility = View.GONE
            btnSubmit.visibility = View.GONE
            dialog.dismiss()

            // shoProgressDialog()
            /*if (mType == "Sale") {
                showDraftAlertDialog("0")
            } else {
                showAlertDialog("0")
            }*/

            showAlertDialog("0")
        }

        btnSubmit.setOnClickListener {
            btnProceed.visibility = View.GONE
            btnSubmit.visibility = View.GONE
            dialog.dismiss()
// shoProgressDialog()
            /* if (mType == "Sale") {
                 showDraftAlertDialog("1")
             } else {
                 showAlertDialog("1")
             }*/
            if (mType == "Sale") {
                invoice_payment = "0"
                var mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())
                if (mCustomerType != "3") {

                    val alertDialogBuilder = AlertDialog.Builder(this@OrderConfirmActivity)
                    alertDialogBuilder.setTitle("Alert")
                        .setMessage("Do you want to collect the payment?").setCancelable(false)
                        .setPositiveButton("Yes") { dialog, which ->
                            dialog.dismiss()
                            invoice_payment = "1"
                            showAlertDialog("1")
                            //callDirectPaymentActivity(mOrder_callback)
                        }.setNegativeButton("No") { dialog, which ->

                            var outStand =
                                db!!.getCustomerTotalOutstandingAmt(mCustomer!!.customerId.toString())

                            var creditlint = 0.0
                            try {
                                creditlint = mCustomer!!.credit_limit.toDouble()
                            } catch (e: Exception) {
                                creditlint = 0.0
                            }
                            System.out.println("amount--> " + creditlint)

                            var total = outStand.toDouble() + totalAmt


                            if (creditlint.toDouble() == 0.0) {

                                displayCreditlimitAlertprint(
                                    this@OrderConfirmActivity,
                                    "Your Creditlimit is over pay cash or terminate the transection",
                                    mOrder_callback
                                )
                            } else if (creditlint.toDouble() <= total) {
                                dialog.dismiss()
                                displayCreditlimitAlertprint(
                                    this@OrderConfirmActivity,
                                    "Your Creditlimit is over pay cash or terminate the transection",
                                    mOrder_callback
                                )
                            } else {
                                dialog.dismiss()
                                invoice_payment = "0"
                                select_option = "1"
                                showAlertDialog("1")


                            }
                        }


                    // create alert dialog
                    var alertDialog = alertDialogBuilder.create()
                    // show it
                    alertDialog.show()
                } else {
                    showAlertDialog("1")
                }
            } else {
                showAlertDialog("1")
            }
        }

        rvList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        var mAdapter = object : CommonAdapter<ItemData.Data>(orderViewItemsList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is ItemPrintAdapterBinding) {

                    val mItemData = orderViewItemsList[position]

                    (holder.binding as ItemPrintAdapterBinding).tvName.text = mItemData.itemName
                    (holder.binding as ItemPrintAdapterBinding).tvUnitUOM.text =
                        mItemData.itemSelectUOM[0].uomQty + " " + mItemData.itemSelectUOM[0].uomType

                    (holder.binding as ItemPrintAdapterBinding).tvUnitPrice.text =
                        Utils.getCurrencyFormate(
                            this@OrderConfirmActivity!!,
                            mItemData.itemSelectUOM[0].uomPrice.toFloat()
                        )


                    (holder.binding as ItemPrintAdapterBinding).totalAmount.text =
                        Utils.getCurrencyFormate(
                            this@OrderConfirmActivity!!,
                            mItemData.itemSelectUOM[0].totalAmt.toFloat()
                        )

                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.item_print_adapter
            }
        }

        rvList.adapter = mAdapter

        tvTotal.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
        tvVat.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        tvDisc.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        tvGross.text = Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

    }

    private fun showDraftAlertDialog(str_print: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("")
        builder.setMessage("Are you sure you want to draft invoice.")

        // Add the positive button
        builder.setPositiveButton("Yes") { dialog, which ->
            // Action for the OK button
            mInvoiceType = "Yes"
            insertInvoiceDraftRequest(str_print)
        }

        // Add the negative button
        builder.setNegativeButton("No") { dialog, which ->
            // Action for the Cancel button
            binding.btnProceed.visibility = View.VISIBLE
            /* mInvoiceType = "No"
             showAlertDialog(str_print)*/
            dialog.dismiss()
        }

        // Display the dialog
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private fun showAlertDialog(str_print: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("")
        builder.setMessage("Are you sure you want to confirm.")

        // Add the positive button
        builder.setPositiveButton("Yes") { dialog, which ->
            // Action for the OK button
            shoProgressDialog()
            Handler().postDelayed({
                if (mType == "Order") {
                    insertOrderRequest(str_print,loadNo)
                } else if (mType == "Return") {
                    insertReturnRequest(str_print,loadNo)
                } else if (mType == "ReturnInvoice") {
                    insertReturnRequest(str_print,loadNo)
                } else if (mType == "Sale") {
                    insertInvoiceRequest(str_print,loadNo)
                } else if (mType == "Exchange") {
                    insertExchangeReturnRequest(str_print,invoiceNo)
                } else {
                    db!!.updateDelvieryStatus(deliveryNo)
                    db!!.updateDelvieryLoadStatus(deliveryNo)
                    binding.btnProceed.visibility = View.GONE

                    uploadImagesData(str_print)
                }

            }, 100)
        }

        // Add the negative button
        builder.setNegativeButton("No") { dialog, which ->
            // Action for the Cancel button
            binding.btnProceed.visibility = View.VISIBLE
            dialog.dismiss()
        }

        // Display the dialog
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    var is_load_no_created = false
    private fun showAlertPrintDialog(str_print: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("")
        builder.setMessage("Are you sure you want to print this transection.")

        // Add the positive button
        builder.setPositiveButton("Yes") { dialog, which ->
            // Action for the OK button
            shoProgressDialog()
            Handler().postDelayed({
                if (mType == "Order") {
                    is_load_no_created = true
                  /*  if (loadNo.isEmpty()) Log.e(
                        "orderno",
                        mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString()
                    )
                    loadNo = Utils.getLastIndex(
                        mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString(),
                        "order"
                    )*/

                    var data: JSONObject? = null
                    try {
                        jsonArray = createPrintOrderData(loadNo)
                        data = JSONObject()
                        data.put("data", jsonArray as JSONArray?)
                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }
                    if (printer_configue == "movit") {
                        /*val printObject = PrintLogDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)*/
                        val printObject = TanzaniaPrintLogDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelperDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else {
                        val printObject = TanzaniaPrintLogDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    }
                } else if (mType == "Return") {
                    insertReturnRequest(str_print,loadNo)
                } else if (mType == "ReturnInvoice") {
                    insertReturnRequest(str_print,loadNo)
                } else if (mType == "Sale") {
                    is_load_no_created = true
                    if (loadNo.isEmpty()) Log.e(
                        "invoiceno",
                        mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString()
                    )
                   /* loadNo = Utils.getLastIndex(
                        mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                        "invoice"
                    )*/
                    var data: JSONObject? = null
                    try {
                        jsonArray = createPrintSalesData(loadNo)
                        data = JSONObject()
                        data.put("data", jsonArray as JSONArray?)
                        data_invoice = data

                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }

                    if (printer_configue == "movit") {/* val printObject = PrintLog(
                             this@OrderConfirmActivity,
                             this@OrderConfirmActivity
                         )
                         printObject.execute("", jsonArray)*/
                        /* val printObject = PrintLogDisplay(
                             this@OrderConfirmActivity, this@OrderConfirmActivity
                         )*/
                        val printObject = TanzaniaPrintLogDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelperDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else {
                        val printObject = TanzaniaPrintLogDisplay(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    }/* val printObject = PrintLogDisplay(
                         this@OrderConfirmActivity,
                         this@OrderConfirmActivity
                     )
                     printObject.execute("", jsonArray)*/
                    //insertInvoiceRequest(str_print)
                } else if (mType == "Exchange") {
                    is_load_no_created = true
                    insertExchangeReturnRequest(str_print,invoiceNo)
                } else {
                    db!!.updateDelvieryStatus(deliveryNo)
                    db!!.updateDelvieryLoadStatus(deliveryNo)
                    binding.btnProceed.visibility = View.GONE

                    uploadImagesData(str_print)
                }

            }, 100)
        }

        // Add the negative button
        builder.setNegativeButton("No") { dialog, which ->
            // Action for the Cancel button
            binding.btnProceed.visibility = View.VISIBLE
            dialog.dismiss()
        }

        // Display the dialog
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private var mDialog: Dialog? = null
    private fun shoProgressDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                return
            }
            mDialog = Dialog(this)
            mDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            mDialog!!.setCancelable(false)
            mDialog!!.window!!.setBackgroundDrawableResource(android.R.color.transparent)
            mDialog!!.setContentView(R.layout.custom_only_progress_dialog)
            mDialog!!.window!!.setLayout(
                ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT
            )
            mDialog!!.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun dismisDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                mDialog!!.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun generateQRCode(data: String): Bitmap? {
        val bitMatrix: BitMatrix = try {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java)
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
            MultiFormatWriter().encode(
                data, BarcodeFormat.QR_CODE, 250, 250, hints
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

        val qrCodeWidth = bitMatrix.width
        val qrCodeHeight = bitMatrix.height
        val pixels = IntArray(qrCodeWidth * qrCodeHeight)

        for (y in 0 until qrCodeHeight) {
            val offset = y * qrCodeWidth
            for (x in 0 until qrCodeWidth) {
                pixels[offset + x] = if (bitMatrix[x, y]) {
                    resources.getColor(R.color.black, theme) // QR code color
                } else {
                    resources.getColor(R.color.colorWhite, theme) // Background color
                }
            }
        }

        val bitmap = Bitmap.createBitmap(qrCodeWidth, qrCodeHeight, Bitmap.Config.RGB_565)
        bitmap.setPixels(pixels, 0, qrCodeWidth, 0, 0, qrCodeWidth, qrCodeHeight)

        // Customize the QR code bitmap (e.g., add a logo)
        val logoBitmap = BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher)
        val scaledLogoBitmap =
            Bitmap.createScaledBitmap(logoBitmap, qrCodeWidth / 4, qrCodeHeight / 4, false)

        return combineBitmaps(bitmap, scaledLogoBitmap)
    }

    private fun combineBitmaps(backgroundBitmap: Bitmap, overlayBitmap: Bitmap): Bitmap {
        val combinedBitmap = Bitmap.createBitmap(
            backgroundBitmap.width, backgroundBitmap.height, backgroundBitmap.config
        )
        val canvas = Canvas(combinedBitmap)
        canvas.drawBitmap(backgroundBitmap, 0f, 0f, null)
        val left = (backgroundBitmap.width - overlayBitmap.width) / 2
        val top = (backgroundBitmap.height - overlayBitmap.height) / 2
        //canvas.drawBitmap(overlayBitmap, left.toFloat(), top.toFloat(), null)
        return combinedBitmap
    }

    fun addVariance(str_print: String) {

        for (mData in orderItemsList!!) {
            // System.out.println("pp--> "+mData.itemSelectUOM[0].itemName+"->"+mData.itemSelectUOM[0].uomQty)
            var mQty = 0.0
            for (mUOM in mData.itemSelectUOM) {
                if (mUOM.uomId == db!!.getItemLowerUOM(mData!!.itemId.toString())) {
                    mQty += mUOM.uomQty.toDouble()
                } else {
                    mQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toDouble()
                }

            }

            var existQty = mData.itemSelectUOM[0].uomQty.toDouble()
            try {
                existQty =
                    db!!.getItemDeliveryVanQty(mData.itemId.toString(), "Remaining").toDouble()
            } catch (e: Exception) {

            }


            var mUpdateQty = existQty - mData.itemSelectUOM[0].uomQty.toDouble()

            db!!.updateDeliveryVanStockQty(
                mData.itemId.toString(), mUpdateQty.toString()
            )


            db!!.updateDeliveryVanStockQty1(
                mData.itemId.toString(), mUpdateQty.toString()
            )
        }
        showSuccessDialog("Order delivered successfully!", str_print)
    }

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@OrderConfirmActivity)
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

                val task = getAsyncTask(this@OrderConfirmActivity)
                task.execute("")
            } else {
                val alertDialogBuilder = AlertDialog.Builder(this@OrderConfirmActivity)
                alertDialogBuilder.setMessage("Please add signature before proceed!")
                    .setCancelable(false).setPositiveButton(
                        "OK",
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

    private fun checkStockAavilable(): Boolean {

        var isAvailable = true
        if (orderItemsList != null) {
            for (mItem in orderItemsList!!) {
                var mQty = 0.0
                for (mUOM in mItem.itemSelectUOM) {
                    mQty += Utils.getUOMLowerQty(mUOM.uomUPC, mUOM.uomQty).toDouble()
                }

                if (!db!!.isItemAvailable(mItem.itemId!!.toString(), mQty.toString())) {
                    isAvailable = false
                    break
                }
            }
        }
        return isAvailable
    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<ItemData.Data>(orderViewItemsList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowPreviewItemBinding) {

                    val mItemData = orderViewItemsList[position]

                    (holder.binding as RowPreviewItemBinding).tvName.text = mItemData.itemName
                    (holder.binding as RowPreviewItemBinding).tvUOM.text =
                        mItemData.itemSelectUOM[0].uomType
                    (holder.binding as RowPreviewItemBinding).tvQty.text =
                        mItemData.itemSelectUOM[0].uomQty
                    (holder.binding as RowPreviewItemBinding).tvPrice.text =
                        Utils.getCurrencyFormate(
                            this@OrderConfirmActivity!!,
                            mItemData.itemSelectUOM[0].uomPrice.toFloat()
                        )


                    if (mType == "Delivery" || mType == "AllDelivery") {
                        (holder.binding as RowPreviewItemBinding).tvTotal.text =
                            Utils.getCurrencyFormate(
                                this@OrderConfirmActivity!!,
                                mItemData.itemSelectUOM[0].totalAmt.toFloat()
                            )/* mItemData.itemSelectUOM[0].grossPrice =
                             totalAmt.toString()*/
                    } else {
                        System.out.println("pp--> " + mItemData.itemSelectUOM[0].grossPrice.toFloat())
                        (holder.binding as RowPreviewItemBinding).tvTotal.text =
                            Utils.getCurrencyFormate(
                                this@OrderConfirmActivity!!,
                                mItemData.itemSelectUOM[0].grossPrice.toFloat()
                            )


                    }

                    if (mItemData.vatPercentage != "0") {
                        var gross_vat_minus =
                            (mItemData.itemSelectUOM[0].grossPrice.toDouble()) - (mItemData.itemSelectUOM[0].vatAmt.toDouble())
                        mItemData.itemSelectUOM[0].grossPrice = gross_vat_minus.toString()
                    }

                    if (mType == "SampleSale") {
                        (holder.binding as RowPreviewItemBinding).tvPrice.visibility = View.GONE
                        (holder.binding as RowPreviewItemBinding).tvTotal.visibility = View.GONE
                    }


//                    var discountData =
//                        db!!.getDiscountDetailsByCatId(mItemData.material_category_id.toString())
//                    if (discountData.lower_range <= mItemData.itemSelectUOM[0].grossPrice.toFloat() &&
//                        discountData.upper_range >= mItemData.itemSelectUOM[0].grossPrice.toFloat()
//                    ) {
////
////                        Log.e("discounrdata",mItemData.material_category_id.toString())
////                        Log.e("discounrdata",Gson().toJson(discountData))
//
//                        var perDis =
//                            (discountData.discount_value / 100) * mItemData.itemSelectUOM[0].grossPrice.toFloat()
//                        (holder.binding as RowPreviewItemBinding).tvDiscount.text =
//                            Utils.getCurrencyFormate(
//                                this@OrderConfirmActivity!!, perDis.toFloat()
//                            )
//                    } else {

//                    }


                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_preview_item
            }
        }

        binding!!.rvList.adapter = mAdapter
    }

    private fun orderViewItem() {

        orderViewItemsList = ArrayList()
        for (mItem in orderItemsList) {
            for (mUom in mItem.itemSelectUOM) {
                var mNItem = db!!.getItemDetail(mItem.itemCode)
                var mUOMList: ArrayList<UomData> = ArrayList()
                mUOMList.add(mUom)
                mNItem!!.itemSelectUOM = mUOMList
                orderViewItemsList.add(mNItem)
            }
        }
    }

    var discount_type_pass:String="1"
    @SuppressLint("SetTextI18n")
    private fun calculateOrderPrice() {
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0
        var discountPercent = 0.0
        var discountType = ""
        var discount_total = 0.0
        var car_size = 0.0
        var mVat = 0.0

        Log.e("itemlist", Gson().toJson(orderViewItemsList))
        var carIdListCustomer: ArrayList<DiscountNewData.Results.Ranges> = ArrayList()
        var carIdList: ArrayList<DiscountData.Results.Ranges> = ArrayList()

        if (mType == "Sale" || mType == "Order") {
            System.out.println("cus->"+mCustomer!!.customer_category_id.toInt())
            if (db!!.isDiscountCustomerExists(mCustomer!!.customer_category_id.toInt())) {
                Log.d("DB_CHECK", "Customer ID 10001 EXISTS in TABLE_DISCOUNT_CUSTOMER")
                carIdListCustomer.clear()
                carIdListCustomer = db!!.getCategoryCustomerIdList()
                discount_type_pass="2"
            } else {
                Log.d("DB_CHECK", "Customer ID 10001 NOT FOUND in TABLE_DISCOUNT_CUSTOMER")
                carIdList.clear()
                carIdList = db!!.getCategoryIdList()
                discount_type_pass="1"
            }
        }

        for (i in 0 until orderViewItemsList!!.size) {
            if (orderViewItemsList[i]!!.vatPercentage != "0") {
                mVat =
                    orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18).toDouble()
                vatAmt = vatAmt.plus(mVat)
                orderViewItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            } else {
                mVat = 0.0
                orderViewItemsList[i]!!.itemSelectUOM[0].vatAmt = "0"
                vatAmt = vatAmt.plus(0.0)
            }
            basisAmount =
                basisAmount.plus((orderViewItemsList[i]!!.itemSelectUOM!![0].grossPrice.toDouble() / 1.18))
            var mNetAmt = orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (mVat)
            netAmt = netAmt.plus(mNetAmt)
            System.out.println("net-->" + netAmt)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
            for (j in orderViewItemsList[i]!!.itemSelectUOM!!) {
                grossPrice = (j!!.uomQty.toDouble() * j!!.uomPrice.toDouble())
                grossAmt = grossAmt.plus(grossPrice)
                var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()

                totalAmt = totalAmt.plus(grossPrice)
                if (j!!.uomType == "car" || j!!.uomType == "Car") {
                    car_size += j!!.uomQty.toDouble()
                }
            }

        }

        for (i in 0 until orderViewItemsList!!.size) {
            for (j in orderViewItemsList[i]!!.itemSelectUOM!!) {
                if (mType == "Sale" || mType == "Order") {
                    //

                    if (db!!.isDiscountCustomerExists(mCustomer!!.customer_category_id.toInt())) {
                        for (item in carIdListCustomer!!) {
                            if (item.lower_limit!!.toDouble() <= totalAmt.toDouble() && item.upper_limit!!.toDouble() >= totalAmt.toDouble()) {
                                isDiscountApplied = true
                                discountType = item.discount_type

                                System.out.println("value->"+item.discount_value)

                                /*discountPercent =
                                    item.discount_value * j!!.uomQty.toDouble()*/
                              //  discountPercent=(item.discount_value / 100) * j!!.uomQty.toDouble()
                                discountPercent = item.discount_value

                                var disAmt =
                                    j!!.uomQty.toDouble() * item.discount_value
                                j!!.discountAmt = disAmt.toString()
                                //////row wise net amount
                                var basisAmount = (j!!.totalAmt.toDouble() / 1.18)
                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                j!!.netAmt = mNetAmt.toString()
                            }
                        }
                    } else {
                        if (totalAmt >= 2000000) {
                            if (j!!.uomType == "car" || j!!.uomType == "Car") {
                                for (item in carIdList!!) {

                                    //
                                    if (item.lower_range <= car_size.toDouble() && item.upper_range >= car_size.toDouble()) {
                                        isDiscountApplied = true
                                        discountType = item.discount_type
                                        if (item.discount_type.equals("1")) {
                                            discountPercent = item.discount_value
                                        } else {

                                            if (j!!.uomPrice.toDouble() < 60000.00) {
                                                discountPercent = 500.00 * j!!.uomQty.toDouble()

                                                var disAmt = j!!.uomQty.toDouble() * 500
                                                j!!.discountAmt = disAmt.toString()
                                                //////row wise net amount
                                                var basisAmount = (j!!.totalAmt.toDouble() / 1.18)
                                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                                j!!.netAmt = mNetAmt.toString()

                                                // itemDiscountAmt = discount_total
                                            } else {
                                                discountPercent =
                                                    item.discount_value * j!!.uomQty.toDouble()

                                                var disAmt =
                                                    j!!.uomQty.toDouble() * item.discount_value
                                                j!!.discountAmt = disAmt.toString()
                                                //////row wise net amount
                                                var basisAmount = (j!!.totalAmt.toDouble() / 1.18)
                                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                                j!!.netAmt = mNetAmt.toString()

                                                // itemDiscountAmt = discount_total
                                            }

                                        }


                                    }


                                }
                            }
                        }
                    }
                }


            }
            invoice_total = totalAmt
            if (mType == "Sale" || mType == "Order") {
                if (db!!.isDiscountCustomerExists(mCustomer!!.customer_category_id.toInt())) {
                   // discount_total += discountPercent
                }else {
                    if (orderViewItemsList[i]!!.itemSelectUOM!![0].uomType == "car" || orderViewItemsList[i]!!.itemSelectUOM!![0].uomType == "Car") {
                        discount_total += discountPercent
                    }
                }
            }
            System.out.println("riddhiIncvoic--> " + totalAmt)


        }



        if (mType != "Stock") {

            /*  if (mType == "Sale" || mType == "Order" || mType == "Delivery" || mType == "AllDelivery") {*/
            if (mType == "Sale" || mType == "Order") {
                if (isDiscountApplied) {
                    itemDiscountAmt = discount_total
                    for (i in 0 until orderViewItemsList!!.size) {
                        var totalAmount = 0.0
                        if (mType == "Delivery" || mType == "AllDelivery") {
                            totalAmount =
                                orderViewItemsList[i]!!.itemSelectUOM[0].totalAmt.toDouble()
                        } else {
                            totalAmount =
                                orderViewItemsList[i]!!.itemSelectUOM[0].grossPrice.toDouble()
                        }
                        System.out.println("pp--> " + grossAmt + "total-->" + totalAmount)
                        //  var totalAmount =grossAmt
                        if (db!!.isDiscountCustomerExists(mCustomer!!.customer_category_id.toInt())) {
                            for (item in carIdListCustomer!!) {
                                if (item.lower_limit!!.toDouble() <= totalAmt.toDouble() && item.upper_limit!!.toDouble() >= totalAmt.toDouble()) {
                                  /*  var disAmt = (discountPercent / 100) * totalAmount*/
                                      var disAmt = (item.discount_value * totalAmount)/100
                                    orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                        disAmt.toString()//row wise discount
                                    //////row wise net amount
                                    var basisAmount =
                                        (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                    var mNetAmt = basisAmount.toDouble() - (disAmt)
                                    orderViewItemsList[i]!!.itemSelectUOM[0].netAmt =
                                        mNetAmt.toString()
                                    ////
                                    itemDiscountAmt += disAmt
                                }
                            }
                        }else{
                            if (db!!.checkMaterialDiscountmExist(orderViewItemsList[i]!!.itemId.toString())) {
                                if (discountType.equals("1")) {
                                    var disAmt = (discountPercent / 100) * totalAmount
                                    //  var disAmt = (discountPercent * totalAmount)/100
                                    orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                        disAmt.toString()//row wise discount
                                    //////row wise net amount
                                    var basisAmount =
                                        (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                    var mNetAmt = basisAmount.toDouble() - (disAmt)
                                    orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                    ////
                                    itemDiscountAmt += disAmt
                                    System.out.println("pp--> " + totalAmount + "total-->" + itemDiscountAmt + "," + disAmt)
                                } else {/*  var disAmt = totalAmount - discount_total
                                  orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                      disAmt.toString()
                                  //////row wise net amount
                                  var basisAmount =
                                      (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                  var mNetAmt = basisAmount.toDouble() - (disAmt)
                                  orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                  ////
                                  //itemDiscountAmt += disAmt
                                  itemDiscountAmt = discount_total
                                  System.out.println("pp--> " + totalAmount + "total1-->" + itemDiscountAmt + "," + disAmt)*/
                                }


                            }
                        }


                    }

                }
            }


        }

        //totalAmt = totalAmt - itemDiscountAmt
        totalAmt = grossAmt - itemDiscountAmt
        //totalAmt=totalAmt+vatAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        grossAmt = grossAmt - vatAmt
        binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

        binding.tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        /*   if (mType == "Sale") {
               //basisAmount=grossAmt

               //  totalAmt = grossAmt - itemDiscountAmt
               //  netAmt=grossAmt
               // grossAmt=totalAmt-itemDiscountAmt
               grossAmt = grossAmt - vatAmt

               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           } else {
               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           }*//*binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)*/

        binding.txtVat.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        binding.txtDiscount.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        binding.txtGross.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        binding.txtGrandTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)



        Log.e(
            "total cal-",
            "basisAmount" + basisAmount + "\nnetAmt" + netAmt + "\nvatAmt" + vatAmt + "\nitemDiscountAmt" + itemDiscountAmt + "\ngross" + totalAmt + "\ntotal" + grossAmt
        )

    }

    @SuppressLint("SetTextI18n")
    private fun calculateOrderPriceDiscount() {
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0
        var discountPercent = 0.0
        var discountType = ""
        var discount_total = 0.0
        var car_size = 0.0
        var mVat = 0.0

        Log.e("itemlistsale", Gson().toJson(orderViewItemsList))
        var carIdList = db!!.getCategoryIdList()
        for (i in 0 until orderViewItemsList!!.size) {
            if (orderViewItemsList[i]!!.vatPercentage == "0") {
                mVat =
                    orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18).toDouble()
                vatAmt = vatAmt.plus(mVat)
                orderViewItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            } else {
                mVat = 0.0
                orderViewItemsList[i]!!.itemSelectUOM[0].vatAmt = "0"
                vatAmt = vatAmt.plus(0.0)
            }
            basisAmount =
                basisAmount.plus((orderViewItemsList[i]!!.itemSelectUOM!![0].grossPrice.toDouble() / 1.18))
            var mNetAmt = orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (mVat)
            netAmt = netAmt.plus(mNetAmt)
            System.out.println("net-->" + netAmt)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
            for (j in orderViewItemsList[i]!!.itemSelectUOM!!) {
                grossPrice = (j!!.uomQty.toDouble() * j!!.uomPrice.toDouble())
                grossAmt = grossAmt.plus(grossPrice)
                var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()

                totalAmt = totalAmt.plus(grossPrice)
                if (j!!.uomType == "car" || j!!.uomType == "Car") {
                    car_size += j!!.uomQty.toDouble()
                    if (mType == "Sale" || mType == "Order") {
                        discount_total += orderViewItemsList[i]!!.itemSelectUOM!![0].discountAmt.toDouble()
                        System.out.println("discount" + j!!.discountAmt)
                    }
                }
            }

        }
        if (mType == "Sale" || mType == "Order") {
            itemDiscountAmt = discount_total
        }

        System.out.println("riddhiIncvoic--> " + itemDiscountAmt)

        if (mType != "Stock") {

            /*  if (mType == "Sale" || mType == "Order" || mType == "Delivery" || mType == "AllDelivery") {*/
            if (mType == "Sale" || mType == "Order") {
                if (isDiscountApplied) {
                    itemDiscountAmt = discount_total
                    for (i in 0 until orderViewItemsList!!.size) {
                        var totalAmount = 0.0
                        if (mType == "Delivery" || mType == "AllDelivery") {
                            totalAmount =
                                orderViewItemsList[i]!!.itemSelectUOM[0].totalAmt.toDouble()
                        } else {
                            totalAmount =
                                orderViewItemsList[i]!!.itemSelectUOM[0].grossPrice.toDouble()
                        }
                        System.out.println("pp--> " + grossAmt + "total-->" + totalAmount)

                        if (orderItemsList[i]!!.itemSelectUOM[0].uomId == "1") {
                            var disAmt = orderItemsList[i]!!.itemSelectUOM[0].discountAmt.toFloat()
                            //  var disAmt = (discountPercent * totalAmount)/100
                            orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                disAmt.toString()//row wise discount
                            //////row wise net amount
                            var basisAmount =
                                (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                            var mNetAmt = basisAmount.toDouble() - (disAmt)
                            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                            ////
                            itemDiscountAmt += disAmt
                        }
                        //  var totalAmount =grossAmt
                        /* if (db!!.checkMaterialDiscountmExist(orderViewItemsList[i]!!.itemId.toString())) {
                             if (discountType.equals("1")) {
                                 var disAmt = (discountPercent / 100) * totalAmount
                                 //  var disAmt = (discountPercent * totalAmount)/100
                                 orderViewItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                     disAmt.toString()//row wise discount
                                 //////row wise net amount
                                 var basisAmount =
                                     (orderViewItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                 var mNetAmt = basisAmount.toDouble() - (disAmt)
                                 orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                 ////
                                 itemDiscountAmt += disAmt
                                 System.out.println("pp--> " + totalAmount + "total-->" + itemDiscountAmt + "," + disAmt)
                             }


                         }*/

                    }

                }
            }


        }

        //totalAmt = totalAmt - itemDiscountAmt
        totalAmt = grossAmt - itemDiscountAmt
        //totalAmt=totalAmt+vatAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        grossAmt = grossAmt - vatAmt
        binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

        binding.tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        /*   if (mType == "Sale") {
               //basisAmount=grossAmt

               //  totalAmt = grossAmt - itemDiscountAmt
               //  netAmt=grossAmt
               // grossAmt=totalAmt-itemDiscountAmt
               grossAmt = grossAmt - vatAmt

               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           } else {
               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           }*//*binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)*/

        binding.txtVat.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        binding.txtDiscount.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        binding.txtGross.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        binding.txtGrandTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)



        Log.e(
            "total cal-",
            "basisAmount" + basisAmount + "\nnetAmt" + netAmt + "\nvatAmt" + vatAmt + "\nitemDiscountAmt" + itemDiscountAmt + "\ngross" + totalAmt + "\ntotal" + grossAmt
        )

    }

    @SuppressLint("SetTextI18n")
    private fun calculateReturnPrice() {
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0
        var mVat = 0.0
        Log.e("itemlist", Gson().toJson(returnItemsList))
        for (i in 0 until returnItemsList!!.size) {
            if (orderViewItemsList[i]!!.vatPercentage != "0") {
                mVat =
                    returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18).toDouble()
                vatAmt = vatAmt.plus(mVat)
                returnItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            } else {
                mVat = 0.0
                vatAmt = vatAmt.plus(mVat)
                returnItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            }
            basisAmount =
                basisAmount.plus((returnItemsList[i]!!.itemSelectUOM!![0].grossPrice.toDouble() / 1.18))
            var mNetAmt = returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (mVat)
            netAmt = netAmt.plus(mNetAmt)
            System.out.println("net-->" + basisAmount)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
            for (j in returnItemsList[i]!!.itemSelectUOM!!) {
                grossPrice = (j!!.uomQty.toDouble() * j!!.uomPrice.toDouble())
                grossAmt = grossAmt.plus(grossPrice)
                var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()

                totalAmt = totalAmt.plus(grossPrice)


            }
            return_total = totalAmt
            System.out.println("riddhiReturn--> " + return_total)
        }
        var discountPercent = 0.0
        var discountType = ""
        if (mType != "Stock") {
            var carIdList = db!!.getCategoryIdList()
            for (item in carIdList!!) {
//
                if (item.lower_range <= totalAmt && item.upper_range >= totalAmt) {
                    isDiscountApplied = true
                    discountType = item.discount_type
                    if (item.discount_type.equals("1")) {
                        discountPercent = item.discount_value
                    } else {
                        discountPercent = item.discount_value

                    }


                }

            }

            /* if (mType == "Sale" || mType == "Order" || mType == "Delivery" || mType == "AllDelivery") {*/
            if (mType == "Sale" || mType == "Order") {
                if (isDiscountApplied) {
                    for (i in 0 until returnItemsList!!.size) {
                        var totalAmount =
                            returnItemsList[i]!!.itemSelectUOM[0].grossPrice.toDouble()
                        System.out.println("pp--> " + grossAmt + "total-->" + totalAmount)
                        //  var totalAmount =grossAmt
                        if (db!!.checkMaterialDiscountmExist(returnItemsList[i]!!.itemId.toString())) {

                            if (discountType.equals("1")) {
                                var disAmt = (discountPercent / 100) * totalAmount
                                //  var disAmt = (discountPercent * totalAmount)/100
                                returnItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                    disAmt.toString()//row wise discount
                                //////row wise net amount
                                var basisAmount =
                                    (returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                returnItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                ////
                                itemDiscountAmt += disAmt
                                System.out.println("pp--> " + totalAmount + "total-->" + itemDiscountAmt + "," + disAmt)
                            } else {
                                var disAmt = totalAmount - discountPercent
                                returnItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                    disAmt.toString()
                                //////row wise net amount
                                var basisAmount =
                                    (returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                                var mNetAmt = basisAmount.toDouble() - (disAmt)
                                returnItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                                ////
                                itemDiscountAmt += disAmt
                                System.out.println("pp--> " + totalAmount + "total1-->" + itemDiscountAmt + "," + disAmt)
                            }


                        }

                    }

                }
            }

        }

        //totalAmt = totalAmt - itemDiscountAmt
        totalAmt = grossAmt - itemDiscountAmt
        //totalAmt=totalAmt+vatAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        grossAmt = grossAmt - vatAmt/* binding.txtBasicAmt!!.text =
             Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)*/
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

        binding.tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        /*   if (mType == "Sale") {
               //basisAmount=grossAmt

               //  totalAmt = grossAmt - itemDiscountAmt
               //  netAmt=grossAmt
               // grossAmt=totalAmt-itemDiscountAmt
               grossAmt = grossAmt - vatAmt

               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           } else {
               binding.txtBasicAmt!!.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)
               binding.txtNet.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

               binding.tvTotal.text =
                   Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)
           }*//*binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)*/

        binding.txtVat.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        binding.txtDiscount.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        binding.txtGross.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        binding.txtGrandTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)



        Log.e(
            "total cal-",
            "basisAmount" + basisAmount + "\nnetAmt" + netAmt + "\nvatAmt" + vatAmt + "\nitemDiscountAmt" + itemDiscountAmt + "\ngross" + totalAmt + "\ntotal" + grossAmt
        )

    }

    var return_total: Double = 0.0
    var invoice_total: Double = 0.0

    @SuppressLint("SetTextI18n")
    private fun calculateReturnPriceOld() {
        basisAmount = 0.0
        grossAmt = 0.0
        itemDiscountAmt = 0.0
        discountAmt = 0.0
        netAmt = 0.0
        vatAmt = 0.0
        totalAmt = 0.0

        Log.e("itemlist", Gson().toJson(returnItemsList))
        for (i in 0 until returnItemsList!!.size) {

            var mVat =
                returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18).toDouble()
            vatAmt = vatAmt.plus(mVat)
            returnItemsList[i]!!.itemSelectUOM[0].vatAmt = mVat.toString()
            basisAmount =
                basisAmount.plus((returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18))
            var mNetAmt = returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() - (mVat)
            netAmt = netAmt.plus(mNetAmt)
//            orderViewItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
            var grossPrice = 0.0
            for (j in returnItemsList[i]!!.itemSelectUOM!!) {
                grossPrice = (j!!.uomQty.toDouble() * j!!.uomPrice.toDouble())
                grossAmt = grossAmt.plus(grossPrice)
                var vatPer = mPreferenceManager!!.getUserInfo()!!.data.vat.toDouble()

                totalAmt = totalAmt.plus(grossPrice)

            }
            return_total = totalAmt
            System.out.println("riddhiReturn--> " + return_total)
        }
        var discountPercent = 0.0
        var discountType = ""
        if (mType != "Stock") {
            var carIdList = db!!.getCategoryIdList()
            for (item in carIdList!!) {
//
                if (item.lower_range <= totalAmt && item.upper_range >= totalAmt) {
                    isDiscountApplied = true
                    discountType = item.discount_type
                    if (item.discount_type.equals("1")) {
                        discountPercent = item.discount_value
                    } else {
                        discountPercent = item.discount_value

                    }


                }

            }
            if (isDiscountApplied) {
                for (i in 0 until returnItemsList!!.size) {
                    var totalAmount =
                        returnItemsList[i]!!.itemSelectUOM[0].totalAmt.toDouble() / 1.18
                    if (db!!.checkMaterialDiscountmExist(returnItemsList[i]!!.itemId.toString())) {

                        if (discountType.equals("1")) {
                            var disAmt = (discountPercent / 100) * totalAmount
                            returnItemsList[i]!!.itemSelectUOM[0].discountAmt =
                                disAmt.toString()//row wise discount
                            //////row wise net amount
                            var basisAmount =
                                (returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                            var mNetAmt = basisAmount.toDouble() - (disAmt)
                            returnItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                            ////
                            itemDiscountAmt += disAmt
                        } else {
                            var disAmt = totalAmount - discountPercent
                            returnItemsList[i]!!.itemSelectUOM[0].discountAmt = disAmt.toString()
                            //////row wise net amount
                            var basisAmount =
                                (returnItemsList[i]!!.itemSelectUOM!![0].totalAmt.toDouble() / 1.18)
                            var mNetAmt = basisAmount.toDouble() - (disAmt)
                            returnItemsList[i]!!.itemSelectUOM[0].netAmt = mNetAmt.toString()
                            ////
                            itemDiscountAmt += disAmt
                        }


                    }
                }
            }
        }

        totalAmt = totalAmt - itemDiscountAmt
        netAmt = netAmt - itemDiscountAmt
        discountAmt = itemDiscountAmt

        binding.txtBasicAmt!!.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, basisAmount)
        binding.txtNet.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, netAmt)
        binding.txtVat.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, vatAmt)
        binding.txtDiscount.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, itemDiscountAmt)
        binding.txtGross.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        binding.txtGrandTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, grossAmt)

        binding.tvTotal.text =
            Utils.getCurrency(this) + " " + Utils.getCurrencyFormate2(this, totalAmt)

        Log.e(
            "total cal-",
            "basisAmount" + basisAmount + "\nnetAmt" + netAmt + "\nvatAmt" + vatAmt + "\nitemDiscountAmt" + itemDiscountAmt + "\ngross" + totalAmt + "\ntotal" + grossAmt
        )

    }

    private fun insertStockRequest(isPrint: String,loadNo:String) {

//        if (loadNo.isEmpty())
//            Log.e("orderno", mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString())
//        loadNo =
//            if (!mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString()
//                    .isNullOrEmpty()
//            )
//                Utils.getLastIndex(
//                    mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST).toString(), "load"
//                )
//            else "0"

        var mOrder = Order()
        mOrder.orderNo = loadNo/* mOrder.orderDate = orderDate*/

        mOrder.orderDate = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)


        db!!.insertStockRequest(mOrder, orderItemsList)
        //set Order Last Number
        mPreferenceManager!!.setString(Constants.LOAD_FROM_LAST, loadNo)
        AddStockActivity.isOrderCreated = true

        var data: JSONObject? = null
        try {
            jsonArray = createPrintStockData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_LOAD_REQUEST
        transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = ""
        transaction.tr_customer_name = ""
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        dismisDialog()

        if (isPrint == "1") {
            if (printer_configue == "movit") {
                /* val printObject = PrintLog(
                     this@OrderConfirmActivity, this@OrderConfirmActivity
                 )
                 printObject.execute("", jsonArray)*/
                val printObject = TanzaniaPrintLog(
                    this@OrderConfirmActivity, this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
            } else if (printer_configue == "ssevdv") {
                val printObject = PrinterHelper(
                    this@OrderConfirmActivity, this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@OrderConfirmActivity, this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
            }/* val printObject = PrinterHelper(
                 this@OrderConfirmActivity,
                 this@OrderConfirmActivity
             )
             printObject.execute("", jsonArray)*//* Utils.dialogPrint(this@OrderConfirmActivity, object : OnSearchableDialog {

                 override fun onItemSelected(selection: String?) {

                     if (selection.equals("yes", ignoreCase = true)) {
                         val `object` = PrintLog(
                             this@OrderConfirmActivity,
                             this@OrderConfirmActivity
                         )
                         `object`.execute("", jsonArray)
                     } else {
                         finish()
                     }
                 }
             })*/
            // finish()
        } else {
            finish()
        }

    }

    var return_no: String = ""
    var allItem: ArrayList<Item> = ArrayList()
    private fun insertReturnRequest(isPrint: String,loadNo: String) {

        /*if (loadNo.isEmpty()) Log.e(
            "returnno", mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString()
        )
        loadNo = Utils.getLastIndex(
            mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString(), "return"
        )*/

        System.out.println("pp-->" + str_image_bit)

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""
        mOrder.invoiceType = mReturnType
        mOrder.invoiceId = minvoiceReturnId
        mOrder.image1 = str_image_bit
        mOrder.image2 = str_image_bit2
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)
        if (mType == "ReturnInvoice") {
            mOrder.returnType = "1"
        } else {
            mOrder.returnType = "0"
        }
        mOrder.isExchange = "0"

        // db!!.insertReturn(mOrder, orderItemsList)
        db!!.insertReturnStockVan(mOrder, orderItemsList)

        for (order in orderItemsList) {
            System.out.println("oo-->" + order.itemSelectUOM.get(0).expiryDate)
        }

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.RETURN_FROM_LAST, loadNo)

        if (mType == "ReturnInvoice") {
            ReturnWithInvoiceItemActivity.isOrderCreated = true
        } else {
            AddStockActivity.isOrderCreated = true

            ReturnWithFdnActivity.isOrderCreated = true
        }

        db!!.markForReturnPost(loadNo)

        if (!db!!.checkSoldCustomerExist(mCustomer!!.customerId.toString())) {
            db!!.insertSoldCUstomer(mCustomer!!.customerId.toString(), mCustomer!!.customerCode)
        }

        var data: JSONObject? = null
        try {
            jsonArray = createPrintReturnData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        CustomerDetailActivity.completedTask++
        dismisDialog()
        if (mType == "Exchange") {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)
            val hr = c.get(Calendar.HOUR_OF_DAY)
            val min = c.get(Calendar.MINUTE)
            val sec = c.get(Calendar.SECOND)

            orderdate = String.format("%02d", day) + "-" + String.format(
                "%02d", month + 1
            ) + "-" + "$year" + " " + hr + ":" + min + ":" + sec
            insertInvoiceRequest(isPrint,loadNo)
        } else {
            if (isPrint == "1") {/*val printObject = PrinterHelper(
                    this@OrderConfirmActivity,
                    this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
                finish()*/
                if (printer_configue == "movit") {
                    val printObject = PrintLog(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                } else if (printer_configue == "ssevdv") {
                    val printObject = PrinterHelper(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                } else {
                    val printObject = TanzaniaPrintLog(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                }/*Utils.dialogPrint(this@OrderConfirmActivity, object : OnSearchableDialog {

                    override fun onItemSelected(selection: String?) {

                        if (selection.equals("yes", ignoreCase = true)) {
                            val `object` = PrintLog(
                                this@OrderConfirmActivity,
                                this@OrderConfirmActivity
                            )
                            `object`.execute("", jsonArray)
                        } else {
                            finish()
                        }
                    }
                })*/
            } else {
                finish()
            }
        }


    }

    private fun insertExchangeReturnRequest(isPrint: String,invoiceNo: String) {
        calculateReturnPrice()

      /*  if (loadNo.isEmpty()) Log.e(
            "returnno", mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString()
        )
        loadNo = Utils.getLastIndex(
            mPreferenceManager!!.getString(Constants.RETURN_FROM_LAST).toString(), "return"
        )*/
        loadNo = db!!.generateReturnNumber()

        return_no = loadNo
        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""
        mOrder.isExchange = "1"
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)

        //   db!!.insertReturn(mOrder, returnItemsList)
        db!!.insertReturnStockVan(mOrder, returnItemsList)

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.RETURN_FROM_LAST, loadNo)
        AddExchangeActivity.isOrderCreated = true

        db!!.markForReturnPost(loadNo)

        if (!db!!.checkSoldCustomerExist(mCustomer!!.customerId.toString())) {
            db!!.insertSoldCUstomer(mCustomer!!.customerId.toString(), mCustomer!!.customerCode)
        }

        var data: JSONObject? = null
        try {
            jsonArray = createPrintReturnData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_RETURN_REQUEST
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = jsonArray.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        dismisDialog()

        if (mType == "Exchange") {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)
            val hr = c.get(Calendar.HOUR_OF_DAY)
            val min = c.get(Calendar.MINUTE)
            val sec = c.get(Calendar.SECOND)

            orderdate = String.format("%02d", day) + "-" + String.format(
                "%02d", month + 1
            ) + "-" + "$year" + " " + hr + ":" + min + ":" + sec
            insertInvoiceRequest(isPrint,invoiceNo)
        } else {
            if (isPrint == "1") {/* val printObject = PrinterHelper(
                     this@OrderConfirmActivity,
                     this@OrderConfirmActivity
                 )
                 printObject.execute("", jsonArray)*/
                if (printer_configue == "movit") {
                    val printObject = PrintLog(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                } else if (printer_configue == "ssevdv") {
                    val printObject = PrinterHelper(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                } else {
                    val printObject = TanzaniaPrintLog(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                }
                finish()
            } else {
                finish()
            }
        }


    }

    @SuppressLint("SuspiciousIndentation")
    private fun insertOrderRequest(isPrint: String,loadNo:String) {
        Log.e("date", delveryDates)
       /* if (loadNo.isEmpty()) Log.e(
            "orderno", mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString()
        )
        loadNo = Utils.getLastIndex(
            mPreferenceManager!!.getString(Constants.ORDER_FROM_LAST).toString(), "order"
        )*/

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = Utils.getCurrencyFormate2(this, grossAmt).replace(",", "").toString()
        mOrder.discount = Utils.getCurrencyFormate2(this, discountAmt).replace(",", "").toString()
        mOrder.net = Utils.getCurrencyFormate2(this, netAmt).replace(",", "").toString()
        mOrder.vat = Utils.getCurrencyFormate2(this, vatAmt).replace(",", "").toString()
        mOrder.total = Utils.getCurrencyFormate2(this, totalAmt).replace(",", "").toString()
        mOrder.basicAmount =
            Utils.getCurrencyFormate2(this, basisAmount).replace(",", "").toString()
        mOrder.comment = ""
        mOrder.loadStatus = "Pending"
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)

        mOrder.latitude = AppConstants.Latitude
        mOrder.longitude = AppConstants.Longitude

        db!!.insertOrder(mOrder, orderViewItemsList)

        if (db!!.checkPlanCustomerExist((mCustomer!!.customerId.toString()))) {
            if (!db!!.checkSoldCustomerExist(mCustomer!!.customerId.toString())) {
                db!!.insertSoldCUstomer(mCustomer!!.customerId.toString(), mCustomer!!.customerCode)
            }
        }

        var mTimeSlot = Utils.checkTimeSlot()
        if (db!!.checkOrderTimeExist(mTimeSlot.toString())) {
            var mExist = db!!.getTimeOrderAmount(mTimeSlot.toString())
            var mTotal = totalAmt + mExist.toDouble()
            db!!.updateTimeOrderStatus(mTimeSlot.toString(), mTotal.toString())
        } else {
            db!!.insertOrderAMOUTNT(mTimeSlot.toString(), totalAmt.toString())
        }

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.ORDER_FROM_LAST, loadNo)
        AddStockActivity.isOrderCreated = true
        CustomerDetailActivity.OrderCount++
        CustomerDetailActivity.completedTask++
        db!!.markForOrderPost(loadNo)


        Log.e("dilverytime", Utils.getCurrentTime())

        var data: JSONObject? = null
        try {
            jsonArray = createPrintOrderData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_ORDER_REQUEST
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        dismisDialog()

        if (isPrint == "1") {
            if (printer_configue == "movit") {
                val printObject = PrintLog(
                    this@OrderConfirmActivity, this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
            } else if (printer_configue == "ssevdv") {
                val printObject = PrinterHelper(
                    this@OrderConfirmActivity, this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
            } else {
                val printObject = TanzaniaPrintLog(
                    this@OrderConfirmActivity, this@OrderConfirmActivity
                )
                printObject.execute("", jsonArray)
            }
            // finish()
        } else {
            finish()
        }

//        Utils.dialogPrint(this, object : OnSearchableDialog {
//
//            override fun onItemSelected(selection: String?) {
//
//                if (selection.equals("yes", ignoreCase = true)) {
//
////                        val `object` = PrintLog(
////                            this@OrderConfirmActivity,
////                            this@OrderConfirmActivity
////                        )
////                        `object`.execute("", jsonArray)
//
//                    finish()
//                } else {
//                    finish()
//                }
//            }
//        })

    }

    var mOrder_callback = Order()
    var data_send_direct: String = ""
    var data_invoice: JSONObject? = null
    private var jsonArrayCollection: JSONArray? = null
    private fun insertInvoiceRequest(isPrint: String,invoiceNo:String) {
        var mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())

      /*  try {
            if (db!!.getBiggestInvoiceNumber()!!.isNotEmpty()) {
                mPreferenceManager!!.setString(
                    Constants.INVOICE_FROM_LAST,
                    db!!.getBiggestInvoiceNumber()
                )
            }
        } catch (e: Exception) {
        }*/

     /*   if (draft_invoice == "") {
            if (loadNo.isEmpty()) Log.e(
                "invoiceno", mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString()
            )
            if (is_load_no_created == false) {
                loadNo = Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                    "invoice"
                )
            }

        } else {
            loadNo = draft_invoice
            db!!.markForInvoiceDraftPost(draft_invoice)
        }
        if (mType == "Exchange") {
            loadNo = Utils.getLastIndex(
                mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                "invoice"
            )
        }*/



        //set Order Last Number
        /*if (draft_invoice == "") {

            var checkInvoiceNumber = db!!.checkInvoiceItemExist(loadNo)
            System.out.println("chck invoice-->" + checkInvoiceNumber)
            if (!checkInvoiceNumber) {
                mPreferenceManager!!.setString(Constants.INVOICE_FROM_LAST, loadNo)
            } else {
                loadNo = Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                    "invoice"
                )
                mPreferenceManager!!.setString(Constants.INVOICE_FROM_LAST, loadNo)
            }

        }*/
        // ✅ Generate invoice number safely from DB
       // loadNo = db!!.generateInvoiceNumber()
        loadNo=invoiceNo
        System.out.println("check invoice--> " + loadNo)

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = Utils.getCurrentDate() + " " + Utils.get24CurrentTime()
        mOrder.deliveryDate = Utils.getCurrentDate() + " " + Utils.get24CurrentTime()
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""
        mOrder.fdnNumber = mURAInvNo
        mOrder.fdnCode = mVEFCode
        mOrder.fdnQR = mQRCode
        mOrder.invoiceType = mInvoiceType
        mOrder.paymentMode = "Credit"
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)
        mOrder.discount_type=discount_type_pass

        if (mType == "Exchange") {
            mOrder.isExchange = "1"
        } else {
            mOrder.isExchange = "0"
        }


        if (mType != "Delivery") {
            if (mType == "Exchange") {

                /* ExchangeConfirmActivity.isOrderCreated = true
                     ExchangeSalesActivity.isOrderCreated = true
                     AddExchangeActivity.isOrderCreated = true*/

            } else {
                SalesActivity.isOrderCreated = true
                SalesActivity.orderCount++
                SalesDraftActivity.isOrderCreated = true
                SalesDraftActivity.orderCount++
                CustomerDetailActivity.InvoiceCount++
                CustomerDetailActivity.completedTask++
            }
        } else {
            db!!.updateDelvieryStatus(deliveryNo)
        }

        /* db!!.markForInvoicePost(loadNo)*/

        var data: JSONObject? = null
        try {
            jsonArray = createPrintSalesData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
            data_invoice = data
            System.out.println("json--> " + data.toString())
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        /*   val transaction = Transaction()
           transaction.tr_type = Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST
           transaction.tr_date_time = orderdate
           transaction.tr_date_delivery = delveryDates
           transaction.tr_customer_num = mCustomer!!.customerCode
           transaction.tr_customer_name = mCustomer!!.customerName
           transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
           transaction.tr_invoice_id = loadNo
           transaction.tr_order_id = ""
           transaction.tr_collection_id = ""
           transaction.tr_pyament_id = ""
           transaction.tr_printData = data.toString()
           transaction.tr_is_posted = "No"
           db!!.insertTransaction(transaction)*/
        data_send_direct = data.toString()

        mOrder_callback = mOrder
        dismisDialog()
        if (mType == "Exchange") {

            System.out.println("inoice-->"+loadNo)

            db!!.insertInvoice(mOrder, orderItemsList)

            db!!.markForInvoicePost(loadNo)

            val transaction = Transaction()
            transaction.tr_type = Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST
            transaction.tr_date_time = orderdate
            transaction.tr_date_delivery = delveryDates
            transaction.tr_customer_num = mCustomer!!.customerCode
            transaction.tr_customer_name = mCustomer!!.customerName
            transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
            transaction.tr_invoice_id = loadNo
            transaction.tr_order_id = ""
            transaction.tr_collection_id = ""
            transaction.tr_pyament_id = ""
            transaction.tr_printData = jsonArray.toString()
            transaction.tr_is_posted = "No"
            db!!.insertTransaction(transaction)

            insertExchangeRequest(loadNo)
        } else {
            if (mCustomerType == "3") {
                if (isPrint == "1") {/*  val printObject = PrintLog(
                          this@OrderConfirmActivity,
                          this@OrderConfirmActivity
                      )
                      printObject.execute("", jsonArray)*//* callPaymentActivity()*/
                    if (printer_configue == "movit") {
                        val printObject = TanzaniaPrintLog(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelper(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else {
                        val printObject = TanzaniaPrintLog(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    }

                } else {
                    callDirectPaymentActivity(mOrder)
                }

            } else {
                if (isPrint == "1") {
                    if (printer_configue == "movit") {
                        val printObject = PrintLog(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelper(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else {
                        val printObject = TanzaniaPrintLog(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    }/*displayDirectInvoiceAlert(
                        this@OrderConfirmActivity,
                        "Do you want to collect the payment?",
                        mOrder
                    )*/

                } else {
                    val alertDialogBuilder = AlertDialog.Builder(this@OrderConfirmActivity)
                    alertDialogBuilder.setTitle("Alert")
                        .setMessage("Do you want to collect the payment?").setCancelable(false)
                        .setPositiveButton("Yes") { dialog, which ->
                            dialog.dismiss()
                            db!!.deleteInvoiceDraft(loadNo)
                            callDirectPaymentActivity(mOrder)
                        }.setNegativeButton("No") { dialog, which ->
                            var outStand =
                                db!!.getCustomerTotalOutstandingAmt(mCustomer!!.customerId.toString())

                            var creditlint = 0.0
                            try {
                                creditlint = mCustomer!!.credit_limit.toDouble()
                            } catch (e: Exception) {
                                creditlint = 0.0
                            }
                            System.out.println("amount--> " + creditlint)

                            var total = outStand.toDouble() + totalAmt

                            if (creditlint.toDouble() == 0.0) {

                                displayCreditlimitAlert(
                                    this@OrderConfirmActivity,
                                    "Your Creditlimit is over pay cash or terminate the transaction.",
                                    mOrder
                                )
                            } else if (creditlint.toDouble() <= total) {
                                displayCreditlimitAlert(
                                    this@OrderConfirmActivity,
                                    "Your Credit-limit is over pay cash or terminate the transaction.",
                                    mOrder
                                )
                            } else {
                                // if (draft_invoice == "") {
                                db!!.insertInvoice(mOrder, orderItemsList)

                                db!!.markForInvoicePost(loadNo)
                                db!!.deleteInvoiceDraft(loadNo)/*} else {
                                    db!!.markForInvoiceDraftPost(loadNo)
                                }*/

                                val transaction = Transaction()
                                transaction.tr_type = Constants.TRANSACTION_TYPES.TT_INVOICE_REQUEST
                                transaction.tr_date_time = orderdate
                                transaction.tr_date_delivery = delveryDates
                                transaction.tr_customer_num = mCustomer!!.customerCode
                                transaction.tr_customer_name = mCustomer!!.customerName
                                transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                                transaction.tr_invoice_id = loadNo
                                transaction.tr_order_id = ""
                                transaction.tr_collection_id = ""
                                transaction.tr_pyament_id = ""
                                transaction.tr_printData = data.toString()
                                transaction.tr_is_posted = "No"
                                db!!.insertTransaction(transaction)

                                db!!.addOutstanding(
                                    loadNo,
                                    "",
                                    Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                                    mCustomer!!.customerId.toString(),
                                    totalAmt.toString()
                                )
                                dialog.dismiss()
                                // finish()
                                var data_collection: JSONObject? = null
                                try {
                                    jsonArrayCollection = createPrintPaymentData(loadNo)
                                    data_collection = JSONObject()
                                    data_collection.put("data", jsonArrayCollection as JSONArray?)
                                } catch (e: java.lang.Exception) {
                                    e.printStackTrace()
                                }

                                Utils.dialogPrint(this, object : OnSearchableDialog {

                                    override fun onItemSelected(selection: String?) {

                                        if (selection.equals("yes", ignoreCase = true)) {
                                            if (printer_configue == "movit") {
                                                val printObject = PrintLog(
                                                    this@OrderConfirmActivity,
                                                    this@OrderConfirmActivity
                                                )
                                                printObject.execute("", jsonArrayCollection)
                                            } else if (printer_configue == "ssevdv") {
                                                val printObject = PrinterHelper(
                                                    this@OrderConfirmActivity,
                                                    this@OrderConfirmActivity
                                                )
                                                printObject.execute("", jsonArray)
                                            } else {
                                                val printObject = TanzaniaPrintLog(
                                                    this@OrderConfirmActivity,
                                                    this@OrderConfirmActivity
                                                )
                                                printObject.execute("", jsonArrayCollection)
                                            }
                                            //finish()
                                        } else {
                                            finish()
                                        }
                                    }
                                })
                            }


                        }
                    // create alert dialog
                    //db!!.deleteInvoiceDraft(loadNo)
                    val alertDialog = alertDialogBuilder.create()
                    // show it
                    alertDialog.show()
                }

            }
        }


    }


    private fun insertInvoiceDraftRequest(isPrint: String) {
        System.out.println("cpp--> " + draft_invoice)
        if (draft_invoice == "") {
           /* if (loadNo.isEmpty()) Log.e(
                "invoiceno", mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString()
            )
            if (is_load_no_created == false) {
                try {
                    if (db!!.getBiggestInvoiceNumber()!!.isNotEmpty()) {
                        mPreferenceManager!!.setString(
                            Constants.INVOICE_FROM_LAST,
                            db!!.getBiggestInvoiceNumber()
                        )
                    }
                } catch (e: Exception) {
                }
                loadNo = Utils.getLastIndex(
                    mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(),
                    "invoice"
                )
            }
            //set Order Last Number
            mPreferenceManager!!.setString(Constants.INVOICE_FROM_LAST, loadNo)*/
            loadNo = db!!.generateInvoiceNumber()

        } else {
            loadNo = draft_invoice

        }

      //  loadNo = db!!.generateInvoiceNumber()


        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = orderDate
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""
        mOrder.fdnNumber = mURAInvNo
        mOrder.fdnCode = mVEFCode
        mOrder.fdnQR = mQRCode
        mOrder.invoiceType = mInvoiceType
        mOrder.isExchange = "0"
        mOrder.invoiceType = mInvoiceType


        if (mType != "Delivery") {
            if (mType == "Exchange") {

            } else {
                SalesActivity.isOrderCreated = true
                SalesActivity.orderCount++
                SalesDraftActivity.isOrderCreated = true
                SalesDraftActivity.orderCount++
                CustomerDetailActivity.InvoiceCount++
                CustomerDetailActivity.completedTask++
            }
        } else {
            db!!.updateDelvieryStatus(deliveryNo)
        }


        db!!.deleteInvoiceItemDraft(loadNo)
        db!!.deleteInvoiceDraft(loadNo)

        mOrder_callback = mOrder
        dismisDialog()

        db!!.insertInvoiceDraft(mOrder, orderItemsList)

        db!!.markForInvoicePost(loadNo)


        finish()


    }

    private fun insertSampleRequest() {

        if (loadNo.isEmpty()) Log.e(
            "invoiceno", mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString()
        )
        loadNo = Utils.getLastIndex(
            mPreferenceManager!!.getString(Constants.INVOICE_FROM_LAST).toString(), "invoice"
        )

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = ""
        mOrder.discount = ""
        mOrder.net = ""
        mOrder.vat = ""
        mOrder.total = ""
        mOrder.comment = ""

        db!!.insertSample(mOrder, orderItemsList)

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.INVOICE_FROM_LAST, loadNo)

        SampleSaleActivity.isOrderCreated = true

        db!!.markForSamplePost(loadNo)


        var data: JSONObject? = null
        try {
            jsonArray = createPrintInvoiceData(loadNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_SAMPLE_REQUEST
        //Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = loadNo
        transaction.tr_order_id = ""
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        CustomerDetailActivity.completedTask++
        Utils.dialogPrint(this, object : OnSearchableDialog {

            override fun onItemSelected(selection: String?) {

                if (selection.equals("yes", ignoreCase = true)) {/* val printObject = PrinterHelper(
                         this@OrderConfirmActivity,
                         this@OrderConfirmActivity
                     )
                     printObject.execute("", jsonArray)*/
                    if (printer_configue == "movit") {
                        val printObject = PrintLog(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else if (printer_configue == "ssevdv") {
                        val printObject = PrinterHelper(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    } else {
                        val printObject = TanzaniaPrintLog(
                            this@OrderConfirmActivity, this@OrderConfirmActivity
                        )
                        printObject.execute("", jsonArray)
                    }

                    finish()
                } else {
                    finish()
                }
            }
        })

    }

    private fun insertExchangeRequest(invoiceNo: String) {
        if (mType == "Exchange") {
            calculateOrderPrice()
        }

//        if (this.loadNo.isEmpty()) Log.e(
//            "Exchange", mPreferenceManager!!.getString(Constants.EXCHANGE_FROM_LAST).toString()
//        )
//        loadNo = Utils.getLastIndex(
//            mPreferenceManager!!.getString(Constants.EXCHANGE_FROM_LAST).toString(), "Exchange"
//        )
        System.out.println("invoice->"+invoiceNo)
        loadNo=db!!.generateExchangeNumber()

        var mOrder = Order()
        mOrder.orderNo = loadNo
        mOrder.orderDate = orderdate
        mOrder.deliveryDate = delveryDates
        mOrder.customerId = mCustomer!!.customerId.toString()
        mOrder.gross = grossAmt.toString()
        mOrder.discount = discountAmt.toString()
        mOrder.net = netAmt.toString()
        mOrder.vat = vatAmt.toString()
        mOrder.total = totalAmt.toString()
        mOrder.comment = ""
        mOrder.invoiceNo = invoiceNo
        mOrder.returnNo = return_no
        mOrder.trip_id = mPreferenceManager!!.getString(Constants.TRIPID)

        db!!.insertExchange(mOrder, returnItemsList)

        //set Order Last Number
        mPreferenceManager!!.setString(Constants.EXCHANGE_FROM_LAST, this.loadNo)

        if (mType != "Delivery") {
            if (mType == "Exchange") {
                ExchangeConfirmActivity.isOrderCreated = true
                ExchangeSalesActivity.isOrderCreated = true
                AddExchangeActivity.isOrderCreated = true
            } else {
                SalesActivity.isOrderCreated = true
            }
        } else {
            db!!.updateDelvieryStatus(deliveryNo)
        }

        db!!.markForExchangePost(loadNo)


        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_EXCHANGE_REQUEST
        transaction.tr_date_time = orderdate
        transaction.tr_date_delivery = delveryDates
        transaction.tr_customer_num = mCustomer!!.customerCode
        transaction.tr_customer_name = mCustomer!!.customerName
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = invoiceNo
        transaction.tr_order_id = loadNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = ""
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        var mCustomerType = db!!.getCustomerType(mCustomer!!.customerId.toString())

        if (mType == "Exchange") {
            var data: JSONObject? = null
            try {
                jsonArray = createPrintExchangeData(invoiceNo)
                data = JSONObject()
                data.put("data", jsonArray as JSONArray?)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
            CustomerDetailActivity.completedTask++
            Utils.dialogPrint(this, object : OnSearchableDialog {

                override fun onItemSelected(selection: String?) {

                    if (selection.equals("yes", ignoreCase = true)) {/*  val printObject = PrinterHelper(
                              this@OrderConfirmActivity,
                              this@OrderConfirmActivity
                          )
                          printObject.execute("", jsonArray)*/
                        if (printer_configue == "movit") {
                            val printObject = PrintLog(
                                this@OrderConfirmActivity, this@OrderConfirmActivity
                            )
                            printObject.execute("", jsonArray)
                        } else if (printer_configue == "ssevdv") {
                            val printObject = PrinterHelper(
                                this@OrderConfirmActivity, this@OrderConfirmActivity
                            )
                            printObject.execute("", jsonArray)
                        } else {
                            val printObject = TanzaniaPrintLog(
                                this@OrderConfirmActivity, this@OrderConfirmActivity
                            )
                            printObject.execute("", jsonArray)
                        }
                        // finish()
                    } else {
                        finish()
                    }
                }
            })
        } else {
            if (mCustomerType == "3") {
                callPaymentActivity()
            } else {
                displayInvoiceAlert(
                    this@OrderConfirmActivity, "Do you want to collect the payment?"
                )
            }
        }


        /*  Utils.dialogPrint(this, object : OnSearchableDialog {

              override fun onItemSelected(selection: String?) {

                  if (selection.equals("yes", ignoreCase = true)) {
                          val `object` = PrintLog(
                              this@OrderConfirmActivity,
                              this@OrderConfirmActivity
                          )
                          `object`.execute("", jsonArray)

                  }
             }
          })*/


    }

    fun displayAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert").setMessage(message).setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                callPaymentActivity()
            }.setNegativeButton("No") { dialog, which ->
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun displayDirectInvoiceAlert(mContext: Context, message: String, mOrder: Order) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert").setMessage(message).setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                callDirectPaymentActivity(mOrder)
            }.setNegativeButton("No") { dialog, which ->
                // if (mCustomerType != "3") {
                db!!.addOutstanding(
                    loadNo,
                    "",
                    Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                    mCustomer!!.customerId.toString(),
                    totalAmt.toString()
                )
                // }
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun displayCreditlimitAlert(mContext: Context, message: String, mOrder: Order) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert").setMessage(message).setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                callDirectPaymentActivity(mOrder)
            }.setNegativeButton("No") { dialog, which ->
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }


    fun displayCreditlimitAlertprint(mContext: Context, message: String, mOrder: Order) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert").setMessage(message).setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                invoice_payment = "1"
                insertInvoiceRequest("1",loadNo)
                // callDirectPaymentActivity(mOrder)
            }.setNegativeButton("No") { dialog, which ->
                dialog.dismiss()
                SalesActivity.isOrderCreated = true
                SalesActivity.orderCount++
                SalesDraftActivity.isOrderCreated = true
                SalesDraftActivity.orderCount++
                CustomerDetailActivity.InvoiceCount++
                CustomerDetailActivity.completedTask++
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }


    fun displayInvoiceAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert").setMessage(message).setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                callPaymentActivity()
            }.setNegativeButton("No") { dialog, which ->
                // if (mCustomerType != "3") {
                db!!.addOutstanding(
                    loadNo,
                    "",
                    Utils.getCurrentDate() + " " + Utils.getCurrentTime(),
                    mCustomer!!.customerId.toString(),
                    totalAmt.toString()
                )
                // }
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun displayAlertOrder(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert").setMessage(message).setCancelable(false)
            .setPositiveButton("Yes") { dialog, which ->
                dialog.dismiss()
                //date and time set
                dialogOrderNote(this@OrderConfirmActivity)

            }.setNegativeButton("No") { dialog, which ->
                dialog.dismiss()
                finish()
            }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun dialogOrderNote(mContext: Context?) {
        val alertDialog = Dialog(mContext!!)
        alertDialog.setCancelable(false)
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        alertDialog.setContentView(R.layout.dialog_order_note_details)
        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        var textDate: TextView = alertDialog.findViewById<TextView>(R.id.textDate)
        var textDateDilvery: TextView = alertDialog.findViewById<TextView>(R.id.textDelivery)
        var etNote: EditText = alertDialog.findViewById<EditText>(R.id.edt_notet)

        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        textDate.text = String.format("%02d", day) + "-" + String.format(
            "%02d", month + 1
        ) + "-" + "$year"
        orderdate = String.format("%02d", day) + "-" + String.format(
            "%02d", month + 1
        ) + "-" + "$year"

        alertDialog.findViewById<View>(R.id.selectDateView).setOnClickListener {
            // showDateDialog(textDate)
        }

        alertDialog.findViewById<View>(R.id.dilveryDateView).setOnClickListener {
            showDilveryDialog(textDateDilvery)
        }

        alertDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {


            /* if (textDate.text.toString() == textDateDilvery.text.toString()) {
                 Toast.makeText(
                     this@OrderConfirmActivity,
                     "Order date can not be same as today date.Please select other order date.",
                     Toast.LENGTH_SHORT
                 ).show()
             } else*/ if (textDateDilvery.text.toString() == "Delivery Date") {
            Toast.makeText(
                this@OrderConfirmActivity, "Please select order date.", Toast.LENGTH_SHORT
            ).show()
        } else {
            showOrderPreview("Order", textDate.text.toString(), textDateDilvery.text.toString())
            alertDialog.dismiss()
        }
            // insertOrderRequest()

        }

        alertDialog.findViewById<View>(R.id.btn_cancel).setOnClickListener { //your business logic

            alertDialog.dismiss()
        }

        alertDialog.show()
    }

    @SuppressLint("SetTextI18n")
    private fun showDateDialog(textDate: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textDate.text = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d", monthOfYear + 1
                ) + "-" + "$year"
                orderdate = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d", monthOfYear + 1
                ) + "-" + "$year"

            },
            year,
            month,
            day
        )
        dpd.show()
    }

    @SuppressLint("SetTextI18n")
    private fun showDilveryDialog(textDate: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dpd = android.app.DatePickerDialog(
            this,
            android.app.DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textDate.text = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d", monthOfYear + 1
                ) + "-" + "$year"
                delveryDates = String.format("%02d", dayOfMonth) + "-" + String.format(
                    "%02d", monthOfYear + 1
                ) + "-" + "$year"
            },
            year,
            month,
            day
        )
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    fun callDirectPaymentActivity(mOrder: Order) {

        db!!.deleteInvoiceDraft(loadNo)
        startActivity(Intent(this, DirectPaymentDetailActivity::class.java).apply {
            this.putExtra("invoiceNo", loadNo)
            this.putExtra("invoiceAmount", totalAmt.toString())
            this.putExtra("customerCode", customerCode)

            this.putExtra("orderDate", orderdate)
            this.putExtra("deliveryDate", orderdate)
            this.putExtra("customerId", mCustomer!!.customerId.toString())
            this.putExtra("gross", grossAmt.toString())
            this.putExtra("discount", discountAmt.toString())
            this.putExtra("net", netAmt.toString())
            this.putExtra("vat", vatAmt.toString())
            this.putExtra("total", totalAmt.toString())
            this.putExtra("comment", "")
            this.putExtra("fdnNumber", mURAInvNo)
            this.putExtra("fdnCode", mVEFCode)
            this.putExtra("fdnQR", mQRCode)
            this.putExtra("invoice_total", invoice_send)
            this.putExtra("invoicetype", mInvoiceDrft)
            this.putExtra("discount_type", discount_type_pass)
            this.putExtra("orderItemList", Gson().toJson(orderItemsList))

        })
        finish()
    }

    fun callPaymentActivity() {
        db!!.deleteInvoiceDraft(loadNo)

        startActivity(Intent(this, PaymentDetailActivity::class.java).apply {
            this.putExtra("invoiceNo", loadNo)
            this.putExtra("invoiceAmount", totalAmt.toString())
            this.putExtra("customerCode", customerCode)
        })
        finish()
    }

    class getAsyncTask internal constructor(context: OrderConfirmActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<OrderConfirmActivity> = WeakReference(context)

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
        var mFilePath = "load_$timeStamp.png"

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

    fun showCustomerImageCapture() {

        val dialog = Dialog(this@OrderConfirmActivity)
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
            if (mPhotoFile == null) {
                Toast.makeText(
                    this@OrderConfirmActivity, "Please upload image!", Toast.LENGTH_SHORT
                ).show()
            } else {
                dialog.dismiss()
                //uploadImages()
                //uploadImagesData()

                showOrderPreview("Delivery", "", "")
            }
        }
    }

    private fun selectImage() {
        val items = arrayOf<CharSequence>("Take Photo", "Cancel")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this@OrderConfirmActivity)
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
        Dexter.withActivity(this).withPermissions(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
        ).withListener(object : MultiplePermissionsListener {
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
                token: PermissionToken,
            ) {
                token.continuePermissionRequest()
            }
        }).withErrorListener { error ->
            Toast.makeText(applicationContext, "Error occurred! ", Toast.LENGTH_SHORT).show()
        }.onSameThread().check()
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

    var str_image_bit = ""
    var str_image_bit2 = ""
    fun uriToBase64(context: Context, uri: Uri): String {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        return bitmapToBase64(bitmap)
    }

    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    fun compressBase64Image(
        base64String: String,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 50 // 0..100
    ): String? {
        return try {
            // 1. Decode Base64 to byte array
            val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)

            // 2. Convert to Bitmap
            val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)

            // 3. Compress Bitmap to JPEG/PNG
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(format, quality, outputStream)
            val compressedBytes = outputStream.toByteArray()

            // 4. Convert back to Base64
            Base64.encodeToString(compressedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PHOTO_REQUEST && resultCode == RESULT_OK) {
            try {
                if (mType == "Return") {
                    if (isImage1) {
                        mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                        //str_image_bit = uriToBase64(this, Uri.fromFile(mPhotoFile))
                        val compressedBase64 = uriToBase64(this, Uri.fromFile(mPhotoFile))

                        str_image_bit =
                            compressBase64Image(
                                compressedBase64,
                                Bitmap.CompressFormat.JPEG,
                                40
                            ).toString()

                        img1.visibility = View.GONE
                        icPhoto1.visibility = View.VISIBLE
                        icPhoto1.setImageURI(Uri.fromFile(mPhotoFile))
                        mImag1Path = mPhotoFile!!.absolutePath
                    } else if (isImage2) {
                        mPhotoFile = mCompressor!!.compressToFile(mPhotoFile!!)
                       // str_image_bit2 = uriToBase64(this, Uri.fromFile(mPhotoFile))
                        val compressedBase64_2 = uriToBase64(this, Uri.fromFile(mPhotoFile))
                        str_image_bit2 =
                            compressBase64Image(
                                compressedBase64_2,
                                Bitmap.CompressFormat.JPEG,
                                40
                            ).toString()
                        img2.visibility = View.GONE
                        icPhoto2.visibility = View.VISIBLE
                        icPhoto2.setImageURI(Uri.fromFile(mPhotoFile))
                        mImag2Path = mPhotoFile!!.absolutePath
                    }


                } else {
                    imageDialogbinding!!.selectedImage.setImageURI(Uri.fromFile(mPhotoFile))
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val filePat: String = mPhotoFile!!.absolutePath
            if (mType == "Return") {

            } else {
                imageDialogbinding!!.layoutImage.visibility = View.GONE
                imageDialogbinding!!.btnAddImage.visibility = View.VISIBLE
                imageDialogbinding!!.selectedImage.visibility = View.VISIBLE
            }

        } else if (requestCode == REQUEST_GALLERY_PHOTO && resultCode == RESULT_OK) {
            val selectedImage = data!!.data
//            val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            imageDialogbinding = DialogCustImageBinding.inflate(inflater)
            try {
                mPhotoFile = mCompressor!!.compressToFile(
                    File(
                        Utils.getRealPathFromUri(
                            this, selectedImage!!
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
                this, BuildConfig.APPLICATION_ID + ".provider", photoFile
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
            Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        pickPhoto.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivityForResult(pickPhoto, REQUEST_GALLERY_PHOTO)
    }

    private fun uploadImagesData(str_print: String) {
        var mExpense: DeliveryPostData = DeliveryPostData()
        mExpense.orderNo = deliveryNo
        mExpense.orderDate = Utils.getCurrentTime()
        mExpense.image1 = mPhotoFile!!.absolutePath
        mExpense.image2 = strDigitSign!!.absolutePath

        db!!.insertDeliveryPost(mExpense)

        var data: JSONObject? = null
        try {
            jsonArray = createPrintInvoiceData(deliveryNo)
            data = JSONObject()
            data.put("data", jsonArray as JSONArray?)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.TT_DELIVERY_REQUEST
        transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = ""
        transaction.tr_customer_name = ""
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = ""
        transaction.tr_order_id = deliveryNo
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_printData = data.toString()
        transaction.tr_is_posted = "No"
        db!!.insertTransaction(transaction)
        dismisDialog()

        //showOrderPreview("Delivery", "", "")
        addVariance(str_print)


    }

    private fun uploadImages() {

        var parts: MultipartBody.Part? = null
        var signparts: MultipartBody.Part? = null
        // add dynamic amount
//        Log.e("deliveryId",deliveryNo)
//        Log.e("partdata",mPhotoFile!!.path)
//        Log.e("partdata",strDigitSign!!.path)


        //  insertDeliveryPost

        if (mPhotoFile!!.exists()) {
            parts = Utils.prepareFilePart("clicked_photo", mPhotoFile)
        }
        if (strDigitSign!!.exists()) {
            signparts = Utils.prepareFilePart("sign", strDigitSign)
        }
        showOnlyProgressDialog()
        ApiClient.getClient(this).postDeliveryImages(
            RequestBody.create(MediaType.parse("text/plain"), deliveryNo),
            RequestBody.create(MediaType.parse("text/plain"), Utils.getCurrentTime()),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Latitude),
            RequestBody.create(MediaType.parse("text/plain"), AppConstants.Longitude),
            parts,
            signparts
        ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>,
            ) {
                Log.e("response", response.body().toString())

                dismissDialog()

                var mesg = response.body()!!.get("Message").asString

                showOrderPreview("Delivery", "", "")

            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                dismissDialog()

                Utils.displayAlert(me, error.toString())
            }
        })
    }

    private fun showSuccessDialog(mesg: String, isPrint: String) {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Delivered")
        builder.setMessage(mesg)
        builder.setPositiveButton(
            "Okay"
        ) { dialog, _ ->
            dialog.cancel()

            var data: JSONObject? = null
            try {
                jsonArray = createPrintInvoiceData(deliveryNo)
                data = JSONObject()
                data.put("data", jsonArray as JSONArray?)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }

            if (isPrint == "1") {
                if (printer_configue == "movit") {
                    val printObject = PrintLog(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                } else if (printer_configue == "ssevdv") {
                    val printObject = PrinterHelper(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                } else {
                    val printObject = TanzaniaPrintLog(
                        this@OrderConfirmActivity, this@OrderConfirmActivity
                    )
                    printObject.execute("", jsonArray)
                }

                //   finish()
            } else {
                finish()
            }

        }
//        builder.setNegativeButton(
//            "No"
//        ) { dialog, _ ->
//            dialog.cancel()
//        }
        builder.show()
    }

    fun createPrintStockData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.STOCK_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", orderDate)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    data.put(mUOM.uomQty + "" + mUOM.uomType) // UOM
                    // data.put(mUOM.uomQty) //  QTY
                    /* data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.uomPrice.toDouble()
                         )
                     ) // Unit Price
                     data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.totalAmt.toDouble()
                         )
                     ) // Total*/
                    var price = Utils.getCurrencyFormate2(
                        this, mUOM.uomPrice.toDouble()
                    ).split('.')
                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this, mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total
                    jData.put(data)
                }
            }

            /*   mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
               mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
               mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
               var totalAmtSend = totalAmt.toInt()
               mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmtSend.toDouble()))*//* var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
             mainArr.put("totalGross", "" + (baseAmount[0]))

             var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
             mainArr.put("totalDiscount", "" + (discountAmt[0]))

             var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
             mainArr.put("totalVat", "" + (vatAmt[0]))

             var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
             mainArr.put("totalAmount", "" + totalAmtSend[0])*//*  var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')*//*  var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
              var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
              mainArr.put("totalGross", "" + (totalAmtSend[0]))

              var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
              mainArr.put("totalDiscount", "" + (discountAmt[0]))

              var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
              mainArr.put("totalVat", "" + (vatAmt[0]))


              mainArr.put("totalAmount", "" + baseAmount[0])*/
            var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
            var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
            mainArr.put("totalGross", "" + (totalAmtSend[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))

            var incVatAmoiunt = Utils.getCurrencyFormate2(this, invoice_total).split('.')
            mainArr.put("totalAmountIncVat", "" + incVatAmoiunt[0])


            mainArr.put("totalAmount", "" + baseAmount[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintOrderData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.ORDER_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", delveryDates)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put(
                "CUSTOMER", mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemCode + "," + mUOM.itemName) // DESC
                    /* data.put(mUOM.uomType) // UOM
                     data.put(mUOM.uomQty) //  QTY*/
                    data.put(mUOM.uomQty + "" + mUOM.uomType)/* data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.uomPrice.toDouble()
                         )
                     ) // Unit Price
                     data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.totalAmt.toDouble()
                         )
                     ) // Total*/
                    var price = Utils.getCurrencyFormate2(
                        this, mUOM.uomPrice.toDouble()
                    ).split('.')
                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this, mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total
                    jData.put(data)
                }
            }

            /*   mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
               mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
               mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
               var totalAmtSend = totalAmt.toInt()
               mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmtSend.toDouble()))
    *//*  var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
              mainArr.put("totalGross", "" + (baseAmount[0]))

              var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
              mainArr.put("totalDiscount", "" + (discountAmt[0]))

              var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
              mainArr.put("totalVat", "" + (vatAmt[0]))

              var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
              mainArr.put("totalAmount", "" + totalAmtSend[0])*//*  var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
              var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
              mainArr.put("totalGross", "" + (totalAmtSend[0]))

              var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
              mainArr.put("totalDiscount", "" + (discountAmt[0]))

              var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
              mainArr.put("totalVat", "" + (vatAmt[0]))


              mainArr.put("totalAmount", "" + baseAmount[0])*/
            var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
            var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
            mainArr.put("totalGross", "" + (totalAmtSend[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))

            var incVatAmoiunt = Utils.getCurrencyFormate2(this, invoice_total).split('.')
            mainArr.put("totalAmountIncVat", "" + incVatAmoiunt[0])


            mainArr.put("totalAmount", "" + baseAmount[0])
            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintReturnData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.RETURN_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", delveryDates)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put(
                "CUSTOMER", mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    /*  data.put(mUOM.uomType) // UOM
                      data.put(mUOM.uomQty) //  QTY*/
                    data.put(mUOM.uomQty + "" + mUOM.uomType)/* data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.uomPrice.toDouble()
                         )
                     ) // Unit Price
                     data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.totalAmt.toDouble()
                         )
                     ) // Total*/
                    var price = Utils.getCurrencyFormate2(
                        this, mUOM.uomPrice.toDouble()
                    ).split('.')
                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this, mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total
                    jData.put(data)
                }
            }

            /*mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
            mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
            mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
            var totalAmtSend = totalAmt.toInt()
            mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmtSend.toDouble()))*//*  var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
              mainArr.put("totalGross", "" + (baseAmount[0]))

              var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
              mainArr.put("totalDiscount", "" + (discountAmt[0]))

              var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
              mainArr.put("totalVat", "" + (vatAmt[0]))

              var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
              mainArr.put("totalAmount", "" + totalAmtSend[0])*//*  var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
              var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
              mainArr.put("totalGross", "" + (totalAmtSend[0]))

              var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
              mainArr.put("totalDiscount", "" + (discountAmt[0]))

              var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
              mainArr.put("totalVat", "" + (vatAmt[0]))


              mainArr.put("totalAmount", "" + baseAmount[0])*/
            var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
            var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
            mainArr.put("totalGross", "" + (totalAmtSend[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))


            mainArr.put("totalAmount", "" + baseAmount[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintInvoiceData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()

            var invN0 = db!!.getDeliveryInvoiceNo(deliveryNo)
            var invDate = db!!.getDeliveryInvoiceDate(deliveryNo)
            var custName = db!!.getDeliveryCustomernName(deliveryNo)
            var address = db!!.getDeliveryCustomernAddress(deliveryNo)
            var contact = db!!.getDeliveryCustomernContact(deliveryNo)
            var country = db!!.getDeliveryCustomernCountry(deliveryNo)
            var fdn = db!!.getDeliveryINvoiceFDN(deliveryNo)
            var qrCode = db!!.getDeliveryINvoiceQR(deliveryNo)
            var routeName = db!!.getDeliveryCustomernRoute(deliveryNo)

            var mAddress = "$address, $country"

            /*    jDict.put(MyApplication.REQUEST, MyApplication.INVOICE_REQUEST)*/
            jDict.put(MyApplication.REQUEST, MyApplication.DELIVERY_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", routeName)
            // mainArr.put("OrderDate", invDate)
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", "")
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invN0) //Load Summary No
            mainArr.put("FDN Number", fdn) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put(
                "QR", qrCode
            ) //Load Summary No
            mainArr.put(
                "CUSTOMER", custName
            )
            mainArr.put("ADDRESS", "" + mAddress)
            mainArr.put("PHONE", "" + contact)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    /*  data.put(mUOM.uomType) // UOM
                      data.put(mUOM.uomQty) //  QTY*/
                    data.put(mUOM.uomQty + "" + mUOM.uomType)/* data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.uomPrice.toDouble()
                         )
                     ) // Unit Price
                     data.put(
                         "" + Utils.getCurrencyFormate2(
                             this,
                             mUOM.totalAmt.toDouble()
                         )
                     ) // Total*/
                    var price = Utils.getCurrencyFormate2(
                        this, mUOM.uomPrice.toDouble()
                    ).split('.')
                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this, mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total
                    jData.put(data)
                }
            }

            /*  mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
              mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
              mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
              var totalAmtSend = totalAmt.toInt()
              mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmtSend.toDouble()))*//* var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
             mainArr.put("totalGross", "" + (baseAmount[0]))

             var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
             mainArr.put("totalDiscount", "" + (discountAmt[0]))

             var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
             mainArr.put("totalVat", "" + (vatAmt[0]))

             var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
             mainArr.put("totalAmount", "" + totalAmtSend[0])*//* var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
             var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
             mainArr.put("totalGross", "" + (totalAmtSend[0]))

             var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
             mainArr.put("totalDiscount", "" + (discountAmt[0]))

             var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
             mainArr.put("totalVat", "" + (vatAmt[0]))


             mainArr.put("totalAmount", "" + baseAmount[0])*/
            var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
            var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
            mainArr.put("totalGross", "" + (totalAmtSend[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))


            mainArr.put("totalAmount", "" + baseAmount[0])

            var total_inc = totalAmt + itemDiscountAmt

            var incVatAmoiunt = Utils.getCurrencyFormate2(this, total_inc).split('.')
            mainArr.put("totalAmountIncVat", "" + incVatAmoiunt[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }

    fun createPrintExchangeData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()

            var invN0 = db!!.getDeliveryInvoiceNo(deliveryNo)
            var invDate = db!!.getDeliveryInvoiceDate(deliveryNo)
            var custName = db!!.getDeliveryCustomernName(deliveryNo)
            var address = db!!.getDeliveryCustomernAddress(deliveryNo)
            var contact = db!!.getDeliveryCustomernContact(deliveryNo)
            var country = db!!.getDeliveryCustomernCountry(deliveryNo)
            var fdn = db!!.getDeliveryINvoiceFDN(deliveryNo)
            var qrCode = db!!.getDeliveryINvoiceQR(deliveryNo)
            var routeName = db!!.getDeliveryCustomernRoute(deliveryNo)

            var mAddress = "$address, $country"

            jDict.put(MyApplication.REQUEST, MyApplication.EXCHANGE_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            //mainArr.put("OrderDate", invDate)
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", "")
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invN0) //Load Summary No
            mainArr.put("FDN No", fdn) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put(
                "QR", qrCode
            ) //Load Summary No
            mainArr.put(
                "CUSTOMER", mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    /*data.put(mUOM.uomType) // UOM
                    data.put(mUOM.uomQty) //  QTY*/
                    data.put(mUOM.uomQty + "" + mUOM.uomType)/*data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.uomPrice.toDouble()
                        )
                    ) // Unit Price
                    data.put(
                        "" + Utils.getCurrencyFormate2(
                            this,
                            mUOM.totalAmt.toDouble()
                        )
                    ) // Total*/
                    var price = Utils.getCurrencyFormate2(
                        this, mUOM.uomPrice.toDouble()
                    ).split('.')
                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this, mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total
                    jData.put(data)
                }
            }

            /*  mainArr.put("totalGross", "" + Utils.getCurrencyFormate2(this, basisAmount))
              mainArr.put("totalDiscount", "" + Utils.getCurrencyFormate2(this, itemDiscountAmt))
              mainArr.put("totalVat", "" + Utils.getCurrencyFormate2(this, vatAmt))
              var totalAmtSend = totalAmt.toInt()
              mainArr.put("totalAmount", Utils.getCurrencyFormate2(this, totalAmtSend.toDouble()))*//*  var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
              mainArr.put("totalGross", "" + (baseAmount[0]))

              var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
              mainArr.put("totalDiscount", "" + (discountAmt[0]))

              var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
              mainArr.put("totalVat", "" + (vatAmt[0]))

              var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
              mainArr.put("totalAmount", "" + totalAmtSend[0])*//* var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')
             var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
             mainArr.put("totalGross", "" + (totalAmtSend[0]))

             var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
             mainArr.put("totalDiscount", "" + (discountAmt[0]))

             var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
             mainArr.put("totalVat", "" + (vatAmt[0]))


             mainArr.put("totalAmount", "" + baseAmount[0])*/
            var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
            var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
            mainArr.put("totalGross", "" + (totalAmtSend[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))


            mainArr.put("totalAmount", "" + baseAmount[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }


    var invoice_send: String = ""
    fun createPrintSalesData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()

            jDict.put(MyApplication.REQUEST, MyApplication.INVOICE_REQUEST)
            val mainArr = JSONObject()

            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            // mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(orderdate))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("DeliveryDate", delveryDates)
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON", mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put("FDNCheck", mPreferenceManager!!.getString(Constants.FDN_INTEGRATE))
            mainArr.put(
                "CUSTOMER", mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)/*mainArr.put(
                "QR",
                mQRCode
            ) //Load Summary No*/
            mainArr.put(
                "FDN Number", mURAInvNo
            )
            mainArr.put(
                "Verification", mVEFCode
            )
            mainArr.put(
                "QR", mQRCode

            )
            mainArr.put(
                "CUSTOMER", mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Description")
            HEADERS.put("Unit")
            HEADERS.put("Qty")
            HEADERS.put("Unit Price")
            HEADERS.put("Total")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            //SALES INVOICE
            val jData = JSONArray()
            for (i in orderViewItemsList!!) {

                for (mUOM in i.itemSelectUOM) {

                    //Add Base UOM
                    val data = JSONArray()
                    data.put("" + (jData.length() + 1))
                    data.put(mUOM.itemName) // DESC
                    /* data.put(mUOM.uomType) // UOM
                     data.put(mUOM.uomQty) //  QTY*/
                    data.put(mUOM.uomQty + "" + mUOM.uomType)

                    var price = Utils.getCurrencyFormate2(
                        this, mUOM.uomPrice.toDouble()
                    ).split('.')

                    data.put(
                        "" + price[0]
                    ) // Unit Price

                    var total = Utils.getCurrencyFormate2(
                        this, mUOM.totalAmt.toDouble()
                    ).split('.')

                    data.put(
                        "" + total[0]
                    ) // Total // Total

                    jData.put(data)
                }
            }

            Log.e(
                "total cal-",
                "basisAmount" + basisAmount + "\nnetAmt" + netAmt + "\nvatAmt" + vatAmt + "\nitemDiscountAmt" + itemDiscountAmt + "\ngross" + totalAmt + "\ntotal" + grossAmt
            )

            /*var baseAmount = Utils.getCurrencyFormate2(this, basisAmount).split('.')*/
            var baseAmount = Utils.getCurrencyFormate2(this, grossAmt).split('.')
            var totalAmtSend = Utils.getCurrencyFormate2(this, totalAmt).split('.')
            mainArr.put("totalGross", "" + (totalAmtSend[0]))

            var discountAmt = Utils.getCurrencyFormate2(this, itemDiscountAmt).split('.')
            mainArr.put("totalDiscount", "" + (discountAmt[0]))

            var vatAmt = Utils.getCurrencyFormate2(this, vatAmt).split('.')
            mainArr.put("totalVat", "" + (vatAmt[0]))


            mainArr.put("totalAmount", "" + baseAmount[0])
            //  mainArr.put("totalGross", "" + (baseAmount[0]))
            var incVatAmoiunt = Utils.getCurrencyFormate2(this, invoice_total).split('.')
            mainArr.put("totalAmountIncVat", "" + incVatAmoiunt[0])
            invoice_send = invoice_total.toString()

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }


    open fun getIMEIDeviceId(context: Context): String? {
        val deviceId: String
        deviceId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        } else {
            val mTelephony = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                    return ""
                }
            }
            assert(mTelephony != null)
            if (mTelephony!!.deviceId != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    mTelephony!!.imei
                } else {
                    mTelephony!!.deviceId
                }
            } else {
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            }
        }
        Log.d("deviceId", deviceId)
        return deviceId
    }

    fun createPrintPaymentData(invNum: String?): JSONArray? {
        val jArr = JSONArray()
        try {

            val jInter = JSONArray()
            val jDict = JSONObject()
            jDict.put(MyApplication.REQUEST, MyApplication.CREDIT_REQUEST)
            val mainArr = JSONObject()
            mainArr.put("ROUTE", mPreferenceManager!!.getString(Constants.ROUTENAME))
            mainArr.put("OrderDate", Utils.parseDateToddMMyyyy(Utils.getCurrentDate()))
            mainArr.put("TIME", Utils.formatTime(Date(), "HH:mm"))
            mainArr.put("SALESMAN", mPreferenceManager!!.getUserInfo()!!.data.salesman_name)
            mainArr.put("SALESMANNo", mPreferenceManager!!.getUserInfo()!!.data.salesman_code)
            mainArr.put(
                "SALESMAN_CON",
                mPreferenceManager!!.getUserInfo()!!.data.contact_number.toString()
            )
            mainArr.put("DOCUMENT NO", invNum) //Load Summary No
            mainArr.put("COMPANY", mPreferenceManager!!.getString(Constants.DISTIBUTOR_NAME))
            mainArr.put("C_ADDRESS", mPreferenceManager!!.getString(Constants.DISTIBUTOR_ADDRESS))
            mainArr.put("C_TIN", mPreferenceManager!!.getString(Constants.DISTIBUTOR_TIN))
            mainArr.put("C_EMAIL", mPreferenceManager!!.getString(Constants.DISTIBUTOR_EMAIL))
            mainArr.put(
                "CUSTOMER",
                mCustomer!!.customerName
            )
            mainArr.put("ADDRESS", "" + mCustomer!!.address)
            mainArr.put("PHONE", "" + mCustomer!!.phone)


            val HEADERS = JSONArray()
            HEADERS.put("Invoice#")
            HEADERS.put("Invoice Date")
            //HEADERS.put("Due Amount")
            HEADERS.put("Amount Paid")

            mainArr.put("HEADERS", HEADERS)

            //SALES INVOICE
            val jData = JSONArray()
            val data = JSONArray()
            data.put(invNum) // DESC
            //  data.put(Utils.getTCDueDate(mCustomer!!.credit_days)) // UOM
            data.put(Utils.parseDateToddMMyyyy(Utils.getCurrentDate())) //  QTY

            var paidAmountt = Utils.getCurrencyFormate2(this, totalAmt.toDouble()).split('.')
            /*data.put(
                "" + paidAmountt[0]
            )*/


            data.put(
                "" + paidAmountt[0]
            ) // Total
            jData.put(data)

            mainArr.put("totalPaidAmt", "" + paidAmountt[0])

            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jArr
    }
}