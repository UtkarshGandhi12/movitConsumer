package com.elitesoft.salessystem.sync

import android.app.IntentService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.Competitior
import com.elitesoft.salessystem.model.DeliveryPostData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.Survey
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.NetworkUtil
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.JsonArray
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File


class SyncData : IntentService(TAG) {
    private var mPreferenceManager: SharedPreferenceManager? = null
    var intent: Intent
    var db: DatabaseHandler? = null
    var uniqu_ID: String = ""
    var planogram_ID: String = ""
    var task_ID: String = ""

    companion object {
        var TAG = "SyncData"
        const val BROADCAST_ACTION = "com.sfa.UPDATE"
        private var instance: SyncData? = null

        @Synchronized
        fun getInstance(): SyncData? {
            if (instance == null) {
                instance = SyncData()
            }
            return instance
        }
    }

    init {
        instance = this
        intent = Intent(BROADCAST_ACTION)
    }

    override fun onCreate() {
        super.onCreate()


        Log.e("debugerror", "value")

        db = DatabaseHandler(this)
        mPreferenceManager = SharedPreferenceManager(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val CHANNEL_ID = "com.mobiato.sfasaas"
            val channel = NotificationChannel(
                CHANNEL_ID,
                "sfa", NotificationManager.IMPORTANCE_DEFAULT
            )
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(
                channel
            )
            val notification =
                NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle("")
                    .setContentText("App is running in background").build()
            startForeground(NetworkUtil.COUNT, notification)
            NetworkUtil.COUNT++
        }

    }

    override fun onHandleIntent(intent: Intent?) {
        Log.e(
            "Data1 : ",
            "IntentData" + mPreferenceManager!!.getString(Constants.IS_DATA_SYNCING)
        )
        if (mPreferenceManager!!.getString(Constants.IS_DATA_SYNCING) != null) {
            if (!(mPreferenceManager!!.getString(Constants.IS_DATA_SYNCING))!!.toBoolean()) {
                Log.d(TAG, "syncData: " + true)
                syncData()
            }
        }
    }

