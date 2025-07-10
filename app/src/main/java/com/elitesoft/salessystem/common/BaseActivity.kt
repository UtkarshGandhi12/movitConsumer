package com.elitesoft.salessystem.common

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.drawerlayout.widget.DrawerLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.elitesoft.salessystem.directorRole.AdminMasterDashboardActivity
import com.elitesoft.salessystem.BuildConfig
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.*
import com.elitesoft.salessystem.activity.EDSCustomer.EDSCustomerRouteSelection
import com.elitesoft.salessystem.activity.EDSCustomer.EDSDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.CustomerDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.MaterialAnalysisActivity
import com.elitesoft.salessystem.activity.managmentDashboard.OrdersDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.RouteCoverageDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.SalesDashboardActivity
import com.elitesoft.salessystem.activity.managmentDashboard.SalesReportDashboardActivity
import com.elitesoft.salessystem.adapter.DrawarAdapter
import com.elitesoft.salessystem.common.Constants.isSecurityCodeEntered
import com.elitesoft.salessystem.databinding.ActivityBaseBinding
import com.elitesoft.salessystem.directorRole.AdminDashboardActivity
import com.elitesoft.salessystem.directorRole.AdminTransectionDashboardActivity
import com.elitesoft.salessystem.directorRole.CustomerList.CustomerListActivity
import com.elitesoft.salessystem.directorRole.DiscountList.DiscountListActivity
import com.elitesoft.salessystem.directorRole.PricingList.PricingListActivity
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionActivity
import com.elitesoft.salessystem.directorRole.RouteExpenses.RouteExpensesActivity
import com.elitesoft.salessystem.directorRole.RouteInvoice.RouteInvoiceActivity
import com.elitesoft.salessystem.directorRole.RouteOrderActivity
import com.elitesoft.salessystem.directorRole.SalesmenList.SalesmenListActivity
import com.elitesoft.salessystem.directorRole.VehicleList.VehicleListActivity
import com.elitesoft.salessystem.interfaces.DrawerItemClickListner
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.merchandiser.CompetitorInfoActivity
import com.elitesoft.salessystem.merchandiser.DataPostingActivity
import com.elitesoft.salessystem.merchandiser.JourneyPlanActivity
import com.elitesoft.salessystem.merchandiser.MechandiserDashboardActivity
import com.elitesoft.salessystem.merchandiser.SensorySurveyActivity
import com.elitesoft.salessystem.merchandiser.TaskActivity
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.MenuListNavigation
import com.elitesoft.salessystem.model.UserData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


open class BaseActivity : AbstractBaseActivity() {

    lateinit var baseBinding: ActivityBaseBinding
    lateinit var me: BaseActivity
    var db: DatabaseHandler? = null
    var alertDialog: Dialog? = null
    var mPreferenceManager: SharedPreferenceManager? = null
    internal var mDrawerAdapter: DrawarAdapter? = null
    var type = ""
    var login_type = ""
    var isNavigation = false
    var navigation_name = ""
    var arrNavigationMenu: java.util.ArrayList<MenuListNavigation> = java.util.ArrayList()
    var navigationNameList: java.util.ArrayList<MenuListNavigation> = java.util.ArrayList()
    // var navigationNameList: java.util.ArrayList<String>? = java.util.ArrayList()

    companion object {
        var userInfo: UserData? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        baseBinding = DataBindingUtil.setContentView(
            this,
            R.layout.activity_base
        )
        init()
    }

    override fun onResume() {
        super.onResume()
        if (mPreferenceManager!!.getString(AppConstants.LOGIN_TYPE) == "salesman_login") {
            if (mPreferenceManager!!.getIsLogin().toString() == "true") {
                dialogOrderSecurityCode(this@BaseActivity)
            }
        }

    }


    private fun init() {
        me = this
        mPreferenceManager = SharedPreferenceManager(this)
        /**Setup window setting*/
        /**Setup window setting */
        setToolBar(baseBinding.mToolbar)
        // baseBinding.buildversionTv.text = "Build Version Dev " + BuildConfig.VERSION_NAME
        //baseBinding.buildversionTv.text = "Build Version Prod " + BuildConfig.VERSION_NAME
        var str_name = getString(R.string.app_version_name)
        baseBinding.buildversionTv.text = str_name + " " + BuildConfig.VERSION_NAME
        hideDrawerToggle()
        try {
            type = AppConstants.ROLE
        } catch (e: java.lang.Exception) {

        }
        try {
            login_type = AppConstants.LOGIN_TYPE
        } catch (e: Exception) {
            e.toString()
        }
        db = DatabaseHandler(this)
        baseBinding.btnMap.setOnClickListener {
            startActivity(Intent(me, AllCustomerMapActivity::class.java))
        }


    }


