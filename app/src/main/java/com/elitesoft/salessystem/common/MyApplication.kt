package com.elitesoft.salessystem.common

import android.app.AlertDialog
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import io.github.inflationx.calligraphy3.CalligraphyConfig
import io.github.inflationx.calligraphy3.CalligraphyInterceptor
import io.github.inflationx.viewpump.ViewPump


class MyApplication : Application(), LifecycleObserver {
    private val TAG = "MyApplication"
    private var mPreferenceManager: SharedPreferenceManager? = null
    var dialog: AlertDialog? = null

    override fun onCreate() {

        super.onCreate()
        FirebaseApp.initializeApp(this)
        // Optional: enable custom crash reporting
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
        mInstance = this

        ProcessLifecycleOwner.get().lifecycle.addObserver(this)

        //set Custom fonts
        ViewPump.init(

            ViewPump.builder()
                .addInterceptor(
                    CalligraphyInterceptor(
                        CalligraphyConfig.Builder()
                            .setFontAttrId(io.github.inflationx.calligraphy3.R.attr.fontPath)
                            .build()
                    )
                )
                .build()
        )
        init()
    }

    private fun init() {
        mPreferenceManager = SharedPreferenceManager(this)
    }

    companion object {
        var mInstance: MyApplication? = null
        var isUpload: Boolean = false
        var decimalRate = 10

        const val ENVIRONMENT = "Development"

        // const val BASE_URL = "http://165.227.64.72/EliteSales/"
        const val BASE_URL = "http://165.227.64.72/mpldev/"

        // const val BASE_URL = "http://165.227.64.72/sfa_distributor/"

        //Production
        // const val BASE_URL = "http://159.203.110.218/mpl/"
       // const val BASE_URL = "https://sfa.movitproducts.com/mpl/"


        private const val COMMON_URL = "index.php/api/"

        const val PROFILE_URL = "dms/storage/app/"
        const val LOGIN = COMMON_URL + "salesman_login/"
        const val BRAND_LIST = COMMON_URL + "materialbrand_details"
        const val ITEM_LIST = COMMON_URL + "material_details/"
        const val RETURN_WITH_FDN = COMMON_URL + "invoice_details_based_on_fdn"
        const val SALES_GRAPH_LIST = COMMON_URL + "total_weekly_sales"
        const val SALES_GRAPH_DAILY = COMMON_URL + "total_daily_sales"
        const val SALES_GRAPH_MONTHLY = COMMON_URL + "total_monthly_sales"
        const val SALES_ROUTE_GRAPH_DAILY = COMMON_URL + "get_daily_route_order_data"
        const val ORDER_ROUTE_GRAPH_WEEKLY = COMMON_URL + "get_weekly_route_order_data"
        const val ORDER_ROUTE_GRAPH_MONTHLY = COMMON_URL + "get_monthly_route_order_data"
        const val SALES_ROUTE_GRAPH_DAILY_CANCEL = COMMON_URL + "get_daily_route_order_data"
        const val SALES_ROUTE_GRAPH_WEEK_CANCEL = COMMON_URL + "get_weekly_route_order_cance_data"
        const val SALES_ROUTE_GRAPH_MONTH_CANCEL =
            COMMON_URL + "get_monthly_route_order_cancel_data"

        const val SALES_ROUTE_DAILY = COMMON_URL + "new_daily_route_wise_sells"
        const val SALES_ROUTE_WEEKLY = COMMON_URL + "new_weekly_route_wise_sells"
        const val SALES_ROUTE_MONTHLY = COMMON_URL + "new_monthly_route_wise_sells"
        const val SALES_ROUTE_DEFALUT = COMMON_URL + "new_defaults_total_sells"

        const val ORDERS_ROUTE_DAILY = COMMON_URL + "get_daily_route_order_data"
        const val ORDERS_ROUTE_WEEKLY = COMMON_URL + "get_weekly_route_order_data"
        const val ORDERS_ROUTE_MONTHLY = COMMON_URL + "get_monthly_route_order_data"
        const val ORDERS_ROUTE_DEFAULT = COMMON_URL + "get_all_route_order_data"

        const val ORDERS_ROUTE_DAILY_CANCEL = COMMON_URL + "get_daily_route_order_cancel_data"
        const val ORDERS_ROUTE_WEEKLY_CANCEL = COMMON_URL + "get_weekly_route_order_cancel_data"
        const val ORDERS_ROUTE_MONTHLY_CANCEL = COMMON_URL + "get_monthly_route_order_cancel_data"
        const val ORDERS_ROUTE_DEFAULT_CANCEL = COMMON_URL + "get_all_route_order_cancel_data"

        const val ORDERS_ROUTE_DAILY_PENDING = COMMON_URL + "get_daily_pending_route_order_data"
        const val ORDERS_ROUTE_WEEKLY_PENDING = COMMON_URL + "get_weekly_pendig_route_order_data"
        const val ORDERS_ROUTE_MONTHLY_PENDING = COMMON_URL + "get_monthly_pending_route_order_data"

        const val ADMIN_ROUTE_ORDER_LIST = COMMON_URL + "get_administrator_route_order_list"
        const val ADMIN_ROUTE_ORDERDETAILS_LIST =
            COMMON_URL + "get_administrator_route_order_details_list"
        const val ADMIN_ROUTE_INVOICEDETAILS_LIST =
            COMMON_URL + "get_administrator_route_invoice_details_list"
        const val ADMIN_ROUTE_INVOICE_LIST = COMMON_URL + "get_administrator_route_invoice_list"

        const val ADMIN_ROUTE_COLLECTIONS_LIST =
            COMMON_URL + "get_administrator_route_collection_list"
        const val ADMIN_ROUTE_COLLECTIONS_DETAILS =
            COMMON_URL + "get_administrator_route_collection_details_list"

        const val ADMIN_ROUTE_EXPENSES_LIST = COMMON_URL + "get_administrator_route_expense_list"

        const val ADMIN_ROUTE_CUSTOMER_LIST = COMMON_URL + "get_administrator_customer_list"
        const val ADMIN_ROUTE_SALESMAN_LIST = COMMON_URL + "get_administrator_salesman_list"
        const val ADMIN_ROUTE_VEHICLE_LIST = COMMON_URL + "get_administrator_vehicle_list"
        const val ADMIN_ROUTE_PRICING_LIST = COMMON_URL + "get_administrator_pricing_plan_list"
        const val ADMIN_ROUTE_DISCOUNT_LIST = COMMON_URL + "get_administrator_discount_list"
        const val DAILY_SALES_API = COMMON_URL + "get_daily_sales"

        const val CUSTOMER_DASHBOARD = COMMON_URL + "get_customer_dashboard_kpi"
        const val PRODUCT_TOP_CATEGORY = COMMON_URL + "top_material_group"
        const val TOP_CUSTOMER_DASHBOARD = COMMON_URL + "top_customer_sale"
        const val TOP_REGION_SALE = COMMON_URL + "top_region_sale"
        const val TOP_ROUTE_SALE = COMMON_URL + "top_route_sale"
        const val TOP_SALESMAN = COMMON_URL + "top_salesman"
        const val TOP_CATEGORY = COMMON_URL + "top_category"
        const val TOP_PRODUCT = COMMON_URL + "product_stock_rate"
        const val TOP_MOVING_PRODUCT_SALE = COMMON_URL + "top_moving_product"
        const val TOP_NONMOVING_PRODUCT_SALE = COMMON_URL + "top_non_moving_product"
        const val PRODUCT_SUCCESS_DATA = COMMON_URL + "get_productivity_data"
        const val ADMIN_BRANDWISE_DATA = COMMON_URL + "get_brand_wise_dashboard"
        const val ADMIN_MATERIAL_DATA = COMMON_URL + "get_material_group_wise_dashboard"
        const val PRODUCT_SUCCESS_WEEK_DATA = COMMON_URL + "route_productivity_rate_weakly"
        const val PRODUCT_SUCCESS_PLAN_DATA = COMMON_URL + "planned_visit_weakly"
        const val CUSTOMER_SEGMENT = COMMON_URL + "get_customer_segment_wise"
        const val CUSTOMER_GROWTH = COMMON_URL + "active_customer_growth_trend"
        const val ACTIVE_CUSTOMER_GROWTH = COMMON_URL + "active_customer_details"
        const val INACTIVE_CUSTOMER_GROWTH = COMMON_URL + "incative_customer_details"
        const val NEW_CUSTOMER_GROWTH = COMMON_URL + "new_customer_details"


        const val DISCOUNT_LIST = COMMON_URL + "discount_list/"
        const val DISCOUNT_LIST_CATEGORY_WISE = COMMON_URL + "discount_category_wise/"
        const val ROUTE_CUSTOMER_LIST = COMMON_URL + "customer_details/"
        const val ROUTE_WAREHOUSE_LIST = COMMON_URL + "get_route_werehouse_wise/"

        const val ROUTE_TOTAL_SALE = COMMON_URL + "total_sales"
        const val ROUTE_TOTAL_ORDER = COMMON_URL + "get_all_route_order_data"
        const val ROUTE_PLAN_CUSTOMER_LIST = COMMON_URL + "customer/"
        const val GRAPH_ROUTE_LIST = COMMON_URL + "get_route_data"
        const val GRAPH_RIGION_LIST = COMMON_URL + "get_region"
        const val ROUTE_LIST = COMMON_URL + "expense_route/"
        const val EDS_ROUTE_PLAN_CUSTOMER_LIST = COMMON_URL + "get_plancustomer_for_EDS/"
        const val EDS_ROUTE_ALL_CUSTOMER_LIST = COMMON_URL + "get_allcustomer_details_for_EDS/"

        const val ROUTE_COLLECTION_LIST = COMMON_URL + "get_collection_list/"
        const val ROUTE_COLLECTION_DETAILS = COMMON_URL + "collection_details/"


        const val LOAD_LIST = COMMON_URL + "load_request_list/"
        const val REASON_LIST = COMMON_URL + "reason_type_good_and_bad"
        const val SHOP_CLOSE_REASON_LIST = COMMON_URL + "get_exit_reson"
        const val EXPENSETYPE_LIST = COMMON_URL + "expence_type_details"
        const val OUTSTANDING_LIST = COMMON_URL + "route_outstanding_details/"
        const val BANKING_REPORT = COMMON_URL + "get_cash_deposit/"
        const val PAYMENTTERM_LIST = COMMON_URL + "payment_term_details"
        const val TREDING_LIST = COMMON_URL + "trading_center_details"
        const val EDS_WAREHOUSE = COMMON_URL + "get_warehouse_for_EDS"
        const val EDS_ROUTE_LIST = COMMON_URL + "get_route_for_EDS"
        const val EDS_TRADING_LIST = COMMON_URL + "get_trading_for_EDS"
        const val LANGUAGE_LIST = COMMON_URL + "get_language_details"
        const val CATEGORY_LIST = COMMON_URL + "customer_category_detail"
        const val SUB_CATEGORY_LIST = COMMON_URL + "get_customer_sub_category"
        const val EDS_INFORMATION_VALIDATION = COMMON_URL + "eds_information"
        const val SURVEY_LIST = COMMON_URL + "survey_details"
        const val DELIVERY_LIST = COMMON_URL + "pre_sales_delivery/"
        const val DELIVERY_STOCK = COMMON_URL + "get_route_delivery_stock_data"
        const val UPDATE_LOAD_STATUS = COMMON_URL + "update_load_status"
        const val POST_LOAD_REQUEST = COMMON_URL + "save_saleman_load"
        const val ROUTE_ORDER_LIST = COMMON_URL + "route_order_list"
        const val GET_BANK_DETAILS = COMMON_URL + "get_bank_details/"
        const val BANK_LIST = COMMON_URL + "get_bank_details/"
        const val ROUTE_DETAILS_SEND = COMMON_URL + "set_route"
        const val LOGOUT_DATA = COMMON_URL + "salesman_logout/"
        const val TRIP_EXPENSES_OVERVIEW = COMMON_URL + "previous_expense_salesman/"
        const val WAREHOUSE_STOCK = COMMON_URL + "get_main_warehouse_stock/"
        const val GENERATE_OTP = COMMON_URL + "generate_otp/"
        const val OTP_VALIDATE = COMMON_URL + "otp_validation"

        const val VERSION_CHECK = COMMON_URL + "current_app_version_base/"

        const val ADMIN_RIGION_LIST = COMMON_URL + "get_administrator_region"

        const val ADMIN_ROUTE_LIST = COMMON_URL + "get_administrator_route"

        const val POST_INVOICE = COMMON_URL + "save_invoice"

        const val POST_DIRECT_INVOICE = COMMON_URL + "collection_on_direct_invoice"

        const val POST_SAMPLE = COMMON_URL + "save_sample_data"

        const val POST_EXCHANGE = COMMON_URL + "save_route_exchange"

        const val POST_ORDER = COMMON_URL + "save_route_order"

        const val POST_RETURN = COMMON_URL + "sales_return_save"

        const val POST_CUSTOMER_COLLECTION = COMMON_URL + "customer_outstanding"

        const val POST_COLLECTION = COMMON_URL + "route_collection_save"

        const val POST_UNLOAD = COMMON_URL + "save_route_unload"
        const val COMPLETION_DASHBOARD = COMMON_URL + "save_route_completion_dashboard"

        const val POST_EXPENSE = COMMON_URL + "expense_request"
        const val POST_CUSTOMER = COMMON_URL + "save_pending_customer"
        const val POST_EDS_CUSTOMER = COMMON_URL + "save_eds_customer"
        const val POST_UPDATE_PENDING_CUSTOMER = COMMON_URL + "update_pending_customer"
        const val POST_UPDATE_CUSTOMER = COMMON_URL + "updated_customer"
        const val POST_SURVEY = COMMON_URL + "survey_answer_save"
        const val DAILY_ROUTE_PLAN = COMMON_URL + "daily_route_plan"
        const val POST_COMPETITOR = COMMON_URL + "save_competitor"
        const val POST_COMPLAIN = COMMON_URL + "comaplaint_management_api"

        const val POST_PLANOGRAM = COMMON_URL + "planogram_add"
        const val POST_PLANOGRAM_IMAGE = COMMON_URL + "planogram_save"
        const val UPLOAD_SIGN_DELIVERY = COMMON_URL + "upload_sign_delivery"
        const val SAVE_CASH_DEPOSIT = COMMON_URL + "save_cash_deposit"
        const val PENDING_CUSTOMER_DETAILS = COMMON_URL + "pending_customer_details/"
        const val NEW_PRICE = COMMON_URL + "pricing_plan/"
        const val DAILY_ROUTE_PLAN_UPDATE = COMMON_URL + "daily_route_plan_update"
        const val ATTANDANCE = COMMON_URL + "salesman_attendance"
        const val SHELF_DISPLAY_DATA = COMMON_URL + "assign_product_Details/"
        const val SHELF_DISPLAY_DETAILS = COMMON_URL + "shelfDisplayDetails/"
        const val POST_SHELF_DISPLAY = COMMON_URL + "daily_item_visit"
        const val POST_SHELF_DISPLAY_EXP = COMMON_URL + "shelf_expiry_details"
        const val POST_SHELF_DISPLAY_DER = COMMON_URL + "shelf_damage_details"
        const val POST_ASSIGN_TASK = COMMON_URL + "assing_task_store"
        const val EDS_PENDING_CUSTOMER_DETAILS =
            COMMON_URL + "get_pending_customer_details_for_EDS/"


        const val MARCHNTIZER_TASK_LIST = COMMON_URL + "assign_tasklist/"
        const val MARCHNTIZER_ASSIGN_TASK_LIST = COMMON_URL + "assing_task_list/"

        const val MARCHNTIZER_PLANOGRAM_LIST = COMMON_URL + "planogram_list/"
        const val PLANOGRAM_IMAGE_URL = BASE_URL + "storage/app/"
        const val COMPLAINT_IMAGE_URL = BASE_URL + "storage/app/"

        const val COMPLAINT_LIST = COMMON_URL + "get_comaplaint_management_api_list/"
        const val COMPLAINT_TYPE = COMMON_URL + "get_comaplaint_type/"
        const val PAYMENT_COLLECTION = COMMON_URL + "payment_collection_date/"
        const val RETURN_AGAINST_INVOICE = COMMON_URL + "return_agains_invoice_list"
        const val CASHDEPOSIT_LIST = COMMON_URL + "get_cash_deposit/"

        const val REQUEST = "REQUEST"
        const val ORDER_REQUEST = "OrderRequest"
        const val RETURN_REQUEST = "ReturnRequest"
        const val INVOICE_REQUEST = "INVOICERequest"
        const val STOCK_REQUEST = "StockRequest"
        const val COLLECTION_REQUEST = "CollectionRequest"
        const val EXCHANGE_REQUEST = "EXCHANGERequest"
        const val DELIVERY_REQUEST = "DeliveryRequest"
        const val EXPENSE_REQUEST = "ExpenseRequest"
        const val CLOSINGSTOCK_REQUEST = "ClosingStockRequest"
        const val SALES_SUMMERY_REQUEST = "SalesSummeryRequest"
        const val DEPOSIT_SUMMERY_REQUEST = "DepositSummeryRequest"
        const val CASH_DEPOSIT_SUMMERY_REQUEST = "CashDepositSummeryRequest"
        const val CREDIT_REQUEST = "CreditRequest"

        fun getInstance(): MyApplication? {
            return mInstance
        }
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
    }

    fun showDialog() {
        dialog!!.show()
    }

    fun dismissDialog() {
        dialog!!.dismiss()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onStop() {
        Log.d(TAG, "onDestroy: stop")
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onDestroy() {
        Log.d(TAG, "onDestroy: stop")
    }

}
