package com.elitesoft.salessystem.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.*
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.Survey

class SurveyListActivity : BaseActivity() {

    lateinit var binding: ActivitySurveyListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allSurvey: ArrayList<Survey> = ArrayList()
    private var mAdapter: CommonAdapter<Survey>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySurveyListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Survey List")

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)


        getData()
    }

    private fun getData() {
        allSurvey.clear()
        allSurvey = db!!.getAllSurveyList()

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Survey>(allSurvey!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowSurveyListItemBinding) {
                    val mData = allSurvey!![position]
                    (holder.binding as RowSurveyListItemBinding).item = mData
                    holder.binding.executePendingBindings()

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(this@SurveyListActivity, SurveyQuestionActivity::class.java)
                                .putExtra("surveyId", mData.surveyId)
                                .putExtra("customerCoe", customerCode)
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_survey_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }
}