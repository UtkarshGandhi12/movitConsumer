package com.elitesoft.salessystem.activity

import DiscountData
import DiscountNewData
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityDownloadingBinding
import com.elitesoft.salessystem.directorRole.AdminDashboardActivity
import com.elitesoft.salessystem.merchandiser.MechandiserDashboardActivity
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DownloadingActivity : BaseActivity() {

    lateinit var binding: ActivityDownloadingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDownloadingBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setFullScreen()

        binding.avi.show()

        downloadData()

    }

    private fun downloadData() {

        if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
            getPaymentTermList()
        } else {
            if (db!!.getBrandCount()) {
                if (db!!.getItemCOunt()) {
                    if (db!!.getCustomerCount()) {
                        if (db!!.getPlanCustomerCount()) {
                            getDeliveryList()
                        } else {
                            getPlanCustomerList()
                        }
                    } else {

                        getCustomerList()
                    }
                } else {
                    getItemList()
                }
            } else {
                getBrandList()
            }
        }
    }

    private fun getBrandList() {

        var mURL = MyApplication.BRAND_LIST

        ApiClient.getClient(this).getBrandList(mURL).enqueue(object : Callback<BrandData> {
            override fun onResponse(
                call: Call<BrandData>,
                response: Response<BrandData>
            ) {
                if (response.isSuccessful) {

                    if (response.body()!!.status == 1) {
                        db!!.insertBrand(response.body()!!.data)
                    }
                }

                if (db!!.getItemCOunt()) {
                    if (db!!.getCustomerCount()) {
                        if (db!!.getPlanCustomerCount()) {
                            getDeliveryList()
                        } else {
                            getPlanCustomerList()
                        }
                    } else {
                        getCustomerList()
                    }
                } else {
                    getItemList()
                }
            }

            override fun onFailure(call: Call<BrandData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                if (db!!.getItemCOunt()) {
                    if (db!!.getCustomerCount()) {
                        if (db!!.getPlanCustomerCount()) {
                            getDeliveryList()
                        } else {
                            getPlanCustomerList()
                        }
                    } else {
                        getCustomerList()
                    }
                } else {
                    getItemList()
                }
            }
        })
    }

    private fun getItemList() {

        Log.e("API CALL", "Item Call")
        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)

        var mURL = MyApplication.ITEM_LIST + mROuteId

        ApiClient.getClient(this).getItemList(mURL).enqueue(object : Callback<ItemData> {
            override fun onResponse(
                call: Call<ItemData>,
                response: Response<ItemData>
            ) {
                if (response.isSuccessful) {
                    Log.e("API CALL", "Item res")
                    if (response.body()!!.status == 1) {
                        db!!.insertItem(response.body()!!.data)
                    }
                }

                if (db!!.getCustomerCount()) {
                    if (db!!.getPlanCustomerCount()) {
                        getDeliveryList()
                    } else {
                        getPlanCustomerList()
                    }
                } else {
                    getCustomerList()
                }
            }

            override fun onFailure(call: Call<ItemData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                if (db!!.getCustomerCount()) {
                    if (db!!.getPlanCustomerCount()) {
                        getDeliveryList()
                    } else {
                        getPlanCustomerList()
                    }
                } else {
                    getCustomerList()
                }
            }
        })
    }

    private fun getCustomerList() {

        Log.e("insertcustomer", "CUstomer Call")

        var mROuteId = mPreferenceManager!!.getUserId()
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)
        var mURL = MyApplication.ROUTE_CUSTOMER_LIST + mCustomerType + "/" + mROuteId

        try {

            ApiClient.getClient(this).getRouteCustomerList(mURL)
                .enqueue(object : Callback<CustomerData> {
                    override fun onResponse(
                        call: Call<CustomerData>, response: Response<CustomerData>
                    ) {

                        Log.e("counstomer_res", response.body().toString())
                        if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                            if (response.body() != null) {
                                if (response.isSuccessful) {
                                    Log.d("customerResponse", "onResponse: ${response.body()}")
                                    Log.e(
                                        "insertcustomer",
                                        response.body()
                                            .toString() + " " + mCustomerType + "/" + mROuteId
                                    )
                                    if (response.body()!!.status == 1) {
                                        db!!.insertCustomer(response.body()!!.data)

                                    }
                                }
                            }
                        }
                        if (db!!.getPlanCustomerCount()) {
                            getDeliveryList()
                        } else {
                            getPlanCustomerList()
                        }
                    }

                    override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                        //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                        if (db!!.getPlanCustomerCount()) {
                            getDeliveryList()
                        } else {
                            getPlanCustomerList()
                        }
                    }
                })

        } catch (e: Exception) {
            Log.e("counstomer_e", e.toString())

        }

    }

    private fun getPlanCustomerList() {

        Log.e("plancustomer", "CUstomer Call")

        var mROuteId = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)
        var mSalesManId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        var mURL = MyApplication.ROUTE_PLAN_CUSTOMER_LIST + mROuteId + "/" + mSalesManId

        ApiClient.getClient(this).getRouteCustomerList(mURL)
            .enqueue(object : Callback<CustomerData> {
                override fun onResponse(
                    call: Call<CustomerData>,
                    response: Response<CustomerData>
                ) {
                    if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        if (response.isSuccessful) {

                            if (response.body()!!.status == 1) {
                                db!!.insertPlanCustomer(response.body()!!.data)
                            }
                        }
                    }

                    getDeliveryList()
                }

                override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getDeliveryList()
                }
            })
    }

    private fun getDeliveryList() {

        Log.e("API CALL", "Delivery Call")

        var mROuteId = mPreferenceManager!!.getUserId()

        var mURL = MyApplication.DELIVERY_LIST + mROuteId

        ApiClient.getClient(this).getDeliveryList(mURL)
            .enqueue(object : Callback<DeliveryData> {
                override fun onResponse(
                    call: Call<DeliveryData>,
                    response: Response<DeliveryData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Delivery res")
                        if (response.body()!!.status == 1) {
                            db!!.insertDelivery(response.body()!!.data)
                        }
                    }

                    if (db!!.getReasonCount()) {
                        getExpenseTypeList()
                    } else {
                        getReasonList()
                    }
                }

                override fun onFailure(call: Call<DeliveryData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    if (db!!.getReasonCount()) {
                        getExpenseTypeList()
                    } else {
                        getReasonList()
                    }
                }
            })
    }

    private fun getReasonList() {

        Log.e("API CALL", "RReason Call")

        var mURL = MyApplication.REASON_LIST

        ApiClient.getClient(this).getReasonList(mURL)
            .enqueue(object : Callback<ReasonData> {
                override fun onResponse(
                    call: Call<ReasonData>,
                    response: Response<ReasonData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RReason res")

                        if (response.body()!!.status == "1") {
                            db!!.insertReason(response.body()!!.data)
                        }
                    }

                    getShopCloseReasonList()
                }

                override fun onFailure(call: Call<ReasonData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getShopCloseReasonList()
                }
            })
    }

    private fun getShopCloseReasonList() {

        Log.e("API CALL", "ShopResaon Call")

        var mURL = MyApplication.SHOP_CLOSE_REASON_LIST

        ApiClient.getClient(this).getShopCloseReasonList(mURL)
            .enqueue(object : Callback<ShopCloseReasonData> {
                override fun onResponse(
                    call: Call<ShopCloseReasonData>,
                    response: Response<ShopCloseReasonData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "ShopClose res")

                        if (response.body()!!.status == true) {
                            db!!.insertShopReason(response.body()!!.data)
                        }
                    }

                    getExpenseTypeList()
                }

                override fun onFailure(call: Call<ShopCloseReasonData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getExpenseTypeList()
                }
            })
    }

    private fun getExpenseTypeList() {

        Log.e("API CALL", "ExpenceType Call")

        var mURL = MyApplication.EXPENSETYPE_LIST

        ApiClient.getClient(this).getExpenseTypeList(mURL)
            .enqueue(object : Callback<ExpenceTypeData> {
                override fun onResponse(
                    call: Call<ExpenceTypeData>,
                    response: Response<ExpenceTypeData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "ExpenceType res")
                        if (response.body()!!.status == "1") {
                            db!!.insertExpenseType(response.body()!!.data)
                        }
                    }

                    getOutstandingList()
                }

                override fun onFailure(call: Call<ExpenceTypeData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getOutstandingList()
                }
            })
    }

    private fun getOutstandingList() {

        Log.e("API CALL", "Outstanding Call")

        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
//        var mCustomer = db!!.getCustomerIdForOrder("mCustomerId")
//
//        var customerId = mCustomer!!.toString()

        var mURL = MyApplication.OUTSTANDING_LIST + mSalesmanId

        ApiClient.getClient(this).getOutstandingList(mURL)
            .enqueue(object : Callback<OutstandingData> {
                override fun onResponse(
                    call: Call<OutstandingData>,
                    response: Response<OutstandingData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", Gson().toJson(response.body()!!))
                        if (response.body()!!.status == 1) {
                            db!!.insertOutstanding(response.body()!!.data)
                        }
                    }

                    getSurveyList()
                }

                override fun onFailure(call: Call<OutstandingData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getSurveyList()
                }
            })
    }

    private fun getSurveyList() {

        Log.e("API CALL", "Survey Call")

        var mURL = MyApplication.SURVEY_LIST

        ApiClient.getClient(this).getSurveyList(mURL)
            .enqueue(object : Callback<SurveyData> {
                override fun onResponse(
                    call: Call<SurveyData>,
                    response: Response<SurveyData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL survet", Gson().toJson(response))
                        if (response.body()!!.status == 1) {
                            db!!.insertSurvey(response.body()!!.data)
                        }
                    }

                    getDiscountList()
                }

                override fun onFailure(call: Call<SurveyData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getDiscountList()
                }
            })
    }

    private fun getDiscountList() {

        Log.e("API CALL", "Discount Call")


        var mWarehouse_id = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mCountry_id = mPreferenceManager!!.getUserInfo()!!.data.country_id
        var mURL = MyApplication.DISCOUNT_LIST + mCountry_id

        ApiClient.getClient(this).getDiscountList(mURL).enqueue(object : Callback<DiscountData> {
            override fun onResponse(
                call: Call<DiscountData>,
                response: Response<DiscountData>
            ) {
                if (response.isSuccessful) {
                    Log.e("API CALL", Gson().toJson(response.body()!!.Result))
                    if (response.body()!!.API_Status == 1) {
                        if (mWarehouse_id == "25") {

                        } else {
                            db!!.insertDiscount(response.body()!!.Result)
                        }
                    }
                }

                getDiscountListNew()
            }

            override fun onFailure(call: Call<DiscountData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                getDiscountListNew()
            }
        })
    }

    private fun getDiscountListNew() {

        Log.e("API CALL", "Discount Call")

        var mWarehouse_id = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.DISCOUNT_LIST_CATEGORY_WISE

        ApiClient.getClient(this).getDiscountCategoryList(mURL).enqueue(object : Callback<DiscountNewData> {
            override fun onResponse(
                call: Call<DiscountNewData>,
                response: Response<DiscountNewData>
            ) {
                if (response.isSuccessful) {
                    Log.e("API CALL DiscountNewData", Gson().toJson(response.body()!!.Result))
                    if (response.body()!!.status == true) {
                        if (mWarehouse_id == "25") {

                        } else {
                            db!!.insertDiscountCategory(response.body()!!.Result)
                        }
                    }
                }

                getPendingCustomerList()
            }

            override fun onFailure(call: Call<DiscountNewData>, error: Throwable) {
               // Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                System.out.println("dis->"+error.toString())
                getPendingCustomerList()
            }
        })
    }

    private fun getPendingCustomerList() {

        var mROuteId = mPreferenceManager!!.getUserId()
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)

        var mURL = MyApplication.PENDING_CUSTOMER_DETAILS + mCustomerType + "/" + mROuteId

        ApiClient.getClient(this).getRouteCustomerList(mURL)
            .enqueue(object : Callback<CustomerData> {
                override fun onResponse(
                    call: Call<CustomerData>,
                    response: Response<CustomerData>
                ) {
                    if (response.isSuccessful) {
                        Log.e(
                            "coustomerdetaisl",
                            response.body().toString() + " " + mCustomerType + "/" + mROuteId
                        )
                        if (response.body()!!.status == 1) {
                            db!!.insertPendingCustomerNoDuplicate(response.body()!!.data)
                        }
                    }

                    getNewPrice()
                }

                override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getNewPrice()
                }
            })
    }

    private fun getNewPrice() {


        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)

        var mURL = MyApplication.NEW_PRICE + mROuteId
        Log.e("API CALL", mURL)
        ApiClient.getClient(this).getNewPrices(mURL)
            .enqueue(object : Callback<NewPriceModel> {
//                override fun onResponse(
//                    call: Call<NewPriceModel>,
//                    response: Response<NewPriceModel>
//                ) {
//                    if (response.isSuccessful) {
//
//
//                        if (response.body()!!.Result[0].route_id.contains(mROuteId) &&
//                            response.body()!!.Result[0].region_id.contains(userInfo!!.data.region_id.toString()) &&
//                            response.body()!!.Result[0].sub_region_id.contains(userInfo!!.data.sub_region_id.toString())) {
//                            Log.e("API CALL", Gson().toJson(response.body()))
//                            db!!.insertNewPrice(response.body()!!.Result[0].material)
//                        }
//                    }
//
//                    getPaymentTermList()
//                }

                override fun onResponse(
                    call: Call<NewPriceModel>,
                    response: Response<NewPriceModel>
                ) {
                    if (response.isSuccessful) {
                        val result = response.body()?.Result
                        if (result != null && result.isNotEmpty()) {
                            val firstResult = result[0]
                            if (firstResult.route_id.contains(mROuteId) &&
                                firstResult.region_id.contains(
                                    mPreferenceManager!!.getString(
                                        Constants.REGIONID
                                    )
                                ) &&
                                firstResult.sub_region_id.contains(
                                    mPreferenceManager!!.getString(
                                        Constants.SUB_REGIONID
                                    )
                                )
                            ) {
                                Log.e("API CALL", Gson().toJson(response.body()))
                                db!!.insertNewPrice(firstResult.material, firstResult)
                            }
                        }
                    }
                    getPaymentTermList()
                }


                override fun onFailure(call: Call<NewPriceModel>, error: Throwable) {
//                    Toast.makeText(applicationContext, ""+call.toString()+" "+error.toString(), Toast.LENGTH_SHORT).show()
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getPaymentTermList()
                }
            })
    }

    private fun getPaymentTermList() {

//        Log.e("APICALL", "PAYMENTTERM_LIST Call")

        var mURL = MyApplication.PAYMENTTERM_LIST

        ApiClient.getClient(this).getPaymentTermList(mURL)
            .enqueue(object : Callback<PaymentTermData> {
                override fun onResponse(
                    call: Call<PaymentTermData>,
                    response: Response<PaymentTermData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertPymentTerm(response.body()!!.data)
                        }
                    }
                    if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        getEDSWarehouse()
                    } else {
                        getTredingList()
                    }
                }

                override fun onFailure(call: Call<PaymentTermData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")


                    if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        getEDSWarehouse()
                    } else {

                        getTredingList()
                    }
                }
            })
    }

    private fun getEDSWarehouse() {

        Log.e("API CALL", "EDSWAREHOUSE Call")
        var mRouteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        var mURL = MyApplication.EDS_WAREHOUSE

        ApiClient.getClient(this).getEDSWarehouse(mURL)
            .enqueue(object : Callback<WarehouseData> {
                override fun onResponse(
                    call: Call<WarehouseData>,
                    response: Response<WarehouseData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertEDSWarehouseData(response.body()!!.data)
                        }
                    }

                    getEDSRoute()
                }

                override fun onFailure(call: Call<WarehouseData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")


                    getEDSRoute()
                }
            })
    }

    private fun getEDSRoute() {

        Log.e("API CALL", "EDS Route Call")
        var mRouteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        var mURL = MyApplication.EDS_ROUTE_LIST

        ApiClient.getClient(this).getEDSRoute(mURL)
            .enqueue(object : Callback<EDSRouteData> {
                override fun onResponse(
                    call: Call<EDSRouteData>,
                    response: Response<EDSRouteData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertEDSRouteData(response.body()!!.data)
                        }
                    }

                    getEDSTreding()
                }

                override fun onFailure(call: Call<EDSRouteData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    getEDSTreding()
                }
            })
    }

    private fun getEDSTreding() {

        Log.e("API CALL", "EDS Treding Call")
        var mRouteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        var mURL = MyApplication.EDS_TRADING_LIST

        ApiClient.getClient(this).getEDSTrading(mURL)
            .enqueue(object : Callback<EDSTredingData> {
                override fun onResponse(
                    call: Call<EDSTredingData>,
                    response: Response<EDSTredingData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertEDSTredingData(response.body()!!.data)
                        }
                    }

                    getLanguageList()
                }

                override fun onFailure(call: Call<EDSTredingData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")


                    getLanguageList()
                }
            })
    }

    private fun getTredingList() {

        Log.e("API CALL", "Treding Call")
        var mRouteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)
        var mURL = MyApplication.TREDING_LIST + "/" + mSalesmanId

        ApiClient.getClient(this).getTredingList(mURL)
            .enqueue(object : Callback<TredingData> {
                override fun onResponse(
                    call: Call<TredingData>,
                    response: Response<TredingData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertTredingData(response.body()!!.data)
                        }
                    }

                    getLanguageList()
                }

                override fun onFailure(call: Call<TredingData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")


                    getLanguageList()
                }
            })
    }

    private fun getLanguageList() {

        Log.e("API CALL", "Language Call")
        var mCountryId = mPreferenceManager!!.getUserInfo()!!.data.country_id

        var mURL = MyApplication.LANGUAGE_LIST + "/" + mCountryId
        System.out.println("language->"+mURL)

        ApiClient.getClient(this).getLanguageList(mURL)
            .enqueue(object : Callback<LanguageData> {
                override fun onResponse(
                    call: Call<LanguageData>,
                    response: Response<LanguageData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertLanguageData(response.body()!!.data)
                        }
                    }


                    getCategoryList()
                }

                override fun onFailure(call: Call<LanguageData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")


                    getCategoryList()
                }
            })
    }

    private fun getCategoryList() {

        Log.e("API CALL", "Category Call")

        var mCustomerType = mPreferenceManager!!.getUserInfo()!!.data.customer_type.toString()
        var mURL = MyApplication.CATEGORY_LIST + "/" + mCustomerType
        System.out.println("CatURL--> " + mURL)

        ApiClient.getClient(this).getCategoryList(mURL)
            .enqueue(object : Callback<CategoryData> {
                override fun onResponse(
                    call: Call<CategoryData>,
                    response: Response<CategoryData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertCategoryData(response.body()!!.data)
                        }
                    }



                    getSubCategoryList()
                }

                override fun onFailure(call: Call<CategoryData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")


                    getSubCategoryList()
                }
            })
    }

    private fun getSubCategoryList() {

        Log.e("API CALL", "Sub Category Call")

        var mURL = MyApplication.SUB_CATEGORY_LIST

        ApiClient.getClient(this).getSubCategoryList(mURL)
            .enqueue(object : Callback<SubCategoryData> {
                override fun onResponse(
                    call: Call<SubCategoryData>,
                    response: Response<SubCategoryData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertSubCategoryData(response.body()!!.data)
                        }
                    }
                   /* if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        getBankList()
                    } else {
                        getEDSInfo()
                    }*/
                    getEDSInfo()
                }

                override fun onFailure(call: Call<SubCategoryData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                   /* if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        getBankList()
                    } else {
                        launchScreen()
                    }*/
                    getEDSInfo()
                }
            })
    }

    private fun getEDSInfo() {

        Log.e("API CALL", "Sub Category Call")

        var mURL = MyApplication.EDS_INFORMATION_VALIDATION

        ApiClient.getClient(this).getEDSInfo(mURL)
            .enqueue(object : Callback<EdsInfoData> {
                override fun onResponse(
                    call: Call<EdsInfoData>,
                    response: Response<EdsInfoData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "success") {
                            db!!.insertEDSInfo(response.body()!!.data)
                        }
                    }
                    if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        getBankList()
                    } else {
                        launchScreen()
                    }
                }

                override fun onFailure(call: Call<EdsInfoData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    if (!mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                        getBankList()
                    } else {
                        launchScreen()
                    }
                }
            })
    }

    private fun getBankList() {

        Log.e("API CALL", "Bank Call")

        /*  var mURL = MyApplication.BANK_LIST*/
        var mWarehouseId = mPreferenceManager!!.getString(Constants.WAREHOUSE_ID)
        var mURL = MyApplication.GET_BANK_DETAILS + mWarehouseId

        ApiClient.getClient(this).getBankList(mURL)
            .enqueue(object : Callback<BankData> {
                override fun onResponse(
                    call: Call<BankData>,
                    response: Response<BankData>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()!!.status == "1") {
                            db!!.insertBankData(response.body()!!.data)
                        }
                    }
                    // getTotalSales()
                    getRouteList()

                }

                override fun onFailure(call: Call<BankData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    // getTotalSales()
                    getRouteList()

                }
            })
    }

    private fun getTotalSales() {

        Log.e("API CALL", "TotalSales Call")

        var mURL = MyApplication.ROUTE_TOTAL_SALE

        ApiClient.getClient(this).getTotalSales(mURL)
            .enqueue(object : Callback<TotalSalesData> {
                override fun onResponse(
                    call: Call<TotalSalesData>,
                    response: Response<TotalSalesData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Total res")

                        if (response.body()!!.status == 1) {

                            db!!.insertTotalSaleRouteWise(
                                response.body()!!.data,
                                response.body()!!.final_Total
                            )

                        }
                    }
                    getDailyGraph()

                }

                override fun onFailure(call: Call<TotalSalesData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getDailyGraph()
                }
            })
    }

    private fun getDailyGraph() {

        Log.e("API CALL", "DAILY Call")

        var mURL = MyApplication.SALES_GRAPH_DAILY

        ApiClient.getClient(this).getDailyGrpahList(mURL)
            .enqueue(object : Callback<SalesGraphDailyData> {
                override fun onResponse(
                    call: Call<SalesGraphDailyData>,
                    response: Response<SalesGraphDailyData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Graph res")

                        if (response.body()!!.status == 1) {

                            db!!.insertGraphDailyType(
                                response.body()!!.hour,
                                response.body()!!.data,
                                response.body()!!.sale_total
                            )

                        }
                    }
                    getWeeklyGraph()

                }

                override fun onFailure(call: Call<SalesGraphDailyData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getWeeklyGraph()
                }
            })
    }

    private fun getWeeklyGraph() {

        Log.e("API CALL", "WEEK Call")

        var mURL = MyApplication.SALES_GRAPH_LIST

        ApiClient.getClient(this).getWeeklyGrpahList(mURL)
            .enqueue(object : Callback<SalesGraphData> {
                override fun onResponse(
                    call: Call<SalesGraphData>,
                    response: Response<SalesGraphData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Graph res")

                        if (response.body()!!.status == 1) {

                            db!!.insertGraphWeeklyType(
                                response.body()!!.day,
                                response.body()!!.data,
                                response.body()!!.sale_total
                            )

                        }
                    }
                    getMonthGraph()

                }

                override fun onFailure(call: Call<SalesGraphData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getMonthGraph()
                }
            })
    }

    private fun getMonthGraph() {

        Log.e("API CALL", "GRAPH Call")

        var mURL = MyApplication.SALES_GRAPH_MONTHLY

        ApiClient.getClient(this).getMonthGrpahList(mURL)
            .enqueue(object : Callback<SalesGraphMonthData> {
                override fun onResponse(
                    call: Call<SalesGraphMonthData>,
                    response: Response<SalesGraphMonthData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Graph res")
                        if (response.body()!!.status == 1) {
                            db!!.insertGraphMonthlyType(
                                response.body()!!.month,
                                response.body()!!.data,
                                response.body()!!.sale_total
                            )

                        }

                    }
                    getRouteList()
                }

                override fun onFailure(call: Call<SalesGraphMonthData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteList()
                }
            })
    }


    private fun getRouteDailyGraph() {

        Log.e("API CALL", "RDAILY Call")

        var mURL = MyApplication.SALES_ROUTE_GRAPH_DAILY

        ApiClient.getClient(this).getRouteDailyGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphDailyData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphDailyData>,
                    response: Response<OrderRouteGraphDailyData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RoutedGraph rs")

                        if (response.body()!!.status == 1) {

                            db!!.insertRouteGraphDaily(
                                response.body()!!.hour,
                                response.body()!!.data,
                                response.body()!!.weeklydata
                            )

                        }
                    }
                    getRouteWeekGraph()

                }

                override fun onFailure(call: Call<OrderRouteGraphDailyData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteWeekGraph()
                }
            })
    }


    //

    private fun getRouteWeekGraph() {

        Log.e("API CALL", "RWeek Call")

        var mURL = MyApplication.ORDER_ROUTE_GRAPH_WEEKLY

        ApiClient.getClient(this).getRouteWeekGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphWeekData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphWeekData>,
                    response: Response<OrderRouteGraphWeekData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "OrderWeek rs")

                        if (response.body()!!.status == 1) {

                            db!!.insertRouteGraphWeek(
                                response.body()!!.day,
                                response.body()!!.data,
                                response.body()!!.weeklydata
                            )

                        }
                    }
                    getRouteMonthGraph()

                }

                override fun onFailure(call: Call<OrderRouteGraphWeekData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getRouteMonthGraph()
                }
            })
    }


    private fun getRouteMonthGraph() {

        Log.e("API CALL", "RMonth Call")

        var mURL = MyApplication.ORDER_ROUTE_GRAPH_MONTHLY

        ApiClient.getClient(this).getRouteMonthGrpahList(mURL)
            .enqueue(object : Callback<OrderRouteGraphMonthData> {
                override fun onResponse(
                    call: Call<OrderRouteGraphMonthData>,
                    response: Response<OrderRouteGraphMonthData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "OrderMonth rs")

                        if (response.body()!!.status == 1) {
                            db!!.insertRouteGraphMonth(
                                response.body()!!.month,
                                response.body()!!.data,
                                response.body()!!.weeklydata
                            )

                        }
                    }
                    getTotalOrder()

                }

                override fun onFailure(call: Call<OrderRouteGraphMonthData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getTotalOrder()
                }
            })
    }

    private fun getTotalOrder() {

        Log.e("API CALL", "TotalOrder Call")

        var mURL = MyApplication.ROUTE_TOTAL_ORDER

        ApiClient.getClient(this).getTotalOrder(mURL)
            .enqueue(object : Callback<TotalOrderData> {
                override fun onResponse(
                    call: Call<TotalOrderData>,
                    response: Response<TotalOrderData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "Order res")

                        if (response.body()!!.status == 1) {

                            db!!.insertTotalOrderRouteWise(
                                response.body()!!.data,
                                response.body()!!.final_Total
                            )

                        }
                    }
                    callDeliveryStock()

                }

                override fun onFailure(call: Call<TotalOrderData>, error: Throwable) {
                    //  Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    callDeliveryStock()
                }
            })
    }

    private fun getRouteList() {

        Log.e("API CALL", "Route List Call")
        userInfo = mPreferenceManager!!.getUserInfo()

        var mURL = MyApplication.GRAPH_ROUTE_LIST

        ApiClient.getClient(this).getRouteListData(mURL)
            .enqueue(object : Callback<RouteListData> {
                override fun onResponse(
                    call: Call<RouteListData>,
                    response: Response<RouteListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RouteList res")
                        if (response.body()!!.status == 1) {
                            db!!.insertRouteList(response.body()!!.data)

                        }

                    }
                    //getRouteDailyGraph()
                    callDeliveryStock()
                }

                override fun onFailure(call: Call<RouteListData>, error: Throwable) {
                    // Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    //getRouteDailyGraph()
                    callDeliveryStock()
                }
            })
    }

    private fun callDeliveryStock() {
        var mSalesmanId = mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        val jObj = JsonObject()

        jObj.addProperty("salesman", mSalesmanId.toString())
        System.out.println("Growth-->" + jObj.toString())


        ApiClient.getClient(this)
            .getDeliveryStock(jObj)
            .enqueue(object :
                Callback<DeliveryStockData> {
                override fun onResponse(
                    call: Call<DeliveryStockData>,
                    response: Response<DeliveryStockData>
                ) {
                    if (response.isSuccessful) {
                        Log.d("responseBodyss", "onResponse: ${response.body()}")
                        db!!.insertDeliveryStockItem(response.body()!!.data)


                    }

                    getComplaintCall()
                }

                override fun onFailure(call: Call<DeliveryStockData>, error: Throwable) {
                    // Fail to Post

                    getComplaintCall()

                }
            })
    }

    private fun getComplaintCall() {

        Log.e("API CALL", "Complaint Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.COMPLAINT_LIST

        ApiClient.getClient(this).getComplaintData(mURL)
            .enqueue(object : Callback<ComplaintData> {
                override fun onResponse(
                    call: Call<ComplaintData>,
                    response: Response<ComplaintData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Complaint CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertComplaintList(response.body()!!.data)

                        }

                    }
                    getComplaintTypeCall()
                }

                override fun onFailure(call: Call<ComplaintData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getComplaintTypeCall()
                }
            })
    }

    private fun getComplaintTypeCall() {

        Log.e("API CALL", "ComplaintType Call")

        var mURL = MyApplication.COMPLAINT_TYPE

        ApiClient.getClient(this).getComplaintTypeData(mURL)
            .enqueue(object : Callback<ComplaintTypeData> {
                override fun onResponse(
                    call: Call<ComplaintTypeData>,
                    response: Response<ComplaintTypeData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Complaint CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertComplaintType(response.body()!!.data)

                        }

                    }
                    getPaymentCollection()
                }

                override fun onFailure(call: Call<ComplaintTypeData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getPaymentCollection()
                }
            })
    }


    private fun getPaymentCollection() {

        Log.e("API CALL", "PaymentCollection Call")

        var mURL = MyApplication.PAYMENT_COLLECTION + userInfo!!.data.route_id

        ApiClient.getClient(this).getPaymentCollection(mURL)
            .enqueue(object : Callback<PaymentCollectionData> {
                override fun onResponse(
                    call: Call<PaymentCollectionData>,
                    response: Response<PaymentCollectionData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("PayColl CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertPaymentCollection(response.body()!!.data)

                        }

                    }
                    getCashDepositList()

                }

                override fun onFailure(call: Call<PaymentCollectionData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getCashDepositList()
                }
            })
    }


    private fun getCashDepositList() {

        Log.e("API CALL", "Cash Call")

        var mURL =
            MyApplication.CASHDEPOSIT_LIST + mPreferenceManager!!.getString(Constants.TRIPID)


        ApiClient.getClient(this).getCashDepositList(mURL)
            .enqueue(object : Callback<CashDepositData> {
                override fun onResponse(
                    call: Call<CashDepositData>,
                    response: Response<CashDepositData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("PayColl CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertCashDepositList(response.body()!!.data)

                        }

                    }
                   // getReturnAgainstInvoiceCall()
                    launchScreen()

                }

                override fun onFailure(call: Call<CashDepositData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                   // getReturnAgainstInvoiceCall()
                    launchScreen()
                }
            })
    }

    private fun getReturnAgainstInvoiceCall() {
        var list: JsonArray = JsonArray()
        list.add(userInfo!!.data.route_id)
        Log.e("API CALL", "ReturnAgainst Call")
        val jObj = JsonObject()
        jObj.add("route", list)
        jObj.addProperty("page_limit", "10")
        jObj.addProperty("page", "1")

        System.out.println("pp-->"+jObj.toString())

        ApiClient.getClient(this).getReturnAgainstInvoice(jObj)
            .enqueue(object : Callback<ReturnAgainsInvoiceData> {
                override fun onResponse(
                    call: Call<ReturnAgainsInvoiceData>,
                    response: Response<ReturnAgainsInvoiceData>
                ) {
                    System.out.println("pp-->"+response.body())
                    if (response.isSuccessful) {
                        Log.e("Return CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertReturnAgainstInvoice(response.body()!!.data)

                        }

                    }
                    launchScreen()
                }

                override fun onFailure(call: Call<ReturnAgainsInvoiceData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    launchScreen()
                }
            })
    }

    private fun getShelfDisplay() {

        Log.e("API CALL", "DistributionData Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.SHELF_DISPLAY_DETAILS + userInfo!!.data.salesman_id

        ApiClient.getClient(this).getShelfDisplayData(mURL)
            .enqueue(object : Callback<DistributionData> {
                override fun onResponse(
                    call: Call<DistributionData>,
                    response: Response<DistributionData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "DistributionData res")
                        if (response.body()!!.status == 1) {
                            db!!.insertDistribution(response.body()!!.data)

                        }

                    }
                    getShelfDisplayItem()
                    // getShelfDisplayItem()
                }

                override fun onFailure(call: Call<DistributionData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    //  getShelfDisplayItem()
                    getShelfDisplayItem()
                }
            })
    }

    private fun getShelfDisplayItem() {

        Log.e("API CALL", "DistributionItem Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.SHELF_DISPLAY_DATA + userInfo!!.data.salesman_id

        ApiClient.getClient(this).getShelfDisplayItemData(mURL)
            .enqueue(object : Callback<DistributionItemData> {
                override fun onResponse(
                    call: Call<DistributionItemData>,
                    response: Response<DistributionItemData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "DistributionItem res")
                        if (response.body()!!.status == 1) {
                            db!!.insertItemDistribution(response.body()!!.data)

                        }

                    }
                    getTaskList()
                }

                override fun onFailure(call: Call<DistributionItemData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getTaskList()
                }
            })
    }


    private fun getTaskList() {

        Log.e("API CALL", "TaskList Call")
        userInfo = mPreferenceManager!!.getUserInfo()

        var mURL = MyApplication.MARCHNTIZER_TASK_LIST + userInfo!!.data.salesman_id

        ApiClient.getClient(this).getTaskListData(mURL)
            .enqueue(object : Callback<TaskListData> {
                override fun onResponse(
                    call: Call<TaskListData>,
                    response: Response<TaskListData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "TaskList res")
                        if (response.body()!!.status == 1) {
                            db!!.insertTaskList(response.body()!!.data)

                        }

                    }
                    getAssignTaskList()
                }

                override fun onFailure(call: Call<TaskListData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getAssignTaskList()
                }
            })
    }

    private fun getAssignTaskList() {

        Log.e("API CALL", "AssignTask Call")
        userInfo = mPreferenceManager!!.getUserInfo()

        var mURL = MyApplication.MARCHNTIZER_ASSIGN_TASK_LIST + userInfo!!.data.salesman_id

        ApiClient.getClient(this).getAssignTaskListData(mURL)
            .enqueue(object : Callback<TaskListDateWiseData> {
                override fun onResponse(
                    call: Call<TaskListDateWiseData>,
                    response: Response<TaskListDateWiseData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Assign API CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertAssignTaskList(listOf(response.body()!!.data))

                        }

                    }
                    getPlanogramList()
                }

                override fun onFailure(call: Call<TaskListDateWiseData>, error: Throwable) {
                    Log.e("Assign API CALL", error.message.toString())
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    getPlanogramList()
                }
            })
    }


    private fun getPlanogramList() {

        Log.e("API CALL", "Plan Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.MARCHNTIZER_PLANOGRAM_LIST + userInfo!!.data.salesman_id

        ApiClient.getClient(this).getPlanogramData(mURL)
            .enqueue(object : Callback<PlanogramData> {
                override fun onResponse(
                    call: Call<PlanogramData>,
                    response: Response<PlanogramData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Plan CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.insertPlanogramList(response.body()!!.data)

                        }

                    }
                    MarchandizinglaunchScreen()
                }

                override fun onFailure(call: Call<PlanogramData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    MarchandizinglaunchScreen()
                }
            })
    }

    private fun launchScreen() {
        userInfo = mPreferenceManager!!.getUserInfo()
        if (userInfo!!.data.salesman_type_id.equals("3")) {
            getShelfDisplay()
        } else {
            Handler().postDelayed({
                if (userInfo!!.data.salesman_type_id.equals("26")) {
                    startActivity(
                        Intent(
                            this@DownloadingActivity,
                            AdminDashboardActivity::class.java
                        ).apply {
                            this.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                } else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                    startActivity(
                        Intent(
                            this@DownloadingActivity,
                            EdsCustomerActivity::class.java
                        ).apply {
                            this.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                } else {
                    startActivity(
                        Intent(
                            this@DownloadingActivity,
                            DashboardActivity::class.java
                        ).apply {
                            this.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                }


            }, 1000)
        }

    }

    private fun MarchandizinglaunchScreen() {
        Handler().postDelayed({
            startActivity(
                Intent(
                    this@DownloadingActivity,
                    MechandiserDashboardActivity::class.java
                ).apply {
                    this.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })


        }, 1000)
    }
}