    private fun syncData() {

        //Post Load
        if (getSyncCount(Constants.LOAD_CONFIRM_REQUEST) > 0) {
            if (!Constants.isLCRequestSync) {
                Constants.isLCRequestSync = true
                val jObj = getLCForPost()
                //  callLoadConfirmAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.LOAD_REQUEST) > 0) {
            if (!Constants.isLoadRequestSync) {
                Constants.isLoadRequestSync = true
                val jObj = getLoadRequestForPost()
                callLoadRequestAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.RETURN_REQUEST) > 0) {
            if (!Constants.isReturnRequestSync) {
                Constants.isReturnRequestSync = true
                val jObj = getReturnForPost()
                callReturnAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.INVOICE_REQUEST) > 0) {
            if (!Constants.isInvoiceRequestSync) {
                Constants.isInvoiceRequestSync = true
                val jObj = getInvoiceForPost()
                Log.d("responseBodyss", "Body: ${jObj}")
                callInoiceAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.DIRECT_INVOICE_REQUEST) > 0) {
            if (!Constants.isDirectInvoiceRequestSync) {
                Constants.isDirectInvoiceRequestSync = true
                val jObj = getDirectInvoiceForPost()
                Log.d("DresponseBodyss", "Body: ${jObj}")
                callDirectInoiceAPI(jObj!!)
            }
        }


        if (getSyncCount(Constants.SAMPLE_REQUEST) > 0) {
            if (!Constants.isSampleRequestSync) {
                Constants.isSampleRequestSync = true
                val jObj = getSampleForPost()
                Log.d("responseBodyss", "Body: ${jObj}")
                callSampleAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.EXCHANGE_REQUEST) > 0) {
            if (!Constants.isExchangeRequestSync) {
                Constants.isExchangeRequestSync = true
                val jObj = getExchangeForPost()
                Log.d("responseBodyss", "Body: ${jObj}")
                callExchangeAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.ORDER_REQUEST) > 0) {
            if (!Constants.isOrderRequestSync) {
                Constants.isOrderRequestSync = true
                val jObj = getOrderForPost()
                callOrderAPI(jObj!!)
            }
        }



        if (getSyncCount(Constants.EXPENSE_REQUEST) > 0) {
            if (!Constants.isExpenseSync) {
                Constants.isExpenseSync = true
                val jObj = getExpenseForPost()
                callExpenseAPI(jObj!!)
            }
        }

        //riddhi

        if (getSyncCount(Constants.NEW_CUSTOMER_REQUEST) > 0) {
            if (!Constants.isNewCustomerSync) {
                Constants.isNewCustomerSync = true
                val jObj = getCustomerForPost()
                callAddCustomerWithImageAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.EDIT_CUSTOMER_REQUEST) > 0) {
            if (!Constants.isNewCustomerSync) {
                Constants.isNewCustomerSync = true
                val jObj = getEdsUpdateCustomerForPost()
                callEdsUpdateCustomerWithImageAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.EDS_CUSTOEMR_REQUEST) > 0) {
            if (!Constants.isEdsCustomerSync) {
                Constants.isEdsCustomerSync = true
                val jObj = getEdsCustomerForPost()
                callEdsAddCustomerWithImageAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.COMPETITOR_REQUEST) > 0) {
            if (!Constants.isCompetitorSync) {
                Constants.isCompetitorSync = true
                val jObj = getCompetitiorForPost()
                callCompetitiorAPI(jObj!!)
            }
        }
//Delivery riddhi
        if (getSyncCount(Constants.DELIVERY_REQUEST) > 0) {
            if (!Constants.isDeliverySync) {
                Constants.isDeliverySync = true
                val jObj = getDeliveryForPost()
                callDelieveryAPI(jObj!!)
            }
        }

        //Post Complaint Post
        if (getSyncCount(Constants.COMPLAIN_POST) > 0) {
            if (!Constants.isComplaintSync) {
                Constants.isComplaintSync = true
                val jObj = getComplainForPost()
                callComplaintAPI(jObj!!)
            }
        }


        if (getSyncCount(Constants.SHELFDISPLAY_REQUEST) > 0) {
            if (!Constants.isShelfDisplaySync) {
                Constants.isShelfDisplaySync = true
                val jObj = getDistributionForPost()
                callPostDistributionAPI(jObj!!)
            }
        }


        if (getSyncCount(Constants.SHELFDISPLAYEXPIRE_REQUEST) > 0) {
            if (!Constants.isShelfDisplayExpSync) {
                Constants.isShelfDisplayExpSync = true
                val jObj = getDistributionForExpPost()
                if (jObj!!.size() > 0) {
                    callPostDistributionExpAPI(jObj!!)
                }
            }
        }

        if (getSyncCount(Constants.SHELFDISPLAYDER_REQUEST) > 0) {
            if (!Constants.isShelfDisplayDerSync) {
                Constants.isShelfDisplayDerSync = true
                val jObj = getDistributionForDerPost()
                if (jObj!!.size() > 0) {
                    callPostDistributionDerAPI(jObj!!)
                }
            }
        }

        if (getSyncCount(Constants.PLANOGRAM_POST) > 0) {
            if (!Constants.isPlanogramSync) {
                Constants.isPlanogramSync = true
                val jObj = getPlanogramForPost()
                callPlanogramAPI(jObj!!)

                val jObjImage = getPlanogramForImagePost()
                callPlanogramImageAPI(jObjImage!!)


            }
        }
        if (getSyncCount(Constants.ASSIGN_TASK_POST) > 0) {
            if (!Constants.isAssignTaskSync) {
                Constants.isAssignTaskSync = true

                val jObj = getAssignTaskPost()
                callAssignTaskAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.CUSTOEMR_REQUEST) > 0) {
            if (!Constants.isCustomerSync) {
                Constants.isCustomerSync = true
                val jObj = getCustomerForPost()

                var type = jObj!!.get("modify_type").asString
                Log.e("modify_typea", type)
                if (jObj!!.get("modify_type").equals("add")) {
                    callCustomerAPI(jObj!!)
                } else if (type.equals("Pending")) {
                    jObj.addProperty("updated_id ", "1")
                    callUpdatePendingCustomerAPI(jObj!!)
                } else {
                    //callUpdateCustomerAPI(jObj!!)
                    //callCustomerWithImageAPI(jObj!!)
                    callEdsUpdateCustomerWithImageAPI(jObj!!)
                }
            }
        }

        if (getSyncCount(Constants.SURVEY_REQUEST) > 0) {
            if (!Constants.isSurveySync) {
                Constants.isSurveySync = true
                val jObj = getSurveyForPost()
                callSurveyAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.COLLECTION_REQUEST) > 0) {
            if (!Constants.isCollectionRequestSync) {
                Constants.isCollectionRequestSync = true
                val jObj = getCollectionForPost()
                Handler(Looper.getMainLooper()).postDelayed(
                    {
                        if (jObj!!["collection_from"].asString == "1") {
                            callCollectionAPI(jObj!!)
                        } else {
                            callCustomerCollectionAPI(jObj!!)
                        }
                    },
                    4000 // value in milliseconds
                )

            }
        }

        // Post Unload
        if (getSyncCount(Constants.UNLOAD_REQUEST) > 0) {
            if (!Constants.isUnloadRequestSync) {
                Constants.isUnloadRequestSync = true
                val jObj = getUnloadForPost()
                callUnloadAPI(jObj!!)
            }
        }

        // Post Cash Deposit
        if (getSyncCount(Constants.CASH_DEPOSIT_REQUEST) > 0) {
            if (!Constants.isCashDepositSync) {
                Constants.isCashDepositSync = true
                val jObj = getCashDepositForPost()
                callDepositAPI(jObj!!)
            }
        }

        //Post Visit Post
        if (getSyncCount(Constants.VISIT_POST) > 0) {
            if (!Constants.isVisitSync) {
                Constants.isVisitSync = true
                val jObj = getVisitForPost()
                callPostVisitAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.VISIT_POST_CLOSE) > 0) {
            if (!Constants.isVisitSync) {
                Constants.isVisitSync = true
                val jObj = getVisitForClosePost()
                callPostVisitAPI(jObj!!)
            }
        }

        if (getSyncCount(Constants.UPDATE_VISIT_POST) > 0) {
            if (!Constants.isVisitSync) {
                Constants.isVisitSync = true
                val jObj = getUpdatedVisitForPost()
                updateDailyRoutePlan(jObj!!)
            }
        }


    }

    private fun getSyncCount(function: String?): Int {
        var syncCount = 0
        try {
            when (function) {
                Constants.LOAD_REQUEST -> {
                    val count = db!!.getPostLoadRequestCount()
                    syncCount = count
                }

                Constants.INVOICE_REQUEST -> {
                    val count = db!!.getPostInvoiceCount()
                    syncCount = count
                }

                Constants.DIRECT_INVOICE_REQUEST -> {
                    val count = db!!.getPostDirectInvoiceCount()
                    syncCount = count
                }

                Constants.SAMPLE_REQUEST -> {
                    val count = db!!.getPostSampleCount()
                    syncCount = count
                }

                Constants.EXCHANGE_REQUEST -> {
                    val count = db!!.getPostExchangeCount()
                    syncCount = count
                }


                Constants.ORDER_REQUEST -> {
                    val count = db!!.getPostOrderCount()
                    syncCount = count
                }

                Constants.RETURN_REQUEST -> {
                    val count = db!!.getPostReturnCount()
                    syncCount = count
                }

                Constants.COLLECTION_REQUEST -> {
                    val count = db!!.getPostCollectionCount()
                    syncCount = count
                }

                Constants.UNLOAD_REQUEST -> {
                    val count = db!!.getPostUnloadCount()
                    syncCount = count
                }

                Constants.CASH_DEPOSIT_REQUEST -> {
                    val count = db!!.getPostCashDepositCount()
                    System.out.println("check--> " + count)
                    syncCount = count
                }

                Constants.LOAD_CONFIRM_REQUEST -> {
                    val count = db!!.getPostLoadLCCount()
                    syncCount = count
                }

                Constants.NEW_CUSTOMER_REQUEST -> {
                    val count = db!!.getPostNewCustomerCount()
                    syncCount = count
                }

                Constants.EDIT_CUSTOMER_REQUEST -> {
                    val count = db!!.getPostEditCustomerCount()
                    syncCount = count
                }

                Constants.EDS_CUSTOEMR_REQUEST -> {
                    val count = db!!.getPostEdsCustomerCount()
                    syncCount = count
                }


                Constants.EXPENSE_REQUEST -> {
                    val count = db!!.getPostExpenseCount()
                    syncCount = count
                }

                Constants.COMPETITOR_REQUEST -> {
                    val count = db!!.getPostCompetitiorCount()
                    syncCount = count
                }

                Constants.DELIVERY_REQUEST -> {
                    val count = db!!.getPostDeliveryCount()
                    syncCount = count
                }

                Constants.SHELFDISPLAY_REQUEST -> {
                    val count = db!!.getPostToolCount()
                    syncCount = count
                }

                Constants.SHELFDISPLAYEXPIRE_REQUEST -> {
                    val count = db!!.getPostToolExpCount()
                    syncCount = count
                }

                Constants.SHELFDISPLAYDER_REQUEST -> {
                    val count = db!!.getPostToolDerCount()
                    syncCount = count
                }

                Constants.PLANOGRAM_POST -> {
                    val count = db!!.getPostPlanogramCount()
                    syncCount = count
                }

                Constants.COMPLAIN_POST -> {
                    val count = db!!.getPostComplaintCount()
                    syncCount = count
                }

                Constants.ASSIGN_TASK_POST -> {
                    val count = db!!.getPostTaskCount()
                    syncCount = count
                }

                Constants.CUSTOEMR_REQUEST -> {
                    val count = db!!.getPostCustomerCount()
                    syncCount = count
                }

                Constants.SURVEY_REQUEST -> {
                    val count = db!!.getPostSurveyCount()
                    syncCount = count
                }

                Constants.VISIT_POST -> {
                    val count = db!!.getPostVisitCount()
                    Log.e("getPostVisitCount", count.toString())
                    syncCount = count
                }

                Constants.VISIT_POST_CLOSE -> {
                    val count = db!!.getPostCloseVisitCount()
                    Log.e("getPostCloseVisitCount", count.toString())
                    syncCount = count
                }

                Constants.UPDATE_VISIT_POST -> {
                    val count = db!!.getPostUpdateVisitCount()
                    Log.e("getPostUpdateVisitCount", count.toString())
                    syncCount = count
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return syncCount
    }

    private fun getVisitForClosePost(): JsonObject? {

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
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("predifined_reason_id", mComplain.reasonId)
            System.out.println("Close-->" + jObj.toString())

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getVisitForPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostVisit()

        val orderNo =
            mComplain.visitedOffId // Replace with the order number you want to fetch status for
        val status = db!!.getStatusForOrder(orderNo!!)


        try {

            jObj.addProperty("total_planned_customer", db!!.getPlanCustomerTotalCount())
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
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("predifined_reason_id", mComplain.reasonId)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getUpdatedVisitForPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostUpdateVisit()

        try {


            jObj.addProperty("plan_id", mComplain.planId)
            jObj.addProperty("check_out_time", mComplain.checkOutime)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    fun getLoadRequestForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostLoaRequestDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostLoadRequestItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("load_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("load_date", mOrder.orderDate)
            /*  jObj.addProperty("trip_id", "1")*/
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            jObj.addProperty("status", "pending")
            jObj.addProperty("total_load_value", mOrder.total)
            jObj.add("Details", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getLCForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostLCRequestDetail()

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
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("sign", mOrder.signature)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getInvoiceForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostInvoiceDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostInvoiceItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("invoice_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("discount_type", mOrder.discount_type)
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_name", mOrder.customerId.toString())
            jObj.addProperty("delivery_date", mOrder.orderDate.toString())
            jObj.addProperty("invoice_date", mOrder.orderDate.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            /*  jObj.addProperty("total_invoice_value", mOrder.net)*/

            jObj.addProperty("footer_total", mOrder.total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)

            /*  jObj.addProperty("total_gross", mOrder.gross)*/
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)
            jObj.addProperty("is_exchange", mOrder.isExchange)
            if (mOrder.isExchange == "0") {
                jObj.addProperty("ura_invoiceNo", mOrder.fdnNumber)
                jObj.addProperty("ura_antifakeCode", mOrder.fdnCode)
                jObj.addProperty("ura_qrCode", mOrder.fdnQR)
                jObj.addProperty("total_invoice_value", gross_total)
                jObj.addProperty("total_gross", gross_total_send.toString())

            } else {
                // jObj.addProperty("total_invoice_value", gross_total_send.toString())
                jObj.addProperty("total_invoice_value", gross_total.toString())
                jObj.addProperty("total_gross", gross_total)
            }
            jObj.add("items", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Direct Invoice
    private fun getDirectInvoiceForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostDirectInvoiceDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostInvoiceItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("invoice_number", mOrder.orderNo)
            jObj.addProperty("latitude", mOrder.latitude)
            jObj.addProperty("longitude", mOrder.longitude)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("discount_type", mOrder.discount_type)
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_name", mOrder.customerId.toString())
            jObj.addProperty("delivery_date", mOrder.orderDate.toString())
            jObj.addProperty("invoice_date", mOrder.orderDate.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            /*   jObj.addProperty("total_invoice_value", mOrder.net)*/
            jObj.addProperty("total_invoice_value", gross_total)
            jObj.addProperty("footer_total", mOrder.total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("total_gross", gross_total_send.toString())
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)

            jObj.addProperty("ura_invoiceNo", mOrder.fdnNumber)
            jObj.addProperty("ura_antifakeCode", mOrder.fdnCode)
            jObj.addProperty("ura_qrCode", mOrder.fdnQR)

            jObj.addProperty("payment_type", mOrder.paymentType)

            jObj.addProperty("collection_number", mOrder.collectionNo)
            jObj.addProperty("cheque_no", mOrder.chequeNo)
            jObj.addProperty("cheque_date", mOrder.chequeDate)
            jObj.addProperty("paid_amount", mOrder.paymentAmount)
            jObj.addProperty("collection_type", mOrder.collectionType)
            jObj.addProperty("collection_from", mOrder.collectionFrom)
            jObj.addProperty("mobile_money_number", mOrder.mobileNumber)
            jObj.addProperty("mobile_money_name", mOrder.mobileName)
            jObj.addProperty("account_no", "")
            jObj.addProperty("branch_name", "")

            jObj.add("items", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    //Sample
    private fun getSampleForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostSampleDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostSampleItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("invoice_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty("company_id", "1")
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            jObj.addProperty("trip_id", mOrder.trip_id)

            jObj.add("items", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    //Exchange
    private fun getExchangeForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostExchangeDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostInvoiceExchangeItem(mOrder.invoiceNo!!)

        try {
            jObj.addProperty("exchange_number", mOrder.orderNo)
            jObj.addProperty("exchange_date", mOrder.orderDate)
            jObj.addProperty("exchange_amount", mOrder.total)
            jObj.addProperty("invoice_code", mOrder.invoiceNo)
            jObj.addProperty("return_code", mOrder.returnNo)
            jObj.addProperty("amount", mOrder.gross)
            //  jObj.addProperty("amount", gross_total_send)
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)

            jObj.add("Invoice", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getOrderForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostOrderDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostOrderItem(mOrder.orderNo!!)

        try {
            jObj.addProperty("order_number", mOrder.orderNo)
            jObj.addProperty("latitude", mOrder.latitude)
            jObj.addProperty("longitude", mOrder.longitude)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("order_date", mOrder.orderDate)
            jObj.addProperty("route_delivery_date", mOrder.deliveryDate)
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency_id", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            //jObj.addProperty("total_invioce_value", mOrder.total)
            jObj.addProperty("footer_total", gross_total.toString())
            jObj.addProperty("total_invioce_value", mOrder.total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("total_gross", gross_total_send.toString())
            // jObj.addProperty("total_gross", mOrder.basicAmount)
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("is_deliver", "0")
            jObj.add("Item", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getUnloadForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostUnloadDetail()

        val jObj = JsonObject()

        val jsonItemArray = db!!.getPostUnloadItem(mOrder.orderNo!!, "2")
        val jsonVarArray = db!!.getPostUnloadItem(mOrder.orderNo!!, "1")
        val jsonBadArray = db!!.getPostUnloadItem(mOrder.orderNo!!, "3")
        val jsonDamageArray = db!!.getPostDamageUnloadItem(mOrder.orderNo!!, "4")

        try {
            jObj.addProperty("unload_code", mOrder.orderNo)

            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.add("items", jsonItemArray)
            jObj.add("stock_variance", jsonVarArray)
            jObj.add("return_stock", jsonBadArray)
            jObj.add("stock_damages", jsonDamageArray)
            jObj.addProperty("unload_sing", mOrder.signature)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }

    private fun getCashDepositForPost(): JsonObject? {

        var jObj = JsonObject()

        try {
            jObj = db!!.getPostCashDeposit()
            // jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("region_id", mPreferenceManager!!.getString(Constants.REGIONID))
            jObj.addProperty(
                "sub_region_id",
                mPreferenceManager!!.getString(Constants.SUB_REGIONID)
            )
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            try {
                jObj.addProperty(
                    "vehicle_id",
                    mPreferenceManager!!.getUserInfo()!!.data.vehicle_number.toString()
                )
            } catch (e: Exception) {
                jObj.addProperty(
                    "vehicle_id",
                    "0"
                )
            }
            jObj.addProperty(
                "currency_id",
                mPreferenceManager!!.getUserInfo()!!.data.currency_id.toString()
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }


        return jObj
    }


    private fun getExpenseForPost(): JsonObject? {

        val mOrder: Expense = db!!.getPostExpenseDetail()
        val jObj = JsonObject()

        try {
            jObj.addProperty("expense_no", mOrder.expenseNo)
            jObj.addProperty("salesman_name", mPreferenceManager!!.getUserId())
            jObj.addProperty("expense_type", mOrder.expenseTypeId)
            jObj.addProperty("trip_id", mOrder.tripId)
            jObj.addProperty("expense_date", mOrder.date)
            jObj.addProperty("expense_amount", mOrder.amount)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))


            jObj.addProperty("comment", mOrder.comment)
            jObj.addProperty("currency", mOrder.currency)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)

            // jObj.addProperty("route_id", mOrder.route)

            jObj.addProperty("image1", mOrder.image1)
            jObj.addProperty("image2", mOrder.image2)
            jObj.addProperty("image3", mOrder.image3)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getDistributionForPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostDistributionDetail()
        uniqu_ID = mComplain.uniqueId!!

        val jsonArray = db!!.getPostDistributionItem(mComplain.uniqueId!!)

        try {
            jObj.add("Item", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getDistributionForExpPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostDistributionExp()
        uniqu_ID = mComplain.uniqueId!!

        val jsonArray = db!!.getPostDistributionExpItem(mComplain.uniqueId!!)

        try {
            if (jsonArray.size() > 0) {
                jObj.add("Item", jsonArray)
            }
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getDistributionForDerPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostDistributionDer()
        uniqu_ID = mComplain.uniqueId!!

        val jsonArray = db!!.getPostDistributionDerItem(mComplain.uniqueId!!)

        try {
            if (jsonArray.size() > 0) {
                jObj.add("Item", jsonArray)
            }
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun callPostDistributionAPI(jObj: JsonObject) {
        Log.e("Tool Body", jObj.toString())

        ApiClient.getClient(this)
            .postShelfDisplay(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            Log.d("Post Distribution ", "${response.body()}")

                            if (response.body()!!["API_Status"].asInt == 1) {

                                db!!.updateComplaintTransaction(
                                    uniqu_ID, "1", ""
                                )
                                db!!.updateToolPost(
                                    uniqu_ID, "1"
                                )

                            } else {
                                // Fail to Post
                                db!!.updateToolPost(uniqu_ID, "2")
                                db!!.updateComplaintTransaction(
                                    uniqu_ID,
                                    "2",
                                    response.body()!!["message"].asString
                                )
                            }
                        }
                    } else {
                        // Fail to Post
                        db!!.updateToolPost(uniqu_ID, "2")
                        db!!.updateComplaintTransaction(
                            uniqu_ID,
                            "2",
                            "Response Blank"
                        )
                    }
                    Constants.isShelfDisplaySync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    db!!.updateToolPost(uniqu_ID, "2")
                    db!!.updateComplaintTransaction(
                        uniqu_ID,
                        "2",
                        "API Fail"
                    )
                    Constants.isShelfDisplaySync = false
                }
            })
    }

    private fun callPostDistributionExpAPI(jObj: JsonObject) {
        Log.e("ToolEx Body", jObj.toString())

        ApiClient.getClient(this)
            .postShelfDisplayExp(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            Log.d("PostEx Distribution ", "${response.body()}")

                            if (response.body()!!["API_Status"].asInt == 1) {

                                db!!.updateComplaintTransaction(
                                    uniqu_ID, "1", ""
                                )
                                db!!.updateToolExpPost(
                                    uniqu_ID, "1"
                                )

                            } else {
                                // Fail to Post
                                db!!.updateToolExpPost(uniqu_ID, "2")
                                db!!.updateComplaintTransaction(
                                    uniqu_ID,
                                    "2",
                                    response.body()!!["message"].asString
                                )
                            }
                        }
                    } else {
                        // Fail to Post
                        db!!.updateToolExpPost(uniqu_ID, "2")
                        db!!.updateComplaintTransaction(
                            uniqu_ID,
                            "2",
                            "Response Blank"
                        )
                    }
                    Constants.isShelfDisplayExpSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    db!!.updateToolExpPost(uniqu_ID, "2")
                    db!!.updateComplaintTransaction(
                        uniqu_ID,
                        "2",
                        "API Fail"
                    )
                    Constants.isShelfDisplayExpSync = false
                }
            })
    }

    private fun callPostDistributionDerAPI(jObj: JsonObject) {
        Log.e("ToolDer Body", jObj.toString())

        ApiClient.getClient(this)
            .postShelfDisplayDer(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            Log.d("PostDer Distribution ", "${response.body()}")

                            if (response.body()!!["API_Status"].asInt == 1) {

                                db!!.updateComplaintTransaction(
                                    uniqu_ID, "1", ""
                                )
                                db!!.updateToolDerPost(
                                    uniqu_ID, "1"
                                )

                            } else {
                                // Fail to Post
                                db!!.updateToolDerPost(uniqu_ID, "2")
                                db!!.updateComplaintTransaction(
                                    uniqu_ID,
                                    "2",
                                    response.body()!!["message"].asString
                                )
                            }
                        }
                    } else {
                        // Fail to Post
                        db!!.updateToolDerPost(uniqu_ID, "2")
                        db!!.updateComplaintTransaction(
                            uniqu_ID,
                            "2",
                            "Response Blank"
                        )
                    }
                    Constants.isShelfDisplayDerSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    db!!.updateToolDerPost(uniqu_ID, "2")
                    db!!.updateComplaintTransaction(
                        uniqu_ID,
                        "2",
                        "API Fail"
                    )
                    Constants.isShelfDisplayDerSync = false
                }
            })
    }


    private fun getCompetitiorForPost(): JsonObject? {

        val mOrder: Competitior = db!!.getPostCompetitorDetail()
        val jObj = JsonObject()

        try {
            jObj.addProperty("competitior_no", mOrder.competitiorNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("company_name", mOrder.companyName)
            jObj.addProperty("brand", mOrder.brandame)
            jObj.addProperty("item_name", mOrder.itemName)
            jObj.addProperty("price", mOrder.itemPrice)
            jObj.addProperty("promotions", "1")
            jObj.addProperty("notes", mOrder.note)
            jObj.addProperty("distributer_name", "all")
            jObj.addProperty("competitor_images1", mOrder.image1)
            jObj.addProperty("competitor_images2", mOrder.image2)
            jObj.addProperty("competitor_images3", mOrder.image3)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getComplainForPost1(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostComplainItem()

        val arrImages = JsonArray()
        if (mComplain.images != null) {
            if (mComplain.images!!.isNotEmpty()) {
                var splitImage = mComplain.images!!.split(",")
                for (mPath in splitImage) {
                    var mBase = Utils.encoder(mPath)
                    arrImages.add(mBase)
                }
            }
        }

        try {
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("complaint_id", mComplain.complaintId)
            jObj.addProperty("customer_id", mComplain.customerId)
            jObj.addProperty("type", "complaint")
            jObj.addProperty("title", mComplain.title)
            jObj.addProperty("item_id", mComplain.item)
            jObj.addProperty("description", mComplain.description)
            jObj.add("images", arrImages)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    private fun getComplainForPost(): JsonObject? {

        val mComplain = db!!.getPostComplainItem()
        val jObj = JsonObject()

        try {
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            // jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("customer_id", mComplain.customerId)
            jObj.addProperty("complaint_no", mComplain.complaintId)
            jObj.addProperty("about", mComplain.title)
            jObj.addProperty("brand", mComplain.category)
            jObj.addProperty("item", mComplain.item)
            jObj.addProperty("complain", mComplain.description)
            jObj.addProperty("status", mComplain.status)
            jObj.addProperty("complaint_image", mComplain.images)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)
            jObj.addProperty("complaint_type", mComplain.complaint_type_id)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getDeliveryForPost(): JsonObject? {

        val mOrder: DeliveryPostData = db!!.getPostDeliveryDetail()
        val jObj = JsonObject()

        try {
            jObj.addProperty("delivery_id", mOrder.orderNo)
            jObj.addProperty("dl_confirmation_timestamp", mOrder.orderDate)
            jObj.addProperty("clicked_photo", mOrder.image1)
            jObj.addProperty("sign", mOrder.image2)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getAssignTaskPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getAssignPostTask()


        try {
            task_ID = mComplain.uniuqeid.toString()
            jObj.addProperty("merchandiser_id", mPreferenceManager!!.getUserId().toString())
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))

            val jsonParser = JsonParser()
            val gsonObject = jsonParser.parse(mComplain!!.task_id_post!!) as JsonArray
            jObj.add("performed_task", gsonObject)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        System.out.println("job-->" + jObj.toString())
        return jObj
    }

    private fun getPlanogramForPost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostPlanogramDetail()


        try {
            planogram_ID = mComplain.uniqueId.toString()
            // jObj.addProperty("unique_id", mComplain.uniqueId)
            jObj.addProperty("planogram_name", mComplain.planogramId)
            jObj.addProperty("valid_from", mComplain.validfrom)
            jObj.addProperty("valid_to", mComplain.validto)
            jObj.addProperty("customer", mComplain.customer)
            jObj.addProperty("planogram_image1", mComplain.beforeImage)
            jObj.addProperty("planogram_image2", mComplain.afterImage)
            jObj.addProperty("shelf_display_name", mComplain.toolName)
            jObj.addProperty("status", mComplain.status)
            jObj.addProperty("merchandiser_id", mPreferenceManager!!.getUserId().toString())
            jObj.addProperty("note", mComplain.comment)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        System.out.println("jobP-->" + jObj.toString())
        return jObj
    }


    private fun getPlanogramForImagePost(): JsonObject? {

        val jObj = JsonObject()

        val mComplain = db!!.getPostPlanogramDetail()


        try {

            planogram_ID = mComplain.uniqueId.toString()
            // jObj.addProperty("unique_id", mComplain.uniqueId)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("customer", mComplain.customer)
            jObj.addProperty("planogram_name", mComplain.planogramId)
            jObj.addProperty("latitude", AppConstants.Latitude)
            jObj.addProperty("longitude", AppConstants.Longitude)
            jObj.addProperty("comment", mComplain.comment)
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId().toString())
            jObj.addProperty("fdate", mComplain.validfrom)
            jObj.addProperty("before_image", mComplain.beforeImage)
            jObj.addProperty("after_image", mComplain.afterImage)
            jObj.addProperty("shelf_display", mComplain.toolName)


        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        System.out.println("job-->" + jObj.toString())
        return jObj
    }


    fun getEdsCustomerForPost(): JsonObject? {

        var jObj = JsonObject()

        try {
            jObj = db!!.getPostEDSCustomerDetail()
            //jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            // jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty(
                "distributor_id",
                mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }


    fun getCustomerForPost(): JsonObject? {

        var jObj = JsonObject()

        try {
            jObj = db!!.getPostCustomerDetail()
            // jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            // jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty(
                "distributor_id", mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }

    fun getEdsUpdateCustomerForPost(): JsonObject? {

        var jObj = JsonObject()

        try {
            jObj = db!!.getPostCustomerDetail()
            // jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            //  jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty(
                "distributor_id", mPreferenceManager!!.getString(Constants.DISTRIBUTORID)
            )

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }

    private fun getSurveyForPost(): JsonObject? {

        val mOrder: Survey = db!!.getPostSurveyDetail()

        var jObj = JsonObject()
        val jsonArray = db!!.getPostSurveyAnswer(mOrder.uniqueId!!)

        try {
            jObj.addProperty("survey_id", mOrder.surveyId)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mPreferenceManager!!.getString(Constants.TRIPID))
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("customer_id", mOrder.customerId)
            jObj.addProperty("phone_no", "")
            jObj.addProperty("surveyNo", mOrder.uniqueId)
            jObj.add("answer1", jsonArray)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }

        return jObj
    }

    private fun getReturnForPost(): JsonObject? {

        val mOrder: Order = db!!.getPostReturnDetail()

        val jObj = JsonObject()

        val jsonArray = db!!.getPostReturnItem(mOrder.orderNo!!)

        try {
            var gross_total = mOrder.total!!.toDouble() + mOrder.discount!!.toDouble()

            jObj.addProperty("return_number", mOrder.orderNo)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.trip_id)
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("order_date", mOrder.orderDate)
            jObj.addProperty("warehouse", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_name", mOrder.customerId.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("currency", mPreferenceManager!!.getUserInfo()!!.data.currency_id)
            // jObj.addProperty("total_invoice_value", mOrder.total)
            jObj.addProperty("total_invoice_value", gross_total)
            jObj.addProperty("net_total_amount", mOrder.net)
            jObj.addProperty("total_discount", mOrder.discount)
            jObj.addProperty("total_vat", mOrder.vat)
            var gross_total_send = gross_total - mOrder.vat!!.toDouble()
            jObj.addProperty("total_gross", gross_total_send)
            jObj.addProperty("remark", mOrder.comment)
            jObj.addProperty("against_invoice", mOrder.returnType)
            jObj.addProperty("is_exchange", mOrder.isExchange)
            jObj.addProperty("fdn", mOrder.invoiceType)
            jObj.addProperty("invoice_id", mOrder.invoiceId)

            jObj.addProperty("image", mOrder.image1)
            jObj.addProperty("image2", mOrder.image2)
            jObj.add("Item", jsonArray)
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun getCollectionForPost(): JsonObject? {

        val mOrder: Collection = db!!.getPostCollectionDetail()
        System.out.println("pp-->" + mOrder.invoiceId)

        val jObj = JsonObject()

        try {
            jObj.addProperty("collection_number", mOrder.collectionNo)
            jObj.addProperty("latitude", mOrder.latitude)
            jObj.addProperty("longitude", mOrder.longitude)
            jObj.addProperty("route_id", mPreferenceManager!!.getString(Constants.ROUTEID))
            jObj.addProperty("trip_id", mOrder.tripId)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("salesman", mPreferenceManager!!.getUserId())
            jObj.addProperty("warehouse_id", mPreferenceManager!!.getString(Constants.WAREHOUSE_ID))
            jObj.addProperty("customer_id", mOrder.customerId.toString())
            jObj.addProperty(
                "trading_center_id",
                db!!.getCustomerTrading(mOrder.customerId.toString())
            )
            jObj.addProperty("region", db!!.getCustomerRegion(mOrder.customerId.toString()))
            jObj.addProperty("subregion", db!!.getCustomerSubRegion(mOrder.customerId.toString()))
            jObj.addProperty("cheque_no", mOrder.chequeNo)
            jObj.addProperty("cheque_date", mOrder.chequeDate)
            jObj.addProperty("paid_amount", mOrder.paidAmt)
            jObj.addProperty("collection_type", mOrder.collectionType)
            jObj.addProperty("collection_from", mOrder.collectionFrom)
            jObj.addProperty("mobile_money_number", mOrder.mobileNumber)
            jObj.addProperty("mobile_money_name", mOrder.mobileName)
            jObj.addProperty("account_no", "")
            jObj.addProperty("branch_name", "")
            jObj.addProperty("images", mOrder.image)


            if (mOrder.collectionFrom == "1") {

                val list = JsonArray()

                val mItem = JsonObject()
                //only one column
                mItem.addProperty(
                    "invoice_id", mOrder.invoiceId
                )
                mItem.addProperty(
                    "paid_amount", mOrder.paidAmt
                )
                mItem.addProperty(
                    "invoice_number", mOrder.invoiceId
                )
                list.add(mItem)
                jObj.add("Item", list)
            }
        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }


    private fun callLoadRequestAPI(jObj: JsonObject) {
        Log.e("Load Request Body", jObj.toString())

        ApiClient.getClient(this)
            .postLoadRequest(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            System.out.println("load->" + response.body().toString())
                            if (response.body()!!["API_Status"].asInt == 1) {
                                try{
                                db!!.updateOrderTransaction(
                                    jObj["load_number"].asString, "1", ""
                                )
                                db!!.updateLoadRequestPost(
                                    jObj["load_number"].asString, "1"
                                )
                                db!!.updateLoadRequestIdPost(
                                    response.body()!!["load_id"].asInt, jObj["load_number"].asString
                                )
                                db!!.updateLoadRequestIdItemPost(
                                    response.body()!!["load_id"].asInt, jObj["load_number"].asString
                                )
                                    }catch (e:Exception){
                                    db!!.updateLoadRequestIdPost(
                                        response.body()!!["load_id"].asInt, jObj["load_number"].asString
                                    )
                                    db!!.updateLoadRequestIdItemPost(
                                        response.body()!!["load_id"].asInt, jObj["load_number"].asString
                                    )
                                    }
                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Load Request Failed: " + jObj.toString()
                                )
                                db!!.updateLoadRequestPost(jObj["load_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["load_number"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())

                        if (response.errorBody() != null) {
                            try {
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Load Request Failed: " + jObj.toString()
                                )
                                db!!.updateLoadRequestPost(jObj["load_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["load_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } catch (e: Exception) {

                            }

                        } else {
                            // Fail to Post
                            try {
                                db!!.updateLoadRequestPost(jObj["load_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["load_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            } catch (e: Exception) {

                            }

                        }

                    }
                    Constants.isLoadRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(this@SyncData, "Load Request Failed: " + jObj.toString())
                        db!!.updateLoadRequestPost(jObj["load_number"].asString, "2")
                        db!!.updateOrderTransaction(
                            jObj["load_number"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }
                    Constants.isLoadRequestSync = false
                }
            })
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

                            var mResult = response.body()!!.get("Result").asJsonArray
                            if (mResult.size() > 0) {
                                var mJobj = mResult!!.get(0).asJsonObject
                                var mTripId = mJobj.get("trip_id").asString
                                mPreferenceManager!!.setString(Constants.TRIPID, mTripId)
                            }

                            db!!.updateLoadStatusTransaction(
                                jObj["load_number"].asString, "1", ""
                            )
                            db!!.updateLoadStatusPost(
                                jObj["load_number"].asString, "1"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                            db!!.updateLoadStatusTransaction(
                                jObj["load_number"].asString,
                                "2",
                                response.body()!!["Message"].asString
                            )
                        }
                    }
                } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                    if (response.errorBody() != null) {
                        db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                        db!!.updateLoadStatusTransaction(
                            jObj["load_number"].asString,
                            "2",
                            "API Error while validating"
                        )
                    } else {
                        // Fail to Post
                        db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                        db!!.updateLoadStatusTransaction(
                            jObj["load_number"].asString,
                            "2",
                            "Error while validating"
                        )
                    }

                }
                Constants.isLCRequestSync = false
                sendBroadcast(intent)
            }

            override fun onFailure(call: Call<JsonObject?>, error: Throwable) {
                db!!.updateLoadStatusPost(jObj["load_number"].asString, "2")
                db!!.updateLoadStatusTransaction(
                    jObj["load_number"].asString,
                    "2",
                    "API Fail"
                )
                Constants.isLCRequestSync = false
                sendBroadcast(intent)
            }
        })

    }

    private fun callInoiceAPI(jObj: JsonObject) {
        Log.e("Invoice Body", jObj.toString())

        ApiClient.getClient(this)
            .postInvoice(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {

                                if (response.body()!!.has("invoice_id")) {
                                    var mInvId = response.body()!!.get("invoice_id").asString
                                    db!!.updateInvoiceIdInOutStand(
                                        jObj["invoice_number"].asString,
                                        mInvId
                                    )
                                }
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString, "1", ""
                                )
                                db!!.updateInvoicePost(
                                    jObj["invoice_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Invoice Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateInvoicePost(jObj["invoice_number"].asString, "2")
                                    db!!.updateInvoiceTransaction(
                                        jObj["invoice_number"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: java.lang.Exception) {

                                }

                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Invoice Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateInvoicePost(jObj["invoice_number"].asString, "2")
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateInvoicePost(jObj["invoice_number"].asString, "2")
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: Exception) {

                        }


                    }
                    Constants.isInvoiceRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Invoice Request Failed: " + jObj.toString()
                        )
                        db!!.updateInvoicePost(jObj["invoice_number"].asString, "2")
                        db!!.updateInvoiceTransaction(
                            jObj["invoice_number"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {
                        db!!.updateInvoicePost(jObj["invoice_number"].asString, "2")
                        db!!.updateInvoiceTransaction(
                            jObj["invoice_number"].asString,
                            "2",
                            "API Fail"
                        )
                    }
                    Constants.isInvoiceRequestSync = false
                }
            })
    }


    private fun callDirectInoiceAPI(jObj: JsonObject) {
        Log.e("Direct Invoice Body", jObj.toString())

        ApiClient.getClient(this)
            .postDirectInvoice(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {
                        Log.d("responseBodysD", "onResponse: ${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {

                                if (response.body()!!.has("invoice_id")) {
                                    var mInvId = response.body()!!.get("invoice_id").asString
                                    db!!.updateInvoiceIdInOutStand(
                                        jObj["invoice_number"].asString,
                                        mInvId
                                    )
                                }
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString, "1", ""
                                )
                                db!!.updateDirectInvoicePost(
                                    jObj["invoice_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Direct Invoice Request Failed: " + jObj.toString()
                                    )
                                } catch (e: Exception) {

                                }
                                db!!.updateDirectInvoicePost(
                                    jObj["invoice_number"].asString,
                                    "2"
                                )
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )


                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Direct Invoice Request Failed: " + jObj.toString()
                            )


                        } catch (e: Exception) {

                        }
                        if (response.errorBody() != null) {
                            db!!.updateDirectInvoicePost(jObj["invoice_number"].asString, "2")
                            db!!.updateInvoiceTransaction(
                                jObj["invoice_number"].asString,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateDirectInvoicePost(jObj["invoice_number"].asString, "2")
                            db!!.updateInvoiceTransaction(
                                jObj["invoice_number"].asString,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isDirectInvoiceRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Direct Invoice Request Failed: " + jObj.toString()
                        )
                        db!!.updateDirectInvoicePost(jObj["invoice_number"].asString, "2")
                        db!!.updateInvoiceTransaction(
                            jObj["invoice_number"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {
                        e.toString()
                        db!!.updateDirectInvoicePost(jObj["invoice_number"].asString, "2")
                        db!!.updateInvoiceTransaction(
                            jObj["invoice_number"].asString,
                            "2",
                            "API Fail"
                        )
                    }
                    Constants.isDirectInvoiceRequestSync = false
                }
            })
    }

    private fun callSampleAPI(jObj: JsonObject) {
        Log.e("Sample Body", jObj.toString())

        ApiClient.getClient(this)
            .postSample(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {

                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString, "1", ""
                                )
                                db!!.updateSamplePost(
                                    jObj["invoice_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Sample Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateSamplePost(jObj["invoice_number"].asString, "2")
                                    db!!.updateInvoiceTransaction(
                                        jObj["invoice_number"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {

                                }
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Sample Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateSamplePost(jObj["invoice_number"].asString, "2")
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateSamplePost(jObj["invoice_number"].asString, "2")
                                db!!.updateInvoiceTransaction(
                                    jObj["invoice_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: java.lang.Exception) {
                            e.toString()
                        }

                    }
                    Constants.isSampleRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Sample Request Failed: " + jObj.toString()
                        )
                        db!!.updateSamplePost(jObj["invoice_number"].asString, "2")
                        db!!.updateInvoiceTransaction(
                            jObj["invoice_number"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {
                        db!!.updateSamplePost(jObj["invoice_number"].asString, "2")
                        db!!.updateInvoiceTransaction(
                            jObj["invoice_number"].asString,
                            "2",
                            "API Fail"
                        )
                    }
                    Constants.isSampleRequestSync = false
                }
            })
    }


    private fun callExchangeAPI(jObj: JsonObject) {
        Log.e("Exchange Body", jObj.toString())

        ApiClient.getClient(this)
            .postExchange(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {

                                db!!.updateExchangeTransaction(
                                    jObj["exchange_number"].asString, "1", ""
                                )
                                db!!.updateExchangePost(
                                    jObj["exchange_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Exchange Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateExchangePost(jObj["exchange_number"].asString, "2")
                                    db!!.updateExchangeTransaction(
                                        jObj["exchange_number"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {

                                }
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Exchange Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateExchangePost(jObj["exchange_number"].asString, "2")
                                db!!.updateExchangeTransaction(
                                    jObj["exchange_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateExchangePost(jObj["exchange_number"].asString, "2")
                                db!!.updateExchangeTransaction(
                                    jObj["exchange_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: Exception) {

                        }

                    }
                    Constants.isExchangeRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Exchange Request Failed: " + jObj.toString()
                        )
                    } catch (e: Exception) {

                    }
                    db!!.updateExchangePost(jObj["exchange_number"].asString, "2")
                    db!!.updateExchangeTransaction(
                        jObj["exchange_number"].asString,
                        "2",
                        "API Fail"
                    )

                    Constants.isExchangeRequestSync = false
                }
            })
    }

    private fun callOrderAPI(jObj: JsonObject) {
        Log.e("Order Body", jObj.toString())

        ApiClient.getClient(this)
            .postOrder(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {
                        Log.d("CallOrderApi", "onResponse: ${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    jObj["order_number"].asString, "1", ""
                                )
                                db!!.updateOrderPost(
                                    jObj["order_number"].asString, "1"
                                )

                                db!!.updateOrderIDPost(
                                    jObj["order_number"].asString,
                                    response.body()!!["order_id"].asInt
                                )
                                db!!.updateOrderItemIDPost(
                                    jObj["order_number"].asString,
                                    response.body()!!["order_id"].asInt
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Pre Order Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateOrderPost(jObj["order_number"].asString, "2")
                                    db!!.updateOrderTransaction(
                                        jObj["order_number"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {

                                }
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Pre Order Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateOrderPost(jObj["order_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["order_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateOrderPost(jObj["order_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["order_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: java.lang.Exception) {

                        }

                    }
                    Constants.isOrderRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Pre Order Request Failed: " + jObj.toString()
                        )
                        db!!.updateOrderPost(jObj["order_number"].asString, "2")
                        db!!.updateOrderTransaction(
                            jObj["order_number"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }
                    Constants.isOrderRequestSync = false
                }
            })
    }

    private fun callReturnAPI(jObj: JsonObject) {
        Log.e("Return Body", jObj.toString())

        ApiClient.getClient(this)
            .postReturn(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    jObj["return_number"].asString, "1", ""
                                )
                                db!!.updateReturnPost(
                                    jObj["return_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Return Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateReturnPost(jObj["return_number"].asString, "2")
                                    db!!.updateOrderTransaction(
                                        jObj["return_number"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {
                                }
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Return Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateReturnPost(jObj["return_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["return_number"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateReturnPost(jObj["return_number"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["return_number"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: Exception) {

                        }

                    }
                    Constants.isReturnRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Return Request Failed: " + jObj.toString()
                        )
                    } catch (e: Exception) {

                    }
                    db!!.updateReturnPost(jObj["return_number"].asString, "2")
                    db!!.updateOrderTransaction(
                        jObj["return_number"].asString,
                        "2",
                        "API Fail"
                    )

                    Constants.isReturnRequestSync = false
                }
            })
    }

    private fun callExpenseAPI(jObj: JsonObject) {
        Log.e("Expense Body", jObj.toString())

        val expense_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("expense_no").asString)
        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val trip_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
        val expense_type: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("expense_type").asString)
        val expense_date: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("expense_date").asString)
        val warehouse_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse_id").asString)
        val expense_amount: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("expense_amount").asString)
        val comment: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("comment").asString)
        val currency: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("currency").asString)
        val salesman_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_name").asString)
        val str_lat: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_lng: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)

        var parts: MultipartBody.Part? = null
        var parts2: MultipartBody.Part? = null
        var parts3: MultipartBody.Part? = null
        // add dynamic amount
        if (jObj.get("image1").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("image1").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path1", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("image1", file)
            }
        }

        if (jObj.get("image2").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file2: File = File(jObj.get("image2").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path2", file2!!.absolutePath)
            if (file2!!.exists()) {
                parts2 = Utils.prepareFilePart("image2", file2)
            }
        }

        if (jObj.get("image3").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file3: File = File(jObj.get("image3").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path3", file3!!.absolutePath)
            if (file3!!.exists()) {
                parts3 = Utils.prepareFilePart("image3", file3)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postLExpenses(
                expense_no,
                salesman_name,
                expense_type,
                trip_id,
                expense_date,
                expense_amount,
                route_id,
                warehouse_id,
                comment,
                currency,
                str_lat,
                str_lng,
                parts,
                parts2,
                parts3
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateExpenseTransaction(
                                    jObj["expense_no"].asString, "1", ""
                                )
                                db!!.updateExpensePost(
                                    jObj["expense_no"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {

                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Expense Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateExpensePost(jObj["expense_no"].asString, "2")
                                    db!!.updateExpenseTransaction(
                                        jObj["expense_no"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: java.lang.Exception) {

                                }
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Expense Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateExpensePost(jObj["expense_no"].asString, "2")
                                db!!.updateExpenseTransaction(
                                    jObj["expense_no"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateExpensePost(jObj["expense_no"].asString, "2")
                                db!!.updateExpenseTransaction(
                                    jObj["expense_no"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: java.lang.Exception) {

                        }

                    }
                    Constants.isExpenseSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Expense Request Failed: " + jObj.toString()
                        )
                    } catch (e: Exception) {
                    }
                    db!!.updateExpensePost(jObj["expense_no"].asString, "2")
                    db!!.updateExpenseTransaction(
                        jObj["expense_no"].asString,
                        "2",
                        "API Fail"
                    )

                    Constants.isExpenseSync = false
                }
            })
    }


    private fun callCompetitiorAPI(jObj: JsonObject) {
        Log.e("Competitior Body", jObj.toString())

        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val company_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("company_name").asString)
        val brand: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("brand").asString)
        val item_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("item_name").asString)
        val price: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("price").asString)
        val promotions: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("promotions").asString)
        val notes: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("notes").asString)
        val distributer_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributer_name").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)


        var parts: MultipartBody.Part? = null
        var parts2: MultipartBody.Part? = null
        var parts3: MultipartBody.Part? = null
        // add dynamic amount
        if (jObj.get("competitor_images1").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("competitor_images1").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path1", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("competitor_images1", file)
            }
        }

        if (jObj.get("competitor_images2").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file2: File = File(jObj.get("competitor_images2").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path2", file2!!.absolutePath)
            if (file2!!.exists()) {
                parts2 = Utils.prepareFilePart("competitor_images2", file2)
            }
        }

        if (jObj.get("competitor_images3").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file3: File = File(jObj.get("competitor_images3").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path3", file3!!.absolutePath)
            if (file3!!.exists()) {
                parts3 = Utils.prepareFilePart("competitor_images3", file3)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postComititor(
                route_id,
                salesman_id,
                company_name,
                brand,
                item_name,
                price,
                promotions,
                notes,
                distributer_name,
                str_latitude,
                str_longitude,
                parts,
                parts2,
                parts3
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    jObj["competitior_no"].asString, "1", ""
                                )
                                db!!.updateCompetitorPost(
                                    jObj["competitior_no"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Competitior Request Failed: " + jObj.toString()
                                )
                                db!!.updateCompetitorPost(jObj["competitior_no"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["competitior_no"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        Utils.logSyncData(
                            this@SyncData,
                            "Competitior Request Failed: " + jObj.toString()
                        )
                        if (response.errorBody() != null) {
                            db!!.updateCompetitorPost(jObj["competitior_no"].asString, "2")
                            db!!.updateOrderTransaction(
                                jObj["competitior_no"].asString,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateCompetitorPost(jObj["competitior_no"].asString, "2")
                            db!!.updateOrderTransaction(
                                jObj["competitior_no"].asString,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isExpenseSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(
                        this@SyncData,
                        "Competitior Request Failed: " + jObj.toString()
                    )
                    db!!.updateCompetitorPost(jObj["competitior_no"].asString, "2")
                    db!!.updateOrderTransaction(
                        jObj["competitior_no"].asString,
                        "2",
                        "API Fail"
                    )
                    Constants.isExpenseSync = false
                }
            })
    }


    //Complain
    private fun callComplaintAPI(jObj: JsonObject) {
        Log.e("Complain Body", jObj.toString())


        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val complaint_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("complaint_no").asString)
        val customer_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_id").asString)
        val about: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("about").asString)
        val brand: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("brand").asString)
        val item: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("item").asString)
        val complain: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("complain").asString)
        val status: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("status").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val str_complaint_type: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("complaint_type").asString)

        var parts: MultipartBody.Part? = null

        // add dynamic amount
        if (jObj.get("complaint_image").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("complaint_image").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("complaint_image", jObj.get("complaint_image").asString)
//            }

            Log.e("sign_path1", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("complaint_image", file)
            }
        }


        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postComplaint(
                salesman_id,
                complaint_no,
                customer_id,
                about,
                brand,
                item,
                complain,
                status,
                str_latitude,
                str_longitude,
                str_complaint_type,
                parts
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {

                                db!!.updateComplaintTransaction(
                                    jObj["complaint_no"].asString, "1", ""
                                )
                                db!!.updateComplaintPost(
                                    jObj["complaint_no"].asString, "1"
                                )

                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Complaint Request Failed: " + jObj.toString()
                                )
                                db!!.updateComplaintPost(jObj["complaint_no"].asString, "2")
                                db!!.updateComplaintTransaction(
                                    jObj["complaint_no"].asString,
                                    "2",
                                    response.body()!!["message"].asString
                                )
                            }
                        }
                    } else {
                        Utils.logSyncData(
                            this@SyncData,
                            "Complaint Request Failed: " + jObj.toString()
                        )
                        if (response.errorBody() != null) {
                            db!!.updateComplaintPost(jObj["complaint_no"].asString, "2")
                            db!!.updateComplaintTransaction(
                                jObj["complaint_no"].asString,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateComplaintPost(jObj["complaint_no"].asString, "2")
                            db!!.updateComplaintTransaction(
                                jObj["complaint_no"].asString,
                                "2",
                                "Error while validating"
                            )
                        }
                    }
                    Constants.isComplaintSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(this@SyncData, "Complaint Request Failed: " + jObj.toString())
                    db!!.updateComplaintPost(jObj["complaint_no"].asString, "2")
                    db!!.updateComplaintTransaction(
                        jObj["complaint_no"].asString,
                        "2",
                        "API Fail"
                    )
                    Constants.isComplaintSync = false
                }
            })
    }

    private fun callDelieveryAPI(jObj: JsonObject) {
        Log.e("Delivery Body", jObj.toString())

        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("delivery_id").asString)
        val salesman_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("dl_confirmation_timestamp").asString
            )

        val str_lat: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_lng: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)

        var parts: MultipartBody.Part? = null
        var parts2: MultipartBody.Part? = null
        // add dynamic amount
        if (jObj.get("clicked_photo").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("clicked_photo").asString)
            Log.e("clicked_photo", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("clicked_photo", file)
            }
        }

        if (jObj.get("sign").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file2: File = File(jObj.get("sign").asString)
            Log.e("sign", file2!!.absolutePath)
            if (file2!!.exists()) {
                parts2 = Utils.prepareFilePart("sign", file2)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postDeliveryImages(
                route_id,
                salesman_id,
                str_lat,
                str_lng,
                parts,
                parts2,
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    jObj["delivery_id"].asString, "1", ""
                                )
                                db!!.updateDeliveryPost(
                                    jObj["delivery_id"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Delivery Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateDeliveryPost(jObj["delivery_id"].asString, "2")
                                    db!!.updateOrderTransaction(
                                        jObj["delivery_id"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {

                                }
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Delivery Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
                                db!!.updateDeliveryPost(jObj["delivery_id"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["delivery_id"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateDeliveryPost(jObj["delivery_id"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["delivery_id"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: java.lang.Exception) {

                        }

                    }
                    Constants.isDeliverySync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Delivery Request Failed: " + jObj.toString()
                        )
                        db!!.updateDeliveryPost(jObj["delivery_id"].asString, "2")
                        db!!.updateOrderTransaction(
                            jObj["delivery_id"].asString,
                            "2",
                            "API Fail"
                        )
                        Constants.isDeliverySync = false
                    } catch (e: Exception) {

                    }
                    Constants.isDeliverySync = false
                }
            })
    }

    private fun callPlanogramAPI(jObj: JsonObject) {
        Log.e("Planogram Body", jObj.toString())

        val planogram_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("planogram_name").asString)
        val valid_from: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("valid_from").asString)
        val valid_to: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("valid_to").asString)
        val customer: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer").asString)
        val shelf_display_name: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("shelf_display_name").asString
            )
        val status: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("status").asString)
        val merchandiser_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("merchandiser_id").asString)
        val note: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("note").asString)

        var parts: MultipartBody.Part? = null
        var parts2: MultipartBody.Part? = null
        var parts3: MultipartBody.Part? = null
        // add dynamic amount
        if (jObj.get("planogram_image1").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("planogram_image1").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path1", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("planogram_image1", file)
            }
        }

        if (jObj.get("planogram_image2").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file2: File = File(jObj.get("planogram_image2").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path2", file2!!.absolutePath)
            if (file2!!.exists()) {
                parts2 = Utils.prepareFilePart("planogram_image2", file2)
            }
        }


        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postPlanogram(
                planogram_name,
                valid_from,
                valid_to,
                customer,
                shelf_display_name,
                status,
                merchandiser_id,
                note,
                parts,
                parts2,
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    planogram_ID, "1", ""
                                )
                                db!!.updatePlanogramPost(
                                    planogram_ID, "1"
                                )
                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Planogram Request Failed: " + jObj.toString()
                                )
                                db!!.updatePlanogramPost(planogram_ID, "2")
                                db!!.updateOrderTransaction(
                                    planogram_ID,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        Utils.logSyncData(
                            this@SyncData,
                            "Planogram Request Failed: " + jObj.toString()
                        )
                        if (response.errorBody() != null) {
                            db!!.updatePlanogramPost(planogram_ID, "2")
                            db!!.updateOrderTransaction(
                                planogram_ID,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updatePlanogramPost(planogram_ID, "2")
                            db!!.updateOrderTransaction(
                                planogram_ID,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isPlanogramSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(this@SyncData, "Planogram Request Failed: " + jObj.toString())
                    db!!.updatePlanogramPost(planogram_ID, "2")
                    db!!.updateOrderTransaction(
                        planogram_ID,
                        "2",
                        "API Fail"
                    )
                    Constants.isPlanogramSync = false
                }
            })
    }

    private fun callPlanogramImageAPI(jObj: JsonObject) {
        Log.e("PlanogramI Body", jObj.toString())


        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val planogram_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("planogram_name").asString)
        val customer: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer").asString)
        val latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val comment: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("comment").asString)
        val salesman: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman").asString)
        val fdate: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("fdate").asString)

        val shelf_display: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("shelf_display").asString)


        var parts: MultipartBody.Part? = null
        var parts2: MultipartBody.Part? = null
        var parts3: MultipartBody.Part? = null
        // add dynamic amount
        if (jObj.get("before_image").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("before_image").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path1", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("before_image", file)
            }
        }

        if (jObj.get("after_image").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file2: File = File(jObj.get("after_image").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("sign_path2", file2!!.absolutePath)
            if (file2!!.exists()) {
                parts2 = Utils.prepareFilePart("after_image", file2)
            }
        }


        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).POSTPLANOGRAMIMAGE(
                route_id,
                planogram_name,
                customer,
                latitude,
                longitude,
                comment,
                salesman,
                fdate,
                shelf_display,
                parts,
                parts2,
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    planogram_ID, "1", ""
                                )
                                db!!.updatePlanogramPost(
                                    planogram_ID, "1"
                                )
                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Planogram Image Request Failed: " + jObj.toString()
                                )
                                db!!.updatePlanogramPost(planogram_ID, "2")
                                db!!.updateOrderTransaction(
                                    planogram_ID,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        Utils.logSyncData(
                            this@SyncData,
                            "Planogram Image Request Failed: " + jObj.toString()
                        )
                        if (response.errorBody() != null) {
                            db!!.updatePlanogramPost(planogram_ID, "2")
                            db!!.updateOrderTransaction(
                                planogram_ID,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updatePlanogramPost(planogram_ID, "2")
                            db!!.updateOrderTransaction(
                                planogram_ID,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isPlanogramSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(
                        this@SyncData,
                        "Planogram Image Request Failed: " + jObj.toString()
                    )
                    db!!.updatePlanogramPost(planogram_ID, "2")
                    db!!.updateOrderTransaction(
                        planogram_ID,
                        "2",
                        "API Fail"
                    )
                    Constants.isPlanogramSync = false
                }
            })
    }

    fun callAssignTaskAPI(jObj: JsonObject) {
        Log.e("TaskBody", jObj.toString() + " ")
        jObj.remove("modify_type")
        ApiClient.getClient(this)
            .postAssignTask(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {

                        Log.d("TaskRequest", "${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateTaskTransaction(
                                    task_ID, "1"
                                )
                                db!!.updateOrderTransaction(
                                    task_ID, "1", ""
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Task Image Request Failed: " + jObj.toString()
                                )
                                // Fail to Post
                                db!!.updateTaskTransaction(task_ID, "2")
                                db!!.updateOrderTransaction(
                                    task_ID,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
                        Log.d("else task", "onResponse: ${response.message()}")
                        Utils.logSyncData(
                            this@SyncData,
                            "Task Image Request Failed: " + jObj.toString()
                        )
//                        Log.e("orderfail", response.errorBody()!!.string())
                        if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                        } else {
                            // Fail to Post
                            db!!.updateTaskTransaction(task_ID, "2")
                            db!!.updateOrderTransaction(
                                task_ID,
                                "2",
                                response.body()!!["Message"].asString
                            )
                        }

                    }
                    Constants.isAssignTaskSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    Log.d("fail task", "onResponse: ${error.message}")
                    Utils.logSyncData(
                        this@SyncData,
                        "Task Image Request Failed: " + jObj.toString()
                    )
                    // Fail to Post
                    db!!.updateTaskTransaction(task_ID, "2")
                    db!!.updateOrderTransaction(
                        task_ID,
                        "2",
                        "API Fail"
                    )
                    Constants.isAssignTaskSync = false
                    sendBroadcast(intent)
                }
            })
    }

    fun callCustomerAPI(jObj: JsonObject) {
        Log.e("CustomerBody", jObj.toString() + " ")
        jObj.remove("modify_type")
        ApiClient.getClient(this)
            .postCustomer(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {

                        Log.d("addCoustomer", "${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                try {
                                    Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "addCoustomer Request Failed: " + jObj.toString()
                                    )
                                    // Fail to Post
                                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {

                                }
                            }
                        }
                    } else {
                        Log.d("addCoustomerElse", "onResponse: ${response.message()}")
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "addCoustomer Request Failed: " + jObj.toString()
                            )
//                        Log.e("orderfail", response.errorBody()!!.string())
                            if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                            } else {
                                // Fail to Post
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: Exception) {

                        }

                    }
                    Constants.isCustomerSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    Log.d("addCoustomerElse", "onResponse: ${error.message}")
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "addCoustomer Request Failed: " + jObj.toString()
                        )