    fun dialogOrderSecurityCode(mContext: Context?) {
        Log.e("isSecurityCodeEntered", isSecurityCodeEntered.toString())
        if (Constants.isSecurityCodeEntered) {
            return
        }
        alertDialog = null
        alertDialog = Dialog(mContext!!)
        alertDialog!!.setCancelable(false)
        alertDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
        alertDialog!!.setContentView(R.layout.dialog_security_code)
        alertDialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        var edt_code: EditText = alertDialog!!.findViewById<EditText>(R.id.edt_code)
        var btn: MaterialButton = alertDialog!!.findViewById<MaterialButton>(R.id.btn_confirm)


        btn.setOnClickListener {
            if (userInfo?.data?.security_code.equals(edt_code.text.toString())) {
                runOnUiThread {
                    alertDialog!!.dismiss()
                    alertDialog!!.cancel()
                }

            } else {
                if (mPreferenceManager!!.getString(AppConstants.LOGIN_TYPE) == "salesman_login") {
                    //  if (userInfo?.data?.login_type.equals("user_login")) {
                    runOnUiThread {
                        alertDialog!!.dismiss()
                        alertDialog!!.cancel()
                    }
                } else {
                    Toast.makeText(mContext, "Invalid security Code!", Toast.LENGTH_LONG).show()
                }
            }


            isSecurityCodeEntered = true
        }

        alertDialog!!.show()

    }

