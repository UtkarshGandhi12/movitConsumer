package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CollectionReportListAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityHistoryCollectionBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.databinding.DialogSearchableSpinnerBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.RouteCollectionResponse
import com.elitesoft.salessystem.restAPI.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CollectionReportListActivity : BaseActivity() {

    lateinit var binding: ActivityHistoryCollectionBinding

    private var mAdapter: CollectionReportListAdapter? = null

    var customerObj: CustomerData.Data? = null

    var imageDialogbinding: DialogCustImageBinding? = null
    var allCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var custCode: String = ""

    var customerGrowthGraph: ArrayList<RouteCollectionResponse.Data> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryCollectionBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()

    }

    private fun init() {
        setToolbarTitle("Collection History Report")

        getData()

    }

    fun getData() {
        allCustomer = ArrayList()
        allCustomer.clear()
        allCustomer = db!!.getAllCustomer()

        getCustomerList()
    }

    private fun getCustomerList() {
        regionNameList!!.clear()
        for (routeData in allCustomer) {
            var cust = routeData.customerCode + "-" + routeData.customerName
            regionNameList!!.add(cust)
        }

        binding.spRigionSelect.setOnClickListener {
            getRegionSearch()
        }


    }

    private fun getRegionSearch() {

        val factory = LayoutInflater.from(this)
        val bindingDialog: DialogSearchableSpinnerBinding =
            DataBindingUtil.inflate(
                factory,
                R.layout.dialog_searchable_spinner,
                null,
                false
            )

        val deleteDialogView: View = bindingDialog.root

        val deleteDialog: AlertDialog = AlertDialog.Builder(this).create()
        deleteDialog.setView(deleteDialogView)
        deleteDialog.setCancelable(false)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1, regionNameList!!
        )

        // set adapter

        bindingDialog.listView.adapter = adapter
        bindingDialog.imgClose.setOnClickListener {
            deleteDialog.dismiss()
        }
        bindingDialog.editText.setHint("Select Customer")
        bindingDialog.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable) {}
        })
        bindingDialog.listView.onItemClickListener =
            AdapterView.OnItemClickListener { parent, view, position, id -> // when item selected from list
                // set selected item on textView
                binding.spRigionSelect.setText(adapter.getItem(position))
                custCode = ""
                for (select_id in allCustomer) {
                    var cust = select_id.customerCode + "-" + select_id.customerName
                    if (adapter.getItem(position) == cust) {
                        custCode = select_id.customerId.toString()

                    }
                }
                // Dismiss dialog
                deleteDialog.dismiss()
                getCollectionList()
            }

        deleteDialog.show()
    }


    private fun getCollectionList() {

        showOnlyProgressDialog()

        Log.e("plancustomer", "CUstomer Call")

        var customer_id = custCode
        var mTripId = mPreferenceManager!!.getString(Constants.TRIPID)

        var mURL = MyApplication.ROUTE_COLLECTION_LIST + customer_id + "/" + mTripId
        System.out.println("URL--> "+mURL)
        binding.txtnodata.visibility=View.GONE

        ApiClient.getClient(this).getRouteCollectionList(mURL)
            .enqueue(object : Callback<RouteCollectionResponse> {
                override fun onResponse(
                    call: Call<RouteCollectionResponse>,
                    response: Response<RouteCollectionResponse>
                ) {

                    if (response.isSuccessful) {

                        if (response.body()!!.status == 1) {
                            // db!!.insertPlanCustomer(response.body()!!.data)
                            //customerGrowthGraph.add(response.body()!!.data)
                            customerGrowthGraph.clear()
                            var response = response.body()!!.data
                            for (day_graph in response) {
                                customerGrowthGraph.add(day_graph)
                            }

                        }else{
                            customerGrowthGraph.clear()
                            binding.txtnodata.visibility=View.VISIBLE
                        }

                    }
                    dismissDialog()
                    setUpRecycler()

                }

                override fun onFailure(call: Call<RouteCollectionResponse>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    setUpRecycler()
                    dismissDialog()
                }
            })
    }

    private fun setUpRecycler() {
        binding!!.rvMoving.layoutManager =
            LinearLayoutManager(
                this@CollectionReportListActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = CollectionReportListAdapter(this@CollectionReportListActivity, customerGrowthGraph)

        binding!!.rvMoving.adapter = mAdapter


    }
}