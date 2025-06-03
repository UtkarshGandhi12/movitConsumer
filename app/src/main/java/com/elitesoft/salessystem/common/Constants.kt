package com.elitesoft.salessystem.common

object Constants {
    const val userId = "userId"
    const val fId = "fId"
    const val fcmToken = "fcmToken"
    const val userData = "userData"
    const val isFirstTime = "isFirstTime"
    const val apiToken = "apiToken"
    const val isLogin = "isLogin"
    const val tripId = "tripId"
    const val tripDate = "tripDate"
    const val IS_DATA_SYNCING = "isDataSync"
    const val TOKEN = "token"

    const val ROUTEID = "routeId"
    const val TRIPID = "tripId"
    const val TRIPCODE = "tripcode"
    const val REGIONID = "regionId"
    const val SUB_REGIONID = "sub_regionId"
    const val DISTRIBUTORID = "distributor_id"
    const val SALESMAN_PASSWORD = "salesman_route_pass"
    const val ROUTENAME = "routeName"
    const val ROUTEDESCRIPTION = "routeDescription"
    const val WAREHOUSE_ID = "warehouse_id"
    const val IS_LOAD_VERIFY = "load_verify"
    const val CUSTOMER_TYPE = "customer_type"
    const val SALESMAN_TYPE_ID = "salesman_type_id"
    const val SALESMAN_ID = "salesman_id"
    const val SALESMAN_MOBILE = "salesman_mobile"
    const val SALESMAN_PROFILE = "profile"
    const val COMPANY_NAME = "company_name"
    const val DISTIBUTOR_NAME = "distibutor_name"
    const val DISTIBUTOR_CODE = "distibutor_code"
    const val DISTIBUTOR_TIN = "distibutor_tin"
    const val DISTIBUTOR_ADDRESS = "distibutor_address"
    const val DISTIBUTOR_PHONE = "distibutor_ph"
    const val DISTIBUTOR_EMAIL = "distibutor_email"
    const val C_ADDRESS = "c_addresss"
    const val C_TRN = "c_trn"
    const val C_EMAIL = "c_email"
    const val IS_DAY_END = "is_day_end"
    const val UNLOAD_LOGOUT_FLAG = "unload_logut_flag"
    const val FDN_INTEGRATE = "fdn_integration"
    const val FDN_INTEGRATE_name = "fdn_integration_name"
    const val EDS_ROUTE_ID = "eds_route"
    const val EDS_WAREHOUSE_ID = "eds_warehouse"


    const val FDN_NO = "123456789"
    val COUNT = 2

    const val CUSTOMER_FROM_LAST = "customer_from_last"
    const val LOAD_FROM_LAST = "load_from_last"
    const val ORDER_FROM_LAST = "order_from_last"
    const val INVOICE_FROM_LAST = "invoice_from_last"
    const val RETURN_FROM_LAST = "return_from_last"
    const val COLLECTION_FROM_LAST = "collection_from_last"
    const val EXCHANGE_FROM_LAST = "exchange_from_last"
    const val EXPENSE_FROM_LAST = "expense_from_last"
    const val UNLOAD_FROM_LAST = "unload_from_last"
    const val COMPLAINT_FROM_LAST = "complaint_from_last"
    const val PRINTER_CONFIGURE = "print_from"

    const val CURRENCY_ID = "currency_id"
    const val CURRENCY_NAME = "currency_name"

    //Connectivity Messages
    const val WIFI_CONNECTED = "Wifi Enabled"
    const val MOBILE_DATA_CONNECTED = "Mobile Data Enabled"
    const val NO_CONNECTION = "Not connected to Internet"

