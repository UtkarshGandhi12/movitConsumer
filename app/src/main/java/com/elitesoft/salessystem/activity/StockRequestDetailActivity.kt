package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Bitmap
import android.os.AsyncTask
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityStockRequestDetailBinding
import com.elitesoft.salessystem.databinding.RowItemStockRequestBinding
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonIOException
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

class StockRequestDetailActivity : BaseActivity() {

    lateinit var binding: ActivityStockRequestDetailBinding
    var mLoadNo: String = ""
    var mStatus: String = ""
    var allItem: ArrayList<Item> = ArrayList()
    private var mAdapter: CommonAdapter<Item>? = null
    var bmpSign: Bitmap? = null
    var strDigitSign = ""
    var mLoadPending:String=""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockRequestDetailBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Product Request")

        mLoadNo = intent.getStringExtra("loadNo").toString()
        mStatus = intent.getStringExtra("status").toString()
        mLoadPending = intent.getStringExtra("loadNoPending").toString()

        System.out.println("load->"+mLoadNo)

        allItem = db!!.getAllLoadItem(mLoadNo)

        if(allItem.isEmpty()){
            allItem=db!!.getAllLoadItemPending(mLoadPending)
        }

        setUpRecycler()

        if (mStatus.lowercase() == "approved") {
            binding.btnSubmit.visibility = View.VISIBLE
        } else {
            binding.btnSubmit.visibility = View.GONE
        }

