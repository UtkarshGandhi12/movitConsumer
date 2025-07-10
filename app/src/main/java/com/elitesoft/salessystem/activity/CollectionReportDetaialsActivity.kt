package com.elitesoft.salessystem.activity

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.adapter.CollectionReportDetailsAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityCollctionItemInvoiceBinding
import com.elitesoft.salessystem.databinding.DialogCustImageBinding
import com.elitesoft.salessystem.model.CollectionReportDetailData
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CollectionReportDetaialsActivity : BaseActivity() {

    lateinit var binding: ActivityCollctionItemInvoiceBinding

    private var mAdapter: CollectionReportDetailsAdapter? = null

    var customerObj: CustomerData.Data? = null

    var imageDialogbinding: DialogCustImageBinding? = null
    var allCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var regionNameList: ArrayList<String>? = ArrayList()
    var custCode: String = ""

    var collectionDate: String = ""
    var collectionNo: String = ""
    var customername: String = ""
    var mtype: String = ""


    var customerGrowthGraph: ArrayList<CollectionReportDetailData.Data> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollctionItemInvoiceBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()

    }

    private fun init() {


        custCode = intent.getStringExtra("orderId").toString()

        collectionDate = intent.getStringExtra("orderdate").toString()

        collectionNo = intent.getStringExtra("orderno").toString()

        customername= intent.getStringExtra("customerName").toString()

        mtype= intent.getStringExtra("type").toString()

        if(mtype=="1"){
            binding.tvCollectionType.text = "Cash"
        }else if(mtype=="2"){
            binding.tvCollectionType.text = "Cheque"
        }else if(mtype=="3"){
            binding.tvCollectionType.text = "Bank Transfer"
        }else if(mtype=="4"){
            binding.tvCollectionType.text = "Mobile Money"
        }

        binding.tvInvoiceDate.text = "Collection Date: " + collectionDate

        binding.tvInvoiceNo.text =
            "Customer Name: " +customername

        setToolbarTitle(collectionNo)

        getCollectionList()

    }


    private fun getCollectionList() {

        showOnlyProgressDialog()

        Log.e("plancustomer", "CUstomer Call")

        var mURL = MyApplication.ROUTE_COLLECTION_DETAILS + custCode
        System.out.println("URL--> " + mURL)

        ApiClient.getClient(this).getRouteCollectionDetails(mURL)
            .enqueue(object : Callback<CollectionReportDetailData> {
                override fun onResponse(
                    call: Call<CollectionReportDetailData>,
                    response: Response<CollectionReportDetailData>
                ) {

                    if (response.isSuccessful) {


                        customerGrowthGraph.clear()

                        binding.tvInvoicePaid.text =
                            "Invoice Paid: " + Utils.getCurrency(this@CollectionReportDetaialsActivity)+" " + Utils.getCurrencyFormate2(this@CollectionReportDetaialsActivity,response.body()!!.totalPaidAmount.toDouble())
                        var response = response.body()!!.details

                        for (day_graph in response) {
                            customerGrowthGraph.add(day_graph)
                        }


                    }
                    dismissDialog()
                    setUpRecycler()

                }

                override fun onFailure(call: Call<CollectionReportDetailData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    dismissDialog()
                }
            })
    }

    private fun setUpRecycler() {
        binding!!.rvCollectionList.layoutManager =
            LinearLayoutManager(
                this@CollectionReportDetaialsActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
        mAdapter = CollectionReportDetailsAdapter(
            this@CollectionReportDetaialsActivity,
            customerGrowthGraph
        )

        binding!!.rvCollectionList.adapter = mAdapter


    }
}