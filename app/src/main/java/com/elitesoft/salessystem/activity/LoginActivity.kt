package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.*
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityLoginBinding
import com.elitesoft.salessystem.directorRole.AdminDashboardActivity
import com.elitesoft.salessystem.model.UserData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.PrinterHelper
import com.elitesoft.salessystem.utils.Utils
import com.karumi.dexter.BuildConfig
import com.telpo.tps550.api.util.StringUtil
import com.telpo.tps550.api.util.SystemUtil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader


class    LoginActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: ActivityLoginBinding

    var deviceType = 0
    val PRT_TAG = "com.print.service.printservice"

    private val ACTION_USB_PERMISSION = "com.elitesoft.salessystem.USB_PERMISSION"

    private val FILE_NAME = "/sdcard/tpsdk/printerVersion.txt"
    private var printerCheck = -1
    var checkDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()


    }

    private fun init() {
        setFullScreen()
        setAppInfo()


        binding.btnLogin.setOnClickListener(this)
        binding.tvForgotPwd.setOnClickListener(this)
        // binding.tvAppInfo.text = "Build Version Dev " + BuildConfig.VERSION_NAME
        // binding.tvAppInfo.text = "Build Version Prod " + BuildConfig.VERSION_NAME
       /* binding.tvAppInfo.text =
            getString(R.string.app_version_name) + " " + BuildConfig.VERSION_NAME*/
    }

    var app_version: String = ""
    fun setAppInfo() {
        var pInfo: PackageInfo? = null
        try {
            pInfo = packageManager.getPackageInfo(packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        val sb = StringBuilder()
        sb.append("Build Version ")
        sb.append(pInfo!!.versionName)
        app_version = pInfo!!.versionName
        binding.tvAppInfo.text = sb.toString()


//        versionName = pInfo!!.versionName
//        deviceName = android.os.Build.MANUFACTURER + android.os.Build.MODEL
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnLogin -> {
                if (isValid()) {
                    callLoginAPI()
                }
            }
        }
    }


    private fun isValid(): Boolean {

        if (binding.edtEmail.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Username!")
            return false
        } else if (binding.edtPassword.text.toString().trim().isEmpty()) {
            showSnackBar(this, "Please Enter Password!")
            return false
        }
        return true
    }

    private fun callLoginAPI() {

        showOnlyProgressDialog()
//SMC0001/12345
        var mURL = MyApplication.LOGIN + binding.edtEmail.text.trim()
            .toString() + "/" + binding.edtPassword.text!!.trim().toString() + "/" + app_version

        System.out.println("loginurl--> "+mURL)
//        val requestBody: MutableMap<String, String> = HashMap()
//        requestBody["username"] = binding.edtEmail.text.trim().toString()
//        requestBody["password"] = binding.edtPassword.text.trim().toString()

        ApiClient.getClient(this).getLoginAPI(mURL).enqueue(object : Callback<UserData> {
            override fun onResponse(
                call: Call<UserData>,
                response: Response<UserData>
            ) {
                Log.e("login_res", response.body().toString())
                dismissDialog()
                if (response.isSuccessful) {
//                    Log.e("login",))
                    if (response.body()!!.status == 1) {

                        userInfo = response.body()

                        Log.e("login_res", response.body().toString())
                        AppConstants.ROLE = userInfo!!.data!!.salesman_type_id.toString()
                        AppConstants.LOGIN_TYPE = userInfo!!.data!!.login_type

                        mPreferenceManager!!.setString(
                            AppConstants.LOGIN_TYPE,
                            userInfo!!.data!!.login_type
                        )

                        if (userInfo != null) {
                            mPreferenceManager!!.setUserInfo(userInfo)
                        }

                        try {
                            db!!.clearDatabase()
                            db!!.deleteMenuItem()
                        } catch (e: Exception) {
                            e.toString()
                        }

                        if (userInfo!!.data!!.login_type == "user_login") {

                            mPreferenceManager!!.setString(
                                Constants.TOKEN,
                                userInfo!!.accessToken
                            )




                            db!!.insertMenuNavigation(response.body()!!.data.permission)
                            mPreferenceManager!!.setIsLogin("true")
                            mPreferenceManager!!.setUserId(userInfo!!.data.user_id.toString())
                            mPreferenceManager!!.setString(
                                Constants.SALESMAN_ID,
                                userInfo!!.data.user_id.toString()
                            )
                            mPreferenceManager!!.setString(
                                Constants.SALESMAN_MOBILE,
                                userInfo!!.data.contact_number.toString()
                            )
                            try {
                                mPreferenceManager!!.setString(
                                    AppConstants.CUSTOMER_WISE_DISCOUNT,
                                    userInfo!!.data!!.customr_wise_discount
                                )
                            }catch (e:Exception){}

                        } else {
                            Log.e("security_code", userInfo!!.data!!.security_code)
                            Log.e("load_code", userInfo!!.data.load_from)


                            try{
                                mPreferenceManager!!.setString(
                                    AppConstants.CUSTOMER_WISE_DISCOUNT,
                                    userInfo!!.data!!.customr_wise_discount
                                )
                            }catch (e:Exception){

                            }
                            mPreferenceManager!!.setString(
                                Constants.ROUTEID,
                                userInfo!!.data.route_id
                            )
                            mPreferenceManager!!.setString(
                                Constants.CUSTOMER_TYPE,
                                userInfo!!.data.customer_type.toString()
                            )
                            mPreferenceManager!!.setString(
                                Constants.SALESMAN_TYPE_ID,
                                userInfo!!.data.salesman_type_id.toString()
                            )
                            mPreferenceManager!!.setString(
                                Constants.SALESMAN_ID,
                                userInfo!!.data.salesman_id.toString()
                            )

                            try {
                                mPreferenceManager!!.setString(
                                    Constants.FDN_INTEGRATE,
                                    userInfo!!.data.integration_activation.toString()
                                )

                                mPreferenceManager!!.setString(
                                    Constants.FDN_INTEGRATE_name,
                                    userInfo!!.data.integration_with.toString()
                                )
                            } catch (e: Exception) {

                            }

                            mPreferenceManager!!.setString(
                                Constants.COMPANY_NAME,
                                userInfo!!.data.company_name.toString()
                            )
                            try {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_NAME,
                                    userInfo!!.data.distibutor_name.toString()
                                )
                            } catch (e: Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_NAME, ""
                                )
                            }

                            try {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_CODE,
                                    userInfo!!.data.distibutor_code.toString()
                                )

                            } catch (e: Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_CODE,
                                    ""
                                )

                            }

                            try {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_TIN,
                                    userInfo!!.data.distibutor_tin.toString()
                                )
                            } catch (e: Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_TIN,
                                    ""
                                )
                            }
                            try {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_ADDRESS,
                                    userInfo!!.data.distibutor_address.toString()
                                )
                            } catch (e: java.lang.Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_ADDRESS,
                                    ""
                                )
                            }
                            try {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_PHONE,
                                    userInfo!!.data.distibutor_contact_no.toString()
                                )
                            } catch (e: Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_PHONE,
                                    ""
                                )
                            }
                            try {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_EMAIL,
                                    userInfo!!.data.distibutor_email.toString()
                                )
                            } catch (e: Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.DISTIBUTOR_EMAIL,
                                    ""
                                )
                            }


                            mPreferenceManager!!.setString(
                                Constants.C_ADDRESS,
                                userInfo!!.data.address.toString()
                            )

                            if (userInfo!!.data.company_tin_no != null) {
                                mPreferenceManager!!.setString(
                                    Constants.C_TRN,
                                    userInfo!!.data.company_tin_no.toString()
                                )
                            }

                            if (userInfo!!.data.company_email != null) {
                                mPreferenceManager!!.setString(
                                    Constants.C_EMAIL,
                                    userInfo!!.data.company_email.toString()
                                )
                            }