                        // Fail to Post
                        db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                        db!!.updateCustomerTransaction(
                            jObj["customer_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }
                    Constants.isCustomerSync = false
                    sendBroadcast(intent)
                }
            })
    }

    /* private fun callUpdatePendingCustomerAPI(jObj: JsonObject) {
         Log.e("UpdaTECustomerBody", jObj.toString() + " ")
         jObj.remove("modify_type")
         ApiClient.getClient(this)
             .postupdatePendingCustomer(jObj)
             .enqueue(object :
                 Callback<JsonObject> {
                 override fun onResponse(
                     call: Call<JsonObject>,
                     response: Response<JsonObject>
                 ) {
                     if (response.isSuccessful) {

                         Log.d("addCoustomer", response.body().toString())
                         if (response.body() != null) {
                             if (response.body()!!["API_Status"].asInt == 1) {
                                 db!!.updateCustomerTransaction(
                                     jObj["customer_code"].asString, "1", ""
                                 )
                                 db!!.updateCustomerPost(
                                     jObj["customer_code"].asString, "1"
                                 )
                             } else {
                                 Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                 Utils.logSyncData(
                                     this@SyncData,
                                     "pending Coustomer Request Failed: " + jObj.toString()
                                 )
                                 // Fail to Post
                                 db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                 db!!.updateCustomerTransaction(
                                     jObj["customer_code"].asString,
                                     "2",
                                     response.body()!!["Message"].asString
                                 )
                             }
                         }
                     } else {
                         Utils.logSyncData(
                             this@SyncData,
                             "pending Coustomer Request Failed: " + jObj.toString()
                         )

 //                        Log.e("orderfail", response.errorBody()!!.string())
                         if (response.errorBody() != null) {
 //                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
 //                            db!!.updateCustomerTransaction(
 //                                jObj["customer_code"].asString,
 //                                "2",
 //                                "API Error while validating"
 //                            )
                         } else {
                             // Fail to Post
                             db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                             db!!.updateCustomerTransaction(
                                 jObj["customer_code"].asString,
                                 "2",
                                 "Error while validating"
                             )
                         }

                     }
                     Constants.isCustomerSync = false
                     sendBroadcast(intent)
                 }

                 override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                     // Fail to Post
                     Utils.logSyncData(
                         this@SyncData,
                         "pending Coustomer Request Failed: " + jObj.toString()
                     )

                     db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                     db!!.updateCustomerTransaction(
                         jObj["customer_code"].asString,
                         "2",
                         "API Fail"
                     )
                     Constants.isCustomerSync = false
                     sendBroadcast(intent)
                 }
             })
     }*/

    private fun callUpdatePendingCustomerAPI(jObj: JsonObject) {
        Log.e("CustomerBody", jObj.toString() + " ")
        jObj.remove("modify_type")
        val customer_code: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_code").asString)
        val customer_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_name").asString)
        val outlet_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("outlet_name").asString)
        val contact_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("contact_no").asString)

        val payment_term: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("payment_term").asString)
        val credit_limit: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_limit").asString)
        val credit_days: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_days").asString)
        val region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("region").asString)
        val sub_region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("sub_region").asString)
        val trading_center_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("trading_center_id").asString
            )
        val address: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("address").asString)
        val country: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("country").asString)
        val city: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("city").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val customer_category: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_category").asString
            )
        val tin_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("tin_no").asString)
        val customer_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_id").asString)
        val efris_category: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("efris_category").asString)
        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val trip_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
        val warehouse: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val distributor_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributor_id").asString)
        val status: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("status").asString)
        val language: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("language").asString)
        var parts: MultipartBody.Part? = null

        // add dynamic amount
        if (jObj.get("image").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("image").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("image", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("image", file)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postupdatePendingCustomer(
                customer_code,
                customer_name,
                outlet_name,
                contact_no,
                payment_term,
                credit_limit,
                credit_days,
                region,
                sub_region,
                trading_center_id,
                address,
                country,
                city,
                str_latitude,
                str_longitude,
                customer_category,
                tin_no,
                customer_id,
                efris_category,
                route_id,
                trip_id,
                warehouse,
                salesman_id,
                distributor_id,
                status,
                language,
                parts
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        Log.d("customer Update", "${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                try {
                                    // Fail to Post
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Update Customer Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: java.lang.Exception) {

                                }
                            }
                        }
                    } else {
                        Log.d("addCoustomerElse", "onResponse: ${response.message()}")
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Update Customer Request Failed: " + jObj.toString()
                            )
