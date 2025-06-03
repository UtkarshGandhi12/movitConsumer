package com.elitesoft.salessystem.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityDepoSupplyBinding
import com.elitesoft.salessystem.databinding.RowDepoSupplyListItemBinding
import com.elitesoft.salessystem.databinding.RowStockListItemBinding
import com.elitesoft.salessystem.model.Order

class DepoSupplyActivity : BaseActivity() {

    lateinit var binding: ActivityDepoSupplyBinding
    var allOrderList: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDepoSupplyBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Depo Supply")
        setNavigationView()
        showAddButton()

        setData()
        setUpRecycler()

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, AddStockActivity::class.java)
                    .putExtra("Type", "Depo")
            )
        }
    }

    fun setData() {
        var mOrder = Order()
        mOrder.orderNo = "SMO10001"
        mOrder.total = "200"
        mOrder.orderDate = "20/02/2022"
        allOrderList.add(mOrder)
    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allOrderList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowDepoSupplyListItemBinding) {
                    val mData = allOrderList!![position]
                    (holder.binding as RowDepoSupplyListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_depo_supply_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }
}