//                        mPreferenceManager!!.setString(
//                            Constants.SALESMAN_PROFILE,
//                            userInfo!!.data.salesman_picture
//                        )
                            mPreferenceManager!!.setString(
                                Constants.ROUTENAME,
                                userInfo!!.data.route_name
                            )
                            mPreferenceManager!!.setString(
                                Constants.WAREHOUSE_ID,
                                userInfo!!.data.warehouse_id.toString()
                            )
                            mPreferenceManager!!.setString(
                                Constants.REGIONID,
                                userInfo!!.data.region_id.toString()
                            )
                            mPreferenceManager!!.setString(
                                Constants.SUB_REGIONID,
                                userInfo!!.data.sub_region_id.toString()
                            )
                            mPreferenceManager!!.setString(
                                Constants.DISTRIBUTORID,
                                userInfo!!.data.distibutor_id.toString()
                            )
                            try {
                                mPreferenceManager!!.setString(
                                    Constants.SALESMAN_PASSWORD,
                                    userInfo!!.data.salesman_route_pass.toString()
                                )
                            } catch (e: Exception) {
                                mPreferenceManager!!.setString(
                                    Constants.SALESMAN_PASSWORD, ""
                                )
                            }
                            AppConstants.ROLE =
                                mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.toString()

                            mPreferenceManager!!.setUserId(userInfo!!.data.salesman_id)
                            mPreferenceManager!!.setIsLogin("true")
                            mPreferenceManager!!.setString(Constants.TRIPID, "")
                            mPreferenceManager!!.setString(Constants.IS_LOAD_VERIFY, "0")
                            mPreferenceManager!!.setString(Constants.IS_DATA_SYNCING, "false")

                            mPreferenceManager!!.setString(
                                Constants.CUSTOMER_FROM_LAST,
                                userInfo!!.data.customer_from
                            )
                            db!!.saveCustomerFromServer(userInfo!!.data.customer_from)
                            //load
                            mPreferenceManager!!.setString(
                                Constants.LOAD_FROM_LAST,
                                userInfo!!.data.load_from
                            )
                            db!!.saveStockFromServer(userInfo!!.data.load_from)
                          //Order
                            mPreferenceManager!!.setString(
                                Constants.ORDER_FROM_LAST,
                                userInfo!!.data.order_from
                            )
                            db!!.saveOrderFromServer(userInfo!!.data.order_from)
                            //Invoice
                            mPreferenceManager!!.setString(
                                Constants.INVOICE_FROM_LAST,
                                userInfo!!.data.invoice_from
                            )
                            db!!.saveInvoiceFromServer(userInfo!!.data.invoice_from)
                            //Complaint
                            mPreferenceManager!!.setString(
                                Constants.COMPLAINT_FROM_LAST,
                                userInfo!!.data.complaint_no
                            )
                            try {
                                db!!.saveComplainFromServer(userInfo!!.data.complaint_no)
                            }catch (e:Exception){}
                            mPreferenceManager!!.setString(
                                Constants.CURRENCY_ID,
                                userInfo!!.data.currency_id
                            )
                            mPreferenceManager!!.setString(
                                Constants.CURRENCY_NAME,
                                userInfo!!.data.currency_notation
                            )
                            //Return
                            mPreferenceManager!!.setString(
                                Constants.RETURN_FROM_LAST,
                                userInfo!!.data.return_order_from
                            )
                            db!!.saveReturnFromServer(userInfo!!.data.return_order_from)
                            //Collection
                            mPreferenceManager!!.setString(
                                Constants.COLLECTION_FROM_LAST,
                                userInfo!!.data.collection_from
                            )
                            db!!.saveCollectionFromServer(userInfo!!.data.collection_from)
                            //Exchange
                            mPreferenceManager!!.setString(
                                Constants.EXCHANGE_FROM_LAST,
                                userInfo!!.data.exchange_from
                            )
                            db!!.saveExchangeFromServer(userInfo!!.data.exchange_from)
                            //Expense
                            mPreferenceManager!!.setString(
                                Constants.EXPENSE_FROM_LAST,
                                userInfo!!.data.expense_from
                            )
                            db!!.saveExpenseFromServer(userInfo!!.data.expense_from)

                            mPreferenceManager!!.setString(
                                Constants.PRINTER_CONFIGURE,
                                userInfo!!.data.printer_configuration
                            )

                            if (userInfo!!.data.unload_from != null) {
                                mPreferenceManager!!.setString(
                                    Constants.UNLOAD_FROM_LAST,
                                    userInfo!!.data.unload_from
                                )
                                db!!.saveUnloadFromServer(userInfo!!.data.unload_from)
                            } else {
                                mPreferenceManager!!.setString(
                                    Constants.UNLOAD_FROM_LAST,
                                    "SC0001U000001"
                                )
                            }

                            mPreferenceManager!!.setString(Constants.IS_DAY_END, "0")
                            mPreferenceManager!!.setString(AppConstants.IS_STARTDAY, "0")
                            mPreferenceManager!!.setString(AppConstants.CHECK_IN, "")
                            mPreferenceManager!!.setString(AppConstants.CHECK_IN_TIME, "")
                            mPreferenceManager!!.setString(
                                AppConstants.CHECK_IN_LATITUDE,
                                ""
                            )
                            mPreferenceManager!!.setString(
                                AppConstants.CHECK_IN_LONGITUDE,
                                ""
                            )
                            db!!.insertMenuNavigation(response.body()!!.data.menu_permission)
                            db!!.insertMenuCustomer(response.body()!!.data.customer_action)
                        }
                        /*  db!!.insertMenuNavigation(response.body()!!.data.menu_permission)
                          db!!.insertMenuCustomer(response.body()!!.data.customer_action)*/


                        if (Constants.isPassReEnter) {
//                        Toast.makeText(applicationContext, "dashboard", Toast.LENGTH_SHORT).show()
                            startActivity(
                                Intent(
                                    this@LoginActivity,
                                    DashboardActivity::class.java
                                ).apply {
                                    this.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                })
                        } else {
                            if (userInfo!!.data!!.login_type == "user_login") {
                                db!!.insertMenuWarehouse(response.body()!!.data.warehouse_details)
                                startActivity(
                                    Intent(
                                        this@LoginActivity,
                                        AdminDashboardActivity::class.java
                                    )
                                )
                                /*startActivity(
                                    Intent(me, SalesDashboardActivity::class.java).putExtra(
                                        "Type",
                                        "Home"
                                    )
                                )*/
                            } else {
                                if (userInfo!!.data.salesman_type_id.equals("26")) {

                                    /* startActivity(
                                         Intent(
                                             this@LoginActivity,
                                             SalesDashboardActivity::class.java
                                         ).apply {
                                             this.flags =
                                                 Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                                         })*/
                                    startActivity(
                                        Intent(
                                            this@LoginActivity,
                                            AdminDashboardActivity::class.java
                                        ).apply {
                                            this.flags =
                                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        })
                                } else {
                                    if (userInfo!!.data.salesman_type_id.equals("2")) {
                                        db!!.insertSalesRouteList(response.body()!!.data.route_details)
                                        mPreferenceManager!!.setString(
                                            Constants.ROUTENAME,
                                            ""
                                        )
                                        mPreferenceManager!!.setString(
                                            Constants.ROUTEID,
                                            ""
                                        )
                                        startActivity(
                                            Intent(
                                                this@LoginActivity,
                                                SalesRouteSelectActivity::class.java
                                            )
                                        )

                                    } else {
                                        if (!mPreferenceManager!!.getString(Constants.LOAD_FROM_LAST)
                                                .toString()
                                                .isNullOrEmpty() && !mPreferenceManager!!.getString(
                                                Constants.INVOICE_FROM_LAST
                                            )
                                                .toString()
                                                .isNullOrEmpty() && !mPreferenceManager!!.getString(
                                                Constants.ORDER_FROM_LAST
                                            )
                                                .toString()
                                                .isNullOrEmpty() && !mPreferenceManager!!.getString(
                                                Constants.RETURN_FROM_LAST
                                            )
                                                .toString()
                                                .isNullOrEmpty() && !mPreferenceManager!!.getString(
                                                Constants.CUSTOMER_FROM_LAST
                                            )
                                                .toString()
                                                .isNullOrEmpty()
                                        ) {
                                            startActivity(
                                                Intent(
                                                    this@LoginActivity,
                                                    DownloadingActivity::class.java
                                                )
                                            )
                                        } else {
                                            mPreferenceManager!!.setIsLogin("false")
                                            Utils.displayAlert(
                                                me,
                                                "Number range is empty. Please contact your administrator."
                                            )
                                        }
                                    }
                                }

                            }

                        }


                    } else {
                        try {
                            // Utils.displayAlert(me, response.message().toString())
                            Utils.displayAlert(me, response.body()!!.message)

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                    }
                } else {
                    Log.e("login_error", response.message())
                    Utils.displayAlert(me, response.body()!!.message)
                }
            }

            override fun onFailure(call: Call<UserData>, error: Throwable) {
                dismissDialog()
                Log.e("login_ex", error.toString())
                Utils.displayAlert(
                    me,
                    "Unable to connect to the internet,\nPlease check internet Connection."
                )
            }
        })
    }

    private fun getFileContent(file_name: String): String? {
        var fileContent: String? = null
        try {
            val file = File(file_name)
            if (file.isFile && file.exists()) {
                val isr = InputStreamReader(FileInputStream(file))
                val br = BufferedReader(isr)
                var lineTxt: String? = null
                while (br.readLine().also { lineTxt = it } != null) {
                    fileContent = lineTxt
                }
                isr.close()
                br.close()
            } else {
                Log.e("TAG", "can not find file")
                file.createNewFile()
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return fileContent
    }


}