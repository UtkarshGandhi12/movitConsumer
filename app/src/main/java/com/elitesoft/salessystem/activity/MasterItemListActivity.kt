package com.elitesoft.salessystem.activity

import android.app.ActionBar
import android.app.Dialog
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.BrandAdapter
import com.elitesoft.salessystem.adapter.MasterMaterialAdapter
import com.elitesoft.salessystem.adapter.MasterRoutePricingPlanAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityMasterBrandListBinding
import com.elitesoft.salessystem.databinding.ActivityMasterPricingListBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.NewPriceModel
import com.elitesoft.salessystem.restAPI.ApiClient
import com.github.mikephil.charting.data.*
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.ref.WeakReference
import java.util.*


open class MasterItemListActivity : BaseActivity() {

    lateinit var binding: ActivityMasterBrandListBinding

    var mAdapter: MasterMaterialAdapter? = null
    var allItemList: ArrayList<ItemData.Data> = ArrayList()

    var routeNameList: ArrayList<String>? = ArrayList()
    var route_id: Int = 0
    var fromDates: String = ""


    private var mDialog: Dialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterBrandListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        setToolbarTitle("Material Master")

        mPreferenceManager = SharedPreferenceManager(this@MasterItemListActivity)

        db = DatabaseHandler(this@MasterItemListActivity)

        binding.tvName.text="Item\nCode"
        binding.tvInvoiceNumber.text="Item\nName"

        binding.btnSync.setOnClickListener {
            getItemList()
        }

     /*   val task = getAsyncTask(this@MasterItemListActivity)
        task.execute("")*/
        setBrandData()


    }

    fun setBrandData() {
        allItemList = ArrayList()
        allItemList.clear()
        allItemList = db!!.getAllItemList()

        setUpRecycler()
    }

    private fun shoProgressDialog() {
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

    private fun dismisDialog() {
        try {
            if (mDialog != null && mDialog!!.isShowing) {
                mDialog!!.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun setUpRecycler() {
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@MasterItemListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = MasterMaterialAdapter(this@MasterItemListActivity, allItemList)

        binding!!.rvMoving.adapter = mAdapter


    }


    class getAsyncTask internal constructor(context: MasterItemListActivity) :
        AsyncTask<String, String, String?>() {

        private val activityReference: WeakReference<MasterItemListActivity> =
            WeakReference(context)

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val activity = activityReference.get()
            activity!!.dismissDialog()

        }

        override fun doInBackground(vararg params: String?): String? {

            val activity = activityReference.get()

            activity!!.setBrandData()

            return ""
        }

        override fun onPreExecute() {
            super.onPreExecute()
            val activity = activityReference.get()
            if (activity != null) {
                activity!!.showOnlyProgressDialog()
            }
        }
    }

    private fun getItemList() {
        shoProgressDialog()

        Log.e("API CALL", "Item Call")
        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)

        var mURL = MyApplication.ITEM_LIST+mROuteId

        ApiClient.getClient(this).getItemList(mURL).enqueue(object : Callback<ItemData> {
            override fun onResponse(
                call: Call<ItemData>,
                response: Response<ItemData>
            ) {
                if (response.isSuccessful) {
                    Log.e("API CALL", "Item res")
                    if (response.body()!!.status == 1) {
                        db!!.deleteItemList()
                        db!!.insertItem(response.body()!!.data)
                    }
                }

                dismisDialog()
                setBrandData()
            }

            override fun onFailure(call: Call<ItemData>, error: Throwable) {
                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                dismisDialog()
                setBrandData()
            }
        })
    }
}