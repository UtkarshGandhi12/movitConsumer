package com.elitesoft.salessystem.activity

import android.app.AlertDialog
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.databinding.DataBindingUtil
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.common.BaseActivity
import com.elitesoft.salessystem.common.Constants
import com.elitesoft.salessystem.databinding.ActivitySurveyQuestionBinding
import com.elitesoft.salessystem.databinding.RowQuestionListItemBinding
import com.elitesoft.salessystem.model.CustomerData
import com.elitesoft.salessystem.model.Question
import com.elitesoft.salessystem.model.Transaction
import com.elitesoft.salessystem.utils.Utils
import java.util.*

class SurveyQuestionActivity : BaseActivity() {

    private lateinit var binding: ActivitySurveyQuestionBinding
    var customerCode: String = ""
    var mCustomer: CustomerData.Data? = null
    var surveyId: String = ""

    var arrData: ArrayList<Question> = ArrayList()
    var arrAnswer: ArrayList<Question> = ArrayList()
    var allViewInstance: ArrayList<View> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySurveyQuestionBinding.inflate(
            LayoutInflater.from(this),
            baseBinding.frameContainer,
            true
        )
        init()

    }

    private fun init() {
        setToolbarTitle("Survey")

        customerCode = intent.getStringExtra("customerCoe").toString()
        surveyId = intent.getStringExtra("surveyId").toString()
        mCustomer = db!!.getCustomerDetail(customerCode)

        arrData = db!!.getAllSurveyQuestion(surveyId)
        setMainAdapter()


        binding.btnPay.setOnClickListener {
            AlertDialog.Builder(this@SurveyQuestionActivity)
                .setMessage("Are you sure you want to Submit?")
                .setCancelable(false)
                .setPositiveButton("Yes", DialogInterface.OnClickListener { dialog, which ->
                    dialog.dismiss()
                    getSubmitData()
                }).setNegativeButton("No", null)
                .show()
        }
    }

    fun getSubmitData() {

        arrAnswer = ArrayList()

        var i = 0
        for (mQuestion in arrData) {

            if (mQuestion.questinType == "radiobtn") {
                val radioGroup = allViewInstance[i] as RadioGroup
                val selectedRadioBtn = findViewById(radioGroup.checkedRadioButtonId) as RadioButton
                Log.d("variant_name", selectedRadioBtn.tag.toString() + "")
                val quest = Question()
                quest.questinId = mQuestion.questinId
                quest.surveyId = mQuestion.surveyId
                quest.customerId = mCustomer!!.customerId.toString()
                quest.answer = selectedRadioBtn.tag.toString()
                arrAnswer.add(quest)
            } else if (mQuestion.questinType == "checkbox") {
                val lytView = allViewInstance[i] as LinearLayout
                var anse = ""
                for (j in 0 until lytView.childCount) {
                    val nextChild = lytView.getChildAt(j)
                    if (nextChild is CheckBox) {
                        if (nextChild.isChecked) {
                            Log.d("variant_name", nextChild.tag.toString() + "")
                            anse = if (anse.equals("", ignoreCase = true)) {
                                nextChild.tag.toString()
                            } else {
                                anse + "," + nextChild.tag.toString()
                            }
                        }
                    }
                }

                val quest = Question()
                quest.questinId = mQuestion.questinId
                quest.surveyId = mQuestion.surveyId
                quest.customerId = mCustomer!!.customerId.toString()
                quest.answer = anse
                if (!anse.equals("", ignoreCase = true)) {
                    arrAnswer.add(quest)
                }

            } else if (mQuestion.questinType == "commentbox") {
                val tempEditBox = allViewInstance[i] as EditText
                val quest = Question()
                quest.questinId = mQuestion.questinId
                quest.surveyId = mQuestion.surveyId
                quest.customerId = mCustomer!!.customerId.toString()
                quest.answer = tempEditBox.text.toString()
                if (tempEditBox.text.toString().isNotEmpty()) {
                    arrAnswer.add(quest)
                }
            } else if (mQuestion.questinType == "selectbox") {
                val tempEditBox = allViewInstance[i] as Spinner
                val quest = Question()
                quest.questinId = mQuestion.questinId
                quest.surveyId = mQuestion.surveyId
                quest.customerId = mCustomer!!.customerId.toString()
                quest.answer = tempEditBox.selectedItem.toString()
                arrAnswer.add(quest)
            } else {
                val tempEditBox = allViewInstance[i] as EditText
                val quest = Question()
                quest.questinId = mQuestion.questinId
                quest.surveyId = mQuestion.surveyId
                quest.customerId = mCustomer!!.customerId.toString()
                quest.answer = tempEditBox.text.toString()
                if (tempEditBox.text.toString().isNotEmpty()) {
                    arrAnswer.add(quest)
                }
            }

            i++
        }


        if (arrAnswer.size > 0) {

            val cmpNo: String = Utils.getSurvNo(mPreferenceManager!!.getUserId()!!)

            val transaction = Transaction()
            transaction.tr_type = Constants.TRANSACTION_TYPES.TT_SURVEY_REQUEST
            transaction.tr_date_time = Utils.getCurrentDate() + " " + Utils.getCurrentTime()
            transaction.tr_customer_num = mCustomer!!.customerCode
            transaction.tr_customer_name = mCustomer!!.customerName
            transaction.tr_salesman_id = mPreferenceManager!!.getUserId()
            transaction.tr_invoice_id = ""
            transaction.tr_order_id = cmpNo
            transaction.tr_collection_id = ""
            transaction.tr_pyament_id = ""
            transaction.tr_printData = ""
            transaction.tr_is_posted = "No"
            db!!.insertTransaction(transaction)

            db!!.insertSurveyPost(arrAnswer, cmpNo)


            AlertDialog.Builder(this@SurveyQuestionActivity)
                .setMessage("Survey submitted successfully!")
                .setCancelable(false)
                .setPositiveButton("Ok", DialogInterface.OnClickListener { dialog, id -> finish() })
                .show()

        }

    }

    fun setMainAdapter() {

        for (mQuestion in arrData) {

            val RowBinding: RowQuestionListItemBinding =
                DataBindingUtil.inflate(
                    layoutInflater,
                    R.layout.row_question_list_item,
                    null,
                    false
                )
            val v: View = RowBinding.root

            RowBinding.setItem(mQuestion)

            if (mQuestion.questinType == "textbox") {
                val et = EditText(this@SurveyQuestionActivity)
                val p = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                et.layoutParams = p
                et.imeOptions = EditorInfo.IME_ACTION_DONE
                allViewInstance.add(et)
                RowBinding.layoutOptions.addView(et)
            } else if (mQuestion.questinType == "checkbox") {
                val texts: String = mQuestion.selectBaseValue!!
                val elephantLists =
                    java.util.ArrayList(listOf(*texts.split(",".toRegex()).toTypedArray()))

                for (mValue in elephantLists) {
                    val chk = CheckBox(this@SurveyQuestionActivity)
                    chk.setBackgroundColor(Color.parseColor("#FFFFFF"))

                    chk.tag = mValue
                    chk.text = mValue
                    chk.setOnCheckedChangeListener { buttonView, isChecked ->
                        if (isChecked) {
                            chk.isChecked = true
                        } else {
                            chk.isChecked = false
                        }
                    }

                    RowBinding.layoutOptions.addView(chk)
                }
                allViewInstance.add(RowBinding.layoutOptions)
            } else if (mQuestion.questinType == "commentbox") {
                val p = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                val et = EditText(this@SurveyQuestionActivity)
                et.layoutParams = p
                allViewInstance.add(et)
                RowBinding.layoutOptions.addView(et)
            } else if (mQuestion.questinType == "selectbox") {
                val texts: String = mQuestion.selectBaseValue!!
                val elephantLists =
                    ArrayList(Arrays.asList(*texts.split(",".toRegex()).toTypedArray()))

                var spinnerArrayAdapter: ArrayAdapter<String?>? = null
                spinnerArrayAdapter = ArrayAdapter(
                    this@SurveyQuestionActivity,
                    android.R.layout.simple_spinner_item,
                    elephantLists
                )
                val p = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                val spinner = Spinner(this@SurveyQuestionActivity)
                spinner.adapter = spinnerArrayAdapter
                spinner.setSelection(0, false)
                spinner.layoutParams = p
                allViewInstance.add(spinner)
                RowBinding.layoutOptions.addView(spinner)
            } else if (mQuestion.questinType == "radiobtn") {
                val rg = RadioGroup(this@SurveyQuestionActivity)
                allViewInstance.add(rg)
                val texts: String = mQuestion.selectBaseValue!!
                val elephantLists =
                    ArrayList(Arrays.asList(*texts.split(",".toRegex()).toTypedArray()))

                var i = 0
                for (mValue in elephantLists) {
                    val rb = RadioButton(this@SurveyQuestionActivity)
                    rg.addView(rb)
                    if (i == 0) rb.isChecked = true
                    rb.tag = mValue
                    rb.setBackgroundColor(Color.parseColor("#FFFFFF"))
                    rb.setText(mValue)
                    i++
                }

                RowBinding.layoutOptions.addView(rg)
            }


            binding.rvList.addView(v)
        }
    }

}