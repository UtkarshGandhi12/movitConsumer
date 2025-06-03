package com.elitesoft.salessystem.merchandiser

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CustomerOperationAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.merchandiser.selfDisplay.BrandActivity
import com.elitesoft.salessystem.merchandiser.selfDisplay.ShelfDisplayActivity
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Feed
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.utils.Utils
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.gson.Gson
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


class ViewCustomerDetailActivity : BaseActivity(), OnItemClickListener {
    lateinit var binding: com.elitesoft.salessystem.databinding.ActivityViewCustomerDetailsBinding
    var customerObj: CustomerData.Data? = null
    var customerCode: String? = null
    var customerID: String? = null
    var allData: ArrayList<String> = ArrayList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = com.elitesoft.salessystem.databinding.ActivityViewCustomerDetailsBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()
    }

    private fun init() {
        setData()
    }

    private fun setData() {

        customerCode = intent.getStringExtra("customer_code")
        customerObj = db!!.getCustomerDetail(customerCode!!)
        Log.e("customer", Gson().toJson(customerObj))
        customerID=customerObj!!.customerId.toString()

        setToolbarTitle(customerObj!!.customerName)

//        binding.txtCreditDays.text = customerObj!!.credit_limit
//        binding.txtCreditLimit.text = customerObj!!.credit_days
        var avlbnlc = db!!.getCustomerTotalOutstandingAmt(customerObj!!.customerId.toString())
        binding.txtAvailableBal.text = Utils.getCurrency(this) + " " + avlbnlc

        setAdapter()
    }

    private fun setAdapter() {

        allData.add("Shelf Display")
        allData.add("Stock In Store")
        allData.add("Complain Feedback")
        allData.add("Planogram")
        allData.add("Campaign Picture")
        allData.add("Asset Tracking")
        binding.rvList.layoutManager = GridLayoutManager(applicationContext, 3)
        var mAdapter = CustomerOperationAdapter(this, allData)
        binding.rvList.adapter = mAdapter
    }

    override fun onItemsClick(position: Int, tag: String) {
        var name = allData[position]

//        if (name == "Shelf Display") {
//            Utils.logData(
//                me,
//                "On Shelf Display Click"
//            )
//            /* var shelfCount =
//                 db!!.getCustomerDistributionCount(customerObj!!.userDetail.id.toString())
//             if (shelfCount.toInt() > 0) {*/
//            setMyActivity("SHELF_DISPLAY")
//            startActivity(Intent(me, BrandActivity::class.java).apply {
//                this.putExtra("customer_code", customerCode)
//                this.putExtra("Type", "Display Tool")
//            })
//            /*} else {
//                Toast.makeText(
//                    applicationContext,
//                    "No display tool available for this customer",
//                    Toast.LENGTH_SHORT
//                ).show()
//            }*/
//        } else if (name == "Stock In Store") {
//            Utils.logData(
//                me,
//                "On Stock In Store Click"
//            )
//            setMyActivity("STOCK_IN_STORE")
//            startActivity(Intent(me, BrandActivity::class.java).apply {
//                this.putExtra("customer_code", customerCode)
//                this.putExtra("Type", "Inventory")
//            })
////            startActivity(Intent(me, InventoryCheckActivity::class.java).apply {
////                this.putExtra("customer_code", customerCode)
////            })
//        } else if (name == "Replenishment") {
//            Utils.logData(
//                me,
//                "On Replenishment Click"
//            )
//            startActivity(Intent(me, BrandActivity::class.java).apply {
//                this.putExtra("customer_code", customerCode)
//                this.putExtra("Type", "Replenishment")
//            })
//        } else if (name == "Complain Feedback") {
//            Utils.logData(
//                me,
//                "On Complain Feedback Click"
//            )
//            setMyActivity("COMPLAIN_FEEDBACK")
//            startActivity(Intent(me, ComplaintSelectionActivity::class.java).apply {
//                this.putExtra("customer_code", customerCode)
//            })
//        } else
        if (name == "Shelf Display") {

           /* startActivity(Intent(me, BrandActivity::class.java).apply {
                this.putExtra("customer_code", customerCode)
                this.putExtra("Type", "Display Tool")
            })*/
            startActivity(Intent(me, ShelfDisplayActivity::class.java).apply {
                this.putExtra("customer_code", customerCode)
                this.putExtra("customer_id", customerID)
                this.putExtra("Type", "Display Tool")
            })


        } else  if (name == "Planogram") {

            startActivity(Intent(me, PlanogramListActivity::class.java).apply {
                this.putExtra("customer_code", customerCode)
            })
        }
//        else if (name == "Campaign Picture") {
//            Utils.logData(
//                me,
//                "On Compaign Picture Click"
//            )
//            setMyActivity("COMAIGN_PICTURE")
//            startActivity(Intent(me, CompainListActivity::class.java).apply {
//                this.putExtra("customer_code", customerCode)
//            })
//        } else if (name == "Consumer Survey") {
//            Utils.logData(
//                me,
//                "On Consumer Survey Click"
//            )
//            setMyActivity("CONSUMER_SURVEY")
//            startActivity(Intent(me, ConsumerSurveyActivity::class.java).apply {
//                this.putExtra("customer_code", customerCode)
//            })
//        } else
        else if (name == "Asset Tracking") {

            startActivity(Intent(me, AssetListActivity::class.java).apply {
                this.putExtra("customer_code", customerCode)
            })
        }
    }
}