        binding.btnSubmit.setOnClickListener {

            showCustomerSignCapture()

        }

    }

    fun closeView() {

        val transaction = Transaction()
        transaction.tr_type = Constants.TRANSACTION_TYPES.LoadConfirmation_TR
        transaction.tr_date_time =
            Utils.getCurrentDate() + " " + Utils.getCurrentTime()
        transaction.tr_customer_num = ""
        transaction.tr_customer_name = ""
        transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
        transaction.tr_invoice_id = mLoadPending
        transaction.tr_order_id = ""
        transaction.tr_collection_id = ""
        transaction.tr_pyament_id = ""
        transaction.tr_is_posted = "No"
        transaction.tr_printData = ""

        db!!.insertTransaction(transaction)

        try {
            saveImage(bmpSign!!)
        } catch (e: Exception) {
            val jObj = getLCForPost()
            Utils.logData(
                this@StockRequestDetailActivity,
                "Stock Request Detail Request:" + jObj!!.toString()
            )
            callLoadConfirmAPI(jObj!!)
        }

        //  activity!!.addItemInVab()


    }

    fun addItemInVab() {
        Utils.logData(this, "Transfer van data" + allItem.toString())
        db!!.insertVanStockItem(allItem)
        Log.e("signstring", strDigitSign)
        db!!.updateLoadRequestStatus(mLoadNo, strDigitSign)

        dismissDialog()
        finish()

    }

    class getAsyncTask internal constructor(context: StockRequestDetailActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<StockRequestDetailActivity> =
            WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()

            activity!!.closeView()
        }

        override fun doInBackground(vararg params: String?): String? {

            val activity = activityReference.get()

            try {
                activity!!.saveImage(activity!!.bmpSign!!)
            } catch (e: Exception) {

            }

            //  activity!!.addItemInVab()
            val jObj = activity!!.getLCForPost()
            activity!!.callLoadConfirmAPI(jObj!!)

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

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Item>(allItem!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowItemStockRequestBinding) {
                    val mData = allItem!![position]

                    (holder.binding as RowItemStockRequestBinding).tvName.text = mData.itemName
                    (holder.binding as RowItemStockRequestBinding).tvUOM.text = mData.itemUOMName
                    (holder.binding as RowItemStockRequestBinding).tvQty.text = mData.itemQty

                    var mGRos = mData.itemQty!!.toDouble() * mData.itemPrice!!.toDouble()
                    if (mData.approveQty == "") {
                        (holder.binding as RowItemStockRequestBinding).tvPrice.text = "0"
                    } else {
                        (holder.binding as RowItemStockRequestBinding).tvPrice.text =
                            mData.approveQty
                    }
                    (holder.binding as RowItemStockRequestBinding).tvTotal.text =
                        Utils.getCurrencyFormate(
                            this@StockRequestDetailActivity!!, mGRos.toInt().toFloat()
                        )
                    (holder.binding as RowItemStockRequestBinding).item = mData
                    holder.binding.executePendingBindings()

                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_item_stock_request
            }
        }

        binding.rvList.adapter = mAdapter
    }

    fun showCustomerSignCapture() {

        val dialog = Dialog(this@StockRequestDetailActivity)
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

                /*   val task = getAsyncTask(this@StockRequestDetailActivity)
                   task.execute("")*/
                showOnlyProgressDialog()
                closeView()

            } else {
                val alertDialogBuilder = AlertDialog.Builder(this@StockRequestDetailActivity)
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

    /**
     * save the signature to an sd card directory
     *
     * @param signature bitmap
     */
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

//            File(
//            storageDir!!.path + File.separator +
//                    mFilePath
//        )

//        // the directory where the signature will be saved
//        val myDir = File("$root/saved_signature")

//        // make the directory if it does not exist yet
//        if (!myDir.exists()) {
//            myDir.mkdirs()
//        }

//        // set the file name of your choice
//        val fname = "sa_signature.png"
//
//        // in our case, we delete the previous file, you can remove this
//        val file = File(myDir, fname)
//        if (file.exists()) {
//            file.delete()
//        }

        //Store Path
        strDigitSign = file.absolutePath
        try {

            // save the signature
            val out = FileOutputStream(file)
            signature.compress(Bitmap.CompressFormat.PNG, 90, out)
            out.flush()
            out.close()

            val jObj = getLCForPost()
            Utils.logData(
                this@StockRequestDetailActivity,
                "Stock Request Detail Request:" + jObj!!.toString()
            )
            callLoadConfirmAPI(jObj!!)
        } catch (e: Exception) {
            e.printStackTrace()

            val jObj = getLCForPost()
            Utils.logData(
                this@StockRequestDetailActivity,
                "Stock Request Detail Requeste:" + jObj!!.toString()
            )
            callLoadConfirmAPI(jObj!!)
        }
    }

    private fun getLCForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostLCRequestDetailSync(mLoadNo)

        val jObj = JsonObject()

        try {
            jObj.addProperty("load_number", mOrder.orderNo)
            jObj.addProperty("load_id", mOrder.lob_id)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("region_id", mPreferenceManager!!.getString(Constants.REGIONID))
            jObj.addProperty("subregion_id", mPreferenceManager!!.getString(Constants.SUB_REGIONID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty(
                "distributor_id",
                mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )
            jObj.addProperty("status", "confirm")
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("sign", strDigitSign)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun callLoadConfirmAPI(jObj: JsonObject) {
        Log.e("Load Confirm Body", jObj.toString())

        val load_number: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("load_number").asString)
        val loadId: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("load_id").asString)
        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val region_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("region_id").asString)
        val subregion_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("subregion_id").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val warehouse_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse_id").asString)
        val distributor_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributor_id").asString)
        val status: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("status").asString)

        var parts: MultipartBody.Part? = null
        // add dynamic amount
        Log.e("sign_path", jObj.get("sign").asString)
        if (jObj.get("sign").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("sign").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("sign", file)
            }
        }
        // add dynamic amount

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postLoadConfirm(
                load_number,
                loadId,
                route_id,
                region_id,
                subregion_id,
                salesman_id,
                warehouse_id,
                distributor_id,
                status,
                parts
            )

        labelResponse.enqueue(object : Callback<JsonObject?> {
            override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                Log.e("Load Confirm Response", response.toString())
                if (response.isSuccessful) {

                    if (response.body() != null) {
                        if (response.body()!!["API_Status"].asInt == 1) {
                            Log.e("Load Confirm Response", response.body()!!.toString())
                            var mResult = response.body()!!.get("Result").asJsonArray
                            if (mResult.size() > 0) {
                                var mJobj = mResult!!.get(0).asJsonObject
                                var mTripId = mJobj.get("trip_id").asString
                                var mTripCode = mJobj.get("trip_code").asString

                                mPreferenceManager!!.setString(Constants.TRIPID, mTripId)
                                mPreferenceManager!!.setString(Constants.TRIPCODE, mTripCode)
                            }

                            db!!.updateLoadStatusTransaction(
                                jObj["load_number"].asString, "1", ""
                            )
                            db!!.updateLoadStatusPost(
                                jObj["load_number"].asString, "1"
                            )
                            Utils.logData(
                                this@StockRequestDetailActivity,
                                "Stock Request Detail Response:" + response.body().toString()
                            )

                            //addItemInVab()

                            db!!.insertVanStockItem(allItem)
                            Log.e("signstring", strDigitSign)
                           /* Utils.logData(
                                this@StockRequestDetailActivity,
                                "Transfer van data" + allItem.toString()
                            )*/
                            db!!.updateLoadRequestStatus(mLoadNo, strDigitSign)
                            mPreferenceManager!!.setString(
                                Constants.UNLOAD_LOGOUT_FLAG,
                                "0"
                            )
                            mPreferenceManager!!.setString(Constants.IS_DAY_END, "0")
                            dismissDialog()
                            finish()
                        } else {
                            Utils.logData(
                                this@StockRequestDetailActivity,
                                "Stock Request Detail Fail:" + response.body().toString()
                            )
                            Utils.logSyncData(
                                this@StockRequestDetailActivity,
                                "Stock Failed: " + jObj.toString()
                            )
                            dismissDialog()
                            val alertDialogBuilder =
                                AlertDialog.Builder(this@StockRequestDetailActivity)
                            alertDialogBuilder.setTitle("Alert")
                               /* .setMessage("API FAILED, Please Contact your System Administrator")*/
                                .setMessage(response.body()!!["Message"].toString())
                                .setCancelable(false)
                                .setPositiveButton("OK") { dialog, which ->

                                    // Fail to Post
                                    db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                                    db!!.updateLoadStatusTransaction(
                                        jObj["load_number"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                    finish()
                                    dialog.dismiss()
                                }

                            // create alert dialog
                            val alertDialog = alertDialogBuilder.create()
                            // show it
                            alertDialog.show()

                        }
                    }
                } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                    if (response.errorBody() != null) {
                        Utils.logData(
                            this@StockRequestDetailActivity,
                            "Stock Request Detail Error:" + response.errorBody().toString()
                        )
                        Utils.logSyncData(
                            this@StockRequestDetailActivity,
                            "Stock Failed: " + jObj.toString()
                        )
                        dismissDialog()

                        val alertDialogBuilder =
                            AlertDialog.Builder(this@StockRequestDetailActivity)
                        alertDialogBuilder.setTitle("Alert")
                            .setMessage("API Error while validating,Please Contact your System Administrator")
                            .setCancelable(false)
                            .setPositiveButton("OK") { dialog, which ->

                                // Fail to Post
                                db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                                db!!.updateLoadStatusTransaction(
                                    jObj["load_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                                finish()
                                dialog.dismiss()
                            }

                        // create alert dialog
                        val alertDialog = alertDialogBuilder.create()
                        // show it
                        alertDialog.show()
                    } else {
                        // Fail to Post
                        Utils.logSyncData(
                            this@StockRequestDetailActivity,
                            "Stock Failed: " + jObj.toString()
                        )
                        Utils.logData(
                            this@StockRequestDetailActivity,
                            "Stock Request Detail API Failed"
                        )
                        dismissDialog()
                        val alertDialogBuilder =
                            AlertDialog.Builder(this@StockRequestDetailActivity)
                        alertDialogBuilder.setTitle("Alert")
                            .setMessage("API Error while validating,Please Contact your System Administrator")
                            .setCancelable(false)
                            .setPositiveButton("OK") { dialog, which ->

                                // Fail to Post
                                db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                                db!!.updateLoadStatusTransaction(
                                    jObj["load_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                                finish()
                                dialog.dismiss()
                            }

                        // create alert dialog
                        val alertDialog = alertDialogBuilder.create()
                        // show it
                        alertDialog.show()


                    }

                }

                /*   dismissDialog()
                   finish()*/
            }

            override fun onFailure(call: Call<JsonObject?>, error: Throwable) {
                Utils.logData(
                    this@StockRequestDetailActivity,
                    "Stock Request Detail API" + error.message
                )
                Utils.logSyncData(
                    this@StockRequestDetailActivity,
                    "Stock Failed: " + jObj.toString()
                )

                db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                db!!.updateLoadStatusTransaction(
                    jObj["load_number"].asString,
                    "2",
                    "API Fail"
                )
                Constants.isLCRequestSync = false
                sendBroadcast(intent)
                dismissDialog()
                finish()
            }
        })

    }


}