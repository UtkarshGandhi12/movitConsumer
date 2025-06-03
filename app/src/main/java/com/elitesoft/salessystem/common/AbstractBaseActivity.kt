package com.elitesoft.salessystem.common

import android.app.ActionBar
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.view.*
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.utils.Utils
import com.google.android.material.snackbar.Snackbar
import io.github.inflationx.viewpump.ViewPumpContextWrapper

abstract class AbstractBaseActivity : AppCompatActivity() {
    private var redirectClass: Class<*>? = null
    private var mDialog: Dialog? = null

    /**
     *
     * <item name="android:windowContentTransitions" tools:targetApi="lollipop">true</item>
     */
    fun startActivity(viewStart: View, transactionName: String, intent: Intent) {
        val options =
            ActivityOptionsCompat.makeSceneTransitionAnimation(this, viewStart, transactionName)
        ActivityCompat.startActivity(this, intent, options.toBundle())
    }

    override fun onResume() {
        super.onResume()
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(ViewPumpContextWrapper.wrap(base))
    }

    fun getRedirectClass(): Class<*>? {
        return redirectClass
    }

    fun setRedirectClass(redirectClass: Class<*>) {
        this.redirectClass = redirectClass
    }

    fun showSnackBar(context: Context, msg: String) {
        Utils.hideSoftKeyboard(this)
        val snackbar =
            Snackbar.make(
                window.decorView.rootView.findViewById(R.id.frame_container),
                msg,
                Snackbar.LENGTH_LONG
            )
        val tv =
            snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        tv.setTextColor(ContextCompat.getColor(context, R.color.white))
        tv.textAlignment = View.TEXT_ALIGNMENT_CENTER
        snackbar.view.setBackgroundColor(ContextCompat.getColor(context, R.color.colorRed))
        snackbar.show()
    }

    fun showOnlyProgressDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                return
            }
            mDialog = Dialog(this)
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
}
