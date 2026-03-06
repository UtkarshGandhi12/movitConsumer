package com.elitesoft.salessystem.localdb

import DiscountData
import DiscountNewData
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.model.BankData
import com.elitesoft.salessystem.model.BankingReport
import com.elitesoft.salessystem.model.BankingReportData
import com.elitesoft.salessystem.model.Brand
import com.elitesoft.salessystem.model.BrandData
import com.elitesoft.salessystem.model.CashDeposit
import com.elitesoft.salessystem.model.CashDepositData
import com.elitesoft.salessystem.model.CategoryData
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.Competitior
import com.elitesoft.salessystem.model.Complaint
import com.elitesoft.salessystem.model.ComplaintData
import com.elitesoft.salessystem.model.ComplaintType
import com.elitesoft.salessystem.model.ComplaintTypeData
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.CustomerListNavigation
import com.elitesoft.salessystem.model.DeliveryData
import com.elitesoft.salessystem.model.DeliveryPostData
import com.elitesoft.salessystem.model.DeliveryStockData
import com.elitesoft.salessystem.model.Discount
import com.elitesoft.salessystem.model.Distribution
import com.elitesoft.salessystem.model.DistributionData
import com.elitesoft.salessystem.model.DistributionItem
import com.elitesoft.salessystem.model.DistributionItemData
import com.elitesoft.salessystem.model.EDSRouteData
import com.elitesoft.salessystem.model.EDSTredingData
import com.elitesoft.salessystem.model.EdsInfoData
import com.elitesoft.salessystem.model.ExpenceTypeData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Item
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.LanguageData
import com.elitesoft.salessystem.model.LoadData
import com.elitesoft.salessystem.model.MenuListNavigation
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.OrderRouteGraphDailyData
import com.elitesoft.salessystem.model.OrderRouteGraphMonthData
import com.elitesoft.salessystem.model.OrderRouteGraphWeekData
import com.elitesoft.salessystem.model.OutstandingData
import com.elitesoft.salessystem.model.PaymentCollection
import com.elitesoft.salessystem.model.PaymentCollectionData
import com.elitesoft.salessystem.model.PaymentTermData
import com.elitesoft.salessystem.model.Planogram
import com.elitesoft.salessystem.model.PlanogramData
import com.elitesoft.salessystem.model.Question
import com.elitesoft.salessystem.model.Reason
import com.elitesoft.salessystem.model.ReasonData
import com.elitesoft.salessystem.model.RegionList
import com.elitesoft.salessystem.model.ReturnAgainsInvoiceData
import com.elitesoft.salessystem.model.ReturnWithFdn
import com.elitesoft.salessystem.model.RigionListData
import com.elitesoft.salessystem.model.RouteData
import com.elitesoft.salessystem.model.RouteList
import com.elitesoft.salessystem.model.RouteListData
import com.elitesoft.salessystem.model.SalesGraphDailyData
import com.elitesoft.salessystem.model.SalesGraphData
import com.elitesoft.salessystem.model.SalesGraphMonthData
import com.elitesoft.salessystem.model.ShopCloseReasonData
import com.elitesoft.salessystem.model.SubCategoryData
import com.elitesoft.salessystem.model.Survey
import com.elitesoft.salessystem.model.SurveyData
import com.elitesoft.salessystem.model.TaskList
import com.elitesoft.salessystem.model.TaskListData
import com.elitesoft.salessystem.model.TaskListDateWiseData
import com.elitesoft.salessystem.model.TotalOrderData
import com.elitesoft.salessystem.model.TotalOrderList
import com.elitesoft.salessystem.model.TotalSalesData
import com.elitesoft.salessystem.model.TotalSalesList
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.model.TredingData
import com.elitesoft.salessystem.model.UomData
import com.elitesoft.salessystem.model.UserData
import com.elitesoft.salessystem.model.VisitedActivity
import com.elitesoft.salessystem.model.VisitedList
import com.elitesoft.salessystem.model.Warehouse
import com.elitesoft.salessystem.model.WarehouseData
import com.elitesoft.salessystem.utils.Utils
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonArray
import com.google.gson.JsonObject

class DatabaseHandler(var context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private val DATABASE_VERSION = 18
        private val DATABASE_NAME = "SalesSystem.db"

        private val TABLE_MENU_NAVIGATION = "menu_role"
        private val TABLE_MENU_CUSTOMER = "customer_menu_role"
        private val TABLE_ITEM = "item"
        private val TABLE_ITEM_UOM = "item_uom"
        private val TABLE_BRAND = "brand"
        private val TABLE_BANK = "bank_list"
        private val TABLE_NEW_PRICE = "new_price"
        private val TABLE_NEW_PRICE_HEADER = "new_price_header"
        private val TABLE_PLAN_CUSTOMER = "plan_customer"
        private val TABLE_CUSTOMER = "customer"
        private val TABLE_PENDING_CUSTOMER = "pending_customer"
        private val TABLE_EDS_CUTOMER = "eds_customer"
        private val TABLE_LOAD_REQUEST_HEADER = "load_request_header"
        private val TABLE_LOAD_REQUEST_ITEM = "load_request_item"
        private val TABLE_TRANSACTION = "tbl_transaction"
        private val TABLE_VAN_STOCK = "van_stock"
        private val TABLE_DELIVERY_VAN_STOCK = "delivery_van_stock"
        private val TABLE_INVOICE_HEADER = "invoice_header"
        private val TABLE_INVOICE_DIRECT_HEADER = "invoice_direct_header"
        private val TABLE_EXCHANGE_HEADER = "exchange_header"
        private val TABLE_EXCHANGE_ITEM = "exchnage_item"
        private val TABLE_INVOICE_ITEM = "invoice_item"
        private val TABLE_ROUTE_SALES = "routewise_sales"
        private val TABLE_ROUTE_ORDER = "routewise_order"
        private val TABLE_GRAPH_HEADER = "graph_header"
        private val TABLE_GRAPH_DATA = "graph_data"
        private val TABLE_CASH_DEPOSIT = "cash_deposit"

        private val TABLE_INVOICE_DRAFT_HEADER = "invoice_header_draft"
        private val TABLE_INVOICE_DRAFT_ITEM = "invoice_item_draft"
        private val TABLE_RETURN_WITH_FDN_ITEM = "return_with_fdn"

        private val TABLE_SAMPLE_HEADER = "sample_header"
        private val TABLE_SAMPLE_ITEM = "sample_item"
        private val TABLE_STOCK_COUNTER = "stock_counter"
        private val TABLE_ORDER_COUNTER = "order_counter"
        private val TABLE_INVOICE_COUNTER = "invoice_counter"
        private val TABLE_RETURN_COUNTER = "return_counter"
        private val TABLE_EXCHANGE_COUNTER = "exchange_counter"
        private val TABLE_COLLECTION_COUNTER = "collection_counter"
        private val TABLE_UNLOAD_COUNTER = "unload_counter"
        private val TABLE_EXPENSE_COUNTER = "expense_counter"
        private val TABLE_CUSTOMER_COUNTER = "customer_counter"
        private val TABLE_COMPLAIN_COUNTER = "complain_counter"

        private val TABLE_ROUTE_GRAPH_HEADER = "route_graph_header"
        private val TABLE_ROUTE_GRAPH_DATA = "route_graph_data"

        private val TABLE_ORDER_HEADER = "order_header"
        private val TABLE_ORDER_AMOUNT = "order_amount"
        private val TABLE_ORDER_ITEM = "order_item"
        private val TABLE_DELIVERY_HEADER = "delivery_header"
        private val TABLE_DELIVERY_ITEM = "delivery_item"
        private val TABLE_RETURN_REASON = "return_reason"
        private val TABLE_EXPENSE_TYPE = "expene_type"
        private val TABLE_RETURN_HEADER = "return_header"
        private val TABLE_RETURN_ITEM = "return_item"

        private val TABLE_RETURN_AGAINST_INVOICE_HEADER = "return_against_invoice_header"
        private val TABLE_RETURN_AGAINST_INVOICE_ITEM = "return_against_invoice_item"

        private val TABLE_SHOP_CLOSE_REASON = "shop_close_reason"


        private val TABLE_BANKING_REPORT = "banking_report"

        private val TABLE_OUTSTANDING_INVOICE = "outstanding_invoice"
        private val TABLE_OUTSTANDING_INVOICE_HEADER = "outstanding_invoice_header"
        private val TABLE_COLLECTION = "collection"
        private val TABLE_UNLOAD_HEADER = "unload_header"
        private val TABLE_UNLOAD_ITEM = "unload_item"
        private val TABLE_EXPENSE = "expense_header"
        private val TABLE_COMPETITOR = "competitior_data"
        private val TABLE_DELIVERY_POST = "delivery_post_data"
        private val TABLE_SURVEY_HEADER = "survey_header"
        private val TABLE_SURVEY_QUESTION = "survey_question"
        private val TABLE_SURVEY_POST_HEADER = "survey_post_header"
        private val TABLE_SURVEY_POST_QUESTION = "survey_post_question"
        private val TABLE_VISITED_CUSTOMER = "visited_customer"
        private val TABLE_SOLD_CUSTOMER = "soldcustomer"
        private val TABLE_VISITED_ACTIVITY = "visited_activity"
        private val TABLE_PAYMENTTERM = "paymentterm"
        private val TABLE_TRADING = "trading"
        private val TABLE_LANGUAGE = "language"
        private val TABLE_CUATOMER_CATEGORY = "customer_category"
        private val TABLE_CUATOMER_SUB_CATEGORY = "customer_sub_category"
        private val TABLE_EDS_WAREHOUSE = "eds_warehouse"
        private val TABLE_EDS_ROUTE = "eds_route"
        private val TABLE_EDS_TRADING = "eds_trading"
        private val TABLE_EDS_INFO = "eds_info"

        private val TABLE_DISPLAY_TOOL = "display_tool"
        private val TABLE_DISPLAY_TOOL_ITEM = "display_tool_item"
        private val TABLE_STOCK_POST_HEADER = "stock_post_header"
        private val TABLE_EXPIRY_POST_HEADER = "stock_post_header"
        private val TABLE_STOCK_POST_ITEM = "stock_post_item"
        private val TABLE_SOS_POST_ITEM = "sos_post_item"
        private val TABLE_EXPIRY_POST_ITEM = "expiry_post_item"
        private val TABLE_DER_POST_ITEM = "der_post_item"
        private val TABLE_DER_POST_HEADER = "der_post_header"

        private val TABLE_ROUTE_LIST = "route_list"
        private val TABLE_RIGION_LIST = "rigion_list"
        private val TABLE_SALES_ROUTE_LIST = "sales_route_list"


        private val TABLE_ASSIGN_TASK_LIST = "assign_task_list"
        private val TABLE_ASSIGN_TASK_POST = "assign_task_post"


        private val TABLE_TASK_LIST = "task_list"
        private val TABLE_TASK_LIST_DETAIL = "task_list_detail"
        private val TABLE_PLANOGRAM = "planogram"
        private val TABLE_PLANOGRAM_CUSTOMER = "planogram_customer"
        private val TABLE_PLANOGRAM_POST = "planogram_post"
        private val TABLE_PLANOGRAM_IMAGE = "planogram_image"

        private val TABLE_ITEM_CATEGORY = "item_category"
        private val TABLE_COMPLAINT = "complaint_feedback"
        private val TABLE_COMPLAINT_TYPE = "complaint_feedback_type"
        private val TABLE_PAYMENT_COLLECTION = "payment_collection"


        private val KEY_DISPLAY_TOOL_ID = "display_tool_id"
        private val KEY_DISPLAY_TOOL_NAME = "display_tool_name"
        private val KEY_DISPLAY_ITEM_NAME = "display_itemname"
        private val KEY_DISPLAY_TOOL_CODE = "display_tool_code"
        private val KEY_TOTAL_FACING = "total_facing"
        private val KEY_CAPACITY = "capacity_item"
        private val KEY_ITEM_CATEGORY_ID = "category_id"
        private val KEY_ACTUAL_FACING = "actual_facing"
        private val KEY_SCORE = "score"

        private val KEY_IMAGES1 = "image1"
        private val KEY_IMAGES2 = "image2"

        private val KEY_TASK_ID_POST = "task_id_post"

        private val KEY_FOCUS_ITEM = "is_focusable"


        //Planogram
        private val KEY_PLANOGRAM_ID = "planogram_id"
        private val KEY_PLANOGRAM_NAME = "planogram_name"
        private val KEY_PLANOGRAM_CODE = "planogram_code"
        private val KEY_BEFORE_IMAGE = "before_image"
        private val KEY_AFTER_IMAGE = "after_image"
        private val KEY_VALID_FROM = "valid_from"
        private val KEY_VALID_TO = "valid_to"
        private val KEY_PLANOGRAM_NOTE = "planogram_note"

        //Task
        private val KET_TASK_ASSIGN_CODE = "task_assign_code"
        private val KET_TASK_VALID_FROM = "task_valide_from"
        private val KET_TASK_VALID_TO = "task_valide_to"
        private val KET_TASK_SALESMEN_NAME = "task_salesmen_name"
        private val KET_TASK_SALESMEN_CODE = "task_salesmen_code"

        private val KET_TASK_ID = "task_id"
        private val KET_TASK_CODE = "task_code"
        private val KET_TASK_NAME = "task_name"
        private val KET_TASK_DESCRIPTION = "task_description"
        private val KET_TASK_STATUS = "task_status"
        private val KEY_TASK_DATE = "task_date"

        private val KEY_WAREHOUSE_ID = "eds_warehouse_id"
        private val KEY_WAREHOUSE_CODE = "eds_warehouse_code"
        private val KEY_WAREHOUSE_NAME = "eds_warehouse_name"
        private val KEY_ESTIMATED_SCALE = "estimated_scale"


        private val KEY_ID = "id"
        private val KEY_ITEM_ID = "item_id"
        private val KEY_ITEM_CODE = "item_code"
        private val KEY_ITEM_NAME = "item_name"
        private val KEY_ITEM_TYPE = "item_type"
        private val KEY_ITEM_TYPE_ID = "item_type_id"
        private val KEY_ITEM_BARCODE = "item_barcode"
        private val KEY_ITEM_VAT_PERC = "item_vat_percent"
        private val KEY_ITEM_LOWER_UNIT = "lower_unit"
        private val KEY_ITEM_BRAND_ID = "brand_id"
        private val KEY_ITEM_MAIN_BRAND_ID = "main_brand_id"
        private val KEY_ITEM_MAIN_CATEGORY_ID = "main_category_id"
        private val KEY_MATERIAL_CATEGORY_ID = "material_category_id"
        private val KEY_UOM_ID = "uom_id"
        private val KEY_UOM_NAME = "uom_nname"
        private val KEY_UOM_UPC = "uom_upc"
        private val KEY_UOM_PRICE = "uom_price"
        private val TABLE_DISCOUNT_ITEM = "discount_item"
        private val TABLE_DISCOUNT_RANGE = "discount_range"
        private val TABLE_DISCOUNT_MATERIALS = "discount_material"
        private val TABLE_DISCOUNT_CUSTOMER = "discount_customer"

        private val TABLE_DISCOUNT_ITEM_CATEGORY = "discount_category_item"
        private val TABLE_DISCOUNT_RANGE_CATEGORY = "discount_category_range"
        private val KEY_NEW_PRICE = "new_price"
        private val KEY_CURRENT_PRICE = "current_price"
        private val KEY_DAMAGED_QTY = "damaged_qty"
        private val KEY_EXPIRY_QTY = "expiry_qty"
        private val KEY_SAMPLE_MATERIAL_PERMISSION = "sample_material_permission"


        private val KEY_SALEABLE_QTY = "salebale_qty"
        private val KEY_OUT_OF_STOCK = "out_of_stock"
        private val KEY_MARCHANT_ID = "marchant_id"
        private val KEY_VISITED_DATE = "visited_date_mar"

        private val KEY_BANK_CODE = "bank_code"
        private val KEY_BANK_ID = "bank_id"
        private val KEY_BANK_NAME = "bank_name"
        private val KEY_BRAND_ID = "brand_id"
        private val KEY_BRAND_NAME = "brand_name"
        private val KEY_BRAND_CODE = "brand_code"
        private val KEY_GROUP_ID = "group_id"
        private val KEY_ACCOUNT_NUMBER = "account_number"

        private val KEY_DUE_ON = "due_on"
        private val KEY_TRN_NO = "trn_no"


        //Complaint Filed
        private val KEY_COMPLAINT_ID = "complaint_id"
        private val KEY_FEEDBACK_TITLE = "title"
        private val KEY_DESCRIPTION = "description"
        private val KEY_COMPLAINT_STATUS = "status"
        private val KEY_IMAGES = "images"
        private val KEY_RESPONDED_NAME = "respond_name"
        private val KEY_RESPONDED_MESSAGE = "respond_message"
        private val KEY_RESPONDED_DATE = "respond_date"
        private val KEY_COMPLAINT_TYPE_ID = "complaint_type_id"
        private val KEY_COMPLAINT_TYPE_CODE = "complaint_type_code"
        private val KEY_COMPLAINT_TYPE_NAME = "complaint_type_name"

        private val KEY_CUSTOMER_ID = "customer_id"
        private val KEY_CUSTOMER_CODE = "customer_code"
        private val KEY_CUSTOMER_NAME = "customer_name"
        private val KEY_OWNER_NAME = "owner_name"
        private val KEY_OWNER_CONTACT = "owner_contact"
        private val KEY_OWNER_BUSINESS_NAME = "owner_business_name"
        private val KEY_OUTLET_TAG = "outlet_tag"
        private val KEY_STOCK_HOLDING = "stock_holding"
        private val KEY_STOCK_REVENUE = "stock_revenue"
        private val KEY_CUSTOMER_TYPE = "customer_type_id"
        private val KEY_EDS_CUSTOMER_TYPE = "customer_edstype_id"
        private val KEY_PAYMENT_TYPE = "payment_type"
        private val KEY_CUSTOMER_EMAIL = "customer_email"
        private val KEY_CUSTOMER_PHONE = "customer_phone"
        private val KEY_CUSTOMER_TRN = "customer_trn"
        private val KEY_CATEGORY_ID = "category_id"
        private val KEY_CATEGORY_NAME = "category_name"
        private val KEY_CATEGORY_SUB_ID = "category_sub_id"
        private val KEY_CATEGORY_SUB_NAME = "category_sub_name"
        private val KEY_CATEGORY_SUB_CODE = "category_sub_code"
        private val KEY_CREDIT_DAYS = "credit_day"
        private val KEY_CREDIT_LIMIT = "credit_limit"
        private val KEY_REGION_ID = "region_id"
        private val KEY_REGION_NAME = "region_name"
        private val KEY_PAYMENT_ID = "payment_id"
        private val KEY_PAYMENT_NAME = "payment_name"
        private val KEY_PAYMENT_CODE = "payment_code"
        private val KEY_SUB_REGION_ID = "sub_region_id"
        private val KEY_SUB_REGION_NAME = "sub_region_name"
        private val KEY_ROUTE_ID = "route_id"
        private val KEY_ROUTE_COdE = "route_code"
        private val KEY_ROUTE_COMPANY_ID = "route_company_id"
        private val KEY_ROUTE_DESCRIPTION = "route_description"
        private val KEY_RIGION_ID = "rigion_id"
        private val KEY_RIGION_CODE = "rigion_code"
        private val KEY_RIGION_NAME = "rigion_name"
        private val KEY_ROUTE_NAME = "route_name"
        private val KEY_ADDRESS = "address"
        private val KEY_COUNTRY_ID = "country_id"
        private val KEY_COUNTRY = "country_name"
        private val KEY_CITY_ID = "city_id"
        private val KEY_CITY_NAME = "city_name"
        private val KEY_RADIUS = "radius"
        private val KEY_EFRIS_TYPE = "efris_typw"
        private val KEY_LATITUDE = "latitude"
        private val KEY_LONGITUDE = "longitude"
        private val KEY_OUTSTANDING = "outstanding"
        private val DATA_MARK_POST = "mark_for_post"
        private val KEY_TRADING_ID = "trading_id"
        private val KEY_TRADING = "trading_name"
        private val KEY_TRADING_CODE = "trading_code"
        private val KEY_LANGUAGE = "language"
        private val KEY_LANGUAGE_ID = "language_id"
        private val KEY_SALESMAIN_ID = "salesmain_id"
        private val KEY_CHECK_IN_TIME = "checkin_time"
        private val KEY_CHECK_OUT_TIME = "checkout_time"
        private val KEY_SHOP_OPEN = "shop_open"
        private val KEY_USED_PASS = "used_pass"
        private val KEY_PLAN_VISITE = "plan_visit"
        private val KEY_PLAN_ID = "plan_id"
        private val KEY_OFF_VISITED_ID = "off_visited_id"
        private val KEY_MODFICATION_TYPE = "modification_type"


        //Graph
        private val KEY_GROSS_SALES = "gross_sales"
        private val KEY_NET_SALES = "net_sale"
        private val KEY_GRAPH_DISCOUNT = "graph_discount"
        private val KEY_TAX = "graph_tax"
        private val KEY_GRAPH_TYPE = "graph_type"
        private val KEY_GRAPH_DAY = "graph_day"
        private val KEY_GRAPH_TOTAL = "graph_total"

        //discount
        private val KEY_DISCOUNT_CODE = "disocunt_code"
        private val KEY_DISCOUNT_NAME = "discount_name"
        private val KEY_DISCOUNT_FROM_DATE = "discount_from_date"
        private val KEY_DISCOUNT_TO_DATE = "discount_to_date"
        private val KEY_DISCOUNT_BASEDON = "discount_baseon"
        private val KEY_CAT_DISTRIBUTION = "cat_distribution"
        private val KEY_DISTRIBUTION = "distribution"
        private val KEY_CAT_CUSTOMER_SEGMENT = "cat_customer_segment"
        private val KEY_CAT_REGION = "cat_region"

        //category
//        private val KEY_CATEGORY_ID = "cat_id"
//        private val KEY_CATEGORY_NAME = "cat_name"
        private val KEY_DISCOUNT_TYPE = "discount_type"
        private val KEY_LOWER_RANGE = "lower_range"
        private val KEY_UPPER_RANGE = "upper_range"
        private val KEY_DISCOUNT_VALUE = "dicount_val"


        //Visited Field
        private val KEY_START_TIME = "start_time"
        private val KEY_END_TIME = "end_time"
        private val KEY_REASON = "reason"
        private val KEY_IS_SEQUENCE = "is_sequence"
        private val KEY_CLOSE_COMMENT = "comment"
        private val KEY_ACTIVITY_NAME = "activity_name"
        private val KEY_ACTIVITY_ACTION = "activity_action"
        private val KEY_ACTIVITY_ID = "activity_id"
        private val KEY_VISITED_ID = "visted_id"
        private val DATA_MARK_FOR_POST = "mark_for_post"

        private val KEY_LOAD_ID = "load_id"
        private val KEY_LOAD_NO = "load_no"
        private val KEY_DATE = "date"
        private val ORDER_AMOUNT = "order_amount"
        private val KEY_IS_VERIFY = "is_verify"
        private val KEY_DISPLAY_UOM = "display_uom"
        private val KEY_STATUS = "status"
        private val KEY_SIGN = "signature"
        private val KEY_APPROVE_QTY = "approve_qty"
        private val KEY_IS_DELETED = "is_deleted"

        private val KEY_BEFORE_60K = "before_60"
        private val KEY_ABOVE_60K = "above_60"

        private val KEY_QTY = "qty"
        private val KEY_BASE_QTY = "base_qty"
        private val KEY_TOTAL = "total_amount"
        private val KEY_IS_POSTED = "is_posted"
        private val KEY_IS_UPDATE = "is_update"
        private val KEY_REMAIN_QTY = "remain_qty"
        private val KEY_BASIC_AMT = "basic_amt"

        private val KEY_EXPIRY_DATE = "expiry_date"

        //Transaction table columns
        private val TR_TYPE = "tr_type"
        private val TR_DATE = "tr_date_time"
        private val TR_CUSTOMER_NUM = "tr_customer_num"
        private val TR_CUSTOMER_NAME = "tr_customer_name"
        private val TR_SALESMAN_ID = "tr_salesman_id"
        private val TR_INVOICE_ID = "tr_invoice_id"
        private val TR_EXCHANGE_ID = "tr_exchange_id"
        private val TR_ORDER_ID = "tr_order_id"
        private val TR_EXPENSE_ID = "tr_expense_id"
        private val TR_COLLECTION_ID = "tr_collection_id"
        private val TR_PYAMENT_ID = "tr_pyament_id"
        private val TR_IS_POSTED = "tr_is_posted"
        private val TR_MESSAGE = "tr_error_message"
        private val KEY_DATA = "data"

        private val KEY_INVOICE_NO = "invoice_no"
        private val KEY_GROSS = "gross_value"
        private val KEY_VAT = "vat_value"
        private val KEY_NET = "net_value"
        private val KEY_DISCOUNT = "discount_value"
        private val KEY_DISCOUNT_ID = "discount_id"
        private val KEY_REMARK = "remark"
        private val KEY_ORDER_NO = "order_no"
        private val KEY_ORDER_ID = "order_id"
        private val KEY_DELIVERY_DATE = "delivery_date"
        private val KEY_LOAD_STATUS = "load_status"
        private val KEY_FDN_No = "fdn_no"
        private val KEY_FDN_QR = "fdn_qr"
        private val KEY_FDN_VERIFY_CODE = "fdn_verify_code"
        private val KEY_RETURN_INVOICE_TYPE = "minvoicereturn_type"
        private val KEY_IS_EXCHANGE = "mIsExchange"
        private val KEY_INVOICE_DRAFT = "invoice_no_draft"
        private val KEY_PAYMENT_MODE = "payment_mode_invoice"
        private val KEY_TRIP_ID = "trip_id"

        private val KEY_RETURN_TYPE = "return_type"
        private val KEY_REASON_ID = "reason_id"
        private val KEY_RETURN_TYPE_ID = "return_type_id"
        private val KEY_REASON_NANE = "reason_name"
        private val KEY_REASON_CODE = "reason_code"

        private val KEY_EXPENSE_CODE = "expence_code"
        private val KEY_EXPENSE_ID = "expense_id"
        private val KEY_EXPENSE_NANE = "expense_name"

        private val KEY_EXCHANGE_NO = "exchange_no"

        private val KEY_EXPENSE_NO = "expense_no"
        private val KEY_EXPENSE_TYPE_ID = "expense_type_id"
        private val KEY_EXPENSE_TYPE = "expense_type"
        private val KEY_CURRENCY = "currency"
        private val KEY_IMAGE1 = "image1"
        private val KEY_IMAGE2 = "image2"
        private val KEY_IMAGE3 = "image3"
        private val KEY_COMMENT = "comment"
        private val KEY_EDS_CODE = "eds_code"
        private val KEY_EXPENSE_AMOUNT = "amount"
        private val KEY_CUSTOMER_STATUS = "cust_status"

        private val KEY_COMPETITOR_NO = "competitior_no"
        private val KEY_COMPANY_NAME = "company_name"
        private val KEY_ITEM_PRICE = "competitior_item_price"
        private val KEY_PROMOTION = "comp_promotion"

        private val KEY_COMPANY_ID = "company_id"
        private val KEY_PRICING_PLAN_NAME = "pricing_planname"
        private val KEY_PRICING_VALID_FROM = "pricing_planvalid_from"
        private val KEY_PRICING_VALID_TO = "pricing_planvalid_to"
        private val KEY_PRICING_CUSTOMER_SEGMENT = "pricing_plan_cust_segment"


        private val KEY_PENDING_AMT = "pending_amt"
        private val KEY_PAID_AMT = "paid_amt"
        private val KEY_TOTAL_AMT = "total_amt"
        private val KEY_INVOICE_ID = "invoice_id"
        private val KEY_OUTS_ID = "outstanding_id"

        private val KEY_COLLECTION_NO = "collection_no"
        private val KEY_COL_TYPE = "col_type"
        private val KEY_COL_FROM = "col_from"
        private val KEY_CHEQUE_NO = "cheque_no"
        private val KEY_CHEQUE_DATE = "cheque_date"
        private val KEY_BANK = "bank"

        private val KEY_MOBILE_NUMBER = "mobile_number"
        private val KEY_MOBILE_NAME = "mobile_name"

        private val KEY_UNLOAD_NO = "unload_no"
        private val KEY_UNLOAD_TYPE = "unload_type"

        private val QUESTION_ID = "question_id"
        private val QUESTION = "question"
        private val QUESTION_TYPE = "question_type"
        private val SELECT_BASE_QUESTION = "select_base_question"
        private val SURVEY_NAME = "survey_name"
        private val SURVEY_ID = "survey_id"
        private val KEY_UNIQUE_ID = "unique_id"
        private val ANSWER_TEXT = "answer_text"

        private val DELIVERY_ID = "delivery_id"
        private val DELIVERY_NO = "delivery_no"
        private val DELIVERY_STATUS = "delivery_status"

        private val KEY_MENU_NAME = "menu_name"
        private val KEY_MENU_ID = "menu_name_id"
        private val KEY_MENU_ICON = "menu_name_icon"

        private val KEY_CASH_NO = "cash_no"
        private val KEY_DEPOSIT_AMOUNT = "deposit_amount"
        private val KEY_DEPOSIT_DATE = "deposit_date"
        private val KEY_AGENT_NO = "agent_no"
        private val KEY_AGENT_NAME = "agent_name"
        private val KEY_REG_NAME = "reg_name"
        private val KEY_MOBILE_LINE = "mobile_line"
        private val KEY_BRANCH = "brach_name"
        private val KEY_DEPOSIT_TYPE = "deposit_type"


    }

    override fun onCreate(db: SQLiteDatabase?) {
        //TODO("Not yet implemented")


        val CREATE_MENU_NAVIGATION_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_MENU_NAVIGATION + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_MENU_NAME + " TEXT," + KEY_MENU_ID + " TEXT,"
                    + KEY_MENU_ICON + " TEXT" + ")")
        val CREATE_MENU_CUSTOMER_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_MENU_CUSTOMER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_MENU_NAME + " TEXT," + KEY_MENU_ID + " TEXT,"
                + KEY_MENU_ICON + " TEXT" + ")")

        val CREATE_ITEM_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_ITEM + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ITEM_CODE + " TEXT," + KEY_ITEM_ID + " TEXT,"
                + KEY_ITEM_NAME + " TEXT," + KEY_ITEM_TYPE + " TEXT," + KEY_ITEM_BARCODE + " TEXT,"
                + KEY_ITEM_TYPE_ID + " TEXT," + KEY_ITEM_BRAND_ID + " TEXT,"
                + KEY_ITEM_VAT_PERC + " TEXT," + KEY_MATERIAL_CATEGORY_ID + " TEXT," + KEY_SAMPLE_MATERIAL_PERMISSION + " TEXT,"
                + KEY_FOCUS_ITEM + " TEXT,"
                + KEY_ITEM_LOWER_UNIT + " TEXT" + ")")

        val CREATE_ITEM_UOM_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_ITEM_UOM + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT,"
                + KEY_UOM_NAME + " TEXT," + KEY_UOM_UPC + " TEXT,"
                + KEY_UOM_PRICE + " TEXT" + ")")

        val CREATE_BRAND_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_BRAND + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_BRAND_ID + " TEXT,"
                + KEY_BRAND_CODE + " TEXT,"
                + KEY_BRAND_NAME + " TEXT" + ")")

        val CREATE_BANK_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_BANK + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_BANK_CODE + " TEXT," + KEY_BANK_ID + " TEXT,"
                + KEY_ACCOUNT_NUMBER + " TEXT," + KEY_BRANCH + " TEXT,"
                + KEY_ADDRESS + " TEXT,"
                + KEY_BANK_NAME + " TEXT" + ")")

        val CREATE_NEW_PRICE_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_NEW_PRICE + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ITEM_ID + " TEXT,"
                + KEY_ITEM_NAME + " TEXT," + KEY_NEW_PRICE + " TEXT,"
                + KEY_CURRENT_PRICE + " TEXT," + KEY_UOM_ID + " TEXT,"
                + KEY_UOM_NAME + " TEXT," + KEY_MATERIAL_CATEGORY_ID + " TEXT,"
                + KEY_ITEM_CODE + " TEXT,"
                + KEY_GROUP_ID + " TEXT," + KEY_BRAND_ID + " TEXT"
                + ")")


        val CREATE_NEW_PRICE_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_NEW_PRICE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_COMPANY_ID + " TEXT,"
                    + KEY_PRICING_PLAN_NAME + " TEXT," + KEY_PRICING_VALID_FROM + " TEXT,"
                    + KEY_PRICING_VALID_TO + " TEXT," + KEY_PRICING_CUSTOMER_SEGMENT + " TEXT"
                    + ")")

        val CREATE_PAYMENTTERM_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_PAYMENTTERM + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_PAYMENT_ID + " TEXT," + KEY_PAYMENT_NAME + " TEXT," + KEY_PAYMENT_CODE + " TEXT"
                + ")")
        val CREATE_TRADING_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_TRADING + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_TRADING_ID + " TEXT," + KEY_TRADING + " TEXT,"
                + KEY_TRADING_CODE + " TEXT"
                + ")")

        val CREATE_EDS_TRADING_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_EDS_TRADING + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_TRADING_ID + " TEXT," + KEY_TRADING + " TEXT," + KEY_TRADING_CODE + " TEXT,"
                + KEY_ROUTE_ID + " TEXT"
                + ")")

        val CREATE_EDS_INFO_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_EDS_INFO + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_EDS_CODE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_MOBILE_NUMBER + " TEXT,"
                + KEY_CUSTOMER_NAME + " TEXT,"
                + KEY_CUSTOMER_CODE + " TEXT"
                + ")")

        val CREATE_EDS_WAREHOUSE_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_EDS_WAREHOUSE + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_WAREHOUSE_ID + " TEXT," + KEY_WAREHOUSE_CODE + " TEXT,"
                + KEY_WAREHOUSE_NAME + " TEXT"
                + ")")

        val CREATE_EDS_ROUTE_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_EDS_ROUTE + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_ROUTE_ID + " TEXT," + KEY_ROUTE_COdE + " TEXT," + KEY_ROUTE_NAME + " TEXT,"
                + KEY_WAREHOUSE_ID + " TEXT"
                + ")")

        val CREATE_LANGUAGE_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_LANGUAGE + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_LANGUAGE_ID + " TEXT," + KEY_LANGUAGE + " TEXT"
                + ")")
        val CREATE_CUSTOMER_CATEGORY_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_CUATOMER_CATEGORY + "("
                    + KEY_ID + " INTEGER PRIMARY KEY,"
                    + KEY_CATEGORY_ID + " TEXT," + KEY_CUSTOMER_TYPE + " TEXT"
                    + ")")

        val CREATE_CUSTOMER_SUB_CATEGORY_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_CUATOMER_SUB_CATEGORY + "("
                    + KEY_ID + " INTEGER PRIMARY KEY,"
                    + KEY_CATEGORY_ID + " TEXT," + KEY_CATEGORY_SUB_ID + " TEXT," + KEY_CATEGORY_SUB_NAME + " TEXT,"
                    + KEY_CATEGORY_NAME + " TEXT,"
                    + KEY_CATEGORY_SUB_CODE + " TEXT," + KEY_STATUS + " TEXT"
                    + ")")


        val CREATE_REASON_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_REASON + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_REASON_ID + " TEXT,"
                + KEY_REASON_NANE + " TEXT," + KEY_RETURN_TYPE_ID + " TEXT,"
                + KEY_RETURN_TYPE + " TEXT" + ")")

        val CREATE_SHOP_CLOSE_REASON_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SHOP_CLOSE_REASON + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_REASON_ID + " TEXT,"
                    + KEY_REASON_NANE + " TEXT," + KEY_STATUS + " TEXT,"
                    + KEY_REASON_CODE + " TEXT" + ")")


        val CREATE_GRAPH_HEADER_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_GRAPH_HEADER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_GROSS_SALES + " TEXT,"
                + KEY_NET_SALES + " TEXT," + KEY_GRAPH_DISCOUNT + " TEXT," + KEY_GRAPH_TYPE + " TEXT,"
                + KEY_TAX + " TEXT" + ")")

        val CREATE_ROUTE_GRAPH_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ROUTE_GRAPH_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_GROSS_SALES + " TEXT,"
                    + KEY_NET_SALES + " TEXT," + KEY_GRAPH_DISCOUNT + " TEXT," + KEY_GRAPH_TYPE + " TEXT,"
                    + KEY_TAX + " TEXT," + KEY_ROUTE_ID + " TEXT,"
                    + KEY_ROUTE_COdE + " TEXT" + ")")

        val CREATE_ROUTE_GRAPH_DATA_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ROUTE_GRAPH_DATA + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_GRAPH_DAY + " TEXT," + KEY_GRAPH_TYPE + " TEXT,"
                    + KEY_GRAPH_TOTAL + " TEXT" + ")")

        val CREATE_ROUTE_WISE_SALES_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_ROUTE_SALES + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_GROSS_SALES + " TEXT,"
                + KEY_NET_SALES + " TEXT," + KEY_GRAPH_DISCOUNT + " TEXT," + KEY_ROUTE_ID + " TEXT,"
                + KEY_ROUTE_COdE + " TEXT,"
                + KEY_TAX + " TEXT" + ")")

        val CREATE_ROUTE_WISE_ORDER_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_ROUTE_ORDER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_GROSS_SALES + " TEXT,"
                + KEY_NET_SALES + " TEXT," + KEY_GRAPH_DISCOUNT + " TEXT," + KEY_ROUTE_ID + " TEXT,"
                + KEY_ROUTE_COdE + " TEXT,"
                + KEY_TAX + " TEXT" + ")")


        val CREATE_GRAPH_DATA_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_GRAPH_DATA + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_GRAPH_DAY + " TEXT," + KEY_GRAPH_TYPE + " TEXT,"
                + KEY_GRAPH_TOTAL + " TEXT" + ")")

        val CREATE_EXPENSE_TYPE_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSE_TYPE + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_EXPENSE_ID + " TEXT,"
                + KEY_EXPENSE_CODE + " TEXT,"
                + KEY_EXPENSE_NANE + " TEXT" + ")")

        val CREATE_EXPENSE_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSE + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_EXPENSE_NO + " TEXT UNIQUE,"
                + KEY_EXPENSE_TYPE + " TEXT," + KEY_EXPENSE_TYPE_ID + " TEXT," + KEY_DATE + " TEXT,"
                + KEY_EXPENSE_AMOUNT + " TEXT," + KEY_COMMENT + " TEXT," + KEY_CURRENCY + " TEXT," + KEY_IMAGE1 + " TEXT,"
                + KEY_IMAGE2 + " TEXT," + KEY_IMAGE3 + " TEXT," + KEY_ROUTE_ID + " TEXT,"
                + KEY_TRIP_ID + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_COMPETITOR_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_COMPETITOR + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_COMPETITOR_NO + " TEXT,"
                + KEY_COMPANY_NAME + " TEXT," + KEY_BRAND_NAME + " TEXT," + KEY_ITEM_NAME + " TEXT,"
                + KEY_ITEM_PRICE + " TEXT," + KEY_PROMOTION + " TEXT," + KEY_COMMENT + " TEXT," + KEY_IMAGE1 + " TEXT,"
                + KEY_IMAGE2 + " TEXT," + KEY_IMAGE3 + " TEXT," + KEY_ROUTE_ID + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_DELIVERY_POST_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_DELIVERY_POST + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ORDER_NO + " TEXT,"
                + KEY_DATE + " TEXT," + KEY_IMAGE1 + " TEXT,"
                + KEY_IMAGE2 + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")


        val CREATE_CASH_DEPOSIT_POST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_CASH_DEPOSIT + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CASH_NO + " TEXT,"
                    + KEY_COMMENT + " TEXT," + KEY_DEPOSIT_AMOUNT + " TEXT,"
                    + KEY_DEPOSIT_DATE + " TEXT," + KEY_AGENT_NO + " TEXT," + KEY_AGENT_NAME + " TEXT,"
                    + KEY_REG_NAME + " TEXT," + KEY_MOBILE_NUMBER + " TEXT," + KEY_MOBILE_LINE + " TEXT,"
                    + KEY_ADDRESS + " TEXT," + KEY_BRANCH + " TEXT," + KEY_BANK + " TEXT,"
                    + KEY_DEPOSIT_TYPE + " TEXT," + KEY_LATITUDE + " TEXT," + KEY_LONGITUDE + " TEXT,"
                    + KEY_IMAGES + " TEXT," + KEY_STATUS + " TEXT," + KEY_BANK_NAME + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_CUSTOMER_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_CUSTOMER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT,"
                + KEY_CUSTOMER_NAME + " TEXT," + KEY_CUSTOMER_EMAIL + " TEXT," + KEY_CUSTOMER_PHONE + " TEXT,"
                + KEY_CUSTOMER_TRN + " TEXT," + KEY_CUSTOMER_TYPE + " TEXT,"
                + KEY_CATEGORY_ID + " TEXT," + KEY_CATEGORY_NAME + " TEXT,"
                + KEY_CREDIT_DAYS + " TEXT," + KEY_CREDIT_LIMIT + " TEXT,"
                + KEY_REGION_ID + " TEXT," + KEY_REGION_NAME + " TEXT,"
                + KEY_PAYMENT_ID + " TEXT," + KEY_LANGUAGE + " TEXT," + KEY_OWNER_NAME + " TEXT,"
                + KEY_SUB_REGION_ID + " TEXT," + KEY_SUB_REGION_NAME + " TEXT,"
                + KEY_ROUTE_ID + " TEXT," + KEY_ADDRESS + " TEXT," + KEY_LANGUAGE_ID + " TEXT,"
                + KEY_COUNTRY_ID + " TEXT," + KEY_COUNTRY + " TEXT,"
                + KEY_CITY_ID + " TEXT," + KEY_CITY_NAME + " TEXT,"
                + KEY_LATITUDE + " TEXT," + KEY_LONGITUDE + " TEXT,"
                + KEY_RADIUS + " TEXT," + KEY_OUTSTANDING + " TEXT," + KEY_EFRIS_TYPE + " TEXT,"
                + KEY_TRADING_ID + " TEXT," + KEY_TRADING + " TEXT,"
                + KEY_OWNER_CONTACT + " TEXT," + KEY_OWNER_BUSINESS_NAME + " TEXT,"
                + KEY_OUTLET_TAG + " TEXT," + KEY_STOCK_HOLDING + " TEXT," + KEY_STOCK_REVENUE + " TEXT,"
                + KEY_CATEGORY_SUB_ID + " TEXT," + KEY_COMMENT + " TEXT," + KEY_EDS_CUSTOMER_TYPE + " TEXT,"
                + KEY_EDS_CODE + " TEXT," + KEY_STATUS + " TEXT,"
                + KEY_BEFORE_60K + " TEXT,"
                + KEY_ABOVE_60K + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_PENDING_CUSTOMER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_PENDING_CUSTOMER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT UNIQUE,"
                    + KEY_CUSTOMER_NAME + " TEXT," + KEY_CUSTOMER_EMAIL + " TEXT," + KEY_CUSTOMER_PHONE + " TEXT,"
                    + KEY_CUSTOMER_TRN + " TEXT," + KEY_CUSTOMER_TYPE + " TEXT,"
                    + KEY_CATEGORY_ID + " TEXT," + KEY_CATEGORY_NAME + " TEXT,"
                    + KEY_CREDIT_DAYS + " TEXT," + KEY_CREDIT_LIMIT + " TEXT,"
                    + KEY_REGION_ID + " TEXT," + KEY_REGION_NAME + " TEXT,"
                    + KEY_PAYMENT_ID + " TEXT," + KEY_LANGUAGE + " TEXT," + KEY_OWNER_NAME + " TEXT,"
                    + KEY_SUB_REGION_ID + " TEXT," + KEY_SUB_REGION_NAME + " TEXT,"
                    + KEY_ROUTE_ID + " TEXT," + KEY_ADDRESS + " TEXT," + KEY_LANGUAGE_ID + " TEXT,"
                    + KEY_COUNTRY_ID + " TEXT," + KEY_COUNTRY + " TEXT,"
                    + KEY_CITY_ID + " TEXT," + KEY_CITY_NAME + " TEXT,"
                    + KEY_LATITUDE + " TEXT," + KEY_LONGITUDE + " TEXT,"
                    + KEY_RADIUS + " TEXT," + KEY_OUTSTANDING + " TEXT,"
                    + KEY_TRADING_ID + " TEXT," + KEY_TRADING + " TEXT,"
                    + KEY_MODFICATION_TYPE + " TEXT," + KEY_EFRIS_TYPE + " TEXT," + KEY_IMAGE1 + " TEXT," + KEY_CUSTOMER_STATUS + " TEXT," + KEY_CATEGORY_SUB_ID + " TEXT,"
                    + KEY_OWNER_CONTACT + " TEXT," + KEY_OWNER_BUSINESS_NAME + " TEXT,"
                    + KEY_OUTLET_TAG + " TEXT," + KEY_STOCK_HOLDING + " TEXT," + KEY_STOCK_REVENUE + " TEXT,"
                    + KEY_COMMENT + " TEXT," + KEY_EDS_CUSTOMER_TYPE + " TEXT,"
                    + KEY_ESTIMATED_SCALE + " TEXT,"
                    + KEY_EDS_CODE + " TEXT," + KEY_STATUS + " TEXT," + KEY_WAREHOUSE_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_PENDING_EDS_CUSTOMER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EDS_CUTOMER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT,"
                    + KEY_CUSTOMER_NAME + " TEXT," + KEY_CUSTOMER_EMAIL + " TEXT," + KEY_CUSTOMER_PHONE + " TEXT,"
                    + KEY_CUSTOMER_TRN + " TEXT," + KEY_CUSTOMER_TYPE + " TEXT,"
                    + KEY_CATEGORY_ID + " TEXT," + KEY_CATEGORY_NAME + " TEXT,"
                    + KEY_CREDIT_DAYS + " TEXT," + KEY_CREDIT_LIMIT + " TEXT,"
                    + KEY_REGION_ID + " TEXT," + KEY_REGION_NAME + " TEXT,"
                    + KEY_PAYMENT_ID + " TEXT," + KEY_LANGUAGE + " TEXT," + KEY_OWNER_NAME + " TEXT,"
                    + KEY_OWNER_CONTACT + " TEXT," + KEY_OWNER_BUSINESS_NAME + " TEXT,"
                    + KEY_OUTLET_TAG + " TEXT," + KEY_STOCK_HOLDING + " TEXT," + KEY_STOCK_REVENUE + " TEXT,"
                    + KEY_SUB_REGION_ID + " TEXT," + KEY_SUB_REGION_NAME + " TEXT,"
                    + KEY_ROUTE_ID + " TEXT," + KEY_ADDRESS + " TEXT," + KEY_LANGUAGE_ID + " TEXT,"
                    + KEY_COUNTRY_ID + " TEXT," + KEY_COUNTRY + " TEXT,"
                    + KEY_CITY_ID + " TEXT," + KEY_CITY_NAME + " TEXT,"
                    + KEY_LATITUDE + " TEXT," + KEY_LONGITUDE + " TEXT,"
                    + KEY_RADIUS + " TEXT," + KEY_OUTSTANDING + " TEXT,"
                    + KEY_TRADING_ID + " TEXT," + KEY_TRADING + " TEXT,"
                    + KEY_ESTIMATED_SCALE + " TEXT,"
                    + KEY_MODFICATION_TYPE + " TEXT," + KEY_EFRIS_TYPE + " TEXT," + KEY_IMAGE1 + " TEXT," + KEY_CUSTOMER_STATUS + " TEXT," + KEY_CATEGORY_SUB_ID + " TEXT,"
                    + KEY_COMMENT + " TEXT," + KEY_EDS_CODE + " TEXT," + KEY_STATUS + " TEXT," + KEY_WAREHOUSE_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_PLAN_CUSTOMER_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_PLAN_CUSTOMER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT,"
                + KEY_CUSTOMER_NAME + " TEXT," + KEY_CUSTOMER_EMAIL + " TEXT," + KEY_CUSTOMER_PHONE + " TEXT,"
                + KEY_CUSTOMER_TRN + " TEXT," + KEY_CUSTOMER_TYPE + " TEXT,"
                + KEY_CATEGORY_ID + " TEXT," + KEY_CATEGORY_NAME + " TEXT,"
                + KEY_CREDIT_DAYS + " TEXT," + KEY_CREDIT_LIMIT + " TEXT,"
                + KEY_REGION_ID + " TEXT," + KEY_REGION_NAME + " TEXT,"
                + KEY_PAYMENT_ID + " TEXT," + KEY_LANGUAGE + " TEXT," + KEY_OWNER_NAME + " TEXT,"
                + KEY_SUB_REGION_ID + " TEXT," + KEY_SUB_REGION_NAME + " TEXT,"
                + KEY_ROUTE_ID + " TEXT," + KEY_ADDRESS + " TEXT," + KEY_LANGUAGE_ID + " TEXT,"
                + KEY_COUNTRY_ID + " TEXT," + KEY_COUNTRY + " TEXT,"
                + KEY_CITY_ID + " TEXT," + KEY_CITY_NAME + " TEXT,"
                + KEY_LATITUDE + " TEXT," + KEY_LONGITUDE + " TEXT,"
                + KEY_RADIUS + " TEXT," + KEY_OUTSTANDING + " TEXT,"
                + KEY_TRADING_ID + " TEXT," + KEY_TRADING + " TEXT," + KEY_EFRIS_TYPE + " TEXT,"
                + KEY_OWNER_CONTACT + " TEXT," + KEY_OWNER_BUSINESS_NAME + " TEXT,"
                + KEY_OUTLET_TAG + " TEXT," + KEY_STOCK_HOLDING + " TEXT," + KEY_STOCK_REVENUE + " TEXT,"
                + KEY_CATEGORY_SUB_ID + " TEXT," + KEY_COMMENT + " TEXT," + KEY_EDS_CUSTOMER_TYPE + " TEXT,"
                + KEY_EDS_CODE + " TEXT," + KEY_STATUS + " TEXT,"
                + KEY_BEFORE_60K + " TEXT,"
                + KEY_ABOVE_60K + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_LOAD_REQUEST_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_LOAD_REQUEST_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_LOAD_NO + " TEXT," + KEY_LOAD_ID + " TEXT,"
                    + KEY_DATE + " TEXT," + ORDER_AMOUNT + " TEXT," + KEY_IS_POSTED + " TEXT,"
                    + KEY_STATUS + " TEXT," + KEY_SIGN + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_LOAD_REQUEST_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_LOAD_REQUEST_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_LOAD_NO + " TEXT,"
                    + KEY_LOAD_ID + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT," + KEY_BASE_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_APPROVE_QTY + " TEXT,"
                    + KEY_TOTAL + " TEXT" + ")")

        val CREATE_INVOICE_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_INVOICE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + KEY_INVOICE_NO + " TEXT UNIQUE,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_FDN_No + " TEXT," + KEY_FDN_VERIFY_CODE + " TEXT," + KEY_FDN_QR + " TEXT,"
                    + KEY_IS_EXCHANGE + " TEXT,"
                    + KEY_IS_POSTED + " TEXT,"
                    + KEY_INVOICE_DRAFT + " TEXT,"
                    + KEY_PAYMENT_MODE + " TEXT,"
                    + KEY_DISCOUNT_TYPE + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_INVOICE_DIRECT_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_INVOICE_DIRECT_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT UNIQUE,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_FDN_No + " TEXT," + KEY_FDN_VERIFY_CODE + " TEXT," + KEY_FDN_QR + " TEXT,"
                    + KEY_CUSTOMER_TYPE + " TEXT," + KEY_COLLECTION_NO + " TEXT,"
                    + KEY_PAYMENT_TYPE + " TEXT," + KEY_PAID_AMT + " TEXT," + KEY_COL_TYPE + " TEXT," + KEY_COL_FROM + " TEXT,"
                    + KEY_CHEQUE_NO + " TEXT," + KEY_CHEQUE_DATE + " TEXT," + KEY_BANK + " TEXT,"
                    + KEY_MOBILE_NUMBER + " TEXT," + KEY_MOBILE_NAME + " TEXT," + KEY_IS_EXCHANGE + " TEXT,"
                    + KEY_IS_POSTED + " TEXT,"
                    + KEY_PAYMENT_MODE + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + KEY_DISCOUNT_TYPE + " TEXT,"
                    + KEY_LATITUDE + " TEXT,"
                    + KEY_LONGITUDE + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_INVOICE_HEADERDRAFT_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_INVOICE_DRAFT_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT UNIQUE,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_FDN_No + " TEXT," + KEY_FDN_VERIFY_CODE + " TEXT," + KEY_FDN_QR + " TEXT,"
                    + KEY_DISCOUNT_TYPE + " TEXT,"
                    + KEY_IS_EXCHANGE + " TEXT,"
                    + KEY_IS_POSTED + " TEXT,"
                    + KEY_INVOICE_DRAFT + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_INVOICE_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_INVOICE_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_ORDER_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ORDER_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_STOCK_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_STOCK_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_RETURN_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_EXCHANGE_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXCHANGE_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_COLLECTION_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_COLLECTION_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")


        val CREATE_UNLOAD_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_UNLOAD_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_EXPENSE_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSE_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_CUSTOMER_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_CUSTOMER_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")

        val CREATE_COMPLAIN_COUNTER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_COMPLAIN_COUNTER + "("
                    + "prefix TEXT PRIMARY KEY, "
                    + "last_number INTEGER"
                    + ")")


        val CREATE_SAMPLE_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SAMPLE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_IS_POSTED + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")


        val CREATE_SAMPLE_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SAMPLE_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT,"
                    + KEY_QTY + " TEXT" + ")")

        val CREATE_EXCHANGE_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXCHANGE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_EXCHANGE_NO + " TEXT UNIQUE," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ORDER_NO + " TEXT," + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_REMARK + " TEXT,"
                    + KEY_IS_POSTED + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_VISITED_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_VISITED_CUSTOMER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT,"
                + KEY_REGION_ID + " TEXT," + KEY_SUB_REGION_ID + " TEXT," + KEY_ROUTE_ID + " TEXT,"
                + KEY_LATITUDE + " TEXT," + KEY_LONGITUDE + " TEXT,"
                + KEY_SALESMAIN_ID + " TEXT," + KEY_CHECK_IN_TIME + " TEXT," + KEY_CHECK_OUT_TIME + " TEXT,"
                + KEY_USED_PASS + " TEXT," + KEY_SHOP_OPEN + " TEXT," + KEY_PLAN_VISITE + " TEXT," + KEY_OFF_VISITED_ID + " TEXT,"
                + KEY_PLAN_ID + " TEXT," + KEY_IS_UPDATE + " TEXT," + KEY_REASON + " TEXT,"
                + KEY_REASON_ID + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_SOLD_CUSTOMER_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_SOLD_CUSTOMER + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT,"
                + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_VISITED_ACTIVITY_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_VISITED_ACTIVITY + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_VISITED_ID + " TEXT," + KEY_OFF_VISITED_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_CUSTOMER_CODE + " TEXT,"
                    + KEY_START_TIME + " TEXT," + KEY_END_TIME + " TEXT,"
                    + KEY_ACTIVITY_NAME + " TEXT," + KEY_ACTIVITY_ACTION + " TEXT,"
                    + KEY_ACTIVITY_ID + " TEXT,"
                    + KEY_REASON + " TEXT," + KEY_CLOSE_COMMENT + " TEXT,"
                    + DATA_MARK_FOR_POST + " TEXT" + ")")

        val CREATE_INVOICE_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_INVOICE_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_DISCOUNT_ID + " TEXT" + ")")

        val CREATE_INVOICE_ITEM_DRAFT_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_INVOICE_DRAFT_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_DISCOUNT_ID + " TEXT" + ")")

        val CREATE_RETUN_WITH_FDN =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_WITH_FDN_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT,"
                    + KEY_TOTAL + " TEXT" + ")")

        val CREATE_EXCHANGE_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXCHANGE_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT," + KEY_EXCHANGE_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_DISCOUNT_ID + " TEXT" + ")")

        val CREATE_ORDER_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ORDER_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ORDER_NO + " TEXT UNIQUE,"
                    + KEY_ORDER_ID + " TEXT,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_IS_POSTED + " TEXT," + KEY_DELIVERY_DATE + " TEXT," + KEY_LOAD_STATUS + " TEXT," + KEY_BASIC_AMT + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + KEY_LATITUDE + " TEXT,"
                    + KEY_LONGITUDE + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_ORDER_AMONT_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ORDER_AMOUNT + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_START_TIME + " TEXT,"
                    + KEY_TOTAL + " TEXT" + ")")

        val CREATE_ORDER_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ORDER_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ORDER_NO + " TEXT,"
                    + KEY_ORDER_ID + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_DISCOUNT_ID + " TEXT" + ")")

        val CREATE_DISCOUNT_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISCOUNT_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISCOUNT_CODE + " TEXT,"
                    + KEY_DISCOUNT_NAME + " TEXT," + KEY_DISCOUNT_FROM_DATE + " TEXT,"
                    + KEY_DISCOUNT_TO_DATE + " TEXT," + KEY_DISCOUNT_BASEDON + " TEXT," + KEY_CAT_DISTRIBUTION + " TEXT,"
                    + KEY_CAT_CUSTOMER_SEGMENT + " TEXT," + KEY_CAT_REGION + " TEXT,"
                    + KEY_DISCOUNT_ID + " TEXT," + KEY_STATUS + " TEXT,"
                    + KEY_DISTRIBUTION + " TEXT" + ")")


        val CREATE_DISCOUNT_CATEGORYNEW_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISCOUNT_ITEM_CATEGORY + "("
                    + KEY_ID + " INTEGER PRIMARY KEY,"
                    + KEY_CAT_DISTRIBUTION + " TEXT" + ")")

        val CREATE_DISCOUNT_CATEGORYRANGENEW_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISCOUNT_RANGE_CATEGORY + "("
                    + KEY_ID + " INTEGER PRIMARY KEY,"
                    + KEY_DISCOUNT_TYPE + " TEXT," + KEY_LOWER_RANGE + " TEXT,"
                    + KEY_UPPER_RANGE + " TEXT," + KEY_DISCOUNT_VALUE + " TEXT" + ")")

        val CREATE_DISCOUNT_CATEGORY_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISCOUNT_RANGE + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISCOUNT_ID + " TEXT,"
                    + KEY_CATEGORY_ID + " TEXT," + KEY_CATEGORY_NAME + " TEXT,"
                    + KEY_DISCOUNT_TYPE + " TEXT," + KEY_LOWER_RANGE + " TEXT,"
                    + KEY_UPPER_RANGE + " TEXT," + KEY_DISCOUNT_VALUE + " TEXT" + ")")
        val CREATE_DISCOUNT_MATERIAL_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISCOUNT_MATERIALS + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ITEM_ID + " TEXT"
                    + ")")

        val CREATE_DISCOUNT_CUSTOMER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISCOUNT_CUSTOMER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT"
                    + ")")


        val CREATE_DELIVERY_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DELIVERY_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + DELIVERY_ID + " TEXT,"
                    + DELIVERY_NO + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_DELIVERY_DATE + " TEXT," + KEY_LOAD_STATUS + " TEXT," + KEY_FDN_No + " TEXT," + KEY_FDN_QR + " TEXT,"
                    + KEY_CUSTOMER_NAME + " TEXT," + KEY_CUSTOMER_CODE + " TEXT," + KEY_ADDRESS + " TEXT," + KEY_CITY_NAME + " TEXT,"
                    + KEY_COUNTRY + " TEXT," + KEY_CUSTOMER_PHONE + " TEXT," + KEY_INVOICE_NO + " TEXT," + KEY_DATE + " TEXT,"
                    + KEY_ROUTE_COdE + " TEXT," + KEY_ROUTE_NAME + " TEXT," + KEY_ROUTE_ID + " TEXT," + KEY_REGION_ID + " TEXT,"
                    + KEY_SUB_REGION_ID + " TEXT,"
                    + DELIVERY_STATUS + " TEXT" + ")")

        val CREATE_DELIVERY_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DELIVERY_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + DELIVERY_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT,"
                    + KEY_TOTAL + " TEXT" + ")")

        val CREATE_RETURN_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ORDER_NO + " TEXT UNIQUE,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_RETURN_INVOICE_TYPE + " TEXT,"
                    + KEY_FDN_No + " TEXT,"
                    + KEY_INVOICE_ID + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_IS_EXCHANGE + " TEXT," + KEY_IS_POSTED + " TEXT,"
                    + KEY_IMAGE1 + " BLOB,"
                    + KEY_IMAGE2 + " BLOB,"
                    + KEY_TRIP_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_RETURN_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ORDER_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_RETURN_TYPE + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_TOTAL + " TEXT," + KEY_ITEM_CODE + " TEXT,"
                    + KEY_REASON_NANE + " TEXT" + ")")

        val CREATE_RETURN_AGAINST_INVOICE_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_AGAINST_INVOICE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_FDN_No + " TEXT,"
                    + KEY_FDN_QR + " TEXT" + ")")

        val CREATE_RETURN_AGAINST_INVOICE_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RETURN_AGAINST_INVOICE_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT,"
                    + KEY_ITEM_NAME + " TEXT," + KEY_ITEM_CODE + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_GROSS + " TEXT," + KEY_UOM_NAME + " TEXT," + KEY_NET + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_DISCOUNT + " TEXT" + ")")

        val CREATE_BANKING_REPORT_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_BANKING_REPORT + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_BANK_CODE + " TEXT,"
                    + KEY_BANK_NAME + " TEXT," + KEY_DATE + " TEXT," + KEY_TOTAL_AMT + " TEXT,"
                    + KEY_STATUS + " TEXT" + ")")

        val CREATE_OUTSTANDING_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_OUTSTANDING_INVOICE + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_INVOICE_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_DATE + " TEXT,"
                    + KEY_TOTAL_AMT + " TEXT," + KEY_PAID_AMT + " TEXT," + KEY_OUTS_ID + " TEXT,"
                    + KEY_PENDING_AMT + " TEXT" + ")")


        val CREATE_OUTSTANDING_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_OUTSTANDING_INVOICE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_PENDING_AMT + " TEXT" + ")")

        val CREATE_COLLECTION_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_COLLECTION + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_COLLECTION_NO + " TEXT UNIQUE,"
                    + KEY_INVOICE_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_DATE + " TEXT,"
                    + KEY_PAID_AMT + " TEXT," + KEY_COL_TYPE + " TEXT," + KEY_COL_FROM + " TEXT,"
                    + KEY_CHEQUE_NO + " TEXT," + KEY_CHEQUE_DATE + " TEXT," + KEY_BANK + " TEXT,"
                    + KEY_MOBILE_NUMBER + " TEXT," + KEY_MOBILE_NAME + " TEXT,"
                    + KEY_IMAGES + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + KEY_IS_POSTED + " TEXT,"
                    + KEY_LATITUDE + " TEXT,"
                    + KEY_LONGITUDE + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_VAN_STOCK_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_VAN_STOCK + "("
                    + KEY_ID + " INTEGER PRIMARY KEY,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT," + KEY_REMAIN_QTY + " TEXT," + KEY_SAMPLE_MATERIAL_PERMISSION + " TEXT,"
                    + KEY_DISPLAY_UOM + " TEXT" + ")")

        val CREATE_DELIVERY_STOCK_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DELIVERY_VAN_STOCK + "("
                    + KEY_ID + " INTEGER PRIMARY KEY,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT," + KEY_REMAIN_QTY + " TEXT,"
                    + KEY_DISPLAY_UOM + " TEXT" + ")")

        val CREATE_TRANSACTION_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_TRANSACTION + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + TR_TYPE + " TEXT NOT NULL, " + TR_DATE + " TEXT NOT NULL,"
                + TR_CUSTOMER_NUM + " TEXT, " + "" + TR_CUSTOMER_NAME + " TEXT, "
                + TR_SALESMAN_ID + " TEXT, " + "" + TR_INVOICE_ID + " TEXT, " + "" + TR_MESSAGE + " TEXT, "
                + TR_ORDER_ID + " TEXT, " + "" + TR_COLLECTION_ID + " TEXT, " + "" + KEY_DATA + " TEXT, "
                + TR_EXPENSE_ID + " TEXT, "
                + TR_PYAMENT_ID + " TEXT," + "" + TR_IS_POSTED + " TEXT" + ")")

        val CREATE_UNLOAD_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_UNLOAD_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_UNLOAD_NO + " TEXT UNIQUE,"
                    + KEY_DATE + " TEXT,"
                    + KEY_IMAGES + " TEXT,"
                    + KEY_TRIP_ID + " TEXT,"
                    + KEY_IS_POSTED + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_UNLOAD_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_UNLOAD_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_UNLOAD_NO + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_UOM_PRICE + " TEXT," + KEY_UNLOAD_TYPE + " TEXT," + KEY_REASON_NANE + " TEXT," + KEY_APPROVE_QTY + " TEXT,"
                    + KEY_RETURN_TYPE + " TEXT,"
                    + KEY_TOTAL + " TEXT" + ")")

        val CREATE_DISPLAY_TOOL_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISPLAY_TOOL + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_DISPLAY_TOOL_NAME + " TEXT" + ")")

        val CREATE_DISPLAY_TOOL_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DISPLAY_TOOL_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_DISPLAY_ITEM_NAME + " TEXT," + KEY_DISPLAY_TOOL_CODE + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_QTY + " TEXT," + KEY_TOTAL_FACING + " TEXT," + KEY_ITEM_BRAND_ID + " TEXT,"
                    + KEY_CAPACITY + " TEXT,"
                    + KEY_UOM_ID + " TEXT" + ")")

        val CREATE_STOCK_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_STOCK_POST_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT," + KEY_ITEM_BRAND_ID + " TEXT," + KEY_ITEM_CATEGORY_ID + " TEXT,"
                    + KEY_ITEM_MAIN_BRAND_ID + " TEXT," + KEY_ITEM_MAIN_CATEGORY_ID + " TEXT,"
                    + DATA_MARK_FOR_POST + " TEXT" + ")")


        val CREATE_STOCK_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_STOCK_POST_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT," + KEY_OUT_OF_STOCK + " TEXT," + KEY_CAPACITY + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_SALEABLE_QTY + " TEXT,"
                    + KEY_QTY + " TEXT," + KEY_ROUTE_ID + " TEXT," + KEY_MARCHANT_ID + " TEXT," + KEY_VISITED_DATE + " TEXT" + ")")


        val CREATE_SOS_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SOS_POST_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_SCORE + " TEXT," + KEY_TOTAL_FACING + " TEXT,"
                    + KEY_ACTUAL_FACING + " TEXT" + ")")

        val CREATE_EXPIRY_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXPIRY_POST_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_QTY + " TEXT,"
                    + KEY_EXPIRY_DATE + " TEXT," + KEY_ROUTE_ID + " TEXT," + KEY_MARCHANT_ID + " TEXT," + DATA_MARK_FOR_POST + " TEXT" + ")")

        val CREATE_EXPIRY_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXPIRY_POST_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT," + DATA_MARK_FOR_POST + " TEXT" + ")")

        val CREATE_DER_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DER_POST_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT," + DATA_MARK_FOR_POST + " TEXT" + ")")

        val CREATE_DER_ITEM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_DER_POST_ITEM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_DISPLAY_TOOL_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT,"
                    + KEY_ITEM_ID + " TEXT," + KEY_UOM_ID + " TEXT," + KEY_DAMAGED_QTY + " TEXT," + KEY_EXPIRY_QTY + " TEXT,"
                    + KEY_SALEABLE_QTY + " TEXT," + KEY_EXPIRY_DATE + " TEXT," + KEY_ROUTE_ID + " TEXT," + KEY_MARCHANT_ID + " TEXT," + DATA_MARK_FOR_POST + " TEXT" + ")")

        val CREATE_SURVEY_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SURVEY_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + SURVEY_ID + " TEXT,"
                    + SURVEY_NAME + " TEXT" + ")")


        val CREATE_TASK_LIST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_TASK_LIST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KET_TASK_ASSIGN_CODE + " TEXT," + KET_TASK_VALID_FROM + " TEXT,"
                    + KET_TASK_VALID_TO + " TEXT," + KET_TASK_SALESMEN_NAME + " TEXT," + KET_TASK_SALESMEN_CODE + " TEXT" + ")")

        val CREATE_ROUTE_LIST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ROUTE_LIST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ROUTE_ID + " TEXT," + KEY_ROUTE_COdE + " TEXT,"
                    + KEY_ROUTE_NAME + " TEXT,"
                    + KEY_WAREHOUSE_ID + " TEXT," + KEY_ROUTE_DESCRIPTION + " TEXT," + KEY_RIGION_ID + " TEXT," + KEY_RIGION_CODE + " TEXT," + KEY_ROUTE_COMPANY_ID + " TEXT" + ")")

        val CREATE_SALES_ROUTE_LIST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SALES_ROUTE_LIST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ROUTE_ID + " TEXT," + KEY_ROUTE_COdE + " TEXT,"
                    + KEY_ROUTE_NAME + " TEXT" + ")")

        val CREATE_RIGION_LIST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_RIGION_LIST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_RIGION_ID + " TEXT," + KEY_RIGION_CODE + " TEXT,"
                    + KEY_RIGION_NAME + " TEXT" + ")")


        val CREATE_ASSIGN_TASK_LIST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ASSIGN_TASK_LIST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KET_TASK_ID + " TEXT," + KET_TASK_ASSIGN_CODE + " TEXT," + KET_TASK_VALID_FROM + " TEXT,"
                    + KET_TASK_VALID_TO + " TEXT," + KET_TASK_NAME + " TEXT," + KEY_TASK_DATE + " TEXT," + KEY_MARCHANT_ID + " TEXT" + ")")

        val CREATE_ASSIGN_TASK_POST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_ASSIGN_TASK_POST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_UNIQUE_ID + " TEXT," + KEY_TASK_ID_POST + " TEXT,"
                    + KEY_MARCHANT_ID + " TEXT,"
                    + DATA_MARK_FOR_POST + " TEXT" + ")")


        val CREATE_TASK_LIST_DETAIL_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_TASK_LIST_DETAIL + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KET_TASK_ASSIGN_CODE + " TEXT," + KET_TASK_ID + " TEXT," + KET_TASK_CODE + " TEXT,"
                    + KET_TASK_NAME + " TEXT," + KET_TASK_DESCRIPTION + " TEXT," + KET_TASK_STATUS + " TEXT" + ")")

        val CREATE_CATEGORY_TABLE = ("CREATE TABLE IF NOT EXISTS " + TABLE_ITEM_CATEGORY + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + KEY_ITEM_CATEGORY_ID + " TEXT,"
                + KEY_CATEGORY_NAME + " TEXT" + ")")


        val CREATE_COMPLAINT_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_COMPLAINT + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_COMPLAINT_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_FEEDBACK_TITLE + " TEXT,"
                    + KEY_CATEGORY_ID + " TEXT," + KEY_ITEM_ID + " TEXT," + KEY_DESCRIPTION + " TEXT," + KEY_IMAGES + " TEXT,"
                    + KEY_COMPLAINT_STATUS + " TEXT," + KEY_ITEM_NAME + " TEXT," + KEY_CATEGORY_NAME + " TEXT,"
                    + KEY_RESPONDED_NAME + " TEXT,"
                    + KEY_RESPONDED_MESSAGE + " TEXT," + KEY_RESPONDED_DATE + " TEXT," + KEY_COMPLAINT_TYPE_ID + " TEXT,"
                    + KEY_COMPLAINT_TYPE_NAME + " TEXT," + KEY_COMPLAINT_TYPE_CODE + " TEXT,"
                    + DATA_MARK_FOR_POST + " TEXT" + ")")

        val CREATE_COMPLAINT_TYPE_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_COMPLAINT_TYPE + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_COMPLAINT_TYPE_ID + " TEXT,"
                    + KEY_COMPLAINT_TYPE_CODE + " TEXT,"
                    + KEY_COMPLAINT_TYPE_NAME + " TEXT" + ")")

        val CREATE_PAYMENT_COLLECTION_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_PAYMENT_COLLECTION + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_CUSTOMER_CODE + " TEXT,"
                    + KEY_CUSTOMER_NAME + " TEXT," + KEY_TRADING_CODE + " TEXT,"
                    + KEY_TRADING + " TEXT,"
                    + KEY_OUTSTANDING + " TEXT" + ")")


        val CREATE_PLANOGRAM_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_PLANOGRAM + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_PLANOGRAM_ID + " TEXT,"
                    + KEY_DISPLAY_TOOL_NAME + " TEXT," + KEY_PLANOGRAM_CODE + " TEXT,"
                    + KEY_PLANOGRAM_NAME + " TEXT," + KEY_VALID_FROM + " TEXT,"
                    + KEY_VALID_TO + " TEXT," + KEY_PLANOGRAM_NOTE + " TEXT" + ")")


        val CREATE_PLANOGRAM_IMAGE_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_PLANOGRAM_IMAGE + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_PLANOGRAM_ID + " TEXT,"
                    + KEY_DISPLAY_TOOL_NAME + " TEXT," + KEY_IMAGES1 + " TEXT,"
                    + KEY_IMAGES2 + " TEXT" + ")")

        val CREATE_PLANOGRAM_CUSTOMER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_PLANOGRAM_CUSTOMER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_PLANOGRAM_ID + " TEXT,"
                    + KEY_DISPLAY_TOOL_NAME + " TEXT," + KEY_PLANOGRAM_CODE + " TEXT,"
                    + KEY_PLANOGRAM_NAME + " TEXT," + KEY_VALID_FROM + " TEXT,"
                    + KEY_VALID_TO + " TEXT," + KEY_PLANOGRAM_NOTE + " TEXT,"
                    + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_CUSTOMER_CODE + " TEXT," + KEY_CUSTOMER_NAME + " TEXT,"
                    + KEY_IMAGES1 + " TEXT," + KEY_IMAGES2 + " TEXT,"
                    + KEY_STATUS + " TEXT" + ")")

        val CREATE_PLANOGRAM_POST_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_PLANOGRAM_POST + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_UNIQUE_ID + " TEXT," + KEY_PLANOGRAM_ID + " TEXT," + KEY_PLANOGRAM_NAME + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + KEY_VALID_FROM + " TEXT," + KEY_VALID_TO + " TEXT," + KEY_BEFORE_IMAGE + " TEXT," + KEY_AFTER_IMAGE + " TEXT,"
                    + KEY_PLANOGRAM_NOTE + " TEXT," + KEY_DISPLAY_TOOL_NAME + " TEXT," + KEY_STATUS + " TEXT,"
                    + KEY_MARCHANT_ID + " TEXT,"
                    + DATA_MARK_FOR_POST + " TEXT" + ")")


        val CREATE_SURVEY_QUESTION_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SURVEY_QUESTION + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + SURVEY_ID + " TEXT,"
                    + QUESTION_ID + " TEXT," + QUESTION + " TEXT," + QUESTION_TYPE + " TEXT,"
                    + SELECT_BASE_QUESTION + " TEXT" + ")")


        val CREATE_SURVEY_POST_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SURVEY_POST_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + SURVEY_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        val CREATE_SURVEY_POST_QUESTION_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_SURVEY_POST_QUESTION + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + SURVEY_ID + " TEXT,"
                    + KEY_UNIQUE_ID + " TEXT," + KEY_CUSTOMER_ID + " TEXT,"
                    + QUESTION_ID + " TEXT," + ANSWER_TEXT + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")

        db?.execSQL(CREATE_MENU_NAVIGATION_TABLE)
        db?.execSQL(CREATE_MENU_CUSTOMER_TABLE)
        db?.execSQL(CREATE_ITEM_TABLE)
        db?.execSQL(CREATE_ITEM_UOM_TABLE)
        db?.execSQL(CREATE_BRAND_TABLE)
        db?.execSQL(CREATE_NEW_PRICE_TABLE)
        db?.execSQL(CREATE_NEW_PRICE_HEADER_TABLE)
        db?.execSQL(CREATE_PAYMENTTERM_TABLE)
        db?.execSQL(CREATE_TRADING_TABLE)
        db?.execSQL(CREATE_EDS_TRADING_TABLE)
        db?.execSQL(CREATE_EDS_INFO_TABLE)
        db?.execSQL(CREATE_EDS_WAREHOUSE_TABLE)
        db?.execSQL(CREATE_EDS_ROUTE_TABLE)
        db?.execSQL(CREATE_LANGUAGE_TABLE)
        db?.execSQL(CREATE_CUSTOMER_CATEGORY_TABLE)
        db?.execSQL(CREATE_CUSTOMER_SUB_CATEGORY_TABLE)
        db?.execSQL(CREATE_CUSTOMER_TABLE)
        db?.execSQL(CREATE_PENDING_CUSTOMER_TABLE)
        db?.execSQL(CREATE_PENDING_EDS_CUSTOMER_TABLE)
        db?.execSQL(CREATE_PLAN_CUSTOMER_TABLE)
        db?.execSQL(CREATE_LOAD_REQUEST_HEADER_TABLE)
        db?.execSQL(CREATE_LOAD_REQUEST_ITEM_TABLE)
        db?.execSQL(CREATE_TRANSACTION_TABLE)
        db?.execSQL(CREATE_VAN_STOCK_TABLE)
        db?.execSQL(CREATE_DELIVERY_STOCK_TABLE)
        db?.execSQL(CREATE_INVOICE_HEADER_TABLE)
        db?.execSQL(CREATE_INVOICE_DIRECT_HEADER_TABLE)
        db?.execSQL(CREATE_INVOICE_HEADERDRAFT_TABLE)
        db?.execSQL(CREATE_INVOICE_COUNTER_TABLE)
        db?.execSQL(CREATE_ORDER_COUNTER_TABLE)
        db?.execSQL(CREATE_STOCK_COUNTER_TABLE)
        db?.execSQL(CREATE_RETURN_COUNTER_TABLE)
        db?.execSQL(CREATE_EXCHANGE_COUNTER_TABLE)
        db?.execSQL(CREATE_COLLECTION_COUNTER_TABLE)
        db?.execSQL(CREATE_UNLOAD_COUNTER_TABLE)
        db?.execSQL(CREATE_EXPENSE_COUNTER_TABLE)
        db?.execSQL(CREATE_CUSTOMER_COUNTER_TABLE)
        db?.execSQL(CREATE_COMPLAIN_COUNTER_TABLE)
        db?.execSQL(CREATE_SAMPLE_HEADER_TABLE)
        db?.execSQL(CREATE_SAMPLE_ITEM_TABLE)
        db?.execSQL(CREATE_EXCHANGE_HEADER_TABLE)
        db?.execSQL(CREATE_INVOICE_ITEM_TABLE)
        db?.execSQL(CREATE_INVOICE_ITEM_DRAFT_TABLE)
        db?.execSQL(CREATE_RETUN_WITH_FDN)
        db?.execSQL(CREATE_EXCHANGE_ITEM_TABLE)
        db?.execSQL(CREATE_VISITED_TABLE)
        db?.execSQL(CREATE_SOLD_CUSTOMER_TABLE)
        db?.execSQL(CREATE_VISITED_ACTIVITY_TABLE)
        db?.execSQL(CREATE_ORDER_HEADER_TABLE)
        db?.execSQL(CREATE_ORDER_AMONT_TABLE)
        db?.execSQL(CREATE_ORDER_ITEM_TABLE)
        db?.execSQL(CREATE_REASON_TABLE)
        db?.execSQL(CREATE_SHOP_CLOSE_REASON_TABLE)
        db?.execSQL(CREATE_RETURN_HEADER_TABLE)
        db?.execSQL(CREATE_RETURN_ITEM_TABLE)
        db?.execSQL(CREATE_RETURN_AGAINST_INVOICE_HEADER_TABLE)
        db?.execSQL(CREATE_RETURN_AGAINST_INVOICE_ITEM_TABLE)
        db?.execSQL(CREATE_BANKING_REPORT_TABLE)
        db?.execSQL(CREATE_OUTSTANDING_TABLE)
        db?.execSQL(CREATE_OUTSTANDING_HEADER_TABLE)
        db?.execSQL(CREATE_COLLECTION_TABLE)
        db?.execSQL(CREATE_UNLOAD_HEADER_TABLE)
        db?.execSQL(CREATE_UNLOAD_ITEM_TABLE)
        db?.execSQL(CREATE_EXPENSE_TYPE_TABLE)
        db?.execSQL(CREATE_GRAPH_HEADER_TABLE)
        db?.execSQL(CREATE_GRAPH_DATA_TABLE)
        db?.execSQL(CREATE_ROUTE_GRAPH_HEADER_TABLE)
        db?.execSQL(CREATE_ROUTE_GRAPH_DATA_TABLE)
        db?.execSQL(CREATE_EXPENSE_TABLE)
        db?.execSQL(CREATE_COMPETITOR_TABLE)
        db?.execSQL(CREATE_DELIVERY_POST_TABLE)
        db?.execSQL(CREATE_CASH_DEPOSIT_POST_TABLE)
        db?.execSQL(CREATE_SURVEY_HEADER_TABLE)
        db?.execSQL(CREATE_SURVEY_QUESTION_TABLE)
        db?.execSQL(CREATE_SURVEY_POST_HEADER_TABLE)
        db?.execSQL(CREATE_SURVEY_POST_QUESTION_TABLE)
        db?.execSQL(CREATE_DELIVERY_HEADER_TABLE)
        db?.execSQL(CREATE_DELIVERY_ITEM_TABLE)
        db?.execSQL(CREATE_DISCOUNT_TABLE)
        db?.execSQL(CREATE_DISCOUNT_CATEGORY_TABLE)
        db?.execSQL(CREATE_DISCOUNT_MATERIAL_TABLE)
        db?.execSQL(CREATE_DISCOUNT_CUSTOMER_TABLE)
        db?.execSQL(CREATE_DISCOUNT_CATEGORYNEW_TABLE)
        db?.execSQL(CREATE_DISCOUNT_CATEGORYRANGENEW_TABLE)
        db?.execSQL(CREATE_BANK_TABLE)
        db?.execSQL(CREATE_DISPLAY_TOOL_TABLE)
        db?.execSQL(CREATE_DISPLAY_TOOL_ITEM_TABLE)
        db?.execSQL(CREATE_STOCK_HEADER_TABLE)
        db?.execSQL(CREATE_STOCK_ITEM_TABLE)
        db?.execSQL(CREATE_SOS_ITEM_TABLE)
        db?.execSQL(CREATE_EXPIRY_ITEM_TABLE)
        db?.execSQL(CREATE_EXPIRY_HEADER_TABLE)
        db?.execSQL(CREATE_DER_ITEM_TABLE)
        db?.execSQL(CREATE_DER_HEADER_TABLE)
        db?.execSQL(CREATE_TASK_LIST_TABLE)
        db?.execSQL(CREATE_TASK_LIST_DETAIL_TABLE)
        db?.execSQL(CREATE_PLANOGRAM_TABLE)
        db?.execSQL(CREATE_PLANOGRAM_CUSTOMER_TABLE)
        db?.execSQL(CREATE_PLANOGRAM_POST_TABLE)
        db?.execSQL(CREATE_PLANOGRAM_IMAGE_TABLE)
        db?.execSQL(CREATE_ASSIGN_TASK_LIST_TABLE)
        db?.execSQL(CREATE_ASSIGN_TASK_POST_TABLE)
        db?.execSQL(CREATE_ROUTE_LIST_TABLE)
        db?.execSQL(CREATE_SALES_ROUTE_LIST_TABLE)
        db?.execSQL(CREATE_ROUTE_WISE_SALES_TABLE)
        db?.execSQL(CREATE_ROUTE_WISE_ORDER_TABLE)
        db?.execSQL(CREATE_RIGION_LIST_TABLE)
        db?.execSQL(CREATE_CATEGORY_TABLE)
        db?.execSQL(CREATE_COMPLAINT_TABLE)
        db?.execSQL(CREATE_COMPLAINT_TYPE_TABLE)
        db?.execSQL(CREATE_PAYMENT_COLLECTION_TABLE)


    }


    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        //TODO("Not yet implemented")

        if (newVersion > oldVersion) {
            db!!.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE)
            db!!.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPETITOR)
            db!!.execSQL("DROP TABLE IF EXISTS " + TABLE_DELIVERY_POST)

            onCreate(db)
        }
    }

    fun insertDiscount(mItemData: List<DiscountData.Results>) {
        val db = this.writableDatabase

        for (mData in mItemData) {
            if (!checkDiscountExist(mData.discount_id.toString())) {
                val contentValue = ContentValues()
                contentValue.put(KEY_DISCOUNT_ID, mData.discount_id.toString())
                contentValue.put(KEY_DISCOUNT_CODE, mData.discount_code)
                contentValue.put(KEY_DISCOUNT_NAME, mData.discount_name)
                contentValue.put(KEY_DISCOUNT_FROM_DATE, mData.from_date)
                contentValue.put(KEY_DISCOUNT_TO_DATE, mData.to_date)
                contentValue.put(KEY_DISCOUNT_BASEDON, mData.discount_based_on)
                contentValue.put(KEY_CAT_DISTRIBUTION, mData.product_distribution)
                contentValue.put(KEY_DISTRIBUTION, mData.distribution)
                contentValue.put(KEY_STATUS, mData.status)
                contentValue.put(KEY_CAT_REGION, mData.cat_region)
                contentValue.put(KEY_CAT_CUSTOMER_SEGMENT, mData.cat_customer_segment)
                db.insert(TABLE_DISCOUNT_ITEM, null, contentValue)

                if (mData.material_id.isNotEmpty()) {
                    for (itm in mData.material_id) {
                        val contentValue = ContentValues()
                        contentValue.put(KEY_ITEM_ID, itm.toString())
                        db.insert(TABLE_DISCOUNT_MATERIALS, null, contentValue)
                    }
                }
                if (mData.Range.isNotEmpty()) {
                    for (mUOM in mData.Range) {
                        val contentValue = ContentValues()
                        contentValue.put(KEY_DISCOUNT_ID, mData.discount_id.toString())
                        contentValue.put(KEY_DISCOUNT_TYPE, mUOM.discount_type)
                        contentValue.put(KEY_LOWER_RANGE, mUOM.lower_range)
                        contentValue.put(KEY_UPPER_RANGE, mUOM.upper_range)
                        contentValue.put(KEY_DISCOUNT_VALUE, mUOM.discount_value.toString())
                        db.insert(TABLE_DISCOUNT_RANGE, null, contentValue)
                    }
                }
            }
        }
    }

    fun insertDiscountCategory(mItemData: List<DiscountNewData.Results>) {
        val db = this.writableDatabase

        for (mData in mItemData) {
            // if (!checkDiscountExist(mData.discount_id.toString())) {
            val contentValue = ContentValues()

            contentValue.put(KEY_CAT_DISTRIBUTION, mData.customer_category.toString())

            db.insert(TABLE_DISCOUNT_ITEM_CATEGORY, null, contentValue)

            if (mData.customer_category.isNotEmpty()) {
                for (itm in mData.customer_category) {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_CUSTOMER_ID, itm.toString())
                    db.insert(TABLE_DISCOUNT_CUSTOMER, null, contentValue)
                }
            }
            if (mData.discounts.isNotEmpty()) {
                for (mUOM in mData.discounts) {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_DISCOUNT_TYPE, mUOM.discount_type)
                    contentValue.put(KEY_LOWER_RANGE, mUOM.lower_limit)
                    contentValue.put(KEY_UPPER_RANGE, mUOM.upper_limit)
                    contentValue.put(KEY_DISCOUNT_VALUE, mUOM.discount_value.toString())
                    db.insert(TABLE_DISCOUNT_RANGE_CATEGORY, null, contentValue)
                }
            }
            // }
        }
    }

    fun insertItem(mItemData: List<ItemData.Data>) {
        val db = this.writableDatabase

        for (mData in mItemData) {
            if (!checkItemExist(mData.itemId.toString())) {
                val contentValue = ContentValues()
                contentValue.put(KEY_ITEM_ID, mData.itemId.toString())
                contentValue.put(KEY_ITEM_CODE, mData.itemCode)
                contentValue.put(KEY_ITEM_NAME, mData.itemName)
                contentValue.put(KEY_ITEM_TYPE, mData.material_type_name)
                contentValue.put(KEY_ITEM_TYPE_ID, mData.material_types_id)
                contentValue.put(KEY_ITEM_BARCODE, mData.barCode)
                contentValue.put(KEY_ITEM_BRAND_ID, mData.brandId)
                contentValue.put(KEY_MATERIAL_CATEGORY_ID, mData.material_category_id)
                contentValue.put(KEY_SAMPLE_MATERIAL_PERMISSION, mData.sample_material)
                contentValue.put(KEY_FOCUS_ITEM, mData.is_focus)
                if (mData.vatPercentage != null) {
                    contentValue.put(KEY_ITEM_VAT_PERC, mData.vatPercentage)
                } else {
                    contentValue.put(KEY_ITEM_VAT_PERC, "0")
                }
                contentValue.put(KEY_ITEM_LOWER_UNIT, mData.uom_id)
                db.insert(TABLE_ITEM, null, contentValue)

                if (mData.itemUOM.isNotEmpty()) {
                    for (mUOM in mData.itemUOM) {
                        val contentValue = ContentValues()
                        contentValue.put(KEY_ITEM_ID, mData.itemId.toString())
                        contentValue.put(KEY_UOM_ID, mUOM.uom_id)
                        contentValue.put(KEY_UOM_NAME, mUOM.name)
                        contentValue.put(KEY_UOM_UPC, mUOM.uomUPC)
                        contentValue.put(KEY_UOM_PRICE, mUOM.price)
                        db.insert(TABLE_ITEM_UOM, null, contentValue)
                    }
                }
            }
        }
    }

    fun insertReason(mReasonData: List<ReasonData.Data>) {
        val db = this.writableDatabase

        for (mData in mReasonData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_REASON_ID, mData.reasonId.toString())
            contentValue.put(KEY_REASON_NANE, mData.reason)
            contentValue.put(KEY_RETURN_TYPE, mData.returnType)
            contentValue.put(KEY_RETURN_TYPE_ID, mData.returnTypeId)

            db.insert(TABLE_RETURN_REASON, null, contentValue)

        }
    }

    fun insertShopReason(mReasonData: List<ShopCloseReasonData.Data>) {
        val db = this.writableDatabase

        for (mData in mReasonData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_REASON_ID, mData.id.toString())
            contentValue.put(KEY_REASON_NANE, mData.resonName)
            contentValue.put(KEY_REASON_CODE, mData.resonCode)
            contentValue.put(KEY_STATUS, mData.status)

            db.insert(TABLE_SHOP_CLOSE_REASON, null, contentValue)

        }
    }

    fun insertExpenseType(mReasonData: List<ExpenceTypeData.Data>) {
        val db = this.writableDatabase

        for (mData in mReasonData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_EXPENSE_ID, mData.id.toString())
            contentValue.put(KEY_EXPENSE_CODE, mData.expense_code)
            contentValue.put(KEY_EXPENSE_NANE, mData.expense_name)

            db.insert(TABLE_EXPENSE_TYPE, null, contentValue)

        }
    }

    fun insertMenuNavigation(mgraphData: List<UserData.UserInfo.MenuPermission>) {
        val db = this.writableDatabase

        for (mDataHeader in mgraphData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_MENU_ID, mDataHeader.id.toString())
            contentValue.put(KEY_MENU_NAME, mDataHeader.menu_name)
            contentValue.put(KEY_MENU_ICON, mDataHeader.menu_icon)

            db.insert(TABLE_MENU_NAVIGATION, null, contentValue)

        }
    }

    fun insertMenuWarehouse(mDeliveryData: List<UserData.WarehouseList>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_WAREHOUSE_ID, mData.id.toString())
            contentValue.put(KEY_WAREHOUSE_CODE, mData.warehouse_code)
            contentValue.put(KEY_WAREHOUSE_NAME, mData.warehouse_name)
            db.insert(TABLE_EDS_WAREHOUSE, null, contentValue)

        }
    }

    fun insertMenuCustomer(mgraphData: List<UserData.CustomerAction>) {
        val db = this.writableDatabase

        for (mDataHeader in mgraphData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_MENU_ID, mDataHeader.id.toString())
            contentValue.put(KEY_MENU_NAME, mDataHeader.menu_name)
            contentValue.put(KEY_MENU_ICON, mDataHeader.menu_icon)

            db.insert(TABLE_MENU_CUSTOMER, null, contentValue)

        }
    }

    fun insertTotalSaleRouteWise(
        mgraphData: List<TotalSalesData.Data>,
        mgraphHeaderData: List<TotalSalesData.FinalTotal>,
    ) {
        val db = this.writableDatabase

        for (mDataHeader in mgraphData) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)
                contentValue.put(KEY_TAX, mSales.total_vat)

                db.insert(TABLE_ROUTE_SALES, null, contentValue)

            }
        }

        for (mDataHeader in mgraphHeaderData) {


            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "TotalSales")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }
    }

    fun insertTotalOrderRouteWise(
        mgraphData: List<TotalOrderData.Data>,
        mgraphHeaderData: List<TotalOrderData.FinalTotal>,
    ) {
        val db = this.writableDatabase

        for (mDataHeader in mgraphData) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)
                contentValue.put(KEY_TAX, mSales.total_vat)

                db.insert(TABLE_ROUTE_ORDER, null, contentValue)

            }
        }
        for (mDataHeader in mgraphHeaderData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "TotalOrder")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }
    }

    fun insertGraphDailyType(
        mgraphData: List<SalesGraphDailyData.Hour>,
        mgraphHeaderData: List<SalesGraphDailyData.Data>,
        saleTotal: List<SalesGraphDailyData.SaleTotal>
    ) {
        val db = this.writableDatabase

        for (mDataHeader in saleTotal) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_GRAPH_TYPE, "Daily")
                contentValue.put(KEY_TAX, mSales.total_vat)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)

                db.insert(TABLE_ROUTE_GRAPH_HEADER, null, contentValue)

            }
        }

        for (mData in mgraphData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_GRAPH_DAY, mData.hour)
            contentValue.put(KEY_GRAPH_TOTAL, mData.footer_total)
            contentValue.put(KEY_GRAPH_TYPE, "Daily")

            db.insert(TABLE_GRAPH_DATA, null, contentValue)

        }

        for (mDataHeader in mgraphHeaderData) {


            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "Daily")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }
    }

    fun insertRouteGraphDaily(
        mgraphData: List<OrderRouteGraphDailyData.Hour>,
        mgraphHeaderData: List<OrderRouteGraphDailyData.Data>,
        weeklydata: List<OrderRouteGraphDailyData.WeeklyData>
    ) {
        val db = this.writableDatabase

        for (mDataHeader in weeklydata) {

            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "OrderDaily")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }

        for (mData in mgraphData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_GRAPH_DAY, mData.hour)
            contentValue.put(KEY_GRAPH_TOTAL, mData.footer_total)
            contentValue.put(KEY_GRAPH_TYPE, "Daily")

            db.insert(TABLE_ROUTE_GRAPH_DATA, null, contentValue)

        }

        for (mDataHeader in mgraphHeaderData) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)
                contentValue.put(KEY_TAX, mSales.total_vat)
                contentValue.put(KEY_GRAPH_TYPE, "Daily")

                db.insert(TABLE_ROUTE_GRAPH_HEADER, null, contentValue)

            }
        }
    }

    fun insertRouteGraphWeek(
        mgraphData: List<OrderRouteGraphWeekData.Day>,
        mgraphHeaderData: List<OrderRouteGraphWeekData.Data>,
        weeklydata: List<OrderRouteGraphWeekData.WeeklyData>
    ) {
        val db = this.writableDatabase

        for (mDataHeader in weeklydata) {


            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "OrderWeek")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }

        for (mData in mgraphData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_GRAPH_DAY, mData.days)
            contentValue.put(KEY_GRAPH_TOTAL, mData.footer_total)
            contentValue.put(KEY_GRAPH_TYPE, "Week")

            db.insert(TABLE_ROUTE_GRAPH_DATA, null, contentValue)

        }

        for (mDataHeader in mgraphHeaderData) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)
                contentValue.put(KEY_TAX, mSales.total_vat)
                contentValue.put(KEY_GRAPH_TYPE, "Week")

                db.insert(TABLE_ROUTE_GRAPH_HEADER, null, contentValue)

            }
        }
    }


    fun insertRouteGraphMonth(
        mgraphData: List<OrderRouteGraphMonthData.Month>,
        mgraphHeaderData: List<OrderRouteGraphMonthData.Data>,
        weeklydata: List<OrderRouteGraphMonthData.WeeklyData>
    ) {
        val db = this.writableDatabase

        for (mDataHeader in weeklydata) {


            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "OrderMonth")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }

        for (mData in mgraphData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_GRAPH_DAY, mData.month_name)
            contentValue.put(KEY_GRAPH_TOTAL, mData.footer_total)
            contentValue.put(KEY_GRAPH_TYPE, "Month")

            db.insert(TABLE_ROUTE_GRAPH_DATA, null, contentValue)

        }

        for (mDataHeader in mgraphHeaderData) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)
                contentValue.put(KEY_TAX, mSales.total_vat)
                contentValue.put(KEY_GRAPH_TYPE, "Month")

                db.insert(TABLE_ROUTE_GRAPH_HEADER, null, contentValue)

            }
        }
    }


    fun insertGraphWeeklyType(
        mgraphData: List<SalesGraphData.Day>,
        data: List<SalesGraphData.Data>,
        saleTotal: List<SalesGraphData.SaleTotal>
    ) {
        val db = this.writableDatabase

        for (mData in mgraphData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_GRAPH_DAY, mData.days)
            contentValue.put(KEY_GRAPH_TOTAL, mData.footer_total)
            contentValue.put(KEY_GRAPH_TYPE, "Weekly")

            db.insert(TABLE_GRAPH_DATA, null, contentValue)

        }

        for (mDataHeader in saleTotal) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_GRAPH_TYPE, "Weekly")
                contentValue.put(KEY_TAX, mSales.total_vat)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)

                db.insert(TABLE_ROUTE_GRAPH_HEADER, null, contentValue)

            }
        }

        for (mDataHeader in data) {

            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "Weekly")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }
    }

    fun insertGraphMonthlyType(
        mgraphData: List<SalesGraphMonthData.Month>,
        data: List<SalesGraphMonthData.Data>,
        saleTotal: List<SalesGraphMonthData.SaleTotal>
    ) {
        val db = this.writableDatabase

        for (mDataHeader in saleTotal) {
            for (mSales in mDataHeader.totalSales_details) {

                val contentValue = ContentValues()
                contentValue.put(KEY_GROSS_SALES, mSales.total)
                contentValue.put(KEY_NET_SALES, mSales.net_total_amount)
                contentValue.put(KEY_GRAPH_DISCOUNT, mSales.total_discount)
                contentValue.put(KEY_GRAPH_TYPE, "Monthly")
                contentValue.put(KEY_TAX, mSales.total_vat)
                contentValue.put(KEY_ROUTE_ID, mDataHeader.route_id)
                contentValue.put(KEY_ROUTE_COdE, mDataHeader.route_code)

                db.insert(TABLE_ROUTE_GRAPH_HEADER, null, contentValue)

            }
        }

        for (mData in mgraphData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_GRAPH_DAY, mData.month_name)
            contentValue.put(KEY_GRAPH_TOTAL, mData.footer_total)
            contentValue.put(KEY_GRAPH_TYPE, "Monthly")

            db.insert(TABLE_GRAPH_DATA, null, contentValue)

        }

        for (mDataHeader in data) {

            val contentValue = ContentValues()
            contentValue.put(KEY_GROSS_SALES, mDataHeader.total)
            contentValue.put(KEY_NET_SALES, mDataHeader.net_total_amount)
            contentValue.put(KEY_GRAPH_DISCOUNT, mDataHeader.total_discount)
            contentValue.put(KEY_GRAPH_TYPE, "Monthly")
            contentValue.put(KEY_TAX, mDataHeader.total_vat)

            db.insert(TABLE_GRAPH_HEADER, null, contentValue)

        }
    }

    fun insertDistribution(arrData: List<DistributionData.Data>) {

        val db = this.writableDatabase

        for (mData in arrData) {

            if (mData != null) {

                val contentValue = ContentValues()
                contentValue.put(KEY_DISPLAY_TOOL_ID, mData.shelf_id.toString())
                contentValue.put(KEY_CUSTOMER_ID, mData.customer_id)
                contentValue.put(KEY_DISPLAY_TOOL_NAME, mData.shelf_name)

                db.insert(TABLE_DISPLAY_TOOL, null, contentValue)

            }
        }
    }

    fun insertItemDistribution(
        arrData: List<DistributionItemData.Data>
    ) {

        val db = this.writableDatabase

        for (mData in arrData) {
            if (mData != null) {
                for (mModelData in mData.itemDetail) {
                    val contentValue1 = ContentValues()

                    contentValue1.put(KEY_DISPLAY_TOOL_ID, mData.header.shelf_display)
                    contentValue1.put(KEY_DISPLAY_ITEM_NAME, mModelData.material_name)
                    contentValue1.put(KEY_DISPLAY_TOOL_CODE, mModelData.material_code)

                    contentValue1.put(
                        KEY_CUSTOMER_ID,
                        mData.header.customer_id.toString()
                    )
                    contentValue1.put(KEY_ITEM_ID, mModelData.material_id)
                    contentValue1.put(KEY_UOM_ID, mModelData.uom)
                    contentValue1.put(KEY_QTY, mModelData.qty.toString())
                    contentValue1.put(KEY_TOTAL_FACING, mModelData.no_of_phashing.toString())
                    /*contentValue1.put(KEY_ITEM_BRAND_ID, getItemBrandId(mModelData.material_id))*/
                    contentValue1.put(KEY_ITEM_BRAND_ID, "")
                    contentValue1.put(KEY_CAPACITY, mModelData.capacity.toString())

                    db.insert(
                        TABLE_DISPLAY_TOOL_ITEM,
                        null,
                        contentValue1
                    )
                }
            }
        }
    }

    @SuppressLint("Range")
    fun getItemBrandId(mItemId: String): String {
        var name: String = ""

        val db = this.readableDatabase
        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )
            cursor.moveToFirst()
            val count = cursor.getCount()
            if (count > 0)
                name = cursor.getString(cursor.getColumnIndex(KEY_BRAND_NAME))
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return name
    }


    @SuppressLint("Range")
    fun getItemVATId(mItemId: String): String {
        var name: String = ""

        val db = this.readableDatabase
        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )
            cursor.moveToFirst()
            val count = cursor.getCount()
            if (count > 0)
                name = cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC))
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return name
    }

    private fun checkDistributionExist(custId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_DISPLAY_TOOL,
            null,
            "$KEY_CUSTOMER_ID = ?",
            arrayOf<String>(custId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }


    fun insertExpense(mExpense: Expense) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_EXPENSE_NO, mExpense.expenseNo)
        contentValue.put(KEY_EXPENSE_TYPE, mExpense.expenseType)
        contentValue.put(KEY_EXPENSE_TYPE_ID, mExpense.expenseTypeId)
        contentValue.put(KEY_EXPENSE_AMOUNT, mExpense.amount)
        contentValue.put(KEY_COMMENT, mExpense.comment)
        contentValue.put(KEY_DATE, mExpense.date)
        contentValue.put(KEY_CURRENCY, mExpense.currency)
        contentValue.put(KEY_IMAGE1, mExpense.image1)
        contentValue.put(KEY_IMAGE2, mExpense.image2)
        contentValue.put(KEY_IMAGE3, mExpense.image3)
        contentValue.put(KEY_ROUTE_ID, mExpense.route)
        contentValue.put(KEY_TRIP_ID, mExpense.tripId)
        contentValue.put(DATA_MARK_POST, "M")

        db.insert(TABLE_EXPENSE, null, contentValue)

    }

    fun insertCompetitor(mCompetitior: Competitior) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_COMPETITOR_NO, mCompetitior.competitiorNo)
        contentValue.put(KEY_COMPANY_NAME, mCompetitior.companyName)
        contentValue.put(KEY_BRAND_NAME, mCompetitior.brandame)
        contentValue.put(KEY_ITEM_NAME, mCompetitior.itemName)
        contentValue.put(KEY_ITEM_PRICE, mCompetitior.itemPrice)
        contentValue.put(KEY_PROMOTION, mCompetitior.promotion)
        contentValue.put(KEY_COMMENT, mCompetitior.note)
        contentValue.put(KEY_IMAGE1, mCompetitior.image1)
        contentValue.put(KEY_IMAGE2, mCompetitior.image2)
        contentValue.put(KEY_IMAGE3, mCompetitior.image3)
        contentValue.put(KEY_ROUTE_ID, mCompetitior.route)
        contentValue.put(DATA_MARK_POST, "M")

        db.insert(TABLE_COMPETITOR, null, contentValue)

    }


    fun insertDeliveryPost(mDelivery: DeliveryPostData) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_ORDER_NO, mDelivery.orderNo)
        contentValue.put(KEY_DATE, mDelivery.orderDate)
        contentValue.put(KEY_IMAGE1, mDelivery.image1)
        contentValue.put(KEY_IMAGE2, mDelivery.image2)

        contentValue.put(DATA_MARK_POST, "M")

        db.insert(TABLE_DELIVERY_POST, null, contentValue)

    }

    fun insertOutstanding(mInvData: List<OutstandingData.Data>) {
        val db = this.writableDatabase

        for (mData in mInvData) {
            val contentValue1 = ContentValues()
            for (mInnv in mData.invoiceList) {
                val contentValue = ContentValues()
                contentValue.put(KEY_INVOICE_NO, mInnv.invoice_number)
                contentValue.put(KEY_INVOICE_ID, mInnv.invoice_id)
                contentValue.put(KEY_DATE, mInnv.invoice_date)
                contentValue.put(KEY_CUSTOMER_ID, mInnv.customer_id)
                contentValue.put(KEY_TOTAL_AMT, mInnv.total_outstanding)
                contentValue.put(KEY_PAID_AMT, mInnv.total_paid_amount)
                contentValue.put(KEY_PENDING_AMT, mInnv.remaining_outstanding)

                db.insert(TABLE_OUTSTANDING_INVOICE, null, contentValue)
            }
            contentValue1.put(KEY_CUSTOMER_ID, mData.customer_id)
            contentValue1.put(KEY_PENDING_AMT, mData.total_pending_amt)
            db.insert(TABLE_OUTSTANDING_INVOICE_HEADER, null, contentValue1)
        }
    }


    fun insertBankingReport(mInvData: List<BankingReportData.Data>) {
        val db = this.writableDatabase

        for (mInnv in mInvData) {


            val contentValue = ContentValues()
            contentValue.put(KEY_BANK_CODE, mInnv.deposit_code)
            contentValue.put(KEY_BANK_NAME, mInnv.deposit_bank_name)
            contentValue.put(KEY_DATE, mInnv.deposit_date)
            contentValue.put(KEY_TOTAL_AMT, mInnv.deposit_amount)
            contentValue.put(KEY_STATUS, mInnv.status)


            db.insert(TABLE_BANKING_REPORT, null, contentValue)


        }
    }

    fun insertSurvey(mInvData: List<SurveyData.Data>) {
        val db = this.writableDatabase

        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(SURVEY_ID, mData.id)
            contentValue.put(SURVEY_NAME, mData.survey_name)
            db.insert(TABLE_SURVEY_HEADER, null, contentValue)

            for (mInnv in mData.questions) {
                val contentValueQ = ContentValues()
                contentValueQ.put(SURVEY_ID, mData.id)
                contentValueQ.put(QUESTION_ID, mInnv.id.toString())
                contentValueQ.put(QUESTION, mInnv.question)
                contentValueQ.put(QUESTION_TYPE, mInnv.question_type)
                contentValueQ.put(SELECT_BASE_QUESTION, mInnv.question_type_select_based)

                db.insert(TABLE_SURVEY_QUESTION, null, contentValueQ)
            }
        }
    }

    fun insertTaskList(mInvData: List<TaskListData.Data>) {
        val db = this.writableDatabase

        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(KET_TASK_ASSIGN_CODE, mData.assign_task_code)
            contentValue.put(KET_TASK_VALID_FROM, mData.valied_from)
            contentValue.put(KET_TASK_VALID_TO, mData.valied_to)
            contentValue.put(KET_TASK_SALESMEN_NAME, mData.salesman_name)
            contentValue.put(KET_TASK_SALESMEN_CODE, mData.salesman_code)
            db.insert(TABLE_TASK_LIST, null, contentValue)

            for (mInnv in mData.task_details) {
                val contentValueQ = ContentValues()
                contentValueQ.put(KET_TASK_ASSIGN_CODE, mData.assign_task_code)
                contentValueQ.put(KET_TASK_ID, mInnv.task_id.toString())
                contentValueQ.put(KET_TASK_CODE, mInnv.task_code)
                contentValueQ.put(KET_TASK_NAME, mInnv.assign_task_name)
                contentValueQ.put(KET_TASK_DESCRIPTION, mInnv.assign_task_description)
                contentValueQ.put(KET_TASK_STATUS, mInnv.status)

                db.insert(TABLE_TASK_LIST_DETAIL, null, contentValueQ)
            }
        }
    }

    fun insertRouteList(mInvData: List<RouteListData.Data>) {
        val db = this.writableDatabase

        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_ROUTE_ID, mData.id.toString())
            contentValue.put(KEY_ROUTE_COdE, mData.route_code)
            contentValue.put(KEY_ROUTE_NAME, mData.route_name)
            contentValue.put(KEY_ROUTE_DESCRIPTION, mData.route_description)
            contentValue.put(KEY_RIGION_ID, mData.region_id.toString())
            contentValue.put(KEY_RIGION_CODE, mData.region_code)
            contentValue.put(KEY_ROUTE_COMPANY_ID, mData.company_id.toString())

            db.insert(TABLE_ROUTE_LIST, null, contentValue)

        }
    }

    fun insertAdminRouteList(mInvData: List<RouteData.Data>, region_id: String) {
        val db = this.writableDatabase

        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_ROUTE_ID, mData.routeId.toString())
            contentValue.put(KEY_ROUTE_COdE, mData.route_code)
            contentValue.put(KEY_ROUTE_NAME, mData.route_name)
            /* contentValue.put(KEY_RIGION_ID, region_id.toString())*/
            contentValue.put(KEY_WAREHOUSE_ID, mData.warehouse_id.toString())

            db.insert(TABLE_ROUTE_LIST, null, contentValue)

        }
    }

    fun insertSalesRouteList(mInvData: List<UserData.RouteList>) {
        val db = this.writableDatabase

        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_ROUTE_ID, mData.id.toString())
            contentValue.put(KEY_ROUTE_COdE, mData.route_code)
            contentValue.put(KEY_ROUTE_NAME, mData.route_name)


            db.insert(TABLE_SALES_ROUTE_LIST, null, contentValue)

        }
    }


    fun insertRigionList(mInvData: List<RigionListData.Data>) {
        val db = this.writableDatabase

        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_RIGION_ID, mData.id.toString())
            contentValue.put(KEY_RIGION_CODE, mData.region_code)
            contentValue.put(KEY_RIGION_NAME, mData.region_name)
            db.insert(TABLE_RIGION_LIST, null, contentValue)

        }
    }


    fun insertAssignTaskList(mInvData: List<TaskListDateWiseData.Data>) {
        val db = this.writableDatabase

        for (mData in mInvData) {
            for (mDataToday in mData.todayData) {
                mDataToday.str_date = "Today"
                val contentValue = ContentValues()
                contentValue.put(KET_TASK_ID, mDataToday.id.toString())
                contentValue.put(KET_TASK_ASSIGN_CODE, mDataToday.assign_task_code)
                contentValue.put(KET_TASK_VALID_FROM, mDataToday.valied_from)
                contentValue.put(KET_TASK_VALID_TO, mDataToday.valied_to)
                contentValue.put(KET_TASK_NAME, mDataToday.task_name)
                contentValue.put(KEY_TASK_DATE, mDataToday.str_date)
                contentValue.put(KEY_MARCHANT_ID, mDataToday.merchandiser_id)
                db.insert(TABLE_ASSIGN_TASK_LIST, null, contentValue)

            }

            for (mDataTommorow in mData.tomorrow) {
                mDataTommorow.str_date = "Tomorrow"
                val contentValue = ContentValues()
                contentValue.put(KET_TASK_ID, mDataTommorow.id.toString())
                contentValue.put(KET_TASK_ASSIGN_CODE, mDataTommorow.assign_task_code)
                contentValue.put(KET_TASK_VALID_FROM, mDataTommorow.valied_from)
                contentValue.put(KET_TASK_VALID_TO, mDataTommorow.valied_to)
                contentValue.put(KET_TASK_NAME, mDataTommorow.task_name)
                contentValue.put(KEY_TASK_DATE, mDataTommorow.str_date)
                contentValue.put(KEY_MARCHANT_ID, mDataTommorow.merchandiser_id)
                db.insert(TABLE_ASSIGN_TASK_LIST, null, contentValue)

            }

            for (mDataUpcomming in mData.upcomming) {
                mDataUpcomming.str_date = "Upcomming"
                val contentValue = ContentValues()
                contentValue.put(KET_TASK_ID, mDataUpcomming.id.toString())
                contentValue.put(KET_TASK_ASSIGN_CODE, mDataUpcomming.assign_task_code)
                contentValue.put(KET_TASK_VALID_FROM, mDataUpcomming.valied_from)
                contentValue.put(KET_TASK_VALID_TO, mDataUpcomming.valied_to)
                contentValue.put(KET_TASK_NAME, mDataUpcomming.task_name)
                contentValue.put(KEY_TASK_DATE, mDataUpcomming.str_date)
                contentValue.put(KEY_MARCHANT_ID, mDataUpcomming.merchandiser_id)
                db.insert(TABLE_ASSIGN_TASK_LIST, null, contentValue)

            }


        }
    }

    //INSERTComplaint
    fun insertComplaint(mData: Complaint) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_COMPLAINT_ID, mData.complaintId)
        contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
        contentValue.put(KEY_CATEGORY_ID, mData.category)
        contentValue.put(KEY_ITEM_ID, mData.item)
        contentValue.put(KEY_FEEDBACK_TITLE, mData.title)
        contentValue.put(KEY_DESCRIPTION, mData.description)
        contentValue.put(KEY_IMAGES, mData.images)
        contentValue.put(KEY_COMPLAINT_STATUS, mData.status)
        contentValue.put(KEY_ITEM_NAME, mData.itemName)
        contentValue.put(KEY_CATEGORY_NAME, mData.categoryName)
        contentValue.put(KEY_RESPONDED_NAME, mData.responded_name)
        contentValue.put(KEY_RESPONDED_MESSAGE, mData.responded_msg)
        contentValue.put(KEY_RESPONDED_DATE, mData.responded_date)
        contentValue.put(KEY_COMPLAINT_TYPE_ID, mData.complaint_type_id.toString())
        contentValue.put(KEY_COMPLAINT_TYPE_NAME, mData.complaint_type_name)
        contentValue.put(KEY_COMPLAINT_TYPE_CODE, mData.complaint_type_code)
        contentValue.put(DATA_MARK_FOR_POST, "M")

        db.insert(TABLE_COMPLAINT, null, contentValue)

    }


    fun insertComplaintList(arrData: List<ComplaintData.Data>) {
        val db = this.writableDatabase

        for (mData in arrData) {

            if (mData != null) {

                val contentValue = ContentValues()
                contentValue.put(KEY_COMPLAINT_ID, mData.complaint_no)
                contentValue.put(KEY_CUSTOMER_ID, mData.customer_id)
                contentValue.put(KEY_CATEGORY_ID, mData.brand)
                contentValue.put(KEY_ITEM_ID, mData.item)
                contentValue.put(KEY_FEEDBACK_TITLE, mData.about)
                contentValue.put(KEY_DESCRIPTION, mData.complain)
                contentValue.put(
                    KEY_IMAGES,
                    MyApplication.COMPLAINT_IMAGE_URL + mData.complaint_image
                )
                contentValue.put(KEY_COMPLAINT_STATUS, mData.status)
                contentValue.put(KEY_ITEM_NAME, mData.material_name)
                contentValue.put(KEY_CATEGORY_NAME, mData.brand_name)
                contentValue.put(KEY_RESPONDED_NAME, mData.responded_name)
                contentValue.put(KEY_RESPONDED_MESSAGE, mData.responsed_message)
                contentValue.put(KEY_RESPONDED_DATE, mData.responsed_date)
                contentValue.put(KEY_COMPLAINT_TYPE_ID, mData.complaint_type_id.toString())
                contentValue.put(KEY_COMPLAINT_TYPE_NAME, mData.complaint_type_name)
                contentValue.put(KEY_COMPLAINT_TYPE_CODE, mData.complaint_type_code)
                contentValue.put(DATA_MARK_FOR_POST, "Y")


                db.insert(TABLE_COMPLAINT, null, contentValue)

            }
        }


    }

    fun insertComplaintType(arrData: List<ComplaintTypeData.Data>) {
        val db = this.writableDatabase

        for (mData in arrData) {

            if (mData != null) {

                val contentValue = ContentValues()
                contentValue.put(KEY_COMPLAINT_TYPE_ID, mData.complaint_type_id.toString())
                contentValue.put(KEY_COMPLAINT_TYPE_NAME, mData.complaint_type_name)
                contentValue.put(KEY_COMPLAINT_TYPE_CODE, mData.complaint_type_code)


                db.insert(TABLE_COMPLAINT_TYPE, null, contentValue)

            }
        }


    }

    //Payment and Collections

    fun insertPaymentCollection(arrData: List<PaymentCollectionData.Data>) {
        val db = this.writableDatabase

        for (mData in arrData) {

            if (mData != null) {
                try {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_CUSTOMER_CODE, mData.customer_code.toString())
                    contentValue.put(KEY_CUSTOMER_NAME, mData.customer_name)
                    contentValue.put(KEY_TRADING, mData.trading_name)
                    contentValue.put(KEY_TRADING_CODE, mData.trading_center_code)
                    contentValue.put(KEY_OUTSTANDING, mData.amount_outsatnding)

                    db.insert(TABLE_PAYMENT_COLLECTION, null, contentValue)
                } catch (e: Exception) {

                }

            }
        }


    }


    //Planogram List


    fun insertPlanogramList(mInvData: List<PlanogramData.Data>) {
        val db = this.writableDatabase


        for (mData in mInvData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_PLANOGRAM_ID, mData.id.toString())
            contentValue.put(KEY_DISPLAY_TOOL_NAME, mData.shelf_display_name)
            contentValue.put(KEY_PLANOGRAM_CODE, mData.planogram_code)
            contentValue.put(KEY_PLANOGRAM_NAME, mData.planogram_name)
            contentValue.put(KEY_PLANOGRAM_NAME, mData.planogram_name)
            contentValue.put(KEY_VALID_FROM, mData.valid_from)
            contentValue.put(KEY_VALID_TO, mData.valid_to)
            contentValue.put(KEY_PLANOGRAM_NOTE, mData.note)
            db.insert(TABLE_PLANOGRAM, null, contentValue)

            for (mInnv in mData.customer_details) {
                val contentValueQ = ContentValues()
                contentValueQ.put(KEY_PLANOGRAM_ID, mData.id.toString())
                contentValueQ.put(KEY_DISPLAY_TOOL_NAME, mData.shelf_display_name)
                contentValueQ.put(KEY_PLANOGRAM_CODE, mData.planogram_code)
                contentValueQ.put(KEY_PLANOGRAM_NAME, mData.planogram_name)
                contentValueQ.put(KEY_PLANOGRAM_NAME, mData.planogram_name)
                contentValueQ.put(KEY_VALID_FROM, mData.valid_from)
                contentValueQ.put(KEY_VALID_TO, mData.valid_to)
                contentValueQ.put(KEY_PLANOGRAM_NOTE, mData.note)
                contentValueQ.put(KEY_CUSTOMER_ID, mInnv.customer_id.toString())
                contentValueQ.put(KEY_CUSTOMER_CODE, mInnv.customer_code)
                contentValueQ.put(KEY_CUSTOMER_NAME, mInnv.customer_name)
                contentValueQ.put(
                    KEY_IMAGE1,
                    MyApplication.PLANOGRAM_IMAGE_URL + mData.image.planogram_image1
                )
                contentValueQ.put(
                    KEY_IMAGE2,
                    MyApplication.PLANOGRAM_IMAGE_URL + mData.image.planogram_image2
                )
                contentValueQ.put(KEY_STATUS, mInnv.status)

                db.insert(TABLE_PLANOGRAM_CUSTOMER, null, contentValueQ)
            }

            val contentValueI = ContentValues()
            contentValueI.put(KEY_PLANOGRAM_ID, mData.id.toString())
            contentValueI.put(KEY_IMAGE1, mData.image.planogram_image1)
            contentValueI.put(KEY_IMAGE2, mData.image.planogram_image2)
            db.insert(TABLE_PLANOGRAM_IMAGE, null, contentValueI)
        }
    }

    fun checkPlanogramCustomerPosted(mId: String, mPlanId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_PLANOGRAM_POST,
            null,
            "$KEY_CUSTOMER_ID = ? AND $KEY_PLANOGRAM_ID = ?",
            arrayOf<String>(mId, mPlanId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun addOutstanding(
        mInvNo: String,
        mInvId: String,
        mInvDate: String,
        mCustomerId: String,
        mTotalAmt: String
    ) {

        val db = this.writableDatabase
        val contentValue = ContentValues()
        contentValue.put(KEY_INVOICE_NO, mInvNo)
        contentValue.put(KEY_INVOICE_ID, mInvId)
        contentValue.put(KEY_DATE, mInvDate)
        contentValue.put(KEY_CUSTOMER_ID, mCustomerId)
        contentValue.put(KEY_TOTAL_AMT, mTotalAmt)
        contentValue.put(KEY_PAID_AMT, "0.00")
        contentValue.put(KEY_PENDING_AMT, mTotalAmt)

        db.insert(TABLE_OUTSTANDING_INVOICE, null, contentValue)
    }

    fun insertBrand(mBrandData: List<BrandData.Data>) {
        val db = this.writableDatabase

        for (mData in mBrandData) {
            if (!checkBrandExist(mData.brand_id.toString())) {
                val contentValue = ContentValues()
                contentValue.put(KEY_BRAND_ID, mData.brand_id)
                contentValue.put(KEY_BRAND_CODE, mData.brand_code)
                contentValue.put(KEY_BRAND_NAME, mData.brand_name)
                db.insert(TABLE_BRAND, null, contentValue)
            }
        }
    }

    fun insertVanStockItem(mItemList: List<Item>) {
        val db = this.writableDatabase

        for (mData in mItemList) {
            if (!checkVanStockItemExist(mData.itemId.toString())) {
                if (mData.approveQty == "") {
                    mData.approveQty = "0"
                }
                if (mData.approveQty!!.toInt() > 0) {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_ITEM_ID, mData.itemId)
                    contentValue.put(KEY_DISPLAY_UOM, mData.itemUOMId)
                    contentValue.put(KEY_UOM_ID, getItemLowerUOM(mData.itemId.toString()))
                    Log.e("itemuom", getItemLowerUOM(mData.itemId.toString()))
                    if (mData.itemUOMId == getItemLowerUOM(mData.itemId.toString())) {
                        contentValue.put(KEY_QTY, mData.approveQty!!)
                        contentValue.put(KEY_REMAIN_QTY, mData.approveQty!!)
                    } else {
                        var mUPC =
                            getItemUOMUPC(mData.itemId.toString(), mData.itemUOMId.toString())
                        Log.e("itemuom2", mUPC)
                        var mLoweQty = mData.approveQty!!.toInt() * mUPC.toInt()
                        contentValue.put(KEY_QTY, mLoweQty)
                        contentValue.put(KEY_REMAIN_QTY, mLoweQty)
                    }
                    contentValue.put(
                        KEY_SAMPLE_MATERIAL_PERMISSION,
                        mData.samplePermission.toString()
                    )

                    db.insert(TABLE_VAN_STOCK, null, contentValue)
                }
            } else {

                var mRemain = getItemVanQty(mData.itemId.toString(), "Remaining")
                var mApprove = getItemVanQty(mData.itemId.toString(), "Approve")

                var mLoweQty = 0
                if (mData.itemUOMId == getItemLowerUOM(mData.itemId.toString())) {
                    if (mData.approveQty == "") {
                        mData.approveQty = "0"
                    }
                    mLoweQty = mData.approveQty!!.toInt()
                } else {
                    try {
                        if (mData.approveQty == "") {
                            mData.approveQty = "0"
                        }
                        var mUPC =
                            getItemUOMUPC(mData.itemId.toString(), mData.itemUOMId.toString())
                        mLoweQty = mData.approveQty!!.toInt() * mUPC.toInt()
                    } catch (e: Exception) {

                    }
                }
                var mFinalRemainn = mLoweQty + mRemain.toInt()
                var mFinalApprove = mLoweQty + mApprove.toInt()
                val contentValue = ContentValues()
                contentValue.put(KEY_QTY, mFinalApprove)
                contentValue.put(KEY_REMAIN_QTY, mFinalRemainn)

                db.update(
                    TABLE_VAN_STOCK, contentValue,
                    "$KEY_ITEM_ID = ?", arrayOf<String>(mData.itemId.toString())
                )


//                if (mData.approveQty!!.toInt() > 0) {
//                    val contentValue = ContentValues()
//                    contentValue.put(KEY_ITEM_ID, mData.itemId)
//                    contentValue.put(KEY_DISPLAY_UOM, mData.itemUOMId)
//                    contentValue.put(KEY_UOM_ID, getItemLowerUOM(mData.itemId.toString()))
//                    Log.e("itemuom", getItemLowerUOM(mData.itemId.toString()))
//                    if (mData.itemUOMId == getItemLowerUOM(mData.itemId.toString())) {
//                        contentValue.put(KEY_QTY, mData.approveQty!!)
//                        contentValue.put(KEY_REMAIN_QTY, mData.approveQty!!)
//                    } else {
//                        var mUPC =
//                            getItemUOMUPC(mData.itemId.toString(), mData.itemUOMId.toString())
//                        Log.e("itemuom2", mUPC)
//                        var mLoweQty = mData.approveQty!!.toInt() * mUPC.toInt()
//                        contentValue.put(KEY_QTY, mLoweQty)
//                        contentValue.put(KEY_REMAIN_QTY, mLoweQty)
//                    }
//
//                    db.insert(TABLE_VAN_STOCK, null, contentValue)
//
//                }
            }
        }
    }


    fun insertDeliveryStockItem(mItemList: List<DeliveryStockData.Data>) {
        val db = this.writableDatabase

        for (mData in mItemList) {
            //   if (!checkDeliveryVanStockItemExist(mData.item_id.toString())) {

            val contentValue = ContentValues()
            contentValue.put(KEY_ITEM_ID, mData.item_id)
            contentValue.put(KEY_DISPLAY_UOM, mData.uom_id)
            //    contentValue.put(KEY_UOM_ID, getItemLowerUOM(mData.item_id.toString()))
            // contentValue.put(KEY_DISPLAY_UOM, "")
            contentValue.put(KEY_UOM_ID, mData.uom_id)
            contentValue.put(KEY_QTY, mData.qty!!)
            contentValue.put(KEY_REMAIN_QTY, mData.qty!!)
            Log.e("itemuom", getItemLowerUOM(mData.item_id.toString()))

            /* if (mData.uom_id == getItemLowerUOM(mData.item_id.toString())) {
                 contentValue.put(KEY_QTY, mData.qty!!)
                 contentValue.put(KEY_REMAIN_QTY, mData.qty!!)
             } else {
                 var mUPC =
                     getItemUOMUPC(mData.item_id.toString(), mData.item_id.toString())
                 Log.e("itemuom2", mUPC)
                 var mLoweQty = mData.qty!!.toInt() * mUPC.toInt()
                 contentValue.put(KEY_QTY, mLoweQty)
                 contentValue.put(KEY_REMAIN_QTY, mLoweQty)
             }*/

            db.insert(TABLE_DELIVERY_VAN_STOCK, null, contentValue)

            // }
        }
    }

    //get Free Goods available
    @SuppressLint("Range")
    fun isItemAvailable(itemId: String, saleQty: String): Boolean {
        var isContain = false
        val db = this.getReadableDatabase()
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VAN_STOCK + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(itemId)
            )
            if (cursor.count > 0) {
                if (cursor.moveToFirst()) {
                    var qBty =
                        cursor.getString(/* columnIndex = */ cursor.getColumnIndex(KEY_REMAIN_QTY))
                            .toDouble()
                    if (qBty >= saleQty.toDouble()) {
                        isContain = true
                    }
                }
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return isContain
    }

    //Update Load Request Post
    fun updateDelvieryStatus(orderNo: String): Int {
        val contentValues = ContentValues()

        contentValues.put(DELIVERY_STATUS, "1")
        val db = this.writableDatabase
        return db.update(
            TABLE_DELIVERY_HEADER,
            contentValues, "$DELIVERY_ID= ? ", arrayOf(orderNo)
        )
    }

    //Update Load Request Post
    fun updateDelvieryLoadStatus(orderNo: String): Int {
        val contentValues = ContentValues()

        contentValues.put(KEY_LOAD_STATUS, "delivered")
        val db = this.writableDatabase
        return db.update(
            TABLE_DELIVERY_HEADER,
            contentValues, "$DELIVERY_ID= ? ", arrayOf(orderNo)
        )
    }

    fun addCustomer(
        custId: String,
        mCode: String,
        mName: String,
        mOwner: String,
        mEmail: String,
        mPhone: String,
        mTin: String,
        mAddress: String,
        mRegion: String,
        mSubRegion: String,
        mCity: String,
        mCountry: String,
        mCreditDay: String,
        mCreditLimit: String,
        mPaymentTerm: String,
        mLanguage: String,
        mCategory: String,
        mTreding: String,
        mRouteId: String,
        modifyType: String,
        mEFType: String,
        mTradName: String,
        mLAName: String,
        mImage: String,
        mCustStatus: String,
        mSubCategoryId: String,
        mWarehouse: String?
    ) {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (!checkPendingCustomerExist(mCode.toString())) {
            contentValue.put(KEY_CUSTOMER_ID, custId)
            contentValue.put(KEY_CUSTOMER_CODE, mCode)
            contentValue.put(KEY_CUSTOMER_NAME, mName)
            contentValue.put(KEY_OWNER_NAME, mOwner)
            contentValue.put(KEY_CUSTOMER_TYPE, mPaymentTerm)
            contentValue.put(KEY_CUSTOMER_EMAIL, mEmail)
            contentValue.put(KEY_CUSTOMER_PHONE, mPhone)
            contentValue.put(KEY_CUSTOMER_TRN, mTin)
            contentValue.put(KEY_ADDRESS, mAddress)
            contentValue.put(KEY_ROUTE_ID, mRouteId)
            contentValue.put(KEY_CATEGORY_ID, mCategory)
            contentValue.put(KEY_CATEGORY_NAME, "")
            contentValue.put(KEY_REGION_ID, mRegion)
            contentValue.put(KEY_REGION_NAME, "")
            contentValue.put(KEY_SUB_REGION_ID, mSubRegion)
            contentValue.put(KEY_SUB_REGION_NAME, "")
            contentValue.put(KEY_CITY_ID, mCity)
            contentValue.put(KEY_CITY_NAME, "")
            contentValue.put(KEY_COUNTRY_ID, mCountry)
            contentValue.put(KEY_COUNTRY, "")
            contentValue.put(KEY_CREDIT_DAYS, mCreditDay)
            contentValue.put(KEY_CREDIT_LIMIT, mCreditLimit)
            contentValue.put(KEY_LATITUDE, AppConstants.Latitude)
            contentValue.put(KEY_LONGITUDE, AppConstants.Longitude)
            contentValue.put(KEY_TRADING, mTradName)
            contentValue.put(KEY_TRADING_ID, mTreding)
            contentValue.put(KEY_PAYMENT_ID, mPaymentTerm)
            contentValue.put(KEY_LANGUAGE, mLAName)
            contentValue.put(KEY_LANGUAGE_ID, mLanguage)
            contentValue.put(KEY_OUTSTANDING, "0")
            contentValue.put(KEY_RADIUS, "0")
            contentValue.put(KEY_EFRIS_TYPE, mEFType)
            contentValue.put(KEY_IMAGE1, mImage)
            contentValue.put(KEY_CUSTOMER_STATUS, mCustStatus)
            contentValue.put(KEY_CATEGORY_SUB_ID, mSubCategoryId)

            contentValue.put(KEY_OWNER_BUSINESS_NAME, "")
            contentValue.put(KEY_OWNER_CONTACT, "")
            contentValue.put(KEY_OUTLET_TAG, "")
            contentValue.put(KEY_STOCK_HOLDING, "")
            contentValue.put(KEY_STOCK_REVENUE, "")

            contentValue.put(KEY_WAREHOUSE_ID, mWarehouse)
            contentValue.put(DATA_MARK_POST, "M")
            contentValue.put(KEY_MODFICATION_TYPE, modifyType)

            db.insert(TABLE_PENDING_CUSTOMER, null, contentValue)
        } else {
            contentValue.put(KEY_CUSTOMER_ID, custId)
            contentValue.put(KEY_CUSTOMER_NAME, mName)
            contentValue.put(KEY_OWNER_NAME, mOwner)
            contentValue.put(KEY_CUSTOMER_TYPE, mPaymentTerm)
            contentValue.put(KEY_CUSTOMER_EMAIL, mEmail)
            contentValue.put(KEY_CUSTOMER_PHONE, mPhone)
            contentValue.put(KEY_CUSTOMER_TRN, mTin)
            contentValue.put(KEY_ADDRESS, mAddress)
            contentValue.put(KEY_ROUTE_ID, mRouteId)
            contentValue.put(KEY_CATEGORY_ID, mCategory)
            contentValue.put(KEY_CATEGORY_NAME, "")
            contentValue.put(KEY_REGION_ID, mRegion)
            contentValue.put(KEY_REGION_NAME, "")
            contentValue.put(KEY_SUB_REGION_ID, mSubRegion)
            contentValue.put(KEY_SUB_REGION_NAME, "")
            contentValue.put(KEY_CITY_ID, mCity)
            contentValue.put(KEY_CITY_NAME, "")
            contentValue.put(KEY_COUNTRY_ID, mCountry)
            contentValue.put(KEY_COUNTRY, "")
            contentValue.put(KEY_CREDIT_DAYS, mCreditDay)
            contentValue.put(KEY_CREDIT_LIMIT, mCreditLimit)
            contentValue.put(KEY_LATITUDE, AppConstants.Latitude)
            contentValue.put(KEY_LONGITUDE, AppConstants.Longitude)
            contentValue.put(KEY_TRADING, mTradName)
            contentValue.put(KEY_TRADING_ID, mTreding)
            contentValue.put(KEY_PAYMENT_ID, mPaymentTerm)
            contentValue.put(KEY_LANGUAGE, mLAName)
            contentValue.put(KEY_LANGUAGE_ID, mLanguage)
            contentValue.put(KEY_OUTSTANDING, "0")
            contentValue.put(KEY_RADIUS, "0")
            contentValue.put(DATA_MARK_POST, "M")
            contentValue.put(KEY_EFRIS_TYPE, mEFType)
            contentValue.put(KEY_IMAGE1, mImage)
            contentValue.put(KEY_CUSTOMER_STATUS, mCustStatus)
            contentValue.put(KEY_CATEGORY_SUB_ID, mSubCategoryId)
            contentValue.put(KEY_MODFICATION_TYPE, modifyType)
            contentValue.put(KEY_OWNER_BUSINESS_NAME, "")
            contentValue.put(KEY_OWNER_CONTACT, "")
            contentValue.put(KEY_OUTLET_TAG, "")
            contentValue.put(KEY_STOCK_HOLDING, "")
            contentValue.put(KEY_STOCK_REVENUE, "")
            contentValue.put(KEY_WAREHOUSE_ID, mWarehouse)
            db.update(
                TABLE_PENDING_CUSTOMER, contentValue,
                "$KEY_CUSTOMER_CODE = ?", arrayOf<String>(mCode)
            )
        }
    }

//    contentValue.put(KEY_CUSTOMER_TRN, if (mData.tin_no != null) mData.tin_no else "")
//    contentValue.put(KEY_CITY_NAME, if (mData.city_name!=null) mData.city_name else "c")
//    if (mData.thresold_frequency != null) {
//        contentValue.put(KEY_RADIUS, mData.thresold_frequency)
//    } else {
//        contentValue.put(KEY_RADIUS, "")
//    }


    fun edsRouteEditCustomer(
        custId: String,
        mCode: String,
        mName: String,
        mPhone: String,
        mOutletName: String,
        mOwner: String,
        mOwnerNumber: String,
        mCategory: String,
        mSubCategoryId: String,
        mEFType: String,
        mTin: String,
        mOutletTag: String,
        mStockHolding: String,
        mStockRevenue: String,
        mEmail: String,
        mAddress: String,
        mRegion: String,
        mSubRegion: String,
        mCity: String,
        mCountry: String,
        mCreditDay: String,
        mCreditLimit: String,
        mPaymentTerm: String,
        mLanguage: String,
        mTreding: String,
        mRouteId: String,
        modifyType: String,
        mTradName: String,
        mLAName: String,
        mImage: String,
        mCustStatus: String,
        mComment: String,
        mEdsCode: String,
        mWarehouseId: String,
        mEstimatedScale: String
    ) {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (!checkPendingCustomerExist(mCode.toString())) {
            contentValue.put(KEY_CUSTOMER_ID, custId)
            contentValue.put(KEY_CUSTOMER_CODE, mCode)
            contentValue.put(KEY_CUSTOMER_NAME, mName)
            contentValue.put(KEY_OWNER_NAME, mOwner)
            contentValue.put(KEY_CUSTOMER_TYPE, mPaymentTerm)
            contentValue.put(KEY_CUSTOMER_EMAIL, mEmail)
            contentValue.put(KEY_CUSTOMER_PHONE, mPhone)
            contentValue.put(KEY_CUSTOMER_TRN, mTin)
            contentValue.put(KEY_ADDRESS, mAddress)
            contentValue.put(KEY_ROUTE_ID, mRouteId)
            contentValue.put(KEY_CATEGORY_ID, mCategory)
            contentValue.put(KEY_CATEGORY_NAME, "")
            contentValue.put(KEY_REGION_ID, mRegion)
            contentValue.put(KEY_REGION_NAME, "")
            contentValue.put(KEY_SUB_REGION_ID, mSubRegion)
            contentValue.put(KEY_SUB_REGION_NAME, "")
            contentValue.put(KEY_CITY_ID, mCity)
            contentValue.put(KEY_CITY_NAME, "")
            contentValue.put(KEY_COUNTRY_ID, mCountry)
            contentValue.put(KEY_COUNTRY, "")
            contentValue.put(KEY_CREDIT_DAYS, mCreditDay)
            contentValue.put(KEY_CREDIT_LIMIT, mCreditLimit)
            contentValue.put(KEY_LATITUDE, AppConstants.Latitude)
            contentValue.put(KEY_LONGITUDE, AppConstants.Longitude)
            contentValue.put(KEY_TRADING, mTradName)
            contentValue.put(KEY_TRADING_ID, mTreding)
            contentValue.put(KEY_PAYMENT_ID, mPaymentTerm)
            contentValue.put(KEY_LANGUAGE, mLAName)
            contentValue.put(KEY_LANGUAGE_ID, mLanguage)
            contentValue.put(KEY_OUTSTANDING, "0")
            contentValue.put(KEY_RADIUS, "0")
            contentValue.put(KEY_EFRIS_TYPE, mEFType)
            contentValue.put(KEY_IMAGE1, mImage)
            contentValue.put(KEY_CUSTOMER_STATUS, mCustStatus)
            contentValue.put(KEY_CATEGORY_SUB_ID, mSubCategoryId)

            contentValue.put(KEY_OWNER_BUSINESS_NAME, mOutletName)
            contentValue.put(KEY_COMMENT, mComment)
            contentValue.put(KEY_OWNER_CONTACT, mOwnerNumber)
            contentValue.put(KEY_OUTLET_TAG, mOutletTag)
            contentValue.put(KEY_STOCK_HOLDING, mStockHolding)
            contentValue.put(KEY_STOCK_REVENUE, mStockRevenue)
            contentValue.put(KEY_EDS_CODE, mEdsCode)
            contentValue.put(KEY_STATUS, mCustStatus)

            contentValue.put(KEY_WAREHOUSE_ID, mWarehouseId)
            contentValue.put(DATA_MARK_POST, "M")
            contentValue.put(KEY_MODFICATION_TYPE, modifyType)
            contentValue.put(KEY_ESTIMATED_SCALE, mEstimatedScale)

            db.insert(TABLE_PENDING_CUSTOMER, null, contentValue)
        } else {
            contentValue.put(KEY_CUSTOMER_ID, custId)
            contentValue.put(KEY_CUSTOMER_NAME, mName)
            contentValue.put(KEY_OWNER_NAME, mOwner)
            contentValue.put(KEY_CUSTOMER_TYPE, mPaymentTerm)
            contentValue.put(KEY_CUSTOMER_EMAIL, mEmail)
            contentValue.put(KEY_CUSTOMER_PHONE, mPhone)
            contentValue.put(KEY_CUSTOMER_TRN, mTin)
            contentValue.put(KEY_ADDRESS, mAddress)
            contentValue.put(KEY_ROUTE_ID, mRouteId)
            contentValue.put(KEY_CATEGORY_ID, mCategory)
            contentValue.put(KEY_CATEGORY_NAME, "")
            contentValue.put(KEY_REGION_ID, mRegion)
            contentValue.put(KEY_REGION_NAME, "")
            contentValue.put(KEY_SUB_REGION_ID, mSubRegion)
            contentValue.put(KEY_SUB_REGION_NAME, "")
            contentValue.put(KEY_CITY_ID, mCity)
            contentValue.put(KEY_CITY_NAME, "")
            contentValue.put(KEY_COUNTRY_ID, mCountry)
            contentValue.put(KEY_COUNTRY, "")
            contentValue.put(KEY_CREDIT_DAYS, mCreditDay)
            contentValue.put(KEY_CREDIT_LIMIT, mCreditLimit)
            contentValue.put(KEY_LATITUDE, AppConstants.Latitude)
            contentValue.put(KEY_LONGITUDE, AppConstants.Longitude)
            contentValue.put(KEY_TRADING, mTradName)
            contentValue.put(KEY_TRADING_ID, mTreding)
            contentValue.put(KEY_PAYMENT_ID, mPaymentTerm)
            contentValue.put(KEY_LANGUAGE, mLAName)
            contentValue.put(KEY_LANGUAGE_ID, mLanguage)
            contentValue.put(KEY_OUTSTANDING, "0")
            contentValue.put(KEY_RADIUS, "0")
            contentValue.put(DATA_MARK_POST, "M")
            contentValue.put(KEY_EFRIS_TYPE, mEFType)
            contentValue.put(KEY_IMAGE1, mImage)
            contentValue.put(KEY_CUSTOMER_STATUS, mCustStatus)
            contentValue.put(KEY_CATEGORY_SUB_ID, mSubCategoryId)
            contentValue.put(KEY_MODFICATION_TYPE, modifyType)
            contentValue.put(KEY_OWNER_BUSINESS_NAME, mOutletName)
            contentValue.put(KEY_COMMENT, mComment)
            contentValue.put(KEY_OWNER_CONTACT, mOwnerNumber)
            contentValue.put(KEY_OUTLET_TAG, mOutletTag)
            contentValue.put(KEY_STOCK_HOLDING, mStockHolding)
            contentValue.put(KEY_STOCK_REVENUE, mStockRevenue)
            contentValue.put(KEY_EDS_CODE, mEdsCode)
            contentValue.put(KEY_STATUS, mCustStatus)
            contentValue.put(KEY_WAREHOUSE_ID, mWarehouseId)
            contentValue.put(KEY_ESTIMATED_SCALE, mEstimatedScale)
            db.update(
                TABLE_PENDING_CUSTOMER, contentValue,
                "$KEY_CUSTOMER_CODE = ?", arrayOf<String>(mCode)
            )
        }
    }


    fun edsAddCustomer(
        custId: String,
        mCode: String,
        mName: String,
        mPhone: String,
        mOutletName: String,
        mOwner: String,
        mOwnerNumber: String,
        mCategory: String,
        mSubCategoryId: String,
        mEFType: String,
        mTin: String,
        mOutletTag: String,
        mStockHolding: String,
        mStockRevenue: String,
        mEmail: String,
        mAddress: String,
        mRegion: String,
        mSubRegion: String,
        mCity: String,
        mCountry: String,
        mCreditDay: String,
        mCreditLimit: String,
        mPaymentTerm: String,
        mLanguage: String,
        mTreding: String,
        mRouteId: String,
        modifyType: String,
        mTradName: String,
        mLAName: String,
        mImage: String,
        mCustStatus: String,
        mComment: String,
        mEdsCode: String,
        mWarehouseId: String,
        mEstimatedScale: String
    ) {
        val db = this.writableDatabase
        val contentValue = ContentValues()

        contentValue.put(KEY_CUSTOMER_ID, custId)
        contentValue.put(KEY_CUSTOMER_CODE, mCode)
        contentValue.put(KEY_CUSTOMER_NAME, mName)

        contentValue.put(KEY_OWNER_BUSINESS_NAME, mOutletName)
        contentValue.put(KEY_OWNER_NAME, mOwner)
        contentValue.put(KEY_OWNER_CONTACT, mOwnerNumber)
        contentValue.put(KEY_OUTLET_TAG, mOutletTag)
        contentValue.put(KEY_STOCK_HOLDING, mStockHolding)
        contentValue.put(KEY_STOCK_REVENUE, mStockRevenue)

        contentValue.put(KEY_CUSTOMER_TYPE, mPaymentTerm)
        contentValue.put(KEY_CUSTOMER_EMAIL, mEmail)
        contentValue.put(KEY_CUSTOMER_PHONE, mPhone)
        contentValue.put(KEY_CUSTOMER_TRN, mTin)
        contentValue.put(KEY_ADDRESS, mAddress)
        contentValue.put(KEY_ROUTE_ID, mRouteId)
        contentValue.put(KEY_CATEGORY_ID, mCategory)
        contentValue.put(KEY_CATEGORY_NAME, "")
        contentValue.put(KEY_REGION_ID, mRegion)
        contentValue.put(KEY_REGION_NAME, "")
        contentValue.put(KEY_SUB_REGION_ID, mSubRegion)
        contentValue.put(KEY_SUB_REGION_NAME, "")
        contentValue.put(KEY_CITY_ID, mCity)
        contentValue.put(KEY_CITY_NAME, "")
        contentValue.put(KEY_COUNTRY_ID, mCountry)
        contentValue.put(KEY_COUNTRY, "")
        contentValue.put(KEY_CREDIT_DAYS, mCreditDay)
        contentValue.put(KEY_CREDIT_LIMIT, mCreditLimit)
        contentValue.put(KEY_LATITUDE, AppConstants.Latitude)
        contentValue.put(KEY_LONGITUDE, AppConstants.Longitude)
        contentValue.put(KEY_TRADING, mTradName)
        contentValue.put(KEY_TRADING_ID, mTreding)
        contentValue.put(KEY_PAYMENT_ID, mPaymentTerm)
        contentValue.put(KEY_LANGUAGE, mLAName)
        contentValue.put(KEY_LANGUAGE_ID, mLanguage)
        contentValue.put(KEY_OUTSTANDING, "0")
        contentValue.put(KEY_RADIUS, "0")
        contentValue.put(KEY_EFRIS_TYPE, mEFType)
        contentValue.put(KEY_IMAGE1, mImage)
        contentValue.put(KEY_CUSTOMER_STATUS, mCustStatus)
        contentValue.put(KEY_CATEGORY_SUB_ID, mSubCategoryId)
        contentValue.put(KEY_COMMENT, mComment)
        contentValue.put(KEY_EDS_CODE, mEdsCode)
        contentValue.put(DATA_MARK_POST, "M")
        contentValue.put(KEY_MODFICATION_TYPE, modifyType)
        contentValue.put(KEY_WAREHOUSE_ID, mWarehouseId)
        contentValue.put(KEY_ESTIMATED_SCALE, mEstimatedScale)


        db.insert(TABLE_EDS_CUTOMER, null, contentValue)
    }

    fun insertBankingReportCash(
        cash_no: String,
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
        upload_receipt: String,
        bank_name1: String
    ) {
        /* val db = this.writableDatabase

         for (mInnv in mInvData) {


             val contentValue = ContentValues()
             contentValue.put(KEY_BANK_CODE, mInnv.deposit_code)
             contentValue.put(KEY_BANK_NAME, mInnv.deposit_bank_name)
             contentValue.put(KEY_DATE, mInnv.deposit_date)
             contentValue.put(KEY_TOTAL_AMT, mInnv.deposit_amount)
             contentValue.put(KEY_STATUS, mInnv.status)





         }*/
        val db = this.writableDatabase
        val contentValue = ContentValues()

        contentValue.put(KEY_TOTAL_AMT, deposit_amount)
        contentValue.put(KEY_DATE, deposit_date)
        contentValue.put(KEY_BANK_NAME, bank_name1)
        contentValue.put(KEY_STATUS, "Pending")
        contentValue.put(KEY_BANK_CODE, bank_name)

        db.insert(TABLE_BANKING_REPORT, null, contentValue)
    }

    fun addCashDeposit(
        cash_no: String,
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
        upload_receipt: String,
        bank_name1: String,
        mTripId: String,
        str_lat: String,
        str_lng: String

    ) {
        val db = this.writableDatabase
        val contentValue = ContentValues()

        contentValue.put(KEY_CASH_NO, cash_no)
        contentValue.put(KEY_COMMENT, remark)
        contentValue.put(KEY_DEPOSIT_AMOUNT, deposit_amount)
        contentValue.put(KEY_DEPOSIT_DATE, deposit_date)
        contentValue.put(KEY_AGENT_NO, agent_number)
        contentValue.put(KEY_AGENT_NAME, agent_name)

        contentValue.put(KEY_REG_NAME, registeres_name)
        contentValue.put(KEY_MOBILE_NUMBER, mobile_number)
        contentValue.put(KEY_MOBILE_LINE, mobile_line)
        contentValue.put(KEY_ADDRESS, address)
        contentValue.put(KEY_BRANCH, branch)
        contentValue.put(KEY_BANK, bank_name)
        contentValue.put(KEY_DEPOSIT_TYPE, deposit_type)
        contentValue.put(KEY_LATITUDE, str_lat)
        contentValue.put(KEY_LONGITUDE, str_lng)
        contentValue.put(KEY_IMAGES, upload_receipt)
        contentValue.put(KEY_STATUS, "Pending")
        contentValue.put(KEY_BANK_NAME, bank_name1)
        contentValue.put(DATA_MARK_POST, "M")
        contentValue.put(KEY_TRIP_ID, mTripId)


        db.insert(TABLE_CASH_DEPOSIT, null, contentValue)
    }


    @SuppressLint("Range")
    fun getAllCashDepositList(): ArrayList<CashDeposit> {
        var mList: ArrayList<CashDeposit> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CASH_DEPOSIT), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = CashDeposit()
                    try {
                        mOrder.deposit_bank_name =
                            cursor.getString(cursor.getColumnIndex(KEY_BANK_NAME))
                    } catch (e: Exception) {
                        mOrder.deposit_bank_name = ""
                    }
                    mOrder.deposit_amount =
                        cursor.getString(cursor.getColumnIndex(KEY_DEPOSIT_AMOUNT))
                    mOrder.deposit_date = cursor.getString(cursor.getColumnIndex(KEY_DEPOSIT_DATE))
                    mOrder.status = cursor.getString(cursor.getColumnIndex(KEY_STATUS))
                    mOrder.data_mark = cursor.getString(cursor.getColumnIndex(DATA_MARK_POST))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllCashDepositListReport(): ArrayList<BankingReport> {
        var mList: ArrayList<BankingReport> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CASH_DEPOSIT), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var paymentCollection = BankingReport()
                    /* try {
                         mOrder.deposit_bank_name =
                             cursor.getString(cursor.getColumnIndex(KEY_BANK_NAME))
                     } catch (e: Exception) {
                         mOrder.deposit_bank_name = ""
                     }
                     mOrder.deposit_amount =
                         cursor.getString(cursor.getColumnIndex(KEY_DEPOSIT_AMOUNT))
                     mOrder.deposit_date = cursor.getString(cursor.getColumnIndex(KEY_DEPOSIT_DATE))
                     mOrder.status = cursor.getString(cursor.getColumnIndex(KEY_STATUS))
                     mOrder.data_mark = cursor.getString(cursor.getColumnIndex(DATA_MARK_POST))*/

                    paymentCollection.deposit_bank_name = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_BANK_NAME
                        )
                    )
                    paymentCollection.deposit_code = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_BANK_NAME
                        )
                    )
                    paymentCollection.deposit_date = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_DEPOSIT_DATE
                        )
                    )
                    paymentCollection.status = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_STATUS
                        )
                    )
                    paymentCollection.amount_outsatnding = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_DEPOSIT_AMOUNT
                        )
                    )


                    mList.add(paymentCollection)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun insertCashDepositList(arrData: List<CashDepositData.Data>) {
        val db = this.writableDatabase

        for (mData in arrData) {

            if (mData != null) {
                try {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_BANK_NAME, mData.deposit_bank_name.toString())
                    contentValue.put(KEY_DEPOSIT_AMOUNT, mData.deposit_amount)
                    contentValue.put(KEY_DEPOSIT_DATE, mData.deposit_date)
                    contentValue.put(KEY_STATUS, mData.status)
                    contentValue.put(DATA_MARK_POST, "Y")


                    db.insert(TABLE_CASH_DEPOSIT, null, contentValue)
                } catch (e: Exception) {

                }

            }
        }


    }

    fun insertCustomer(mCustData: List<CustomerData.Data>) {
        val db = this.writableDatabase
        for (mData in mCustData) {
            if (!checkCustomerExist(mData.customerId.toString())) {
                val contentValue = ContentValues()

                contentValue.put(
                    KEY_CUSTOMER_ID,
                    if (mData.customerId != null) mData.customerId.toString() else "j"
                )

                contentValue.put(
                    KEY_CUSTOMER_CODE,
                    if (mData.customerCode != null) mData.customerCode else "i"
                )

                contentValue.put(
                    KEY_CUSTOMER_NAME,
                    if (mData.customerName != null) mData.customerName else "l"
                )

                contentValue.put(
                    KEY_OWNER_NAME,
                    if (mData.outlet_manager_name != null) mData.outlet_manager_name else "j"
                )

                contentValue.put(
                    KEY_CUSTOMER_TYPE,
                    if (mData.customerType != null) mData.customerType else "k"
                )

                contentValue.put(KEY_CUSTOMER_EMAIL, if (mData.email != null) mData.email else "l")
                contentValue.put(KEY_CUSTOMER_PHONE, if (mData.phone != null) mData.phone else "p")
                contentValue.put(KEY_ADDRESS, if (mData.address != null) mData.address else "l")
                contentValue.put(KEY_ROUTE_ID, if (mData.route_id != null) mData.route_id else "h")
                contentValue.put(KEY_CUSTOMER_TRN, if (mData.tin_no != null) mData.tin_no else "")

                contentValue.put(
                    KEY_CATEGORY_ID,
                    if (mData.customer_category_id != null) mData.customer_category_id else "k"
                )
                contentValue.put(
                    KEY_CATEGORY_NAME,
                    if (mData.customer_category_name != null) mData.customer_category_name else "k"
                )
                contentValue.put(
                    KEY_REGION_ID,
                    if (mData.region_id != null) mData.region_id else "j"
                )
                contentValue.put(
                    KEY_REGION_NAME,
                    if (mData.region_name != null) mData.region_name else "r"
                )
                contentValue.put(
                    KEY_SUB_REGION_ID,
                    if (mData.sub_region_id != null) mData.sub_region_id else "u"
                )
                contentValue.put(
                    KEY_SUB_REGION_NAME,
                    if (mData.sub_region_name != null) mData.sub_region_name else "j"
                )
                contentValue.put(KEY_CITY_ID, if (mData.city_id != null) mData.city_id else "j")

                contentValue.put(
                    KEY_COUNTRY_ID,
                    if (mData.country_id != null) mData.country_id else "h"
                )
                contentValue.put(
                    KEY_COUNTRY,
                    if (mData.country_name != null) mData.country_name else "y"
                )
                //mData.credit_days
                contentValue.put(
                    KEY_CREDIT_DAYS,
                    if (mData.credit_days != null) mData.credit_days else "p"
                )
                contentValue.put(
                    KEY_CREDIT_LIMIT,
                    if (mData.credit_limit != null) mData.credit_limit else "o"
                )

                if (mData.latitude != null) {
                    contentValue.put(KEY_LATITUDE, mData.latitude)
                } else {
                    contentValue.put(KEY_LATITUDE, "y")
                }

                if (mData.language_name != null) {
                    contentValue.put(KEY_LANGUAGE, mData.language_name)
                } else {
                    contentValue.put(KEY_LANGUAGE, "")
                }

                if (mData.language_id != null) {
                    contentValue.put(KEY_LANGUAGE_ID, mData.language_id)
                } else {
                    contentValue.put(KEY_LANGUAGE_ID, "")
                }

                if (mData.longitude != null) {
                    contentValue.put(KEY_LONGITUDE, mData.longitude)
                } else {
                    contentValue.put(KEY_LONGITUDE, "d")
                }

                if (mData.efris_category != null) {
                    contentValue.put(KEY_EFRIS_TYPE, mData.efris_category)
                } else {
                    contentValue.put(KEY_EFRIS_TYPE, "1")
                }


                contentValue.put(
                    KEY_PAYMENT_ID,
                    if (mData.customerType != null) mData.customerType else "i"
                )


                if (mData.amount_outstanding != null) {
                    contentValue.put(KEY_OUTSTANDING, mData.amount_outstanding)
                } else {
                    contentValue.put(KEY_OUTSTANDING, "k")
                }
                contentValue.put(
                    KEY_TRADING,
                    if (mData.trading_name != null) mData.trading_name else "l"
                )
                contentValue.put(
                    KEY_TRADING_ID,
                    if (mData.trading_name != null) mData.trading_center_id else "h"
                )
                contentValue.put(
                    KEY_COMMENT,
                    if (mData.comments != null) mData.comments else ""
                )
                contentValue.put(
                    KEY_OWNER_BUSINESS_NAME,
                    if (mData.outlet_business_name != null) mData.outlet_business_name else ""
                )
                contentValue.put(
                    KEY_OWNER_CONTACT,
                    if (mData.outlet_manager_con_no != null) mData.outlet_manager_con_no else ""
                )
                contentValue.put(
                    KEY_OUTLET_TAG,
                    if (mData.outlet_tag_no != null) mData.outlet_tag_no else ""
                )
                contentValue.put(
                    KEY_STOCK_HOLDING,
                    if (mData.estimated_stock_holding_ugx != null) mData.estimated_stock_holding_ugx else ""
                )
                contentValue.put(
                    KEY_STOCK_REVENUE,
                    if (mData.estimated_monthly_revenue != null) mData.estimated_monthly_revenue else ""
                )
                contentValue.put(
                    KEY_EDS_CUSTOMER_TYPE,
                    if (mData.customer_business_type != null) mData.customer_business_type else ""
                )
                contentValue.put(
                    KEY_EDS_CODE,
                    if (mData.EDS_customer_from != null) mData.EDS_customer_from else ""
                )
                contentValue.put(
                    KEY_STATUS,
                    if (mData.cus_status != null) mData.cus_status else ""
                )

                contentValue.put(
                    KEY_BEFORE_60K,
                    if (mData.discount_below_60k != null) mData.discount_below_60k else ""
                )


                contentValue.put(
                    KEY_ABOVE_60K,
                    if (mData.discount_above_60k != null) mData.discount_above_60k else ""
                )



                contentValue.put(DATA_MARK_POST, "Y")

                db.insert(TABLE_CUSTOMER, null, contentValue)

            }
        }

    }

    fun insertPendingCustomerNoDuplicate(mCustData: List<CustomerData.Data>) {
        val db = this.writableDatabase

        for (mData in mCustData) {
            if (!checkPendingCustomerExistPending(mData.customerId.toString())) {
                val contentValue = ContentValues()
                contentValue.put(KEY_CUSTOMER_ID, mData.customerId.toString())
                contentValue.put(KEY_CUSTOMER_CODE, mData.customerCode)
                contentValue.put(KEY_CUSTOMER_NAME, mData.customerName)
                contentValue.put(KEY_OWNER_NAME, mData.customerName)
                contentValue.put(KEY_CUSTOMER_TYPE, mData.customerType)
                contentValue.put(KEY_CUSTOMER_EMAIL, if (mData.email != null) mData.email else "")
                contentValue.put(KEY_CUSTOMER_PHONE, mData.phone)
                contentValue.put(KEY_CUSTOMER_TRN, if (mData.tin_no != null) mData.tin_no else "")
                contentValue.put(KEY_ADDRESS, mData.address)
                contentValue.put(KEY_ROUTE_ID, mData.route_id)
                contentValue.put(KEY_CATEGORY_ID, mData.customer_category_id)
                contentValue.put(KEY_CATEGORY_NAME, mData.customer_category_name)
                contentValue.put(KEY_REGION_ID, mData.region_id)
                contentValue.put(KEY_REGION_NAME, mData.region_name)
                contentValue.put(KEY_SUB_REGION_ID, mData.sub_region_id)
                contentValue.put(KEY_SUB_REGION_NAME, mData.sub_region_name)
                contentValue.put(KEY_CITY_ID, mData.city_id)
                contentValue.put(KEY_CITY_NAME, mData.city_name)
                contentValue.put(KEY_COUNTRY_ID, mData.country_id)
                contentValue.put(KEY_COUNTRY, mData.country_name)
                contentValue.put(
                    KEY_CREDIT_DAYS,
                    if (mData.credit_days != null) mData.credit_days else ""
                )
                contentValue.put(
                    KEY_CREDIT_LIMIT,
                    if (mData.credit_limit != null) mData.credit_limit else ""
                )

                if (mData.latitude != null) {
                    contentValue.put(KEY_LATITUDE, mData.latitude)
                } else {
                    contentValue.put(KEY_LATITUDE, "")
                }

                if (mData.longitude != null) {
                    contentValue.put(KEY_LONGITUDE, mData.longitude)
                } else {
                    contentValue.put(KEY_LONGITUDE, "")
                }

                if (mData.language_name != null) {
                    contentValue.put(KEY_LANGUAGE, mData.language_name)
                } else {
                    contentValue.put(KEY_LANGUAGE, "")
                }

                if (mData.language_id != null) {
                    contentValue.put(KEY_LANGUAGE_ID, mData.language_id)
                } else {
                    contentValue.put(KEY_LANGUAGE_ID, "")
                }

                contentValue.put(KEY_PAYMENT_ID, mData.customerType)

                if (mData.thresold_frequency != null) {
                    contentValue.put(KEY_RADIUS, mData.thresold_frequency)
                } else {
                    contentValue.put(KEY_RADIUS, "0")
                }
                if (mData.amount_outstanding != null) {
                    contentValue.put(KEY_OUTSTANDING, mData.amount_outstanding)
                } else {
                    contentValue.put(KEY_OUTSTANDING, "0")
                }
                if (mData.efris_category != null) {
                    contentValue.put(KEY_EFRIS_TYPE, mData.efris_category)
                } else {
                    contentValue.put(KEY_EFRIS_TYPE, "")
                }
                contentValue.put(KEY_TRADING, mData.trading_name)
                contentValue.put(KEY_TRADING_ID, mData.trading_center_id)
                contentValue.put(KEY_OWNER_BUSINESS_NAME, mData.outlet_business_name)
                contentValue.put(KEY_OWNER_NAME, "")
                contentValue.put(KEY_OWNER_CONTACT, mData.outlet_manager_con_no)
                contentValue.put(KEY_OUTLET_TAG, mData.outlet_tag_no)
                contentValue.put(KEY_STOCK_HOLDING, mData.estimated_stock_holding_ugx)
                contentValue.put(KEY_STOCK_REVENUE, mData.estimated_monthly_revenue)
                contentValue.put(
                    KEY_EDS_CUSTOMER_TYPE,
                    if (mData.customer_business_type != null) mData.customer_business_type else ""
                )
                contentValue.put(
                    KEY_EDS_CODE,
                    if (mData.EDS_customer_from != null) mData.EDS_customer_from else ""
                )
                contentValue.put(
                    KEY_STATUS,
                    if (mData.cus_status != null) mData.cus_status else ""
                )
                contentValue.put(
                    KEY_CATEGORY_SUB_ID,
                    if (mData.customer_sub_category != null) mData.customer_sub_category else ""
                )
                contentValue.put(DATA_MARK_POST, "Y")

                db.insert(TABLE_PENDING_CUSTOMER, null, contentValue)
            }
        }
    }

    private fun checkPendingCustomerExistPending(customerId: String): Boolean {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_PENDING_CUSTOMER WHERE $KEY_CUSTOMER_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(customerId))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }


    fun insertPendingCustomer(mCustData: List<CustomerData.Data>) {
        val db = this.writableDatabase

        for (mData in mCustData) {
//            if (!checkPendingCustomerExist(mData.customerId.toString())) {
            val contentValue = ContentValues()
            contentValue.put(KEY_CUSTOMER_ID, mData.customerId.toString())
            contentValue.put(KEY_CUSTOMER_CODE, mData.customerCode)
            contentValue.put(KEY_CUSTOMER_NAME, mData.customerName)
            contentValue.put(KEY_OWNER_NAME, mData.customerName)
            contentValue.put(KEY_CUSTOMER_TYPE, mData.customerType)
            contentValue.put(KEY_CUSTOMER_EMAIL, if (mData.email != null) mData.email else "")
            contentValue.put(KEY_CUSTOMER_PHONE, mData.phone)
            contentValue.put(KEY_CUSTOMER_TRN, if (mData.tin_no != null) mData.tin_no else "")
            contentValue.put(KEY_ADDRESS, mData.address)
            contentValue.put(KEY_ROUTE_ID, mData.route_id)
            contentValue.put(KEY_CATEGORY_ID, mData.customer_category_id)
            contentValue.put(KEY_CATEGORY_NAME, mData.customer_category_name)
            contentValue.put(KEY_REGION_ID, mData.region_id)
            contentValue.put(KEY_REGION_NAME, mData.region_name)
            contentValue.put(KEY_SUB_REGION_ID, mData.sub_region_id)
            contentValue.put(KEY_SUB_REGION_NAME, mData.sub_region_name)
            contentValue.put(KEY_CITY_ID, mData.city_id)
            contentValue.put(KEY_CITY_NAME, mData.city_name)
            contentValue.put(KEY_COUNTRY_ID, mData.country_id)
            contentValue.put(KEY_COUNTRY, mData.country_name)
            contentValue.put(
                KEY_CREDIT_DAYS,
                if (mData.credit_days != null) mData.credit_days else ""
            )
            contentValue.put(
                KEY_CREDIT_LIMIT,
                if (mData.credit_limit != null) mData.credit_limit else ""
            )

            if (mData.latitude != null) {
                contentValue.put(KEY_LATITUDE, mData.latitude)
            } else {
                contentValue.put(KEY_LATITUDE, "")
            }

            if (mData.longitude != null) {
                contentValue.put(KEY_LONGITUDE, mData.longitude)
            } else {
                contentValue.put(KEY_LONGITUDE, "")
            }

            contentValue.put(KEY_LANGUAGE, "")
            contentValue.put(KEY_PAYMENT_ID, mData.customerType)

            if (mData.thresold_frequency != null) {
                contentValue.put(KEY_RADIUS, mData.thresold_frequency)
            } else {
                contentValue.put(KEY_RADIUS, "0")
            }
            if (mData.amount_outstanding != null) {
                contentValue.put(KEY_OUTSTANDING, mData.amount_outstanding)
            } else {
                contentValue.put(KEY_OUTSTANDING, "0")
            }
            contentValue.put(KEY_TRADING, mData.trading_name)
            contentValue.put(KEY_TRADING_ID, mData.trading_center_id)
            contentValue.put(KEY_OWNER_BUSINESS_NAME, mData.outlet_business_name)
            contentValue.put(KEY_OWNER_NAME, "")
            contentValue.put(KEY_OWNER_CONTACT, mData.outlet_manager_con_no)
            contentValue.put(KEY_OUTLET_TAG, mData.outlet_tag_no)
            contentValue.put(KEY_STOCK_HOLDING, mData.estimated_stock_holding_ugx)
            contentValue.put(KEY_STOCK_REVENUE, mData.estimated_monthly_revenue)
            contentValue.put(
                KEY_EDS_CUSTOMER_TYPE,
                if (mData.customer_business_type != null) mData.customer_business_type else ""
            )

            contentValue.put(
                KEY_EDS_CODE,
                if (mData.EDS_customer_from != null) mData.EDS_customer_from else ""
            )
            contentValue.put(
                KEY_STATUS,
                if (mData.cus_status != null) mData.cus_status else ""
            )
            contentValue.put(DATA_MARK_POST, "Y")

            db.insert(TABLE_PENDING_CUSTOMER, null, contentValue)
//            }
        }
    }

    fun insertDelivery(mDeliveryData: List<DeliveryData.Data>) {
        val db = this.writableDatabase

        for (mData in mDeliveryData) {
            if (!checkDeliveryExist(mData.route_delivery_number)) {

                val contentValue = ContentValues()
                contentValue.put(DELIVERY_ID, mData.id.toString())
                contentValue.put(DELIVERY_NO, mData.route_delivery_number)
                contentValue.put(KEY_CUSTOMER_ID, mData.customer_id)
                contentValue.put(KEY_DELIVERY_DATE, mData.order_date)
                contentValue.put(KEY_GROSS, mData.total_gross)
                contentValue.put(KEY_NET, mData.net_total_amount)
                contentValue.put(KEY_VAT, mData.total_vat)
                contentValue.put(KEY_TOTAL, mData.total_order_value)
                contentValue.put(KEY_LOAD_STATUS, mData.load_status)
                contentValue.put(KEY_FDN_No, mData.fdnNo)
                contentValue.put(KEY_FDN_QR, mData.fdnQR)
                contentValue.put(KEY_INVOICE_NO, mData.invoice_no)
                contentValue.put(KEY_DATE, mData.invoice_date)
                contentValue.put(KEY_CUSTOMER_CODE, mData.customer_code)
                contentValue.put(KEY_CUSTOMER_NAME, mData.customer_name)
                contentValue.put(KEY_CUSTOMER_PHONE, mData.customer_phone)
                contentValue.put(KEY_ADDRESS, mData.customer_address)
                contentValue.put(KEY_CITY_NAME, mData.customer_city)
                contentValue.put(KEY_COUNTRY, mData.customer_country)
                contentValue.put(KEY_ROUTE_COdE, mData.route_code)
                contentValue.put(KEY_ROUTE_NAME, mData.route_name)
                contentValue.put(KEY_ROUTE_ID, mData.route_id)
                contentValue.put(KEY_REGION_ID, mData.region_id)
                contentValue.put(KEY_SUB_REGION_ID, mData.subregion_id)
                contentValue.put(DELIVERY_STATUS, mData.status)


                db.insert(TABLE_DELIVERY_HEADER, null, contentValue)

                if (mData.material!!.isNotEmpty()) {

                    for (mMaterial in mData.material!!) {
                        val contentValueMM = ContentValues()
                        contentValueMM.put(DELIVERY_NO, mData.route_delivery_number)
                        contentValueMM.put(KEY_ITEM_ID, mMaterial.material_id.toString())
                        contentValueMM.put(KEY_UOM_ID, mMaterial.uom_id)
                        contentValueMM.put(KEY_QTY, mMaterial.quantity)
                        contentValueMM.put(KEY_UOM_PRICE, mMaterial.unite_price)
                        contentValueMM.put(KEY_GROSS, mMaterial.gross_total)
                        contentValueMM.put(KEY_NET, mMaterial.net_amount)
                        contentValueMM.put(KEY_VAT, mMaterial.vat)
                        contentValueMM.put(KEY_TOTAL, mMaterial.total)

                        db.insert(TABLE_DELIVERY_ITEM, null, contentValueMM)
                    }
                }
            }
        }


    }

    fun insertNewPrice(
        mDeliveryData: List<NewPriceModel.Results.Material>,
        firstResult: NewPriceModel.Results
    ) {
        val db = this.writableDatabase


        val contentValueHeader = ContentValues()
        contentValueHeader.put(KEY_COMPANY_ID, firstResult.company_id)
        contentValueHeader.put(KEY_PRICING_PLAN_NAME, firstResult.plan_name)
        contentValueHeader.put(KEY_PRICING_VALID_FROM, firstResult.valid_from)
        contentValueHeader.put(KEY_PRICING_VALID_TO, firstResult.valid_to)
        contentValueHeader.put(
            KEY_PRICING_CUSTOMER_SEGMENT,
            firstResult.customer_segment.toString()
        )
        db.insert(TABLE_NEW_PRICE_HEADER, null, contentValueHeader)


        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_ITEM_ID, mData.material_id.toString())
            contentValue.put(KEY_ITEM_NAME, mData.material_name)
            contentValue.put(KEY_UOM_ID, mData.uom_id)
            contentValue.put(KEY_UOM_NAME, mData.uom_name)
            contentValue.put(KEY_CURRENT_PRICE, mData.current_price)
            contentValue.put(KEY_NEW_PRICE, mData.new_price)
            contentValue.put(KEY_GROUP_ID, mData.group_id)
            contentValue.put(KEY_MATERIAL_CATEGORY_ID, mData.material_category_id)
            contentValue.put(KEY_BRAND_ID, mData.brand)
            contentValue.put(KEY_ITEM_CODE, mData.material_code)
            db.insert(TABLE_NEW_PRICE, null, contentValue)

        }


    }

    fun insertPymentTerm(mDeliveryData: List<PaymentTermData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_PAYMENT_ID, mData.id.toString())
            contentValue.put(KEY_PAYMENT_NAME, mData.payment_term)
            contentValue.put(KEY_PAYMENT_CODE, mData.payment_code)
            db.insert(TABLE_PAYMENTTERM, null, contentValue)

        }
    }

    @SuppressLint("Range")
    fun getPaymentTermDataList(): ArrayList<PaymentTermData.Data> {
        var mList: ArrayList<PaymentTermData.Data> = ArrayList()
        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_PAYMENTTERM), null
        )


        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = PaymentTermData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_PAYMENT_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_PAYMENT_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_PAYMENT_CODE
                            )
                        )
                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    fun insertTredingData(mDeliveryData: List<TredingData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_TRADING_ID, mData.id.toString())
            contentValue.put(KEY_TRADING, mData.trading_name)
            contentValue.put(KEY_TRADING_CODE, mData.trading_center_code)
            db.insert(TABLE_TRADING, null, contentValue)

        }

    }

    fun insertEDSTredingData(mDeliveryData: List<EDSTredingData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_TRADING_ID, mData.id.toString())
            contentValue.put(KEY_TRADING, mData.trading_name)
            contentValue.put(KEY_TRADING_CODE, mData.trading_center_code)
            contentValue.put(KEY_ROUTE_ID, mData.route_id.toString())
            db.insert(TABLE_EDS_TRADING, null, contentValue)

        }

    }

    fun insertEDSWarehouseData(mDeliveryData: List<WarehouseData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_WAREHOUSE_ID, mData.id.toString())
            contentValue.put(KEY_WAREHOUSE_CODE, mData.warehouse_code)
            contentValue.put(KEY_WAREHOUSE_NAME, mData.warehouse_name)
            db.insert(TABLE_EDS_WAREHOUSE, null, contentValue)

        }
    }

    fun insertEDSRouteData(mDeliveryData: List<EDSRouteData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_ROUTE_ID, mData.id.toString())
            contentValue.put(KEY_ROUTE_COdE, mData.route_code)
            contentValue.put(KEY_ROUTE_NAME, mData.route_name)
            contentValue.put(KEY_WAREHOUSE_ID, mData.warehouse_id.toString())
            db.insert(TABLE_EDS_ROUTE, null, contentValue)

        }
    }

    @SuppressLint("Range")
    fun getTradingList(): ArrayList<TredingData.Data> {
        var mList: ArrayList<TredingData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_TRADING), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = TredingData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_CODE
                            )
                        )

                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    @SuppressLint("Range")
    fun getEDSWarehouseList(): ArrayList<WarehouseData.Data> {
        var mList: ArrayList<WarehouseData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EDS_WAREHOUSE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = WarehouseData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_NAME
                            )
                        )

                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    @SuppressLint("Range")
    fun getEDSRouteList(mCategoryId: String): ArrayList<EDSRouteData.Data> {
        var mList: ArrayList<EDSRouteData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EDS_ROUTE + " WHERE " +
                    KEY_WAREHOUSE_ID + "=?"), arrayOf<String>(mCategoryId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = EDSRouteData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_COdE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        ).toInt()

                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    @SuppressLint("Range")
    fun getEDSTradingList(mCategoryId: String): ArrayList<EDSTredingData.Data> {
        var mList: ArrayList<EDSTredingData.Data> = ArrayList()

        val db = this.readableDatabase


        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EDS_TRADING + " WHERE " +
                    KEY_ROUTE_ID + "=?"), arrayOf<String>(mCategoryId)
        )


        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = EDSTredingData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ).toInt(),

                        )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    fun insertLanguageData(mDeliveryData: List<LanguageData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_LANGUAGE_ID, mData.id.toString())
            contentValue.put(KEY_LANGUAGE, mData.language_name)
            db.insert(TABLE_LANGUAGE, null, contentValue)

        }
    }

    @SuppressLint("Range")
    fun getLanguageList(): ArrayList<LanguageData.Data> {
        var mList: ArrayList<LanguageData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_LANGUAGE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mCustomer = LanguageData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE
                            )
                        )
                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    fun insertCategoryData(mDeliveryData: List<CategoryData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_CATEGORY_ID, mData.id.toString())
            contentValue.put(KEY_CUSTOMER_TYPE, mData.customer_category_name)
            db.insert(TABLE_CUATOMER_CATEGORY, null, contentValue)

        }
    }

    fun insertSubCategoryData(mDeliveryData: List<SubCategoryData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_CATEGORY_ID, mData.category_id.toString())
            contentValue.put(KEY_CATEGORY_SUB_ID, mData.sub_category_id.toString())
            contentValue.put(KEY_CATEGORY_SUB_NAME, mData.customer_sub_category_name.toString())
            contentValue.put(KEY_CATEGORY_SUB_CODE, mData.customer_sub_category_code.toString())
            contentValue.put(KEY_CATEGORY_NAME, mData.customer_category_name.toString())
            contentValue.put(KEY_STATUS, mData.status.toString())

            db.insert(TABLE_CUATOMER_SUB_CATEGORY, null, contentValue)

        }
    }

    fun insertEDSInfo(mDeliveryData: List<EdsInfoData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {

            val contentValue = ContentValues()
            contentValue.put(KEY_CUSTOMER_ID, mData.Customer_id.toString())
            contentValue.put(KEY_CUSTOMER_CODE, mData.customer_code.toString())
            contentValue.put(KEY_CUSTOMER_NAME, mData.customer_name.toString())
            contentValue.put(KEY_EDS_CODE, mData.EDS_code.toString())
            contentValue.put(KEY_MOBILE_NUMBER, mData.contact_no.toString())

            db.insert(TABLE_EDS_INFO, null, contentValue)

        }
    }

    fun insertBankData(mDeliveryData: List<BankData.Data>) {
        val db = this.writableDatabase
        for (mData in mDeliveryData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_BANK_CODE, mData.bank_code.toString())
            contentValue.put(KEY_BANK_ID, mData.id.toString())
            contentValue.put(KEY_BANK_NAME, mData.bank_name)
            contentValue.put(KEY_ACCOUNT_NUMBER, mData.bank_account_number)
            contentValue.put(KEY_BRANCH, mData.branch)
            contentValue.put(KEY_ADDRESS, mData.address)
            db.insert(TABLE_BANK, null, contentValue)
        }
    }

    @SuppressLint("Range")
    fun getCategoryDataList(): ArrayList<CategoryData.Data> {
        var mList: ArrayList<CategoryData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUATOMER_CATEGORY), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = CategoryData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        )
                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getSubCategoryDataList(mCategoryId: String): ArrayList<SubCategoryData.Data> {
        var mList: ArrayList<SubCategoryData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUATOMER_SUB_CATEGORY + " WHERE " +
                    KEY_CATEGORY_ID + "=?"), arrayOf<String>(mCategoryId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = SubCategoryData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ).toInt(),
                        "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        )

                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    //riddhi check
    @SuppressLint("Range")
    fun getEdsCode(mCategoryId: String): ArrayList<SubCategoryData.Data> {
        var mList: ArrayList<SubCategoryData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EDS_INFO + " WHERE " +
                    KEY_EDS_CODE + "=?"), arrayOf<String>(mCategoryId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = SubCategoryData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ).toInt(),
                        "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        )

                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun checkEDSCode(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_EDS_INFO, null,
            "$KEY_EDS_CODE = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    @SuppressLint("Range")
    fun getMobileNumber(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_CODE + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))


                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    fun checkEDSMobileCheck(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_EDS_INFO, null,
            "$KEY_MOBILE_NUMBER = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkEDSMobileCheckUpdate(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_CUSTOMER, null,
            "$KEY_CUSTOMER_PHONE", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    @SuppressLint("Range")
    fun getAllSubCategoryDataList(): ArrayList<SubCategoryData.Data> {
        var mList: ArrayList<SubCategoryData.Data> = ArrayList()


        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUATOMER_SUB_CATEGORY), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = SubCategoryData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ).toInt(),
                        "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        )

                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    fun insertPlanCustomer(mCustData: List<CustomerData.Data>) {
        val db = this.writableDatabase

        for (mData in mCustData) {
            if (!checkPlanCustomerExist(mData.customerId.toString())) {
                val contentValue = ContentValues()
                contentValue.put(KEY_CUSTOMER_ID, mData.customerId.toString())
                contentValue.put(KEY_CUSTOMER_CODE, mData.customerCode)
                contentValue.put(KEY_CUSTOMER_NAME, mData.customerName)
                contentValue.put(KEY_OWNER_NAME, mData.customerName)
                contentValue.put(KEY_CUSTOMER_TYPE, mData.customerType)
                contentValue.put(KEY_CUSTOMER_EMAIL, mData.email)
                contentValue.put(KEY_CUSTOMER_PHONE, mData.phone)
                contentValue.put(KEY_CUSTOMER_TRN, mData.tin_no)
                contentValue.put(KEY_ADDRESS, mData.address)
                contentValue.put(KEY_ROUTE_ID, mData.route_id)
                contentValue.put(KEY_CATEGORY_ID, mData.customer_category_id)
                contentValue.put(KEY_CATEGORY_NAME, mData.customer_category_name)
                contentValue.put(KEY_REGION_ID, mData.region_id)
                contentValue.put(KEY_REGION_NAME, mData.region_name)
                contentValue.put(KEY_SUB_REGION_ID, mData.sub_region_id)
                contentValue.put(KEY_SUB_REGION_NAME, mData.sub_region_name)
                if (mData.city_id != null) {
                    contentValue.put(KEY_CITY_ID, mData.city_id)
                } else {
                    contentValue.put(KEY_CITY_ID, "")
                }

                if (mData.city_name != null) {
                    contentValue.put(KEY_CITY_NAME, mData.city_name)
                } else {
                    contentValue.put(KEY_CITY_NAME, "")
                }
                contentValue.put(KEY_COUNTRY_ID, mData.country_id)
                contentValue.put(KEY_COUNTRY, mData.country_name)
                contentValue.put(KEY_CREDIT_DAYS, mData.credit_days)
                contentValue.put(KEY_CREDIT_LIMIT, mData.credit_limit)
                if (mData.latitude != null) {
                    contentValue.put(KEY_LATITUDE, mData.latitude)
                } else {
                    contentValue.put(KEY_LATITUDE, "")
                }

                if (mData.longitude != null) {
                    contentValue.put(KEY_LONGITUDE, mData.longitude)
                } else {
                    contentValue.put(KEY_LONGITUDE, "")
                }
                contentValue.put(KEY_LANGUAGE, "")
                contentValue.put(KEY_PAYMENT_ID, mData.customerType)

                if (mData.thresold_frequency != null) {
                    contentValue.put(KEY_RADIUS, mData.thresold_frequency)
                } else {
                    contentValue.put(KEY_RADIUS, "0")
                }
                if (mData.efris_category != null) {
                    contentValue.put(KEY_EFRIS_TYPE, mData.efris_category)
                } else {
                    contentValue.put(KEY_EFRIS_TYPE, "0")
                }
                if (mData.amount_outstanding != null) {
                    contentValue.put(KEY_OUTSTANDING, mData.amount_outstanding)
                } else {
                    contentValue.put(KEY_OUTSTANDING, "0")
                }

                if (mData.language_name != null) {
                    contentValue.put(KEY_LANGUAGE, mData.language_name)
                } else {
                    contentValue.put(KEY_LANGUAGE, "")
                }

                if (mData.language_id != null) {
                    contentValue.put(KEY_LANGUAGE_ID, mData.language_id)
                } else {
                    contentValue.put(KEY_LANGUAGE_ID, "")
                }

                contentValue.put(KEY_TRADING, mData.trading_name)
                contentValue.put(KEY_TRADING_ID, mData.trading_center_id)

                contentValue.put(KEY_OWNER_BUSINESS_NAME, mData.outlet_business_name)
                contentValue.put(KEY_OWNER_NAME, mData.outlet_business_name)
                contentValue.put(KEY_OWNER_CONTACT, mData.outlet_manager_con_no)
                contentValue.put(KEY_OUTLET_TAG, mData.outlet_tag_no)
                contentValue.put(KEY_STOCK_HOLDING, mData.estimated_stock_holding_ugx)
                contentValue.put(KEY_STOCK_REVENUE, mData.estimated_monthly_revenue)
                contentValue.put(KEY_CATEGORY_SUB_ID, "")
                contentValue.put(KEY_COMMENT, mData.comments)
                contentValue.put(
                    KEY_EDS_CUSTOMER_TYPE,
                    if (mData.customer_business_type != null) mData.customer_business_type else ""
                )
                contentValue.put(
                    KEY_BEFORE_60K,
                    if (mData.discount_below_60k != null) mData.discount_below_60k else ""
                )

                contentValue.put(
                    KEY_ABOVE_60K,
                    if (mData.discount_above_60k != null) mData.discount_above_60k else ""
                )

                contentValue.put(DATA_MARK_POST, "Y")

                db.insert(TABLE_PLAN_CUSTOMER, null, contentValue)
            }
        }
    }

    fun insertLoad(mLoadData: List<LoadData.Data>) {
        val db = this.writableDatabase

        for (mData in mLoadData) {
            if (!checkLoadExist(mData.id.toString())) {
                val contentValue = ContentValues()
                contentValue.put(KEY_LOAD_ID, mData.id.toString())
                contentValue.put(KEY_LOAD_NO, mData.load_number)
                contentValue.put(KEY_DATE, mData.load_date)
                contentValue.put(ORDER_AMOUNT, mData.total)
                contentValue.put(KEY_IS_POSTED, "1")
                if (mData.status == "Pending" || mData.status == "pending") {
                    contentValue.put(DATA_MARK_POST, "M")
                } else {
                    contentValue.put(DATA_MARK_POST, "Y")
                }
                contentValue.put(KEY_STATUS, mData.status)
                db.insert(TABLE_LOAD_REQUEST_HEADER, null, contentValue)

                for (mItem in mData.item) {

                    val contentValue = ContentValues()
                    contentValue.put(KEY_LOAD_ID, mData.id.toString())
                    contentValue.put(KEY_LOAD_NO, mData.load_number)
                    contentValue.put(KEY_ITEM_ID, mItem.material_id)
                    contentValue.put(KEY_UOM_ID, mItem.uom_id)
                    contentValue.put(KEY_QTY, mItem.quantity)
                    contentValue.put(KEY_BASE_QTY, "0")
                    contentValue.put(KEY_APPROVE_QTY, mItem.quantity)
                    contentValue.put(KEY_UOM_PRICE, mItem.price)
                    contentValue.put(KEY_TOTAL, mItem.total)
                    db.insert(TABLE_LOAD_REQUEST_ITEM, null, contentValue)
                }
            } else {

                val contentValue = ContentValues()
                contentValue.put(KEY_LOAD_ID, mData.id.toString())
                contentValue.put(KEY_LOAD_NO, mData.load_number)
                var status = getLoadStatus(mData.id.toString())

                if (status == "Confirm") {
                    if (mData.status == "Approved") {
                        contentValue.put(KEY_STATUS, "Confirm")
                    } else {
                        contentValue.put(KEY_STATUS, mData.status)
                    }
                } else {
                    contentValue.put(KEY_STATUS, mData.status)
                }

                contentValue.put(ORDER_AMOUNT, mData.total)
                db.update(
                    TABLE_LOAD_REQUEST_HEADER, contentValue,
                    "$KEY_LOAD_ID = ?", arrayOf<String>(mData.id.toString())
                )

                for (mItem in mData.item) {
                    if (!checkLoadRequestItemExist(
                            mData.id.toString(),
                            mItem.material_id.toString(),
                            mItem.uom_id.toString()
                        )
                    ) {
                        val contentValue = ContentValues()
                        contentValue.put(KEY_LOAD_ID, mData.id)
                        contentValue.put(KEY_LOAD_NO, mData.load_number)
                        contentValue.put(KEY_ITEM_ID, mItem.material_id)
                        contentValue.put(KEY_UOM_ID, mItem.uom_id)
                        contentValue.put(KEY_QTY, mItem.quantity)
                        contentValue.put(KEY_BASE_QTY, "0")
                        contentValue.put(KEY_APPROVE_QTY, mItem.quantity)
                        contentValue.put(KEY_UOM_PRICE, mItem.price)
                        contentValue.put(KEY_TOTAL, mItem.total)
                        db.insert(TABLE_LOAD_REQUEST_ITEM, null, contentValue)
                    } else {

                        val contentValue = ContentValues()
                        contentValue.put(KEY_LOAD_NO, mData.load_number)
                        contentValue.put(KEY_APPROVE_QTY, mItem.quantity)

                        db.update(
                            TABLE_LOAD_REQUEST_ITEM,
                            contentValue,
                            "$KEY_LOAD_ID =? AND $KEY_ITEM_ID =? AND $KEY_UOM_ID =? ",
                            arrayOf<String>(
                                mData.id.toString(),
                                mItem.material_id.toString(),
                                mItem.uom_id
                            )
                        )
                    }
                }
            }
        }
    }

    fun insertReturnWithFdn(mItemList: List<ReturnWithFdn.Data>, fdnNumber: String) {

        val db = this.writableDatabase



        for (mUOM in mItemList) {

            //for (mUOM in mItemData.itemSelectUOM) {
            val contentValueUOM = ContentValues()
            contentValueUOM.put(KEY_INVOICE_NO, fdnNumber)
            contentValueUOM.put(KEY_ITEM_ID, mUOM.material_id)
            contentValueUOM.put(KEY_UOM_ID, mUOM.uom_id.toString())
            contentValueUOM.put(KEY_QTY, mUOM.quantity.toString())
            contentValueUOM.put(KEY_UOM_PRICE, mUOM.unite_price)
            contentValueUOM.put(KEY_GROSS, mUOM.gross_total)
            contentValueUOM.put(KEY_NET, mUOM.net_amount)
            contentValueUOM.put(KEY_VAT, mUOM.vat)
            contentValueUOM.put(KEY_TOTAL, mUOM.total)
            db.insert(TABLE_RETURN_WITH_FDN_ITEM, null, contentValueUOM)

            // }
        }

    }

    //Stock
    fun saveStockFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_STOCK_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateStockNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_STOCK_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Stock counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_STOCK_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //Invoice

    fun saveInvoiceFromServer(invoiceFrom: String) {

        val db = writableDatabase

        val prefix = invoiceFrom.takeWhile { !it.isDigit() }
        val number = invoiceFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_INVOICE_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateInvoiceNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {

            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_INVOICE_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Invoice counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_INVOICE_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //Order
    fun saveOrderFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_ORDER_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateOrderNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_ORDER_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Order counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_ORDER_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //Return
    fun saveReturnFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_RETURN_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateReturnNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_RETURN_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Return counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_RETURN_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //Exchange
    fun saveExchangeFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_EXCHANGE_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateExchangeNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_EXCHANGE_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Exchange counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_EXCHANGE_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //collection
    fun saveCollectionFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_COLLECTION_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateCollectionNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_COLLECTION_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Collection counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_COLLECTION_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //unload
    fun saveUnloadFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_UNLOAD_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateUnloadNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_UNLOAD_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Unload counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_UNLOAD_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //expense
    fun saveExpenseFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_EXPENSE_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateExpenseNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_EXPENSE_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Expense counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_EXPENSE_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //customer
    fun saveCustomerFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_CUSTOMER_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateCustomerNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_CUSTOMER_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Customer counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_CUSTOMER_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }

    //complain
    fun saveComplainFromServer(OrderFrom: String) {

        val db = writableDatabase

        val prefix = OrderFrom.takeWhile { !it.isDigit() }
        val number = OrderFrom.drop(prefix.length).toLong()

        val values = ContentValues()
        values.put("prefix", prefix)
        values.put("last_number", number)

        db.insertWithOnConflict(
            TABLE_COMPLAIN_COUNTER,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
    }

    fun generateComplainNumber(): String {

        val db = writableDatabase
        db.beginTransaction()

        try {
            val cursor = db.rawQuery(
                "SELECT prefix, last_number FROM " + TABLE_COMPLAIN_COUNTER + " LIMIT 1",
                null
            )

            if (!cursor.moveToFirst()) {
                throw Exception("Complain counter not initialized")
            }

            val prefix = cursor.getString(0)
            val last = cursor.getLong(1)
            cursor.close()

            val next = last + 1

            val updateValues = ContentValues()
            updateValues.put("last_number", next)

            db.update(TABLE_COMPLAIN_COUNTER, updateValues, null, null)

            db.setTransactionSuccessful()

            return prefix + next.toString()

        } finally {
            db.endTransaction()
        }
    }


    fun insertInvoiceDraft(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_INVOICE_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)

        contentValue.put(KEY_FDN_No, mOrder.fdnNumber)
        contentValue.put(KEY_FDN_VERIFY_CODE, mOrder.fdnCode)
        contentValue.put(KEY_FDN_QR, mOrder.fdnQR)
        contentValue.put(KEY_IS_EXCHANGE, mOrder.isExchange)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        contentValue.put(KEY_INVOICE_DRAFT, mOrder.invoiceType)
        db.insert(TABLE_INVOICE_DRAFT_HEADER, null, contentValue)

        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValueUOM.put(KEY_INVOICE_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
                contentValueUOM.put(KEY_DISCOUNT, mUOM.discountAmt)
                contentValueUOM.put(KEY_DISCOUNT_ID, mUOM.discount_Id)
                contentValueUOM.put(KEY_NET, mUOM.netAmt)
                contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
                contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                db.insert(TABLE_INVOICE_DRAFT_ITEM, null, contentValueUOM)

                //Update VanSTock
                /*   var mLowerQty = 0
                   if (mUOM.uomId == getItemLowerUOM(mUOM.itemId.toString())) {
                       mLowerQty += mUOM.uomQty.toInt()
                   } else {
                       mLowerQty = mUOM.uomQty.toInt() * mUOM.uomUPC.toInt()
                   }
                   var remainQty = getItemVanQty(mUOM.itemId, "Remaining")

                   var mFInal = remainQty.toInt() - mLowerQty
                   val contentValueVan = ContentValues()
                   contentValueVan.put(KEY_REMAIN_QTY, mFInal)
                   db.update(
                       TABLE_VAN_STOCK, contentValueVan,
                       "$KEY_ITEM_ID = ?", arrayOf<String>(mUOM.itemId)
                   )*/
            }
        }

    }

    fun insertInvoice(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_INVOICE_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)

        contentValue.put(KEY_FDN_No, mOrder.fdnNumber)
        contentValue.put(KEY_FDN_VERIFY_CODE, mOrder.fdnCode)
        contentValue.put(KEY_FDN_QR, mOrder.fdnQR)
        contentValue.put(KEY_IS_EXCHANGE, mOrder.isExchange)
        contentValue.put(KEY_PAYMENT_MODE, mOrder.paymentMode)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_DISCOUNT_TYPE, mOrder.discount_type)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        contentValue.put(KEY_INVOICE_DRAFT, mOrder.invoiceType)
        db.insert(TABLE_INVOICE_HEADER, null, contentValue)

        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValueUOM.put(KEY_INVOICE_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
                contentValueUOM.put(KEY_DISCOUNT, mUOM.discountAmt)
                contentValueUOM.put(KEY_DISCOUNT_ID, mUOM.discount_Id)
                contentValueUOM.put(KEY_NET, mUOM.netAmt)
                contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
                contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                db.insert(TABLE_INVOICE_ITEM, null, contentValueUOM)

                //Update VanSTock
                var mLowerQty = 0
                if (mUOM.uomId == getItemLowerUOM(mUOM.itemId.toString())) {
                    mLowerQty += mUOM.uomQty.toInt()
                } else {
                    try {
                        mLowerQty = mUOM.uomQty.toInt() * mUOM.uomUPC.toInt()
                    } catch (e: Exception) {
                        var mUPC =
                            getItemUOMUPC(mUOM.itemId.toString(), mUOM.uomId.toString())
                        System.out.println("mUPC--> " + mUPC)
                        mLowerQty = mUOM.uomQty.toInt() * mUPC.toInt()

                    }
                }
                var remainQty = getItemVanQty(mUOM.itemId, "Remaining")

                var mFInal = remainQty.toInt() - mLowerQty
                val contentValueVan = ContentValues()
                contentValueVan.put(KEY_REMAIN_QTY, mFInal)
                db.update(
                    TABLE_VAN_STOCK, contentValueVan,
                    "$KEY_ITEM_ID = ?", arrayOf<String>(mUOM.itemId)
                )
            }
        }

    }

    fun insertInvoiceCopy(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_INVOICE_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)

        contentValue.put(KEY_FDN_No, mOrder.fdnNumber)
        contentValue.put(KEY_FDN_VERIFY_CODE, mOrder.fdnCode)
        contentValue.put(KEY_FDN_QR, mOrder.fdnQR)
        contentValue.put(KEY_IS_EXCHANGE, mOrder.isExchange)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "Y")
        contentValue.put(KEY_DISCOUNT_TYPE, mOrder.discount_type)
        contentValue.put(KEY_INVOICE_DRAFT, mOrder.invoiceType)
        db.insert(TABLE_INVOICE_HEADER, null, contentValue)


    }

    fun insertDirectInvoice(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_INVOICE_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)

        contentValue.put(KEY_FDN_No, mOrder.fdnNumber)
        contentValue.put(KEY_FDN_VERIFY_CODE, mOrder.fdnCode)
        contentValue.put(KEY_FDN_QR, mOrder.fdnQR)

        contentValue.put(KEY_CUSTOMER_TYPE, mOrder.customerType)
        contentValue.put(KEY_COLLECTION_NO, mOrder.collectionNo)
        contentValue.put(KEY_PAYMENT_TYPE, mOrder.paymentType)
        contentValue.put(KEY_PAID_AMT, mOrder.paymentAmount)
        contentValue.put(KEY_COL_TYPE, mOrder.collectionType)
        contentValue.put(KEY_COL_FROM, mOrder.collectionFrom)
        contentValue.put(KEY_CHEQUE_NO, mOrder.chequeNo)
        contentValue.put(KEY_CHEQUE_DATE, mOrder.chequeDate)
        contentValue.put(KEY_BANK, mOrder.collectionBank)
        contentValue.put(KEY_MOBILE_NUMBER, mOrder.mobileNumber)
        contentValue.put(KEY_MOBILE_NAME, mOrder.mobileName)
        contentValue.put(KEY_PAYMENT_MODE, mOrder.paymentMode)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        contentValue.put(KEY_DISCOUNT_TYPE, mOrder.discount_type)
        contentValue.put(KEY_LATITUDE, mOrder.latitude)
        contentValue.put(KEY_LONGITUDE, mOrder.longitude)
        db.insert(TABLE_INVOICE_DIRECT_HEADER, null, contentValue)

        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValueUOM.put(KEY_INVOICE_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
                contentValueUOM.put(KEY_DISCOUNT, mUOM.discountAmt)
                contentValueUOM.put(KEY_DISCOUNT_ID, mUOM.discount_Id)
                contentValueUOM.put(KEY_NET, mUOM.netAmt)
                contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
                contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                db.insert(TABLE_INVOICE_ITEM, null, contentValueUOM)

                //Update VanSTock
                var mLowerQty = 0
                System.out.println("check--> " + mUOM.uomQty + "," + mUOM.uomUPC)
                if (mUOM.uomId == getItemLowerUOM(mUOM.itemId.toString())) {
                    mLowerQty += mUOM.uomQty.toInt()
                } else {
                    try {
                        mLowerQty = mUOM.uomQty.toInt() * mUOM.uomUPC.toInt()
                    } catch (e: Exception) {
                        var mUPC =
                            getItemUOMUPC(mUOM.itemId.toString(), mUOM.uomId.toString())
                        System.out.println("mUPC--> " + mUPC)
                        mLowerQty = mUOM.uomQty.toInt() * mUPC.toInt()

                    }
                }
                var remainQty = getItemVanQty(mUOM.itemId, "Remaining")

                var mFInal = remainQty.toInt() - mLowerQty
                val contentValueVan = ContentValues()
                contentValueVan.put(KEY_REMAIN_QTY, mFInal)
                db.update(
                    TABLE_VAN_STOCK, contentValueVan,
                    "$KEY_ITEM_ID = ?", arrayOf<String>(mUOM.itemId)
                )
            }
        }

    }

    fun insertSample(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase


        val contentValue = ContentValues()
        contentValue.put(KEY_INVOICE_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_REMARK, mOrder.comment)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        db.insert(TABLE_SAMPLE_HEADER, null, contentValue)


        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValueUOM.put(KEY_INVOICE_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                db.insert(TABLE_SAMPLE_ITEM, null, contentValueUOM)

                //Update VanSTock
                var mLowerQty = 0
                if (mUOM.uomId == getItemLowerUOM(mUOM.itemId.toString())) {
                    mLowerQty += mUOM.uomQty.toInt()
                } else {
                    mLowerQty = mUOM.uomQty.toInt() * mUOM.uomUPC.toInt()
                }
                var remainQty = getItemVanQty(mUOM.itemId, "Remaining")

                var mFInal = remainQty.toInt() - mLowerQty
                val contentValueVan = ContentValues()
                contentValueVan.put(KEY_REMAIN_QTY, mFInal)
                db.update(
                    TABLE_VAN_STOCK, contentValueVan,
                    "$KEY_ITEM_ID = ?", arrayOf<String>(mUOM.itemId)
                )
            }
        }

    }

    fun insertExchange(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        /*   val CREATE_EXCHANGE_HEADER_TABLE =
            ("CREATE TABLE IF NOT EXISTS " + TABLE_EXCHANGE_HEADER + "("
                    + KEY_ID + " INTEGER PRIMARY KEY," + KEY_EXCHANGE_NO + " TEXT," + KEY_INVOICE_NO + " TEXT,"
                    + KEY_ORDER_NO + " TEXT," + KEY_DATE + " TEXT," + KEY_CUSTOMER_ID + " TEXT," + KEY_GROSS + " TEXT,"
                    + KEY_VAT + " TEXT," + KEY_NET + " TEXT," + KEY_DISCOUNT + " TEXT," + KEY_TOTAL + " TEXT,"
                    + KEY_REMARK + " TEXT," + KEY_IS_POSTED + " TEXT,"
                    + DATA_MARK_POST + " TEXT" + ")")*/

        val contentValue = ContentValues()
        contentValue.put(KEY_EXCHANGE_NO, mOrder.orderNo)
        contentValue.put(KEY_INVOICE_NO, mOrder.invoiceNo)
        contentValue.put(KEY_ORDER_NO, mOrder.returnNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        db.insert(TABLE_EXCHANGE_HEADER, null, contentValue)

        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValue.put(KEY_EXCHANGE_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_INVOICE_NO, mOrder.invoiceNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
                contentValueUOM.put(KEY_DISCOUNT, mUOM.discountAmt)
                contentValueUOM.put(KEY_DISCOUNT_ID, mUOM.discount_Id)
                contentValueUOM.put(KEY_NET, mUOM.netAmt)
                contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
                contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                db.insert(TABLE_EXCHANGE_ITEM, null, contentValueUOM)


            }
        }

    }

    fun updateVanStockQtyUnload(mItemId: String, mQty: String, uomid: String) {
        val db = this.writableDatabase

        val contentValueVan = ContentValues()
        contentValueVan.put(KEY_QTY, mQty)
        db.update(
            TABLE_VAN_STOCK, contentValueVan,
            "$KEY_ITEM_ID = ? AND $KEY_DISPLAY_UOM =?", arrayOf<String>(mItemId, uomid)
        )
    }

    fun updateVanStockQty(mItemId: String, mQty: String, uomid: String) {
        val db = this.writableDatabase

        val contentValueVan = ContentValues()
        contentValueVan.put(KEY_REMAIN_QTY, mQty)
        db.update(
            TABLE_VAN_STOCK, contentValueVan,
            "$KEY_ITEM_ID = ? AND $KEY_DISPLAY_UOM =?", arrayOf<String>(mItemId, uomid)
        )
    }

    fun updateVanStockQty1(mItemId: String, mQty: String): Int {
        val db = this.writableDatabase

        val contentValueVan = ContentValues()
        contentValueVan.put(KEY_REMAIN_QTY, mQty)

        val rowsAffected = db.update(
            TABLE_VAN_STOCK, contentValueVan,
            "$KEY_ITEM_ID = ?", arrayOf(mItemId)
        )

        Log.d("DB_UPDATE", "Updated rows: $rowsAffected for itemId: $mItemId, with qty: $mQty")

        return rowsAffected
    }

    @SuppressLint("Range")
    fun getItemVanQty1(mItemId: String, mTYpe: String, uomid: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VAN_STOCK + " WHERE " +
                        "$KEY_ITEM_ID = ? AND $KEY_DISPLAY_UOM =?"), arrayOf<String>(mItemId, uomid)
            )

            if (cursor.moveToFirst()) {
                do {

                    if (mTYpe == "Remaining") {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    } else {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    }

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    fun updateDeliveryVanStockQty(mItemId: String, mQty: String) {
        val db = this.writableDatabase

        val contentValueVan = ContentValues()
        contentValueVan.put(KEY_REMAIN_QTY, mQty)
        db.update(
            TABLE_DELIVERY_VAN_STOCK, contentValueVan,
            "$KEY_ITEM_ID = ?", arrayOf<String>(mItemId)
        )
    }

    fun updateDeliveryVanStockQty1(mItemId: String, mQty: String) {
        val db = this.writableDatabase

        val contentValueVan = ContentValues()
        contentValueVan.put(KEY_QTY, mQty)
        db.update(
            TABLE_DELIVERY_VAN_STOCK, contentValueVan,
            "$KEY_ITEM_ID = ?", arrayOf<String>(mItemId)
        )
    }

    fun insertSoldCUstomer(mCustomerId: String, mCUstomerCode: String) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_CUSTOMER_ID, mCustomerId)
        contentValue.put(KEY_CUSTOMER_CODE, mCUstomerCode)
        contentValue.put(DATA_MARK_POST, "N")
        db.insert(TABLE_SOLD_CUSTOMER, null, contentValue)
    }

    fun insertOrderAMOUTNT(mTime: String, mAmount: String) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_START_TIME, mTime)
        contentValue.put(KEY_TOTAL, mAmount)
        db.insert(TABLE_ORDER_AMOUNT, null, contentValue)
    }

    fun insertOrder(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_ORDER_ID, "")
        contentValue.put(KEY_ORDER_NO, mOrder.orderNo)
        contentValue.put(KEY_DELIVERY_DATE, mOrder.deliveryDate)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)
        contentValue.put(KEY_BASIC_AMT, mOrder.basicAmount)
        contentValue.put(KEY_LOAD_STATUS, mOrder.loadStatus)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)

        contentValue.put(KEY_LATITUDE, mOrder.latitude)
        contentValue.put(KEY_LONGITUDE, mOrder.longitude)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        db.insert(TABLE_ORDER_HEADER, null, contentValue)

        for (mItemData in mItemList) {

//            for (mUOM in mItemData.itemSelectUOM) {
            var mUOM = mItemData.itemSelectUOM[0]
            val contentValueUOM = ContentValues()
            contentValueUOM.put(KEY_ORDER_ID, "")
            contentValueUOM.put(KEY_ORDER_NO, mOrder.orderNo)
            contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
            contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
            contentValueUOM.put(KEY_QTY, mUOM.uomQty)
            contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
            contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
            contentValueUOM.put(KEY_DISCOUNT, mUOM.discountAmt)
            contentValueUOM.put(KEY_DISCOUNT_ID, mUOM.discount_Id)
            contentValueUOM.put(KEY_NET, mUOM.netAmt)
            contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
            contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
            db.insert(TABLE_ORDER_ITEM, null, contentValueUOM)

        }

    }

    fun insertReturn(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_ORDER_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)
        contentValue.put(KEY_RETURN_INVOICE_TYPE, mOrder.returnType)
        contentValue.put(KEY_FDN_No, mOrder.invoiceType)
        contentValue.put(KEY_INVOICE_ID, mOrder.invoiceId)
        contentValue.put(KEY_IS_EXCHANGE, mOrder.isExchange)
        contentValue.put(KEY_IMAGE1, mOrder.image1)
        contentValue.put(KEY_IMAGE2, mOrder.image2)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        db.insert(TABLE_RETURN_HEADER, null, contentValue)

        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValueUOM.put(KEY_ORDER_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_ITEM_CODE, mUOM.itemCode)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
                contentValueUOM.put(KEY_REASON_NANE, mUOM.reason)
                contentValueUOM.put(KEY_RETURN_TYPE, mUOM.expiryDate)
                contentValueUOM.put(KEY_NET, mUOM.netAmt)
                contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
                contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                db.insert(TABLE_RETURN_ITEM, null, contentValueUOM)
            }
        }

    }

    fun insertReturnStockVan(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_ORDER_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(KEY_CUSTOMER_ID, mOrder.customerId)
        contentValue.put(KEY_GROSS, mOrder.gross)
        contentValue.put(KEY_NET, mOrder.net)
        contentValue.put(KEY_DISCOUNT, mOrder.discount)
        contentValue.put(KEY_VAT, mOrder.vat)
        contentValue.put(KEY_TOTAL, mOrder.total)
        contentValue.put(KEY_RETURN_INVOICE_TYPE, mOrder.returnType)
        contentValue.put(KEY_FDN_No, mOrder.invoiceType)
        contentValue.put(KEY_INVOICE_ID, mOrder.invoiceId)
        contentValue.put(KEY_IS_EXCHANGE, mOrder.isExchange)
        contentValue.put(KEY_IMAGE1, mOrder.image1)
        contentValue.put(KEY_IMAGE2, mOrder.image2)
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "N")
        db.insert(TABLE_RETURN_HEADER, null, contentValue)

        for (mItemData in mItemList) {

            for (mUOM in mItemData.itemSelectUOM) {
                val contentValueUOM = ContentValues()
                contentValueUOM.put(KEY_ORDER_NO, mOrder.orderNo)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                contentValueUOM.put(KEY_ITEM_CODE, mUOM.itemCode)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                contentValueUOM.put(KEY_GROSS, mUOM.grossPrice)
                contentValueUOM.put(KEY_REASON_NANE, mUOM.reason)
                contentValueUOM.put(KEY_RETURN_TYPE, mUOM.expiryDate)
                contentValueUOM.put(KEY_NET, mUOM.netAmt)
                contentValueUOM.put(KEY_VAT, mUOM.vatAmt)
                contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                db.insert(TABLE_RETURN_ITEM, null, contentValueUOM)

                //Update VanSTock
                var mLowerQty = 0
                if (mUOM.expiryDate == "1") {
                    if (checkVanStockItemExist(mUOM.itemId.toString())) {
                        if (mUOM.uomId == getItemLowerUOM(mUOM.itemId.toString())) {
                            mLowerQty += mUOM.uomQty.toInt()
                        } else {
                            try {
                                mLowerQty = mUOM.uomQty.toInt() * mUOM.uomUPC.toInt()
                            } catch (e: Exception) {
                                var mUPC =
                                    getItemUOMUPC(mUOM.itemId.toString(), mUOM.uomId.toString())
                                System.out.println("mUPC--> " + mUPC)
                                mLowerQty = mUOM.uomQty.toInt() * mUPC.toInt()

                            }
                        }
                        var remainQty = getItemVanQty(mUOM.itemId, "Remaining")

                        var mFInal = remainQty.toInt() + mLowerQty
                        val contentValueVan = ContentValues()
                        contentValueVan.put(KEY_REMAIN_QTY, mFInal)
                        db.update(
                            TABLE_VAN_STOCK, contentValueVan,
                            "$KEY_ITEM_ID = ?", arrayOf<String>(mUOM.itemId)
                        )
                    } else {
                        val contentValue = ContentValues()
                        contentValue.put(KEY_ITEM_ID, mUOM.itemId)
                        contentValue.put(KEY_DISPLAY_UOM, mUOM.uomId)
                        contentValue.put(KEY_UOM_ID, getItemLowerUOM(mUOM.itemId.toString()))
                        Log.e("itemuom", getItemLowerUOM(mUOM.itemId.toString()))
                        if (mUOM.uomId == getItemLowerUOM(mUOM.itemId.toString())) {
                            contentValue.put(KEY_QTY, mUOM.uomQty!!)
                            contentValue.put(KEY_REMAIN_QTY, mUOM.uomQty!!)
                        } else {
                            var mUPC =
                                getItemUOMUPC(mUOM.itemId.toString(), mUOM.uomId.toString())
                            Log.e("itemuom2", mUPC)
                            var mLoweQty = mUOM.uomQty!!.toInt() * mUPC.toInt()
                            contentValue.put(KEY_QTY, mLoweQty)
                            contentValue.put(KEY_REMAIN_QTY, mLoweQty)
                        }
                        contentValue.put(
                            KEY_SAMPLE_MATERIAL_PERMISSION,
                            "0"
                        )

                        db.insert(TABLE_VAN_STOCK, null, contentValue)
                    }
                }
            }
        }

    }

    fun insertReturnAgainstInvoice(mItemList: List<ReturnAgainsInvoiceData.Data>) {

        val db = this.writableDatabase


        for (mItemData in mItemList) {
            val contentValue = ContentValues()
            contentValue.put(KEY_INVOICE_NO, mItemData.invoice_number)
            contentValue.put(KEY_DATE, mItemData.invoice_date)
            contentValue.put(KEY_CUSTOMER_ID, mItemData.customer_name)
            contentValue.put(KEY_GROSS, mItemData.total_gross)
            contentValue.put(KEY_NET, mItemData.net_total_amount)
            contentValue.put(KEY_DISCOUNT, mItemData.total_discount)
            contentValue.put(KEY_VAT, mItemData.total_vat)
            contentValue.put(KEY_TOTAL, mItemData.total_invoice_value)
            contentValue.put(KEY_FDN_No, mItemData.ura_invoiceNo)
            contentValue.put(KEY_FDN_QR, mItemData.ura_qrCode)

            db.insert(TABLE_RETURN_AGAINST_INVOICE_HEADER, null, contentValue)

            for (mUOM in mItemData.item_Details) {
                val contentValueUOM = ContentValues()

                contentValueUOM.put(KEY_INVOICE_NO, mItemData.invoice_number)
                contentValueUOM.put(KEY_ITEM_ID, mUOM.material_id.toString())
                contentValueUOM.put(KEY_ITEM_NAME, mUOM.material_name)
                contentValueUOM.put(KEY_ITEM_CODE, mUOM.material_code)
                contentValueUOM.put(KEY_UOM_ID, mUOM.uom_id)
                contentValueUOM.put(KEY_QTY, mUOM.quantity)
                contentValueUOM.put(KEY_UOM_PRICE, mUOM.unite_price)
                contentValueUOM.put(KEY_UOM_NAME, mUOM.uom_name)
                contentValueUOM.put(KEY_GROSS, mUOM.gross_total)
                contentValueUOM.put(KEY_NET, mUOM.net_amount)
                contentValueUOM.put(KEY_VAT, mUOM.vat)
                contentValueUOM.put(KEY_TOTAL, mUOM.total)
                contentValueUOM.put(KEY_DISCOUNT, mUOM.discount)
                db.insert(TABLE_RETURN_AGAINST_INVOICE_ITEM, null, contentValueUOM)
            }
        }

    }


    fun insertUnloadRequest(
        mUnloadNo: String,
        mUnloadType: String,
        mReturnType: String,
        mItemList: List<ItemData.Data>,
        mImage: String,
        mTripId: String
    ) {

        val db = this.writableDatabase
        try {

            if (!checkUnloadExist(mUnloadNo)) {
                val contentValue = ContentValues()
                contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                contentValue.put(KEY_DATE, com.elitesoft.salessystem.utils.Utils.getCurrentDate())
                contentValue.put(KEY_IMAGES, mImage)
                contentValue.put(KEY_TRIP_ID, mTripId)
                contentValue.put(KEY_IS_POSTED, "0")
                contentValue.put(DATA_MARK_POST, "N")
                db.insert(TABLE_UNLOAD_HEADER, null, contentValue)
            }
        } catch (e: java.lang.Exception) {
            e.toString()
        }

        try {
            if (mUnloadType == "1") {
                for (mItemData in mItemList) {

                    for (mUOM in mItemData.itemSelectUOM) {

                        val contentValue = ContentValues()
                        contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                        contentValue.put(KEY_ITEM_ID, mUOM.itemId)
                        contentValue.put(KEY_UOM_ID, mUOM.uomId)
                        contentValue.put(KEY_QTY, mUOM.uomQty)
                        contentValue.put(KEY_UOM_PRICE, "0")
                        contentValue.put(KEY_TOTAL, "0")
                        contentValue.put(KEY_REASON_NANE, "")
                        contentValue.put(KEY_APPROVE_QTY, mUOM.uomQty)
                        contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                        contentValue.put(KEY_RETURN_TYPE, mReturnType)
                        db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                    }
                }
            } else if (mUnloadType == "2") {

                for (mItemData in mItemList) {

                    var mAvailableQty = getItemVanQty(mItemData!!.itemId.toString(), "Remaining")
                    var mDisplayUnitId = getItemVanDisplayUnnit(mItemData!!.itemId.toString())

                    var mLowerUOM = getItemLowerUOM(mItemData!!.itemId.toString())

                    if (mLowerUOM == mDisplayUnitId) {
                        val contentValue = ContentValues()
                        contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                        contentValue.put(KEY_ITEM_ID, mItemData!!.itemId.toString())
                        contentValue.put(KEY_UOM_ID, mLowerUOM)
                        contentValue.put(KEY_QTY, mAvailableQty)
                        //  var mPrice = getItemUOMPrice(mItemData!!.itemId.toString(), mLowerUOM)
                        var mPrice = getItemNewPrice(mItemData!!.itemId.toString(), mDisplayUnitId)
                        contentValue.put(
                            KEY_UOM_PRICE,
                            mPrice
                        )
                        try {
                            var mtotal = mAvailableQty.toDouble() * mPrice.toDouble()
                            contentValue.put(KEY_TOTAL, mtotal)
                        } catch (e: Exception) {
                            contentValue.put(KEY_TOTAL, "0")
                        }
                        contentValue.put(KEY_REASON_NANE, "")
                        contentValue.put(KEY_APPROVE_QTY, mAvailableQty)
                        contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                        contentValue.put(KEY_RETURN_TYPE, mReturnType)
                        db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                    } else {
                        var mUPC = getItemUOMUPC(
                            mItemData!!.itemId.toString(),
                            mDisplayUnitId
                        )
                        var qty =
                            com.elitesoft.salessystem.utils.Utils.getUOMQty(mUPC, mAvailableQty)
                                .toDouble()
                        var displayQty = qty.toInt()
                        var totalBaseQty = displayQty * mUPC.toInt()
                        if (totalBaseQty.toDouble() == mAvailableQty.toDouble()) {
                            val contentValue = ContentValues()
                            contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                            contentValue.put(KEY_ITEM_ID, mItemData!!.itemId.toString())
                            contentValue.put(KEY_UOM_ID, mDisplayUnitId)
                            contentValue.put(KEY_QTY, displayQty)
                            // var mPrice = getItemUOMPrice(mItemData!!.itemId.toString(), mDisplayUnitId)
                            var mPrice =
                                getItemNewPrice(mItemData!!.itemId.toString(), mDisplayUnitId)
                            contentValue.put(
                                KEY_UOM_PRICE,
                                mPrice
                            )
                            try {
                                var mtotal = displayQty * mPrice.toDouble()
                                contentValue.put(KEY_TOTAL, mtotal)
                            } catch (e: Exception) {
                                contentValue.put(KEY_TOTAL, "0")
                            }
                            contentValue.put(KEY_REASON_NANE, "")
                            contentValue.put(KEY_APPROVE_QTY, displayQty)
                            contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                            contentValue.put(KEY_RETURN_TYPE, mReturnType)
                            db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                        } else {
                            val contentValue = ContentValues()
                            contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                            contentValue.put(KEY_ITEM_ID, mItemData!!.itemId.toString())
                            contentValue.put(KEY_UOM_ID, mLowerUOM)
                            contentValue.put(KEY_QTY, mAvailableQty)
                            // var mPrice = getItemUOMPrice(mItemData!!.itemId.toString(), mLowerUOM)
                            var mPrice = getItemNewPrice(mItemData!!.itemId.toString(), mLowerUOM)
                            contentValue.put(
                                KEY_UOM_PRICE,
                                mPrice
                            )
                            try {
                                var mtotal = mAvailableQty.toDouble() * mPrice.toDouble()
                                contentValue.put(KEY_TOTAL, mtotal)
                            } catch (e: Exception) {
                                contentValue.put(KEY_TOTAL, "0")
                            }
                            contentValue.put(KEY_REASON_NANE, "")
                            contentValue.put(KEY_APPROVE_QTY, mAvailableQty)
                            contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                            contentValue.put(KEY_RETURN_TYPE, mReturnType)
                            db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                        }
                    }

                    val contentValueVan = ContentValues()
                    contentValueVan.put(KEY_REMAIN_QTY, "0")
                    db.update(
                        TABLE_VAN_STOCK, contentValueVan,
                        "$KEY_ITEM_ID = ?", arrayOf<String>(mItemData!!.itemId.toString())
                    )

                }
            } else if (mUnloadType == "3") {

                for (mItemData in mItemList) {

                    for (mUOM in mItemData.itemSelectUOM) {

                        val contentValue = ContentValues()
                        contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                        contentValue.put(KEY_ITEM_ID, mUOM.itemId)
                        contentValue.put(KEY_UOM_ID, mUOM.uomId)
                        contentValue.put(KEY_QTY, mUOM.uomQty)
                        contentValue.put(KEY_UOM_PRICE, "0")
                        contentValue.put(KEY_TOTAL, "0")
                        contentValue.put(KEY_REASON_NANE, mUOM.reason)
                        contentValue.put(KEY_APPROVE_QTY, mUOM.uomQty)
                        contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                        contentValue.put(KEY_RETURN_TYPE, mReturnType)
                        db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                    }
                }
            } else if (mUnloadType == "4") {
                for (mItemData in mItemList) {
                    for (mUOM in mItemData.itemSelectUOM) {

                        var mDisplayUnitId = getItemVanDisplayUnnit(mItemData!!.itemId.toString())

                        var mLowerUOM = getItemLowerUOM(mItemData!!.itemId.toString())

                        val contentValue = ContentValues()
                        contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                        contentValue.put(KEY_ITEM_ID, mUOM.itemId)
                        /* contentValue.put(KEY_UOM_ID, mUOM.uomId)*/
                        contentValue.put(KEY_UOM_ID, "3")
                        var qty = getItemVanQty(mItemData.itemId.toString(), "Remaining")

                        if (qty == "0") {
                            qty = getItemVanQty(mItemData.itemId.toString(), "")
                        }
                        var qty1 = qty.toDouble().toInt() - mUOM.uomQty!!.toDouble().toInt()
                        // contentValue.put(KEY_QTY, qty1.toString())
                        contentValue.put(KEY_QTY, mUOM.baseQty)
                        //contentValue.put(KEY_UOM_PRICE, "0")
                        var mPrice = getItemNewPrice(mItemData!!.itemId.toString(), mDisplayUnitId)
                        contentValue.put(
                            KEY_UOM_PRICE,
                            mPrice
                        )
                        contentValue.put(KEY_TOTAL, "0")
                        contentValue.put(KEY_REASON_NANE, "")
                        contentValue.put(KEY_APPROVE_QTY, mUOM.uomQty)
                        contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                        contentValue.put(KEY_RETURN_TYPE, mReturnType)
                        db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                    }
                }
            }
        } catch (e: Exception) {
            e.toString()
        }

    }


    fun insertUnloadRequestDamange(
        mUnloadNo: String,
        mUnloadType: String,
        mItemList: List<Item>
    ) {

        val db = this.writableDatabase
        try {

            if (!checkUnloadExist(mUnloadNo)) {
                val contentValue = ContentValues()
                contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                contentValue.put(KEY_DATE, com.elitesoft.salessystem.utils.Utils.getCurrentDate())
                contentValue.put(KEY_IS_POSTED, "0")
                contentValue.put(DATA_MARK_POST, "N")
                db.insert(TABLE_UNLOAD_HEADER, null, contentValue)
            }
        } catch (e: java.lang.Exception) {
            e.toString()
        }

        try {
            if (mUnloadType == "4") {
                for (mItemData in mItemList) {
                    //  for (mUOM in mItemData.itemDisplayUPC) {

                    var mDisplayUnitId = getItemVanDisplayUnnit(mItemData!!.itemId.toString())

                    var mLowerUOM = getItemLowerUOM(mItemData!!.itemId.toString())

                    val contentValue = ContentValues()
                    contentValue.put(KEY_UNLOAD_NO, mUnloadNo)
                    contentValue.put(KEY_ITEM_ID, mItemData.itemId)
                    contentValue.put(KEY_UOM_ID, mItemData.itemUOMId)

                    //var qty= mItemData.i
                    //contentValue.put(KEY_UOM_PRICE, "0")
                    var qty = getItemVanQty(mItemData.itemId.toString(), "Remaining")
                    var qty1 = qty.toDouble().toInt() - mItemData.itemQty!!.toDouble().toInt()
                    contentValue.put(KEY_QTY, qty1.toString())
                    var mPrice = getItemNewPrice(mItemData!!.itemId.toString(), mDisplayUnitId)
                    contentValue.put(
                        KEY_UOM_PRICE,
                        mPrice
                    )

                    contentValue.put(KEY_TOTAL, "0")
                    contentValue.put(KEY_REASON_NANE, "")
                    contentValue.put(KEY_APPROVE_QTY, qty1.toString())
                    contentValue.put(KEY_UNLOAD_TYPE, mUnloadType)
                    db.insert(TABLE_UNLOAD_ITEM, null, contentValue)
                    //}
                }
            }
        } catch (e: Exception) {
            e.toString()
        }

    }

    fun insertStockRequest(mOrder: Order, mItemList: List<ItemData.Data>) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_LOAD_ID, "")
        contentValue.put(KEY_LOAD_NO, mOrder.orderNo)
        contentValue.put(KEY_DATE, mOrder.orderDate)
        contentValue.put(ORDER_AMOUNT, mOrder.total)
        contentValue.put(KEY_STATUS, "Pending")
        contentValue.put(KEY_TRIP_ID, mOrder.trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "M")
        db.insert(TABLE_LOAD_REQUEST_HEADER, null, contentValue)

        try {

            for (mItemData in mItemList) {

                for (mUOM in mItemData.itemSelectUOM) {

                    val contentValueUOM = ContentValues()
                    contentValueUOM.put(KEY_LOAD_NO, mOrder.orderNo)
                    contentValue.put(KEY_LOAD_ID, "")
                    contentValueUOM.put(KEY_ITEM_ID, mUOM.itemId)
                    contentValueUOM.put(KEY_UOM_ID, mUOM.uomId)
                    contentValueUOM.put(KEY_QTY, mUOM.uomQty)
                    contentValueUOM.put(KEY_BASE_QTY, mUOM.baseQty)
                    contentValueUOM.put(KEY_UOM_PRICE, mUOM.uomPrice)
                    contentValueUOM.put(KEY_TOTAL, mUOM.totalAmt)
                    contentValueUOM.put(KEY_APPROVE_QTY, "")
                    db.insert(TABLE_LOAD_REQUEST_ITEM, null, contentValueUOM)
                }
            }

        } catch (e: java.lang.Exception) {
            e.toString()
        }

    }

    fun insertCollection(
        mColNo: String,
        mDate: String,
        mCustomerId: String,
        mPaidAmt: String,
        mChequeNo: String,
        mChequeDate: String,
        mBank: String,
        mType: String,
        mColFrom: String,
        mInvId: String,
        mobile_name: String,
        mobile_number: String,
        str_images: String,
        trip_id: String,
        str_long: String,
        str_lat: String
    ) {
        val db = this.writableDatabase


        val contentValue = ContentValues()
        contentValue.put(KEY_COLLECTION_NO, mColNo)
        contentValue.put(KEY_INVOICE_ID, mInvId)
        contentValue.put(KEY_DATE, mDate)
        contentValue.put(KEY_CUSTOMER_ID, mCustomerId)
        contentValue.put(KEY_COL_TYPE, mType)
        contentValue.put(KEY_COL_FROM, mColFrom)
        contentValue.put(KEY_PAID_AMT, mPaidAmt)
        contentValue.put(KEY_CHEQUE_NO, mChequeNo)
        contentValue.put(KEY_CHEQUE_DATE, mChequeDate)
        contentValue.put(KEY_BANK, mBank)
        contentValue.put(KEY_MOBILE_NUMBER, mobile_number)
        contentValue.put(KEY_MOBILE_NAME, mobile_name)
        contentValue.put(KEY_IMAGES, str_images)
        contentValue.put(KEY_TRIP_ID, str_images)
        contentValue.put(KEY_TRIP_ID, trip_id)
        contentValue.put(KEY_IS_POSTED, "0")
        contentValue.put(DATA_MARK_POST, "M")

        contentValue.put(KEY_LATITUDE, str_lat)
        contentValue.put(KEY_LONGITUDE, str_long)

        db.insert(TABLE_COLLECTION, null, contentValue)
    }

    fun insertSurveyPost(arrAnswer: ArrayList<Question>, mUnique: String) {
        val db = this.writableDatabase

        for (mAnser in arrAnswer) {

            val contentValueQA = ContentValues()
            contentValueQA.put(SURVEY_ID, mAnser.surveyId)
            contentValueQA.put(KEY_UNIQUE_ID, mUnique)
            contentValueQA.put(KEY_CUSTOMER_ID, mAnser.customerId)
            contentValueQA.put(QUESTION_ID, mAnser.questinId)
            contentValueQA.put(ANSWER_TEXT, mAnser.answer)
            contentValueQA.put(DATA_MARK_POST, "M")
            db.insert(TABLE_SURVEY_POST_QUESTION, null, contentValueQA)
        }


        val contentValue = ContentValues()
        contentValue.put(SURVEY_ID, arrAnswer.get(0).surveyId)
        contentValue.put(KEY_UNIQUE_ID, mUnique)
        contentValue.put(KEY_CUSTOMER_ID, arrAnswer.get(0).customerId)
        contentValue.put(DATA_MARK_POST, "M")

        db.insert(TABLE_SURVEY_POST_HEADER, null, contentValue)
    }

    fun insertTransaction(transaction: Transaction) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(TR_TYPE, transaction.tr_type)
        contentValue.put(TR_DATE, transaction.tr_date_time)
        contentValue.put(
            TR_CUSTOMER_NUM,
            transaction.tr_customer_num
        )
        contentValue.put(
            TR_CUSTOMER_NAME,
            transaction.tr_customer_name
        )
        contentValue.put(
            TR_SALESMAN_ID,
            transaction.tr_salesman_id
        )
        contentValue.put(TR_INVOICE_ID, transaction.tr_invoice_id)
        contentValue.put(TR_ORDER_ID, transaction.tr_order_id)
        contentValue.put(
            TR_COLLECTION_ID,
            transaction.tr_collection_id
        )
        contentValue.put(TR_PYAMENT_ID, transaction.tr_pyament_id)
        contentValue.put(TR_IS_POSTED, transaction.tr_is_posted)
        contentValue.put(KEY_DATA, transaction.tr_printData)
        try {
            contentValue.put(TR_EXPENSE_ID, transaction.tr_expense_id)
        } catch (e: Exception) {
            contentValue.put(TR_EXPENSE_ID, "")
        }

        db.insert(TABLE_TRANSACTION, null, contentValue)
    }

    @SuppressLint("Range")
    fun getAllBrand(): ArrayList<Brand> {
        var mList: ArrayList<Brand> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_BRAND), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mBrand = Brand()
                    mBrand.brandId = cursor.getString(cursor.getColumnIndex(KEY_BRAND_ID))
                    mBrand.name = cursor.getString(cursor.getColumnIndex(KEY_BRAND_NAME))
                    mBrand.code = cursor.getString(cursor.getColumnIndex(KEY_BRAND_CODE))
                    mBrand.isClick = "0"
                    mList.add(mBrand)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllComplaintType(): ArrayList<ComplaintType> {
        var mList: ArrayList<ComplaintType> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_COMPLAINT_TYPE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mComplaintType = ComplaintType()
                    mComplaintType.complaint_type_id = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_COMPLAINT_TYPE_ID
                        )
                    )
                    mComplaintType.complaint_type_code = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_COMPLAINT_TYPE_CODE
                        )
                    )
                    mComplaintType.complaint_type_name = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_COMPLAINT_TYPE_NAME
                        )
                    )
                    mList.add(mComplaintType)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllPaymentCollection(): ArrayList<PaymentCollection> {
        var mList: ArrayList<PaymentCollection> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_PAYMENT_COLLECTION), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var paymentCollection = PaymentCollection()
                    paymentCollection.customer_code = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_CUSTOMER_CODE
                        )
                    )
                    paymentCollection.customer_name = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_CUSTOMER_NAME
                        )
                    )
                    paymentCollection.trading_name = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_TRADING
                        )
                    )
                    paymentCollection.trading_center_code = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_TRADING_CODE
                        )
                    )
                    paymentCollection.amount_outsatnding = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_OUTSTANDING
                        )
                    )
                    mList.add(paymentCollection)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllBankingReport(): ArrayList<BankingReport> {
        var mList: ArrayList<BankingReport> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_BANKING_REPORT), null
        )
        try {
            if (cursor.moveToFirst()) {
                do {
                    var paymentCollection = BankingReport()
                    paymentCollection.deposit_bank_name = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_BANK_NAME
                        )
                    )
                    paymentCollection.deposit_code = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_BANK_CODE
                        )
                    )
                    paymentCollection.deposit_date = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_DATE
                        )
                    )
                    paymentCollection.status = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_STATUS
                        )
                    )
                    paymentCollection.amount_outsatnding = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_TOTAL_AMT
                        )
                    )
                    mList.add(paymentCollection)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalSale(): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList += cursor.getString(cursor.getColumnIndex(KEY_TOTAL)).toDouble()

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalBrandSale(mBrandId: String): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_ITEM), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var itemBrand =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    if (itemBrand == mBrandId) {
                        mList += cursor.getString(cursor.getColumnIndex(KEY_TOTAL)).toDouble()
                    }
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalCreditSale1(): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    var mCustomerType = getCustomerType(mCustomerId)

                    if (mCustomerType != "3") {
                        mList += cursor.getString(cursor.getColumnIndex(KEY_TOTAL)).toDouble()
                    }
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalCreditSale(): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase
        /*
                val cursor = db.rawQuery(
                    ("SELECT * FROM " +
                            TABLE_INVOICE_HEADER), null
                )*/
        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER + " WHERE " +
                    KEY_PAYMENT_MODE + "=?"), arrayOf<String>("Credit")
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    mList += cursor.getString(cursor.getColumnIndex(KEY_TOTAL)).toDouble()
                    /* var mCustomerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                     var mCustomerType = getCustomerType(mCustomerId)

                     if (mCustomerType != "3") {
                         mList += cursor.getString(cursor.getColumnIndex(KEY_TOTAL)).toDouble()

                     }*/
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalReturn(): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList += cursor.getString(cursor.getColumnIndex(KEY_TOTAL)).toDouble()

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalExpense(): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EXPENSE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList += cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_AMOUNT)).toDouble()

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalCollection(): Double {
        var mList: Double = 0.0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_COLLECTION), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList += cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT)).toDouble()

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalInvoice(): Int {
        var mList: Int = 0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER), null
        )

        try {
            mList = cursor.count
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalSold(): Int {
        var mList: Int = 0

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SOLD_CUSTOMER), null
        )

        try {
            mList = cursor.count
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllItemList(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ITEM), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    var mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BRAND_ID)
                        ) else "",
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",

                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )


                    mList.add(mItem)


                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllItemWithNonZeroPriceList(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ITEM), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    var mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",
                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )

                    if (mUOMList!![0].price.toFloat() != 0f) {
                        mList.add(mItem)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    //Focusable Item
    @SuppressLint("Range")
    fun getAllItemFocusItem(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ITEM + " WHERE " +
                    KEY_FOCUS_ITEM + "=?"), arrayOf<String>("1")
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    var mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",
                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )

                    if (mUOMList!![0].price.toFloat() != 0f) {
                        mList.add(mItem)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllLoadRequestList(): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_LOAD_REQUEST_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.stockId = cursor.getString(cursor.getColumnIndex(KEY_LOAD_ID))
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_LOAD_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(ORDER_AMOUNT))
                    mOrder.status = cursor.getString(cursor.getColumnIndex(KEY_STATUS))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerInvoiceList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.invoiceType = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_DRAFT))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun checkInvoiceItemExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_INVOICE_HEADER,
            null,
            "$KEY_INVOICE_NO =?",
            arrayOf<String>(itemId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    @SuppressLint("Range")
    fun getBiggestInvoiceNumber(): String? {

        val db = this.readableDatabase
        var biggestLoadNo: String? = null
        var biggestValue = 0L

        val cursor = db.rawQuery(
            "SELECT $KEY_INVOICE_NO FROM $TABLE_INVOICE_HEADER",
            null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    val loadNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    val numberPart = loadNo.drop(2).toLong()

                    if (numberPart > biggestValue) {
                        biggestValue = numberPart
                        biggestLoadNo = loadNo
                    }
                } while (cursor.moveToNext())
            }
        } finally {
            cursor.close()
            db.close()
        }

        return biggestLoadNo
    }

    @SuppressLint("Range")
    fun getAllCustomerInvoiceListDraft(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_DRAFT_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.invoiceType = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_DRAFT))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllUnlaodInvoiceList(): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerInvoiceListSync(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_HEADER + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerSampleList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SAMPLE_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    /* mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))*/
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerExchangeList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EXCHANGE_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_EXCHANGE_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.invoiceNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.returnNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerDeliveryList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DELIVERY_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(DELIVERY_NO))
                    mOrder.orderType = cursor.getString(cursor.getColumnIndex(DELIVERY_ID))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.status = cursor.getString(cursor.getColumnIndex(DELIVERY_STATUS))
                    mOrder.loadStatus = cursor.getString(cursor.getColumnIndex(KEY_LOAD_STATUS))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllDeliveryList(): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DELIVERY_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(DELIVERY_NO))
                    mOrder.orderType = cursor.getString(cursor.getColumnIndex(DELIVERY_ID))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.status = cursor.getString(cursor.getColumnIndex(DELIVERY_STATUS))
                    mOrder.loadStatus = cursor.getString(cursor.getColumnIndex(KEY_LOAD_STATUS))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.deliveryDate = cursor.getString(cursor.getColumnIndex(KEY_DELIVERY_DATE))
                    mOrder.routeCode = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_COdE))
                    mOrder.routeName = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_NAME))
                    mOrder.customerName =
                        getCustomerName(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)))
                    mOrder.tradingName =
                        getCustomerTradName(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)))
                    mOrder.custCode =
                        getCustomerCode(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)))
                    mOrder.routeId = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.regionId = cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    mOrder.subregionId = cursor.getString(cursor.getColumnIndex(KEY_SUB_REGION_ID))
                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllSurveyList(): ArrayList<Survey> {
        var mList: ArrayList<Survey> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SURVEY_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Survey()
                    mOrder.surveyId = cursor.getString(cursor.getColumnIndex(SURVEY_ID))
                    mOrder.name = cursor.getString(cursor.getColumnIndex(SURVEY_NAME))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllExpenseList(): ArrayList<Expense> {
        var mList: ArrayList<Expense> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EXPENSE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Expense()
                    mOrder.expenseNo = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_NO))
                    mOrder.expenseType = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_TYPE))
                    mOrder.amount = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_AMOUNT))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_COMMENT))
                    mOrder.date = cursor.getString(cursor.getColumnIndex(KEY_DATE))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalSales(mCustomerId: String): ArrayList<TotalSalesList> {
        var mList: ArrayList<TotalSalesList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_SALES + " WHERE " +
                    KEY_ROUTE_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = TotalSalesList()
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES))
                    mOrder.net_total_amount = cursor.getString(cursor.getColumnIndex(KEY_NET_SALES))
                    mOrder.total_discount =
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT))
                    mOrder.route_id = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.route_code = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_COdE))
                    mOrder.total_vat = cursor.getString(cursor.getColumnIndex(KEY_TAX))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList

    }

    @SuppressLint("Range")
    fun getTotalSalesData(mString: String): ArrayList<TotalSalesData.FinalTotal> {
        var mList: ArrayList<TotalSalesData.FinalTotal> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(mString)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = TotalSalesData.FinalTotal(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTotalOrder(mCustomerId: String): ArrayList<TotalOrderList> {
        var mList: ArrayList<TotalOrderList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_ORDER + " WHERE " +
                    KEY_ROUTE_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = TotalOrderList()
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES))
                    mOrder.net_total_amount = cursor.getString(cursor.getColumnIndex(KEY_NET_SALES))
                    mOrder.total_discount =
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT))
                    mOrder.route_id = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.route_code = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_COdE))
                    mOrder.total_vat = cursor.getString(cursor.getColumnIndex(KEY_TAX))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList

    }

    @SuppressLint("Range")
    fun getMenuNavigation(): ArrayList<MenuListNavigation> {
        var mList: ArrayList<MenuListNavigation> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_MENU_NAVIGATION), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = MenuListNavigation()
                    mOrder.name = cursor.getString(cursor.getColumnIndex(KEY_MENU_NAME))
                    mOrder.icon = cursor.getInt(cursor.getColumnIndex(KEY_MENU_ICON))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList

    }

    @SuppressLint("Range")
    fun getMenuCustomer(): ArrayList<CustomerListNavigation> {
        var mList: ArrayList<CustomerListNavigation> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_MENU_CUSTOMER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = CustomerListNavigation()
                    mOrder.name = cursor.getString(cursor.getColumnIndex(KEY_MENU_NAME))
                    mOrder.icon = cursor.getInt(cursor.getColumnIndex(KEY_MENU_ICON))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList

    }


    @SuppressLint("Range")
    fun getMenuWarehouse(): ArrayList<Warehouse> {
        var mList: ArrayList<Warehouse> = ArrayList()

        val db = this.readableDatabase
        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EDS_WAREHOUSE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Warehouse()
                    mOrder.name = cursor.getString(cursor.getColumnIndex(KEY_WAREHOUSE_NAME))
                    mOrder.code = cursor.getString(cursor.getColumnIndex(KEY_WAREHOUSE_CODE))
                    mOrder.warehouseId = cursor.getString(cursor.getColumnIndex(KEY_WAREHOUSE_ID))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList

    }

    @SuppressLint("Range")
    fun getTotalGraph(mString: String): ArrayList<TotalOrderData.FinalTotal> {
        var mList: ArrayList<TotalOrderData.FinalTotal> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(mString)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = TotalOrderData.FinalTotal(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getDailyGraph(mString: String): ArrayList<SalesGraphDailyData.Data> {
        var mList: ArrayList<SalesGraphDailyData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(mString)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphDailyData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteDailySalesGraph(mRouteId: String): ArrayList<SalesGraphDailyData.SaleTotal.TotalSalesDetails> {
        var mList: ArrayList<SalesGraphDailyData.SaleTotal.TotalSalesDetails> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=? AND " + KEY_ROUTE_ID + "=?"),
            arrayOf<String>("Daily", mRouteId)
        )


        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphDailyData.SaleTotal.TotalSalesDetails(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getRouteWeekSalesGraph(mRouteId: String): ArrayList<SalesGraphData.SaleTotal.TotalSalesDetails> {
        var mList: ArrayList<SalesGraphData.SaleTotal.TotalSalesDetails> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=? AND " + KEY_ROUTE_ID + "=?"),
            arrayOf<String>("Weekly", mRouteId)
        )


        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphData.SaleTotal.TotalSalesDetails(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteMonthSalesGraph(mRouteId: String): ArrayList<SalesGraphMonthData.SaleTotal.TotalSalesDetails> {
        var mList: ArrayList<SalesGraphMonthData.SaleTotal.TotalSalesDetails> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=? AND " + KEY_ROUTE_ID + "=?"),
            arrayOf<String>("Monthly", mRouteId)
        )
        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphMonthData.SaleTotal.TotalSalesDetails(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteDailyGraph(mRouteId: String): ArrayList<OrderRouteGraphDailyData.Data.TotalSalesDetails> {
        var mList: ArrayList<OrderRouteGraphDailyData.Data.TotalSalesDetails> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=? AND " + KEY_ROUTE_ID + "=?"),
            arrayOf<String>("Daily", mRouteId)
        )


        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = OrderRouteGraphDailyData.Data.TotalSalesDetails(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX))
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getRouteWeekGraph(mRouteId: String): ArrayList<OrderRouteGraphWeekData.Data.TotalSalesDetails> {
        var mList: ArrayList<OrderRouteGraphWeekData.Data.TotalSalesDetails> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=? AND " + KEY_ROUTE_ID + "=?"),
            arrayOf<String>("Week", mRouteId)
        )


        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = OrderRouteGraphWeekData.Data.TotalSalesDetails(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX))
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteMonthGraph(mRouteId: String): ArrayList<OrderRouteGraphMonthData.Data.TotalSalesDetails> {
        var mList: ArrayList<OrderRouteGraphMonthData.Data.TotalSalesDetails> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=? AND " + KEY_ROUTE_ID + "=?"),
            arrayOf<String>("Month", mRouteId)
        )


        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = OrderRouteGraphMonthData.Data.TotalSalesDetails(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX))
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getWeeklyGraph(type: String): ArrayList<SalesGraphData.Data> {
        var mList: ArrayList<SalesGraphData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_HEADER + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(type)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_GROSS_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_NET_SALES)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DISCOUNT)),
                        cursor.getString(cursor.getColumnIndex(KEY_TAX)),
                        0
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteDailyDataGraph(type: String): ArrayList<OrderRouteGraphDailyData.Hour> {
        var mList: ArrayList
        <OrderRouteGraphDailyData.Hour> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_DATA + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(type)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = OrderRouteGraphDailyData.Hour(
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DAY)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_TOTAL)).toDouble()
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteWeekDataGraph(type: String): ArrayList<OrderRouteGraphWeekData.Day> {
        var mList: ArrayList
        <OrderRouteGraphWeekData.Day> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_DATA + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(type)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = OrderRouteGraphWeekData.Day(
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DAY)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_TOTAL)).toDouble()
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getRouteMonthDataGraph(type: String): ArrayList<OrderRouteGraphMonthData.Month> {
        var mList: ArrayList
        <OrderRouteGraphMonthData.Month> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_GRAPH_DATA + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>(type)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = OrderRouteGraphMonthData.Month(
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DAY)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_TOTAL)).toDouble()
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getDailyDataGraph(): ArrayList<SalesGraphDailyData.Hour> {
        var mList: ArrayList
        <SalesGraphDailyData.Hour> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_DATA + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>("Daily")
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphDailyData.Hour(
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DAY)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_TOTAL)).toDouble()
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getWeeklyDataGraph(): ArrayList<SalesGraphData.Day> {
        var mList: ArrayList<SalesGraphData.Day> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_DATA + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>("Weekly")
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphData.Day(
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DAY)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_TOTAL)).toDouble()
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getMonthlyDataGraph(): ArrayList<SalesGraphMonthData.Month> {
        var mList: ArrayList<SalesGraphMonthData.Month> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_GRAPH_DATA + " WHERE " +
                    KEY_GRAPH_TYPE + "=?"), arrayOf<String>("Monthly")
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mOrder = SalesGraphMonthData.Month(
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_DAY)),
                        cursor.getString(cursor.getColumnIndex(KEY_GRAPH_TOTAL)).toDouble()
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllExpenseType(): ArrayList<Expense> {
        var mList: ArrayList<Expense> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EXPENSE_TYPE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Expense()
                    mOrder.expenseType = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_NANE))
                    mOrder.expenseTypeId = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_EXPENSE_ID
                        )
                    )
                    mOrder.expenseNo = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_EXPENSE_CODE
                        )
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllBank(): ArrayList<BankData.Data> {
        var mList: ArrayList<BankData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_BANK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = BankData.Data(
                        cursor.getInt(cursor.getColumnIndex(KEY_BANK_ID)),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BANK_CODE
                            )
                        ), cursor.getString(cursor.getColumnIndex(KEY_BANK_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ACCOUNT_NUMBER)),
                        cursor.getString(cursor.getColumnIndex(KEY_BRANCH)),
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerOrderList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ORDER_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.stockId = cursor.getString(cursor.getColumnIndex(KEY_ORDER_ID))
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.loadStatus = cursor.getString(cursor.getColumnIndex(KEY_LOAD_STATUS))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.deliveryDate = cursor.getString(cursor.getColumnIndex(KEY_DELIVERY_DATE))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun getCustomerIdForOrder(orderNo: String): String? {
        val db = this.readableDatabase
        var customerId: String? = null

        try {
            val cursor = db.rawQuery(
                "SELECT $KEY_CUSTOMER_ID FROM $TABLE_ORDER_HEADER WHERE $KEY_ORDER_NO = ?",
                arrayOf(orderNo)
            )
            if (cursor.moveToFirst()) {
                customerId = cursor.getString(0)
            }
            cursor.close()
        } catch (e: SQLiteException) {
            Log.e("TAG", "Error getting customer ID for order $orderNo", e)
        } finally {
            db.close()
        }

        return customerId
    }


    @SuppressLint("Range")
    fun getAllCustomerReturnList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerReturnVanList(): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.returnType = cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerReturnInvoiceList(mCustomerId: String): ArrayList<Order> {
        var mList: ArrayList<Order> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_AGAINST_INVOICE_HEADER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Order()
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnInvoiceItemNew(mLoadNo: String): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_AGAINST_INVOICE_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mQty = cursor.getString(cursor.getColumnIndex(KEY_QTY)).toDouble()
                    if (mQty > 0) {
                        var mItem =
                            getItemDetailReturnFromId(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)).toString()
                            )
                        try {
                            mList.add(mItem!!)
                        } catch (e: java.lang.Exception) {
                            System.out.println(
                                "pp--> " + cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_ITEM_ID
                                    )
                                ).toString()
                            )
                        }

                    }
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemDetailReturnFromId(mItemId: String): ItemData.Data? {
        var mItem: ItemData.Data? = null

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_CODE + "=?"), arrayOf<String>(mItemId)
            )
            System.out.println("pp--> " + cursor.count)

            if (cursor.moveToFirst()) {
                do {
                    val mUOMList = getItemUOMReturn(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ITEM_CODE
                            )
                        )
                    )

                    mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",
                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mItem
    }


    @SuppressLint("Range")
    fun getAllReturnInvoiceItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_AGAINST_INVOICE_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode = cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE))
                    mItem.itemName = cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME))
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemUOMReturn(mItemId: String): ArrayList<ItemData.Data.ItemUOM> {
        var mList: ArrayList<ItemData.Data.ItemUOM> = ArrayList()

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_AGAINST_INVOICE_ITEM + " WHERE " +
                        KEY_ITEM_CODE + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    val name =
                        ItemData.Data.ItemUOM(
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME)),
                            "",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE)),
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)).toInt()


                        )
                    mList.add(name)
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerTotalOutstandingAmt(mCustomerId: String): Double {
        var mList = 0.00

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_OUTSTANDING_INVOICE + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    mList += cursor.getString(cursor.getColumnIndex(KEY_PENDING_AMT)).toDouble()

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun deleteOutStading(invoiceId: String): Boolean {


        val db = this.readableDatabase

//        var cursor = db.rawQuery(
//            ("DELETE FROM " +
//                    TABLE_OUTSTANDING_INVOICE + " WHERE " +
//                    KEY_INVOICE_NO + "=?"), arrayOf<String>(invoiceId)
//        )
        return db.delete(
            TABLE_OUTSTANDING_INVOICE,
            KEY_INVOICE_NO + "=?",
            arrayOf<String>(invoiceId)
        ) > 0;


    }

    fun deleteInvoiceDraft(invoiceId: String): Boolean {
        val db = this.writableDatabase  // Use writableDatabase when performing delete

        // Perform deletion where invoice number matches
        val rowsDeleted = db.delete(
            TABLE_INVOICE_DRAFT_HEADER,
            "$KEY_INVOICE_NO = ?",
            arrayOf(invoiceId)
        )

        db.close() // Always a good practice to close the DB after write operations

        return rowsDeleted > 0
    }

    fun deleteInvoiceItemDraft(invoiceId: String): Boolean {
        val db = this.writableDatabase  // Use writableDatabase when performing delete

        // Perform deletion where invoice number matches
        val rowsDeleted = db.delete(
            TABLE_INVOICE_DRAFT_ITEM,
            "$KEY_INVOICE_NO = ?",
            arrayOf(invoiceId)
        )

        db.close() // Always a good practice to close the DB after write operations

        return rowsDeleted > 0
    }


    fun deleteWeekHeaderData(mType: String): Boolean {

        val db = this.readableDatabase

        return db.delete(
            TABLE_GRAPH_HEADER,
            KEY_GRAPH_TYPE + "=?",
            arrayOf<String>(mType)
        ) > 0;


    }

    fun deleteWeekData(mType: String): Boolean {


        val db = this.readableDatabase

        return db.delete(
            TABLE_ROUTE_GRAPH_DATA,
            KEY_GRAPH_TYPE + "=?",
            arrayOf<String>(mType)
        ) > 0;

    }

    fun deleteWeekRouteData(mType: String): Boolean {


        val db = this.readableDatabase

        return db.delete(
            TABLE_ROUTE_GRAPH_HEADER,
            KEY_GRAPH_TYPE + "=?",
            arrayOf<String>(mType)
        ) > 0;

    }

    fun deletePendingCustomer(mCode: String): Boolean {


        val db = this.readableDatabase

        return db.delete(
            TABLE_PENDING_CUSTOMER,
            KEY_CUSTOMER_CODE + "=?",
            arrayOf<String>(mCode)
        ) > 0;

    }


    @SuppressLint("Range")
    fun getAllCustomerCollectionList(mCustomerId: String): ArrayList<Collection> {
        var mList: ArrayList<Collection> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_OUTSTANDING_INVOICE + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Collection()
                    mOrder.invoiceNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.invoiceAmt = cursor.getString(cursor.getColumnIndex(KEY_TOTAL_AMT))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.remainingAmt = cursor.getString(cursor.getColumnIndex(KEY_PENDING_AMT))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_OUTS_ID))
                    mOrder.invoiceDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllInvoiceCollectionList(mCustomerId: String): ArrayList<Collection> {
        var mList: ArrayList<Collection> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_OUTSTANDING_INVOICE + " WHERE " +
                    KEY_COLLECTION_NO + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Collection()
                    mOrder.invoiceNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.invoiceAmt = cursor.getString(cursor.getColumnIndex(KEY_TOTAL_AMT))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.remainingAmt = cursor.getString(cursor.getColumnIndex(KEY_PENDING_AMT))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_OUTS_ID))
                    mOrder.invoiceDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustomerCollectionMasterList(): ArrayList<Collection> {
        var mList: ArrayList<Collection> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_OUTSTANDING_INVOICE_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Collection()

                    mOrder.remainingAmt = cursor.getString(cursor.getColumnIndex(KEY_PENDING_AMT))
                    mOrder.customerId =
                        getCustomerName(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllRoutes(region_id: String): ArrayList<RouteList> {
        var mList: ArrayList<RouteList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_LIST + " WHERE " +
                    KEY_WAREHOUSE_ID + "=?"), arrayOf<String>(region_id)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = RouteList()
                    mOrder.routeId = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.route_code = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_COdE))
                    mOrder.route_name = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_NAME))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllSalesRoutes(): ArrayList<RouteList> {
        var mList: ArrayList<RouteList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SALES_ROUTE_LIST), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = RouteList()
                    mOrder.routeId = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.route_code = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_COdE))
                    mOrder.route_name = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_NAME))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllRoutes1(): ArrayList<RouteList> {
        var mList: ArrayList<RouteList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ROUTE_LIST), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = RouteList()
                    mOrder.routeId = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.route_code = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_COdE))
                    mOrder.route_name = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_NAME))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllRegion(): ArrayList<RegionList> {
        var mList: ArrayList<RegionList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RIGION_LIST), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = RegionList()
                    mOrder.region_id =
                        cursor.getInt(cursor.getColumnIndex(KEY_RIGION_ID)).toString()
                    mOrder.region_code = cursor.getString(cursor.getColumnIndex(KEY_RIGION_CODE))
                    mOrder.region_name = cursor.getString(cursor.getColumnIndex(KEY_RIGION_NAME))

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllTasks(): ArrayList<TaskList> {
        var mList: ArrayList<TaskList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_TASK_LIST_DETAIL), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = TaskList()
                    mOrder.task_id = cursor.getString(cursor.getColumnIndex(KET_TASK_ID))
                    mOrder.task_code = cursor.getString(cursor.getColumnIndex(KET_TASK_CODE))
                    mOrder.assign_task_name = cursor.getString(cursor.getColumnIndex(KET_TASK_NAME))
                    mOrder.assign_task_description =
                        cursor.getString(cursor.getColumnIndex(KET_TASK_DESCRIPTION))
                    mOrder.status = cursor.getString(
                        cursor.getColumnIndex(
                            KET_TASK_STATUS
                        )
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllAssignTasks(mTask: String): ArrayList<TaskList> {
        var mList: ArrayList<TaskList> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ASSIGN_TASK_LIST + " WHERE " +
                    KEY_TASK_DATE + "=?"), arrayOf<String>(mTask)
        )


        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = TaskList()
                    mOrder.task_id = cursor.getString(cursor.getColumnIndex(KET_TASK_ID))
                    mOrder.task_code = cursor.getString(cursor.getColumnIndex(KET_TASK_ASSIGN_CODE))
                    mOrder.assign_task_name = cursor.getString(cursor.getColumnIndex(KET_TASK_NAME))
                    mOrder.task_date =
                        cursor.getString(cursor.getColumnIndex(KEY_TASK_DATE))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllSurveyQuestion(mSurveyId: String): ArrayList<Question> {
        var mList: ArrayList<Question> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SURVEY_QUESTION + " WHERE " +
                    SURVEY_ID + "=?"), arrayOf<String>(mSurveyId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Question()
                    mOrder.surveyId = cursor.getString(cursor.getColumnIndex(SURVEY_ID))
                    mOrder.questinId = cursor.getString(cursor.getColumnIndex(QUESTION_ID))
                    mOrder.questin = cursor.getString(cursor.getColumnIndex(QUESTION))
                    mOrder.questinType = cursor.getString(cursor.getColumnIndex(QUESTION_TYPE))
                    mOrder.selectBaseValue = cursor.getString(
                        cursor.getColumnIndex(
                            SELECT_BASE_QUESTION
                        )
                    )

                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnList(): ArrayList<Reason> {
        var mList: ArrayList<Reason> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_REASON), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mReturnType = Reason()
                    mReturnType.reasonId =
                        cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE_ID))
                    mReturnType.reason = cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE))

                    var isContain = false
                    if (mList.isNotEmpty()) {

                        for (mData in mList) {
                            if (mData.reasonId == mReturnType.reasonId) {
                                isContain = true
                                break
                            }
                        }
                    }

                    if (!isContain) {
                        mList.add(mReturnType)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllShopCloseReason(): ArrayList<ShopCloseReasonData.Data> {
        var mList: ArrayList<ShopCloseReasonData.Data> = ArrayList()
        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SHOP_CLOSE_REASON), null
        )


        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = ShopCloseReasonData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REASON_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REASON_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REASON_NANE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        )
                    )
                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }




        return mList
    }

    @SuppressLint("Range")
    fun getAllShopCloseReason1(): ArrayList<Reason> {
        var mList: ArrayList<Reason> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SHOP_CLOSE_REASON), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mReturnType = Reason()
                    mReturnType.reasonId =
                        cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE_ID))
                    mReturnType.reason = cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))

                    var isContain = false
                    if (mList.isNotEmpty()) {

                        for (mData in mList) {
                            if (mData.reasonId == mReturnType.reasonId) {
                                isContain = true
                                break
                            }
                        }
                    }

                    if (!isContain) {
                        mList.add(mReturnType)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnReasonList(mReturnId: String): ArrayList<Reason> {
        var mList: ArrayList<Reason> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_REASON + " WHERE " +
                    KEY_RETURN_TYPE_ID + "=?"), arrayOf<String>(mReturnId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mReturnType = Reason()
                    mReturnType.reasonId =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON_ID))
                    mReturnType.reason = cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))

                    var isContain = false
                    if (mList.isNotEmpty()) {

                        for (mData in mList) {
                            if (mData.reasonId == mReturnType.reasonId) {
                                isContain = true
                                break
                            }
                        }
                    }

                    if (!isContain) {
                        mList.add(mReturnType)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllDeliveryVanStockItem(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DELIVERY_VAN_STOCK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemUOMUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemPrice = getItemPrice(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    mItem.itemTotalQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemDisplayUnitId =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                    /* mItem.itemDisplayUnitName = getItemUOMName(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUnitName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    /* mItem.itemDisplayUPC = getItemUOMUPC(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )


                    if (mItem.itemQty!!.toDouble() > 0) {
                        mList.add(mItem)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllVanStockItem(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_VAN_STOCK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemUOMUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemPrice = getItemPrice(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    mItem.itemTotalQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemDisplayUnitId =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                    /* mItem.itemDisplayUnitName = getItemUOMName(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUnitName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    /* mItem.itemDisplayUPC = getItemUOMUPC(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    mItem.samplePermission = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_SAMPLE_MATERIAL_PERMISSION
                        )
                    )

                    if (mItem.itemQty!!.toDouble() > 0) {
                        mList.add(mItem)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllVanStockSaleItemUnload(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_VAN_STOCK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemUOMUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemPrice = getItemPrice(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    mItem.itemTotalQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemDisplayUnitId =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                    /* mItem.itemDisplayUnitName = getItemUOMName(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUnitName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    /* mItem.itemDisplayUPC = getItemUOMUPC(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    mItem.samplePermission = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_SAMPLE_MATERIAL_PERMISSION
                        )
                    )

                    if (mItem.itemQty!!.toDouble() > 0) {
                        mList.add(mItem)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllVanStockSaleItem(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_VAN_STOCK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY)).toDouble()
                    if (mQty > 0) {
                        var mItem =
                            getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                        mList.add(mItem!!)

                    }
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDraftAllVanStockSaleItem(mItemId: String): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_ITEM + " WHERE " +
                    KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    // var mQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY)).toDouble()
                    //  if (mQty > 0) {
                    System.out.println("number-->" + mItemId)
                    var mItem =
                        getItemDetailFromIdDraft(mItemId)
                    mList.add(mItem!!)

                    // }
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllVanStockUn(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_VAN_STOCK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY)).toDouble()
                    if (mQty > 0) {
                        var mItem =
                            getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                        val selectUomList: ArrayList<UomData> = ArrayList()
                        selectUomList!!.add(
                            UomData(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toString(),
                                if (mItem != null) mItem!!.itemCode else "0",
                                if (mItem != null) mItem!!.itemName else "",
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)),
                                getItemUOMName(
                                    cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                    cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                                ),
                                getItemUOMUPC(
                                    cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                    cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                                ),
                                cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY)),
                                "",
                                "",
                                "",
                                discountAmt = "0",
                                "0",
                                "0",
                                "0",
                                promotion_Id = "",
                                discount_Id = "",
                                ""
                            )
                        )

                        mItem!!.itemSelectUOM = selectUomList

                        mList.add(mItem!!)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnwihInvoiceItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_AGAINST_INVOICE_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllVanStockSampleItem(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_VAN_STOCK), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mQty = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY)).toDouble()
                    if (mQty > 0) {
                        var mItem =
                            getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                        mList.add(mItem!!)

                    }
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllDeliveryItem(mDeliveryId: String): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DELIVERY_ITEM + " WHERE " +
                    DELIVERY_NO + "=?"), arrayOf<String>(mDeliveryId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem =
                        getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    val selectUomList: ArrayList<UomData> = ArrayList()
                    selectUomList!!.add(
                        UomData(
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toString(),
                            if (mItem != null) mItem!!.itemCode else "0",
                            if (mItem != null) mItem!!.itemName else "",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)),
                            getItemUOMName(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            getItemUOMUPC(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            cursor.getString(cursor.getColumnIndex(KEY_QTY)),
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE)),
                            cursor.getString(cursor.getColumnIndex(KEY_GROSS)),
                            "",
                            discountAmt = "0",
                            cursor.getString(cursor.getColumnIndex(KEY_NET)),
                            cursor.getString(cursor.getColumnIndex(KEY_VAT)),
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL)),
                            promotion_Id = "",
                            discount_Id = "",
                            ""
                        )
                    )

                    mItem!!.itemSelectUOM = selectUomList

                    mList.add(mItem!!)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllBadItem(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM + " WHERE " +
                    KEY_RETURN_TYPE + "=?"), arrayOf<String>("2")
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem =
                        getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    val selectUomList: ArrayList<UomData> = ArrayList()
                    selectUomList!!.add(
                        UomData(
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toString(),
                            mItem!!.itemCode,
                            mItem!!.itemName,
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)),
                            getItemUOMName(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            getItemUOMUPC(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            cursor.getString(cursor.getColumnIndex(KEY_QTY)),
                            "0",
                            "0",
                            "",
                            discountAmt = "0",
                            netAmt = "0",
                            vatAmt = "0",
                            totalAmt = "0",
                            promotion_Id = "",
                            discount_Id = "",
                            cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                        )
                    )

                    mItem!!.itemSelectUOM = selectUomList

                    mList.add(mItem!!)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllGoodItem(): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM + " WHERE " +
                    KEY_RETURN_TYPE + "=?"), arrayOf<String>("1")
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem =
                        getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    var mUpc = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )

                    if (checkReturnItemExist(mItem!!.itemId.toString())) {
                        val selectUomList: ArrayList<UomData> = ArrayList()
                        selectUomList!!.add(
                            UomData(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toString(),
                                mItem!!.itemCode,
                                mItem!!.itemName,
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)),
                                getItemUOMName(
                                    cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                    cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                                ),
                                getItemUOMUPC(
                                    cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                    cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                                ),
                                cursor.getString(cursor.getColumnIndex(KEY_QTY)),
                                "0",
                                "0",
                                "",
                                discountAmt = "0",
                                netAmt = "0",
                                vatAmt = "0",
                                totalAmt = "0",
                                promotion_Id = "",
                                discount_Id = "",
                                cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                            )
                        )

                        mItem!!.itemSelectUOM = selectUomList

                        mList.add(mItem!!)
                    }


                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    //Get Distribution Items
    @SuppressLint("Range")
    fun getAllDistributionList(mCustomerCode: String): ArrayList<Distribution> {
        val arrData: ArrayList<Distribution> = ArrayList()
        val db = this.readableDatabase
        try {
            /* val cursor = db.rawQuery(
                 ("SELECT * FROM " +
                         TABLE_DISPLAY_TOOL),null)*/
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DISPLAY_TOOL + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerCode)
            )
            // looping through all rows and adding to list
            try {
                if (cursor.moveToFirst()) {
                    do {
                        val mData = Distribution()
                        mData.distributionId =
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID))
                        mData.customer =
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                        mData.name =
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_NAME))
                        arrData.add(mData)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return arrData
    }

    //Get Distribution Items
    @SuppressLint("Range")
    fun getAllDistributionItemList(
        mCustomerCode: String,
        toolId: String
    ): ArrayList<DistributionItem> {
        val arrData: ArrayList<DistributionItem> = ArrayList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DISPLAY_TOOL_ITEM + " WHERE " +
                        KEY_CUSTOMER_ID + "=? AND " + KEY_DISPLAY_TOOL_ID + "=?"),
                arrayOf<String>(mCustomerCode, toolId)
            )
            // looping through all rows and adding to list
            try {
                if (cursor.moveToFirst()) {
                    do {
                        val mData = DistributionItem()

                        var mItem =
                            getItemDetailFromId(
                                cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_ITEM_ID
                                    )
                                )
                            )

                        mData.distributionId =
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID))
                        mData.customerId =
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                        mData.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        /*mData.itemName =
                            getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))*/
                        mData.itemName =
                            (cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_ITEM_NAME)))
                        mData.itembarcode = ""
                        /* mData.itemCode =
                             getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))*/
                        mData.itemCode =
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_CODE))
                        mData.uomId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        mData.uomName =
                            getUOMName(cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))

                        if (cursor.getString(cursor.getColumnIndex(KEY_QTY)) == "") {
                            mData.capacity = getCustomerToolCapacity(
                                cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                            )
                        } else {
                            var capacity = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                            if (capacity.toDouble() > 0) {
                                mData.capacity =
                                    cursor.getString(cursor.getColumnIndex(KEY_QTY))
                            } else {
                                mData.capacity = getCustomerToolCapacity(
                                    cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                                    cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                                    cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                                )
                            }
                        }

                        mData.outOfStock = getCustomerToolOutOfStock(
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mData.totalFacing =
                            getCustomerToolSOSTotalFacing(
                                cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                            )
                        mData.actualFacing =
                            getCustomerToolSOSActualFacing(
                                cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                            )
                        mData.score =
                            getCustomerToolSOSScore(
                                cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                            )
                        mData.brand = ""
                        mData.categoryId = ""
                        mData.group = ""

                        mData.toFill = getCustomerToolStockFill(
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mData.saleable = getCustomerToolStockSalable(
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )

                        var arrDERData = getCustomerToolDERDetail(
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )

                        mData.arrDer = arrDERData

                        var arrExpData = getCustomerToolExpDetail(
                            cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mData.arrExp = arrExpData
                        arrData.add(mData)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return arrData
    }

    @SuppressLint("Range")
    fun getCustomerToolExpDetail(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): ArrayList<HashMap<String, String>> {
        var mList: ArrayList<HashMap<String, String>> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EXPIRY_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mData = HashMap<String, String>()
                    mData.put("UOMId", cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))
                    mData.put(
                        "UOM",
                        getUOMName(cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))
                    )
                    mData.put("Qty", cursor.getString(cursor.getColumnIndex(KEY_QTY)))
                    mData.put(
                        "Expiry",
                        cursor.getString(cursor.getColumnIndex(KEY_EXPIRY_DATE))
                    )
                    mList.add(mData)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolDERDetail(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): ArrayList<HashMap<String, String>> {
        var mList: ArrayList<HashMap<String, String>> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DER_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    var mData = HashMap<String, String>()
                    mData.put("UOMId", cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))
                    mData.put(
                        "UOM",
                        getUOMName(cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))
                    )
                    mData.put(
                        "Damage",
                        cursor.getString(cursor.getColumnIndex(KEY_DAMAGED_QTY))
                    )
                    mData.put("Expiry", cursor.getString(cursor.getColumnIndex(KEY_EXPIRY_QTY)))
                    mData.put(
                        "Saleble",
                        cursor.getString(cursor.getColumnIndex(KEY_SALEABLE_QTY))
                    )
                    mData.put(
                        "DamageDate",
                        cursor.getString(cursor.getColumnIndex(KEY_EXPIRY_DATE))
                    )
                    mList.add(mData)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    //GET Post Distribution EXp Items
    @SuppressLint("Range")
    fun getPostDistributionExpItem(mUniqueId: String): JsonArray {

        val arrItem = JsonArray()
        var mItem: JsonObject
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXPIRY_POST_ITEM + " WHERE " +
                        KEY_UNIQUE_ID + "=?"),
                arrayOf<String>(mUniqueId)
            )
            try {
                if (cursor.moveToFirst()) {
                    do {
                        mItem = JsonObject()
                        mItem.addProperty(
                            "shelf_display_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_DISPLAY_TOOL_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "item_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ITEM_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "uom", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_UOM_ID
                                )
                            )
                        )

                        mItem.addProperty(
                            "qty", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_QTY
                                )
                            )
                        )

                        mItem.addProperty(
                            "expiry_date", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EXPIRY_DATE
                                )
                            )
                        )

                        mItem.addProperty(
                            "merchanding_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_MARCHANT_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "route_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ROUTE_ID
                                )
                            )
                        )

                        mItem.addProperty(
                            "customer_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_ID
                                )
                            )
                        )
                        arrItem.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return arrItem
    }


    @SuppressLint("Range")
    fun getPostDistributionDerItem(mUniqueId: String): JsonArray {

        val arrItem = JsonArray()
        var mItem: JsonObject
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DER_POST_ITEM + " WHERE " +
                        KEY_UNIQUE_ID + "=?"),
                arrayOf<String>(mUniqueId)
            )
            try {
                if (cursor.moveToFirst()) {
                    do {
                        mItem = JsonObject()
                        mItem.addProperty(
                            "shelf_display_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_DISPLAY_TOOL_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "item_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ITEM_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "uom", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_UOM_ID
                                )
                            )
                        )

                        /*   mItem.addProperty(
                               "qty", cursor.getString(
                                   cursor.getColumnIndex(
                                       KEY_DAMAGED_QTY
                                   )
                               )
                           )*/
                        mItem.addProperty(
                            "damage_item", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_DAMAGED_QTY
                                )
                            )
                        )

                        mItem.addProperty(
                            "expire_item", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EXPIRY_QTY
                                )
                            )
                        )
                        mItem.addProperty(
                            "seleable_item", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SALEABLE_QTY
                                )
                            )
                        )

                        mItem.addProperty(
                            "damage_date", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EXPIRY_DATE
                                )
                            )
                        )

                        mItem.addProperty(
                            "merchanding_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_MARCHANT_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "route_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ROUTE_ID
                                )
                            )
                        )

                        mItem.addProperty(
                            "customer_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_ID
                                )
                            )
                        )
                        arrItem.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return arrItem
    }

    @SuppressLint("Range")
    fun getCustomerToolStockFill(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = ""

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_STOCK_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolStockSalable(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = ""

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_STOCK_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_SALEABLE_QTY))

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolSOSScore(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = ""

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SOS_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {

                mList = cursor.getString(cursor.getColumnIndex(KEY_SCORE))

            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolCapacity(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = "0"

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_STOCK_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {

                mList = cursor.getString(cursor.getColumnIndex(KEY_CAPACITY))

            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolOutOfStock(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = "0"

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_STOCK_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {

                mList = cursor.getString(cursor.getColumnIndex(KEY_OUT_OF_STOCK))

            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolSOSTotalFacing(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = ""

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SOS_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {

                mList = cursor.getString(cursor.getColumnIndex(KEY_TOTAL_FACING))

            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerToolSOSActualFacing(
        mInventory: String,
        mCode: String,
        mItemId: String
    ): String {
        var mList = ""

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SOS_POST_ITEM + " WHERE " +
                    KEY_DISPLAY_TOOL_ID + "=? AND " + KEY_CUSTOMER_ID + "=? AND " + KEY_ITEM_ID + "=?"),
            arrayOf<String>(mInventory, mCode, mItemId)
        )

        try {
            if (cursor.moveToFirst()) {

                mList = cursor.getString(cursor.getColumnIndex(KEY_ACTUAL_FACING))

            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun checkDistributionCustomerPosted(
        mId: String,
        mToolId: String
    ): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_STOCK_POST_HEADER,
            null,
            "$KEY_CUSTOMER_ID = ? AND $KEY_DISPLAY_TOOL_ID = ?",
            arrayOf<String>(mId, mToolId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    @SuppressLint("Range")
    fun getCustomerDueOne(mCustId: String): String {
        var mList = "1"

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUSTOMER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    if (cursor.getString(cursor.getColumnIndex(KEY_DUE_ON)) != null) {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_DUE_ON))
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            cursor?.close()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getUOMName(mUOMId: String): String {
        var name: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM_UOM + " WHERE " +
                        KEY_UOM_ID + "=?"), arrayOf<String>(mUOMId)
            )
            cursor.moveToFirst()
            val count = cursor.getCount()
            if (count > 0)
                name = cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME))
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return name
    }

    @SuppressLint("Range")
    fun getAllCustomer(): ArrayList<CustomerData.Data> {
        var mList: ArrayList<CustomerData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUSTOMER), null
        )

        try {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    do {

                        var mCustomer = CustomerData.Data(
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_ID
                                )
                            ).toInt(),


                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TYPE
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_NAME
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_CODE
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_PHONE
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_EMAIL
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_ID
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_NAME
                                )
                            ),
                            if (cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_TRN)) != null) cursor.getString(
                                cursor.getColumnIndex(KEY_CUSTOMER_TRN)
                            ) else "",
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CREDIT_DAYS
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CREDIT_LIMIT
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_REGION_ID
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_REGION_NAME
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_ID
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_NAME
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ROUTE_ID
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ADDRESS
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COUNTRY_ID
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COUNTRY
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ),
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_CITY_NAME
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_NAME
                                )
                            ) else "",
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_LATITUDE
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_LONGITUDE
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OUTSTANDING
                                )
                            ),
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_RADIUS
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_RADIUS
                                )
                            ) else "",
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_TRADING_ID
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_TRADING
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    DATA_MARK_POST
                                )
                            ),
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EFRIS_TYPE
                                )
                            ),
                            "",
                            cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_LANGUAGE
                                )
                            ),
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_COMMENT
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COMMENT
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_EDS_CUSTOMER_TYPE
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CUSTOMER_TYPE
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_STOCK_REVENUE
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_REVENUE
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_STOCK_HOLDING
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_HOLDING
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_OUTLET_TAG
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OUTLET_TAG
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_OWNER_BUSINESS_NAME
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_BUSINESS_NAME
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_OWNER_CONTACT
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_CONTACT
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_EDS_CODE
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CODE
                                )
                            ) else "",
                            "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_STATUS
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STATUS
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_BEFORE_60K
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_BEFORE_60K
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_ABOVE_60K
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ABOVE_60K
                                )
                            ) else "",
                            if (cursor.getString(
                                    cursor.getColumnIndex(
                                        KEY_CATEGORY_SUB_ID
                                    )
                                ) != null
                            ) cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_SUB_ID
                                )
                            ) else ""
                        )





                        mList.add(mCustomer)
                    } while (cursor.moveToNext())
                }
            }

        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {

                Log.e("jfk", ignore.toString())
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getPendingCustomer(): ArrayList<CustomerData.Data> {
        var mList: ArrayList<CustomerData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_PENDING_CUSTOMER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = CustomerData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        ).toInt(),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_PHONE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ), if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_LIMIT
                            )
                        ),


                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_REGION_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_ID
                            )
                        ) else "",

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_REGION_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_NAME
                            )
                        ) else "",

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_NAME
                            )
                        ) else "",

                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ADDRESS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY_ID
                            )
                        ),

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COUNTRY
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_NAME
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LATITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTSTANDING
                            )
                        ),

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_RADIUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RADIUS
                            )
                        ) else "",
                        //
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_TRADING_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ) else "",
                        //
                        /*   cursor.getString(
                               cursor.getColumnIndex(
                                   KEY_TRADING_ID
                               )
                           ),*/

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_TRADING
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                DATA_MARK_POST
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        ),
                        "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COMMENT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CUSTOMER_TYPE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_REVENUE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_HOLDING
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OUTLET_TAG
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_BUSINESS_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_CONTACT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CODE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        ) else "",
                        "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STATUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        ) else "",
                        "",
                        "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_SUB_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ) else ""
                    )

                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllPlanCustomer(): ArrayList<CustomerData.Data> {
        var mList: ArrayList<CustomerData.Data> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_PLAN_CUSTOMER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mCustomer = CustomerData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_PHONE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_PHONE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_EMAIL
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TRN
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        ) else "",
//                        cursor.getString(
//                            cursor.getColumnIndex(
//                                KEY_CUSTOMER_TRN
//                            )
//                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CREDIT_DAYS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CREDIT_LIMIT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_LIMIT
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ADDRESS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ADDRESS
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_NAME
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LATITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTSTANDING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RADIUS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                DATA_MARK_POST
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        ),
                        "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CUSTOMER_TYPE
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CODE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        ) else "",
                        "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STATUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_BEFORE_60K
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BEFORE_60K
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ABOVE_60K
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ABOVE_60K
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_SUB_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ) else ""
                    )

                    mList.add(mCustomer)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerDetail(mCode: String): CustomerData.Data? {
        var mList: CustomerData.Data? = null

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUSTOMER + " WHERE " +
                    KEY_CUSTOMER_CODE + "=?"), arrayOf<String>(mCode)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList = CustomerData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_PHONE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TRN
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_LIMIT
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ADDRESS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LATITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTSTANDING
                            )
                        ),

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_RADIUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RADIUS
                            )

                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                DATA_MARK_POST
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COMMENT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CUSTOMER_TYPE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_REVENUE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_HOLDING
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OUTLET_TAG
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_BUSINESS_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_CONTACT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CODE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_NAME
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STATUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_BEFORE_60K
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BEFORE_60K
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ABOVE_60K
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ABOVE_60K
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_SUB_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ) else ""
                    )

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getPendingCustomerDetail(mCode: String): CustomerData.Data? {
        var mList: CustomerData.Data? = null

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_PENDING_CUSTOMER + " WHERE " +
                    KEY_CUSTOMER_CODE + "=?"), arrayOf<String>(mCode)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList = CustomerData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        ).toInt(),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_PHONE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TRN
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_LIMIT
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_NAME
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SUB_REGION_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_NAME
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ADDRESS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY_ID
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COUNTRY
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LATITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTSTANDING
                            )
                        ),

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_RADIUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RADIUS
                            )

                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                DATA_MARK_POST
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COMMENT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CUSTOMER_TYPE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_REVENUE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STOCK_HOLDING
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OUTLET_TAG
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_BUSINESS_NAME
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_OWNER_CONTACT
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CODE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        ) else "",
                        "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STATUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        ) else "",
                        "",
                        "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_SUB_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ) else ""
                    )

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerDetailByiD(mCode: String): CustomerData.Data? {
        var mList: CustomerData.Data? = null

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_CUSTOMER + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCode)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    mList = CustomerData.Data(
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        ).toInt(),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_PHONE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_TRN
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_LIMIT
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REGION_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ADDRESS
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COUNTRY
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CITY_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CITY_ID
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LATITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTSTANDING
                            )
                        ),

                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_RADIUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RADIUS
                            )

                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    DATA_MARK_POST
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                DATA_MARK_POST
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        ),
                        "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LANGUAGE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        ),
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_EDS_CUSTOMER_TYPE
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CUSTOMER_TYPE
                            )
                        ) else "",
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        ),
                        cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        ),
                        "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_STATUS
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_BEFORE_60K
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BEFORE_60K
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ABOVE_60K
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ABOVE_60K
                            )
                        ) else "",
                        if (cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CATEGORY_SUB_ID
                                )
                            ) != null
                        ) cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        ) else ""
                    )

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllLoadItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_LOAD_REQUEST_ITEM + " WHERE " +
                    KEY_LOAD_ID + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.approveQty = cursor.getString(cursor.getColumnIndex(KEY_APPROVE_QTY))
                    /* mItem.approveQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))*/
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.itemIsReSale = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    //mItem.samplePermission = cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllLoadItemPending(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_LOAD_REQUEST_ITEM + " WHERE " +
                    KEY_LOAD_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.approveQty = cursor.getString(cursor.getColumnIndex(KEY_APPROVE_QTY))
                    /* mItem.approveQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))*/
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.itemIsReSale = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    //mItem.samplePermission = cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllInvoiceDraftItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_DRAFT_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllFDNRetrun1(mLoadNo: String): ArrayList<ItemData.Data> {
        var mList: ArrayList<ItemData.Data> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_WITH_FDN_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem =
                        getItemDetailFromId(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    val selectUomList: ArrayList<UomData> = ArrayList()
                    selectUomList!!.add(
                        UomData(
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toString(),
                            mItem!!.itemCode,
                            mItem!!.itemName,
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)),
                            getItemUOMName(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            getItemUOMUPC(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            cursor.getString(cursor.getColumnIndex(KEY_QTY)),
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE)),
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL)),
                            "",
                            discountAmt = "0",
                            netAmt = "0",
                            vatAmt = "0",
                            totalAmt = cursor.getString(cursor.getColumnIndex(KEY_TOTAL)),
                            promotion_Id = "",
                            discount_Id = "",
                            "1",
                            expiryDate = "1"
                        )
                    )

                    mItem!!.itemSelectUOM = selectUomList

                    mList.add(mItem!!)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllInvoiceItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_INVOICE_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllExchangeItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_EXCHANGE_ITEM + " WHERE " +
                    KEY_EXCHANGE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllSampleItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_SAMPLE_ITEM + " WHERE " +
                    KEY_INVOICE_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))


                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllOrderItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ORDER_ITEM + " WHERE " +
                    KEY_ORDER_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllOrderItemById(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ORDER_ITEM + " WHERE " +
                    KEY_ORDER_ID + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnItem(mLoadNo: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM + " WHERE " +
                    KEY_ORDER_NO + "=?"), arrayOf<String>(mLoadNo)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.itemIsReSale = cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE))
                    mItem.approveQty = cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnItemVan1(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    mItem.itemUOMUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemPrice = getItemPrice(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    )
                    mItem.itemTotalQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))

                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )

                    mItem.itemDisplayUnitName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    /* mItem.itemDisplayUPC = getItemUOMUPC(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )

                    mList.add(mItem)


                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    fun checkReturnStockItemExist(itemId: String, return_type: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_RETURN_ITEM,
            null,
            "$KEY_ITEM_ID =? AND $KEY_RETURN_TYPE =? ",
            arrayOf<String>(itemId, return_type),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    @SuppressLint("Range")
    fun getAllReturnVanInventory(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM + " WHERE " +
                    KEY_RETURN_TYPE + "=?"), arrayOf<String>("1")
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemUOMUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )
                    mItem.itemPrice = getItemPrice(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    )
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemTotalQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    mItem.itemDisplayUnitId =
                        "1"
                    /* mItem.itemDisplayUnitName = getItemUOMName(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUnitName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    /* mItem.itemDisplayUPC = getItemUOMUPC(
                         cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                         cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))
                     )*/
                    mItem.itemDisplayUPC = getItemUOMUPC(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )


                    if (mItem.itemQty!!.toDouble() > 0) {
                        mList.add(mItem)
                    }

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllReturnItemVan(mCustomerId: String): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_RETURN_ITEM + " WHERE " +
                    KEY_RETURN_TYPE + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mItem.itemCode =
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE))
                    mItem.itemName =
                        getItemName(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    )

                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemQty = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    System.out.println("check-->" + mItem.itemUOMName + "QTY-->" + mItem.itemQty + "Name-->" + mItem.itemName)
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                    mItem.itemIsReSale = cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE))
                    mItem.approveQty = cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                    mItem.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mItem.itemDisplayUPC = getItemUOMUPC(
                        mItem.itemId.toString(),
                        "1"
                    )
                    //  mItem.itemDisplayUPC = mItem.itemUOMId
                    mItem.itemDisplayUnitId =
                        "1"

                    mItem.itemDisplayUnitName = getItemUOMName(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                        "1"
                    )
                    System.out.println("check1-->" + mItem.itemDisplayUnitName + " QTY-->" + mItem.itemQty + "Name-->" + mItem.itemName)

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemDetail(mItemId: String): ItemData.Data? {
        var mItem: ItemData.Data? = null

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_ITEM + " WHERE " +
                    KEY_ITEM_CODE + "=?"), arrayOf<String>(mItemId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",

                        cursor.getString(cursor.getColumnIndex(KEY_MATERIAL_CATEGORY_ID)).toInt(),

                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mItem
    }


    @SuppressLint("Range")
    fun getItemDetailFromIdDraft(mItemId: String): ItemData.Data? {
        var mItem: ItemData.Data? = null

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    val selectUomList: ArrayList<UomData> = ArrayList()
                    selectUomList!!.add(
                        UomData(
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toString(),
                            mItem!!.itemCode,
                            mItem!!.itemName,
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)),
                            getItemUOMName(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            getItemUOMUPC(
                                cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)),
                                cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                            ),
                            cursor.getString(cursor.getColumnIndex(KEY_QTY)),
                            "0",
                            "0",
                            "",
                            discountAmt = "0",
                            netAmt = "0",
                            vatAmt = "0",
                            totalAmt = "0",
                            promotion_Id = "",
                            discount_Id = "",
                            cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                        )
                    )

                    mItem!!.itemSelectUOM = selectUomList

                    mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",
                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, selectUomList
                    )


                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mItem
    }

    @SuppressLint("Range")
    fun getItemDetailFromId(mItemId: String): ItemData.Data? {
        var mItem: ItemData.Data? = null

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",
                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )


                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mItem
    }

    @SuppressLint("Range")
    fun getItemDetailFromSampleId(mItemId: String): ItemData.Data? {
        var mItem: ItemData.Data? = null

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_SAMPLE_MATERIAL_PERMISSION + "=?"),
                arrayOf<String>(mItemId, "1")
            )

            if (cursor.moveToFirst()) {
                do {
                    val mUOMList = getItemUOM(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))

                    mItem = ItemData.Data(
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE_ID)).toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_TYPE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID)),
                        0,
                        if (cursor.getString(cursor.getColumnIndex(KEY_ITEM_BARCODE)) != null) cursor.getString(
                            cursor.getColumnIndex(KEY_ITEM_BARCODE)
                        ) else "",
                        0,
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_VAT_PERC)),
                        cursor.getString(cursor.getColumnIndex(KEY_SAMPLE_MATERIAL_PERMISSION))
                            .toInt(),
                        cursor.getString(cursor.getColumnIndex(KEY_FOCUS_ITEM)),
                        mUOMList, emptyList()
                    )

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mItem
    }

    @SuppressLint("Range")
    fun getItemUOM(mItemId: String): ArrayList<ItemData.Data.ItemUOM> {
        var mList: ArrayList<ItemData.Data.ItemUOM> = ArrayList()

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM_UOM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    val name =
                        ItemData.Data.ItemUOM(
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME)),
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_UPC)),
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE)),
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)).toInt()
                        )
                    mList.add(name)
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")

    fun getCustomerId(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_EDS_CODE + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemCode(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCustCollectionDetail(mCustomerId: String): ArrayList<Collection> {
        var mList: ArrayList<Collection> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_COLLECTION + " WHERE " +
                    KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Collection()
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.bank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.tripId = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }


    @SuppressLint("Range")
    fun getAllInvoiceCollectionDetail(mCustomerId: String): ArrayList<Collection> {
        var mList: ArrayList<Collection> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_COLLECTION + " WHERE " +
                    KEY_COLLECTION_NO + "=?"), arrayOf<String>(mCustomerId)
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Collection()
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.bank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.tripId = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllCollectionDetail(): ArrayList<Collection> {
        var mList: ArrayList<Collection> = ArrayList()

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_COLLECTION), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Collection()
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.bank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.tripId = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))


                    mList.add(mOrder)
                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerName(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_NAME))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerCode(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_CODE))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerRegionId(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerSubRegionId(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_SUB_REGION_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerTradName(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_TRADING))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemPrice(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM_UOM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCollectionAmoumt(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COLLECTION + " WHERE " +
                        KEY_COLLECTION_NO + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getInvoiceAmoumt(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_HEADER + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getOrderAmoumt(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_HEADER + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getReturnAmoumt(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_HEADER + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerTrading(mCustId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_TRADING_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerRegion(mCustId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getCustomerSubRegion(mCustId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_SUB_REGION_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemLowerUOM(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_ITEM_LOWER_UNIT))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemLowerReturnUOM(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_CODE + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_ITEM_LOWER_UNIT))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllNewDiscount(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DISCOUNT_ITEM), null
        )
        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_STATUS))
                    mItem.itemUOMName = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_NAME))
                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_CODE))
                    mItem.itemCurrentPrice =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_FROM_DATE))
                    mItem.itemBatch = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TO_DATE))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllNewDiscountDetails(catId: String): ArrayList<Discount> {
        var mList: ArrayList<Discount> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_DISCOUNT_RANGE + " WHERE " +
                    KEY_DISCOUNT_ID + "=?"), arrayOf<String>(catId)
        )
        try {
            if (cursor.moveToFirst()) {
                do {

                    var mOrder = Discount()
                    mOrder!!.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))
                    mOrder!!.lower_range =
                        cursor.getString(cursor.getColumnIndex(KEY_LOWER_RANGE)).toString()
                    mOrder!!.upper_range =
                        cursor.getString(cursor.getColumnIndex(KEY_UPPER_RANGE)).toString()
                    mOrder!!.discount_value =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_VALUE)).toDouble()
                            .toString()
                    mList.add(mOrder)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllNewPrice(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_NEW_PRICE), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.itemId = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    /*mItem.itemCode =
                        getItemCode(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))*/
                    mItem.itemCode =
                        cursor.getString(cursor.getColumnIndex(KEY_ITEM_CODE))

                    mItem.itemName =
                        (cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME)))
                    mItem.itemCatId =
                        getItemBrand(cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
                    mItem.itemUOMId = cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                    mItem.itemUOMName = cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME))

                    mItem.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_NEW_PRICE))
                    mItem.itemCurrentPrice =
                        cursor.getString(cursor.getColumnIndex(KEY_CURRENT_PRICE))

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getAllNewPriceCustSegment(): ArrayList<Item> {
        var mList: ArrayList<Item> = ArrayList()

        val db = this.readableDatabase

        val cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_NEW_PRICE_HEADER), null
        )

        try {
            if (cursor.moveToFirst()) {
                do {

                    var mItem = Item()
                    mItem.cust_segment = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_PRICING_CUSTOMER_SEGMENT
                        )
                    )

                    mList.add(mItem)

                } while (cursor.moveToNext())
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemNewPrice(mItemId: String, uomID: String): String {
        var data: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_NEW_PRICE + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_UOM_ID + "=?"),
                arrayOf<String>(mItemId, uomID)
            )

            if (cursor.moveToFirst()) {
                do {
//                    data!!.current_price = cursor.getString(cursor.getColumnIndex(KEY_CURRENT_PRICE))
                    data = cursor.getString(cursor.getColumnIndex(KEY_NEW_PRICE))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return data
    }

    @SuppressLint("Range")
    fun getItemNewPriceCurrent(mItemId: String, uomID: String): String {
        var data: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_NEW_PRICE + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_UOM_ID + "=?"),
                arrayOf<String>(mItemId, uomID)
            )

            if (cursor.moveToFirst()) {
                do {
//                    data!!.current_price = cursor.getString(cursor.getColumnIndex(KEY_CURRENT_PRICE))
                    data = cursor.getString(cursor.getColumnIndex(KEY_CURRENT_PRICE))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return data
    }

    @SuppressLint("Range")
    fun getItemNewPriceCustomerSegment(mItemId: String): String {
        var data: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_NEW_PRICE_HEADER + " WHERE " +
                        KEY_CAT_CUSTOMER_SEGMENT + "=? "),
                arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
//                    data!!.current_price = cursor.getString(cursor.getColumnIndex(KEY_CURRENT_PRICE))
                    data = cursor.getString(cursor.getColumnIndex(KEY_CAT_CUSTOMER_SEGMENT))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return data
    }


    @SuppressLint("Range")
    fun getItemDeliveryVanQty(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_VAN_STOCK + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    if (mTYpe == "Remaining") {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    } else {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    }

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemVanQty(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VAN_STOCK + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    if (mTYpe == "Remaining") {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    } else {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    }

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }


    @SuppressLint("Range")
    fun getItemReturnQty(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase


        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_RETURN_TYPE + "=?"),
                arrayOf<String>(mItemId, "1")
            )

            if (cursor.moveToFirst()) {
                do {

                    if (mTYpe == "Remaining") {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                    } else {
                        mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                    }

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemReturnInvoiceQty(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_AGAINST_INVOICE_ITEM + " WHERE " +
                        KEY_ITEM_CODE + "=? AND " + KEY_INVOICE_NO + "=?"),
                arrayOf<String>(mItemId, mTYpe)
            )

            if (cursor.moveToFirst()) {
                do {

                    /* if (mTYpe == "Remaining") {
                         mList = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                     } else {
                         mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                     }*/
                    mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemReturnFDNInvoiceQty(mItemId: String, mTYpe: String, mUomId: String): String {
        // fun getItemReturnFDNInvoiceQty(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_WITH_FDN_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_INVOICE_NO + "=? AND " + KEY_UOM_ID + "=?"),
                arrayOf<String>(mItemId, mTYpe, mUomId)
            )

            if (cursor.moveToFirst()) {
                do {

                    /* if (mTYpe == "Remaining") {
                         mList = cursor.getString(cursor.getColumnIndex(KEY_REMAIN_QTY))
                     } else {
                         mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))
                     }*/
                    mList = cursor.getString(cursor.getColumnIndex(KEY_QTY))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemReturnInvoiceFdnUomName(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_WITH_FDN_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_INVOICE_NO + "=?"),
                arrayOf<String>(mItemId, mTYpe)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = getUOMName(cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemReturnInvoiceFdnUomID(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_WITH_FDN_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_INVOICE_NO + "=?"),
                arrayOf<String>(mItemId, mTYpe)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = (cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemReturnInvoiceUomName(mItemId: String, mTYpe: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_AGAINST_INVOICE_ITEM + " WHERE " +
                        KEY_ITEM_CODE + "=? AND " + KEY_INVOICE_NO + "=?"),
                arrayOf<String>(mItemId, mTYpe)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemVanDisplayUnnit(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VAN_STOCK + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_UOM))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemName(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getTimeOrder(): String {
        var mList: String = "0"

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_AMOUNT), null
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_START_TIME))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }


    @SuppressLint("Range")
    fun getTimeOrderAmount(mItemId: String): String {
        var mList: String = "0"

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_AMOUNT + " WHERE " +
                        KEY_START_TIME + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryInvoiceNo(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryCustomernName(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_NAME))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryCustomernAddress(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryCustomernContact(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryCustomernCity(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_CITY_NAME))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryCustomernCountry(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_COUNTRY))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryCustomernRoute(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_NAME))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryINvoiceFDN(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryINvoiceQR(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getDeliveryInvoiceDate(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_HEADER + " WHERE " +
                        DELIVERY_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getSurveyQuestionType(mSurveyId: String, mQueId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SURVEY_QUESTION + " WHERE " +
                        SURVEY_ID + "=? AND " + QUESTION_ID + "=?"),
                arrayOf<String>(mSurveyId, mQueId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(QUESTION_TYPE))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemBrand(mItemId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM + " WHERE " +
                        KEY_ITEM_ID + "=?"), arrayOf<String>(mItemId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_ITEM_BRAND_ID))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemUOMName(mItemId: String, mUomId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM_UOM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_UOM_ID + "=?"),
                arrayOf<String>(mItemId, mUomId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_UOM_NAME))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    @SuppressLint("Range")
    fun getItemUOMPrice(mItemId: String, mUomId: String): String {
        var mList: String = "0"

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM_UOM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_UOM_ID + "=?"),
                arrayOf<String>(mItemId, mUomId)
            )

            if (cursor.moveToFirst()) {
                do {

                    mList = cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))

                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }


    @SuppressLint("Range")
    fun getItemUOMUPC(mItemId: String, mUomId: String): String {
        var mList: String = ""

        val db = this.readableDatabase

        try {
            var cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ITEM_UOM + " WHERE " +
                        KEY_ITEM_ID + "=? AND " + KEY_UOM_ID + "=?"),
                arrayOf<String>(mItemId, mUomId)
            )

            if (cursor.moveToFirst()) {
                do {
                    mList = cursor.getString(cursor.getColumnIndex(KEY_UOM_UPC))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mList
    }

    //Update Order Post
    fun updateTimeOrderStatus(orderNo: String, mSign: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_TOTAL, mSign)
        val db = this.writableDatabase
        return db.update(
            TABLE_ORDER_AMOUNT,
            contentValues, "$KEY_START_TIME = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateLoadRequestStatus(orderNo: String, mSign: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_STATUS, "Confirm")
        contentValues.put(KEY_SIGN, mSign)
        contentValues.put(DATA_MARK_POST, "U")
        val db = this.writableDatabase
        return db.update(
            TABLE_LOAD_REQUEST_HEADER,
            contentValues, "$KEY_LOAD_ID = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateLoadRequestPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
            contentValues.put(KEY_LOAD_ID, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_LOAD_REQUEST_HEADER,
            contentValues, "$KEY_LOAD_NO = ? ", arrayOf(orderNo)
        )
    }

    fun updateLoadRequestIdPost(orderNo: Int, status: String): Int {
        val contentValues = ContentValues()

        contentValues.put(KEY_LOAD_ID, orderNo)

        val db = this.writableDatabase
        return db.update(
            TABLE_LOAD_REQUEST_HEADER,
            contentValues, "$KEY_LOAD_NO = ? ", arrayOf(status)
        )
    }

    fun updateLoadRequestIdItemPost(orderNo: Int, status: String): Int {
        val contentValues = ContentValues()

        contentValues.put(KEY_LOAD_ID, orderNo)

        val db = this.writableDatabase
        return db.update(
            TABLE_LOAD_REQUEST_ITEM,
            contentValues, "$KEY_LOAD_NO = ? ", arrayOf(status)
        )
    }

    //Update Order Post
    fun updateLoadStatusPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "U")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_LOAD_REQUEST_HEADER,
            contentValues, "$KEY_LOAD_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateInvoicePost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_INVOICE_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf(orderNo)
        )
    }

    fun updateDirectInvoicePost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_INVOICE_DIRECT_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf(orderNo)
        )
    }

    fun updateSamplePost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_SAMPLE_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf(orderNo)
        )
    }


    //Update Order Post
    fun updateInvoiceIdInOutStand(orderNo: String, invId: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_INVOICE_ID, invId)
        val db = this.writableDatabase
        return db.update(
            TABLE_OUTSTANDING_INVOICE,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updatePaidAmountOutStand(paidAmt: String, invId: String, remaining: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_PAID_AMT, paidAmt)
        contentValues.put(KEY_PENDING_AMT, remaining)
        val db = this.writableDatabase
        return db.update(
            TABLE_OUTSTANDING_INVOICE,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf(invId)
        )
    }

    fun updateExchangePost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_EXCHANGE_HEADER,
            contentValues, "$KEY_EXCHANGE_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateOrderPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_ORDER_HEADER,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf(orderNo)
        )
    }


    //Update Order Post
    fun updateOrderIDPost(orderNo: String, orderId: Int): Int {
        val contentValues = ContentValues()

        contentValues.put(KEY_ORDER_ID, orderId)
        val db = this.writableDatabase
        return db.update(
            TABLE_ORDER_HEADER,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf(orderNo)
        )
    }

    fun updateOrderItemIDPost(orderNo: String, orderId: Int): Int {
        val contentValues = ContentValues()

        contentValues.put(KEY_ORDER_ID, orderId)
        val db = this.writableDatabase
        return db.update(
            TABLE_ORDER_ITEM,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateOrdeStatus(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_LOAD_STATUS, status)
        val db = this.writableDatabase
        return db.update(
            TABLE_ORDER_HEADER,
            contentValues, "$KEY_ORDER_ID = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateReturnPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_RETURN_HEADER,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateExpensePost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_EXPENSE,
            contentValues, "$KEY_EXPENSE_NO = ? ", arrayOf(orderNo)
        )
    }


    fun updateCompetitorPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_COMPETITOR,
            contentValues, "$KEY_COMPETITOR_NO = ? ", arrayOf(orderNo)
        )
    }

    fun updateDeliveryPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_DELIVERY_POST,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf(orderNo)
        )
    }


    //Update Order Post
    fun updateCustomerPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_PENDING_CUSTOMER,
            contentValues, "$KEY_CUSTOMER_CODE = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateEdsCustomerPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_EDS_CUTOMER,
            contentValues, "$KEY_CUSTOMER_CODE = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateSurveyPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_SURVEY_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf(orderNo)
        )
    }

    //Update Complaint Post
    fun updateComplaintPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_FOR_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_FOR_POST, "E")
        }
        val db = this.writableDatabase
        val i = db.update(
            TABLE_COMPLAINT,
            contentValues, "$KEY_COMPLAINT_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Order Post
    fun updateUnloadPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_UNLOAD_HEADER,
            contentValues, "$KEY_UNLOAD_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update CASH Post
    fun updateCashdPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_CASH_DEPOSIT,
            contentValues, "$KEY_CASH_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update Order Post
    fun updateCollectionPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_COLLECTION,
            contentValues, "$KEY_COLLECTION_NO = ? ", arrayOf(orderNo)
        )
    }

    //Update TRANSACTION Order
    fun updateOrderTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_ORDER_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update TRANSACTION Expense
    fun updateExpenseTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_EXPENSE_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }

    fun updateComplaintTransaction(complainNo: String?, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type.equals("2", ignoreCase = true)) {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_ORDER_ID = ?", arrayOf<String>(complainNo!!)
        )
        return i
    }

    //Update Tool Post
    fun updateToolPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_FOR_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_FOR_POST, "E")
        }
        val db = this.writableDatabase
        val i = db.update(
            TABLE_STOCK_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun updateToolExpPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_FOR_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_FOR_POST, "E")
        }
        val db = this.writableDatabase
        val i = db.update(
            TABLE_EXPIRY_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun updateToolDerPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_FOR_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_FOR_POST, "E")
        }
        val db = this.writableDatabase
        val i = db.update(
            TABLE_DER_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update TRANSACTION Order
    fun updateCustomerTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_ORDER_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }


    fun updateTaskTransaction(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        val db = this.writableDatabase
        return db.update(
            TABLE_ASSIGN_TASK_POST,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf(orderNo)
        )
    }

    //Update TRANSACTION Order
    fun updateLoadStatusTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_INVOICE_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update TRANSACTION Order
    fun updateCollectionTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_COLLECTION_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update TRANSACTION Order
    fun updateInvoiceTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_INVOICE_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }

    fun updateExchangeTransaction(orderNo: String, type: String, message: String): Int {
        val db = this.writableDatabase
        val contentValue = ContentValues()
        if (type == "2") {
            contentValue.put(TR_IS_POSTED, "Fail")
            contentValue.put(TR_MESSAGE, message)
        } else {
            contentValue.put(TR_IS_POSTED, "Yes")
        }
        val i = db.update(
            TABLE_TRANSACTION, contentValue,
            "$TR_ORDER_ID = ?", arrayOf<String>(orderNo)
        )
        return i
    }

    //GET Order Detail
    @SuppressLint("Range")
    fun getPostLoaRequestDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_LOAD_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(ORDER_AMOUNT))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostLoaRequestDetailSync(trOrderId: String?): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        KEY_LOAD_NO + "=?"), arrayOf<String>(trOrderId!!)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_LOAD_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(ORDER_AMOUNT))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //GET Order Detail
    @SuppressLint("Range")
    fun getCustomerType(mCustomerId: String): String {
        var mOrder = ""
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerId)
            )
            try {
                if (cursor.moveToFirst()) {

                    //only one column
                    mOrder = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_TYPE))
                }
            } finally {

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //GET Order Detail
    @SuppressLint("Range")
    fun getPostLCRequestDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("U")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.lob_id = cursor.getString(cursor.getColumnIndex(KEY_LOAD_ID))
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_LOAD_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(ORDER_AMOUNT))
                    mOrder.signature = cursor.getString(cursor.getColumnIndex(KEY_SIGN))

                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostLCRequestDetailSync(trInvoiceId: String?): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        KEY_LOAD_ID + "=?"), arrayOf<String>(trInvoiceId!!)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.lob_id = cursor.getString(cursor.getColumnIndex(KEY_LOAD_ID))
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_LOAD_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(ORDER_AMOUNT))
                    mOrder.signature = cursor.getString(cursor.getColumnIndex(KEY_SIGN))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //GET Order Detail
    @SuppressLint("Range")
    fun getPostInvoiceDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.isExchange = cursor.getString(cursor.getColumnIndex(KEY_IS_EXCHANGE))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostInvoiceDetailSync(trInvoiceId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_HEADER + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(trInvoiceId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.isExchange = cursor.getString(cursor.getColumnIndex(KEY_IS_EXCHANGE))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //direct
    @SuppressLint("Range")
    fun getPostDirectInvoiceDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_DIRECT_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.customerType = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_TYPE))
                    mOrder.paymentType = cursor.getString(cursor.getColumnIndex(KEY_PAYMENT_TYPE))
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.paymentAmount = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.collectionBank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))
                    mOrder.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mOrder.longitude = cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostDirectInvoiceDetaiSync(trInvoiceId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_DIRECT_HEADER + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(trInvoiceId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.fdnNumber = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.fdnCode = cursor.getString(cursor.getColumnIndex(KEY_FDN_VERIFY_CODE))
                    mOrder.fdnQR = cursor.getString(cursor.getColumnIndex(KEY_FDN_QR))
                    mOrder.customerType = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_TYPE))
                    mOrder.paymentType = cursor.getString(cursor.getColumnIndex(KEY_PAYMENT_TYPE))
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.paymentAmount = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.collectionBank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))
                    mOrder.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mOrder.longitude = cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //Sample Post
    @SuppressLint("Range")
    fun getPostSampleDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SAMPLE_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostSampleDetailSync(trInvoiceId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SAMPLE_HEADER + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(trInvoiceId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostExchangeDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXCHANGE_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_EXCHANGE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.invoiceNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.returnNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostExchangeDetailSync(trOrderId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXCHANGE_HEADER + " WHERE " +
                        KEY_EXCHANGE_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_EXCHANGE_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.invoiceNo = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
                    mOrder.returnNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getDiscountDetails(catId: String): DiscountData.Results.Ranges {
        var mOrder = DiscountData.Results.Ranges()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DISCOUNT_RANGE + " WHERE " +
                        KEY_DISCOUNT_ID + "=?"), arrayOf<String>(catId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = DiscountData.Results.Ranges()
//                    mOrder.category_id =
//                        cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_ID)).toInt()
//                    mOrder.category_name =
//                        cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_NAME))
                    mOrder!!.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))
//                    mOrder.discount_id = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                    mOrder!!.lower_range =
                        cursor.getString(cursor.getColumnIndex(KEY_LOWER_RANGE)).toInt()
                    mOrder!!.upper_range =
                        cursor.getString(cursor.getColumnIndex(KEY_UPPER_RANGE)).toInt()
                    mOrder!!.discount_value =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_VALUE)).toDouble()

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //GET Discount Detail
    @SuppressLint("Range")
    fun getDiscountDetailsByCatId(catId: String): DiscountData.Results.Ranges {
        var mOrder = DiscountData.Results.Ranges()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DISCOUNT_RANGE + " WHERE " +
                        KEY_CATEGORY_ID + "=?"), arrayOf<String>(catId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = DiscountData.Results.Ranges()
//                    mOrder.category_id =
//                        cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_ID)).toInt()
//                    mOrder.category_name =
//                        cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_NAME))
                    mOrder!!.discount_type =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))
//                    mOrder.discount_id = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                    mOrder!!.lower_range =
                        cursor.getString(cursor.getColumnIndex(KEY_LOWER_RANGE)).toInt()
                    mOrder!!.upper_range =
                        cursor.getString(cursor.getColumnIndex(KEY_UPPER_RANGE)).toInt()
                    mOrder!!.discount_value =
                        cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_VALUE)).toDouble()

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getCategoryIdList(): ArrayList<DiscountData.Results.Ranges> {
        var list = ArrayList<DiscountData.Results.Ranges>()
        val db = this.readableDatabase
        try {

            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DISCOUNT_RANGE), null
            )

            try {
                if (cursor.moveToFirst()) {
                    do {

                        var mOrder = DiscountData.Results.Ranges()
                        mOrder!!.discount_type =
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))

                        mOrder!!.lower_range =
                            cursor.getString(cursor.getColumnIndex(KEY_LOWER_RANGE)).toInt()
                        mOrder!!.upper_range =
                            cursor.getString(cursor.getColumnIndex(KEY_UPPER_RANGE)).toInt()
                        mOrder!!.discount_value =
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_VALUE)).toDouble()
                        list.add(mOrder)
                    } while (cursor.moveToNext())

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    @SuppressLint("Range")
    fun getCategoryCustomerIdList(): ArrayList<DiscountNewData.Results.Ranges> {
        var list = ArrayList<DiscountNewData.Results.Ranges>()
        val db = this.readableDatabase
        try {

            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DISCOUNT_RANGE_CATEGORY), null
            )

            try {
                if (cursor.moveToFirst()) {
                    do {

                        var mOrder = DiscountNewData.Results.Ranges()
                        mOrder!!.discount_type =
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_TYPE))

                        mOrder!!.lower_limit =
                            cursor.getString(cursor.getColumnIndex(KEY_LOWER_RANGE)).toLong()
                        mOrder!!.upper_limit =
                            cursor.getString(cursor.getColumnIndex(KEY_UPPER_RANGE)).toLong()
                        mOrder!!.discount_value =
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_VALUE)).toDouble()
                        list.add(mOrder)
                    } while (cursor.moveToNext())

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    @SuppressLint("Range")
    fun getAllDiscountCustomerIds(): ArrayList<String> {
        val list = ArrayList<String>()
        val db = this.readableDatabase

        val cursor = db.rawQuery(
            "SELECT $KEY_CUSTOMER_ID FROM $TABLE_DISCOUNT_CUSTOMER",
            null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)))
                } while (cursor.moveToNext())
            }
        } finally {
            cursor.close()
        }

        return list
    }

    fun isDiscountCustomerExists(customerId: Int): Boolean {
        val db = this.readableDatabase

        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_DISCOUNT_CUSTOMER WHERE $KEY_CUSTOMER_ID = ? LIMIT 1",
            arrayOf(customerId.toString())
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        return exists
    }


    @SuppressLint("Range")
    fun getPostOrderDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.deliveryDate = cursor.getString(cursor.getColumnIndex(KEY_DELIVERY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.basicAmount = cursor.getString(cursor.getColumnIndex(KEY_BASIC_AMT))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mOrder.longitude = cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostOrderDetailSync(trOrderId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_HEADER + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.deliveryDate = cursor.getString(cursor.getColumnIndex(KEY_DELIVERY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.basicAmount = cursor.getString(cursor.getColumnIndex(KEY_BASIC_AMT))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mOrder.longitude = cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //GET Post
    @SuppressLint("Range")
    fun getPostComplainItem(): Complaint {

        var mComplain = Complaint()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPLAINT + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mComplain = Complaint()
                    //only one column
                    mComplain.complaintId =
                        cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ID))
                    mComplain.customerId =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mComplain.title =
                        cursor.getString(cursor.getColumnIndex(KEY_FEEDBACK_TITLE))
                    mComplain.category = cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_ID))
                    mComplain.item = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mComplain.description =
                        cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION))
                    mComplain.status =
                        cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_STATUS))
                    mComplain.images = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))
                    mComplain.complaint_type_id = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_COMPLAINT_TYPE_ID
                        )
                    )
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }

    @SuppressLint("Range")
    fun getPostComplainItemSync(trOrderId: String): Complaint {

        var mComplain = Complaint()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPLAINT + " WHERE " +
                        KEY_COMPLAINT_ID + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mComplain = Complaint()
                    //only one column
                    mComplain.complaintId =
                        cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ID))
                    mComplain.customerId =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mComplain.title =
                        cursor.getString(cursor.getColumnIndex(KEY_FEEDBACK_TITLE))
                    mComplain.category = cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_ID))
                    mComplain.item = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                    mComplain.description =
                        cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION))
                    mComplain.status =
                        cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_STATUS))
                    mComplain.images = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))
                    mComplain.complaint_type_id = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_COMPLAINT_TYPE_ID
                        )
                    )
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }

    @SuppressLint("Range")
    fun getPostReturnDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.isExchange = cursor.getString(cursor.getColumnIndex(KEY_IS_EXCHANGE))
                    mOrder.returnType = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_RETURN_INVOICE_TYPE
                        )
                    )
                    mOrder.invoiceType = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))


                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostReturnDetailSync(trOrderId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_HEADER + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.gross = cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                    mOrder.discount = cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                    mOrder.net = cursor.getString(cursor.getColumnIndex(KEY_NET))
                    mOrder.vat = cursor.getString(cursor.getColumnIndex(KEY_VAT))
                    mOrder.total = cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_REMARK))
                    mOrder.isExchange = cursor.getString(cursor.getColumnIndex(KEY_IS_EXCHANGE))
                    mOrder.returnType = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_RETURN_INVOICE_TYPE
                        )
                    )
                    mOrder.invoiceType = cursor.getString(cursor.getColumnIndex(KEY_FDN_No))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))

                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostSurveyDetail(): Survey {
        var mOrder = Survey()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SURVEY_POST_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Survey()
                    //only one column
                    mOrder.surveyId = cursor.getString(cursor.getColumnIndex(SURVEY_ID))
                    mOrder.uniqueId = cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostCashDeposit(): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CASH_DEPOSIT + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "cash_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CASH_NO
                            )
                        )
                    )

                    jObj.addProperty(
                        "remark", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        )
                    )
                    jObj.addProperty(
                        "deposit_amount", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_DEPOSIT_AMOUNT
                            )
                        )
                    )
                    jObj.addProperty(
                        "deposit_date", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_DEPOSIT_DATE
                            )
                        )
                    )
                    jObj.addProperty(
                        "agent_number", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_AGENT_NO
                            )
                        )
                    )
                    jObj.addProperty(
                        "agent_name",
                        cursor.getString(cursor.getColumnIndex(KEY_AGENT_NAME))
                    )
                    jObj.addProperty(
                        "registeres_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REG_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "mobile_number",
                        cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    )
                    jObj.addProperty(
                        "mobile_line", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_MOBILE_LINE
                            )
                        )
                    )
                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )
                    jObj.addProperty(
                        "branch", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BRANCH
                            )
                        )
                    )
                    jObj.addProperty(
                        "bank_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BANK
                            )
                        )
                    )
                    jObj.addProperty(
                        "deposit_type",
                        cursor.getString(cursor.getColumnIndex(KEY_DEPOSIT_TYPE))
                    )
                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )


                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )

                    jObj.addProperty(
                        "upload_receipt", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGES
                            )
                        )
                    )

                    jObj.addProperty(
                        "trip_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRIP_ID
                            )
                        )
                    )

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    @SuppressLint("Range")
    fun getPostCashDepositSync(trOrderId: String): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CASH_DEPOSIT + " WHERE " +
                        KEY_CASH_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "cash_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CASH_NO
                            )
                        )
                    )

                    jObj.addProperty(
                        "remark", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        )
                    )
                    jObj.addProperty(
                        "deposit_amount", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_DEPOSIT_AMOUNT
                            )
                        )
                    )
                    jObj.addProperty(
                        "deposit_date", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_DEPOSIT_DATE
                            )
                        )
                    )
                    jObj.addProperty(
                        "agent_number", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_AGENT_NO
                            )
                        )
                    )
                    jObj.addProperty(
                        "agent_name",
                        cursor.getString(cursor.getColumnIndex(KEY_AGENT_NAME))
                    )
                    jObj.addProperty(
                        "registeres_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_REG_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "mobile_number",
                        cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    )
                    jObj.addProperty(
                        "mobile_line", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_MOBILE_LINE
                            )
                        )
                    )
                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )
                    jObj.addProperty(
                        "branch", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BRANCH
                            )
                        )
                    )
                    jObj.addProperty(
                        "bank_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_BANK
                            )
                        )
                    )
                    jObj.addProperty(
                        "deposit_type",
                        cursor.getString(cursor.getColumnIndex(KEY_DEPOSIT_TYPE))
                    )
                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )


                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )

                    jObj.addProperty(
                        "upload_receipt", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGES
                            )
                        )
                    )

                    jObj.addProperty(
                        "trip_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRIP_ID
                            )
                        )
                    )

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    @SuppressLint("Range")
    fun getPostCustomerDetailSync(trOrderId: String): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_CODE + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "customer_code", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_revenue_stockholding", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ESTIMATED_SCALE
                            )
                        )
                    )
                    jObj.addProperty(
                        "customer_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "outlet_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "owner_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "contact_no",
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))
                    )
                    jObj.addProperty(
                        "payment_term", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        )
                    )
                    jObj.addProperty(
                        "credit_limit",
                        cursor.getString(cursor.getColumnIndex(KEY_CREDIT_LIMIT))
                    )
                    jObj.addProperty(
                        "credit_days", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        )
                    )
                    jObj.addProperty(
                        "region",
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    )
                    jObj.addProperty(
                        "sub_region", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "trading_center_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )
                    jObj.addProperty(
                        "country",
                        cursor.getString(cursor.getColumnIndex(KEY_COUNTRY_ID))
                    )

                    if (cursor.getString(cursor.getColumnIndex(KEY_CITY_ID)).isEmpty()) {
                        jObj.addProperty("city", "NA")
                    } else {
                        jObj.addProperty(
                            "city",
                            cursor.getString(cursor.getColumnIndex(KEY_CITY_ID))
                        )
                    }

                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )
                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )
                    jObj.addProperty(
                        "language",
                        cursor.getString(cursor.getColumnIndex(KEY_LANGUAGE))
                    )
                    jObj.addProperty(
                        "customer_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "tin_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        )
                    )
                    jObj.addProperty(
                        "email", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        )
                    )
                    jObj.addProperty(
                        "modify_type", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_MODFICATION_TYPE
                            )
                        )
                    )
                    Log.e(
                        "modify_type",
                        cursor.getString(cursor.getColumnIndex(KEY_MODFICATION_TYPE))
                    )
                    jObj.addProperty(
                        "customer_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "efris_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        )
                    )

                    jObj.addProperty(
                        "image", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGE1
                            )
                        )
                    )

                    jObj.addProperty(
                        "status", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_STATUS
                            )
                        )
                    )

                    jObj.addProperty(
                        "customer_sub_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        )
                    )

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    @SuppressLint("Range")
    fun getPostEdsUpdateCustomerDetailSync(trOrderId: String): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_CODE + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "customer_code", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        )
                    )
                    jObj.addProperty(
                        "estimated_revenue_stockholding", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ESTIMATED_SCALE
                            )
                        )
                    )
                    jObj.addProperty(
                        "customer_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "outlet_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "owner_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "contact_no",
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))
                    )
                    jObj.addProperty(
                        "payment_term", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        )
                    )
                    jObj.addProperty(
                        "credit_limit",
                        cursor.getString(cursor.getColumnIndex(KEY_CREDIT_LIMIT))
                    )
                    jObj.addProperty(
                        "credit_days", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        )
                    )
                    jObj.addProperty(
                        "region",
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    )
                    jObj.addProperty(
                        "sub_region", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "trading_center_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )
                    jObj.addProperty(
                        "country",
                        cursor.getString(cursor.getColumnIndex(KEY_COUNTRY_ID))
                    )

                    if (cursor.getString(cursor.getColumnIndex(KEY_CITY_ID)).isEmpty()) {
                        jObj.addProperty("city", "NA")
                    } else {
                        jObj.addProperty(
                            "city",
                            cursor.getString(cursor.getColumnIndex(KEY_CITY_ID))
                        )
                    }

                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )
                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )
                    jObj.addProperty(
                        "language",
                        cursor.getString(cursor.getColumnIndex(KEY_LANGUAGE))
                    )
                    jObj.addProperty(
                        "customer_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "tin_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        )
                    )
                    jObj.addProperty(
                        "email", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        )
                    )
                    jObj.addProperty(
                        "modify_type", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_MODFICATION_TYPE
                            )
                        )
                    )
                    Log.e(
                        "modify_type",
                        cursor.getString(cursor.getColumnIndex(KEY_MODFICATION_TYPE))
                    )
                    jObj.addProperty(
                        "customer_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "efris_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        )
                    )

                    jObj.addProperty(
                        "image", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGE1
                            )
                        )
                    )

                    jObj.addProperty(
                        "status", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_STATUS
                            )
                        )
                    )

                    jObj.addProperty(
                        "customer_sub_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "route_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "warehouse", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        )
                    )

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    @SuppressLint("Range")
    fun getPostEDSCustomerDetailSync(trOrderId: String): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EDS_CUTOMER + " WHERE " +
                        KEY_CUSTOMER_CODE + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "customer_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_revenue_stockholding", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ESTIMATED_SCALE
                            )
                        )
                    )


                    jObj.addProperty(
                        "customer_code", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        )
                    )
                    jObj.addProperty(
                        "customer_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        )
                    )

                    jObj.addProperty(
                        "owner_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_NAME
                            )
                        )
                    )

                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )

                    jObj.addProperty(
                        "tin_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        )
                    )

                    jObj.addProperty(
                        "email", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        )
                    )

                    jObj.addProperty(
                        "contact_no",
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))
                    )



                    jObj.addProperty(
                        "estimated_stock_holding_ugx", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_monthly_revenue", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_tag_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_business_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        )
                    )


                    jObj.addProperty(
                        "payment_term", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        )
                    )
                    jObj.addProperty(
                        "credit_limit",
                        cursor.getString(cursor.getColumnIndex(KEY_CREDIT_LIMIT))
                    )
                    jObj.addProperty(
                        "credit_days", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        )
                    )
                    jObj.addProperty(
                        "region",
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    )
                    jObj.addProperty(
                        "sub_region", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "trading_center_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "country",
                        cursor.getString(cursor.getColumnIndex(KEY_COUNTRY_ID))
                    )

                    if (cursor.getString(cursor.getColumnIndex(KEY_CITY_ID)).isEmpty()) {
                        jObj.addProperty("city", "NA")
                    } else {
                        jObj.addProperty(
                            "city",
                            cursor.getString(cursor.getColumnIndex(KEY_CITY_ID))
                        )
                    }

                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )
                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )
                    jObj.addProperty(
                        "language",
                        cursor.getString(cursor.getColumnIndex(KEY_LANGUAGE))
                    )



                    jObj.addProperty(
                        "customer_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "erp_customer", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        )
                    )

                    jObj.addProperty(
                        "image", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGE1
                            )
                        )
                    )


                    jObj.addProperty(
                        "customer_sub_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "EDS_customer_from", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        )
                    )

                    jObj.addProperty(
                        "route_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "warehouse", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        )
                    )


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    @SuppressLint("Range")
    fun getPostSurveyDetailSync(trOrderId: String): Survey {
        var mOrder = Survey()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SURVEY_POST_HEADER + " WHERE " +
                        SURVEY_ID + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Survey()
                    //only one column
                    mOrder.surveyId = cursor.getString(cursor.getColumnIndex(SURVEY_ID))
                    mOrder.uniqueId = cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostExpenseDetail(): Expense {
        var mOrder = Expense()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXPENSE + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Expense()
                    //only one column
                    mOrder.expenseNo = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_NO))
                    mOrder.expenseTypeId = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_EXPENSE_TYPE_ID
                        )
                    )
                    mOrder.amount = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_AMOUNT))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_COMMENT))
                    mOrder.date = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.currency = cursor.getString(cursor.getColumnIndex(KEY_CURRENCY))
                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    mOrder.image3 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE3))
                    mOrder.route = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mOrder.tripId = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostExpenseDetailSync(trOrderId: String): Expense {
        var mOrder = Expense()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXPENSE + " WHERE " +
                        KEY_EXPENSE_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Expense()
                    //only one column
                    mOrder.expenseNo = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_NO))
                    mOrder.expenseTypeId = cursor.getString(
                        cursor.getColumnIndex(
                            KEY_EXPENSE_TYPE_ID
                        )
                    )
                    mOrder.amount = cursor.getString(cursor.getColumnIndex(KEY_EXPENSE_AMOUNT))
                    mOrder.comment = cursor.getString(cursor.getColumnIndex(KEY_COMMENT))
                    mOrder.date = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.currency = cursor.getString(cursor.getColumnIndex(KEY_CURRENCY))
                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    mOrder.image3 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE3))
                    mOrder.route = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //Get complaint Items
    @SuppressLint("Range")
    fun getAllComplaintList(mCustomerCode: String): ArrayList<Complaint> {
        val arrData: ArrayList<Complaint> = ArrayList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPLAINT + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerCode)
            )
            // looping through all rows and adding to list
            try {
                if (cursor.moveToFirst()) {
                    do {
                        val mData = Complaint()
                        mData.complaintId =
                            cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ID))
                        mData.customerId =
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                        mData.category =
                            cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_ID))
                        mData.item = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        mData.categoryName = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        )
                        mData.itemName = cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME))
                        mData.title =
                            cursor.getString(cursor.getColumnIndex(KEY_FEEDBACK_TITLE))
                        mData.description =
                            cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION))
                        mData.status =
                            cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_STATUS))
                        mData.images = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))

                        arrData.add(mData)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return arrData
    }

    @SuppressLint("Range")
    fun getAllComplaintDetails(mCustomerCode: String): ArrayList<Complaint> {
        val arrData: ArrayList<Complaint> = ArrayList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPLAINT + " WHERE " +
                        KEY_COMPLAINT_ID + "=?"), arrayOf<String>(mCustomerCode)
            )
            // looping through all rows and adding to list
            try {
                if (cursor.moveToFirst()) {
                    do {
                        val mData = Complaint()
                        mData.complaintId =
                            cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ID))
                        mData.customerId =
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                        mData.category =
                            cursor.getString(cursor.getColumnIndex(KEY_CATEGORY_ID))
                        mData.item = cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        mData.categoryName = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_NAME
                            )
                        )
                        mData.itemName = cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME))
                        mData.title =
                            cursor.getString(cursor.getColumnIndex(KEY_FEEDBACK_TITLE))
                        mData.description =
                            cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION))
                        mData.status =
                            cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_STATUS))
                        mData.images = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))

                        mData.responded_name = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RESPONDED_NAME
                            )
                        )

                        mData.responded_msg = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RESPONDED_MESSAGE
                            )
                        )
                        mData.responded_date = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_RESPONDED_DATE
                            )
                        )
                        mData.complaint_type_name = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMPLAINT_TYPE_NAME
                            )
                        )


                        arrData.add(mData)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return arrData
    }

    //GET Post
    @SuppressLint("Range")
    fun getPostPlanogramDetail(): Planogram {

        var mComplain = Planogram()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PLANOGRAM_POST + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mComplain = Planogram()
                    //only one column
                    mComplain.uniqueId =
                        cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mComplain.planogramId =
                        cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_ID))
                    mComplain.name =
                        cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NAME))
                    mComplain.customer =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mComplain.validfrom =
                        cursor.getString(cursor.getColumnIndex(KEY_VALID_FROM))
                    mComplain.validto =
                        cursor.getString(cursor.getColumnIndex(KEY_VALID_TO))
                    mComplain.beforeImage =
                        cursor.getString(cursor.getColumnIndex(KEY_BEFORE_IMAGE))
                    mComplain.afterImage =
                        cursor.getString(cursor.getColumnIndex(KEY_AFTER_IMAGE))
                    mComplain.comment = cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NOTE))
                    mComplain.toolName =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_NAME))
                    mComplain.status = cursor.getString(cursor.getColumnIndex(KEY_STATUS))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }

    @SuppressLint("Range")
    fun getAssignPostTask(): TaskList {

        var mComplain = TaskList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ASSIGN_TASK_POST + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mComplain = TaskList()
                    //only one column
                    mComplain.uniuqeid =
                        cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mComplain.task_id_post =
                        cursor.getString(cursor.getColumnIndex(KEY_TASK_ID_POST))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }


    @SuppressLint("Range")
    fun getPostCompetitorDetail(): Competitior {
        var mOrder = Competitior()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPETITOR + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Competitior()
                    //only one column
                    mOrder.competitiorNo =
                        cursor.getString(cursor.getColumnIndex(KEY_COMPETITOR_NO))
                    mOrder.companyName = cursor.getString(cursor.getColumnIndex(KEY_COMPANY_NAME))
                    mOrder.brandame = cursor.getString(cursor.getColumnIndex(KEY_BRAND_NAME))
                    mOrder.itemName = cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME))
                    mOrder.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_ITEM_PRICE))
                    mOrder.promotion = cursor.getString(cursor.getColumnIndex(KEY_PROMOTION))
                    mOrder.note = cursor.getString(cursor.getColumnIndex(KEY_COMMENT))
                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    mOrder.image3 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE3))
                    mOrder.route = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostCompetitorDetailSync(trOrderId: String): Competitior {
        var mOrder = Competitior()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPETITOR + " WHERE " +
                        KEY_COMPETITOR_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Competitior()
                    //only one column
                    mOrder.competitiorNo =
                        cursor.getString(cursor.getColumnIndex(KEY_COMPETITOR_NO))
                    mOrder.companyName = cursor.getString(cursor.getColumnIndex(KEY_COMPANY_NAME))
                    mOrder.brandame = cursor.getString(cursor.getColumnIndex(KEY_BRAND_NAME))
                    mOrder.itemName = cursor.getString(cursor.getColumnIndex(KEY_ITEM_NAME))
                    mOrder.itemPrice = cursor.getString(cursor.getColumnIndex(KEY_ITEM_PRICE))
                    mOrder.promotion = cursor.getString(cursor.getColumnIndex(KEY_PROMOTION))
                    mOrder.note = cursor.getString(cursor.getColumnIndex(KEY_COMMENT))
                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    mOrder.image3 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE3))
                    mOrder.route = cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }


    @SuppressLint("Range")
    fun getPostDeliveryDetail(): DeliveryPostData {
        var mOrder = DeliveryPostData()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_POST + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = DeliveryPostData()
                    //only one column
                    mOrder.orderNo =
                        cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostDeliveryDetailSync(trOrderId: String): DeliveryPostData {
        var mOrder = DeliveryPostData()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_POST + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = DeliveryPostData()
                    //only one column
                    mOrder.orderNo =
                        cursor.getString(cursor.getColumnIndex(KEY_ORDER_NO))
                    mOrder.orderDate = cursor.getString(cursor.getColumnIndex(KEY_DATE))
                    mOrder.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mOrder.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //GET Post Distribution Items
    @SuppressLint("Range")
    fun getPostDistributionItem(mUniqueId: String): JsonArray {

        val arrItem = JsonArray()
        var mItem: JsonObject
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_STOCK_POST_ITEM + " WHERE " +
                        KEY_UNIQUE_ID + "=?"), arrayOf<String>(mUniqueId)
            )
            /*
                        contentValue.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                contentValue.put(KEY_ITEM_ID, mData.itemId)
                contentValue.put(KEY_UOM_ID, mData.uomId)
                contentValue.put(KEY_CAPACITY, mData.capacity)
                contentValue.put(KEY_SALEABLE_QTY, mData.saleable)
                contentValue.put(KEY_OUT_OF_STOCK, mData.outOfStock)
                contentValue.put(KEY_QTY, mData.toFill)
                contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
                contentValue.put(KEY_UNIQUE_ID, mUniqueId)
                contentValue.put(KEY_ROUTE_ID, mRouteId)
                contentValue.put(KEY_MARCHANT_ID, mMarchantID)*/
            try {
                if (cursor.moveToFirst()) {
                    do {
                        mItem = JsonObject()
                        mItem.addProperty(
                            "shelf_display_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_DISPLAY_TOOL_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "item_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ITEM_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "uom", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_UOM_ID
                                )
                            )
                        )

                        mItem.addProperty(
                            "seleble_qty", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_SALEABLE_QTY
                                )
                            )
                        )

                        mItem.addProperty(
                            "total_stock", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CAPACITY
                                )
                            )
                        )
                        mItem.addProperty(
                            "fill_qty", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_QTY
                                )
                            )
                        )

                        mItem.addProperty(
                            "capacity", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CAPACITY
                                )
                            )
                        )


                        var mQty = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SALEABLE_QTY
                            )
                        )

                        if (mQty.toDouble() > 0) {
                            mItem.addProperty(
                                "is_out_of_stock", "no"
                            )
                        } else {
                            mItem.addProperty(
                                "is_out_of_stock", "yes"
                            )
                        }

                        //  if (mQty.toDouble() > 0) {
                        /* if (cursor.getString(
                                 cursor.getColumnIndex(
                                     KEY_OUT_OF_STOCK
                                 )
                             ) != null
                         ) {
                             mItem.addProperty(
                                 "out_qty", cursor.getString(
                                     cursor.getColumnIndex(
                                         KEY_QTY
                                     )
                                 )
                             )
                         } else {
                             mItem.addProperty(
                                 "out_qty", cursor.getString(
                                     cursor.getColumnIndex(
                                         KEY_QTY
                                     )
                                 )
                             )
                         }*/
                        /*} else {
                            mItem.addProperty(
                                "is_out_of_stock", "1"
                            )
                        }*/
                        mItem.addProperty(
                            "visit_date", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_VISITED_DATE
                                )
                            )
                        )
                        mItem.addProperty(
                            "merchanding_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_MARCHANT_ID
                                )
                            )
                        )
                        mItem.addProperty(
                            "route_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_ROUTE_ID
                                )
                            )
                        )

                        mItem.addProperty(
                            "customer_id", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_CUSTOMER_ID
                                )
                            )
                        )

                        arrItem.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return arrItem
    }

    @SuppressLint("Range")
    fun getPostCustomerDetail(): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "customer_code", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_revenue_stockholding", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ESTIMATED_SCALE
                            )
                        )
                    )
                    jObj.addProperty(
                        "customer_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "outlet_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "owner_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_NAME
                            )
                        )
                    )
                    jObj.addProperty(
                        "contact_no",
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))
                    )
                    jObj.addProperty(
                        "payment_term", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        )
                    )
                    jObj.addProperty(
                        "credit_limit",
                        cursor.getString(cursor.getColumnIndex(KEY_CREDIT_LIMIT))
                    )
                    jObj.addProperty(
                        "credit_days", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        )
                    )
                    jObj.addProperty(
                        "region",
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    )
                    jObj.addProperty(
                        "sub_region", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "trading_center_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )
                    jObj.addProperty(
                        "country",
                        cursor.getString(cursor.getColumnIndex(KEY_COUNTRY_ID))
                    )

                    if (cursor.getString(cursor.getColumnIndex(KEY_CITY_ID)).isEmpty()) {
                        jObj.addProperty("city", "NA")
                    } else {
                        jObj.addProperty(
                            "city",
                            cursor.getString(cursor.getColumnIndex(KEY_CITY_ID))
                        )
                    }

                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )
                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )
                    jObj.addProperty(
                        "language",
                        cursor.getString(cursor.getColumnIndex(KEY_LANGUAGE))
                    )
                    jObj.addProperty(
                        "customer_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "tin_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        )
                    )
                    jObj.addProperty(
                        "email", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        )
                    )
                    jObj.addProperty(
                        "modify_type", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_MODFICATION_TYPE
                            )
                        )
                    )
                    Log.e(
                        "modify_type",
                        cursor.getString(cursor.getColumnIndex(KEY_MODFICATION_TYPE))
                    )
                    jObj.addProperty(
                        "customer_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "efris_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        )
                    )

                    jObj.addProperty(
                        "image", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGE1
                            )
                        )
                    )

                    jObj.addProperty(
                        "status", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STATUS
                            )
                        )
                    )

                    jObj.addProperty(
                        "customer_sub_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_stock_holding_ugx", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_monthly_revenue", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_tag_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_business_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        )
                    )
                    try {
                        jObj.addProperty(
                            "comments", cursor.getString(
                                cursor.getColumnIndex(
                                    KEY_COMMENT
                                )
                            )
                        )
                    } catch (e: Exception) {
                        jObj.addProperty(
                            "comments", ""
                        )
                    }

                    jObj.addProperty(
                        "outlet_manager_con_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        )
                    )

                    jObj.addProperty(
                        "customer_sub_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "customer_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "EDS_customer_from", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        )
                    )

                    jObj.addProperty(
                        "route_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "warehouse", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        )
                    )


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    //EDS Customer
    @SuppressLint("Range")
    fun getPostEDSCustomerDetail(): JsonObject {
        var jObj = JsonObject()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EDS_CUTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    jObj = JsonObject()

                    jObj.addProperty(
                        "customer_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_revenue_stockholding", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ESTIMATED_SCALE
                            )
                        )
                    )

                    jObj.addProperty(
                        "customer_code", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_CODE
                            )
                        )
                    )
                    jObj.addProperty(
                        "customer_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_NAME
                            )
                        )
                    )

                    jObj.addProperty(
                        "owner_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_NAME
                            )
                        )
                    )

                    jObj.addProperty(
                        "address",
                        cursor.getString(cursor.getColumnIndex(KEY_ADDRESS))
                    )

                    jObj.addProperty(
                        "tin_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TRN
                            )
                        )
                    )

                    jObj.addProperty(
                        "email", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_EMAIL
                            )
                        )
                    )

                    jObj.addProperty(
                        "contact_no",
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE))
                    )



                    jObj.addProperty(
                        "estimated_stock_holding_ugx", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_HOLDING
                            )
                        )
                    )

                    jObj.addProperty(
                        "estimated_monthly_revenue", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_STOCK_REVENUE
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_tag_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OUTLET_TAG
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_business_name", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_BUSINESS_NAME
                            )
                        )
                    )


                    jObj.addProperty(
                        "payment_term", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_TYPE
                            )
                        )
                    )
                    jObj.addProperty(
                        "credit_limit",
                        cursor.getString(cursor.getColumnIndex(KEY_CREDIT_LIMIT))
                    )
                    jObj.addProperty(
                        "credit_days", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CREDIT_DAYS
                            )
                        )
                    )
                    jObj.addProperty(
                        "region",
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    )
                    jObj.addProperty(
                        "sub_region", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_SUB_REGION_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "trading_center_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_TRADING_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "country",
                        cursor.getString(cursor.getColumnIndex(KEY_COUNTRY_ID))
                    )

                    if (cursor.getString(cursor.getColumnIndex(KEY_CITY_ID)).isEmpty()) {
                        jObj.addProperty("city", "NA")
                    } else {
                        jObj.addProperty(
                            "city",
                            cursor.getString(cursor.getColumnIndex(KEY_CITY_ID))
                        )
                    }

                    jObj.addProperty(
                        "latitude",
                        cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    )
                    jObj.addProperty(
                        "longitude", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_LONGITUDE
                            )
                        )
                    )
                    jObj.addProperty(
                        "language",
                        cursor.getString(cursor.getColumnIndex(KEY_LANGUAGE))
                    )



                    jObj.addProperty(
                        "customer_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CUSTOMER_ID
                            )
                        )
                    )
                    jObj.addProperty(
                        "efris_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EFRIS_TYPE
                            )
                        )
                    )

                    jObj.addProperty(
                        "image", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_IMAGE1
                            )
                        )
                    )


                    jObj.addProperty(
                        "customer_sub_category", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_CATEGORY_SUB_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "comments", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_COMMENT
                            )
                        )
                    )

                    jObj.addProperty(
                        "outlet_manager_con_no", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_OWNER_CONTACT
                            )
                        )
                    )

                    jObj.addProperty(
                        "EDS_customer_from", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_EDS_CODE
                            )
                        )
                    )

                    jObj.addProperty(
                        "route_id", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_ROUTE_ID
                            )
                        )
                    )

                    jObj.addProperty(
                        "warehouse", cursor.getString(
                            cursor.getColumnIndex(
                                KEY_WAREHOUSE_ID
                            )
                        )
                    )

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jObj
    }

    @SuppressLint("Range")
    fun getPostUnloadDetail(): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_UNLOAD_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_UNLOAD_NO))
                    mOrder.signature = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostUnloadDetailSync(trOrderId: String): Order {
        var mOrder = Order()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_UNLOAD_HEADER + " WHERE " +
                        KEY_UNLOAD_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Order()
                    //only one column
                    mOrder.orderNo = cursor.getString(cursor.getColumnIndex(KEY_UNLOAD_NO))
                    mOrder.trip_id = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.signature = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))


                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostCollectionDetail(): Collection {
        var mOrder = Collection()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COLLECTION + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Collection()
                    //only one column
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.bank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.image = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))
                    mOrder.tripId = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mOrder.longitude = cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    @SuppressLint("Range")
    fun getPostCollectionDetailSync(trOrderId: String): Collection {
        var mOrder = Collection()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COLLECTION + " WHERE " +
                        KEY_COLLECTION_NO + "=?"), arrayOf<String>(trOrderId)
            )
            try {
                if (cursor.moveToFirst()) {

                    mOrder = Collection()
                    //only one column
                    mOrder.collectionNo = cursor.getString(cursor.getColumnIndex(KEY_COLLECTION_NO))
                    mOrder.customerId = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mOrder.paidAmt = cursor.getString(cursor.getColumnIndex(KEY_PAID_AMT))
                    mOrder.chequeDate = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_DATE))
                    mOrder.chequeNo = cursor.getString(cursor.getColumnIndex(KEY_CHEQUE_NO))
                    mOrder.bank = cursor.getString(cursor.getColumnIndex(KEY_BANK))
                    mOrder.invoiceId = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_ID))
                    mOrder.collectionFrom = cursor.getString(cursor.getColumnIndex(KEY_COL_FROM))
                    mOrder.collectionType = cursor.getString(cursor.getColumnIndex(KEY_COL_TYPE))
                    mOrder.mobileName = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NAME))
                    mOrder.mobileNumber = cursor.getString(cursor.getColumnIndex(KEY_MOBILE_NUMBER))
                    mOrder.image = cursor.getString(cursor.getColumnIndex(KEY_IMAGES))
                    mOrder.tripId = cursor.getString(cursor.getColumnIndex(KEY_TRIP_ID))
                    mOrder.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mOrder.longitude = cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    //get Post Order Item
    @SuppressLint("Range")
    fun getPostLoadRequestItem(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_ITEM + " WHERE " +
                        KEY_LOAD_NO + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "base_qty",
                            cursor.getString(cursor.getColumnIndex(KEY_BASE_QTY))
                        )
                        mItem.addProperty(
                            "price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "total",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }


//    fun getPostInvoiceItems(orderNo: String): Pair<String, JsonArray>? {
//        val db = this.readableDatabase
//        try {
//            val cursor = db.rawQuery(
//                "SELECT * FROM $TABLE_INVOICE_ITEM WHERE $KEY_INVOICE_NO = ?",
//                arrayOf(orderNo)
//            )
//            try {
//                if (cursor.moveToFirst()) {
//                    val orderNumber = cursor.getString(cursor.getColumnIndex(KEY_INVOICE_NO))
//                    val items = JsonArray()
//                    do {
//                        val mItem = JsonObject()
//                        mItem.addProperty("material_code", cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID)))
//                        mItem.addProperty("uom_id", cursor.getString(cursor.getColumnIndex(KEY_UOM_ID)))
//                        mItem.addProperty("quantity", cursor.getString(cursor.getColumnIndex(KEY_QTY)))
//                        mItem.addProperty("unite_price", cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE)))
//                        mItem.addProperty("gross_total", cursor.getString(cursor.getColumnIndex(KEY_GROSS)))
//                        mItem.addProperty("discount", cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT)))
//                        mItem.addProperty("discount_id", cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID)))
//                        mItem.addProperty("vat", cursor.getString(cursor.getColumnIndex(KEY_VAT)))
//                        mItem.addProperty("net_amount", cursor.getString(cursor.getColumnIndex(KEY_NET)))
//                        mItem.addProperty("total", cursor.getString(cursor.getColumnIndex(KEY_TOTAL)))
//                        items.add(mItem)
//                    } while (cursor.moveToNext())
//                    return Pair(orderNumber, items)
//                }
//            } finally {
//                cursor.close()
//            }
//        } finally {
//            db.close()
//        }
//        return null
//    }

    @SuppressLint("Range")
    fun getAllInvoiceItems(): JsonArray {
        val list = JsonArray()

        val db = this.readableDatabase

        try {
            val cursor = db.rawQuery("SELECT * FROM $TABLE_INVOICE_ITEM", null)

            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        mItem.addProperty(
                            "material_code",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unite_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "gross_total",
                            cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                        )
                        mItem.addProperty(
                            "discount",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                        )
                        mItem.addProperty(
                            "discount_id",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                        )
                        mItem.addProperty("vat", cursor.getString(cursor.getColumnIndex(KEY_VAT)))
                        mItem.addProperty(
                            "net_amount",
                            cursor.getString(cursor.getColumnIndex(KEY_NET))
                        )
                        mItem.addProperty(
                            "total",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    //get Post Order Item
    @SuppressLint("Range")
    fun getPostInvoiceItem(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_ITEM + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_code",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unite_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "gross_total",
                            cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                        )
                        mItem.addProperty(
                            "discount",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                        )
                        mItem.addProperty(
                            "discount_id",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                        )
                        mItem.addProperty(
                            "vat",
                            cursor.getString(cursor.getColumnIndex(KEY_VAT))
                        )
                        mItem.addProperty(
                            "net_amount",
                            cursor.getString(cursor.getColumnIndex(KEY_NET))
                        )
                        mItem.addProperty(
                            "total",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    //get Post Sample Item
    @SuppressLint("Range")
    fun getPostSampleItem(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SAMPLE_ITEM + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )

                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    @SuppressLint("Range")
    fun getPostInvoiceExchangeItem(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_ITEM + " WHERE " +
                        KEY_INVOICE_NO + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unite_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "gross_total",
                            cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                        )
                        mItem.addProperty(
                            "discount",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                        )
                        mItem.addProperty(
                            "discount_id",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                        )
                        mItem.addProperty(
                            "vat",
                            cursor.getString(cursor.getColumnIndex(KEY_VAT))
                        )
                        mItem.addProperty(
                            "net_amount",
                            cursor.getString(cursor.getColumnIndex(KEY_NET))
                        )
                        mItem.addProperty(
                            "total_amount",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        mItem.addProperty(
                            "amount",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }


    @SuppressLint("Range")
    fun getPostOrderItem(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_ITEM + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unite_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "gross_total",
                            cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                        )
                        mItem.addProperty(
                            "discount",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT))
                        )
                        mItem.addProperty(
                            "discount_id",
                            cursor.getString(cursor.getColumnIndex(KEY_DISCOUNT_ID))
                        )
                        mItem.addProperty(
                            "vat",
                            cursor.getString(cursor.getColumnIndex(KEY_VAT))
                        )
                        mItem.addProperty(
                            "net_amount",
                            cursor.getString(cursor.getColumnIndex(KEY_NET))
                        )
                        mItem.addProperty(
                            "total",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    @SuppressLint("Range")
    fun getPostReturnItem(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_ITEM + " WHERE " +
                        KEY_ORDER_NO + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unite_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "gross_total",
                            cursor.getString(cursor.getColumnIndex(KEY_GROSS))
                        )
                        mItem.addProperty(
                            "return_type",
                            cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE))
                        )
                        mItem.addProperty(
                            "resion",
                            cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                        )
                        mItem.addProperty(
                            "vat",
                            cursor.getString(cursor.getColumnIndex(KEY_VAT))
                        )
                        mItem.addProperty(
                            "net_amount",
                            cursor.getString(cursor.getColumnIndex(KEY_NET))
                        )
                        mItem.addProperty(
                            "total",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        mItem.addProperty(
                            "base_qty",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    @SuppressLint("Range")
    fun getPostSurveyAnswer(orderNo: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SURVEY_POST_QUESTION + " WHERE " +
                        KEY_UNIQUE_ID + "=?"), arrayOf<String>(orderNo)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "question_id",
                            cursor.getString(cursor.getColumnIndex(QUESTION_ID))
                        )
                        mItem.addProperty(
                            "question_type",
                            getSurveyQuestionType(
                                cursor.getString(cursor.getColumnIndex(SURVEY_ID)),
                                cursor.getString(cursor.getColumnIndex(QUESTION_ID))
                            )
                        )
                        mItem.addProperty(
                            "answer",
                            cursor.getString(cursor.getColumnIndex(ANSWER_TEXT))
                        )

                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    @SuppressLint("Range")
    fun getPostUnloadItem(orderNo: String, mType: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_UNLOAD_ITEM + " WHERE " +
                        KEY_UNLOAD_NO + "=? AND " + KEY_UNLOAD_TYPE + "=?"),
                arrayOf<String>(orderNo, mType)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unit_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )
                        mItem.addProperty(
                            "total",
                            cursor.getString(cursor.getColumnIndex(KEY_TOTAL))
                        )
                        mItem.addProperty(
                            "availble_quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_APPROVE_QTY))
                        )
                        mItem.addProperty(
                            "return_type",
                            cursor.getString(cursor.getColumnIndex(KEY_RETURN_TYPE))
                        )
                        mItem.addProperty(
                            "return_reason",
                            cursor.getString(cursor.getColumnIndex(KEY_REASON_NANE))
                        )
                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    @SuppressLint("Range")
    fun getPostDamageUnloadItem(orderNo: String, mType: String): JsonArray {

        val list = JsonArray()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_UNLOAD_ITEM + " WHERE " +
                        KEY_UNLOAD_NO + "=? AND " + KEY_UNLOAD_TYPE + "=?"),
                arrayOf<String>(orderNo, mType)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val mItem = JsonObject()
                        //only one column
                        mItem.addProperty(
                            "material_id",
                            cursor.getString(cursor.getColumnIndex(KEY_ITEM_ID))
                        )
                        mItem.addProperty(
                            "uom_id",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_ID))
                        )
                        mItem.addProperty(
                            "quantity",
                            cursor.getString(cursor.getColumnIndex(KEY_QTY))
                        )
                        mItem.addProperty(
                            "unit_price",
                            cursor.getString(cursor.getColumnIndex(KEY_UOM_PRICE))
                        )


                        //you could add additional columns here..
                        list.add(mItem)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    //Update Load Request Order Post
    fun markForLoadOrderPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_LOAD_REQUEST_HEADER,
            contentValues, "$KEY_LOAD_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForLoadConnfirmPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "U")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_LOAD_REQUEST_HEADER,
            contentValues, "$KEY_LOAD_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForInvoicePost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_INVOICE_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForInvoiceDraftPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_INVOICE_DRAFT, "NO")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_INVOICE_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForDirectInvoicePost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_INVOICE_DIRECT_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Sample Request Order Post
    fun markForSamplePost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_SAMPLE_HEADER,
            contentValues, "$KEY_INVOICE_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForExchangePost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_EXCHANGE_HEADER,
            contentValues, "$KEY_EXCHANGE_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForOrderPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_ORDER_HEADER,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForReturnPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_RETURN_HEADER,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForToolPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_STOCK_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForToolExpPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_EXPIRY_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }


    fun markForToolDerPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_DER_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForPlanogramPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_PLANOGRAM_POST,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForTaskPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_ASSIGN_TASK_POST,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForCashDepositPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_CASH_DEPOSIT,
            contentValues, "$KEY_CASH_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Complaint Post
    fun markForComplaintPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_FOR_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_COMPLAINT,
            contentValues, "$KEY_COMPLAINT_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForUnloadPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_UNLOAD_HEADER,
            contentValues, "$KEY_UNLOAD_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForExpensePost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_EXPENSE,
            contentValues, "$KEY_EXPENSE_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForCompetitorPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_COMPETITOR,
            contentValues, "$KEY_COMPETITOR_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    fun markForDeliveryPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(

            TABLE_DELIVERY_POST,
            contentValues, "$KEY_ORDER_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForCustomerPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_PENDING_CUSTOMER,
            contentValues,
            "$KEY_CUSTOMER_CODE = ? AND $KEY_MODFICATION_TYPE = ?",
            arrayOf<String>(orderNo, "add")
        )

        return i
    }

    //Update Load Request Order Post
    fun markForEdsCustomerPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_EDS_CUTOMER,
            contentValues, "$KEY_CUSTOMER_CODE = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForSurveyPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_SURVEY_POST_HEADER,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //Update Load Request Order Post
    fun markForCollectionPost(orderNo: String): Int {
        val contentValues = ContentValues()
        contentValues.put(DATA_MARK_POST, "M")
        val db = this.writableDatabase
        val i = db.update(
            TABLE_COLLECTION,
            contentValues, "$KEY_COLLECTION_NO = ? ", arrayOf<String>(orderNo)
        )
        return i
    }

    //GET Post Planogram Count
    fun getPostPlanogramCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PLANOGRAM_POST + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostTaskCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ASSIGN_TASK_POST + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostLoadRequestCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostInvoiceCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }


    fun getPostDirectInvoiceCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_INVOICE_DIRECT_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostSampleCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SAMPLE_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostExchangeCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXCHANGE_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostOrderCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_ORDER_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostReturnCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_RETURN_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Complaint Count
    fun getPostComplaintCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPLAINT + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostCollectionCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COLLECTION + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostUnloadCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_UNLOAD_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Cash Count
    fun getPostCashDepositCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CASH_DEPOSIT + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post New Customer Count
    fun getPostNewCustomerCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=? AND " + KEY_MODFICATION_TYPE + "=? "),
                arrayOf<String>("M", "add")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostEditCustomerCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=? AND " + KEY_MODFICATION_TYPE + "=? "),
                arrayOf<String>("M", "edit")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //EDS CUSTOMER COUNT
    fun getPostEdsCustomerCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EDS_CUTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostLoadLCCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("U")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostExpenseCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXPENSE + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostToolCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_STOCK_POST_HEADER + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostToolExpCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXPIRY_POST_HEADER + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }


    fun getPostToolDerCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DER_POST_HEADER + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }


    //GET Post Load Count
    fun getPostCompetitiorCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_COMPETITOR + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //GET Post Load Count
    fun getPostDeliveryCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DELIVERY_POST + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostCustomerCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=? AND " + KEY_MODFICATION_TYPE + "=?"),
                arrayOf<String>("M", "Edit")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getTotalPendingCustomerCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PENDING_CUSTOMER), null
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun clearPendingCustomer() {
        val db = this.writableDatabase
        val count = getTotalPendingCustomerCount()
        if (count > 0) {
            db.execSQL("delete from $TABLE_PENDING_CUSTOMER")
        }
    }

    //Insert Visited Customer
    fun insertVisitedCustomer(mData: VisitedList, mStatus: String) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
        contentValue.put(KEY_CUSTOMER_CODE, mData.customerCode)
        contentValue.put(KEY_REGION_ID, mData.regionId)
        contentValue.put(KEY_SUB_REGION_ID, mData.subRegionId)
        contentValue.put(KEY_LATITUDE, mData.latitude)
        contentValue.put(KEY_LONGITUDE, mData.longitude)
        contentValue.put(KEY_ROUTE_ID, mData.routeId)
        contentValue.put(KEY_SALESMAIN_ID, mData.salesmanId)
        contentValue.put(KEY_CHECK_IN_TIME, mData.checkInTime)
        contentValue.put(KEY_CHECK_OUT_TIME, mData.checkOutime)
        contentValue.put(KEY_SHOP_OPEN, mData.shopOpen)
        contentValue.put(KEY_USED_PASS, mData.usedPass)
        contentValue.put(KEY_PLAN_VISITE, mData.planVisit)
        contentValue.put(KEY_OFF_VISITED_ID, mData.visitedOffId)
        contentValue.put(KEY_PLAN_ID, mData.planId)
        contentValue.put(KEY_IS_UPDATE, "0")
        contentValue.put(KEY_REASON, mData.reason)
        contentValue.put(KEY_REASON_ID, mData.reasonId)

        if (mStatus == "close") {
            contentValue.put(DATA_MARK_POST, "M")
        } else {
            contentValue.put(DATA_MARK_POST, "N")
        }

        db.insert(TABLE_VISITED_CUSTOMER, null, contentValue)
    }

    //INSERT Planogram Post
    fun insertPlanogramPost(mData: Planogram, marchant_id: String) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_UNIQUE_ID, mData.uniqueId)
        contentValue.put(KEY_PLANOGRAM_ID, mData.planogramId)
        contentValue.put(KEY_PLANOGRAM_NAME, mData.name)
        contentValue.put(KEY_CUSTOMER_ID, mData.customer)
        contentValue.put(KEY_VALID_FROM, mData.validfrom)
        contentValue.put(KEY_VALID_TO, mData.validto)
        contentValue.put(KEY_BEFORE_IMAGE, mData.beforeImage)
        contentValue.put(KEY_AFTER_IMAGE, mData.afterImage)
        contentValue.put(KEY_PLANOGRAM_NOTE, mData.comment)
        contentValue.put(KEY_DISPLAY_TOOL_NAME, mData.toolName)
        contentValue.put(KEY_STATUS, mData.status)
        contentValue.put(KEY_MARCHANT_ID, marchant_id)
        contentValue.put(DATA_MARK_FOR_POST, "M")
        db.insert(TABLE_PLANOGRAM_POST, null, contentValue)

    }

    fun insertAssignTask(mData: TaskList, marchant_id: String) {

        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_UNIQUE_ID, mData.uniuqeid)
        contentValue.put(KEY_TASK_ID_POST, mData.task_id_post)
        contentValue.put(KEY_MARCHANT_ID, marchant_id)
        contentValue.put(DATA_MARK_FOR_POST, "M")
        db.insert(TABLE_ASSIGN_TASK_POST, null, contentValue)

    }

    //INSERT InventoryPost
    fun insertDisplayPost(
        mUniqueId: String,
        arrData: ArrayList<DistributionItem>,
        mMarchantID: String,
        mRouteId: String,
        mVisitedDate: String,
        mHeadCategory: String,
        uniqExpId: String
    ) {
        val db = this.writableDatabase

        var isData: Boolean = false

        for (mData in arrData) {

            var isCHildData = false
            if (mData.actualFacing!!.isNotEmpty()) {
                val contentValue = ContentValues()
                contentValue.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
                contentValue.put(KEY_ITEM_ID, mData.itemId)
                contentValue.put(KEY_UNIQUE_ID, mUniqueId)
                contentValue.put(KEY_UOM_ID, mData.uomId)
                contentValue.put(KEY_TOTAL_FACING, mData.totalFacing)
                contentValue.put(KEY_ACTUAL_FACING, mData.actualFacing)
                contentValue.put(KEY_SCORE, mData.score)
                db.insert(TABLE_SOS_POST_ITEM, null, contentValue)
            }

            if (mData.arrExp!!.size > 0) {
                for (mExp in mData.arrExp!!) {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                    contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
                    contentValue.put(KEY_ITEM_ID, mData.itemId)
                    contentValue.put(KEY_UNIQUE_ID, mUniqueId)
                    contentValue.put(KEY_UOM_ID, mExp["UOMId"])
                    contentValue.put(KEY_QTY, mExp["Qty"])
                    contentValue.put(KEY_EXPIRY_DATE, mExp["Expiry"])
                    contentValue.put(KEY_ROUTE_ID, mRouteId)
                    contentValue.put(KEY_MARCHANT_ID, mMarchantID)
                    db.insert(TABLE_EXPIRY_POST_ITEM, null, contentValue)
                }
                val contentValue1 = ContentValues()
                contentValue1.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                contentValue1.put(KEY_CUSTOMER_ID, mData.customerId)
                contentValue1.put(KEY_UNIQUE_ID, mUniqueId)
                contentValue1.put(DATA_MARK_FOR_POST, "M")
                db.insert(TABLE_EXPIRY_POST_HEADER, null, contentValue1)
            }

            if (mData.arrDer!!.size > 0) {
                isCHildData = true
                for (mExp in mData.arrDer!!) {
                    val contentValue = ContentValues()
                    contentValue.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                    contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
                    contentValue.put(KEY_ITEM_ID, mData.itemId)
                    contentValue.put(KEY_UNIQUE_ID, mUniqueId)
                    contentValue.put(KEY_UOM_ID, mData.uomId)
                    contentValue.put(KEY_DAMAGED_QTY, mExp["Damage"])
                    contentValue.put(KEY_EXPIRY_QTY, mExp["Expiry"])
                    contentValue.put(KEY_SALEABLE_QTY, mExp["Saleble"])
                    contentValue.put(KEY_EXPIRY_DATE, mExp["DamageDate"])
                    contentValue.put(KEY_ROUTE_ID, mRouteId)
                    contentValue.put(KEY_MARCHANT_ID, mMarchantID)
                    contentValue.put(DATA_MARK_FOR_POST, "M")
                    db.insert(TABLE_DER_POST_ITEM, null, contentValue)
                }
                val contentValue1 = ContentValues()
                contentValue1.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                contentValue1.put(KEY_CUSTOMER_ID, mData.customerId)
                contentValue1.put(KEY_UNIQUE_ID, mUniqueId)
                contentValue1.put(DATA_MARK_FOR_POST, "M")
                db.insert(TABLE_DER_POST_HEADER, null, contentValue1)
            }


            if (mData.toFill!!.isNotEmpty()) {
                isData = true
                val contentValue = ContentValues()
                contentValue.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
                contentValue.put(KEY_UNIQUE_ID, mUniqueId)
                contentValue.put(KEY_OUT_OF_STOCK, mData.outOfStock)
                contentValue.put(KEY_CAPACITY, mData.capacity)
                contentValue.put(KEY_ITEM_ID, mData.itemId)
                contentValue.put(KEY_UOM_ID, mData.uomId)
                contentValue.put(KEY_SALEABLE_QTY, mData.saleable)
                contentValue.put(KEY_QTY, mData.toFill)
                contentValue.put(KEY_ROUTE_ID, mRouteId)
                contentValue.put(KEY_MARCHANT_ID, mMarchantID)
                contentValue.put(KEY_VISITED_DATE, mVisitedDate)


                db.insert(TABLE_STOCK_POST_ITEM, null, contentValue)
            } else {

                if (isCHildData) {
                    isData = true
                    val contentValue = ContentValues()
                    contentValue.put(KEY_DISPLAY_TOOL_ID, mData.distributionId)
                    contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
                    contentValue.put(KEY_UNIQUE_ID, mUniqueId)
                    contentValue.put(KEY_OUT_OF_STOCK, mData.outOfStock)
                    contentValue.put(KEY_CAPACITY, mData.capacity)
                    contentValue.put(KEY_ITEM_ID, mData.itemId)
                    contentValue.put(KEY_UOM_ID, mData.uomId)
                    contentValue.put(KEY_SALEABLE_QTY, "0")
                    contentValue.put(KEY_QTY, "0")
                    contentValue.put(KEY_ROUTE_ID, mRouteId)
                    contentValue.put(KEY_MARCHANT_ID, mMarchantID)
                    contentValue.put(KEY_VISITED_DATE, mVisitedDate)
                    db.insert(TABLE_STOCK_POST_ITEM, null, contentValue)
                }
            }

        }


        if (isData) {
            val contentValue = ContentValues()
            contentValue.put(KEY_DISPLAY_TOOL_ID, arrData[0].distributionId)
            contentValue.put(KEY_CUSTOMER_ID, arrData[0].customerId)
            contentValue.put(KEY_UNIQUE_ID, mUniqueId)
            contentValue.put(KEY_ITEM_BRAND_ID, "")
            contentValue.put(KEY_ITEM_CATEGORY_ID, "")
            contentValue.put(KEY_ITEM_MAIN_BRAND_ID, "")
            contentValue.put(KEY_ITEM_MAIN_CATEGORY_ID, mHeadCategory)
            contentValue.put(DATA_MARK_FOR_POST, "M")
            db.insert(TABLE_STOCK_POST_HEADER, null, contentValue)
        }

    }


    //GET Post
    @SuppressLint("Range")
    fun getPostDistributionDetail(): Distribution {

        var mComplain = Distribution()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_STOCK_POST_HEADER + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mComplain = Distribution()
                    //only one column
                    mComplain.uniqueId =
                        cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mComplain.distributionId =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID))
                    mComplain.customer =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }

    @SuppressLint("Range")
    fun getPostDistributionExp(): Distribution {

        var mComplain = Distribution()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_EXPIRY_POST_HEADER + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {
                    mComplain = Distribution()
                    //only one column
                    mComplain.uniqueId =
                        cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mComplain.distributionId =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID))
                    mComplain.customer =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }

    @SuppressLint("Range")
    fun getPostDistributionDer(): Distribution {

        var mComplain = Distribution()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_DER_POST_HEADER + " WHERE " +
                        DATA_MARK_FOR_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {
                    mComplain = Distribution()
                    //only one column
                    mComplain.uniqueId =
                        cursor.getString(cursor.getColumnIndex(KEY_UNIQUE_ID))
                    mComplain.distributionId =
                        cursor.getString(cursor.getColumnIndex(KEY_DISPLAY_TOOL_ID))
                    mComplain.customer =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mComplain
    }

    fun getPostVisitCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("N")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostCloseVisitCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPostUpdateVisitCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        KEY_IS_UPDATE + "=?"), arrayOf<String>("1")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //Get PlanogramDetail
    @SuppressLint("Range")
    fun getPlanogramDetail(
        mCustomerCode: String,
        mPId: String
    ): Planogram {
        var mData: Planogram? = null
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PLANOGRAM_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=? AND " + KEY_PLANOGRAM_ID + "=?"),
                arrayOf<String>(mCustomerCode, mPId)
            )
            // looping through all rows and adding to list
            try {
                if (cursor.moveToFirst()) {
                    mData = Planogram()

                    mData.customer = cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mData.planogramId =
                        cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_ID))
                    mData.name = cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NAME))
                    mData.image1 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE1))
                    mData.image2 = cursor.getString(cursor.getColumnIndex(KEY_IMAGE2))
                    /*mData.beforeImage = cursor.getString(cursor.getColumnIndex(KEY_BEFORE_IMAGE))
                    mData.afterImage =cursor.getString(cursor.getColumnIndex(KEY_AFTER_IMAGE))*/
                    /*   mData.comment = cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NOTE))*/
                    mData.comment = cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NOTE))
                    if (mData.comment == "" || mData.comment == "null" || mData.comment == null) {
                        mData.comment = getPlanogramComment(
                            cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                        )
                    }

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return mData!!
    }

    @SuppressLint("Range")
    fun getPlanogramComment(mId: String, mCustomerCode: String): String {
        var mImage = ""

        val db = this.readableDatabase

        var cursor = db.rawQuery(
            ("SELECT * FROM " +
                    TABLE_PLANOGRAM_POST + " WHERE " +
                    KEY_PLANOGRAM_ID + "=? AND " + KEY_CUSTOMER_ID + "=?"),
            arrayOf<String>(mId, mCustomerCode)
        )

        try {
            if (cursor.moveToFirst()) {
                mImage = cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NOTE))
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }

        return mImage
    }

    //Get Planogram Items
    @SuppressLint("Range")
    fun getAllPlanogramList(mCustomerCode: String): ArrayList<Planogram> {
        val arrData: ArrayList<Planogram> = ArrayList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PLANOGRAM_CUSTOMER + " WHERE " +
                        KEY_CUSTOMER_ID + "=?"), arrayOf<String>(mCustomerCode)
            )
            // looping through all rows and adding to list
            try {
                if (cursor.moveToFirst()) {
                    do {
                        val mData = Planogram()
                        mData.planogramId =
                            cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_ID))
                        mData.customer =
                            cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                        mData.name = cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_NAME))

                        mData.toolName = cursor.getString(
                            cursor.getColumnIndex(
                                KEY_DISPLAY_TOOL_NAME
                            )
                        )
                        mData.validfrom = cursor.getString(cursor.getColumnIndex(KEY_VALID_FROM))
                        mData.validto = cursor.getString(cursor.getColumnIndex(KEY_VALID_TO))
                        mData.status = cursor.getString(cursor.getColumnIndex(KEY_STATUS))
                        /*  var mImages = getPlanogramImages(
                              cursor.getString(cursor.getColumnIndex(KEY_PLANOGRAM_ID)),
                              cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID)),
                              cursor.getString(
                                  cursor.getColumnIndex(
                                      KEY_DISPLAY_TOOL_ID
                                  )
                              )
                          )
                          mData.arrImages = mImages*/
                        arrData.add(mData)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return arrData
    }

    fun getPlannedCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PLAN_CUSTOMER), null
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getOpenVisitCount(type: String): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        KEY_SHOP_OPEN + "=? GROUP BY " + KEY_CUSTOMER_ID), arrayOf<String>(type)
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getUnPlanOpenVisitCount(type: String): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        KEY_SHOP_OPEN + "=? AND " + KEY_PLAN_VISITE + "=0 GROUP BY " + KEY_CUSTOMER_ID),
                arrayOf<String>(type)
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPlanOpenVisitCount(type: String): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        KEY_SHOP_OPEN + "=? AND " + KEY_PLAN_VISITE + "=1  GROUP BY " + KEY_CUSTOMER_ID),
                arrayOf<String>(type)
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPlanCloseVisitCount(type: String): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        KEY_SHOP_OPEN + "=? AND " + KEY_PLAN_VISITE + "=1 GROUP BY " + KEY_CUSTOMER_ID),
                arrayOf<String>(type)
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }


    //GET Post Visit
    @SuppressLint("Range")
    fun getPostVisit(): VisitedList {

        var mVisited = VisitedList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("N")
            )
            try {
                if (cursor.moveToFirst()) {

                    mVisited = VisitedList()
                    //only one column


                    cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mVisited.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mVisited.longitude =
                        cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))
                    mVisited.salesmanId =
                        cursor.getString(cursor.getColumnIndex(KEY_SALESMAIN_ID))
                    mVisited.routeId =
                        cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mVisited.regionId =
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    mVisited.subRegionId =
                        cursor.getString(cursor.getColumnIndex(KEY_SUB_REGION_ID))
                    mVisited.checkOutime =
                        cursor.getString(cursor.getColumnIndex(KEY_CHECK_OUT_TIME))
                    mVisited.checkInTime =
                        cursor.getString(cursor.getColumnIndex(KEY_CHECK_IN_TIME))
                    mVisited.usedPass =
                        cursor.getString(cursor.getColumnIndex(KEY_USED_PASS))
                    mVisited.shopOpen =
                        cursor.getString(cursor.getColumnIndex(KEY_SHOP_OPEN))
                    mVisited.routeId =
                        cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mVisited.planVisit =
                        cursor.getString(cursor.getColumnIndex(KEY_PLAN_VISITE))
                    mVisited.visitedOffId =
                        cursor.getString(cursor.getColumnIndex(KEY_OFF_VISITED_ID))
                    mVisited.customerId =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mVisited.planId =
                        cursor.getString(cursor.getColumnIndex(KEY_PLAN_ID))
                    mVisited.reason =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON))
                    mVisited.reasonId =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mVisited
    }

    @SuppressLint("Range")
    fun getPostCloseVisit(): VisitedList {

        var mVisited = VisitedList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            try {
                if (cursor.moveToFirst()) {

                    mVisited = VisitedList()
                    //only one column


                    cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mVisited.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mVisited.longitude =
                        cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))
                    mVisited.salesmanId =
                        cursor.getString(cursor.getColumnIndex(KEY_SALESMAIN_ID))
                    mVisited.routeId =
                        cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mVisited.regionId =
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    mVisited.subRegionId =
                        cursor.getString(cursor.getColumnIndex(KEY_SUB_REGION_ID))
                    mVisited.checkOutime =
                        cursor.getString(cursor.getColumnIndex(KEY_CHECK_OUT_TIME))
                    mVisited.checkInTime =
                        cursor.getString(cursor.getColumnIndex(KEY_CHECK_IN_TIME))
                    mVisited.usedPass =
                        cursor.getString(cursor.getColumnIndex(KEY_USED_PASS))
                    mVisited.shopOpen =
                        cursor.getString(cursor.getColumnIndex(KEY_SHOP_OPEN))
                    mVisited.routeId =
                        cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mVisited.planVisit =
                        cursor.getString(cursor.getColumnIndex(KEY_PLAN_VISITE))
                    mVisited.visitedOffId =
                        cursor.getString(cursor.getColumnIndex(KEY_OFF_VISITED_ID))
                    mVisited.customerId =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mVisited.planId =
                        cursor.getString(cursor.getColumnIndex(KEY_PLAN_ID))
                    mVisited.reason =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON))

                    mVisited.reasonId =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mVisited
    }

    @SuppressLint("Range")
    fun getPostUpdateVisit(): VisitedList {

        var mVisited = VisitedList()
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_VISITED_CUSTOMER + " WHERE " +
                        KEY_IS_UPDATE + "=?"), arrayOf<String>("1")
            )
            try {
                if (cursor.moveToFirst()) {

                    mVisited = VisitedList()
                    //only one column


                    cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mVisited.latitude = cursor.getString(cursor.getColumnIndex(KEY_LATITUDE))
                    mVisited.longitude =
                        cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE))
                    mVisited.salesmanId =
                        cursor.getString(cursor.getColumnIndex(KEY_SALESMAIN_ID))
                    mVisited.routeId =
                        cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mVisited.regionId =
                        cursor.getString(cursor.getColumnIndex(KEY_REGION_ID))
                    mVisited.subRegionId =
                        cursor.getString(cursor.getColumnIndex(KEY_SUB_REGION_ID))
                    mVisited.checkOutime =
                        cursor.getString(cursor.getColumnIndex(KEY_CHECK_OUT_TIME))
                    mVisited.checkInTime =
                        cursor.getString(cursor.getColumnIndex(KEY_CHECK_IN_TIME))
                    mVisited.usedPass =
                        cursor.getString(cursor.getColumnIndex(KEY_USED_PASS))
                    mVisited.shopOpen =
                        cursor.getString(cursor.getColumnIndex(KEY_SHOP_OPEN))
                    mVisited.routeId =
                        cursor.getString(cursor.getColumnIndex(KEY_ROUTE_ID))
                    mVisited.planVisit =
                        cursor.getString(cursor.getColumnIndex(KEY_PLAN_VISITE))
                    mVisited.visitedOffId =
                        cursor.getString(cursor.getColumnIndex(KEY_OFF_VISITED_ID))
                    mVisited.customerId =
                        cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))
                    mVisited.planId =
                        cursor.getString(cursor.getColumnIndex(KEY_PLAN_ID))
                    mVisited.reason =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON))
                    mVisited.reasonId =
                        cursor.getString(cursor.getColumnIndex(KEY_REASON_ID))

                }
            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mVisited
    }

    @SuppressLint("Range")
    fun getLastVisitedLocation(id: String): LatLng {

        var mVisited: LatLng? = null;
        val db = this.readableDatabase
        try {


            val cursor = db.rawQuery(
                ("SELECT  * FROM " +
                        TABLE_VISITED_CUSTOMER + "   "), null
            )
            try {
                if (cursor.count > 0) {
                    if (cursor.moveToLast()) {

                        mVisited = LatLng(
                            cursor.getString(cursor.getColumnIndex(KEY_LATITUDE)).toDouble(),
                            cursor.getString(cursor.getColumnIndex(KEY_LONGITUDE)).toDouble()
                        )

                        Log.e("lastlocation", mVisited.toString());


                    }
                } else {
                    mVisited =
                        LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                }

            } finally {
                try {
                    db.close()
                } catch (ignore: Exception) {
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mVisited!!
    }


    //Update Planogram Post
    fun updatePlanogramPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_FOR_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_FOR_POST, "E")
        }
        val db = this.writableDatabase
        val i = db.update(
            TABLE_PLANOGRAM_POST,
            contentValues, "$KEY_UNIQUE_ID = ? ", arrayOf<String>(orderNo)
        )
        return i
    }


    //Update Visit Post
    fun updateVisitPost(orderNo: String, status: String, visitedId: String): Int {
        val contentValues = ContentValues()
        if (status.equals("1", ignoreCase = true)) {
            contentValues.put(DATA_MARK_POST, "Y")
        } else {
            contentValues.put(DATA_MARK_POST, "E")
        }
        contentValues.put(KEY_PLAN_ID, visitedId)
        val db = this.writableDatabase


        return db.update(
            TABLE_VISITED_CUSTOMER,
            contentValues, "$KEY_OFF_VISITED_ID = ? ", arrayOf(orderNo)
        )
    }

    //Update Visit Post
    fun updateRoutePlanPost(orderNo: String, status: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_IS_UPDATE, status)
        contentValues.put(KEY_CHECK_OUT_TIME, Utils.getCurrentTime())
        val db = this.writableDatabase
        return db.update(
            TABLE_VISITED_CUSTOMER,
            contentValues, "$KEY_OFF_VISITED_ID = ? ", arrayOf(orderNo)
        )
    }

    //Update Visit Post
    fun updateStatusReason(custId: String, status: String, reason: String): Int {
        val contentValues = ContentValues()
        contentValues.put(KEY_IS_UPDATE, status)
        contentValues.put(KEY_REASON, reason)
        val db = this.writableDatabase
        return db.update(
            TABLE_VISITED_CUSTOMER,
            contentValues, "$KEY_CUSTOMER_ID = ? ", arrayOf(custId)
        )
    }

    @SuppressLint("Range")
    fun getStatusForCustomer(orderNo: String): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $KEY_IS_UPDATE FROM $TABLE_VISITED_CUSTOMER WHERE $KEY_CUSTOMER_ID = ?",
            arrayOf(orderNo)
        )
        return if (cursor.moveToFirst()) {
            cursor.getString(cursor.getColumnIndex(KEY_IS_UPDATE))
        } else {
            null
        }
    }

    @SuppressLint("Range")
    fun getReasonsForCustomer(orderNo: String): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $KEY_REASON FROM $TABLE_VISITED_CUSTOMER WHERE $KEY_CUSTOMER_ID = ?",
            arrayOf(orderNo)
        )
        return if (cursor.moveToFirst()) {
            cursor.getString(cursor.getColumnIndex(KEY_REASON))
        } else {
            null
        }
    }

    // getting o and 1 on the basic of visited customer
    @SuppressLint("Range")
    fun getStatusForOrder(orderNo: String): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $KEY_IS_UPDATE FROM $TABLE_VISITED_CUSTOMER WHERE $KEY_OFF_VISITED_ID = ?",
            arrayOf(orderNo)
        )
        return if (cursor.moveToFirst()) {
            cursor.getString(cursor.getColumnIndex(KEY_IS_UPDATE))
        } else {
            null
        }
    }


    //Insert Visited Customer Activity
    fun insertVisitedCustomerActivity(mData: VisitedActivity) {
        val db = this.writableDatabase

        val contentValue = ContentValues()
        contentValue.put(KEY_CUSTOMER_ID, mData.customerId)
        contentValue.put(KEY_VISITED_ID, "")
        contentValue.put(KEY_START_TIME, mData.startTime)
        contentValue.put(KEY_END_TIME, mData.endTime)
        contentValue.put(KEY_ACTIVITY_ID, mData.activityId)
        contentValue.put(KEY_ACTIVITY_NAME, mData.activityName)
        contentValue.put(KEY_ACTIVITY_ACTION, mData.activityAction)
        contentValue.put(KEY_OFF_VISITED_ID, mData.visitedOffId)
        contentValue.put(DATA_MARK_FOR_POST, "N")

        db.insert(TABLE_VISITED_ACTIVITY, null, contentValue)
    }


    fun getPostSurveyCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_SURVEY_POST_HEADER + " WHERE " +
                        DATA_MARK_POST + "=?"), arrayOf<String>("M")
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getPlanCustomerTotalCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_PLAN_CUSTOMER + ""), null
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    fun getAllCustomerTotalCount(): Int {
        var orderCount = 0
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_CUSTOMER + ""), null
            )
            cursor.moveToFirst()
            orderCount = cursor.count
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return orderCount
    }

    //Get All Transaction Data
    @SuppressLint("Range")
    fun getAllTransactions(): ArrayList<Transaction> {
        val list = ArrayList<Transaction>()
        // Select All Query
        val selectQuery = "SELECT * FROM $TABLE_TRANSACTION"
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(selectQuery, null)
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val transaction = Transaction()
                        //only one column
                        transaction.tr_type = cursor.getString(cursor.getColumnIndex(TR_TYPE))
                        transaction.tr_date_time =
                            cursor.getString(cursor.getColumnIndex(TR_DATE))
                        transaction.tr_salesman_id =
                            cursor.getString(cursor.getColumnIndex(TR_SALESMAN_ID))
                        transaction.tr_customer_name =
                            cursor.getString(cursor.getColumnIndex(TR_CUSTOMER_NAME))
                        transaction.tr_customer_num =
                            cursor.getString(cursor.getColumnIndex(TR_CUSTOMER_NUM))
                        transaction.tr_collection_id =
                            cursor.getString(cursor.getColumnIndex(TR_COLLECTION_ID))
                        transaction.tr_order_id =
                            cursor.getString(cursor.getColumnIndex(TR_ORDER_ID))
                        transaction.tr_invoice_id =
                            cursor.getString(cursor.getColumnIndex(TR_INVOICE_ID))
                        transaction.tr_pyament_id =
                            cursor.getString(cursor.getColumnIndex(TR_PYAMENT_ID))
                        transaction.tr_is_posted =
                            cursor.getString(cursor.getColumnIndex(TR_IS_POSTED))
                        transaction.tr_printData =
                            cursor.getString(cursor.getColumnIndex(KEY_DATA))
                        transaction.tr_message =
                            cursor.getString(cursor.getColumnIndex(TR_MESSAGE))
                        transaction.tr_isCheck = "false"
                        //you could add additional columns here..
                        list.add(transaction)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }

    @SuppressLint("Range")
    fun getTransactionsByCustomerNum(customerNum: String): ArrayList<Transaction> {
        val list = ArrayList<Transaction>()
        // Select Query with WHERE clause
        val selectQuery = "SELECT * FROM $TABLE_TRANSACTION WHERE $TR_CUSTOMER_NUM = ?"
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(selectQuery, arrayOf(customerNum))
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val transaction = Transaction()
                        //only one column
                        transaction.tr_type = cursor.getString(cursor.getColumnIndex(TR_TYPE))
                        transaction.tr_date_time =
                            cursor.getString(cursor.getColumnIndex(TR_DATE))
                        transaction.tr_salesman_id =
                            cursor.getString(cursor.getColumnIndex(TR_SALESMAN_ID))
                        transaction.tr_customer_name =
                            cursor.getString(cursor.getColumnIndex(TR_CUSTOMER_NAME))
                        transaction.tr_customer_num =
                            cursor.getString(cursor.getColumnIndex(TR_CUSTOMER_NUM))
                        transaction.tr_collection_id =
                            cursor.getString(cursor.getColumnIndex(TR_COLLECTION_ID))
                        transaction.tr_order_id =
                            cursor.getString(cursor.getColumnIndex(TR_ORDER_ID))
                        transaction.tr_invoice_id =
                            cursor.getString(cursor.getColumnIndex(TR_INVOICE_ID))
                        transaction.tr_pyament_id =
                            cursor.getString(cursor.getColumnIndex(TR_PYAMENT_ID))
                        transaction.tr_is_posted =
                            cursor.getString(cursor.getColumnIndex(TR_IS_POSTED))
                        transaction.tr_printData =
                            cursor.getString(cursor.getColumnIndex(KEY_DATA))
                        transaction.tr_message =
                            cursor.getString(cursor.getColumnIndex(TR_MESSAGE))
                        transaction.tr_isCheck = "false"
                        //you could add additional columns here..
                        list.add(transaction)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }


    @SuppressLint("Range")
    fun getAllTransactionsodCustomer(mCustomerId: String): ArrayList<Transaction> {
        val list = ArrayList<Transaction>()

        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_TRANSACTION + " WHERE " +
                        TR_CUSTOMER_NUM + "=?"), arrayOf<String>(mCustomerId)
            )
            try {
                // looping through all rows and adding to list
                if (cursor.moveToFirst()) {
                    do {
                        val transaction = Transaction()
                        //only one column
                        transaction.tr_type = cursor.getString(cursor.getColumnIndex(TR_TYPE))
                        transaction.tr_date_time =
                            cursor.getString(cursor.getColumnIndex(TR_DATE))
                        transaction.tr_salesman_id =
                            cursor.getString(cursor.getColumnIndex(TR_SALESMAN_ID))
                        transaction.tr_customer_name =
                            cursor.getString(cursor.getColumnIndex(TR_CUSTOMER_NAME))
                        transaction.tr_customer_num =
                            cursor.getString(cursor.getColumnIndex(TR_CUSTOMER_NUM))
                        transaction.tr_collection_id =
                            cursor.getString(cursor.getColumnIndex(TR_COLLECTION_ID))
                        transaction.tr_order_id =
                            cursor.getString(cursor.getColumnIndex(TR_ORDER_ID))
                        transaction.tr_invoice_id =
                            cursor.getString(cursor.getColumnIndex(TR_INVOICE_ID))
                        transaction.tr_pyament_id =
                            cursor.getString(cursor.getColumnIndex(TR_PYAMENT_ID))
                        transaction.tr_is_posted =
                            cursor.getString(cursor.getColumnIndex(TR_IS_POSTED))
                        transaction.tr_printData =
                            cursor.getString(cursor.getColumnIndex(KEY_DATA))
                        transaction.tr_message =
                            cursor.getString(cursor.getColumnIndex(TR_MESSAGE))
                        transaction.tr_isCheck = "false"
                        //you could add additional columns here..
                        list.add(transaction)
                    } while (cursor.moveToNext())
                }
            } finally {
                try {
                    cursor.close()
                } catch (ignore: Exception) {
                }
            }
        } finally {
            try {
                db.close()
            } catch (ignore: Exception) {
            }
        }
        return list
    }


    private fun checkUnloadExist(idd: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_UNLOAD_HEADER, null,
            "$KEY_UNLOAD_NO = ?", arrayOf<String>(idd), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkSoldCustomerExist(idd: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_SOLD_CUSTOMER, null,
            "$KEY_CUSTOMER_ID = ?", arrayOf<String>(idd), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }


    fun checkOrderTimeExist(idd: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_ORDER_AMOUNT, null,
            "$KEY_START_TIME = ?", arrayOf<String>(idd), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkExpenseExist(idd: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_EXPENSE,
            null,
            "$KEY_EXPENSE_NO = ? AND $DATA_MARK_POST = ?",
            arrayOf<String>(idd, "Y"),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkCompetitorExist(idd: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_COMPETITOR,
            null,
            "$KEY_COMPETITOR_NO = ? AND $DATA_MARK_POST = ?",
            arrayOf<String>(idd, "Y"),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkDeliveryPostExist(idd: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_DELIVERY_POST,
            null,
            "$KEY_ORDER_NO = ? AND $DATA_MARK_POST = ?",
            arrayOf<String>(idd, "Y"),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkItemExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_ITEM, null,
            "$KEY_ITEM_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkDiscountExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_DISCOUNT_ITEM, null,
            "$KEY_DISCOUNT_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    public fun checkMaterialDiscountmExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_DISCOUNT_MATERIALS, null,
            "$KEY_ITEM_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkBrandExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_BRAND, null,
            "$KEY_BRAND_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkLoadExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_LOAD_REQUEST_HEADER, null,
            "$KEY_LOAD_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    public fun checkLoadNoExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_LOAD_REQUEST_HEADER, null,
            "$KEY_LOAD_NO = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    @SuppressLint("Range")
    fun getBiggestLoadNumber(): String? {

        val db = this.readableDatabase
        var biggestLoadNo: String? = null
        var biggestValue = 0L

        val cursor = db.rawQuery(
            "SELECT $KEY_LOAD_NO FROM $TABLE_LOAD_REQUEST_HEADER",
            null
        )

        try {
            if (cursor.moveToFirst()) {
                do {
                    val loadNo = cursor.getString(cursor.getColumnIndex(KEY_LOAD_NO))
                    val numberPart = loadNo.drop(2).toLong()

                    if (numberPart > biggestValue) {
                        biggestValue = numberPart
                        biggestLoadNo = loadNo
                    }
                } while (cursor.moveToNext())
            }
        } finally {
            cursor.close()
            db.close()
        }

        return biggestLoadNo
    }


    @SuppressLint("Range")
    fun getLoadStatus(mLoadNo: String): String {
        var mOrder = ""
        val db = this.readableDatabase
        try {
            val cursor = db.rawQuery(
                ("SELECT * FROM " +
                        TABLE_LOAD_REQUEST_HEADER + " WHERE " +
                        KEY_LOAD_ID + "=?"), arrayOf<String>(mLoadNo)
            )
            try {
                if (cursor.moveToFirst()) {

                    //only one column
                    mOrder = cursor.getString(cursor.getColumnIndex(KEY_STATUS))
                }
            } finally {

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mOrder
    }

    private fun checkLoadStatusExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_LOAD_REQUEST_HEADER,
            null,
            "$KEY_LOAD_NO = ? AND $KEY_LOAD_STATUS =?",
            arrayOf<String>(itemId, "Approved"),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkLoadRequestItemExist(mLoadNo: String, itemId: String, uomId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_LOAD_REQUEST_ITEM,
            null,
            "$KEY_LOAD_ID =? AND $KEY_ITEM_ID =? AND $KEY_UOM_ID =?",
            arrayOf<String>(mLoadNo, itemId, uomId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkVanStockItemExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_VAN_STOCK,
            null,
            "$KEY_ITEM_ID =?",
            arrayOf<String>(itemId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkReturnItemExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_RETURN_ITEM,
            null,
            "$KEY_ITEM_ID =?",
            arrayOf<String>(itemId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkDeliveryVanStockItemExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_DELIVERY_VAN_STOCK,
            null,
            "$KEY_ITEM_ID =?",
            arrayOf<String>(itemId),
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkCustomerExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_CUSTOMER, null,
            "$KEY_CUSTOMER_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkPendingCustomerExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_PENDING_CUSTOMER, null,
            "$KEY_CUSTOMER_CODE = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun checkPlanCustomerExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_PLAN_CUSTOMER, null,
            "$KEY_CUSTOMER_ID = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    private fun checkDeliveryExist(itemId: String): Boolean {
        val db = this.writableDatabase
        var userExist = false
        val c = db.query(
            TABLE_DELIVERY_HEADER, null,
            "$DELIVERY_NO = ?", arrayOf<String>(itemId), null, null, null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun getItemCOunt(): Boolean {
        val db = this.readableDatabase

        var userExist = false
        val c = db.query(
            TABLE_ITEM,
            null,
            null,
            null,
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun getBrandCount(): Boolean {
        val db = this.readableDatabase

        var userExist = false
        val c = db.query(
            TABLE_BRAND,
            null,
            null,
            null,
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun getCustomerCount(): Boolean {
        val db = this.readableDatabase

        var userExist = false
        val c = db.query(
            TABLE_CUSTOMER,
            null,
            null,
            null,
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun getPlanCustomerCount(): Boolean {
        val db = this.readableDatabase

        var userExist = false
        val c = db.query(
            TABLE_PLAN_CUSTOMER,
            null,
            null,
            null,
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun getReasonCount(): Boolean {
        val db = this.readableDatabase

        var userExist = false
        val c = db.query(
            TABLE_RETURN_REASON,
            null,
            null,
            null,
            null,
            null,
            null
        )
            ?: return userExist
        while (c.moveToNext()) {
            userExist = true
        }
        c.close()
        return userExist
    }

    fun clearFdnReturnList() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_RETURN_WITH_FDN_ITEM")


    }

    fun clearDeliveryList() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_DELIVERY_HEADER")
        db.execSQL("delete from $TABLE_DELIVERY_ITEM")
    }

    fun clearPendingCustomerNew() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_PENDING_CUSTOMER")
    }

    fun clearPaymentList() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_PAYMENT_COLLECTION")

    }

    fun clearGraph() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_GRAPH_DATA")
        db.execSQL("delete from $TABLE_GRAPH_HEADER")
    }

    fun clearOrderGraph() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_DATA")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_ROUTE_ORDER")
        db.execSQL("delete from $TABLE_ROUTE_LIST")
        db.execSQL("delete from $TABLE_RIGION_LIST")
    }

    fun clearRouteGraph() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_ROUTE_LIST")
    }

    fun clearOrderGraphNew() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_DATA")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_ROUTE_ORDER")
    }

    fun deleteBrandItem() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_BRAND")
    }


    fun deleteItemList() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_ITEM")
        db.execSQL("delete from $TABLE_ITEM_UOM")
    }


    fun clearGraphSales() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_ROUTE_SALES")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_GRAPH_DATA")
        db.execSQL("delete from $TABLE_ROUTE_LIST")
        db.execSQL("delete from $TABLE_RIGION_LIST")


    }

    fun clearPlanogram() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_PLANOGRAM")
        db.execSQL("delete from $TABLE_PLANOGRAM_CUSTOMER")
        db.execSQL("delete from $TABLE_PLANOGRAM_IMAGE")
    }

    fun deleteShelf() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_DISPLAY_TOOL");
        db.execSQL("delete from $TABLE_BRAND");
    }

    fun deleteComplaint() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_COMPLAINT")
    }

    fun deleteShelfItem() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_DISPLAY_TOOL_ITEM")
    }

    fun deleteMenuItem() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_MENU_NAVIGATION")
        db.execSQL("delete from $TABLE_MENU_CUSTOMER")
    }

    fun deleteCustomerItem() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_PAYMENTTERM")
        db.execSQL("delete from $TABLE_TRADING")
        db.execSQL("delete from $TABLE_LANGUAGE")
        db.execSQL("delete from $TABLE_CUATOMER_CATEGORY")
        db.execSQL("delete from $TABLE_EDS_WAREHOUSE")
        db.execSQL("delete from $TABLE_EDS_ROUTE")
        db.execSQL("delete from $TABLE_EDS_TRADING")
    }

    fun deleteCustomer() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_CUSTOMER")
    }

    fun deleteCustomerPlan() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_PLAN_CUSTOMER")
    }


    fun deletePricingItem() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_NEW_PRICE")
        db.execSQL("delete from $TABLE_NEW_PRICE_HEADER")

    }

    fun deleteDiscount() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_DISCOUNT_ITEM")
        db.execSQL("delete from $TABLE_DISCOUNT_RANGE")
        db.execSQL("delete from $TABLE_DISCOUNT_MATERIALS")


    }

    fun deleteVanItem() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_DELIVERY_VAN_STOCK")

    }

    fun deleteTrading() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_TRADING")
    }

    fun deleteComplaintType() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_COMPLAINT_TYPE")
    }

    fun deleteBankList() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_BANK")

    }

    fun deletePaymentList() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_PAYMENTTERM")

    }

    fun deleteExpenseType() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_EXPENSE_TYPE")
    }

    fun deleteLanguage() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_LANGUAGE")
    }

    fun deleteCategory() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_CUATOMER_CATEGORY")
    }

    fun deleteSubCategory() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_CUATOMER_SUB_CATEGORY")

    }

    fun deleteReturn() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_RETURN_ITEM")
    }

    fun deleteVan() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_VAN_STOCK")
    }

    fun deleteOutstanding() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_OUTSTANDING_INVOICE")
        db.execSQL("delete from $TABLE_OUTSTANDING_INVOICE_HEADER")
    }

    fun deleteBankingReport() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_BANKING_REPORT")

    }

    fun deleteCashdeposit() {
        val db = this.writableDatabase
        db.execSQL("delete from $TABLE_CASH_DEPOSIT")

    }

    fun deleteCashdeposit1(): Boolean {


        val db = this.readableDatabase

        return db.delete(
            TABLE_CASH_DEPOSIT,
            DATA_MARK_POST + "=?",
            arrayOf<String>("Y")
        ) > 0;

    }

    fun clearDatabase() {
        val db = this.writableDatabase

        db.execSQL("delete from $TABLE_EDS_INFO")
        db.execSQL("delete from $TABLE_DISCOUNT_MATERIALS")
        db.execSQL("delete from $TABLE_DISCOUNT_CUSTOMER")
        db.execSQL("delete from $TABLE_DISCOUNT_ITEM_CATEGORY")
        db.execSQL("delete from $TABLE_DISCOUNT_RANGE_CATEGORY")

        db.execSQL("delete from $TABLE_PENDING_CUSTOMER")
        db.execSQL("delete from $TABLE_EDS_CUTOMER")
        db.execSQL("delete from $TABLE_ITEM")
        db.execSQL("delete from $TABLE_ITEM_UOM")
        db.execSQL("delete from $TABLE_BRAND")
        db.execSQL("delete from $TABLE_CUSTOMER")
        db.execSQL("delete from $TABLE_PLAN_CUSTOMER")
        db.execSQL("delete from $TABLE_LOAD_REQUEST_HEADER")
        db.execSQL("delete from $TABLE_LOAD_REQUEST_ITEM")
        db.execSQL("delete from $TABLE_TRANSACTION")
        db.execSQL("delete from $TABLE_VAN_STOCK")
        db.execSQL("delete from $TABLE_DELIVERY_VAN_STOCK")
        db.execSQL("delete from $TABLE_INVOICE_HEADER")
        db.execSQL("delete from $TABLE_INVOICE_DIRECT_HEADER")
        db.execSQL("delete from $TABLE_SAMPLE_HEADER")
        db.execSQL("delete from $TABLE_SAMPLE_ITEM")
        db.execSQL("delete from $TABLE_INVOICE_ITEM")
        db.execSQL("delete from $TABLE_ORDER_HEADER")
        db.execSQL("delete from $TABLE_SOLD_CUSTOMER")
        db.execSQL("delete from $TABLE_VISITED_CUSTOMER")
        db.execSQL("delete from $TABLE_VISITED_ACTIVITY")
        db.execSQL("delete from $TABLE_ORDER_ITEM")
        db.execSQL("delete from $TABLE_RETURN_REASON")
        db.execSQL("delete from $TABLE_RETURN_HEADER")
        db.execSQL("delete from $TABLE_RETURN_ITEM")
        db.execSQL("delete from $TABLE_OUTSTANDING_INVOICE")
        db.execSQL("delete from $TABLE_OUTSTANDING_INVOICE_HEADER")
        db.execSQL("delete from $TABLE_ORDER_COUNTER")
        db.execSQL("delete from $TABLE_INVOICE_COUNTER")
        db.execSQL("delete from $TABLE_STOCK_COUNTER")
        db.execSQL("delete from $TABLE_RETURN_COUNTER")
        db.execSQL("delete from $TABLE_EXCHANGE_COUNTER")
        db.execSQL("delete from $TABLE_COLLECTION_COUNTER")
        db.execSQL("delete from $TABLE_UNLOAD_COUNTER")
        db.execSQL("delete from $TABLE_EXPENSE_COUNTER")
        db.execSQL("delete from $TABLE_CUSTOMER_COUNTER")
        db.execSQL("delete from $TABLE_COMPLAIN_COUNTER")






        db.execSQL("delete from $TABLE_COLLECTION")
        db.execSQL("delete from $TABLE_UNLOAD_HEADER")
        db.execSQL("delete from $TABLE_UNLOAD_ITEM")
        db.execSQL("delete from $TABLE_EXPENSE_TYPE")
        db.execSQL("delete from $TABLE_EXPENSE")
        db.execSQL("delete from $TABLE_SURVEY_HEADER")
        db.execSQL("delete from $TABLE_SURVEY_QUESTION")
        db.execSQL("delete from $TABLE_SURVEY_POST_HEADER")
        db.execSQL("delete from $TABLE_SURVEY_POST_QUESTION")
        db.execSQL("delete from $TABLE_DELIVERY_HEADER")
        db.execSQL("delete from $TABLE_DELIVERY_ITEM")
        db.execSQL("delete from $TABLE_DISCOUNT_ITEM")
        db.execSQL("delete from $TABLE_DISCOUNT_RANGE")
        db.execSQL("delete from $TABLE_ORDER_AMOUNT")
        db.execSQL("delete from $TABLE_BANK")
        db.execSQL("delete from $TABLE_GRAPH_DATA")
        db.execSQL("delete from $TABLE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_EXPIRY_POST_ITEM")
        db.execSQL("delete from $TABLE_EXCHANGE_HEADER")
        db.execSQL("delete from $TABLE_EXCHANGE_ITEM")
        db.execSQL("delete from $TABLE_DER_POST_ITEM")
        db.execSQL("delete from $TABLE_STOCK_POST_HEADER")
        db.execSQL("delete from $TABLE_STOCK_POST_ITEM")
        db.execSQL("delete from $TABLE_DISPLAY_TOOL_ITEM")
        db.execSQL("delete from $TABLE_DER_POST_HEADER")
        db.execSQL("delete from $TABLE_EXPIRY_POST_HEADER")
        db.execSQL("delete from $TABLE_TASK_LIST")
        db.execSQL("delete from $TABLE_TASK_LIST_DETAIL")
        db.execSQL("delete from $TABLE_PLANOGRAM")
        db.execSQL("delete from $TABLE_PLANOGRAM_CUSTOMER")
        db.execSQL("delete from $TABLE_PLANOGRAM_IMAGE")
        db.execSQL("delete from $TABLE_ASSIGN_TASK_LIST")
        db.execSQL("delete from $TABLE_ASSIGN_TASK_POST")
        db.execSQL("delete from $TABLE_ROUTE_LIST")
        db.execSQL("delete from $TABLE_SALES_ROUTE_LIST")
        db.execSQL("delete from $TABLE_ROUTE_SALES")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_HEADER")
        db.execSQL("delete from $TABLE_ROUTE_GRAPH_DATA")
        db.execSQL("delete from $TABLE_ROUTE_ORDER")
        db.execSQL("delete from $TABLE_COMPETITOR")
        db.execSQL("delete from $TABLE_DELIVERY_POST")

        db.execSQL("delete from $TABLE_PAYMENTTERM")
        db.execSQL("delete from $TABLE_TRADING")
        db.execSQL("delete from $TABLE_LANGUAGE")
        db.execSQL("delete from $TABLE_CUATOMER_CATEGORY")
        db.execSQL("delete from $TABLE_CUATOMER_SUB_CATEGORY")
        db.execSQL("delete from $TABLE_COMPLAINT")
        db.execSQL("delete from $TABLE_COMPLAINT_TYPE")

        db.execSQL("delete from $TABLE_PAYMENT_COLLECTION")

        db.execSQL("delete from $TABLE_NEW_PRICE")
        db.execSQL("delete from $TABLE_NEW_PRICE_HEADER")
        db.execSQL("delete from $TABLE_EDS_WAREHOUSE")
        db.execSQL("delete from $TABLE_EDS_ROUTE")
        db.execSQL("delete from $TABLE_EDS_TRADING")
        db.execSQL("delete from $TABLE_CASH_DEPOSIT")
        db.execSQL("delete from $TABLE_INVOICE_DRAFT_ITEM")
        db.execSQL("delete from $TABLE_INVOICE_DRAFT_HEADER")
        db.execSQL("delete from $TABLE_RETURN_WITH_FDN_ITEM")


    }
}