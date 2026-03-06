package com.elitesoft.salessystem.restAPI

import DiscountData
import DiscountNewData
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.model.*
import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

interface ApiInterface {

    @GET
    fun getAPICall(@Url url: String?): Call<JsonObject?>?

    @GET
    fun getLoginAPI(@Url url: String?): Call<UserData>

    @GET
    fun getBrandList(@Url url: String?): Call<BrandData>

    @GET
    fun getItemList(@Url url: String?): Call<ItemData>


    @GET
    fun getTotalSales(@Url url: String?): Call<TotalSalesData>

    @GET
    fun getTotalOrder(@Url url: String?): Call<TotalOrderData>

    @GET
    fun getDailyGrpahList(@Url url: String?): Call<SalesGraphDailyData>

    @GET
    fun getRouteDailyGrpahList(@Url url: String?): Call<OrderRouteGraphDailyData>

    @GET
    fun getRouteWeekGrpahList(@Url url: String?): Call<OrderRouteGraphWeekData>

    @GET
    fun getRouteMonthGrpahList(@Url url: String?): Call<OrderRouteGraphMonthData>

    @GET
    fun getWeeklyGrpahList(@Url url: String?): Call<SalesGraphData>

    @GET
    fun getMonthGrpahList(@Url url: String?): Call<SalesGraphMonthData>

    @GET
    fun getShelfDisplayData(@Url url: String?): Call<DistributionData>

    @GET
    fun getShelfDisplayItemData(@Url url: String?): Call<DistributionItemData>

    @GET
    fun getTaskListData(@Url url: String?): Call<TaskListData>

    @GET
    fun getRouteListData(@Url url: String?): Call<RouteListData>

    @GET
    fun getRigionListData(@Url url: String?): Call<RigionListData>

    @GET
    fun getAssignTaskListData(@Url url: String?): Call<TaskListDateWiseData>

    @GET
    fun getPlanogramData(@Url url: String?): Call<PlanogramData>

    @GET
    fun getComplaintData(@Url url: String?): Call<ComplaintData>

    @GET
    fun getComplaintTypeData(@Url url: String?): Call<ComplaintTypeData>

    @GET
    fun getPaymentCollection(@Url url: String?): Call<PaymentCollectionData>

    @GET
    fun getCashDepositList(@Url url: String?): Call<CashDepositData>

    @GET
    fun getDiscountList(@Url url: String?): Call<DiscountData>

    @GET
    fun getDiscountCategoryList(@Url url: String?): Call<DiscountNewData>

    @GET
    fun getRouteCustomerList(@Url url: String?): Call<CustomerData>

    @GET
    fun getRouteCollectionList(@Url url: String?): Call<RouteCollectionResponse>

    @GET
    fun getRouteCollectionDetails(@Url url: String?): Call<CollectionReportDetailData>

    @GET
    fun getSalesmanROuteList(@Url url: String?): Call<RouteData>

    @GET
    fun getBankList(@Url url: String?): Call<BankData>

    @GET
    fun getNewPrices(@Url url: String?): Call<NewPriceModel>

    @GET
    fun getVersion(@Url url: String?): Call<CheckVersionData>

    @GET
    fun getDeliveryList(@Url url: String?): Call<DeliveryData>

    @GET
    fun getGenerateOTP(@Url url: String?): Call<JsonObject>


    @GET
    fun getLoadList(@Url url: String?): Call<LoadData>

    @GET
    fun getOrderList(@Url url: String?): Call<OrderDetails>

    @GET
    fun getBankDetails(@Url url: String?): Call<BankDetails>

    @GET
    fun getReasonList(@Url url: String?): Call<ReasonData>

    @GET
    fun getShopCloseReasonList(@Url url: String?): Call<ShopCloseReasonData>

    @GET
    fun getLogout(@Url url: String?): Call<JsonObject>

    @GET
    fun getExpenseTypeList(@Url url: String?): Call<ExpenceTypeData>

