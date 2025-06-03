
    package com.elitesoft.salessystem.adapter

    import android.view.LayoutInflater
    import android.view.View
    import android.view.ViewGroup
    import android.widget.Filter
    import android.widget.Filterable
    import androidx.recyclerview.widget.RecyclerView
    import com.elitesoft.salessystem.activity.EDSCustomer.EDSCustomerFragment
    import com.elitesoft.salessystem.databinding.RowCustomerListBinding
    import com.elitesoft.salessystem.fragment.CustomerFragment
    import com.elitesoft.salessystem.interfaces.OnItemClickListener
    import com.elitesoft.salessystem.interfaces.OnMapItemClickListener
    import com.elitesoft.salessystem.model.CustomerData
    import com.elitesoft.salessystem.model.Transaction


    class EdsCustomerAdapterPending(
        var context: EDSCustomerFragment,
        var allCustomerList: ArrayList<CustomerData.Data>,
    ) : RecyclerView.Adapter<EdsCustomerAdapterPending.ViewHolder>(), Filterable {

        private var contactListFiltered: MutableList<CustomerData.Data> = allCustomerList
        val onItemClickListener = context as OnItemClickListener
        val onItemMapClickListener = context as OnMapItemClickListener

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = RowCustomerListBinding.inflate(
                LayoutInflater.from(context.requireContext()),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun getItemCount(): Int {
            return (contactListFiltered).size
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = contactListFiltered!![holder.adapterPosition]

            holder.binding.item = item

            if (item != null) {
                if (item.markForPost .equals("Y")) {
                    (holder.binding).ivInfo.visibility = View.GONE
                } else if (item.markForPost .equals("Fail")) {
                    (holder.binding).ivInfo.visibility = View.VISIBLE
                } else if (item.markForPost .equals("E")) {
                    (holder.binding).ivInfo.visibility = View.VISIBLE
                }else {
                    (holder.binding).ivInfo.visibility = View.GONE
                }
//            (holder.binding as RowOrderListItemBinding).ivInfo.setOnClickListener {
//                var context = context as RowOrderListItemBinding
//                Utils.displayAlert(context, "Order Not Placed")
//            }
            }

            holder.binding.executePendingBindings()

            if(item.customerType=="3"){
                holder.binding.tvpaymentType.text = "Cash"
            }else{
                holder.binding.tvpaymentType.text = "Credit"
            }

            holder.binding.btnMap.setOnClickListener {
                try {
                    onItemMapClickListener.onMapItemsClick(
                        contactListFiltered[holder.adapterPosition].customerId,
                        "dialog"
                    )
                }catch (e:Exception){

                }
            }
            holder.itemView.setOnClickListener {
                try {
                    onItemClickListener.onItemsClick(
                        item.customerId,
                        "dialog"
                    )
                }catch (e:Exception){

                }
            }


            holder.binding.executePendingBindings()

        }

        inner class ViewHolder(val binding: RowCustomerListBinding) :
            RecyclerView.ViewHolder(binding.root) {

        }

        override fun getFilter(): Filter {
            return object : Filter() {
                override fun performFiltering(charSequence: CharSequence): FilterResults {
                    val charString = charSequence.toString()
                    if (charString.isEmpty()) {
                        contactListFiltered = allCustomerList
                    } else {

                        var mSplit = charString.split(" ")

                        val filteredList: MutableList<CustomerData.Data> =
                            java.util.ArrayList<CustomerData.Data>()
                        for (row in allCustomerList) {

                            var isContain = true
                            var name = row.customerCode + " " + row.customerName + " " + row.trading_name
                            for (mSpW in mSplit) {
                                if (!name.contains(mSpW, true)) {
                                    isContain = false
                                }
                            }

                            if (isContain) {
                                filteredList.add(row)
                            }
                        }
                        contactListFiltered = filteredList
                    }
                    val filterResults = FilterResults()
                    filterResults.values = contactListFiltered
                    return filterResults
                }

                override fun publishResults(
                    charSequence: CharSequence,
                    filterResults: FilterResults
                ) {
                    contactListFiltered = filterResults.values as java.util.ArrayList<CustomerData.Data>
                    notifyDataSetChanged()
                }
            }
        }
}