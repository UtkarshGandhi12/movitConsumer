package com.elitesoft.salessystem.activity.Complain

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.adapter.ComplaintAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityComplainBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Complaint
import com.elitesoft.salessystem.model.ComplaintData
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ComplainActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivityComplainBinding
    var customerCode: String? = null
    var mCustomer: CustomerData.Data? = null
    var allComplain: ArrayList<Complaint> = ArrayList()
    var mAdapter: ComplaintAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplainBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
        setClickEvent()
    }

    private fun init() {
        setToolbarTitle("Complaint Feedback")

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode!!)

        binding.btnSync.setOnClickListener {
            getComplaintCall()

        }

    }

    private fun setClickEvent() {

        binding.btnComSubmit.setOnClickListener {
            startActivity(Intent(me, AddComplainActivity::class.java).apply {
                this.putExtra("customer_code", customerCode)
                this.putExtra("Type", "Add")
            })
        }
    }

    override fun onResume() {
        super.onResume()

        allComplain = ArrayList()
        allComplain = db!!.getAllComplaintList(mCustomer!!.customerId.toString())

        if (allComplain.size > 0) {
            binding.rvList.visibility = View.VISIBLE
            binding.txtNoContain.visibility = View.GONE
        } else {
            binding.rvList.visibility = View.GONE
            binding.txtNoContain.visibility = View.VISIBLE
        }
        setAdapter()
    }

    fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = ComplaintAdapter(context = this, allList = allComplain)
        binding.rvList.adapter = mAdapter
    }

    private fun getComplaintCall() {
        Utils.showOnlyProgressDialog(this@ComplainActivity)
        Log.e("API CALL", "Complaint Call")
        userInfo = mPreferenceManager!!.getUserInfo()


        var mURL = MyApplication.COMPLAINT_LIST

        ApiClient.getClient(this).getComplaintData(mURL)
            .enqueue(object : Callback<ComplaintData> {
                override fun onResponse(
                    call: Call<ComplaintData>,
                    response: Response<ComplaintData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Complaint CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            db!!.deleteComplaint()
                            db!!.insertComplaintList(response.body()!!.data)

                            allComplain = ArrayList()
                            allComplain.clear()
                            allComplain =
                                db!!.getAllComplaintList(mCustomer!!.customerId.toString())

                            if (allComplain.size > 0) {
                                binding.rvList.visibility = View.VISIBLE
                                binding.txtNoContain.visibility = View.GONE
                            } else {
                                binding.rvList.visibility = View.GONE
                                binding.txtNoContain.visibility = View.VISIBLE
                            }
                            setAdapter()

                        }


                    }
                    Utils.dismissDialog()

                }

                override fun onFailure(call: Call<ComplaintData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    Utils.dismissDialog()
                }
            })
    }

    override fun onItemsClick(position: Int, tag: String) {
        startActivity(Intent(me, ComplainDetailsActivity::class.java).apply {
            this.putExtra("customer_code", customerCode)
            this.putExtra("Type", "View")
            this.putExtra("complain_id", allComplain[position].complaintId)
        })
    }
}