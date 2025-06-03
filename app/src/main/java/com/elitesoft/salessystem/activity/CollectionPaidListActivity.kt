package com.elitesoft.salessystem.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityInvoiceListBinding
import com.elitesoft.salessystem.databinding.RowAllCollectionListItemBinding
import com.elitesoft.salessystem.directorRole.RouteCollection.RouteCollectionDetailsActivity
import com.elitesoft.salessystem.model.Collection
import com.elitesoft.salessystem.model.CustomerData

class CollectionPaidListActivity : BaseActivity() {

    lateinit var binding: ActivityInvoiceListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allInvoice: ArrayList<Collection> = ArrayList()
    private var mAdapter: CommonAdapter<Collection>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()

    }

    private fun init() {
        setToolbarTitle("Collection List")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        baseBinding.btnAdd.setOnClickListener {
            startActivity(
                Intent(this, CollectionListActivity::class.java)
                    .putExtra("customerCoe", mCustomer!!.customerCode)
            )
        }
    }

    private fun getData() {
        allInvoice.clear()
        allInvoice = db!!.getAllCustCollectionDetail(mCustomer!!.customerId.toString())

        setAdapter()
    }


    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Collection>(allInvoice!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowAllCollectionListItemBinding) {
                    val mData = allInvoice!![position]
                    (holder.binding as RowAllCollectionListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowAllCollectionListItemBinding).tvOrderDate.visibility=View.GONE
                    (holder.binding as RowAllCollectionListItemBinding).tvInvoiceDate.text =
                        "Collection Amount : " + mData.paidAmt

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(this@CollectionPaidListActivity, PartialCollectionDetailsActivity::class.java)
                                .putExtra("orderNo", mData.invoiceNo)
                                .putExtra("collectionNo", mData.collectionNo)
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_all_collection_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }
}