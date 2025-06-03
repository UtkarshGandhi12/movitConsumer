package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.databinding.ActivityReturnListBinding
import com.elitesoft.salessystem.databinding.RowReturnListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.utils.Utils

class ReturnListActivity : BaseActivity() {

    lateinit var binding: ActivityReturnListBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var allReturn: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReturnListBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()
    }

    private fun init() {
        setToolbarTitle("Return Order List")
        showAddButton()

        customerCode = intent.getStringExtra("customerCoe").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        baseBinding.btnAdd.setOnClickListener {

            showReturnOptionsDialog(this) { selectedOption ->
                when (selectedOption) {
                    "Return" -> {
                        // Handle "Return" logic
                        startActivity(
                            Intent(this, AddStockActivity::class.java)
                                .putExtra("Type", "Return")
                                .putExtra("customerCode", customerCode)
                        )
                    }

                    "Return with FDN" -> {
                        // Handle "Return with FDN" logic
                        if (Utils.isNetworkAvailable(this)) {
                            showAlertDialog(mCustomer!!.customerCode)
                        } else {
                            Utils.displayAlert(
                                this@ReturnListActivity,
                                "Network not available.please connect with network for fetch the details."
                            )
                        }
                    }
                }
            }
        }
    }

    private fun showAlertDialog(customerCode: String) {
        // Inflate the dialog with custom view
        val dialogView = layoutInflater.inflate(R.layout.dialog_edittext, null)
        val editText = dialogView.findViewById<EditText>(R.id.editText)

        // Build the AlertDialog
        val dialogBuilder = AlertDialog.Builder(this)
            .setTitle("Return with FDN")
            .setMessage("Enter FDN Number")
            .setView(dialogView)
            .setPositiveButton("Submit") { dialog, which ->
                // Handle the positive button click
                val enteredText = editText.text.toString()
                //enteredText="22589059220416126738"
                // Do something with enteredText
                if (enteredText == "") {
                    Toast.makeText(this, "Please enter FDN number.", Toast.LENGTH_LONG).show()
                } else {
                    dialog.dismiss()
                    startActivity(
                        Intent(this, ReturnWithFdnActivity::class.java)
                            .putExtra("Type", "Return")
                            .putExtra("customerCode", customerCode)
                            .putExtra("FDN", enteredText)
                    )
                }
            }


        // Show the dialog
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
    }

    fun showReturnOptionsDialog(context: Context, onOptionSelected: (String) -> Unit) {
        val options = arrayOf("Return", "Return with FDN")

        val builder = AlertDialog.Builder(context)
        builder.setTitle("Choose an option")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> onOptionSelected("Return")
                    1 -> onOptionSelected("Return with FDN")
                }
            }
            .setCancelable(true)
            .show()
    }

    private fun getData() {
        allReturn.clear()
        allReturn = db!!.getAllCustomerReturnList(mCustomer!!.customerId.toString())

        setAdapter()
    }

    fun setAdapter() {
        binding!!.rvList.layoutManager =
            LinearLayoutManager(me, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allReturn!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowReturnListItemBinding) {
                    val mData = allReturn!![position]
                    (holder.binding as RowReturnListItemBinding).item = mData
                    (holder.binding as RowReturnListItemBinding).tvOrderDate.text =
                        "Return Amount :" + Utils.getCurrencyFormate(
                            this@ReturnListActivity,
                            mData.total!!.toFloat()
                        )
                    (holder.binding as RowReturnListItemBinding).status.visibility = View.GONE
                    holder.binding.executePendingBindings()

                    holder.binding.root.setOnClickListener {
                        startActivity(
                            Intent(this@ReturnListActivity, InvoiceDetailActivity::class.java)
                                .putExtra("orderNo", mData.orderNo)
                                .putExtra("Type", "Return")
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_return_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }
}