    @GET
    fun getPaymentTermList(@Url url: String?): Call<PaymentTermData>

    @GET
    fun getTredingList(@Url url: String?): Call<TredingData>

    @GET
    fun getEDSWarehouse(@Url url: String?): Call<WarehouseData>

    @GET
    fun getEDSRoute(@Url url: String?): Call<EDSRouteData>

    @GET
    fun getEDSTrading(@Url url: String?): Call<EDSTredingData>

    @GET
    fun getLanguageList(@Url url: String?): Call<LanguageData>

    @GET
    fun getCategoryList(@Url url: String?): Call<CategoryData>

    @GET
    fun getTripExpenseList(@Url url: String?): Call<TripExpensesData>

    @GET
    fun getWarehouseStockList(@Url url: String?): Call<WarehouseStockData>

    @GET
    fun getSubCategoryList(@Url url: String?): Call<SubCategoryData>

    @GET
    fun getEDSInfo(@Url url: String?): Call<EdsInfoData>

    @GET
    fun getOutstandingList(@Url url: String?): Call<OutstandingData>

    @GET
    fun getBankingReport(@Url url: String?): Call<BankingReportData>

    @GET
    fun getSurveyList(@Url url: String?): Call<SurveyData>

    @GET
    fun getWarehouseRoute(@Url url: String?): Call<RouteData>

    @POST(MyApplication.LOGIN)
    fun salesmanLogin(@Body body: MutableMap<String, String>?): Call<UserData>

    @POST(MyApplication.CUSTOMER_DASHBOARD)
    fun getCustomerDashboard(
        @Body data: JsonObject?
    ): Call<CustomerDashboardData>

    @POST(MyApplication.PRODUCT_TOP_CATEGORY)
    fun getProductTopCategory(
        @Body data: JsonObject?
    ): Call<TopCategoryData>

    @POST(MyApplication.RETURN_WITH_FDN)
    fun getReturnWithFDN(
        @Body data: JsonObject?
    ): Call<ReturnWithFdn>

    @POST(MyApplication.OTP_VALIDATE)
    fun getOTPValidate(
        @Body data: JsonObject?
    ): Call<ResponseBody>

    @POST(MyApplication.DAILY_SALES_API)
    fun getDailySalesData(
        @Body data: JsonObject?
    ): Call<DailySalesData>

    @POST(MyApplication.DELIVERY_STOCK)
    fun getDeliveryStock(
        @Body data: JsonObject?
    ): Call<DeliveryStockData>

    @POST(MyApplication.ROUTE_DETAILS_SEND)
    fun getRouteSend(
        @Body data: JsonObject?
    ): Call<RoutePostData>

    @POST(MyApplication.TOP_CUSTOMER_DASHBOARD)
    fun getTopCustomerDashboard(
        @Body data: JsonObject?
    ): Call<TopCustomerData>

    @POST(MyApplication.SALES_ROUTE_DAILY)
    fun getSalesDailyNew(
        @Body data: JsonObject?
    ): Call<SalesRouteGraphDailyData>

    @POST(MyApplication.SALES_ROUTE_WEEKLY)
    fun getSalesWeeklyNew(
        @Body data: JsonObject?
    ): Call<SalesRouteGraphWeekData>

    @POST(MyApplication.SALES_ROUTE_MONTHLY)
    fun getSalesMonthlyNew(
        @Body data: JsonObject?
    ): Call<SalesRouteGraphMonthlyData>

    @POST(MyApplication.SALES_ROUTE_DEFALUT)
    fun getSalesDefaultNew(
        @Body data: JsonObject?
    ): Call<SalesRouteGraphMonthlyData>

    @POST(MyApplication.ADMIN_RIGION_LIST)
    fun getAdminRegion(
        @Body data: JsonObject?
    ): Call<RigionListData>

    @POST(MyApplication.ADMIN_ROUTE_LIST)
    fun getAdminRoute(
        @Body data: JsonObject?
    ): Call<RouteData>


