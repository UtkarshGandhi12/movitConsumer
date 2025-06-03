package com.elitesoft.salessystem.activity.Complain

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.elitesoft.salessystem.activity.DownloadingActivity
import com.elitesoft.salessystem.adapter.ComplaintAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityComplainBinding
import com.elitesoft.salessystem.databinding.ActivityDetailsComplainBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Complaint
import com.elitesoft.salessystem.model.ComplaintData
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ComplainDetailsActivity : BaseActivity() {

    lateinit var binding: ActivityDetailsComplainBinding
    var customerCode: String? = null
    var complaintId: String? = null
    var mCustomer: CustomerData.Data? = null
    var allComplain: ArrayList<Complaint> = ArrayList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsComplainBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()

    }

    private fun init() {


        customerCode = intent.getStringExtra("customerCoe").toString()
        complaintId = intent.getStringExtra("complain_id").toString()
        mCustomer = db!!.getCustomerDetail(customerCode!!)

        allComplain = ArrayList()
        allComplain = db!!.getAllComplaintDetails(complaintId.toString())

        setToolbarTitle(complaintId.toString())

        binding.edtAbout.text=allComplain.get(0).title

        binding.txtCompType.text=allComplain.get(0).complaint_type_name

        binding.txtBrand.text=allComplain.get(0).categoryName

        binding.txtItem.text=allComplain.get(0).itemName
        binding.edtComplaint.text=allComplain.get(0).description
        binding.tvRespondMessage.text=allComplain.get(0).responded_msg
        binding.tvRespondDate.text=allComplain.get(0).responded_date
        binding.tvRespondName.text=allComplain.get(0).responded_name

        Glide.with(this)
            .load(allComplain.get(0).images)
            .into(binding.imgPhoto)



    }





}