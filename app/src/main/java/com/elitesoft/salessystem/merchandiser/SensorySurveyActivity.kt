package com.elitesoft.salessystem.merchandiser

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.adapter.SurveyAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivitySensorySurveyBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.model.Survey

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class SensorySurveyActivity : BaseActivity(), OnItemClickListener {

    lateinit var binding: ActivitySensorySurveyBinding
    var allData: ArrayList<Survey> = ArrayList()
    var mAdapter: SurveyAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySensorySurveyBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {


        setToolbarTitle("Sensory Survey")
        setNavigationView()

        getData()

        binding.btnRefresh.setOnClickListener {

//            getSensorySurveyList()
        }
    }

    private fun getData() {
        allData = ArrayList()
        allData.add(Survey())
        allData.add(Survey())
        allData.add(Survey())
        allData.add(Survey())
        allData.add(Survey())
//        allData = db!!.getAllSensorySurvey()
        setAdapter()
    }

    fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = SurveyAdapter(context = this, allList = allData)
        binding.rvList.adapter = mAdapter
    }

    override fun onItemsClick(position: Int, tag: String) {
//        startActivity(Intent(me, SensorySurveyViewActivity::class.java).apply {
//            this.putExtra("surveyId", allData[position].surveyId)
//            this.putExtra("surveyName", allData[position].surveyName)
//            this.putExtra("surveyTypeId", allData[position].surveyType)
//        })
    }

//    private fun getSensorySurveyList() {
//
//        showOnlyProgressDialog()
//
//        ApiClient.getClient(this).getSensorySurvey(
//            "Bearer ${mPreferenceManager!!.getString(AppConstants.TOKEN)}",
//            MyApplication.X_DOMAIN
//        ).enqueue(object : Callback<SensorySurveyData> {
//            override fun onResponse(
//                call: Call<SensorySurveyData>,
//                response: Response<SensorySurveyData>
//            ) {
//                if (response.isSuccessful) {
//                    //Utils.logData(this@DownloadingDataActivity, "Customer Response")
//                    if (response.body()!!.status!!) {
//                        db!!.insertSensorySurvey(response.body()!!.data)
//                    }
//                }
//                dismissDialog()
//                getData()
//            }
//
//            override fun onFailure(call: Call<SensorySurveyData>, error: Throwable) {
//                //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
//                dismissDialog()
//            }
//        })
//    }

}