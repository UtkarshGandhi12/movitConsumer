package com.elitesoft.salessystem.utils

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.TypedArray
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.location.Location
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Looper
import android.provider.MediaStore
import android.text.format.DateUtils
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.interfaces.OnSearchableDialog
import com.elitesoft.salessystem.sync.BackgroundJobLower
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.UnsupportedEncodingException
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.URLDecoder
import java.text.DecimalFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


object Utils {

    var TYPE_WIFI = 1
    var TYPE_MOBILE = 2
    var TYPE_NOT_CONNECTED = 0
    private var mDialog: Dialog? = null

    fun hideSoftKeyboard(me: Activity) {
        if (me.currentFocus != null) {
            val inputMethodManager =
                me.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(me.currentFocus!!.windowToken, 0)
        }
    }

    fun getWeekNumberOfMonth(): String {
        return Calendar.getInstance().get(Calendar.WEEK_OF_MONTH).toString()
    }

    fun getConnectivityStatus(context: Context): Int {
        val cm = context
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = cm.activeNetworkInfo
        if (null != activeNetwork) {
            if (activeNetwork.type == ConnectivityManager.TYPE_WIFI) return TYPE_WIFI
            if (activeNetwork.type == ConnectivityManager.TYPE_MOBILE) return TYPE_MOBILE
        }
        return TYPE_NOT_CONNECTED
    }

    fun getConnectivityStatusString(context: Context?): String? {
        val conn: Int = getConnectivityStatus(context!!)
        var status: String? = null
        if (conn == NetworkUtil.TYPE_WIFI) {
            status = Constants.WIFI_CONNECTED
        } else if (conn == NetworkUtil.TYPE_MOBILE) {
            status = Constants.MOBILE_DATA_CONNECTED
        } else if (conn == NetworkUtil.TYPE_NOT_CONNECTED) {
            status = Constants.NO_CONNECTION
        }
        return status
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo
        return activeNetworkInfo != null && activeNetworkInfo.isConnected
    }

    fun getUOMQty(mUPC: String, mQty: String): String {
        var mAvailQty = "0"

        var mAqty = ((mQty.toDouble()) / (mUPC.toDouble())).toString()
        System.out.println("check qtyinside-->"+mUPC+"qty-->"+mQty)
        mAvailQty = getFormateQty(mAqty)

        return mAvailQty

    }

    fun getUOMQtyReturn(mUPC: String, mQty: String): String {
        var mAvailQty = "0"

        var mAqty = ((mQty.toDouble()) * (mUPC.toDouble())).toString()
        System.out.println("check qtyinside-->"+mUPC+"qty-->"+mQty)
        mAvailQty = getFormateQty(mAqty)

        return mAvailQty

    }

    fun getVisitNo(mId: String): String? {
        var complaint = ""
        complaint = "VISIT" + mId + getTimeStamp()!!.replace(":", "")
        return complaint
    }

    fun getFormateQty(mQty: String): String {

        var mfinalQty = "0"
        if (MyApplication.decimalRate == 2) {
            if (mQty.toDouble() > 0) {
                val df = DecimalFormat("#.00")
                df.roundingMode = RoundingMode.HALF_EVEN
                mfinalQty = df.format(mQty.toDouble())
            } else {
                mfinalQty = "0.00"
            }

        } else if (MyApplication.decimalRate == 3) {
            val df = DecimalFormat("#.000")
            df.roundingMode = RoundingMode.HALF_EVEN
            mfinalQty = df.format(mQty)
        } else {
            mfinalQty = mQty
        }

        return mfinalQty
    }

    fun getMaterialColor(context: Context, typeColor: String): Int {
        var returnColor: Int = Color.BLACK
        val arrayId: Int = context.resources.getIdentifier(
            "mdcolor_$typeColor",
            "array",
            context.applicationContext.packageName
        )
        if (arrayId != 0) {
            val colors: TypedArray = context.getResources().obtainTypedArray(arrayId)
            val index = (Math.random() * colors.length()).toInt()
            returnColor = colors.getColor(index, Color.BLACK)
            colors.recycle()
        }
        return returnColor
    }

    fun getCurrency(mActivity: Context): String {
        var currency = ""
        var mPreferenceManager = SharedPreferenceManager(mActivity)
         currency = mPreferenceManager.getString(Constants.CURRENCY_NAME).toString()
        //currency = "UGX"

        return currency
    }