//                        Log.e("orderfail", response.errorBody()!!.string())
                            if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Update Customer Request Failed: " + jObj.toString()
                                )
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    "Error while validating"
                                )
//                            var isSyncFailed: Boolean = false
//
//                            isSyncFailed = true
//                            onClick(isSyncFailed)

                            }
                        } catch (e: java.lang.Exception) {

                        }

                    }
                    Constants.isCustomerSync = false
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Update Customer Request Failed: " + jObj.toString()
                        )
                        db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                        db!!.updateCustomerTransaction(
                            jObj["customer_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: java.lang.Exception) {

                    }
                    Constants.isCustomerSync = false
                    sendBroadcast(intent)
                }
            })
    }

    // Add EDS CUSTOMER

    //Add Customer
    private fun callEdsAddCustomerWithImageAPI(jObj: JsonObject) {
        Log.e("EDS CustomerBody", jObj.toString() + " ")

        val customer_code: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_code").asString)
        val customer_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_name").asString)
        val owner_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("owner_name").asString)
        val contact_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("contact_no").asString)

        val payment_term: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("payment_term").asString)
        val credit_limit: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_limit").asString)
        val credit_days: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_days").asString)
        val region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("region").asString)
        val sub_region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("sub_region").asString)
        val trading_center_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("trading_center_id").asString
            )
        val address: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("address").asString)
        val country: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("country").asString)
        val city: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("city").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val customer_category: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_category").asString
            )
        val tin_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("tin_no").asString)

        val erp_customer: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("efris_category").asString)
        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val trip_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
        val warehouse: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val distributor_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributor_id").asString)

        val email: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("email").asString)

        val estimated_revenue_stockholding: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("estimated_revenue_stockholding").asString
            )

        val estimated_stock_holding_ugx: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("estimated_stock_holding_ugx").asString
            )
        val estimated_monthly_revenue: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("estimated_monthly_revenue").asString
            )
        val outlet_tag_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("outlet_tag_no").asString)
        val outlet_business_name: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("outlet_business_name").asString
            )
        val sub_cat_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_sub_category").asString
            )
        val language: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("language").asString)

        val comments: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("comments").asString)
        val outlet_manager_con_no: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("outlet_manager_con_no").asString
            )
        val EDS_customer_from: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("EDS_customer_from").asString
            )


        var parts: MultipartBody.Part? = null

        // add dynamic amount
        if (jObj.get("image").asString.isNotEmpty()) {
            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("image").asString)
            Log.e("image", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("image", file)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postEDSCustomerWithImage(
                customer_category,
                customer_code,
                customer_name,
                owner_name,
                address,
                tin_no,
                contact_no,
                email,
                estimated_stock_holding_ugx,
                estimated_monthly_revenue,
                outlet_tag_no,
                outlet_business_name,
                payment_term,
                credit_limit,
                credit_days,
                region,
                sub_region,
                trading_center_id,
                country,
                city,
                str_latitude,
                str_longitude,
                erp_customer,
                route_id,
                trip_id,
                warehouse,
                salesman_id,
                distributor_id,
                sub_cat_id,
                language,
                comments,
                outlet_manager_con_no,
                EDS_customer_from,
                estimated_revenue_stockholding,
                parts
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        Log.d("edsCoustomer", "${response.body()}")
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateEdsCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("Add CustomerBody", jObj.toString() + " qwertyu ")
                                try {
                                    // Fail to Post
                                    db!!.updateEdsCustomerPost(jObj["customer_code"].asString, "2")
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: java.lang.Exception) {

                                }
                            }
                        }
                    } else {
                        Log.d("addCoustomerElse", "onResponse: ${response.message()}")
                        try {
                            if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                            } else {
                                // Fail to Post

                                db!!.updateEdsCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    "Error while validating"
                                )

                            }
                        } catch (e: java.lang.Exception) {

                        }

                    }
                    Constants.isEdsCustomerSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        db!!.updateEdsCustomerPost(jObj["customer_code"].asString, "2")
                        db!!.updateCustomerTransaction(
                            jObj["customer_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: java.lang.Exception) {

                    }
                    Constants.isEdsCustomerSync = false
                    sendBroadcast(intent)
                }
            })
    }

    //Add Customer
    private fun callAddCustomerWithImageAPI(jObj: JsonObject) {
        Log.e("Add CustomerBody", jObj.toString() + " ")
        jObj.remove("modify_type")

        try {
            val customer_code: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("customer_code").asString
                )
            val customer_name: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("customer_name").asString
                )
            val outlet_name: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("outlet_name").asString)
            val contact_no: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("contact_no").asString)

            val payment_term: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("payment_term").asString)
            val credit_limit: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_limit").asString)
            val credit_days: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_days").asString)
            val region: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("region").asString)
            val sub_region: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("sub_region").asString)
            val trading_center_id: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("trading_center_id").asString
                )
            val address: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("address").asString)
            val country: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("country").asString)
            val city: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("city").asString)
            val str_latitude: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
            val str_longitude: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
            val customer_category: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("customer_category").asString
                )
            val tin_no: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("tin_no").asString)
            val customer_id: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_id").asString)
            val efris_category: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("efris_category").asString
                )
            val route_id: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
            val trip_id: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
            val warehouse: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse").asString)
            val salesman_id: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
            val email: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("email").asString)
            val owner_name: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("owner_name").asString)
            val distributor_id: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("distributor_id").asString
                )
            val sub_cat_id: RequestBody =
                RequestBody.create(
                    MediaType.parse("text/plain"),
                    jObj.get("customer_sub_category").asString
                )
            val language: RequestBody =
                RequestBody.create(MediaType.parse("text/plain"), jObj.get("language").asString)
            var parts: MultipartBody.Part? = null

            // add dynamic amount
            if (jObj.get("image").asString.isNotEmpty()) {
                // use the FileUtils to get the actual file by uri
                val file: File = File(jObj.get("image").asString)
                Log.e("image", file!!.absolutePath)
                if (file!!.exists()) {
                    parts = Utils.prepareFilePart("image", file)
                }
            }

            val labelResponse: Call<JsonObject> =
                ApiClient.getClient(this).postCustomerWithImage(
                    customer_code,
                    customer_name,
                    outlet_name,
                    contact_no,
                    payment_term,
                    credit_limit,
                    credit_days,
                    region,
                    sub_region,
                    trading_center_id,
                    address,
                    country,
                    city,
                    str_latitude,
                    str_longitude,
                    customer_category,
                    tin_no,
                    customer_id,
                    efris_category,
                    route_id,
                    trip_id,
                    warehouse,
                    salesman_id,
                    distributor_id,
                    sub_cat_id,
                    language,
                    email,
                    owner_name,
                    parts
                )

            labelResponse
                .enqueue(object :
                    Callback<JsonObject> {
                    override fun onResponse(
                        call: Call<JsonObject>,
                        response: Response<JsonObject>
                    ) {

                        if (response.isSuccessful) {

                            Log.d("addCoustomer", "${response.body()}")
                            if (response.body() != null) {
                                if (response.body()!!["API_Status"].asInt == 1) {
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString, "1", ""
                                    )
                                    db!!.updateCustomerPost(
                                        jObj["customer_code"].asString, "1"
                                    )
                                } else {
                                    Log.e("Add CustomerBody", jObj.toString() + " qwertyu ")
                                    try {
                                        // Fail to Post
                                        db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                        db!!.updateCustomerTransaction(
                                            jObj["customer_code"].asString,
                                            "2",
                                            response.body()!!["Message"].asString
                                        )
                                    } catch (e: java.lang.Exception) {

                                    }
                                }
                            }
                        } else {
                            Log.d("addCoustomerElse", "onResponse: ${response.message()}")
                            try {
                                if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                                } else {
                                    // Fail to Post

                                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString,
                                        "2",
                                        "Error while validating"
                                    )

                                }
                            } catch (e: java.lang.Exception) {

                            }

                        }
                        Constants.isNewCustomerSync = false
                        sendBroadcast(intent)
                    }

                    override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                        // Fail to Post
                        try {
                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                            db!!.updateCustomerTransaction(
                                jObj["customer_code"].asString,
                                "2",
                                "API Fail"
                            )
                        } catch (e: java.lang.Exception) {

                        }
                        Constants.isNewCustomerSync = false
                        sendBroadcast(intent)
                    }
                })
        } catch (e: Exception) {
        }
    }

    private fun callEdsUpdateCustomerWithImageAPI(jObj: JsonObject) {
        Log.e("EDS Update Customer", jObj.toString() + " ")

        val customer_code: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_code").asString)
        val customer_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_name").asString)
        val owner_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("owner_name").asString)
        val contact_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("contact_no").asString)

        val payment_term: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("payment_term").asString)
        val credit_limit: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_limit").asString)
        val credit_days: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_days").asString)
        val region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("region").asString)
        val sub_region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("sub_region").asString)
        val trading_center_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("trading_center_id").asString
            )
        val address: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("address").asString)
        val country: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("country").asString)
        val city: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("city").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val customer_category: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_category").asString
            )
        val tin_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("tin_no").asString)

        val erp_customer: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("efris_category").asString)
        val route_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("route_id").asString
            )
        val trip_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
        val warehouse: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val distributor_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributor_id").asString)

        val email: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("email").asString)

      /*  val estimated_stock_holding_scale: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("estimated_revenue_stockholding").asString
            )*/
        val estimatedStockHolding = if (
            jObj.has("estimated_revenue_stockholding") &&
            !jObj.get("estimated_revenue_stockholding").isJsonNull
        ) {
            jObj.get("estimated_revenue_stockholding").asString
        } else {
            ""
        }

        val estimated_stock_holding_scale: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                estimatedStockHolding
            )

        val estimated_stock_holding_ugx: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("estimated_stock_holding_ugx").asString
            )
        val estimated_monthly_revenue: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("estimated_monthly_revenue").asString
            )
        val outlet_tag_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("outlet_tag_no").asString)
        val outlet_business_name: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("outlet_business_name").asString
            )
        val sub_cat_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_sub_category").asString
            )
        val language: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("language").asString)
        /* val comments: RequestBody =
             RequestBody.create(MediaType.parse("text/plain"), jObj.get("comments").asString)
       */
        val commentText = jObj.get("comments")?.takeIf { !it.isJsonNull }?.asString ?: ""
        val comments = RequestBody.create(MediaType.parse("text/plain"), commentText)

        val outlet_manager_con_no: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("outlet_manager_con_no").asString
            )

        val customer_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_id").asString)
        /* val EDS_customer_from: RequestBody =
             RequestBody.create(
                 MediaType.parse("text/plain"),
                 jObj.get("EDS_customer_from").asString
             )*/
        val edsCustomerFromText = jObj.get("EDS_customer_from")
            ?.takeIf { !it.isJsonNull }
            ?.asString
            ?: ""   // fallback value

        val EDS_customer_from: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), edsCustomerFromText)

        /*   val status: RequestBody =
               RequestBody.create(MediaType.parse("text/plain"), jObj.get("status").asString)*/
        val statusText = jObj.get("status")
            ?.takeIf { !it.isJsonNull }
            ?.asString
            ?: ""   // fallback value (empty string if null)

        val status: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), statusText)

        var parts: MultipartBody.Part? = null

        // add dynamic amount
        if (jObj.get("image").asString.isNotEmpty()) {
            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("image").asString)
            Log.e("image", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("image", file)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postEDSCustomerUpdateWithImage(
                customer_category,
                customer_code,
                customer_name,
                owner_name,
                address,
                tin_no,
                contact_no,
                email,
                estimated_stock_holding_ugx,
                estimated_monthly_revenue,
                outlet_tag_no,
                outlet_business_name,
                payment_term,
                credit_limit,
                credit_days,
                region,
                sub_region,
                trading_center_id,
                country,
                city,
                str_latitude,
                str_longitude,
                erp_customer,
                route_id,
                trip_id,
                warehouse,
                salesman_id,
                distributor_id,
                sub_cat_id,
                language,
                comments,
                outlet_manager_con_no,
                customer_id,
                EDS_customer_from,
                status,
                estimated_stock_holding_scale,
                parts
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        Log.d("customer Update", "${response.body()}")
                        if (response.body() != null) {
                            System.out.println("customer Update: " + response.body())
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                try {
                                    // Fail to Post
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Update Customer Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: java.lang.Exception) {

                                }
                            }
                        }
                    } else {
                        try {
                            Log.d("addCoustomerElse", "onResponse: ${response.message()}")
                            Utils.logSyncData(
                                this@SyncData,
                                "Update Customer Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                            } else {
                                // Fail to Post
                                System.out.println("Update Customer Sync Request Failed:" + response.errorBody())
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Update Customer Request Failed: " + jObj.toString()
                                )
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    "Error while validating"
                                )
//                            var isSyncFailed: Boolean = false
//
//                            isSyncFailed = true
//                            onClick(isSyncFailed)

                            }
                        } catch (e: Exception) {

                        }


                    }
                    Constants.isNewCustomerSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Update Customer Request Failed: " + jObj.toString()
                        )
                        db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                        db!!.updateCustomerTransaction(
                            jObj["customer_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }

                    Constants.isNewCustomerSync = false
                    sendBroadcast(intent)
                }
            })
    }

    private fun callCustomerWithImageAPI(jObj: JsonObject) {
        Log.e("CustomerBody", jObj.toString() + " ")
        jObj.remove("modify_type")
        val customer_code: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_code").asString)
        val customer_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_name").asString)
        val outlet_name: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("outlet_name").asString)
        val contact_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("contact_no").asString)

        val payment_term: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("payment_term").asString)
        val credit_limit: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_limit").asString)
        val credit_days: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("credit_days").asString)
        val region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("region").asString)
        val sub_region: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("sub_region").asString)
        val trading_center_id: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("trading_center_id").asString
            )
        val address: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("address").asString)
        val country: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("country").asString)
        val city: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("city").asString)
        val str_latitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        val str_longitude: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        val customer_category: RequestBody =
            RequestBody.create(
                MediaType.parse("text/plain"),
                jObj.get("customer_category").asString
            )
        val tin_no: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("tin_no").asString)
        val customer_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("customer_id").asString)
        val efris_category: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("efris_category").asString)
        val route_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("route_id").asString)
        val trip_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("trip_id").asString)
        val warehouse: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("warehouse").asString)
        val salesman_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("salesman_id").asString)
        val distributor_id: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("distributor_id").asString)
        val status: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("status").asString)
        val language: RequestBody =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("language").asString)
        var parts: MultipartBody.Part? = null

        // add dynamic amount
        if (jObj.get("image").asString.isNotEmpty()) {

            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("image").asString)