    @POST(MyApplication.ORDERS_ROUTE_DAILY_PENDING)
    fun getOrderssPendingDailyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphDailyDataNew>


    @POST(MyApplication.ORDERS_ROUTE_WEEKLY_PENDING)
    fun getOrderssPendingWeeklyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphWeekDataNew>

    @POST(MyApplication.ORDERS_ROUTE_MONTHLY_PENDING)
    fun getOrderssPendingMonthlyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphMonthlyDataNew>


    @POST(MyApplication.ORDERS_ROUTE_DAILY)
    fun getOrderssDailyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphDailyDataNew>

    @POST(MyApplication.ORDERS_ROUTE_WEEKLY)
    fun getOrderssWeeklyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphWeekDataNew>

    @POST(MyApplication.ORDERS_ROUTE_MONTHLY)
    fun getOrderssMonthlyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphMonthlyDataNew>

    @POST(MyApplication.ORDERS_ROUTE_DEFAULT)
    fun getOrderssDefaultNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphMonthlyDataNew>


    @POST(MyApplication.ORDERS_ROUTE_DAILY_CANCEL)
    fun getOrderssDailyCancelNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphDailyDataNew>

    @POST(MyApplication.ORDERS_ROUTE_WEEKLY_CANCEL)
    fun getOrderssWeeklCancelyNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphWeekDataNew>

    @POST(MyApplication.ORDERS_ROUTE_MONTHLY_CANCEL)
    fun getOrderssMonthlyCancelNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphMonthlyDataNew>

    @POST(MyApplication.ORDERS_ROUTE_DEFAULT_CANCEL)
    fun getOrdersDefaultCancelNew(
        @Body data: JsonObject?
    ): Call<OrderRouteGraphMonthlyDataNew>



    @POST(MyApplication.TOP_REGION_SALE)
    fun getTopRegionSale(
        @Body data: JsonObject?
    ): Call<TopRegionData>

    @POST(MyApplication.TOP_ROUTE_SALE)
    fun getTopRouteSale(
        @Body data: JsonObject?
    ): Call<TopRouteData>

    @POST(MyApplication.TOP_MOVING_PRODUCT_SALE)
    fun getTopProductMovingSale(
        @Body data: JsonObject?
    ): Call<TopMovingProductData>

    @POST(MyApplication.TOP_CATEGORY)
    fun getTopCategory(
        @Body data: JsonObject?
    ): Call<TopCategoryData>

    @POST(MyApplication.TOP_PRODUCT)
    fun getTopProduct(
        @Body data: JsonObject?
    ): Call<TopProductData>


    @POST(MyApplication.TOP_NONMOVING_PRODUCT_SALE)
    fun getTopNonProductMovingSale(
        @Body data: JsonObject?
    ): Call<TopNonMovingProductData>

    @POST(MyApplication.TOP_SALESMAN)
    fun getTopSalesman(
        @Body data: JsonObject?
    ): Call<TopSalesmanData>

    @POST(MyApplication.PRODUCT_SUCCESS_DATA)
    fun getProductivityData(
        @Body data: JsonObject?
    ): Call<ProductivityData>

    @POST(MyApplication.ADMIN_BRANDWISE_DATA)
    fun getAdminBrandwiseData(
        @Body data: JsonObject?
    ): Call<AdminBrandwiseGraphData>

    @POST(MyApplication.ADMIN_MATERIAL_DATA)
    fun getAdminMaterialwiseData(
        @Body data: JsonObject?
    ): Call<AdminMaterialwiseGraphData>

    @POST(MyApplication.PRODUCT_SUCCESS_DATA)
    fun getProductivityMonthData(
        @Body data: JsonObject?
    ): Call<ProductivityMonthlyData>

    @POST(MyApplication.PRODUCT_SUCCESS_WEEK_DATA)
    fun getProductivityWeeklyData(
        @Body data: JsonObject?
    ): Call<ProductivityWeeklyData>

