package com.elitesoft.salessystem.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.databinding.ActivityDepoSupplyBinding
import com.elitesoft.salessystem.databinding.ActivityExpenseListBinding
import com.elitesoft.salessystem.databinding.RowCashListItemBinding
import com.elitesoft.salessystem.databinding.RowDepoSupplyListItemBinding
import com.elitesoft.salessystem.databinding.RowExpenseListItemBinding
import com.elitesoft.salessystem.model.CashDeposit
import com.elitesoft.salessystem.model.CashDepositData
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.model.PaymentCollectionData
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CashDepositListActivity : BaseActivity() {

    lateinit var binding: ActivityExpenseListBinding
    private var mAdapter: CommonAdapter<CashDeposit>? = null
    var allList: ArrayList<CashDeposit> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpenseListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Cash Deposit List")
        setNavigationView()
        showAddButton()

        getData()

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, CashDepositActivity::class.java)
            )
        }

        binding.btnSync.setOnClickListener {
            getCashDepositList()
        }
    }

    private fun getData() {
        allList.clear()
        allList = db!!.getAllCashDepositList()
        allList.reverse()

        setUpRecycler()
    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<CashDeposit>(allList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowCashListItemBinding) {
                    val mData = allList!![position]
                    (holder.binding as RowCashListItemBinding).item = mData

                    (holder.binding as RowCashListItemBinding).txtAmt.text =
                        "Amount : " + Utils.getCurrencyFormate2(
                            mActivity = this@CashDepositListActivity,
                            allList.get(position).deposit_amount!!.toDouble()
                        )
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_cash_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()

        getData()

    }

    private fun getCashDepositList() {
        showOnlyProgressDialog()
        Log.e("API CALL", "Cash Call")

        var mURL =
            MyApplication.CASHDEPOSIT_LIST + mPreferenceManager!!.getString(Constants.TRIPID)
        System.out.println("url--> " + mURL)

        ApiClient.getClient(this).getCashDepositList(mURL)
            .enqueue(object : Callback<CashDepositData> {
                override fun onResponse(
                    call: Call<CashDepositData>,
                    response: Response<CashDepositData>
                ) {
                    if (response.isSuccessful) {
                        Log.e("PayColl CALL", response.body()!!.data.toString())
                        if (response.body()!!.status == 1) {
                            //db!!.deleteCashdeposit()
                            db!!.deleteCashdeposit1()
                            db!!.insertCashDepositList(response.body()!!.data)

                        }

                    }
                    dismissDialog()
                    getData()
                }

                override fun onFailure(call: Call<CashDepositData>, error: Throwable) {
                    //Utils.logData(this@ManagmentDashboardFragment, "Order Type Failed")
                    dismissDialog()
                }
            })
    }

}