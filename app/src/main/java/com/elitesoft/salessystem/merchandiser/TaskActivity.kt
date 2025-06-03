package com.elitesoft.salessystem.merchandiser

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.MenuItemCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.AddCustomerActivity
import com.elitesoft.salessystem.activity.CustomerDetailActivity
import com.elitesoft.salessystem.adapter.BrandAdapter
import com.elitesoft.salessystem.adapter.CustomerAdapter
import com.elitesoft.salessystem.adapter.CustomerAdapterMechandizer
import com.elitesoft.salessystem.adapter.TaskAdapter
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Type
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivityJourneyPlanBinding
import com.elitesoft.salessystem.databinding.ActivityTaskListBinding
import com.elitesoft.salessystem.interfaces.OnItemUpdateListener
import com.elitesoft.salessystem.interfaces.OnMapItemClickListener
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Planogram
import com.elitesoft.salessystem.model.Question
import com.elitesoft.salessystem.model.TaskList
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.model.UserData
import com.elitesoft.salessystem.utils.Utils

class TaskActivity : BaseActivity(), OnItemClickListener, OnItemUpdateListener {

    private val filterCode = 200
    private val TAG: String = "TaskActivity"
    lateinit var binding: ActivityTaskListBinding
    var arrDataToday: ArrayList<TaskList> = ArrayList()
    var arrDataTommorow: ArrayList<TaskList> = ArrayList()
    var arrDataUpComming: ArrayList<TaskList> = ArrayList()
    var mAdapter: TaskAdapter? = null
    var task_ids: ArrayList<Int> = ArrayList()


    companion object {
        var customerSequenceNo = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTaskListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )


        init()
    }

    private fun init() {
        setToolbarTitle("Task")
        setNavigationView()
        getData()

        binding.btnSubmit.setOnClickListener {
            if(task_ids.isEmpty()){
                Toast.makeText(this@TaskActivity,"Please Select Complete Task to Submit.",Toast.LENGTH_LONG).show()
            }else{
System.out.println("Check--> "+task_ids.toString())
                var uniqId = Utils.getTaskNo(mPreferenceManager!!.getUserId()!!)
                var marchant_id = mPreferenceManager!!.getUserInfo()!!.data.salesman_id
                var mPlanogram = TaskList()
                mPlanogram.uniuqeid = uniqId
                mPlanogram.task_id_post = task_ids.toString()
                db!!.insertAssignTask(mPlanogram,marchant_id)

                val transaction = Transaction()
                transaction.tr_type = Constants.TRANSACTION_TYPES.TT_ASSIGN_TASK
                transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
                transaction.tr_customer_num = ""
                transaction.tr_customer_name = ""
                transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
                transaction.tr_invoice_id = ""
                transaction.tr_order_id = uniqId
                transaction.tr_collection_id = ""
                transaction.tr_pyament_id = ""
                transaction.tr_printData = ""
                transaction.tr_is_posted = "No"
                db!!.insertTransaction(transaction)

                Toast.makeText(this@TaskActivity,"Task Submitted",Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun getData() {
        arrDataToday = ArrayList()
        arrDataToday.clear()
        arrDataToday = db!!.getAllAssignTasks("Today")

        arrDataTommorow = ArrayList()
        arrDataTommorow.clear()
        arrDataTommorow = db!!.getAllAssignTasks("Tomorrow")


        arrDataUpComming = ArrayList()
        arrDataUpComming.clear()
        arrDataUpComming = db!!.getAllAssignTasks("Upcomming")
        setAdapter()
    }


    private fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = TaskAdapter(this, arrDataToday)
        binding.rvList.adapter = mAdapter

        binding.rvListTommorow.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = TaskAdapter(this, arrDataTommorow)
        binding.rvListTommorow.adapter = mAdapter
        mAdapter!!.notifyDataSetChanged()

        binding.rvListUpcomming.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = TaskAdapter(this, arrDataUpComming)
        binding.rvListUpcomming.adapter = mAdapter
        mAdapter!!.notifyDataSetChanged()
    }

    override fun onItemsClick(position: Int, tag: String) {

        if (tag == "Today") {
            Toast.makeText(
                this@TaskActivity,
                arrDataToday[position].assign_task_name,
                Toast.LENGTH_LONG
            ).show()
        } else if (tag == "Tomorrow") {
            Toast.makeText(
                this@TaskActivity,
                arrDataTommorow[position].assign_task_name,
                Toast.LENGTH_LONG
            ).show()
        } else if (tag == "Upcomming") {
            Toast.makeText(
                this@TaskActivity,
                arrDataUpComming[position].assign_task_name,
                Toast.LENGTH_LONG
            ).show()
        }

    }


    override fun onItemsUpdate(position: Int, tag: String, isSelected: Boolean) {
        if (tag == "Today") {
            if (isSelected) {
                task_ids.add(arrDataToday[position].task_id!!.toInt())
            } else {
                task_ids.remove(position)
            }
        } else if (tag == "Tomorrow") {
            if (isSelected) {
                task_ids.add(arrDataTommorow[position].task_id!!.toInt())
            } else {
                task_ids.remove(position)
            }
        } else if (tag == "Upcomming") {
            if (isSelected) {
                task_ids.add(arrDataUpComming[position].task_id!!.toInt())
            } else {
                task_ids.remove(position)
            }
        }

    }


}