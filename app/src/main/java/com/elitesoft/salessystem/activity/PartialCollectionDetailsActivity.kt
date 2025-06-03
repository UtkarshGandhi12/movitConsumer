package com.elitesoft.salessystem.activity

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.SharedPreferenceManager
import com.elitesoft.salessystem.databinding.ActivityDistributorRouteCollectionDetailsBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.utils.Utils
import org.json.JSONObject

class PartialCollectionDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityDistributorRouteCollectionDetailsBinding

    private var mOrderId: String = ""
    private var mInvoiceNo: String = ""

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDistributorRouteCollectionDetailsBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )

        mOrderId = intent.getStringExtra("collectionNo") ?: ""
        mInvoiceNo = intent.getStringExtra("orderNo") ?: ""

        setToolbarTitle(mOrderId)

        mPreferenceManager = SharedPreferenceManager(this)
        db = DatabaseHandler(this)

        val transactions = db!!.getAllTransactions()

        transactions.forEach { transaction ->
            if (transaction.tr_collection_id == mOrderId) {
                try {
                    var jsonString = transaction.tr_printData
                    jsonString = Utils.decodeString(jsonString!!.replace("%", "123ABC"))
                    jsonString = jsonString.replace("123ABC", "%")

                    val cleanJson = JSONObject(jsonString.replace("123ABC", "%")).toString()



                    setAdapter(cleanJson)

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun setAdapter(jsonString: String) {
        try {
            System.out.println("pp--> " + jsonString.toString())
            val rootObject = JSONObject(jsonString)
            val outerArray = rootObject.getJSONArray("data")
            val innerArray = outerArray.getJSONArray(0)
            val dataObject = innerArray.getJSONObject(0)

            val mainArr = dataObject.getJSONObject("mainArr")

            val invoiceData = mainArr.getJSONArray("data")

            val invoiceList = mutableListOf<InvoiceItem>()
            System.out.println("pp1--> " + invoiceData.length())
            for (i in 0 until invoiceData.length()) {
                val row = invoiceData.getJSONArray(i)
                invoiceList.add(
                    InvoiceItem(
                        invoiceNumber = row.getString(0),
                        invoiceDate = row.getString(1),
                        dueAmount = row.getString(2),
                        amountPaid = row.getString(3),
                        invoiceAmount = row.getString(4)
                    )
                )
            }
            System.out.println("pp--> " + invoiceList.size)
            binding.rvMoving.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            binding.rvMoving.adapter = InvoiceAdapter(invoiceList, this)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}

// Data class for RecyclerView items
data class InvoiceItem(
    val invoiceNumber: String,
    val invoiceDate: String,
    val dueAmount: String,
    val amountPaid: String,
    val invoiceAmount: String
)

// RecyclerView Adapter
class InvoiceAdapter(
    private val invoices: List<InvoiceItem>,
    var context: Context,
) :
    RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder>() {

    class InvoiceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val invoiceNumber: TextView = itemView.findViewById(R.id.tvOrderNumber)
        val invoiceDate: TextView = itemView.findViewById(R.id.tvOutletName)
        val dueAmount: TextView = itemView.findViewById(R.id.tvOrderValue)
        val amountPaid: TextView = itemView.findViewById(R.id.tvremaingStanding)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_partial_collection, parent, false)
        return InvoiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: InvoiceViewHolder, position: Int) {
        val item = invoices[position]
        System.out.println("sixe-->" + invoices.size)
        holder.invoiceNumber.text = item.invoiceNumber

        var due = item.dueAmount.replace(",", "")
        var paid = item.amountPaid.replace(",", "")
        var total = due.toDouble() + paid.toDouble()
       holder.invoiceDate.text= Utils.getCurrencyFormate(
            context,
            item.invoiceAmount.toFloat()
        )
        holder.dueAmount.text = item.amountPaid
        holder.amountPaid.text = item.dueAmount
    }

    override fun getItemCount(): Int = invoices.size
}