    override fun onPause() {
        super.onPause()
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        val isScreenOn: Boolean
        isScreenOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            powerManager.isInteractive
        } else {
            powerManager.isScreenOn
        }
        if (!isScreenOn) {

            isSecurityCodeEntered = false
        }
        if (alertDialog != null) {
            alertDialog!!.dismiss()
        }

    }

    fun setFullScreen() {
        try {
            supportActionBar!!.hide()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

    }

    override fun onDestroy() {
        super.onDestroy()

        if (alertDialog != null) {
            alertDialog!!.dismiss()
        }
    }

    fun setToolBar(mToolBar: Toolbar?) {
        try {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            window.setWindowAnimations(0)
            setSupportActionBar(mToolBar)
            supportActionBar!!.setHomeButtonEnabled(true)
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
            supportActionBar!!.setDisplayShowTitleEnabled(false)
            baseBinding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setToolbarTitle(title: String) {
        baseBinding.toolbarTitle.text = title
        baseBinding.mToolbar.navigationIcon!!.setColorFilter(
            resources.getColor(R.color.colorWhite),
            PorterDuff.Mode.SRC_ATOP
        )
    }

    fun showAddButton() {
        baseBinding.btnAdd.visibility = View.VISIBLE
    }

    fun hideAddButton() {
        baseBinding.btnAdd.visibility = View.GONE
    }

    fun showMapButton() {
        baseBinding.btnMap.visibility = View.VISIBLE
    }

    fun hideMapButton() {
        baseBinding.btnMap.visibility = View.GONE
    }

    fun showQRButton() {
        baseBinding.btnScanQr.visibility = View.VISIBLE
    }
    fun hideQRButton() {
        baseBinding.btnScanQr.visibility = View.GONE
    }

    fun showFilterButton() {
        baseBinding.btnFilter.visibility = View.VISIBLE
    }

    fun hideFilterButton() {
        baseBinding.btnFilter.visibility = View.GONE
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(base))
    }

    fun hideDrawerToggle() {
        baseBinding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
    }

    override fun onBackPressed() {
        Log.e("onpoweron", "backpress" + isNavigation + " " + navigation_name)
        if (!isNavigation) {
            super.onBackPressed()
        } else {
            showCloseDialog()
        }


//
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed()
        }
        return super.onOptionsItemSelected(item)
    }

    fun makeStatusBarTransparent() {
        window.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility =
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            } else {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                statusBarColor = Color.TRANSPARENT
            }
        }
    }

    /*Setup toolbar and navigation drawer*/
    protected fun setNavigationView() {
        if (mPreferenceManager!!.getUserInfo() != null) {
            if (userInfo!!.data.login_type == "salesman_login") {
                if (type == "26") {
                    //  baseBinding.name.textSize = 12f
                    baseBinding.name.text =
                        "User name: ${mPreferenceManager!!.getUserInfo()!!.data.user_first_name}"

                    //baseBinding.type.textSize = 12f
                    baseBinding.type.text =
                        "User Code: ${mPreferenceManager!!.getUserInfo()!!.data.user_code}"

                    //baseBinding.route.textSize = 12f
                    baseBinding.route.text =
                        "Company: ${mPreferenceManager!!.getUserInfo()!!.data.company_name}"

                    baseBinding.vehicle.text =
                        "Warehouse: ${mPreferenceManager!!.getUserInfo()!!.data.warehouse_name}"

                }else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                    baseBinding.name.text =
                        "${mPreferenceManager!!.getUserInfo()!!.data.salesman_name}"

                    baseBinding.type.text =
                        "Salesman Type: ${mPreferenceManager!!.getUserInfo()!!.data.salesman_type_name}"

                    baseBinding.route.visibility=View.GONE
                    baseBinding.vehicle.text=""
                    baseBinding.warehouse.text=""
                } else {
                    //set Navigation header data
                    baseBinding.name.text =
                        "${mPreferenceManager!!.getUserInfo()!!.data.salesman_name}"

                    baseBinding.type.text =
                        "Salesman Type: ${mPreferenceManager!!.getUserInfo()!!.data.salesman_type_name}"

                    if (type.equals("2")) {
                        var route_name = mPreferenceManager!!.getString(Constants.ROUTENAME)
                        baseBinding.route.text =
                            "Route: ${route_name}"
                    } else {
                        baseBinding.route.text =
                            "Route: ${mPreferenceManager!!.getUserInfo()!!.data.route_name}"
                    }

                    baseBinding.vehicle.text =
                        "Vehicle No: ${mPreferenceManager!!.getUserInfo()!!.data.vehicle_number}"

                    baseBinding.warehouse.text =
                        "Warehouse: ${mPreferenceManager!!.getUserInfo()!!.data.warehouse_name}"
                }
            } else {


                //

                Glide.with(this)
                    .load(MyApplication.BASE_URL + MyApplication.PROFILE_URL + mPreferenceManager!!.getUserInfo()!!.data.company_logo)
                    .apply(
                        RequestOptions()
                            .placeholder(R.drawable.ic_profile)
                            .centerCrop()
                            .dontAnimate()
                            .dontTransform()
                    )
                    .into(baseBinding.imgProfile)

                baseBinding.name.text =
                    "User name: ${mPreferenceManager!!.getUserInfo()!!.data.user_name}"

                baseBinding.type.text =
                    "User Code: ${mPreferenceManager!!.getUserInfo()!!.data.user_code}"

                baseBinding.route.text =
                    "Company: ${mPreferenceManager!!.getUserInfo()!!.data.company_name}"

                baseBinding.vehicle.visibility = View.GONE
            }

            try {

                if (mPreferenceManager!!.getUserInfo()!!.data.salesman_picture.isNotEmpty()) {

                    Glide.with(this)
                        .load(MyApplication.BASE_URL + MyApplication.PROFILE_URL + mPreferenceManager!!.getUserInfo()!!.data.salesman_picture)
                        .apply(
                            RequestOptions()
                                .placeholder(R.drawable.ic_profile)
                                .centerCrop()
                                .dontAnimate()
                                .dontTransform()
                        )
                        .into(baseBinding.imgProfile)
//                Glide.with(this)
//                    .load(mPreferenceManager!!.getUserInfo()!!.data.salesman_picture)
//                    .into(baseBinding.imgProfile)
                }
            } catch (e: Exception) {
                Glide.with(this)
                    .load(R.drawable.ic_profile)
                    .apply(
                        RequestOptions()
                            .placeholder(R.drawable.ic_profile)
                            .centerCrop()
                            .dontAnimate()
                            .dontTransform()
                    )
                    .into(baseBinding.imgProfile)
            }


        }



        val drawer = baseBinding.drawerLayout

        val toggle = object : ActionBarDrawerToggle(this, drawer, baseBinding.mToolbar, 0, 0) {
            override fun onDrawerOpened(drawerView: View) {
                super.onDrawerOpened(drawerView)
                Utils.hideSoftKeyboard(me)
            }
        }
        toggle.drawerArrowDrawable.color = Color.WHITE
        drawer.addDrawerListener(toggle)
        toggle.syncState()
        isNavigation = true
        supportActionBar!!.setHomeAsUpIndicator(R.drawable.ic_arrow_white)
        supportActionBar!!.setHomeAsUpIndicator(R.drawable.ic_menu_white)
        baseBinding.mToolbar.setBackgroundColor(resources.getColor(R.color.colorPrimary))
        baseBinding.toolbarTitle.setTextColor(resources.getColor(R.color.colorWhite))

        baseBinding.drawerLayout.setScrimColor(
            ContextCompat.getColor(
                me,
                android.R.color.transparent
            )
        )
        baseBinding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)

        // val listViewItems = ArrayList<DrawerItemModel>()
        arrNavigationMenu.clear()
        navigationNameList!!.clear()


        if (userInfo!!.data.login_type == "salesman_login") {
            navigationNameList = db!!.getMenuNavigation()
            for (name in navigationNameList) {
                if (arrNavigationMenu!!.isNotEmpty()) {
                    if (arrNavigationMenu.contains(name)) {

                    } else {
                        arrNavigationMenu.add(name)
                    }

                } else {
                    arrNavigationMenu.add(name)
                }
            }

        } else {
            /* var arr = arrayOf(
                 "Dashboards",
                 "Transaction",
                 "Master Data",
                 "Sales Dashboard",
                 "Order Dashboard",
                 "Route Coverage",
                 "Customer Dashboard",
                 "Performance Analysis",
                 "Material Analysis",
                 "Route Invoices",
                 "Route Order",
                 "Route Collection",
                 "Route Expenses",
                 "Customer List",
                 "Salesman List",
                 "Vehicle List",
                 "Pricing Plan",
                 "Discount",
                 "Logout"
             )*/
            var arr = arrayOf(
                "Dashboards",
                "Transaction",
                "Master Data",
                "Logout"
            )

            for (item in arr) {
                var mOrder = MenuListNavigation()
                mOrder.name = item
                arrNavigationMenu.add(mOrder)
                navigationNameList.add(mOrder)

            }
        }

        mDrawerAdapter = DrawarAdapter(this, arrNavigationMenu, object : DrawerItemClickListner {
            override fun OnDrawerItemClicked(position: Int, subposition: Int) {
                var name = arrNavigationMenu.get(position).name.toString()

                if (name == "Dashboards") {
                    if (userInfo!!.data.login_type == "salesman_login") {
                        if (type.equals("3")) {
                            startActivity(Intent(me, MechandiserDashboardActivity::class.java))
                            finish()
                        } else {
                            if (type.equals("26")) {
                                startActivity(
                                    Intent(me, AdminDashboardActivity::class.java).putExtra(
                                        "Type",
                                        "Home"
                                    )
                                )
                            } else {
                                startActivity(
                                    Intent(me, DashboardActivity::class.java).putExtra(
                                        "Type",
                                        "Home"
                                    )
                                )
                            }

                        }
                    } else {
                        startActivity(Intent(me, AdminDashboardActivity::class.java))
                        finish()
                    }
                } else if (name == "Sales Dashboard") {
                    startActivity(
                        Intent(me, SalesDashboardActivity::class.java).putExtra(
                            "Type",
                            "Home"
                        )
                    )
                } else if (name == "Order Dashboard") {
                    /* startActivity(
                         Intent(me, ManagmentOrderDashboardFragment::class.java)
                     )*/
                    startActivity(
                        Intent(me, OrdersDashboardActivity::class.java)
                    )
                    finish()
                } else if (name == "Stock Request") {
                    startActivity(Intent(me, StockRequestActivity::class.java))
                    finish()
                } else if (name == "Van Inventory") {
                    startActivity(Intent(me, VanInventoryActivity::class.java))
                    finish()

                } else if (name == "Customer") {
                    if (mPreferenceManager!!.getString(AppConstants.APP_NEW_VERSION) == BuildConfig.VERSION_NAME) {
                        if (type.equals("3")) {
                            startActivity(Intent(me, JourneyPlanActivity::class.java))
                            finish()
                        }else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals("29")) {
                            startActivity(Intent(me, EDSCustomerRouteSelection::class.java))
                            finish()
                        } else {
                            startActivity(
                                Intent(me, DashboardActivity::class.java).putExtra(
                                    "Type",
                                    "Customer"
                                )
                            )
                            finish()
                        }
                    } else {
                        Utils.displayAlert(
                            me,
                            "You Are Using Old Version Of Application"
                        )
                    }
                }else if (name == "Update Customer") {
                    startActivity(Intent(me, EDSCustomerRouteSelection::class.java))
                    finish()
                }
                else if (name == "EDS Customer") {
                    startActivity(Intent(me, EdsCustomerActivity::class.java))
                    finish()
                } else if (name == "Master Data") {
                    if (userInfo!!.data.login_type == "salesman_login") {
                        startActivity(Intent(me, MasterDataActivity::class.java))
                        finish()
                    } else {
                        startActivity(Intent(me, AdminMasterDashboardActivity::class.java))
                        finish()
                    }
                } else if (name == "Unload Stock") {
                    startActivity(Intent(me, UnloadStockActivity::class.java))
                    //  startActivity(Intent(me, MasterDataActivity::class.java))
                    finish()
                } else if (name == "Depo Supply") {
                    startActivity(Intent(me, DepoSupplyActivity::class.java))
                    finish()
                } else if (name == "Expense") {
                    startActivity(Intent(me, ExpenseListActivity::class.java))
                    finish()
                } else if (name == "Competitor Campaign") {
                    startActivity(Intent(me, CompetitorActivity::class.java))
                    finish()
                } else if (name == "Survey Evaluation") {
                    startActivity(Intent(me, SensorySurveyActivity::class.java))
                    finish()
                } else if (name == "Cash Deposit") {
                    startActivity(Intent(me, CashDepositListActivity::class.java))
                    finish()
                } else if (name == "Report") {
                    startActivity(Intent(me, DailyReportActivity::class.java))
                    finish()
                } else if (name == "Delivery List") {
                    startActivity(Intent(me, AllDeliveryListActivity::class.java))
                    finish()
                } else if (name == "Journey Plan") {
                    startActivity(Intent(me, JourneyPlanActivity::class.java))
                    finish()
                } else if (name == "Competitor Information") {
                    startActivity(Intent(me, CompetitorInfoActivity::class.java))
                    finish()
                } else if (name == "Sensory Survey") {
                    startActivity(Intent(me, SensorySurveyActivity::class.java))
                    finish()
                } else if (name == "Data Posting") {
                    startActivity(Intent(me, DataPostingActivity::class.java))
                    finish()
                } else if (name == "Product Catalog") {
                    // startActivity(Intent(me, ProductCatalogActivity::class.java))
                    finish()
                } else if (name == "Payment & Collection") {
                    startActivity(Intent(me, AllPaymentCollectionListActivity::class.java))
                    finish()
                } else if (name == "Promotion Accountability") {
                    // startActivity(Intent(me, ProductCatalogActivity::class.java))
                    finish()
                } else if (name == "tasklist") {
                    startActivity(Intent(me, TaskActivity::class.java))
                    finish()
                } else if (name == "Route Coverage") {
                    startActivity(Intent(me, RouteCoverageDashboardActivity::class.java))
                    finish()
                } else if (name == "Customer Dashboard") {
                    startActivity(Intent(me, CustomerDashboardActivity::class.java))
                    finish()
                } else if (name == "Performance Analysis") {
                    startActivity(Intent(me, SalesReportDashboardActivity::class.java))
                    finish()
                } else if (name == "Material Analysis") {
                    startActivity(Intent(me, MaterialAnalysisActivity::class.java))
                    finish()
                } else if (name == "Route Order") {
                    startActivity(Intent(me, RouteOrderActivity::class.java))
                    finish()
                } else if (name == "Route Invoices") {
                    startActivity(Intent(me, RouteInvoiceActivity::class.java))
                    finish()
                } else if (name == "Route Collection") {
                    startActivity(Intent(me, RouteCollectionActivity::class.java))
                    finish()
                } else if (name == "Route Expenses") {
                    startActivity(Intent(me, RouteExpensesActivity::class.java))
                    finish()
                } else if (name == "Customer List") {
                    startActivity(Intent(me, CustomerListActivity::class.java))
                    finish()
                } else if (name == "Salesman List") {
                    startActivity(Intent(me, SalesmenListActivity::class.java))
                    finish()
                } else if (name == "Vehicle List") {
                    startActivity(Intent(me, VehicleListActivity::class.java))
                    finish()
                } else if (name == "Pricing Plan") {
                    startActivity(Intent(me, PricingListActivity::class.java))
                    finish()
                } else if (name == "Discount") {
                    startActivity(Intent(me, DiscountListActivity::class.java))
                    finish()
                } else if (name == "Transaction") {
                    startActivity(Intent(me, AdminTransectionDashboardActivity::class.java))
                    finish()
                } else {
                    if (type.equals("25") || type.equals("1") || type.equals("26") || type.equals("2")) {
                        var allItemList: java.util.ArrayList<ItemData.Data> =
                            java.util.ArrayList()
                        allItemList = db!!.getAllVanStockSaleItem()
                        var unload_logout = "0"

                        if (allItemList.isEmpty()) {
                            try {

                                val count = db!!.getPostUnloadCount()
                                if (count > 0) {
                                    unload_logout =
                                        mPreferenceManager!!.getString(Constants.UNLOAD_LOGOUT_FLAG)!!
                                    // System.out.println("check-->" + unload_logout)
                                    if (unload_logout == "1") {
                                        logoutPopup()
                                    } else {
                                        unloadSyncAlertPopup()
                                    }

                                } else {
                                    logoutPopup()
                                }
                            } catch (e: Exception) {

                            }

                        } else {
                            if (mPreferenceManager!!.getString(Constants.IS_DAY_END) == "0") {
                                unloadAlertPopup()
                            } else {
                                try {
                                    val count = db!!.getPostUnloadCount()
                                    if (count > 0) {
                                        unload_logout =
                                            mPreferenceManager!!.getString(Constants.UNLOAD_LOGOUT_FLAG)!!
                                        if (unload_logout == "1") {
                                            logoutPopup()
                                        } else {
                                            unloadSyncAlertPopup()
                                        }
                                    } else {
                                        logoutPopup()
                                    }
                                } catch (e: Exception) {

                                }
                            }
                        }
                    } else {

                        logoutPopup()

                    }
                }
                /*  when (type) {
                      "1" -> {
                          when (position) {
                              0 -> {

                                  startActivity(
                                      Intent(me, DashboardActivity::class.java).putExtra(
                                          "Type",
                                          "Home"
                                      )
                                  )
                                  finish()
                              }

                              1 -> {
                                  startActivity(Intent(me, StockRequestActivity::class.java))
                                  finish()
                              }

                              2 -> {
                                  startActivity(Intent(me, VanInventoryActivity::class.java))
                                  finish()
                              }

                              3 -> {
                                  startActivity(
                                      Intent(me, DashboardActivity::class.java).putExtra(
                                          "Type",
                                          "Customer"
                                      )
                                  )
                                  finish()
                              }

                              4 -> {
                                  startActivity(Intent(me, UnloadStockActivity::class.java))
                                  finish()
                              }

                              5 -> {
                                  startActivity(Intent(me, DepoSupplyActivity::class.java))
                                  finish()
                              }

                              6 -> {
                                  startActivity(Intent(me, ExpenseListActivity::class.java))
                                  finish()
                              }

                              7 -> {
                                  startActivity(Intent(me, CompetitorActivity::class.java))
                                  finish()
                              }

                              9 -> {
                                  startActivity(Intent(me, CashDepositActivity::class.java))
                                  finish()
                              }

                              10 -> {
                                  startActivity(Intent(me, DailyReportActivity::class.java))
                                  finish()
                              }

                              11 -> {
                                  startActivity(Intent(me, AllDeliveryListActivity::class.java))
                                  finish()
                              }

                              12 -> {
                                  var allItemList: java.util.ArrayList<ItemData.Data> =
                                      java.util.ArrayList()
                                  allItemList = db!!.getAllVanStockSaleItem()

                                  if (allItemList.isEmpty()) {
                                      logoutPopup()
                                  } else {
                                      if (mPreferenceManager!!.getString(Constants.IS_DAY_END) == "0") {
                                          unloadAlertPopup()
                                      } else {
                                          logoutPopup()
                                      }
                                  }
                              }
                          }
                      }

                      "21" -> {
                          when (position) {
                              0 -> {
                                  startActivity(
                                      Intent(me, DashboardActivity::class.java).putExtra(
                                          "Type",
                                          "Home"
                                      )
                                  )
                                  finish()
                              }

                              1 -> {
                                  if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                                          .equals("1", ignoreCase = true)
                                  ) {
                                      startActivity(
                                          Intent(me, DashboardActivity::class.java).putExtra(
                                              "Type",
                                              "Customer"
                                          )
                                      )
                                      finish()
                                  }
                              }

                              2 -> {
                                  if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                                          .equals("1", ignoreCase = true)
                                  ) {
                                      startActivity(Intent(me, ExpenseListActivity::class.java))
                                      finish()
                                  }
                              }

  //                           3 -> {
  //                                startActivity(Intent(me, CompetitorActivity::class.java))
  //                                finish()
  //                            }
                              5 -> {
                                  if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                                          .equals("1", ignoreCase = true)
                                  ) {
                                      startActivity(Intent(me, CashDepositActivity::class.java))
                                      finish()
                                  }
                              }

                              6 -> {
                                  startActivity(Intent(me, DailyReportActivity::class.java))
                                  finish()
                              }

                              7 -> {
                                  logoutPopup()
                              }
                          }
                      }

                      "25" -> {
                          when (position) {
                              0 -> {
                                  startActivity(
                                      Intent(me, DashboardActivity::class.java).putExtra(
                                          "Type",
                                          "Home"
                                      )
                                  )
                                  finish()
                              }

                              1 -> {
                                  if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                                          .equals("1", ignoreCase = true)
                                  ) {
                                      startActivity(
                                          Intent(me, DashboardActivity::class.java).putExtra(
                                              "Type",
                                              "Customer"
                                          )
                                      )
                                      finish()
                                  }
                              }

                              2 -> {
                                  if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                                          .equals("1", ignoreCase = true)
                                  ) {
                                      startActivity(Intent(me, ExpenseListActivity::class.java))
                                      finish()
                                  }
                              }

                              5 -> {
                                  startActivity(Intent(me, CashDepositActivity::class.java))
                                  finish()
                              }

                              6 -> {
                                  startActivity(Intent(me, DailyReportActivity::class.java))
                                  finish()
                              }

                              7 -> {
                                  if (mPreferenceManager!!.getString(AppConstants.IS_STARTDAY)
                                          .equals("1", ignoreCase = true)
                                  ) {
                                      startActivity(Intent(me, AllDeliveryListActivity::class.java))
                                      finish()
                                  }
                              }

                              8 -> {
                                  logoutPopup()
                              }
                          }
                      }

                      "26" -> {
                          when (position) {
                              0 -> {
                                  startActivity(
                                      Intent(me, DashboardActivity::class.java).putExtra(
                                          "Type",
                                          "Home"
                                      )
                                  )
                                  finish()
                              }

                              1 -> {
                                  startActivity(Intent(me, StockRequestActivity::class.java))
                                  finish()
                              }

                              2 -> {
                                  startActivity(Intent(me, VanInventoryActivity::class.java))
                                  finish()
                              }

                              3 -> {
                                  startActivity(
                                      Intent(me, DashboardActivity::class.java).putExtra(
                                          "Type",
                                          "Customer"
                                      )
                                  )
                                  finish()
                              }

                              4 -> {
                                  startActivity(Intent(me, UnloadStockActivity::class.java))
                                  finish()
                              }

                              5 -> {
                                  startActivity(Intent(me, DepoSupplyActivity::class.java))
                                  finish()
                              }

                              6 -> {
                                  startActivity(Intent(me, ExpenseListActivity::class.java))
                                  finish()
                              }

                              7 -> {
                                  startActivity(Intent(me, CompetitorActivity::class.java))
                                  finish()
                              }

                              9 -> {
                                  startActivity(Intent(me, CashDepositActivity::class.java))
                                  finish()
                              }

                              10 -> {
                                  startActivity(Intent(me, DailyReportActivity::class.java))
                                  finish()
                              }

                              11 -> {
                                  startActivity(Intent(me, AllDeliveryListActivity::class.java))
                                  finish()
                              }

                              12 -> {
                                  var allItemList: java.util.ArrayList<ItemData.Data> =
                                      java.util.ArrayList()
                                  allItemList = db!!.getAllVanStockSaleItem()

                                  if (allItemList.isEmpty()) {
                                      logoutPopup()
                                  } else {
                                      if (mPreferenceManager!!.getString(Constants.IS_DAY_END) == "0") {
                                          unloadAlertPopup()
                                      } else {
                                          logoutPopup()
                                      }
                                  }
                              }
                          }
                      }

                      "3" -> {
                          when (position) {
                              0 -> {
                                  startActivity(Intent(me, MechandiserDashboardActivity::class.java))
                                  finish()
                              }

                              1 -> {
                                  startActivity(Intent(me, JourneyPlanActivity::class.java))
                                  finish()
                              }

                              2 -> {
                                  startActivity(Intent(me, CompetitorInfoActivity::class.java))
                                  finish()
                              }

                              3 -> {
                                  startActivity(Intent(me, SensorySurveyActivity::class.java))
                                  finish()
                              }

                              4 -> {
                                  startActivity(Intent(me, TaskActivity::class.java))
                                  finish()
                              }

                              5 -> {
                                  startActivity(Intent(me, DataPostingActivity::class.java))
                                  finish()
                              }

                              6 -> {
  //                                startActivity(Intent(me, ProductCatalogActivity::class.java))
                                  finish()
                              }

                              7 -> {
  //                                startActivity(Intent(me, PromotionalActivity::class.java))
  //                                finish()
                              }

                              8 -> {
                                  startActivity(Intent(me, CashDepositActivity::class.java))
                                  finish()
                              }

                              9 -> {
                                  logoutPopup()
                              }
                          }
                      }
                  }*/
            }
        })
        baseBinding.lvLeftDrawer.setAdapter(mDrawerAdapter)

    }

    private fun unloadAlertPopup() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Logout?")
        builder.setMessage("Kindly do the Unload Stock first?")
        builder.setPositiveButton(
            "Ok"
        ) { dialog, _ ->
            dialog.cancel()
        }

        builder.show()
    }

    private fun unloadSyncAlertPopup() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Logout?")
        builder.setMessage("Unload is not sync please sync or share unload to administrator.")
        builder.setPositiveButton(
            "Ok"
        ) { dialog, _ ->
            dialog.cancel()
            mPreferenceManager!!.setString(
                Constants.UNLOAD_LOGOUT_FLAG,
                "1"
            )
            startActivity(
                Intent(me, DashboardActivity::class.java).putExtra(
                    "Type",
                    "Activity Trail"
                )
            )
            finish()
        }

        builder.show()
    }

    private fun logoutPopup() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Logout?")
        builder.setMessage("Are you sure you want to logout?")
        builder.setPositiveButton(
            "Yes"
        ) { dialog, _ ->
            dialog.cancel()
            if (type.equals("2")) {
                getLogout()
            } else {
                mPreferenceManager!!.setString(
                    Constants.UNLOAD_LOGOUT_FLAG,
                    "0"
                )
                mPreferenceManager!!.mySharedPreference.edit().clear()
                mPreferenceManager!!.setIsLogin("false")
                mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")

                db!!.clearDatabase()
                db!!.deleteMenuItem()

                startActivity(Intent(this@BaseActivity, LoginActivity::class.java).apply {
                    this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })

                finish()
            }
        }
        builder.setNegativeButton(
            "No"
        ) { dialog, _ ->
            mPreferenceManager!!.setString(
                Constants.UNLOAD_LOGOUT_FLAG,
                "0"
            )
            dialog.cancel()
        }
        builder.show()
    }

    private fun getLogout() {

        Log.e("API CALL", "RReason Call")

        var mURL = MyApplication.LOGOUT_DATA + mPreferenceManager!!.getString(Constants.SALESMAN_ID)

        ApiClient.getClient(this).getLogout(mURL)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        Log.e("API CALL", "RReason res")
                        mPreferenceManager!!.mySharedPreference.edit().clear()
                        mPreferenceManager!!.setIsLogin("false")
                        mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
                        db!!.clearDatabase()
                        db!!.deleteMenuItem()

                        startActivity(Intent(this@BaseActivity, LoginActivity::class.java).apply {
                            this.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })

                        finish()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    // getExpenseTypeList()
                    mPreferenceManager!!.mySharedPreference.edit().clear()
                    mPreferenceManager!!.setIsLogin("false")
                    mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")
                    db!!.clearDatabase()
                    db!!.deleteMenuItem()

                    startActivity(Intent(this@BaseActivity, LoginActivity::class.java).apply {
                        this.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })

                    finish()
                }
            })
    }

    private fun showCloseDialog() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Close App?")
        builder.setMessage("Are you sure you want to close app?")
        builder.setPositiveButton(
            "Yes"
        ) { dialog, _ ->
            dialog.cancel()
            hideDrawerToggle()
            finish()
        }
        builder.setNegativeButton(
            "No"
        ) { dialog, _ ->
            dialog.cancel()
        }
        builder.show()
    }
}