package com.elitesoft.salessystem.merchandiser

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.adapter.CompetitorInfoAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityCompetitorInfoBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener


class CompetitorInfoActivity : BaseActivity(), OnItemClickListener {
    lateinit var binding: ActivityCompetitorInfoBinding
    var allData: ArrayList<String> = ArrayList()
    var mAdapter: CompetitorInfoAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCompetitorInfoBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        init()
        setClickEvent()
    }

    private fun init() {
        setToolbarTitle("Competitor Information")
        setNavigationView()
    }

    private fun setClickEvent() {
//        binding.btnAdd.setOnClickListener {
//
//            startActivity(Intent(me, AddCompetitorInfoActivity::class.java))
//        }
    }

    override fun onResume() {
        super.onResume()

        allData = ArrayList()
        allData.add("")
        allData.add("")
        allData.add("")
        allData.add("")
//        allData = db!!.getAllCompetitorInfoList()

//        if (allData.size > 0) {
            binding.rvList.visibility = View.VISIBLE
            binding.txtNoContain.visibility = View.GONE
//        } else {
//            binding.rvList.visibility = View.GONE
//            binding.txtNoContain.visibility = View.VISIBLE
//        }
        setAdapter()
    }

    fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = CompetitorInfoAdapter(context = this, allList = allData)
        binding.rvList.adapter = mAdapter
    }

    override fun onItemsClick(position: Int, tag: String) {
        TODO("Not yet implemented")
    }

}