    fun getCurrencyGraph(mActivity: Context): String {
        var currency = ""
        var mPreferenceManager = SharedPreferenceManager(mActivity)
        // currency = mPreferenceManager.getString(AppConstants.CURRENCY).toString()
        currency = ""
        return currency
    }

    var orderDate: String = Utils.getCurrentTimeInPattern("yyyy-MM-dd")

    fun formatTime(date: Date?, format: String?): String? {
        if (date == null) return null
        val dateFormat = SimpleDateFormat(format, Locale.ENGLISH)
        return dateFormat.format(date)
    }

    fun getCurrencyFormate(mActivity: Context, mAmount: Float): String {
        var currency = ""
        var mPreferenceManager = SharedPreferenceManager(mActivity)
//        var decimal = mPreferenceManager.getString(AppConstants.CURRENCY_DECIMAL).toString()
//        var formate = mPreferenceManager.getString(AppConstants.CURRENCY_FORMATE).toString()

        var decimal = "2"
        var formate = "1,234,567.89"


        if (decimal == "2") {
            if (formate == "1,234,567.89") {
                val myFormatter = DecimalFormat("###,###.00")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.00"
                }
            } else if (formate == "1.234.567,89") {
                val myFormatter = DecimalFormat("###.###,00")
                currency = myFormatter.format(mAmount)
            } else {
                val myFormatter = DecimalFormat("###,###.00")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.00"
                }
            }
        } else if (decimal == "3") {
            if (formate == "1,234,567.899") {
                val myFormatter = DecimalFormat("###,###.000")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.000"
                }
            } else if (formate == "1.234.567,899") {
                val myFormatter = DecimalFormat("###.###,000")
                currency = myFormatter.format(mAmount)
            } else {
                val myFormatter = DecimalFormat("### ###,000")
                currency = myFormatter.format(mAmount)
            }
        } else {
            val myFormatter = DecimalFormat("###,###.00")
            if (mAmount > 0) {
                currency = myFormatter.format(mAmount)
            } else {
                currency = "0.00"
            }
//            if (formate == "1,234,567") {
//                val myFormatter = DecimalFormat("###,###")
//                currency = myFormatter.format(mAmount)
//            } else if (formate == "1.234.567") {
//                val myFormatter = DecimalFormat("###.###")
//                currency = myFormatter.format(mAmount)
//            } else {
//                val myFormatter = DecimalFormat("### ###")
//                currency = myFormatter.format(mAmount)
//            }
        }
        return currency
    }

    fun getTCDueDate(paymentTerm: String): String? {
        val c = Calendar.getInstance()
        c.add(Calendar.DATE, paymentTerm.toInt())
        val dd = c.time
        //System.out.println("Current time => " + dd);
        val df = SimpleDateFormat("dd-MM-yyyy")
        return df.format(dd)
    }

    fun getCurrencyFormate2(mActivity: Context, mAmount: Double): String {
        var currency = ""
        var mPreferenceManager = SharedPreferenceManager(mActivity)
//        var decimal = mPreferenceManager.getString(AppConstants.CURRENCY_DECIMAL).toString()
//        var formate = mPreferenceManager.getString(AppConstants.CURRENCY_FORMATE).toString()

        var decimal = "2"
        var formate = "1,234,567.89"

        if (decimal == "2") {
            if (formate == "1,234,567.89") {
                val myFormatter = DecimalFormat("###,###.00")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.00"
                }
            } else if (formate == "1.234.567,89") {
                val myFormatter = DecimalFormat("###.###,00")
                currency = myFormatter.format(mAmount)
            } else {
                val myFormatter = DecimalFormat("###,###.00")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.00"
                }
            }
        }
        return currency
    }

    fun getCurrencyFormatePrint2(mActivity: Context, mAmount: Int): String {
        var currency = ""
        var mPreferenceManager = SharedPreferenceManager(mActivity)
//        var decimal = mPreferenceManager.getString(AppConstants.CURRENCY_DECIMAL).toString()
//        var formate = mPreferenceManager.getString(AppConstants.CURRENCY_FORMATE).toString()

        var decimal = "2"
        var formate = "1,234,567.89"

        if (decimal == "2") {
            if (formate == "1,234,567.89") {
                val myFormatter = DecimalFormat("###,###.00")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.00"
                }
            } else if (formate == "1.234.567,89") {
                val myFormatter = DecimalFormat("###.###,00")
                currency = myFormatter.format(mAmount)
            } else {
                val myFormatter = DecimalFormat("###,###.00")
                if (mAmount > 0) {
                    currency = myFormatter.format(mAmount)
                } else {
                    currency = "0.00"
                }
            }
        }
        return currency
    }

    fun twoDigit(f: Float): Float {
        var bd = BigDecimal(f.toString())
        bd = bd.setScale(2, BigDecimal.ROUND_HALF_UP)
        var mFine = String.format("%.2f", bd.toFloat())
        val decimalFormat = DecimalFormat("#.##")
        var twoDigitsF: Float = java.lang.Float.valueOf(decimalFormat.format(mFine.toFloat()))

        return twoDigitsF
    }

    fun fourDigit(f: Float): Float {
        var bd = BigDecimal(f.toString())
        bd = bd.setScale(6, BigDecimal.ROUND_HALF_UP)
        var mFine = String.format("%.6f", bd.toFloat())
        val decimalFormat = DecimalFormat("##.######")
        var twoDigitsF: Float = java.lang.Float.valueOf(decimalFormat.format(mFine.toFloat()))

        return twoDigitsF
    }


    fun twoDigit2(f: Double): Double {
        var bd = BigDecimal(f.toString())
        bd = bd.setScale(2, BigDecimal.ROUND_HALF_UP)
        var mFine = String.format("%.2f", bd.toDouble())
        var twoDigitsF: Double = String.format("%.2f", mFine).toDouble()

        return twoDigitsF
    }

    fun roundOffDecimal(number: Double): Double? {
        val df = DecimalFormat("#.##")
        df.roundingMode = RoundingMode.CEILING
        return df.format(number).toDouble()
    }

    fun twoDigitDouble(f: Double): Float {

        var twoDigitsF: Float = String.format("%.2f", f).toFloat()

        return twoDigitsF
    }

    fun getVatAmt(grossAmt: Float, mVat: Double): Double {
        return (grossAmt.div(100)) * mVat
    }

    fun logData(context: Context?, data: String?) {
        val logger = Logger()
        if (context is Activity) {
            logger.appendLog(context as Activity?, data)
        } else {
            logger.appendLog(context, data)
        }
    }

    fun logSyncData(context: Context?, data: String?) {
        val logger = LoggerSync()
        if (context is Activity) {
            logger.appendLog(context as Activity?, data)
        } else {
            logger.appendLog(context, data)
        }
    }

    fun displayAlert(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(
                "Ok"
            ) { dialog, which -> dialog.dismiss() }
        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    fun dialogPrint(mContext: Context?, onSearchableDialog: OnSearchableDialog?) {
        val alertDialog = Dialog(mContext!!)
        alertDialog.setCancelable(false)
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        alertDialog.setContentView(R.layout.dialog_print_donot_print)
        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        alertDialog.findViewById<View>(R.id.btn_yes).setOnClickListener {
            onSearchableDialog?.onItemSelected("yes")
            alertDialog.dismiss()
        }

        alertDialog.findViewById<View>(R.id.btn_no)
            .setOnClickListener { //your business logic
                onSearchableDialog?.onItemSelected("no")
                alertDialog.dismiss()
            }

        alertDialog.show()
    }

    fun getCurrentMonth(): String {
        val c = Calendar.getInstance().time
        println("Current time => $c")
        val df = SimpleDateFormat("MM")
        return df.format(c)
    }

    fun getCurrentYear(): String {
        val c = Calendar.getInstance().time
        println("Current time => $c")
        val df = SimpleDateFormat("yyyy")
        return df.format(c)
    }

    fun getLastIndex(mNumber: String, mType: String): String {

        var lastNo = ""
        val padLenth: String
        val strPadd: String
        var `val` = 0
        var mSplit: List<String> = ArrayList()
        val regex = "(\\D*)(\\d+)".toRegex() // Split into letters and digits
        val matchResult = regex.find(mNumber)
        if (mType == "order") {
            /* var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)
            val lastInvNo: String = mSplit[1]
            // val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            Log.e("laststring", firstInv + "--" + lastInvNo.toString())
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "invoice") {
            /* var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()

            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo) // SM9087822003340
        } else if (mType == "complaint") {
            /*  var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()

            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "return") {
            /*  var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo) // SM9087822003340
        } else if (mType == "badreturn") {
            /* var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "collection") {
            /* var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

            val lastInvNo: String = mSplit[1]
          //  val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "unload") {
            /* var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "expense") {
            /* var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "Exchange") {
            /*  var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "load") {

            /*  var mSper = separate(mNumber)
            mSplit = mNumber.split(mSper)

//            val lastInvNo: String = mSplit[1]
            val lastInvNo: String = mSplit[mSplit.size - 1]
            var firstInv = mSplit[0] + mSper
            Log.e("laststring", firstInv + "--" + lastInvNo.toString())
            `val` = lastInvNo.toInt()
            `val` += 1
            padLenth = "%0" + lastInvNo.length + "d"
            strPadd = String.format(padLenth, `val`)
            lastNo = firstInv + strPadd*/
            val prefix = matchResult!!.groupValues[1] // SM
            val numericPart = matchResult.groupValues[2] // 9087822003339

            val newNumber = numericPart.toLong() + 1 // Increment by 1
            val paddedNumber = newNumber.toString().padStart(numericPart.length, '0')

            lastNo = prefix + paddedNumber
            Log.e("Generated", lastNo)
        } else if (mType == "customer") {
            if (mNumber.isNotEmpty()) {
                // Extract numeric part from end
                val numberPart = mNumber.takeLastWhile { it.isDigit() }
                val prefixPart = mNumber.dropLast(numberPart.length)

                Log.d("SerialGen", "Original: $mNumber")
                Log.d("SerialGen", "Prefix: $prefixPart")
                Log.d("SerialGen", "NumberPart: $numberPart")

                val number = numberPart.toLongOrNull() ?: 0L
                val incremented = number + 1

                val paddedNumber = String.format(
                    "%0${numberPart.length}d",
                    incremented
                )

                lastNo = prefixPart + paddedNumber
            }
        }

        return lastNo
    }

    fun separate(string: String): String {
        val alphabetsBuilder = java.lang.StringBuilder()
        val numbersBuilder = java.lang.StringBuilder()
        val symbolsBuilder = java.lang.StringBuilder()
        for (i in 0 until string.length) {
            val ch = string[i]
            if (Character.isAlphabetic(ch.toInt())) {
                alphabetsBuilder.append(ch)
            } else if (Character.isDigit(ch)) {
                numbersBuilder.append(ch)
            }
        }
//        Log.e("laststring",string.toString())
//        Log.e("laststring", alphabetsBuilder.substring(alphabetsBuilder.length - 1))
        return alphabetsBuilder.substring(alphabetsBuilder.length - 1)
    }

    fun removeLastChars(str: String, chars: Int): String? {
        return str.substring(0, str.length - chars)
    }

    /** Get Current time in desire time pattern which provide by your desire time pattern */
    fun getCurrentTimeInPattern(datePattern: String): String {
        val simpleDateFormat = SimpleDateFormat(datePattern, Locale.getDefault())
        val date = Date()
        return simpleDateFormat.format(date)
    }

    fun getCurrentTimeInPatternD(datePattern: String, date: String): String {
        val simpleDateFormat = SimpleDateFormat(datePattern, Locale.getDefault())
        return simpleDateFormat.format(date)
    }

    fun parseDateToddMMyyyy(time: String?): String? {
        val inputPattern = "yyyy-MM-dd"
        val outputPattern = "dd-MMM-yyyy"
        val inputFormat = SimpleDateFormat(inputPattern)
        val outputFormat = SimpleDateFormat(outputPattern)
        var date: Date? = null
        var str: String? = null
        try {
            date = inputFormat.parse(time)
            str = outputFormat.format(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return str
    }

    fun getCurrentDate(): String {
        val c = Calendar.getInstance().time
        println("Current time => $c")
        val df = SimpleDateFormat("yyyy-MM-dd")
        return df.format(c)
    }

    fun getCurrentDateQRCODE(): String {
        val c = Calendar.getInstance().time
        println("Current time => $c")
        val df = SimpleDateFormat("yyyyMMdd")
        return df.format(c)
    }

    fun getCurrentTime(): String {
        val c = Calendar.getInstance().time
        println("Current time => $c")
        val df = SimpleDateFormat("hh:mm:ss")
        return df.format(c)
    }

    fun get24CurrentTime1(): String {
        val c = Calendar.getInstance().time
        println("Current time => $c")
        val df = SimpleDateFormat("HH:mm:ss")
        return df.format(c)
    }

    fun get24CurrentTime(): String {
        val calendar = Calendar.getInstance().time
        val df = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val formattedTime = df.format(calendar)
        println("Formatted time => $formattedTime")
        return formattedTime
    }

    fun isFor6to8(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 6 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 8
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun isFor8to10(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 8 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 10
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun isFor10to12(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 10 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 12
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun isFor12to14(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 12 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 14
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun isFor14to16(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 14 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 16
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun isFor16to18(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 16 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 18
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun isFor18to20(): Boolean {
        /* 10:00 AM */
        val OPEN_HOUR = 18 /* 0 - 23*/
        val OPEN_MINUTE = 0 /* 0 - 59*/
        val OPEN_SECOND = 0 /* 0 - 59*/

        /* 07:00 PM */
        val CLOSED_HOUR = 20
        val CLOSED_MINUTE = 0
        val CLOSED_SECOND = 0
        val openHour = Calendar.getInstance()
        openHour[Calendar.HOUR_OF_DAY] = OPEN_HOUR
        openHour[Calendar.MINUTE] = OPEN_MINUTE
        openHour[Calendar.SECOND] = OPEN_SECOND
        val closedHour = Calendar.getInstance()
        closedHour[Calendar.HOUR_OF_DAY] = CLOSED_HOUR
        closedHour[Calendar.MINUTE] = CLOSED_MINUTE
        closedHour[Calendar.SECOND] = CLOSED_SECOND
        val now = Calendar.getInstance()
        return now.after(openHour) && now.before(closedHour)
    }

    fun checkTimeSlot(): Int {
        var mTime = 8
        if (isFor6to8()) {
            mTime = 1
        } else if (isFor8to10()) {
            mTime = 2
        } else if (isFor10to12()) {
            mTime = 3
        } else if (isFor12to14()) {
            mTime = 4
        } else if (isFor14to16()) {
            mTime = 5
        } else if (isFor16to18()) {
            mTime = 6
        } else if (isFor18to20()) {
            mTime = 7
        } else {
            mTime = 8
        }
        return mTime
    }

    fun createBackgroundJob(context: Context) {
        val time = (2 * 1000).toLong()
        val intentAlarm = Intent(context, BackgroundJobLower::class.java)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            time,
            PendingIntent.getBroadcast(context, 1, intentAlarm, PendingIntent.FLAG_IMMUTABLE)
        )
    }

    fun showOnlyProgressDialog(context: Context) {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                return
            }
            mDialog = Dialog(context)
            mDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            mDialog!!.setCancelable(false)
            mDialog!!.window!!.setBackgroundDrawableResource(android.R.color.transparent)
            mDialog!!.setContentView(R.layout.custom_only_progress_dialog)
            mDialog!!.window!!.setLayout(
                ActionBar.LayoutParams.MATCH_PARENT,
                ActionBar.LayoutParams.WRAP_CONTENT
            )
            mDialog!!.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun dismissDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                mDialog!!.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getUOMLowerQty(mUPC: String, mQty: String): String {
        var mLowerQty = "0"

        var mLqty = ((mQty.toDouble()) * (mUPC.toDouble())).toString()
        mLowerQty = getFormateQty(mLqty)
        return mLowerQty
    }

    fun getStringDate(strDate: String): String {
        var dateTime = ""
        val format = SimpleDateFormat("dd-MM-yyyy")
        var date: Date? = null
        try {
            date = format.parse(strDate)
            println(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        if (date != null) {
            if (DateUtils.isToday(date.time)) {
                dateTime = "Today"
            } else if (isYesterday(date)) {
                dateTime = "Yesterday"
            } else {
                dateTime = strDate
            }
        }
        return dateTime
    }

    private fun isYesterday(d: Date): Boolean {
        return DateUtils.isToday(d.time + DateUtils.DAY_IN_MILLIS)
    }

    fun encoder(filePath: String): String {
        val bm = BitmapFactory.decodeFile(filePath)
        val baos = ByteArrayOutputStream()
        bm.compress(Bitmap.CompressFormat.JPEG, 100, baos) // bm is the bitmap object
        val b = baos.toByteArray()

        var base64 = Base64.encodeToString(b, Base64.DEFAULT)
        return base64
    }


    fun decodeString(data: String): String {
        var mRes = ""
        if (data == null) {
            return mRes
        } else {
            try {
                mRes = URLDecoder.decode(data, "UTF-8")
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            }
            return mRes
        }
    }

    fun prepareFilePartSign(partName: String?, imageName: String?): MultipartBody.Part? {
        // use the FileUtils to get the actual file by uri
        val file = File(imageName)
        // create RequestBody instance from file
        val requestFile = RequestBody.create(
            MediaType.parse(getMimeType(file.absolutePath)), file
        )
        // MultipartBody.Part is used to send also the actual file name
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    fun prepareFilePart(partName: String?, file: File?): MultipartBody.Part? {
        // use the FileUtils to get the actual file by uri

        val filePart = MultipartBody.Part.createFormData(
            partName, file!!.name, RequestBody.create(
                MediaType.parse("image/*"), file
            )
        )
        return filePart

        // create RequestBody instance from file
//        val requestFile = RequestBody.create(
//            MediaType.parse(getMimeType(file!!.absolutePath)), file)
//        // MultipartBody.Part is used to send also the actual file name
//        return MultipartBody.Part.createFormData(partName, file!!.name, requestFile)
    }

    // url = file path or whatever suitable URL you want.
    fun getMimeType(url: String?): String? {
        var type: String? = null
        val extension = MimeTypeMap.getFileExtensionFromUrl(url)
        if (extension != null) {
            type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        }
        return type
    }

    fun getDistance(lat1: LatLng, lat2: LatLng): Boolean {
        //Calculating distance
        //Calculating distance
        val earthRadius = 3958.75

        val dLat = Math.toRadians(lat1.latitude - lat2.latitude)
        val dLng = Math.toRadians(lat1.longitude - lat2.longitude)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat2.latitude)) * Math.cos(Math.toRadians(lat1.latitude)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        val dist = earthRadius * c
        Log.e("distance", dist.toString())
        if (dist > 50) {
            return false
        } else {
            return true
        }
    }

    fun getSurvNo(mSalesmanId: String): String {
        var compititor = ""
        compititor = "SRV" + mSalesmanId
            .toString() + getTimeStamp()
        return compititor
    }

    fun getTimeStamp(): String? {
        val tsLong = System.currentTimeMillis() / 1000
        return tsLong.toString()
    }

    var currentBestLocation: Location? = null


    /**
     * The desired interval for location updates. Inexact. Updates may be more or less frequent.
     */
    const val UPDATE_INTERVAL_IN_MILLISECONDS: Long = 2000

    /**
     * The fastest rate for active location updates. Exact. Updates will never be more frequent
     * than this value.
     */
    const val FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS = UPDATE_INTERVAL_IN_MILLISECONDS / 2

    /**
     * Provides access to the Fused Location Provider API.
     */
    var mFusedLocationClient: FusedLocationProviderClient? = null

    /**
     * Provides access to the Location Settings API.
     */
    var mSettingsClient: SettingsClient? = null

    /**
     * Stores parameters for requests to the FusedLocationProviderApi.
     */
    var mLocationRequest: LocationRequest? = null

    /**
     * Stores the types of location services the client is interested in using. Used for checking
     * settings to determine if the device has optimal location settings.
     */
    var mLocationSettingsRequest: LocationSettingsRequest? = null

    /**
     * Callback for Location events.
     */
    var mLocationCallback: LocationCallback? = null
    var canGetLocation = false

    fun initialiseLocationVariables(activity: Context?, locationUpdate: LocationUpdate) {
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(activity!!)
        mSettingsClient = LocationServices.getSettingsClient(activity)
        mLocationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                super.onLocationResult(locationResult)
                currentBestLocation = locationResult.lastLocation
                Log.d(
                    "Location",
                    "onLocationResult accuracy=" + locationResult.lastLocation!!.accuracy
                )
                Log.d("Location", "onLocationResult latitude=" + currentBestLocation!!.latitude)
                Log.d(
                    "Location",
                    "onLocationResult longitude=" + currentBestLocation!!.longitude
                )

                AppConstants.Accuracy = currentBestLocation!!.accuracy.toString() + ""
                AppConstants.Latitude = currentBestLocation!!.latitude.toString() + ""
                AppConstants.Longitude = currentBestLocation!!.longitude.toString() + ""
                canGetLocation = true
                locationUpdate.onLocationDetect(true)
            }
        }
        mLocationRequest = LocationRequest()
        // Sets the desired interval for active location updates. This interval is
        // inexact. You may not receive updates at all if no location sources are available, or
        // you may receive them slower than requested. You may also receive updates faster than
        // requested if other applications are requesting location at a faster interval.
        mLocationRequest!!.interval = UPDATE_INTERVAL_IN_MILLISECONDS
        // Sets the fastest rate for active location updates. This interval is exact, and your
        // application will never receive updates faster than this value.
        mLocationRequest!!.fastestInterval = FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS
        mLocationRequest!!.priority = LocationRequest.PRIORITY_HIGH_ACCURACY


        // Create LocationSettingsRequest object using location request
        val builder = LocationSettingsRequest.Builder()
        builder.addLocationRequest(mLocationRequest!!)
        mLocationSettingsRequest = builder.build()
    }

    interface LocationUpdate {
        fun onLocationDetect(isDetect: Boolean)
    }

    const val REQUEST_CHECK_SETTINGS = 12462

    fun startLocationUpdates(activity: Activity?) {
        stopLocationUpdates()
        if (activity != null) {
            // Check whether location settings are satisfied
            // https://developers.google.com/android/reference/com/google/android/gms/location/SettingsClient
            mSettingsClient!!.checkLocationSettings(mLocationSettingsRequest!!)
                .addOnSuccessListener(activity) {
                    Log.i("Location", "All location settings are satisfied.")
                    if (ActivityCompat.checkSelfPermission(
                            activity,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                            activity,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                    }
                    mFusedLocationClient!!.requestLocationUpdates(
                        mLocationRequest!!,
                        mLocationCallback!!, Looper.myLooper()
                    )
                    canGetLocation = true
                }.addOnFailureListener(
                    activity
                ) { e ->
                    canGetLocation = false
                    val statusCode = (e as ApiException).statusCode
                    when (statusCode) {
                        LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                            Log.i(
                                "Location",
                                "Location settings are not satisfied. Attempting to upgrade " +
                                        "location settings "
                            )
                            try {
                                // Show the dialog by calling startResolutionForResult(), and check the
                                // result in onActivityResult().
                                val rae = e as ResolvableApiException
                                rae.startResolutionForResult(activity, REQUEST_CHECK_SETTINGS)
                            } catch (sie: java.lang.Exception) {
                                Log.i("Location", "PendingIntent unable to execute request.")
                            }
                        }

                        LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                            val errorMessage = "Location settings are inadequate, and cannot be " +
                                    "fixed here. Fix in Settings."
//                            Log.e("Location", errorMessage)
                            Toast.makeText(activity, "Please turn on GPS!", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
        }
    }

    /**
     * Removes location updates from the FusedLocationApi.
     */
    fun stopLocationUpdates() {
        if (mFusedLocationClient != null && mLocationCallback != null) {
            mFusedLocationClient!!.removeLocationUpdates(mLocationCallback!!)
        }
    }

    fun getPlanogramNo(mId: String): String? {
        var complaint = ""
        complaint = "PLAN" + mId + getTimeStamp()!!.replace(":", "")
        return complaint
    }

    fun getTaskNo(mId: String): String? {
        var complaint = ""
        complaint = "Task" + mId + getTimeStamp()!!.replace(":", "")
        return complaint
    }

    fun getComplaintNo(mId: String): String? {
        var complaint = ""
        complaint = "COM" + mId + getTimeStamp()!!.replace(":", "")
        return complaint
    }

    fun convert(lat: String): String {


        lat.replace("°", " ")
        lat.replace("N", " ")

        return lat
    }

    /**
     * Get real file path from URI
     */
    fun getRealPathFromUri(mContext: Context, contentUri: Uri): String {
        var cursor: Cursor? = null
        try {
            val proj = arrayOf<String>(MediaStore.Images.Media.DATA)
            cursor = mContext.contentResolver.query(contentUri, proj, null, null, null)
            assert(cursor != null)
            val column_index = cursor!!.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor!!.moveToFirst()
            return cursor!!.getString(column_index)
        } finally {
            cursor?.close()
        }
    }



}