    @POST(MyApplication.PRODUCT_SUCCESS_PLAN_DATA)
    fun getProductPlanWeeklyData(
        @Body data: JsonObject?
    ): Call<ProductPlanWeeklyData>

    @POST(MyApplication.CUSTOMER_SEGMENT)
    fun getCustomerSegmentData(
        @Body data: JsonObject?
    ): Call<CustomerSegmentData>

    @POST(MyApplication.RETURN_AGAINST_INVOICE)
    fun getReturnAgainstInvoice(
        @Body data: JsonObject?
    ): Call<ReturnAgainsInvoiceData>

    @POST(MyApplication.ADMIN_ROUTE_ORDER_LIST)
    fun getRouteOrderList(
        @Body data: JsonObject?
    ): Call<RouteOrderData>

    @POST(MyApplication.ADMIN_ROUTE_ORDERDETAILS_LIST)
    fun getRouteOrderDetailsList(
        @Body data: JsonObject?
    ): Call<RouteOrderDetailsData>

    @POST(MyApplication.ADMIN_ROUTE_INVOICE_LIST)
    fun getRouteInvoiceList(
        @Body data: JsonObject?
    ): Call<RouteInvoiceData>

    @POST(MyApplication.ADMIN_ROUTE_CUSTOMER_LIST)
    fun getRouteCustomerList(
        @Body data: JsonObject?
    ): Call<AdminCustomerListData>

    @POST(MyApplication.ADMIN_ROUTE_SALESMAN_LIST)
    fun getRouteSalesmanList(
        @Body data: JsonObject?
    ): Call<AdminSalesmenListData>

    @POST(MyApplication.ADMIN_ROUTE_VEHICLE_LIST)
    fun getRouteVehicleList(
        @Body data: JsonObject?
    ): Call<AdminVehicleListData>

    @POST(MyApplication.ADMIN_ROUTE_PRICING_LIST)
    fun getRoutePriceList(
        @Body data: JsonObject?
    ): Call<AdminPricingPlanData>

    @POST(MyApplication.ADMIN_ROUTE_DISCOUNT_LIST)
    fun getRouteDiscountList(
        @Body data: JsonObject?
    ): Call<AdminDiscountData>

    @POST(MyApplication.ADMIN_ROUTE_INVOICEDETAILS_LIST)
    fun getRouteInvoiceDetailsList(
        @Body data: JsonObject?
    ): Call<RouteOrderDetailsData>

    @POST(MyApplication.ADMIN_ROUTE_COLLECTIONS_LIST)
    fun getRouteCollectionList(
        @Body data: JsonObject?
    ): Call<RouteCollectionData>

    @POST(MyApplication.ADMIN_ROUTE_COLLECTIONS_DETAILS)
    fun getRouteCollectionDetails(
        @Body data: JsonObject?
    ): Call<RouteCollectionDetailsData>

    @POST(MyApplication.ADMIN_ROUTE_EXPENSES_LIST)
    fun getRouteExpensesList(
        @Body data: JsonObject?
    ): Call<RouteExpensesData>



    /*@GET
    fun getCustomerGrowth(@Url url: String?): Call<CustomerGrowthData>*/

    @POST(MyApplication.CUSTOMER_GROWTH)
    fun getCustomerGrowth(
        @Body data: JsonObject?
    ): Call<CustomerGrowthData>

    @POST(MyApplication.ACTIVE_CUSTOMER_GROWTH)
    fun getActiveCustomerGrowth(
        @Body data: JsonObject?
    ): Call<ActiveCustomerGrowthData>

    @POST(MyApplication.INACTIVE_CUSTOMER_GROWTH)
    fun getInActiveCustomerGrowth(
        @Body data: JsonObject?
    ): Call<ActiveCustomerGrowthData>

    @POST(MyApplication.NEW_CUSTOMER_GROWTH)
    fun getNewCustomerGrowth(
        @Body data: JsonObject?
    ): Call<ActiveCustomerGrowthData>

