package com.elitesoft.salessystem.fragment

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.activity.AddCustomerActivity
import com.elitesoft.salessystem.activity.CollectionListActivity
import com.elitesoft.salessystem.activity.CustomerDetailActivity
import com.elitesoft.salessystem.activity.DeliveryListActivity
import com.elitesoft.salessystem.activity.EditCustomerActivity
import com.elitesoft.salessystem.activity.InvoiceListActivity
import com.elitesoft.salessystem.activity.LoginActivity
import com.elitesoft.salessystem.activity.OrderListActivity
import com.elitesoft.salessystem.activity.ReturnListActivity
import com.elitesoft.salessystem.activity.SurveyListActivity
import com.elitesoft.salessystem.activity.ViewCustomerShopMapActivity
import com.elitesoft.salessystem.adapter.CustomerAdapter
import com.elitesoft.salessystem.adapter.CustomerAdapterPending
import com.elitesoft.salessystem.common.AppConstants
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.common.Constants.SALESMAN_PASSWORD
import com.elitesoft.salessystem.common.MyApplication
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.FragmentCustomerBinding
import com.elitesoft.salessystem.interfaces.OnItemClickListener
import com.elitesoft.salessystem.interfaces.OnMapItemClickListener
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.ItemData
import com.elitesoft.salessystem.model.ShopCloseReasonData
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.model.VisitedList
import com.elitesoft.salessystem.restAPI.ApiClient
import com.elitesoft.salessystem.utils.Utils
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.google.gson.JsonIOException
import com.google.gson.JsonObject
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CustomerFragment : Fragment(), OnItemClickListener, OnMapItemClickListener {

    lateinit var binding: FragmentCustomerBinding
    var allCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var planCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var pendingCustomer: ArrayList<CustomerData.Data> = ArrayList()
    var alldata: ArrayList<CustomerData.Data> = ArrayList()
    var mType = "Plan"
    var db: DatabaseHandler? = null
    var mPreferenceManager: SharedPreferenceManager? = null
    var mAdapter: CustomerAdapter? = null
    var mPendingAdapter: CustomerAdapterPending? = null
    private var arrData: ArrayList<Transaction> = ArrayList<Transaction>()
    private var arrPendingData: ArrayList<CustomerData.Data> = ArrayList<CustomerData.Data>()
    private val ARGUMENT_SYNC = "sync"
    var syncValue: Boolean = false

    private lateinit var scanner: GmsBarcodeScanner
    private var baseActivity: BaseActivity? = null
    var arrPaymentTerm: ArrayList<ShopCloseReasonData.Data> = ArrayList()
    var arrTerm = arrayOfNulls<String>(0)

    fun newInstance(encounter: Boolean): CustomerFragment {
        val fragment: CustomerFragment = CustomerFragment()
        val bundle = Bundle()
        bundle.putBoolean(ARGUMENT_SYNC, encounter)
        fragment.arguments = bundle
        return fragment
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is BaseActivity) {
            baseActivity = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        baseActivity!!.baseBinding.btnScanQr.visibility = View.GONE
        baseActivity!!.baseBinding.btnMap.visibility = View.GONE
        baseActivity = null
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_customer, container, false
        )

        db = DatabaseHandler(requireContext())
        arrData = db!!.getAllTransactions()
        arrPendingData.clear()
        arrPendingData = db!!.getPendingCustomer()

        if (arguments?.containsKey(ARGUMENT_SYNC) == true) {
            syncValue = arguments?.getBoolean(ARGUMENT_SYNC)!!
            Log.d("faukd", "onCreateView: $syncValue")
        }

        if (arrPendingData.isNotEmpty()) {
            binding.txtPendingCount.text = arrPendingData.size.toString()
        } else {
            binding.txtPendingCount.text = "0"
        }

        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        scanner = GmsBarcodeScanning.getClient(requireContext(), options)

        getShopCloseReason()

        //Plan Cust Count
        planCustomer = ArrayList()
        planCustomer.clear()
        planCustomer = db!!.getAllPlanCustomer()

        if (planCustomer.isNotEmpty()) {
            binding.textView.text = planCustomer.size.toString()

        } else {
            binding.textView.text = "0"
        }


        //All Cust Count
        allCustomer = ArrayList()
        allCustomer.clear()
        allCustomer = db!!.getAllCustomer()

        if (allCustomer.isNotEmpty()) {
            binding.txtAllCount.text = allCustomer.size.toString()

        } else {
            binding.txtAllCount.text = "0"
        }

        binding.btnSync.visibility = View.VISIBLE
        mPreferenceManager = SharedPreferenceManager(requireContext())

        baseActivity!!.baseBinding.btnScanQr.visibility = View.VISIBLE
        baseActivity!!.baseBinding.btnMap.visibility = View.VISIBLE

        baseActivity!!.baseBinding.btnScanQr.setOnClickListener {
            startScanning()
        }

        binding.btnAll.setOnClickListener {
            binding.btnSync.visibility = View.VISIBLE
            mType = "All"
            setAllCustomer()
            binding.txtAll.setTextColor(Color.WHITE)
            binding.txtPlan.setTextColor(resources.getColor(R.color.colorText))
            binding.ivPlan.setColorFilter(resources.getColor(R.color.colorText))

            binding.txtPending.setTextColor(resources.getColor(R.color.colorText))
            binding.ivPending.setColorFilter(resources.getColor(R.color.colorText))
            binding.ivAll.setColorFilter(resources.getColor(R.color.colorWhite))
            binding.btnAll.setBackgroundResource(R.drawable.selected_rectangle_bg)
            binding.btnPlan.setBackgroundResource(R.drawable.white_rectangle_bg)
            binding.btnPending.setBackgroundResource(R.drawable.white_rectangle_bg)
        }

        binding.btnPending.setOnClickListener {
            binding.btnSync.visibility = View.VISIBLE
            mType = "Pending"
            setPendingCustomer()
            binding.txtPending.setTextColor(Color.WHITE)
            binding.txtPlan.setTextColor(resources.getColor(R.color.colorText))
            binding.txtAll.setTextColor(resources.getColor(R.color.colorText))
            binding.ivAll.setColorFilter(resources.getColor(R.color.colorText))
            binding.ivPlan.setColorFilter(resources.getColor(R.color.colorText))

            binding.ivPending.setColorFilter(resources.getColor(R.color.colorWhite))
            binding.btnPending.setBackgroundResource(R.drawable.selected_rectangle_bg)
            binding.btnAll.setBackgroundResource(R.drawable.white_rectangle_bg)
            binding.btnPlan.setBackgroundResource(R.drawable.white_rectangle_bg)
        }

        binding.btnPlan.setOnClickListener {
            binding.btnSync.visibility = View.VISIBLE
            mType = "Plan"
            setPlanCustomer()
            binding.txtPlan.setTextColor(Color.WHITE)
            binding.txtPlan.setTextColor(Color.WHITE)
            binding.txtAll.setTextColor(resources.getColor(R.color.colorText))
            binding.ivAll.setColorFilter(resources.getColor(R.color.colorText))
            binding.txtPending.setTextColor(resources.getColor(R.color.colorText))
            binding.ivPending.setColorFilter(resources.getColor(R.color.colorText))

            binding.ivPlan.setColorFilter(resources.getColor(R.color.colorWhite))
            binding.btnPlan.setBackgroundResource(R.drawable.selected_rectangle_bg)

            binding.btnAll.setBackgroundResource(R.drawable.white_rectangle_bg)
            binding.btnPending.setBackgroundResource(R.drawable.white_rectangle_bg)
        }

        binding.btnAddCustomer.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), AddCustomerActivity::class.java)
            )
        }

        binding.btnSync.setOnClickListener {
            /* if (mType.equals("All")) {
                 getCustomerList()
             } else if (mType.equals("Plan")) {
                 getPlannedCustomerList()
             } else {
                 getPendingCustomerList()
             }*/
            getCustomerList()

        }
        setPlanCustomer()