//            if (file.exists()) {
//                parts = Utils.prepareFilePartSign("sign", jObj.get("sign").asString)
//            }

            Log.e("image", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("image", file)
            }
        }

        val labelResponse: Call<JsonObject> =
            ApiClient.getClient(this).postupdateCustomerWithImage(
                customer_code,
                customer_name,
                outlet_name,
                contact_no,
                payment_term,
                credit_limit,
                credit_days,
                region,
                sub_region,
                trading_center_id,
                address,
                country,
                city,
                str_latitude,
                str_longitude,
                customer_category,
                tin_no,
                customer_id,
                efris_category,
                route_id,
                trip_id,
                warehouse,
                salesman_id,
                distributor_id,
                status,
                language,
                parts
            )

        labelResponse
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        Log.d("customer Update", "${response.body()}")
                        if (response.body() != null) {
                            System.out.println("customer Update: " + response.body())
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                try {
                                    // Fail to Post
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Update Customer Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                    db!!.updateCustomerTransaction(
                                        jObj["customer_code"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: java.lang.Exception) {

                                }
                            }
                        }
                    } else {
                        try {
                            Log.d("addCoustomerElse", "onResponse: ${response.message()}")
                            Utils.logSyncData(
                                this@SyncData,
                                "Update Customer Request Failed: " + jObj.toString()
                            )
                            if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                            } else {
                                // Fail to Post
                                System.out.println("Update Customer Sync Request Failed:" + response.errorBody())
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Update Customer Request Failed: " + jObj.toString()
                                )
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    "Error while validating"
                                )