    @Multipart
    @POST(MyApplication.UPDATE_LOAD_STATUS)
    fun postLoadConfirm(
        @Part("load_number") data: RequestBody?,
        @Part("load_id") loadId: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("region_id") region_id: RequestBody?,
        @Part("subregion_id") subregion_id: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("warehouse_id") warehouse_id: RequestBody?,
        @Part("distributor_id") distributor_id: RequestBody?,
        @Part("status") status: RequestBody?,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.POST_EXPENSE)
    fun postLExpenses(
        @Part("expense_no") data: RequestBody?,
        @Part("salesman_name") loadId: RequestBody?,
        @Part("expense_type") route_id: RequestBody?,
        @Part("trip_id") region_id: RequestBody?,
        @Part("expense_date") subregion_id: RequestBody?,
        @Part("expense_amount") salesman_id: RequestBody?,
        @Part("route_id") warehouse_id: RequestBody?,
        @Part("warehouse_id") distributor_id: RequestBody?,
        @Part("comment") status: RequestBody?,
        @Part("currency") currency: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,
        @Part files: MultipartBody.Part?,
        @Part files2: MultipartBody.Part?,
        @Part files3: MultipartBody.Part?
    ): Call<JsonObject>

    @POST(MyApplication.UPDATE_LOAD_STATUS)
    fun updateLoadStatus(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_LOAD_REQUEST)
    fun postLoadRequest(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_INVOICE)
    fun postInvoice(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_DIRECT_INVOICE)
    fun postDirectInvoice(
        @Body data: JsonObject?
    ): Call<JsonObject>


