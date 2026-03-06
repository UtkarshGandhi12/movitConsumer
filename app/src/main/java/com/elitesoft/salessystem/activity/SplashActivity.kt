package com.elitesoft.salessystem.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import androidx.core.app.ActivityCompat
import com.elitesoft.salessystem.activity.managmentDashboard.SalesDashboardActivity
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivitySplashBinding
import com.elitesoft.salessystem.directorRole.AdminDashboardActivity
import com.elitesoft.salessystem.merchandiser.MechandiserDashboardActivity
import com.elitesoft.salessystem.utils.CheckPermissionUtils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class SplashActivity : BaseActivity() {

    lateinit var binding: ActivitySplashBinding

    private var DEVICE_NUMBER = "123456789"

    private val TAG = "Van Sales"
    private val LICENSE_DIR_NAME = "license"
    private val LICENSE_FILE_NAME = "efris_license.lic"

    var PERMISSION_ALL = 1
    var PERMISSIONS = arrayOf(
        Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_NETWORK_STATE,
        Manifest.permission.USE_FINGERPRINT, Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_PRIVILEGED
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )



        init()
    }

    private fun init() {
        setFullScreen()

        if (!CheckPermissionUtils.hasPermissions(this, *PERMISSIONS)) {
            ActivityCompat.requestPermissions(this, PERMISSIONS, PERMISSION_ALL)
        } else {
            //throw RuntimeException("Test Crash"); // Force a crash
            Handler().postDelayed({

                if (mPreferenceManager!!.getIsLogin() != null) {
                    if (mPreferenceManager!!.getIsLogin().toString() == "true") {
                        Constants.isSecurityCodeEntered = false
                        userInfo = mPreferenceManager!!.getUserInfo()
                        AppConstants.ROLE =
                            mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.toString()
                        checkPermission()
                        if (userInfo!!.data.login_type.equals("user_login")) {
                            /* startActivity(Intent(this, AdminDashboardActivity::class.java))
                             finish()*/
                            startActivity(
                                Intent(me, AdminDashboardActivity::class.java).putExtra(
                                    "Type",
                                    "Home"
                                )
                            )
                            finish()
                        } else {
                            if (userInfo!!.data.salesman_type_id.equals("3")) {
                                startActivity(
                                    Intent(
                                        this,
                                        MechandiserDashboardActivity::class.java
                                    )
                                )

                            } else if (userInfo!!.data.salesman_type_id.equals("26")) {
                                startActivity(Intent(this, SalesDashboardActivity::class.java))

                            } else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals(
                                    "29"
                                )
                            ) {
                                startActivity(
                                    Intent(
                                        this,
                                        EdsCustomerActivity::class.java
                                    )
                                )
                            } else {
                                startActivity(Intent(this, DashboardActivity::class.java))
                            }
                        }

                    } else {
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                } else {
                    startActivity(Intent(this, LoginActivity::class.java))
                }
                finish()
            }, 4000)
        }

    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1) {
            if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Handler().postDelayed({

                    if (mPreferenceManager!!.getIsLogin() != null) {
                        if (mPreferenceManager!!.getIsLogin().toString() == "true") {
                            Constants.isSecurityCodeEntered = false
                            userInfo = mPreferenceManager!!.getUserInfo()
                            AppConstants.ROLE =
                                mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.toString()
                            checkPermission()
                            if (userInfo!!.data.login_type.equals("user_login")) {
                                /*  startActivity(Intent(this, AdminDashboardActivity::class.java))
                                  finish()*/
                                startActivity(
                                    Intent(me, AdminDashboardActivity::class.java).putExtra(
                                        "Type",
                                        "Home"
                                    )
                                )
                                finish()
                            } else {
                                if (userInfo!!.data.salesman_type_id.equals("3")) {
                                    startActivity(
                                        Intent(
                                            this,
                                            MechandiserDashboardActivity::class.java
                                        )
                                    )

                                } else if (userInfo!!.data.salesman_type_id.equals("26")) {
                                    startActivity(Intent(this, SalesDashboardActivity::class.java))

                                } else if (mPreferenceManager!!.getUserInfo()!!.data.salesman_type_id.equals(
                                        "29"
                                    )
                                ) {
                                    startActivity(
                                        Intent(
                                            this,
                                            EdsCustomerActivity::class.java
                                        )
                                    )
                                } else {
                                    startActivity(Intent(this, DashboardActivity::class.java))
                                }
                            }
                            //
                        } else {
                            startActivity(Intent(this, LoginActivity::class.java))
                        }
                    } else {
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                    finish()
                }, 4000)
            } else {
                Log.e("value", "Permission Denied, You cannot use application.")
            }
        }
    }


    /**
     * 申请SD卡的写权限
     */
    open fun checkPermission() {
        var hasSDPermmission = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val writePermission = checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            if (writePermission != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this@SplashActivity,
                    arrayOf<String>(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    100
                )
            } else {
                hasSDPermmission = true
            }
        } else {
            //android 6.0以下默认已经授予了sd卡权限
            hasSDPermmission = true
        }
        if (hasSDPermmission) {
            try {
                copyLicense()
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }
        Log.v(
            TAG,
            "android version: " + Build.VERSION.SDK_INT + ", hasSDPermmission = " + hasSDPermmission
        )
    }

    /**
     * 当apk包中的配置项targetSdkVersion大于28以后，已经不能随意往sdcard根目录下写文件了，只允许在sdcard的固定目录下写文件，这个固定目录可以
     * 通过Context.getExternalFilesDir()方法获取，得到的目录是"/storage/emulated/0/Android/data/应用程序包名/files"，
     * 另外"/storage/emulated/0"目录其实就是"/sdcard"目录，所以下面的操作就是将license文件写入这个目录下，只有在这个目录下SO库才能读取到
     * "/storage/emulated/0/Android/data/com.example.sodemo/files/license/efris_license.lic"
     * 这个目录中的"com.example.sodemo"就是我们这个程序的包名
     */
    @Throws(IOException::class)
    open fun copyLicense() {
        val licenseDir: File? =
            this@SplashActivity.getExternalFilesDir(LICENSE_DIR_NAME)
        val outFileName = File(licenseDir!!.absolutePath + "/" + LICENSE_FILE_NAME)
        if (outFileName.exists()) {
            //outFileName.delete();
            Log.d(TAG, "license file exists!")
            return
        }
        val myOutput: OutputStream = FileOutputStream(outFileName)
        val myInput: InputStream = this.getAssets().open(LICENSE_FILE_NAME)
        val buffer = ByteArray(1024)
        var length: Int
        while (myInput.read(buffer).also { length = it } > 0) {
            myOutput.write(buffer, 0, length)
        }
        Log.d(TAG, "copy license done " + outFileName.absoluteFile)
        myOutput.flush()
        myOutput.close()
        myInput.close()


    }
}