//                            var isSyncFailed: Boolean = false
//
//                            isSyncFailed = true
//                            onClick(isSyncFailed)

                            }
                        } catch (e: Exception) {

                        }


                    }
                    Constants.isCustomerSync = false
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Update Customer Request Failed: " + jObj.toString()
                        )
                        db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                        db!!.updateCustomerTransaction(
                            jObj["customer_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }

                    Constants.isCustomerSync = false
                    sendBroadcast(intent)
                }
            })
    }

    private fun callUpdateCustomerAPI(jObj: JsonObject) {
        Log.e("updated_customerbody", jObj.toString() + " ")
        jObj.remove("modify_type")
        ApiClient.getClient(this)
            .postupdateCustomer(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {

                        Log.d("addCoustomer", response.body().toString())
                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString, "1", ""
                                )
                                db!!.updateCustomerPost(
                                    jObj["customer_code"].asString, "1"
                                )
                            } else {
                                Log.e("CustomerBody", jObj.toString() + " qwertyu ")
                                Utils.logSyncData(
                                    this@SyncData,
                                    "update Coustomer Request Failed: " + jObj.toString()
                                )

                                // Fail to Post
                                db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["customer_code"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        Utils.logSyncData(
                            this@SyncData,
                            "update Coustomer Request Failed: " + jObj.toString()
                        )

                        if (response.errorBody() != null) {
//                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
//                            db!!.updateCustomerTransaction(
//                                jObj["customer_code"].asString,
//                                "2",
//                                "API Error while validating"
//                            )
                        } else {
                            // Fail to Post
                            db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                            db!!.updateCustomerTransaction(
                                jObj["customer_code"].asString,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isCustomerSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(
                        this@SyncData,
                        "update Coustomer Request Failed: " + jObj.toString()
                    )

                    db!!.updateCustomerPost(jObj["customer_code"].asString, "2")
                    db!!.updateCustomerTransaction(
                        jObj["customer_code"].asString,
                        "2",
                        "API Fail"
                    )
                    Constants.isCustomerSync = false
                    sendBroadcast(intent)
                }
            })
    }

    private fun callSurveyAPI(jObj: JsonObject) {
        Log.e("Survey Body", jObj.toString())

        ApiClient.getClient(this)
            .postSurvey(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCustomerTransaction(
                                    jObj["surveyNo"].asString, "1", ""
                                )
                                db!!.updateSurveyPost(
                                    jObj["surveyNo"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "Survey Request Failed: " + jObj.toString()
                                )

                                db!!.updateSurveyPost(jObj["surveyNo"].asString, "2")
                                db!!.updateCustomerTransaction(
                                    jObj["surveyNo"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        Utils.logSyncData(
                            this@SyncData,
                            "Survey Request Failed: " + jObj.toString()
                        )
                        if (response.errorBody() != null) {
                            db!!.updateSurveyPost(jObj["surveyNo"].asString, "2")
                            db!!.updateCustomerTransaction(
                                jObj["surveyNo"].asString,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateSurveyPost(jObj["surveyNo"].asString, "2")
                            db!!.updateCustomerTransaction(
                                jObj["surveyNo"].asString,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isSurveySync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(this@SyncData, "Survey Request Failed: " + jObj.toString())
                    db!!.updateSurveyPost(jObj["surveyNo"].asString, "2")
                    db!!.updateCustomerTransaction(
                        jObj["surveyNo"].asString,
                        "2",
                        "API Fail"
                    )
                    Constants.isSurveySync = false
                    sendBroadcast(intent)
                }
            })
    }

    private fun callUnloadAPI(jObj: JsonObject) {
        Log.e("Unload Body", jObj.toString())

        ApiClient.getClient(this)
            .postUnload(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateOrderTransaction(
                                    jObj["unload_code"].asString, "1", ""
                                )
                                db!!.updateUnloadPost(
                                    jObj["unload_code"].asString, "1"
                                )
                            } else {
                                try {
                                    // Fail to Post
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Unload Request Failed: " + jObj.toString()
                                    )
                                    db!!.updateUnloadPost(jObj["unload_code"].asString, "2")
                                    db!!.updateOrderTransaction(
                                        jObj["unload_code"].asString,
                                        "2",
                                        response.body()!!["Message"].asString
                                    )
                                } catch (e: Exception) {
                                    e.toString()
                                }
                            }
                        }
                    } else {
                        try {
                            /*Utils.logSyncData(
                                this@SyncData,
                                "Unload Request Failed: " + jObj.toString()
                            )*/
                            if (response.errorBody() != null) {
                                db!!.updateUnloadPost(jObj["unload_code"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["unload_code"].asString,
                                    "2",
                                    "API Error while validating"
                                )
                            } else {
                                // Fail to Post
                                db!!.updateUnloadPost(jObj["unload_code"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["unload_code"].asString,
                                    "2",
                                    "Error while validating"
                                )
                            }
                        } catch (e: Exception) {

                        }


                    }
                    Constants.isUnloadRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Unload Request Failed: " + jObj.toString()
                        )
                        db!!.updateUnloadPost(jObj["unload_code"].asString, "2")
                        db!!.updateOrderTransaction(
                            jObj["unload_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }
                    Constants.isUnloadRequestSync = false
                    sendBroadcast(intent)
                }
            })
    }


    private fun callDepositAPI(jObj: JsonObject) {

        // jObj.remove("cash_no")

        System.out.println("Cash Deposit-->" + jObj.toString())
        var parts: MultipartBody.Part? = null
        // add dynamic amount
        if (jObj.get("upload_receipt").asString.isNotEmpty()) {
            // use the FileUtils to get the actual file by uri
            val file: File = File(jObj.get("upload_receipt").asString)
            Log.e("upload_receipt", file!!.absolutePath)
            if (file!!.exists()) {
                parts = Utils.prepareFilePart("upload_receipt", file)
            }
        }

        val map: HashMap<String, RequestBody> = HashMap()
        map["trip_id"] = RequestBody.create(
            MediaType.parse("text/plain"),
            mPreferenceManager!!.getString(Constants.TRIPID)
        )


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

        map["remark"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("remark").asString
        )
        map["deposit_amount"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("deposit_amount").asString
        )
        map["deposit_date"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("deposit_date").asString
        )
        map["agent_number"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("agent_number").asString
        )
        map["agent_name"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("agent_name").asString
        )
        map["registeres_name"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("registeres_name").asString
        )
        map["mobile_number"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("mobile_number").asString
        )
        map["mobile_line"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("mobile_line").asString
        )
        map["address"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("address").asString
        )
        map["branch"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("branch").asString
        )
        map["bank_name"] = RequestBody.create(
            MediaType.parse("text/plain"),
            jObj.get("bank_name").asString
        )

        map["deposit_type"] =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("deposit_type").asString)

        map["latitude"] =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)
        map["longitude"] =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("longitude").asString)
        map["latitude"] =
            RequestBody.create(MediaType.parse("text/plain"), jObj.get("latitude").asString)

        System.out.println("map" + map.toString())

        for ((key, requestBody) in map) {
            try {
                val buffer = okio.Buffer()
                requestBody.writeTo(buffer)
                Log.e("REQUEST_PARAM", "$key = ${buffer.readUtf8()}")
            } catch (e: Exception) {
                Log.e("REQUEST_PARAM", "$key = unable to read")
            }
        }

        ApiClient.getClient(this).postSaveDeposit(
            map,
            parts
        ).enqueue(object : Callback<JsonObject> {
            override fun onResponse(
                call: Call<JsonObject>,
                response: Response<JsonObject>
            ) {
                Log.e("Deposit response", response.body().toString())

                /* var mesg = response.body()!!.get("Message").asString
                 System.out.println("MSG--> "+mesg);*/
                //Toast.makeText(this@CashDepositActivity, mesg, Toast.LENGTH_SHORT).show()
                if (response.isSuccessful) {

                    if (response.body() != null) {
                        if (response.body()!!["API_Status"].asInt == 1) {
                            db!!.updateOrderTransaction(
                                jObj["cash_no"].asString, "1", ""
                            )
                            db!!.updateCashdPost(
                                jObj["cash_no"].asString, "1"
                            )
                        } else {
                            try {
                                // Fail to Post
                                Utils.logSyncData(
                                    this@SyncData,
                                    "CASH Request Failed: " + jObj.toString()
                                )
                                db!!.updateCashdPost(jObj["cash_no"].asString, "2")
                                db!!.updateOrderTransaction(
                                    jObj["cash_no"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            } catch (e: Exception) {
                                e.toString()
                            }
                        }
                    }
                }
                Constants.isCashDepositSync = false
                sendBroadcast(intent)

            }

            override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                Constants.isCashDepositSync = false
                sendBroadcast(intent)


            }
        })
    }

    private fun updateDailyRoutePlan(jObj: JsonObject) {
        Log.e("update route plan Body", jObj.toString())

        ApiClient.getClient(this)
            .updateDailyRoutePlan(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        Log.e("\"update route plan", response.body()!!.toString())

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {

                            } else {
                                // Fail to Post
                                try {
                                    /*Utils.logSyncData(
                                        this@SyncData,
                                        "update route Request Failed: " + jObj.toString()
                                    )*/
                                } catch (e: Exception) {

                                }


                            }
                        }
                    } else {
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "update route Request Failed: " + jObj.toString()
                            )

                            if (response.errorBody() != null) {

                            }
                        } catch (e: Exception) {

                        }

                    }
                    Constants.isUnloadRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post

                    try {
                        /* Utils.logSyncData(
                             this@SyncData,
                             "update route Request Failed: " + jObj.toString()
                         )*/
                        db!!.updateUnloadPost(jObj["unload_code"].asString, "2")
                        db!!.updateOrderTransaction(
                            jObj["unload_code"].asString,
                            "2",
                            "API Fail"
                        )
                    } catch (e: Exception) {

                    }

                    Constants.isUnloadRequestSync = false
                }

            })
    }

    private fun callPostVisitAPI(jObj: JsonObject) {
        Log.e("Visit Body shop", jObj.toString())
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
//                    if (response.isSuccessful) {
//                        if (response.body() != null) {
//                            Log.e("Visit Body", response.body().toString())
//                            var mVisitId = response.body()!!.get("Planing_id").asString
//                                db!!.updateVisitPost(
//                                    jObj["id"].asString, "1", mVisitId
//                                )
////                           if (response.body()!!["status"].asBoolean) {
////
//////                                var jData = response.body()!!["data"].asJsonObject
//////                                var mVisitId = jObj.get("id").asString
//////
//////                                db!!.updateVisitPost(
//////                                    jObj["visit_id"].asString, "1", mVisitId
//////                                )
////
////                            } else {
////                                // Fail to Post
//////                                db!!.updateVisitPost(jObj["visit_id"].asString, "2", "")
////                            }
//                        }
//                    } else {

                    if (response.isSuccessful) {
                        if (response.body() != null) {
                            Log.e("Visit Body", response.body().toString())
                            val planningIdElement =
                                response.body()!!.getAsJsonPrimitive("Planing_id")
                            if (planningIdElement != null && !planningIdElement.isJsonNull()) {
                                val mVisitId = planningIdElement.getAsString()
                                db!!.updateVisitPost(jObj["id"].asString, "1", mVisitId)
                            } else {
                                // Handle null or JsonNull Planing_id element
                            }
                        } else {
                            // Handle null response body
                        }
                    } else {
                        // Handle unsuccessful response


//                        db!!.updateVisitPost(jObj["visit_id"].asString, "2", "")


                        // }
                    }
                    Constants.isVisitSync = false
                    sendBroadcast(intent)

                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    Utils.logSyncData(this@SyncData, "Visit Request Failed: " + jObj.toString())

                    try {
                        db!!.updateVisitPost(jObj["id"].asString, "2", "")
                    } catch (e: Exception) {

                    }
                    Constants.isVisitSync = false
                    if (error.message != null) {

                    } else {

                    }
                }
            })
    }

    private fun callCustomerCollectionAPI(jObj: JsonObject) {
        Log.e("Collection Cust Body", jObj.toString())

        ApiClient.getClient(this)
            .postCustomerCollection(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCollectionTransaction(
                                    jObj["collection_number"].asString, "1", ""
                                )
                                db!!.updateCollectionPost(
                                    jObj["collection_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Collection Request Failed: " + jObj.toString()
                                    )

                                } catch (e: Exception) {

                                }
                                db!!.updateCollectionPost(
                                    jObj["collection_number"].asString,
                                    "2"
                                )
                                db!!.updateCollectionTransaction(
                                    jObj["collection_number"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )
                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Collection Request Failed: " + jObj.toString()
                            )


                        } catch (e: Exception) {

                        }

                        if (response.errorBody() != null) {
                            db!!.updateCollectionPost(jObj["collection_number"].asString, "2")
                            db!!.updateCollectionTransaction(
                                jObj["collection_number"].asString,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateCollectionPost(jObj["collection_number"].asString, "2")
                            db!!.updateCollectionTransaction(
                                jObj["collection_number"].asString,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isCollectionRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Collection Request Failed: " + jObj.toString()
                        )

                    } catch (e: Exception) {

                    }

                    db!!.updateCollectionPost(jObj["collection_number"].asString, "2")
                    db!!.updateCollectionTransaction(
                        jObj["collection_number"].asString,
                        "2",
                        "API Fail"
                    )
                    Constants.isCollectionRequestSync = false
                    sendBroadcast(intent)
                }
            })
    }

    private fun callCollectionAPI(jObj: JsonObject) {
        Log.e("Collection Body", jObj.toString())

        ApiClient.getClient(this)
            .postCollection(jObj)
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    if (response.isSuccessful) {

                        if (response.body() != null) {
                            if (response.body()!!["API_Status"].asInt == 1) {
                                db!!.updateCollectionTransaction(
                                    jObj["collection_number"].asString, "1", ""
                                )
                                db!!.updateCollectionPost(
                                    jObj["collection_number"].asString, "1"
                                )
                            } else {
                                // Fail to Post
                                try {
                                    Utils.logSyncData(
                                        this@SyncData,
                                        "Collection Request Failed: " + jObj.toString()
                                    )
                                } catch (e: Exception) {

                                }
                                db!!.updateCollectionPost(
                                    jObj["collection_number"].asString,
                                    "2"
                                )
                                db!!.updateCollectionTransaction(
                                    jObj["collection_number"].asString,
                                    "2",
                                    response.body()!!["Message"].asString
                                )

                            }
                        }
                    } else {
//                        Log.e("orderfail", response.errorBody()!!.string())
                        try {
                            Utils.logSyncData(
                                this@SyncData,
                                "Collection Request Failed: " + jObj.toString()
                            )

                        } catch (e: Exception) {

                        }

                        if (response.errorBody() != null) {
                            db!!.updateCollectionPost(jObj["collection_number"].asString, "2")
                            db!!.updateCollectionTransaction(
                                jObj["collection_number"].asString,
                                "2",
                                "API Error while validating"
                            )
                        } else {
                            // Fail to Post
                            db!!.updateCollectionPost(jObj["collection_number"].asString, "2")
                            db!!.updateCollectionTransaction(
                                jObj["collection_number"].asString,
                                "2",
                                "Error while validating"
                            )
                        }

                    }
                    Constants.isCollectionRequestSync = false
                    sendBroadcast(intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    try {
                        Utils.logSyncData(
                            this@SyncData,
                            "Collection Request Failed: " + jObj.toString()
                        )

                    } catch (e: Exception) {

                    }
                    db!!.updateCollectionPost(jObj["collection_number"].asString, "2")
                    db!!.updateCollectionTransaction(
                        jObj["collection_number"].asString,
                        "2",
                        "API Fail"
                    )
                    Constants.isCollectionRequestSync = false
                    sendBroadcast(intent)
                }
            })
    }

}