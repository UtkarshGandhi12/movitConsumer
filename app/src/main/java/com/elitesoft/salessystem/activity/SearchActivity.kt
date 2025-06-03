package com.elitesoft.salessystem.activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.elitesoft.salessystem.adapter.SearchAdapter
import com.elitesoft.salessystem.databinding.ActivitySearchBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CustomerData

class SearchActivity : AppCompatActivity() {

    lateinit var binding: ActivitySearchBinding
    var allCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var alldata: ArrayList<CustomerData.Data> = ArrayList()
    var pendingCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var planCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var db: DatabaseHandler? = null
    var typeValue = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        typeValue = intent.getStringExtra("type").toString()
        db = DatabaseHandler(applicationContext)

        binding.backArrow.setOnClickListener {
            finish()
        }


        binding.searchView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {


                if (typeValue == "All") {
                    if (s != null) {
                        if (s.length >= 3) {
                            setAllCustomer()

                            binding.imageView.visibility = View.GONE
                            binding.empImg.visibility = View.GONE
                            binding.rvList.visibility = View.VISIBLE


                        } else {

                            binding.imageView.visibility = View.VISIBLE
                            binding.empImg.visibility = View.VISIBLE
                            binding.rvList.visibility = View.GONE

                        }
                    }

                } else if (typeValue == "Pending") {
                    if (s != null) {
                        if (s.length >= 3) {
                            setPendingCustomer()

                            binding.imageView.visibility = View.GONE
                            binding.empImg.visibility = View.GONE
                            binding.rvList.visibility = View.VISIBLE


                        } else {

                            binding.imageView.visibility = View.VISIBLE
                            binding.empImg.visibility = View.VISIBLE
                            binding.rvList.visibility = View.GONE

                        }
                    }

                } else if (typeValue == "Plan") {
                    if (s != null) {
                        if (s.length >= 3) {
                            setPlanCustomer()

                            binding.imageView.visibility = View.GONE
                            binding.empImg.visibility = View.GONE
                            binding.rvList.visibility = View.VISIBLE


                        } else {

                            binding.imageView.visibility = View.VISIBLE
                            binding.empImg.visibility = View.VISIBLE
                            binding.rvList.visibility = View.GONE

                        }
                    }

                }


            }
        })
    }


    fun setAdapter() {
        var mAdapter = SearchAdapter(applicationContext, alldata)
        binding.rvList.adapter = mAdapter
    }

    fun setAllCustomer() {
        allCustomer = ArrayList()
        allCustomer = db!!.getAllCustomer()
        alldata.clear()
        alldata = ArrayList()
        alldata = allCustomer
        for (item in allCustomer) {

            setAdapter()
        }
    }

    fun setPlanCustomer() {
        planCustomer = ArrayList()
        planCustomer = db!!.getAllPlanCustomer()

        alldata.clear()
        alldata = ArrayList()
        alldata = planCustomer

        setAdapter()
    }

    fun setPendingCustomer() {
        pendingCustomer = ArrayList()
        pendingCustomer = db!!.getPendingCustomer()

        alldata.clear()
        alldata = ArrayList()
        alldata = pendingCustomer

        setAdapter()
    }

}