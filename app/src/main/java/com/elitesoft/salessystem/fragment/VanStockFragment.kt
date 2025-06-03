package com.elitesoft.salessystem.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.VanStockAdapter
import com.elitesoft.salessystem.databinding.FragmentVanStockBinding
import com.elitesoft.salessystem.localdb.DatabaseHandler
import com.elitesoft.salessystem.model.Item
class VanStockFragment : Fragment() {

    lateinit var binding: FragmentVanStockBinding
    var allItemList: ArrayList<Item> = ArrayList()
    var itemList: ArrayList<Item> = ArrayList()
    var db: DatabaseHandler? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_van_stock, container, false
        )

        db = DatabaseHandler(requireContext())
        allItemList = ArrayList()
        itemList = ArrayList()
        allItemList = db!!.getAllVanStockItem()

        for (item in allItemList){
            System.out.println("Item-->"+item.itemDisplayUnitName)
            if (itemList.contains(item)){
                itemList.add(item)
            }else{

            }
        }

        setAdapter()

        return binding.root
    }

    fun setAdapter() {
        allItemList!!.sortWith(Comparator { o1, o2 -> o1!!.itemName!!.compareTo(o2!!.itemName!!) })
        var mAdapter = VanStockAdapter(requireContext(), allItemList)
        binding.rvList.adapter = mAdapter
    }

}