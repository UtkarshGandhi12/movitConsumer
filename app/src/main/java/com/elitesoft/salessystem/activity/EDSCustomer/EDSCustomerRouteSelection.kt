package com.elitesoft.salessystem.activity.EDSCustomer

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.DashboardActivity
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityEdsRouteSelectionBinding
import com.elitesoft.salessystem.databinding.ActivityOrderListBinding
import com.elitesoft.salessystem.databinding.RowOrderListItemBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.*
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EDSCustomerRouteSelection : BaseActivity() {

    lateinit var binding: ActivityEdsRouteSelectionBinding

    var arrWarehouseData: ArrayList<WarehouseData.Data> = ArrayList()
    var arrRouteData: ArrayList<EDSRouteData.Data> = ArrayList()


    var arrWarehouse = arrayOfNulls<String>(0)
    var arrEdsRoute = arrayOfNulls<String>(0)
    private var builder: AlertDialog.Builder? = null
    var mWarehouseId = ""
    var mRouteId = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEdsRouteSelectionBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        db = DatabaseHandler(this)

        init()
    }

    private fun init() {
        setToolbarTitle("Route Selection")
        hideAddButton()
        setNavigationView()
        getWarehouse()


        binding.lytWarehouse.setOnClickListener {
            builder = AlertDialog.Builder(this@EDSCustomerRouteSelection)
            builder!!.setTitle("Select Warehouse")
            builder!!.setItems(arrWarehouse,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtWarehouse.text =
                        arrWarehouseData[which].warehouse_code!!.toString() + " - " + arrWarehouseData.get(
                            which
                        ).warehouse_name
                    mWarehouseId = arrWarehouseData[which].id!!.toString()
                    getRoute(mWarehouseId)

                })

            val dialog = builder!!.create()
            dialog.show()
        }
        binding.lytRoute.setOnClickListener {
            builder = AlertDialog.Builder(this@EDSCustomerRouteSelection)
            builder!!.setTitle("Select Route")
            builder!!.setItems(arrEdsRoute,
                DialogInterface.OnClickListener { dialog, which ->
                    binding.txtRoute.text =
                        arrRouteData[which].route_code!!.toString() + " - " + arrRouteData.get(
                            which
                        ).route_name
                    mRouteId = arrRouteData[which].id!!.toString()

                })

            val dialog = builder!!.create()
            dialog.show()
        }

        binding.btnSubmit.setOnClickListener {
            mPreferenceManager!!.setString(
                Constants.EDS_ROUTE_ID,
                mRouteId
            )
            mPreferenceManager!!.setString(
                Constants.EDS_WAREHOUSE_ID,
                mWarehouseId
            )
            startActivity(
                Intent(me, EDSDashboardActivity::class.java).putExtra("Type", "Customer")
                    .putExtra("RouteId", mRouteId)
            )
        }

    }

    private fun getWarehouse() {
        arrWarehouseData.clear()
        arrWarehouseData = db!!.getEDSWarehouseList()
        arrWarehouse = arrayOfNulls<String>(0)
        arrWarehouse = arrayOfNulls<String>(arrWarehouseData.size)
        var i = 0
        if (arrWarehouseData.isNotEmpty()) {
            for (mExp in arrWarehouseData) {
                arrWarehouse[i] = mExp.warehouse_code + " - " + mExp.warehouse_name.toString()
                i++
            }
        }
    }

    private fun getRoute(mWarehouse: String) {
        arrRouteData.clear()
        arrRouteData = db!!.getEDSRouteList(mWarehouse)
        arrEdsRoute = arrayOfNulls<String>(0)
        arrEdsRoute = arrayOfNulls<String>(arrRouteData.size)
        var i = 0
        if (arrRouteData.isNotEmpty()) {
            for (mExp in arrRouteData) {
                arrEdsRoute[i] = mExp.route_code + " - " + mExp.route_name.toString()
                i++
            }
        }
    }


}