    @POST(MyApplication.POST_SAMPLE)
    fun postSample(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_EXCHANGE)
    fun postExchange(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_ORDER)
    fun postOrder(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_RETURN)
    fun postReturn(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_EXPENSE)
    fun postExpense(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_CUSTOMER)
    fun postCustomer(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.POST_CUSTOMER)
    fun postCustomerWithImage(
        @Part("customer_code") customer_code: RequestBody?,
        @Part("customer_name") customer_name: RequestBody?,
        @Part("outlet_name") outlet_name: RequestBody?,
        @Part("contact_no") contact_no: RequestBody?,
        @Part("payment_term") payment_term: RequestBody?,
        @Part("credit_limit") credit_limit: RequestBody?,
        @Part("credit_days") credit_days: RequestBody?,
        @Part("region") region: RequestBody?,
        @Part("sub_region") sub_region: RequestBody?,
        @Part("trading_center_id") trading_center_id: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part("country") country: RequestBody?,
        @Part("city") city: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,
        @Part("customer_category") customer_category: RequestBody?,
        @Part("tin_no") tin_no: RequestBody?,
        @Part("customer_id") customer_id: RequestBody?,
        @Part("efris_category") efris_category: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("trip_id") trip_id: RequestBody?,
        @Part("warehouse") warehouse: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("distributor_id") distributor_id: RequestBody?,
        @Part("customer_sub_category") customer_sub_category: RequestBody?,
        @Part("language")language:RequestBody?,
        @Part("email")email:RequestBody?,
        @Part("owner_name")owner_name:RequestBody?,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>


    @Multipart
    @POST(MyApplication.POST_EDS_CUSTOMER)
    fun postEDSCustomerWithImage(
        @Part("customer_category") customer_category: RequestBody?,
        @Part("customer_code") customer_code: RequestBody?,
        @Part("customer_name") customer_name: RequestBody?,
        @Part("owner_name") outlet_name: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part("tin_no") tin_no: RequestBody?,
        @Part("contact_no") contact_no: RequestBody?,
        @Part("email") email: RequestBody?,
        @Part("estimated_stock_holding_ugx")estimated_stock_holding_ugx:RequestBody,
        @Part("estimated_monthly_revenue") estimated_monthly_revenue: RequestBody?,
        @Part("outlet_tag_no") outlet_tag_no: RequestBody?,
        @Part("outlet_business_name") outlet_business_name: RequestBody?,
        @Part("payment_term") payment_term: RequestBody?,
        @Part("credit_limit") credit_limit: RequestBody?,
        @Part("credit_days") credit_days: RequestBody?,
        @Part("region") region: RequestBody?,
        @Part("sub_region") sub_region: RequestBody?,
        @Part("trading_center_id") trading_center_id: RequestBody?,

        @Part("country") country: RequestBody?,
        @Part("city") city: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,

        @Part("efris_category") efris_category: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("trip_id") trip_id: RequestBody?,
        @Part("warehouse") warehouse: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("distributor_id") distributor_id: RequestBody?,
        @Part("customer_sub_category") customer_sub_category: RequestBody?,
        @Part("language")language:RequestBody?,
        @Part("comments")comments:RequestBody?,
        @Part("outlet_manager_con_no")outlet_manager_con_no:RequestBody?,
        @Part("EDS_customer_from")EDS_customer_from:RequestBody?,
        @Part("estimated_revenue_stockholding")estimated_revenue_stockholding:RequestBody?,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.POST_UPDATE_CUSTOMER)
    fun postEDSCustomerUpdateWithImage(
        @Part("customer_category") customer_category: RequestBody?,
        @Part("customer_code") customer_code: RequestBody?,
        @Part("customer_name") customer_name: RequestBody?,
        @Part("owner_name") outlet_name: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part("tin_no") tin_no: RequestBody?,
        @Part("contact_no") contact_no: RequestBody?,
        @Part("email") email: RequestBody?,
        @Part("estimated_stock_holding_ugx")estimated_stock_holding_ugx:RequestBody,
        @Part("estimated_monthly_revenue") estimated_monthly_revenue: RequestBody?,
        @Part("outlet_tag_no") outlet_tag_no: RequestBody?,
        @Part("outlet_business_name") outlet_business_name: RequestBody?,
        @Part("payment_term") payment_term: RequestBody?,
        @Part("credit_limit") credit_limit: RequestBody?,
        @Part("credit_days") credit_days: RequestBody?,
        @Part("region") region: RequestBody?,
        @Part("sub_region") sub_region: RequestBody?,
        @Part("trading_center_id") trading_center_id: RequestBody?,

        @Part("country") country: RequestBody?,
        @Part("city") city: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,

        @Part("efris_category") efris_category: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("trip_id") trip_id: RequestBody?,
        @Part("warehouse") warehouse: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("distributor_id") distributor_id: RequestBody?,
        @Part("customer_sub_category") customer_sub_category: RequestBody?,
        @Part("language")language:RequestBody?,
        @Part("comments")comments:RequestBody?,
        @Part("outlet_manager_con_no")outlet_manager_con_no:RequestBody?,
        @Part("customer_id") customer_id: RequestBody?,
        @Part("EDS_customer_from")EDS_customer_from:RequestBody?,
        @Part("status")status:RequestBody?,
        @Part("estimated_revenue_stockholding")estimated_revenue_stockholding:RequestBody?,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>

    @POST(MyApplication.POST_ASSIGN_TASK)
    fun postAssignTask(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_SHELF_DISPLAY)
    fun postShelfDisplay(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_SHELF_DISPLAY_EXP)
    fun postShelfDisplayExp(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_SHELF_DISPLAY_DER)
    fun postShelfDisplayDer(
        @Body data: JsonObject?
    ): Call<JsonObject>
/*
    @POST(MyApplication.POST_UPDATE_PENDING_CUSTOMER)
    fun postupdatePendingCustomer(
        @Body data: JsonObject?
    ): Call<JsonObject>*/

    @Multipart
    @POST(MyApplication.POST_UPDATE_PENDING_CUSTOMER)
    fun postupdatePendingCustomer(
        @Part("customer_code") customer_code: RequestBody?,
        @Part("customer_name") customer_name: RequestBody?,
        @Part("outlet_name") outlet_name: RequestBody?,
        @Part("contact_no") contact_no: RequestBody?,
        @Part("payment_term") payment_term: RequestBody?,
        @Part("credit_limit") credit_limit: RequestBody?,
        @Part("credit_days") credit_days: RequestBody?,
        @Part("region") region: RequestBody?,
        @Part("sub_region") sub_region: RequestBody?,
        @Part("trading_center_id") trading_center_id: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part("country") country: RequestBody?,
        @Part("city") city: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,
        @Part("customer_category") customer_category: RequestBody?,
        @Part("tin_no") tin_no: RequestBody?,
        @Part("customer_id") customer_id: RequestBody?,
        @Part("efris_category") efris_category: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("trip_id") trip_id: RequestBody?,
        @Part("warehouse") warehouse: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("distributor_id") distributor_id: RequestBody?,
        @Part("status")status:RequestBody?,
        @Part("language")language:RequestBody?,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>

    @POST(MyApplication.POST_UPDATE_CUSTOMER)
    fun postupdateCustomer(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.POST_UPDATE_CUSTOMER)
    fun postupdateCustomerWithImage(
        @Part("customer_code") customer_code: RequestBody?,
        @Part("customer_name") customer_name: RequestBody?,
        @Part("outlet_name") outlet_name: RequestBody?,
        @Part("contact_no") contact_no: RequestBody?,
        @Part("payment_term") payment_term: RequestBody?,
        @Part("credit_limit") credit_limit: RequestBody?,
        @Part("credit_days") credit_days: RequestBody?,
        @Part("region") region: RequestBody?,
        @Part("sub_region") sub_region: RequestBody?,
        @Part("trading_center_id") trading_center_id: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part("country") country: RequestBody?,
        @Part("city") city: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,
        @Part("customer_category") customer_category: RequestBody?,
        @Part("tin_no") tin_no: RequestBody?,
        @Part("customer_id") customer_id: RequestBody?,
        @Part("efris_category") efris_category: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("trip_id") trip_id: RequestBody?,
        @Part("warehouse") warehouse: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("distributor_id") distributor_id: RequestBody?,
        @Part("status")status:RequestBody?,
        @Part("language")language:RequestBody?,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>

    @POST(MyApplication.POST_SURVEY)
    fun postSurvey(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.DAILY_ROUTE_PLAN)
    fun postVisit(
        @Body data: JsonObject?
    ): Call<JsonObject>


    @POST(MyApplication.POST_CUSTOMER_COLLECTION)
    fun postCustomerCollection(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_COLLECTION)
    fun postCollection(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.POST_UNLOAD)
    fun postUnload(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.DAILY_ROUTE_PLAN_UPDATE)
    fun updateDailyRoutePlan(
        @Body data: JsonObject?
    ): Call<JsonObject>

    @POST(MyApplication.COMPLETION_DASHBOARD)
    fun postUnloadCompleteDashboard(
        @Body data: JsonObject?
    ): Call<JsonObject>


    @Multipart
    @POST(MyApplication.POST_COMPETITOR)
    fun postComititor(
        @Part("route_id") route_id: RequestBody?,
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("company_name") company_name: RequestBody?,
        @Part("brand") brand: RequestBody?,
        @Part("item_name") item_name: RequestBody?,
        @Part("price") price: RequestBody?,
        @Part("promotions") promotions: RequestBody?,
        @Part("notes") notes: RequestBody?,
        @Part("distributer_name") distributer_name: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,
        @Part files: MultipartBody.Part?,
        @Part files2: MultipartBody.Part?,
        @Part files3: MultipartBody.Part?
    ): Call<JsonObject>


    @Multipart
    @POST(MyApplication.POST_COMPLAIN)
    fun postComplaint(
        @Part("salesman_id") salesman_id: RequestBody?,
        @Part("complaint_no") company_name: RequestBody?,
        @Part("customer_id") customer_id: RequestBody?,
        @Part("about") brand: RequestBody?,
        @Part("brand") item_name: RequestBody?,
        @Part("item") price: RequestBody?,
        @Part("complain") promotions: RequestBody?,
        @Part("status") notes: RequestBody?,
        @Part("latitude") str_latitude: RequestBody?,
        @Part("longitude") str_longitude: RequestBody?,
        @Part("complaint_type") str_complaint_type: RequestBody?,
        @Part files: MultipartBody.Part?,
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.POST_PLANOGRAM)
    fun postPlanogram(
        @Part("planogram_name") planogram_name: RequestBody?,
        @Part("valid_from") valid_from: RequestBody?,
        @Part("valid_to") valid_to: RequestBody?,
        @Part("customer") customer: RequestBody?,
        @Part("shelf_display_name") shelf_display_name: RequestBody?,
        @Part("status") status: RequestBody?,
        @Part("merchandiser_id") merchandiser_id: RequestBody?,
        @Part("note") note: RequestBody?,
        @Part files: MultipartBody.Part?,
        @Part files2: MultipartBody.Part?,
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.POST_PLANOGRAM_IMAGE)
    fun POSTPLANOGRAMIMAGE(
        @Part("route_id") route_id: RequestBody?,
        @Part("customer") customer: RequestBody?,
        @Part("planogram_name") planograName: RequestBody?,
        @Part("latitude") str_longitude: RequestBody?,
        @Part("longitude") str_latitude: RequestBody?,
        @Part("comment") strComment: RequestBody?,
        @Part("salesman") merchandiser_id: RequestBody?,
        @Part("fdate") fromDate: RequestBody?,
        @Part("shelf_display") shelf_display_name: RequestBody?,
        @Part files: MultipartBody.Part?,
        @Part files2: MultipartBody.Part?,
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.SAVE_CASH_DEPOSIT)
    fun postSaveDeposit(
        @PartMap map: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part files: MultipartBody.Part?
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.UPLOAD_SIGN_DELIVERY)
    fun postDeliveryImages(
        @Part("delivery_id") notes: RequestBody?,
        @Part("dl_confirmation_timestamp") timestamp: RequestBody?,
        @Part("latitude") latitude: RequestBody?,
        @Part("longitude") longitude: RequestBody?,
        @Part files: MultipartBody.Part?,
        @Part signfiles: MultipartBody.Part?
    ): Call<JsonObject>

    @Multipart
    @POST(MyApplication.ATTANDANCE)
    fun postAttandance(
        @Part("salesman_id") notes: RequestBody?,
        @Part("date") timestamp: RequestBody?,
        @Part("check_in_time") check_in_time: RequestBody?,
        @Part("route_id") route_id: RequestBody?,
        @Part("warehouse_id") warehouse_id: RequestBody?,
        @Part("latitude") latitude: RequestBody?,
        @Part("longitude") longitude: RequestBody?,
        @Part signfiles: MultipartBody.Part?
    ): Call<JsonObject>

//    @GET(MyApplication.GET_SUPERVISOR_DASH + "/{supervisorId}")
//    fun getSupervisorDashboardData(
//        @Header("Authorization") auth: String,
//        @Header("x-domain") domain: String,
//        @Path("supervisorId") supervisorId: Int
//    ): Call<SPSalesData>

//    @FormUrlEncoded
//    @POST(MyApplication.GET_ROUTE_CUSTOMER)
//    fun getRouteCustomerList(
//        @Header("Authorization") auth: String,
//        @Header("x-domain") domain: String,
//        @Body body: MutableMap<String, String>?
//    ): Call<ResponseBody>

//    @POST(MyApplication.CHANGE_PASSWORD)
//    fun changePassword(
//        @Header("Authorization") auth: String,
//        @Header("x-domain") domain: String,
//        @Body data: JsonObject?
//    ): Call<JsonObject>

}