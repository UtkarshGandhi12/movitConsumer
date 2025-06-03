package com.elitesoft.salessystem.activity.managmentDashboard

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.Window
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.RouteAdapter
import com.elitesoft.salessystem.databinding.DialogSearchableRouteBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.interfaces.OnItemUpdateListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.RouteList
import com.google.gson.Gson
import java.util.*

class RouteActivity : Activity(), OnItemClickListener, OnItemUpdateListener {

    private val filterCode = 200
    private val TAG: String = "RouteActivity"
    lateinit var binding: DialogSearchableRouteBinding
    var mAdapter: RouteAdapter? = null
    var arrDataRoute: ArrayList<RouteList> = ArrayList()
    var region_ids: ArrayList<String> = ArrayList()
    var region_name: ArrayList<String> = ArrayList()
    var region_id = ""
    var graph = ""

    var db: DatabaseHandler? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setFinishOnTouchOutside(false)
        binding = DataBindingUtil.setContentView(this, R.layout.dialog_searchable_route)

        /*val metrics = resources.displayMetrics
        val screenWidth = (metrics.widthPixels * 0.90).toInt()
        val screenHeight = (metrics.heightPixels * 0.90).toInt()

        window.setLayout(screenWidth, screenHeight)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))*/
        db = DatabaseHandler(this)


        init()
    }

    private fun init() {
        region_id = intent.getStringExtra("regionId")!!
        graph = intent.getStringExtra("graph")!!
        getData()

        binding.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                mAdapter!!.filter!!.filter(s)
            }

            override fun afterTextChanged(s: Editable) {}
        })

        binding.btnCancel.visibility = View.GONE
        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnSubmit.setOnClickListener {

            if (region_name.isEmpty()) {
                binding.tvMsg.visibility = View.VISIBLE
            } else {
                val returnIntent = Intent()
                returnIntent.putExtra("route_ids", Gson().toJson(region_ids))
                returnIntent.putExtra("graph", graph)
                returnIntent.putExtra("route_name", region_name.toString())
                setResult(RESULT_OK, returnIntent)
                finish()
            }

        }

    }

    private fun getData() {
        arrDataRoute = ArrayList()
        arrDataRoute.clear()
        val routeList = RouteList()
        routeList.routeId = "0"
        routeList.route_name = "Select All"
        routeList.route_code = "0"

        arrDataRoute.add(routeList)
        arrDataRoute = db!!.getAllRoutes(region_id)
        arrDataRoute.add(routeList)
        arrDataRoute.reverse()
        setAdapter()
    }

    private fun setAdapter() {
        binding.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mAdapter = RouteAdapter(this, arrDataRoute)
        binding.rvList.adapter = mAdapter
        mAdapter!!.notifyDataSetChanged()
    }

    override fun onItemsClick(position: Int, tag: String) {


    }

 /*   override fun onItemsUpdate(position: Int, tag: String, isSelected: Boolean) {
        val selectedRoutes = mAdapter!!.getSelectedItems()
        for (route in selectedRoutes) {
            //Log.d("Selected Route", "ID: ${route.routeId}, Name: ${route.routeName}")
            System.out.println("Name-->"+route.route_name)

            if (isSelected) {
                if (route.route_name == "Select All") {
                    for (arr in arrDataRoute) {
                        region_ids.add(arr.routeId!!)
                        region_name.add(arr.route_name!!)
                    }
                    val returnIntent = Intent()
                    returnIntent.putExtra("route_ids", Gson().toJson(region_ids))
                    returnIntent.putExtra("graph", graph)
                    returnIntent.putExtra("route_name", region_name.toString())
                    setResult(RESULT_OK, returnIntent)
                    finish()

                } else {
                    region_ids.add(route.routeId!!)
                    region_name.add(route.route_name!!)
                }

            } else {
                if (route.route_name == "Select All") {
                    for (arr in arrDataRoute) {
                        region_ids.remove(arr.routeId!!)
                        region_name.remove(arr.route_name!!)
                    }
                } else {
                    region_ids.removeAt(position)
                    region_name.removeAt(position)
                }
            }

        }


    }*/

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onItemsUpdate(position: Int, tag: String, isSelected: Boolean) {
        val selectedRoutes = mAdapter!!.getSelectedItems()

        selectedRoutes.forEach { route ->
            println("Name --> ${route.route_name}")

            //if (isSelected) {
                if (route.route_name == "Select All") {
                    region_ids.clear()
                    region_name.clear()

                    arrDataRoute.forEach { arr ->
                        region_ids.add(arr.routeId.toString())
                        region_name.add(arr.route_name.toString())
                    }

                    val returnIntent = Intent().apply {
                        putExtra("route_ids", Gson().toJson(region_ids))
                        putExtra("graph", graph)
                        putExtra("route_name", region_name.toString())
                    }
                    setResult(RESULT_OK, returnIntent)
                    finish()

                } else {
                    if (!region_ids.contains(route.routeId)) {
                        region_ids.add(route.routeId.toString())
                        region_name.add(route.route_name.toString())
                    }
                }

            } /*else {
                if (route.route_name == "Select All") {
                    region_ids.clear()
                    region_name.clear()
                } else {
                    region_ids.removeIf { it == route.routeId }
                    region_name.removeIf { it == route.route_name }
                }
            }*/
        //}
    }



}