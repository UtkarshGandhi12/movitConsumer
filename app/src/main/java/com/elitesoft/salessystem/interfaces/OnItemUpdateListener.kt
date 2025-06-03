package com.elitesoft.salessystem.interfaces

import android.widget.EditText

interface OnItemUpdateListener {
    fun onItemsUpdate(position: Int, tag: String,isSelected:Boolean)

}