//        binding.edtSearchs.setOnClickListener {
//            var intent=Intent(requireActivity(),SearchActivity::class.java)
//            intent.putExtra("type",mType)
//            startActivity(intent)
//        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int,
            ) {
            }

            override fun onTextChanged(
                s: CharSequence, start: Int,
                before: Int, count: Int,
            ) {
                if (mType == "All") {
                    mAdapter!!.filter!!.filter(s)
                } else if (mType == "Plan") {
                    mAdapter!!.filter!!.filter(s)
                } else {
                    if (arrPendingData.size > 0)
                        mPendingAdapter!!.filter!!.filter(s)
                }

            }
        })



        return binding.root
    }

    private fun getShopCloseReason() {
        arrPaymentTerm.clear()
        arrPaymentTerm = db!!.getAllShopCloseReason()
        arrTerm = arrayOfNulls<String>(arrPaymentTerm.size)
        //  arrTerm = arrayOfNulls<String>(0)
        var i = 0
        if (arrPaymentTerm.isNotEmpty()) {
            for (mExp in arrPaymentTerm) {
                arrTerm[i] = mExp.resonName.toString()
                i++
            }
        }
    }

    private fun startScanning() {
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                var rawValue = barcode.rawValue
                // rawValue="EDS999"
                // Toast.makeText(context, rawValue, Toast.LENGTH_SHORT).show()

                var mCustomer: CustomerData.Data? = null

                allCustomer = ArrayList()
                allCustomer.clear()
                allCustomer = db!!.getAllCustomer()

                for (mCus in allCustomer!!) {
                    if (mCus.EDS_customer_from == rawValue) {
                        mCustomer = mCus
                        break
                    }
                }
                if (mCustomer == null) {
                    Utils.displayAlert(requireContext(), "Customer not found.")
                } else {
                    shopDialog(mCustomer!!, 0)
                }

            }
            .addOnCanceledListener {
                Toast.makeText(context, "Scanning canceled", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Scanning failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }


    fun setAdapter() {

        mAdapter = CustomerAdapter(this, alldata, arrData)
        binding.rvList.adapter = mAdapter
        mAdapter!!.notifyDataSetChanged()
        val planCustomerSize = CustomerAdapter(this, alldata, arrData).itemCount
        Log.d("plancustomerSize", "setAdapter: $planCustomerSize")
    }

    fun setPendingAdapter() {

        mPendingAdapter = CustomerAdapterPending(this, arrPendingData)
        binding.rvList.adapter = mPendingAdapter
        mPendingAdapter!!.notifyDataSetChanged()
        val planCustomerSize = CustomerAdapterPending(this, arrPendingData).itemCount
        Log.d("plancustomerSize", "setAdapter: $planCustomerSize")
    }

    fun setAllCustomer() {
        allCustomer = ArrayList()
        allCustomer = db!!.getAllCustomer()

        alldata.clear()
        alldata = ArrayList()
        alldata = allCustomer
        //  db!!.deletePendingCustomer("")
        for (item in allCustomer) {
            for (item_pending in arrPendingData) {
                if (item_pending.customerCode == item.customerCode) {
                    db!!.deletePendingCustomer(item_pending.customerCode)
                }
            }

            Log.e("latlng", item.latitude.toString())

        }
        setAdapter()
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
        pendingCustomer.clear()
        pendingCustomer = db!!.getPendingCustomer()

        arrPendingData.clear()
        arrPendingData = db!!.getPendingCustomer()


        alldata.clear()
        alldata = ArrayList()
        alldata = pendingCustomer

        if (arrPendingData.isNotEmpty()) {
            binding.txtPendingCount.text = arrPendingData.size.toString()
        } else {
            binding.txtPendingCount.text = "0"
        }


//        setAdapter()
        setPendingAdapter()
    }

    override fun onItemsClick(position: Int, tag: String) {

        var mCustomer: CustomerData.Data? = null

        if (!mType.equals("Pending")) {
            for (mCus in alldata!!) {
                if (mCus.customerId == position) {
                    mCustomer = mCus
                    break
                }
            }
            shopDialog(mCustomer!!, 0)
        } else {
//            displayAlertOrder(requireActivity(),"Customer pending for Approval!")
            for (mCus in alldata!!) {
                if (mCus.customerId == position) {
                    mCustomer = mCus
                    break
                }
            }
            requireContext().startActivity(
                Intent(requireContext(), EditCustomerActivity::class.java)
                    .putExtra("customer_code", mCustomer!!.customerCode)
                    .putExtra("type", "Pending")
            )
        }

//
    }

    fun displayAlertOrder(mContext: Context, message: String) {
        val alertDialogBuilder = AlertDialog.Builder(mContext)
        alertDialogBuilder.setTitle("Alert")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Ok") { dialog, which ->
                dialog.dismiss()


            }

        // create alert dialog
        val alertDialog = alertDialogBuilder.create()
        // show it
        alertDialog.show()
    }

    private fun showBottomDialog(mCustomer: CustomerData.Data) {

        var bottomSheetDialog: BottomSheetDialog = BottomSheetDialog(requireActivity())
        bottomSheetDialog.setContentView(R.layout.bottom_customer_item_popup)

        val btnSale = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnSale)
        val btnOrder = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnOrder)
        val btnDelivery = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnDelivery)
        val btnCollection = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnCollection)
        val btnReturn = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnReturn)
        val btnExchange = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnExchange)
        val btnComplaint = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnComplain)
        val btnSurvey = bottomSheetDialog.findViewById<LinearLayout>(R.id.btnSurvey)


        var allItemList: ArrayList<ItemData.Data> = ArrayList()
        allItemList = db!!.getAllVanStockSaleItem()

        if (allItemList.isEmpty()) {
            btnSale!!.alpha = 0.5f
            btnSale!!.isClickable = false
            btnSale!!.isEnabled = false

            btnCollection!!.alpha = 0.5f
            btnCollection!!.isClickable = false
            btnCollection!!.isEnabled = false

            btnDelivery!!.alpha = 0.5f
            btnDelivery!!.isClickable = false
            btnDelivery!!.isEnabled = false

            btnExchange!!.alpha = 0.5f
            btnExchange!!.isClickable = false
            btnExchange!!.isEnabled = false

        }

        btnSale!!.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), InvoiceListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnOrder!!.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), OrderListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnDelivery!!.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), DeliveryListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnCollection!!.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), CollectionListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnReturn!!.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), ReturnListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        btnExchange!!.setOnClickListener {

        }

        btnComplaint!!.setOnClickListener {

        }

        btnSurvey!!.setOnClickListener {
            requireContext().startActivity(
                Intent(requireContext(), SurveyListActivity::class.java)
                    .putExtra("customerCoe", mCustomer.customerCode)
            )
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun shopDialog(mCustomer: CustomerData.Data, isVisited: Int) {
        val mCustomSpaceDialog: Dialog
        try {
            mCustomSpaceDialog = Dialog(requireActivity())
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.shop_popup_view)
            Log.e("visit customer", Gson().toJson(mCustomer))
            mCustomSpaceDialog.findViewById<View>(R.id.rl_close).setOnClickListener {

                var uespass = Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
//                    LatLng(25.0000,72.000)
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                )
                /* if (!uespass) {
                     showPasswordDialog(mCustomer, "close", uespass)
                     mCustomSpaceDialog.dismiss()
                     return@setOnClickListener
                 }*/
                mCustomSpaceDialog.dismiss()
                setData(mCustomer, "close", uespass)
            }

            mCustomSpaceDialog.findViewById<View>(R.id.rl_open).setOnClickListener {
                var uespass = Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                );
                /* if (!uespass) {
                     showPasswordDialog(mCustomer, "open", uespass)
                     mCustomSpaceDialog.dismiss()
                     return@setOnClickListener
                 }*/
                mCustomSpaceDialog.dismiss()

                setData(mCustomer, "open", uespass)


            }

            mCustomSpaceDialog.findViewById<View>(R.id.rl_close).setOnClickListener {
                var uespass = Utils.getDistance(
                    db!!.getLastVisitedLocation(mPreferenceManager!!.getUserId()!!),
                    LatLng(AppConstants.Latitude.toDouble(), AppConstants.Longitude.toDouble())
                );
                if (!uespass) {
                    showPasswordDialog(mCustomer, "close", uespass)
                    mCustomSpaceDialog.dismiss()
                    return@setOnClickListener
                }
                mCustomSpaceDialog.dismiss()

                // setData(mCustomer, "close", uespass)
                shopCloseDialog(mCustomer, "close", uespass)

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var reason: String = ""
    lateinit var edt_comment: EditText
    lateinit var lytReason: LinearLayout
    lateinit var tvShopCloseReason: TextView
    var mPaymentTermId = ""
    private var builder: androidx.appcompat.app.AlertDialog.Builder? = null
    private fun shopCloseDialog(mCustomer: CustomerData.Data, isOpen: String, uespass: Boolean) {
        val mCustomSpaceDialog: Dialog
        try {


            mCustomSpaceDialog = Dialog(requireActivity())
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.close_popup_view)

            edt_comment = mCustomSpaceDialog.findViewById(R.id.edt_comment) as EditText
            lytReason = mCustomSpaceDialog.findViewById(R.id.lytShopclose) as LinearLayout
            tvShopCloseReason = mCustomSpaceDialog.findViewById(R.id.txtShopCloseReason) as TextView

            lytReason.setOnClickListener {
                builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
                builder!!.setTitle("Select Shop Close Reason")
                builder!!.setItems(arrTerm,
                    DialogInterface.OnClickListener { dialog, which ->
                        tvShopCloseReason.text = arrPaymentTerm.get(which).resonName
                        mPaymentTermId = arrPaymentTerm.get(which).id!!.toString()
                        val selectedReason =
                            arrPaymentTerm[which].resonName.trim().replace("\u2060", "")
                        if (selectedReason.equals("Other", ignoreCase = true)) {
                            edt_comment.visibility = View.VISIBLE
                        } else {
                            edt_comment.visibility = View.GONE
                        }

                        /*  if(arrPaymentTerm.get(which).resonName.toString()=="Other"){
                              edt_comment.visibility=View.VISIBLE
                          }else{
                              edt_comment.visibility=View.GONE
                          }*/

                    })

                // create and show the alert dialog
                // create and show the alert dialog

                val dialog = builder!!.create()
                dialog.show()
            }

            mCustomSpaceDialog.findViewById<View>(R.id.btn_cancel).setOnClickListener {

                mCustomSpaceDialog.dismiss()
            }

            mCustomSpaceDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {
                reason = edt_comment.text.toString()
                setData(mCustomer, "close", uespass)
                mCustomSpaceDialog.dismiss()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setData(mCustomer: CustomerData.Data, isOpen: String, uespass: Boolean) {
        var visitedId = Utils.getVisitNo(mCustomer.customerId.toString())
        val mVisited = VisitedList()
        mVisited.customerId = mCustomer.customerId.toString()
        mVisited.customerCode = mCustomer.customerCode
        mVisited.routeId = mCustomer.route_id
        mVisited.salesmanId = mPreferenceManager!!.getUserId()
        mVisited.regionId = mCustomer.region_id
        mVisited.subRegionId = mCustomer.sub_region_id
        mVisited.checkInTime = Utils.getCurrentTime()
        mVisited.checkOutime = Utils.getCurrentTime()
        mVisited.shopOpen = if (isOpen.equals("open")) "1" else "0"
        mVisited.usedPass = if (uespass) "0" else "1"
        mVisited.planVisit = if (mType.equals("Plan")) "1" else "0"
        mVisited.latitude = AppConstants.Latitude
        mVisited.longitude = AppConstants.Longitude
        mVisited.visitedOffId = visitedId
        mVisited.reason = reason
        mVisited.reasonId = mPaymentTermId
        db!!.insertVisitedCustomer(mVisited, if (isOpen.equals("open")) "open" else "close")

        if (isOpen.equals("open")) {
            requireContext().startActivity(
                Intent(requireContext(), CustomerDetailActivity::class.java)
                    .putExtra("customer_code", mCustomer.customerCode)
                    .putExtra("visitedId", visitedId)
            )
//            showBottomDialog(mCustomer)
        }//1026
        /*else {
            db!!.updateRoutePlanPost(visitedId!!, "0")
            val jObj = getVisitForPost()
            callPostVisitAPI(jObj!!)
            System.out.println("job-->"+jObj.toString())
        }*/
        Log.e("visited", Gson().toJson(mVisited))
        if (isOpen.equals("close")) {
            Handler().postDelayed({
                db!!.updateRoutePlanPost(visitedId!!, "0")
                val jObj = getVisitForPost()
                if (Utils.isNetworkAvailable(requireContext())) {
                    callPostVisitAPI(jObj!!)
                }

            }, 4000)
        }
    }

    var mVisitId: String? = null

    private fun callPostVisitAPI(jObj: JsonObject) {
        Log.e("Visit Body", jObj.toString())
        ApiClient.getClient(requireContext())
            .postVisit(
                jObj
            )
            .enqueue(object :
                Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    if (response.isSuccessful) {
                        Log.e("Visit Body Response", response.body().toString())

                        if (response.body() != null) {
                            val planningId = response.body()!!.getAsJsonPrimitive("Planing_id")
                            if (planningId != null) {
                                mVisitId = planningId.asString
                                db!!.updateVisitPost(
                                    jObj["id"].asString, "1", mVisitId.toString()
                                )
                            }
                        }
                    }
                    Constants.isVisitSync = false
                    requireActivity().sendBroadcast(requireActivity().intent)
                }

                override fun onFailure(call: Call<JsonObject>, error: Throwable) {
                    // Fail to Post
                    db!!.updateVisitPost(jObj["id"].asString, "2", "")
                    Constants.isVisitSync = false
                }
            })
    }

    private fun getVisitForPost(): JsonObject? {

        val jObj = JsonObject()
        val adapterSize = db!!.getPlanCustomerTotalCount()

        val mComplain = db!!.getPostCloseVisit()
        val orderNo =
            mComplain.visitedOffId // Replace with the order number you want to fetch status for
        var status: String? = null
        if (orderNo != null) {
            status = db!!.getStatusForOrder(orderNo).toString()
        }

        try {

            jObj.addProperty("total_planned_customer", "$adapterSize")
            jObj.addProperty("sold_customer", status)
            jObj.addProperty("customer_id", mComplain.customerId)
            jObj.addProperty("route_id", mComplain.routeId)
            jObj.addProperty("lat", mComplain.latitude)
            jObj.addProperty("salesman_id", mPreferenceManager!!.getUserId())
            jObj.addProperty("long", mComplain.longitude)
            jObj.addProperty("region_id", mComplain.regionId)
            jObj.addProperty("sub_region_id", mComplain.subRegionId)
            jObj.addProperty("check_in_time", mComplain.checkInTime)
            jObj.addProperty("check_out_time", mComplain.checkOutime)
            jObj.addProperty("shop_open", mComplain.shopOpen)
            jObj.addProperty("plan_visite", mComplain.planVisit)
            jObj.addProperty("used_pass ", mComplain.usedPass)
            jObj.addProperty("id", mComplain.visitedOffId)
            jObj.addProperty("reason", mComplain.reason)
            jObj.addProperty("predifined_reason_id", mComplain.reasonId)

        } catch (e: JsonIOException) {
            e.printStackTrace()
        }
        return jObj
    }

    private fun showPasswordDialog(mCustomer: CustomerData.Data, isOpen: String, uespass: Boolean) {

        val mCustomSpaceDialog: Dialog
        try {
            mCustomSpaceDialog = Dialog(requireActivity())
            mCustomSpaceDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            mCustomSpaceDialog.show()
            mCustomSpaceDialog.setCancelable(true)
            mCustomSpaceDialog.setCanceledOnTouchOutside(false)
            mCustomSpaceDialog.setContentView(R.layout.password_dialog)

            mCustomSpaceDialog.findViewById<View>(R.id.btn_confirm).setOnClickListener {
                var etpass =
                    mCustomSpaceDialog.findViewById<EditText>(R.id.edtPassword).text.toString()
                Log.e("passs", etpass)

                Log.e("passs", mPreferenceManager!!.getString(SALESMAN_PASSWORD).toString())
                if (!etpass.equals(mPreferenceManager!!.getString(SALESMAN_PASSWORD).toString())) {
                    Toast.makeText(requireContext(), "Entered wrong Password", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                }

                setData(mCustomer, isOpen, uespass)
                mCustomSpaceDialog.dismiss()
            }

            mCustomSpaceDialog.findViewById<View>(R.id.btn_cancel).setOnClickListener {
                mCustomSpaceDialog.dismiss()
                Constants.isPassReEnter = true

                startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
                    this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })

                requireActivity().finish()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun onMapItemsClick(position: Int, tag: String) {
        for (mCus in alldata!!) {
            if (mCus.customerId == position) {
                startActivity(
                    Intent(requireContext(), ViewCustomerShopMapActivity::class.java)
                        .putExtra("mCus", mCus.customerId)
                        .putExtra("mCusLat", mCus.latitude)
                        .putExtra("mCusLong", mCus.longitude)
                        .putExtra("customer_code", mCus.customerCode)
                )
            }
        }
    }

    private fun getPendingCustomerList() {

        Utils.showOnlyProgressDialog(requireContext())
        var mROuteId = mPreferenceManager!!.getUserId()
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)
        var mURL = MyApplication.PENDING_CUSTOMER_DETAILS + mCustomerType + "/" + mROuteId
        Log.e("coustomerdetaisl", mURL)
        ApiClient.getClient(requireContext()).getRouteCustomerList(mURL)
            .enqueue(object : Callback<CustomerData> {
                override fun onResponse(
                    call: Call<CustomerData>,
                    response: Response<CustomerData>,
                ) {
                    Utils.dismissDialog()
                    if (response.isSuccessful) {
                        Log.e("coustomerdetaisl", response.body().toString())

                        if (response.body()!!.status == 1) {
                            db!!.clearPendingCustomerNew()
                            db!!.insertPendingCustomerNoDuplicate(response.body()!!.data)
                            pendingCustomer = ArrayList()
                            pendingCustomer.clear()
                            // setPendingCustomer()

                            if (mType.equals("All")) {
                                setAllCustomer()
                            } else if (mType.equals("Plan")) {
                                setPlanCustomer()
                            } else {
                                setPendingCustomer()
                            }

                        } else {
                            if (mType.equals("All")) {
                                setAllCustomer()
                            } else if (mType.equals("Plan")) {
                                setPlanCustomer()
                            } else {
                                setPendingCustomer()
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                    //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                    if (mType.equals("All")) {
                        setAllCustomer()
                    } else if (mType.equals("Plan")) {
                        setPlanCustomer()
                    } else {
                        setPendingCustomer()
                    }
                }
            })
    }

    private fun getCustomerList() {
        Utils.showOnlyProgressDialog(requireContext())
        Log.e("insertcustomer", "CUstomer Call")

        var mROuteId = mPreferenceManager!!.getUserId()
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)
        var mURL = MyApplication.ROUTE_CUSTOMER_LIST + mCustomerType + "/" + mROuteId
        System.out.println("URL--> " + mURL)

        try {

            ApiClient.getClient(requireContext()).getRouteCustomerList(mURL)
                .enqueue(object : Callback<CustomerData> {
                    override fun onResponse(
                        call: Call<CustomerData>, response: Response<CustomerData>,
                    ) {

                        Log.e("counstomer_res", response.toString())
                        Log.e("counstomer_res", response.body().toString())
                        if (response.body() != null) {

                            if (response.isSuccessful) {
                                db!!.deleteCustomer()
                                Log.e(
                                    "insertcustomer",
                                    response.body()
                                        .toString() + " " + mCustomerType + "/" + mROuteId
                                )
                                if (response.body()!!.status == 1) {
                                    db!!.insertCustomer(response.body()!!.data)
                                }
                            }
                        }
                        //Utils.dismissDialog()

                        getPlannedCustomerList()


                    }

                    override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                        //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                        Utils.dismissDialog()
                        getPlannedCustomerList()
                    }
                })

        } catch (e: Exception) {
            Log.e("counstomer_e", e.toString())

        }
    }

    private fun getPlannedCustomerList() {
        Utils.showOnlyProgressDialog(requireContext())
        Log.e("insertcustomer", "Customer Call")

        var mROuteId = mPreferenceManager!!.getUserId()
        var mCustomerType = mPreferenceManager!!.getString(Constants.CUSTOMER_TYPE)
        var mURL = MyApplication.ROUTE_PLAN_CUSTOMER_LIST + mCustomerType + "/" + mROuteId
        System.out.println("plan url--> " + mURL)

        try {

            ApiClient.getClient(requireContext()).getRouteCustomerList(mURL)
                .enqueue(object : Callback<CustomerData> {
                    override fun onResponse(
                        call: Call<CustomerData>, response: Response<CustomerData>,
                    ) {
                        Utils.dismissDialog()
                        Log.e("counstomer_res", response.toString())
                        Log.e("counstomer_res", response.body().toString())
                        if (response.body() != null) {

                            if (response.isSuccessful) {
                                db!!.deleteCustomerPlan()
                                Log.e(
                                    "insertcustomer",
                                    response.body()
                                        .toString() + " " + mCustomerType + "/" + mROuteId
                                )
                                if (response.body()!!.status == 1) {
                                    db!!.insertPlanCustomer(response.body()!!.data)

                                }
                            }
                        }


                        //setAllCustomer()
                        // setPlanCustomer()
                        getPendingCustomerList()


                    }

                    override fun onFailure(call: Call<CustomerData>, error: Throwable) {
                        //Utils.logData(this@DownloadingDataActivity, "Order Type Failed")
                        Utils.dismissDialog()
                        getPendingCustomerList()
                    }
                })

        } catch (e: Exception) {
            Log.e("counstomer_e", e.toString())

        }
    }
}