    const val LOAD_REQUEST = "load_request"
    const val INVOICE_REQUEST = "invoice_request"
    const val DIRECT_INVOICE_REQUEST = "direct_invoice_request"
    const val SAMPLE_REQUEST = "sample_request"
    const val EXCHANGE_REQUEST = "exchange_request"
    const val ORDER_REQUEST = "order_request"
    const val RETURN_REQUEST = "return_request"
    const val COLLECTION_REQUEST = "collection_request"
    const val UNLOAD_REQUEST = "unload_request"
    const val LOAD_CONFIRM_REQUEST = "load_confirm_request"
    const val EXPENSE_REQUEST = "expense_request"
    const val COMPETITOR_REQUEST = "competitor_request"
    const val SHELFDISPLAY_REQUEST = "shelfdisplay_request"
    const val SHELFDISPLAYEXPIRE_REQUEST = "shelfdisplayex_request"
    const val SHELFDISPLAYDER_REQUEST = "shelfdisplayder_request"
    const val PLANOGRAM_POST = "planogran_post"
    const val ASSIGN_TASK_POST = "assign_task_post"
    const val CUSTOEMR_REQUEST = "customer_request"
    const val EDS_CUSTOEMR_REQUEST = "eds_customer_request"
    const val SURVEY_REQUEST = "survey_request"
    const val VISIT_POST = "visit_post"
    const val VISIT_POST_CLOSE = "visit_post_close"
    const val UPDATE_VISIT_POST = "update_visit_post"
    const val DELIVERY_REQUEST = "delivery_request"
    const val COMPLAIN_POST = "complaint_post"
    const val NEW_CUSTOMER_REQUEST = "new_customer_request"
    const val EDIT_CUSTOMER_REQUEST = "edit_customer_request"
    const val CASH_DEPOSIT_REQUEST = "cash_deposit_request"



    var isLoadRequestSync = false
    var isInvoiceRequestSync = false
    var isSampleRequestSync = false
    var isExchangeRequestSync = false
    var isOrderRequestSync = false
    var isReturnRequestSync = false
    var isCollectionRequestSync = false
    var isUnloadRequestSync = false
    var isLCRequestSync = false
    var isExpenseSync = false
    var isCompetitorSync = false
    var isCustomerSync = false
    var isEdsCustomerSync = false
    var isShelfDisplaySync = false
    var isShelfDisplayExpSync = false
    var isShelfDisplayDerSync = false
    var isSurveySync = false
    var isVisitSync = false
    var isPassReEnter = false
    var isSecurityCodeEntered = true
    var isPlanogramSync = false
    var isAssignTaskSync = false
    var isDeliverySync = false
    var isComplaintSync = false
    var isDirectInvoiceRequestSync = false
    var isNewCustomerSync = false
    var isCashDepositSync = false

    class TRANSACTION_TYPES {

        companion object {
            const val TT_LOAD_REQUEST = "tt_load_request"
            const val TT_INVOICE_REQUEST = "tt_invoice_request"
            const val TT_DIRECT_INVOICE_REQUEST = "tt_direct_invoice_request"
            const val TT_SAMPLE_REQUEST = "tt_sample_request"
            const val TT_ORDER_REQUEST = "tt_order_request"
            const val TT_RETURN_REQUEST = "tt_return_request"
            const val TT_COLLECTION_REQUEST = "tt_collection_request"
            const val TT_EXCHANGE_REQUEST = "tt_exchange_request"
            const val TT_UNLOAD_REQUEST = "tt_unload_request"
            const val TT_EXPENSE_REQUEST = "tt_expense_request"
            const val TT_COMPETITIOR_REQUEST = "tt_competitor_request"
            const val TT_DELIVERY_REQUEST = "tt_delivery_request"
            const val LoadConfirmation_TR = "LCON"
            const val TT_CUSTOMER_REQUEST = "tt_customer_request"
            const val TT_EDS_CUSTOMER_REQUEST = "tt_eds_customer_request"
            const val TT_SURVEY_REQUEST = "tt_survey_request"
            const val TT_DISPLAY_TOOL = "tt_displayTool"
            const val TT_DISPLAY_TOOL_EXP = "tt_displayToolExp"
            const val TT_DISPLAY_TOOL_DER = "tt_displayToolDer"
            const val TT_PLANOGRAM = "tt_planogram"
            const val TT_ASSIGN_TASK = "tt_assign_task"
            const val TT_COMPLAINT_FEEDBACK = "tt_complaint"
            const val TT_CASH_DEPOSIT = "tt_cash_deposit"
        }
    }

}