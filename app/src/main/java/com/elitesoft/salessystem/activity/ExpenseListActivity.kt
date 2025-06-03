package com.elitesoft.salessystem.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityDepoSupplyBinding
import com.elitesoft.salessystem.databinding.ActivityExpenseListBinding
import com.elitesoft.salessystem.databinding.RowDepoSupplyListItemBinding
import com.elitesoft.salessystem.databinding.RowExpenseListItemBinding
import com.elitesoft.salessystem.model.Expense
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.utils.Utils

class ExpenseListActivity : BaseActivity() {

    lateinit var binding: ActivityExpenseListBinding
    private var mAdapter: CommonAdapter<Expense>? = null
    var allList: ArrayList<Expense> = ArrayList()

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
        setToolbarTitle("Expense List")
        setNavigationView()
        showAddButton()

        getData()

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, ExpenseAddActivity::class.java)
            )
        }
    }

    private fun getData() {
        allList.clear()
        allList = db!!.getAllExpenseList()

        setUpRecycler()
    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Expense>(allList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowExpenseListItemBinding) {
                    val mData = allList!![position]
                    (holder.binding as RowExpenseListItemBinding).item = mData

                    (holder.binding as RowExpenseListItemBinding).txtAmt.text = "Amount : " + Utils.getCurrencyFormate2(
                        mActivity = this@ExpenseListActivity,
                        allList.get(position).amount!!.toDouble()
                    )
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_expense_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()

        getData()

    }

}