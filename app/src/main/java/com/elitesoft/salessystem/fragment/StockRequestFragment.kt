package com.elitesoft.salessystem.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.StockRequestDetailActivity
import com.elitesoft.salessystem.adapter.CommonAdapter
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.FragmentStockRequestBinding
import com.elitesoft.salessystem.databinding.RowStockListItemBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.LoadData
import com.elitesoft.salessystem.model.Order
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar


/**
 * A simple [Fragment] subclass.
 * Use the [StockRequestFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class StockRequestFragment : Fragment() {

    lateinit var binding: FragmentStockRequestBinding
    var allOrderList: ArrayList<Order> = ArrayList()
    private var mAdapter: CommonAdapter<Order>? = null
    var db: DatabaseHandler? = null
    var mPreferenceManager: SharedPreferenceManager? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_stock_request, container, false
        )

        db = DatabaseHandler(requireContext())
        mPreferenceManager = SharedPreferenceManager(requireContext())

        setData()
        setUpRecycler()

        binding.btnSync.setOnClickListener {
            getLoadList()
        }

        return binding.root
    }

    fun setData() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        var orderdate = "$year" + "-" + String.format(
            "%02d",
            month + 1
        ) + "-" + String.format("%02d", day)

        var allOrderListTemp: ArrayList<Order> = ArrayList()
        allOrderListTemp = java.util.ArrayList()
        allOrderListTemp.clear()

        allOrderList = ArrayList()
        allOrderList.clear()
        allOrderListTemp = db!!.getAllLoadRequestList()
        // allOrderList = db!!.getAllLoadRequestList(orderdate)

        Log.e("orderlisr", Gson().toJson(allOrderListTemp))
        for (allsend in allOrderListTemp) {
           // var str_date = allsend.orderDate!!.split(" ")
            // if (str_date[0] == orderdate) {
            allOrderList.add(allsend)
            //}
        }

    }

    private fun setUpRecycler() {

        binding!!.rvList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)

        mAdapter = object : CommonAdapter<Order>(allOrderList!!) {
            override fun onBind(holder: CommonViewHolder, position: Int) {
                if (holder.binding is RowStockListItemBinding) {
                    val mData = allOrderList!![position]
                    (holder.binding as RowStockListItemBinding).item = mData
                    holder.binding.executePendingBindings()
                    (holder.binding as RowStockListItemBinding).tvtotal.text =
                        "Total Amount : " + Utils.getCurrency(requireActivity()) + "  " + Utils.getCurrencyFormate(
                            requireActivity()!!, if (mData.total != null) {
                                mData.total!!.toFloat()
                            } else {
                                0.0f
                            }
                        )
                    if (mData.status == "Confirm"||mData.status == "confirm") {
                        (holder.binding as RowStockListItemBinding).tvStatus.text =
                            "Status: " + "Confirmed"
                    } else {
                        (holder.binding as RowStockListItemBinding).tvStatus.text =
                            "Status: " + mData.status
                    }
                    if (mData.total == null) {
                        (holder.binding as RowStockListItemBinding).tvtotal.visibility = View.GONE
                    } else {
                        (holder.binding as RowStockListItemBinding).tvtotal.visibility =
                            View.VISIBLE
                    }

                    holder.binding.root.setOnClickListener {
                       /* startActivity(
                            Intent(requireContext(), StockRequestDetailActivity::class.java)
                                .putExtra("loadNo", mData.orderNo)
                                .putExtra("status", mData.status)
                        )*/
                        startActivity(
                            Intent(requireContext(), StockRequestDetailActivity::class.java)
                                .putExtra("loadNo", mData.stockId)
                                .putExtra("loadNoPending", mData.orderNo)
                                .putExtra("status", mData.status)
                        )
                    }
                }
            }

            override fun getItemViewType(position: Int): Int {
                return R.layout.row_stock_list_item
            }
        }

        binding.rvList.adapter = mAdapter
    }

    override fun onResume() {
        super.onResume()
        setData()
        setUpRecycler()
    }

    private fun getLoadList() {

        Log.e("API CALL", "Load Call")

        Utils.showOnlyProgressDialog(requireContext())

        var mROuteId = mPreferenceManager!!.getString(Constants.ROUTEID)
        var mSalesman = mPreferenceManager!!.getUserId()

        var mURL = MyApplication.LOAD_LIST + mROuteId + "/" + mSalesman
        System.out.println("URL0->"+mURL)


        ApiClient.getClient(requireContext()).getLoadList(mURL)
            .enqueue(object : Callback<LoadData> {
                override fun onResponse(
                    call: Call<LoadData>,
                    response: Response<LoadData>
                ) {
                    Log.e("response", Gson().toJson(response.body()))
                    if (response.isSuccessful) {

                        if (response.body()!!.status == 1) {
                            db!!.insertLoad(response.body()!!.data)
                        }
                    }

                    Utils.dismissDialog()
                    setData()
                    setUpRecycler()
                }

                override fun onFailure(call: Call<LoadData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    Utils.dismissDialog()
                }
            })
    }

}