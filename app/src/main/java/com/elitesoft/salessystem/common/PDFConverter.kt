/*
package com.elitesoft.salessystem.common

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.ItemPdfRecyclerAdapter
import com.elitesoft.salessystem.model.PdfDetails
import com.elitesoft.salessystem.utils.Utils
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.util.EnumMap

class PDFConverter {
    private val PDF_PAGE_WIDTH = 595 //8.26 Inch
    private val PDF_PAGE_HEIGHT = 842 //11.69 Inch

    private fun createBitmapFromView(
        context: Context,
        view: View,
        pdfDetails: PdfDetails,
        adapter: ItemPdfRecyclerAdapter,
        activity: Activity
    ): Bitmap {
        val txt_cust_name = view.findViewById<TextView>(R.id.txt_cust_name)
        val txt_invoice_date = view.findViewById<TextView>(R.id.txt_invoice_date)
        val txtInvoice = view.findViewById<TextView>(R.id.txt_invoice)
        val txt_basic_amt = view.findViewById<TextView>(R.id.txt_basic_amt)
        val txt_Discount = view.findViewById<TextView>(R.id.txt_Discount)
        val txt_Net = view.findViewById<TextView>(R.id.txt_Net)
        val txt_Vat = view.findViewById<TextView>(R.id.txt_Vat)
        val txt_Gross = view.findViewById<TextView>(R.id.txt_Gross)
        val txt_GrandTotal = view.findViewById<TextView>(R.id.txt_GrandTotal)
        val layTaxlbl = view.findViewById<TextView>(R.id.layTaxlbl)

        val tv_companyName = view.findViewById<TextView>(R.id.tv_companyName)
        val tv_companyAddress = view.findViewById<TextView>(R.id.tv_companyAddress)
        val tv_companyEmail = view.findViewById<TextView>(R.id.tv_companyEmail)
        val lbl_invoice1= view.findViewById<TextView>(R.id.lbl_invoice1)

        val txt_cust_address= view.findViewById<TextView>(R.id.txt_cust_address)
        val txt_cust_phone= view.findViewById<TextView>(R.id.txt_cust_phone)
        val txt_fdn_no= view.findViewById<TextView>(R.id.tv_fdn_no)
        val txt_fdn_code= view.findViewById<TextView>(R.id.tv_fdn_code)
        val imgQR= view.findViewById<ImageView>(R.id.imgQR)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvList)
        txt_fdn_no.text = pdfDetails.fdn_number
        txt_fdn_code.text = pdfDetails.fdn_code
        tv_companyName.text = pdfDetails.company_name
        tv_companyAddress.text = pdfDetails.company_address
        tv_companyEmail.text = pdfDetails.company_email
        txt_cust_name.text = pdfDetails.customerName
        txt_invoice_date.text = pdfDetails.invoiceDate
        txtInvoice.text = pdfDetails.invoiceNo
        txt_basic_amt.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.basisAmount!!.toDouble()
        )
        txt_Discount.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.itemDiscountAmt!!.toDouble()
        )
        txt_Net.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.netAmt!!.toDouble()
        )
        txt_Vat.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.basisAmount!!.toDouble()
        )
        val qrCodeBitmap = generateQRCode(context, pdfDetails.fdn_qr!!)
        imgQR.setImageBitmap(qrCodeBitmap)


        if(pdfDetails.customer_tin==""){
            lbl_invoice1.text="INVOICE"
            layTaxlbl.text="Tax (0%)                   "
            txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
               0.0
            )
            txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.basisAmount!!.toDouble()
            )

        }else{
            lbl_invoice1.text="TAX INVOICE"
            layTaxlbl.text="Tax (18%)                  "
            txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.vatAmt!!.toDouble()
            )
            txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.totalAmt!!.toDouble()
            )
        }
        txt_cust_address.text=pdfDetails.customer_address
        txt_cust_phone.text=pdfDetails.customer_phone
        recyclerView.adapter = adapter
        return createBitmap(context, view, activity, pdfDetails.invoiceNo,pdfDetails.ItemDetailsList.size)
    }

    private fun createBitmap(
        context: Context,
        view: View,
        activity: Activity,
        invoiceNo: String?,
        size: Int,
    ): Bitmap {
        val displayMetrics = DisplayMetrics()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.getRealMetrics(displayMetrics)
            displayMetrics.densityDpi
        } else {
            activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
        }
        var height=1560
        if(size>3){
            height=displayMetrics.heightPixels-550
        }else{
            height=1560
        }
        view.measure(
            View.MeasureSpec.makeMeasureSpec(
                displayMetrics.widthPixels, View.MeasureSpec.EXACTLY
            ),
          */
/* View.MeasureSpec.makeMeasureSpec(
                1560, View.MeasureSpec.EXACTLY
            )*//*

            View.MeasureSpec.makeMeasureSpec(
               height, View.MeasureSpec.EXACTLY
            )
        )
        view.layout(0, 0, displayMetrics.widthPixels, displayMetrics.heightPixels)

        val bitmap = Bitmap.createBitmap(
            view.measuredWidth,
            view.measuredHeight, Bitmap.Config.ARGB_8888
        )
        System.out.println("pp--> " + view.measuredWidth + ", " + view.measuredHeight)
        val canvas = Canvas(bitmap)
        view.draw(canvas)
         return Bitmap.createScaledBitmap(bitmap, view.measuredWidth, view.measuredHeight, false)
       // return Bitmap.createScaledBitmap(bitmap, 595, 842, true)
    }

    private fun convertBitmapToPdf(bitmap: Bitmap, context: Context, invoiceNo: String?) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 2).create()
        val page = pdfDocument.startPage(pageInfo)
        page.canvas.drawBitmap(bitmap, 0F, 0F, null)
        pdfDocument.finishPage(page)

     */
/*   val pageInfo2 = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        page2.canvas.drawBitmap(bitmap, 0F, 0F, null)
        pdfDocument.finishPage(page2)*//*

        val filePath = File(context.getExternalFilesDir(null), invoiceNo + ".pdf")
        pdfDocument.writeTo(FileOutputStream(filePath))
        pdfDocument.close()
        renderPdf(context, filePath)
    }

    fun createPdf(
        context: Context,
        pdfDetails: PdfDetails,
        activity: Activity
    ) {
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.activity_pdf, null)

        val adapter = ItemPdfRecyclerAdapter(pdfDetails.ItemDetailsList, context)
        val bitmap = createBitmapFromView(context, view, pdfDetails, adapter, activity)
        convertBitmapToPdf(bitmap, activity, pdfDetails.invoiceNo)
    }


    private fun renderPdf(context: Context, filePath: File) {
        val uri = FileProvider.getUriForFile(
            context,
            context.applicationContext.packageName + ".provider",
            filePath
        )
       */
/* val intent = Intent(Intent.ACTION_VIEW)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.setDataAndType(uri, "application/pdf")*//*

          val shareIntent = Intent(Intent.ACTION_SEND)
          shareIntent.putExtra(Intent.EXTRA_STREAM,  uri)
          shareIntent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
          shareIntent.type = "application/pdf"
        // startActivity(Intent.createChooser(shareIntent, "share.."))

        try {
            //context.startActivity(intent)
              context.startActivity(Intent.createChooser(shareIntent, "Invoice"))
        } catch (e: ActivityNotFoundException) {

        }
    }


    private fun generateQRCode(context: Context, data: String): Bitmap? {
        val bitMatrix: BitMatrix = try {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java)
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
            MultiFormatWriter().encode(
                data,
                BarcodeFormat.QR_CODE,
                250,
                250,
                hints
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

        val qrCodeWidth = bitMatrix.width
        val qrCodeHeight = bitMatrix.height
        val pixels = IntArray(qrCodeWidth * qrCodeHeight)

        for (y in 0 until qrCodeHeight) {
            val offset = y * qrCodeWidth
            for (x in 0 until qrCodeWidth) {
                pixels[offset + x] = if (bitMatrix[x, y]) {
                    context.resources.getColor(R.color.black, context.theme) // QR code color
                } else {
                    context.resources.getColor(R.color.colorWhite,context.theme) // Background color
                }
            }
        }

        val bitmap = Bitmap.createBitmap(qrCodeWidth, qrCodeHeight, Bitmap.Config.RGB_565)
        bitmap.setPixels(pixels, 0, qrCodeWidth, 0, 0, qrCodeWidth, qrCodeHeight)

        // Customize the QR code bitmap (e.g., add a logo)
        val logoBitmap = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
        val scaledLogoBitmap =
            Bitmap.createScaledBitmap(logoBitmap, qrCodeWidth / 4, qrCodeHeight / 4, false)

        return combineBitmaps(bitmap, scaledLogoBitmap)
    }

    private fun combineBitmaps(backgroundBitmap: Bitmap, overlayBitmap: Bitmap): Bitmap {
        val combinedBitmap = Bitmap.createBitmap(
            backgroundBitmap.width,
            backgroundBitmap.height,
            backgroundBitmap.config
        )
        val canvas = Canvas(combinedBitmap)
        canvas.drawBitmap(backgroundBitmap, 0f, 0f, null)
        val left = (backgroundBitmap.width - overlayBitmap.width) / 2
        val top = (backgroundBitmap.height - overlayBitmap.height) / 2
        //canvas.drawBitmap(overlayBitmap, left.toFloat(), top.toFloat(), null)
        return combinedBitmap
    }
}*/
package com.elitesoft.salessystem.common

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.RecyclerView
import com.elitesoft.salessystem.R
import com.elitesoft.salessystem.adapter.ItemPdfRecyclerAdapter
import com.elitesoft.salessystem.model.PdfDetails
import com.elitesoft.salessystem.utils.Utils
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.lang.Math.ceil
import java.util.EnumMap
import kotlin.math.max

class PDFConverter {
    private val PDF_PAGE_WIDTH = 595 //8.26 Inch
    private val PDF_PAGE_HEIGHT = 842 //11.69 Inch

    private fun createBitmapFromView(
        context: Context,
        view: View,
        pdfDetails: PdfDetails,
        adapter: ItemPdfRecyclerAdapter,
        activity: Activity
    ): Bitmap {
        val txt_cust_name = view.findViewById<TextView>(R.id.txt_cust_name)
        val txt_invoice_date = view.findViewById<TextView>(R.id.txt_invoice_date)
        val txtInvoice = view.findViewById<TextView>(R.id.txt_invoice)
        val txt_basic_amt = view.findViewById<TextView>(R.id.txt_basic_amt)
        val txt_Discount = view.findViewById<TextView>(R.id.txt_Discount)
        val txt_Net = view.findViewById<TextView>(R.id.txt_Net)
        val txt_Vat = view.findViewById<TextView>(R.id.txt_Vat)
        val txt_Gross = view.findViewById<TextView>(R.id.txt_Gross)
        val txt_GrandTotal = view.findViewById<TextView>(R.id.txt_GrandTotal)
        val layTaxlbl = view.findViewById<TextView>(R.id.layTaxlbl)

        val tv_companyName = view.findViewById<TextView>(R.id.tv_companyName)
        val tv_companyAddress = view.findViewById<TextView>(R.id.tv_companyAddress)
        val tv_companyEmail = view.findViewById<TextView>(R.id.tv_companyEmail)
        val lbl_invoice1 = view.findViewById<TextView>(R.id.lbl_invoice1)

        val txt_cust_address = view.findViewById<TextView>(R.id.txt_cust_address)
        val txt_cust_phone = view.findViewById<TextView>(R.id.txt_cust_phone)
        val txt_fdn_no = view.findViewById<TextView>(R.id.tv_fdn_no)
        val txt_fdn_code = view.findViewById<TextView>(R.id.tv_fdn_code)
        val imgQR = view.findViewById<ImageView>(R.id.imgQR)

        val txt_salesman_name = view.findViewById<TextView>(R.id.txt_salesman_name)
        val txt_salesman_no = view.findViewById<TextView>(R.id.txt_salesman_no)
        val txt_salsman_contactNo = view.findViewById<TextView>(R.id.txt_salsman_contactNo)
        val txt_route_name = view.findViewById<TextView>(R.id.txt_route_name)

        val txt_fdn_label=view.findViewById<TextView>(R.id.titleSalesman)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvList)

        txt_salesman_name.text = pdfDetails.salesman_name
        txt_salesman_no.text = "Salesman No: " + pdfDetails.salesman_no
        txt_salsman_contactNo.text = "Contact No: " + pdfDetails.salesmen_contact
        txt_route_name.text = "Route: " + pdfDetails.salemen_route


        txt_fdn_no.text = pdfDetails.fdn_number
        txt_fdn_code.text = pdfDetails.fdn_code
        tv_companyName.text = pdfDetails.company_name
        tv_companyAddress.text = pdfDetails.company_address
        tv_companyEmail.text = pdfDetails.company_email
        txt_cust_name.text = pdfDetails.customerName
        txt_invoice_date.text = pdfDetails.invoiceDate
        txtInvoice.text = pdfDetails.invoiceNo
        txt_basic_amt.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.basisAmount!!.toDouble()
        )
        txt_Discount.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.itemDiscountAmt!!.toDouble()
        )
        txt_Net.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.netAmt!!.toDouble()
        )
        txt_Vat.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
            context,
            pdfDetails.basisAmount!!.toDouble()
        )
        if(pdfDetails.fdncheck=="1"){
            val qrCodeBitmap = generateQRCode(context, pdfDetails.fdn_qr!!)
            imgQR.setImageBitmap(qrCodeBitmap)
            System.out.println("QR-->" + pdfDetails.fdn_qr)
        }else{
            txt_fdn_label.text=""
        }



        if (pdfDetails.customer_tin == "") {
            lbl_invoice1.text = "INVOICE"
            layTaxlbl.text = "Tax (0%)                   "
            txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                0.0
            )
            txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.basisAmount!!.toDouble()
            )

        } else {
            lbl_invoice1.text = "TAX INVOICE"
            layTaxlbl.text = "Tax (18%)                  "
            txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.vatAmt!!.toDouble()
            )
            txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.totalAmt!!.toDouble()
            )
        }
        txt_cust_address.text = pdfDetails.customer_address
        txt_cust_phone.text = pdfDetails.customer_phone
        recyclerView.adapter = adapter

        return createBitmap(
            context,
            view,
            activity,
            pdfDetails.invoiceNo,
            pdfDetails.ItemDetailsList.size,
            recyclerView
        )

    }

    private fun createBitmapFromView1(
        context: Context,
        view: View,
        pdfDetails: PdfDetails,
        activity: Activity
    ): Bitmap {
        val txt_cust_name = view.findViewById<TextView>(R.id.txt_cust_name)
        val txt_invoice_date = view.findViewById<TextView>(R.id.txt_invoice_date)
        val txtInvoice = view.findViewById<TextView>(R.id.txt_invoice)
        val txt_basic_amt = view.findViewById<TextView>(R.id.txt_basic_amt)
        val txt_Discount = view.findViewById<TextView>(R.id.txt_Discount)
        val txt_Net = view.findViewById<TextView>(R.id.txt_Net)
        val txt_Vat = view.findViewById<TextView>(R.id.txt_Vat)
        val txt_Gross = view.findViewById<TextView>(R.id.txt_Gross)
        val txt_GrandTotal = view.findViewById<TextView>(R.id.txt_GrandTotal)
        val layTaxlbl = view.findViewById<TextView>(R.id.layTaxlbl)

        val tv_companyName = view.findViewById<TextView>(R.id.tv_companyName)
        val tv_companyAddress = view.findViewById<TextView>(R.id.tv_companyAddress)
        val tv_companyEmail = view.findViewById<TextView>(R.id.tv_companyEmail)
        val lbl_invoice1 = view.findViewById<TextView>(R.id.lbl_invoice1)

        val txt_cust_address = view.findViewById<TextView>(R.id.txt_cust_address)
        val txt_cust_phone = view.findViewById<TextView>(R.id.txt_cust_phone)
        val txt_fdn_no = view.findViewById<TextView>(R.id.tv_fdn_no)
        val txt_fdn_code = view.findViewById<TextView>(R.id.tv_fdn_code)
        val imgQR = view.findViewById<ImageView>(R.id.imgQR)
        val rl_checkout = view.findViewById<LinearLayout>(R.id.rl_checkout)
        val txt_total_include_vat = view.findViewById<TextView>(R.id.txt_total_include_vat)
        val layFdnCode=view.findViewById<LinearLayout>(R.id.layFdnCode)
        val lytQr=view.findViewById<LinearLayout>(R.id.lytQr)
        rl_checkout.visibility = View.GONE

        val txt_fdn_label=view.findViewById<TextView>(R.id.titleSalesman)
        if(pdfDetails.fdncheck=="1") {
            txt_fdn_label.visibility = View.VISIBLE
        }else{
            txt_fdn_label.visibility = View.GONE
            layFdnCode.visibility=View.GONE
            lytQr.visibility=View.GONE
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvList)

        val txt_salesman_name = view.findViewById<TextView>(R.id.txt_salesman_name)
        val txt_salesman_no = view.findViewById<TextView>(R.id.txt_salesman_no)
        val txt_salsman_contactNo = view.findViewById<TextView>(R.id.txt_salsman_contactNo)
        val txt_route_name = view.findViewById<TextView>(R.id.txt_route_name)

        txt_salesman_name.text = pdfDetails.salesman_name
        txt_salesman_no.text = "Salesman No: " + pdfDetails.salesman_no
        txt_salsman_contactNo.text = "Contact No: " + pdfDetails.salesmen_contact
        txt_route_name.text = "Route: " + pdfDetails.salemen_route

        txt_fdn_no.text = pdfDetails.fdn_number
        txt_fdn_code.text = pdfDetails.fdn_code
        tv_companyName.text = pdfDetails.company_name
        tv_companyAddress.text = pdfDetails.company_address
        tv_companyEmail.text = pdfDetails.company_email
        txt_cust_name.text = pdfDetails.customerName
        txt_invoice_date.text = pdfDetails.invoiceDate
        txtInvoice.text = pdfDetails.invoiceNo

        val qrCodeBitmap = generateQRCode(context, pdfDetails.fdn_qr!!)
        imgQR.setImageBitmap(qrCodeBitmap)

        /*  txt_basic_amt.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
              context,
              pdfDetails.basisAmount!!.toDouble()
          )
          txt_Vat.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
              context,
              pdfDetails.discountAmt!!.toDouble()
          )
          txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
              context,
              pdfDetails.vatAmt!!.toDouble()
          )

          txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
              context,
              pdfDetails.totalAmt!!.toDouble()
          )*/
        var total_final = pdfDetails.totalAmt!!.toDouble() + pdfDetails.itemDiscountAmt!!.toDouble()
        var total_final_display = Utils.getCurrencyFormate2(context, total_final).split('.')

        txt_total_include_vat.text = Utils.getCurrency(context) + " " + total_final_display[0]

        var baseAmount =
            Utils.getCurrencyFormate2(context, pdfDetails.totalAmt!!.toDouble()).split('.')
        //Discount
        var discountAmt =
            Utils.getCurrencyFormate2(context, pdfDetails.itemDiscountAmt!!.toDouble()).split('.')
        //VAT
        var totalAmt =
            Utils.getCurrencyFormate2(context, pdfDetails.basisAmount!!.toDouble()).split('.')
        //   txt_Vat.text = Utils.getCurrency(context) + " " + totalAmt[0]

        var totalAmount =
            Utils.getCurrencyFormate2(context, pdfDetails.basisAmount!!.toDouble()).split('.')

        txt_basic_amt.text = Utils.getCurrency(context) + " " + totalAmount[0]

        txt_Vat.text = Utils.getCurrency(context) + " " + discountAmt[0]

        var vatAmt = Utils.getCurrencyFormate2(context, pdfDetails.vatAmt!!.toDouble()).split('.')
        txt_Gross.text = Utils.getCurrency(context) + " " + vatAmt[0]


        txt_GrandTotal.text = Utils.getCurrency(context) + " " + baseAmount[0]
        /*  if (pdfDetails.customer_tin == "") {
              lbl_invoice1.text = "INVOICE"
              layTaxlbl.text = "Tax (0%)                   "


          } else {
              lbl_invoice1.text = "TAX INVOICE"
              layTaxlbl.text = "VAT                         "
              txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                  context,
                  pdfDetails.vatAmt!!.toDouble()
              )
              txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                  context,
                  pdfDetails.totalAmt!!.toDouble()
              )
          }*/
        txt_cust_address.text = pdfDetails.customer_address
        txt_cust_phone.text = pdfDetails.customer_phone
        // recyclerView.adapter = adapter

        return createBitmap(
            context,
            view,
            activity,
            pdfDetails.invoiceNo,
            pdfDetails.ItemDetailsList.size,
            recyclerView
        )

    }

    private fun createBitmapFromView_footer(
        context: Context,
        view: View,
        pdfDetails: PdfDetails,
        activity: Activity
    ): Bitmap {
        val txt_cust_name = view.findViewById<TextView>(R.id.txt_cust_name)
        val txt_invoice_date = view.findViewById<TextView>(R.id.txt_invoice_date)
        val txtInvoice = view.findViewById<TextView>(R.id.txt_invoice)
        val txt_basic_amt = view.findViewById<TextView>(R.id.txt_basic_amt)
        val txt_Discount = view.findViewById<TextView>(R.id.txt_Discount)
        val txt_Net = view.findViewById<TextView>(R.id.txt_Net)
        val txt_Vat = view.findViewById<TextView>(R.id.txt_Vat)
        val txt_Gross = view.findViewById<TextView>(R.id.txt_Gross)
        val txt_GrandTotal = view.findViewById<TextView>(R.id.txt_GrandTotal)
        val layTaxlbl = view.findViewById<TextView>(R.id.layTaxlbl)

        val tv_companyName = view.findViewById<TextView>(R.id.tv_companyName)
        val tv_companyAddress = view.findViewById<TextView>(R.id.tv_companyAddress)
        val tv_companyEmail = view.findViewById<TextView>(R.id.tv_companyEmail)
        val lbl_invoice1 = view.findViewById<TextView>(R.id.lbl_invoice1)

        val txt_cust_address = view.findViewById<TextView>(R.id.txt_cust_address)
        val txt_cust_phone = view.findViewById<TextView>(R.id.txt_cust_phone)
        val txt_fdn_no = view.findViewById<TextView>(R.id.tv_fdn_no)
        val txt_fdn_code = view.findViewById<TextView>(R.id.tv_fdn_code)
        val imgQR = view.findViewById<ImageView>(R.id.imgQR)
        val rl_checkout = view.findViewById<LinearLayout>(R.id.rl_checkout)
        val layHeaderMain = view.findViewById<LinearLayout>(R.id.layHeaderMain)
        rl_checkout.visibility = View.VISIBLE
        layHeaderMain.visibility = View.GONE
        val txt_total_include_vat = view.findViewById<TextView>(R.id.txt_total_include_vat)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvList)
        txt_fdn_no.text = pdfDetails.fdn_number
        txt_fdn_code.text = pdfDetails.fdn_code
        tv_companyName.text = pdfDetails.company_name
        tv_companyAddress.text = pdfDetails.company_address
        tv_companyEmail.text = pdfDetails.company_email
        txt_cust_name.text = pdfDetails.customerName
        txt_invoice_date.text = pdfDetails.invoiceDate
        txtInvoice.text = pdfDetails.invoiceNo


        var total_final = pdfDetails.totalAmt!!.toDouble() + pdfDetails.itemDiscountAmt!!.toDouble()
        var total_final_display = Utils.getCurrencyFormate2(context, total_final).split('.')

        txt_total_include_vat.text = Utils.getCurrency(context) + " " + total_final_display[0]

        var baseAmount =
            Utils.getCurrencyFormate2(context, pdfDetails.totalAmt!!.toDouble()).split('.')
        //Discount
        var discountAmt =
            Utils.getCurrencyFormate2(context, pdfDetails.itemDiscountAmt!!.toDouble()).split('.')
        //VAT
        var totalAmt =
            Utils.getCurrencyFormate2(context, pdfDetails.basisAmount!!.toDouble()).split('.')
        // txt_Vat.text = Utils.getCurrency(context) + " " + totalAmt[0]

        val qrCodeBitmap = generateQRCode(context, pdfDetails.fdn_qr!!)
        imgQR.setImageBitmap(qrCodeBitmap)

        /* var totalAmount =
             Utils.getCurrencyFormate2(context, pdfDetails.grossAmt!!.toDouble()).split('.')*/
        var sub_total = pdfDetails.grossAmt!!.toDouble() - pdfDetails.vatAmt!!.toDouble()
        var totalAmount =
            Utils.getCurrencyFormate2(context, sub_total).split('.')

        txt_basic_amt.text = Utils.getCurrency(context) + " " + totalAmount[0]

        txt_Vat.text = Utils.getCurrency(context) + " " + discountAmt[0]

        var vatAmt = Utils.getCurrencyFormate2(context, pdfDetails.vatAmt!!.toDouble()).split('.')
        txt_Gross.text = Utils.getCurrency(context) + " " + vatAmt[0]



        txt_GrandTotal.text = Utils.getCurrency(context) + " " + baseAmount[0]

        /*if (pdfDetails.customer_tin == "") {
            lbl_invoice1.text = "INVOICE"
            layTaxlbl.text = "Tax (0%)                   "
            txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                0.0
            )
            txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.basisAmount!!.toDouble()
            )

        } else {
            lbl_invoice1.text = "TAX INVOICE"
            layTaxlbl.text = "Tax (18%)                  "
            txt_Gross.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.vatAmt!!.toDouble()
            )
            txt_GrandTotal.text = Utils.getCurrency(context) + " " + Utils.getCurrencyFormate2(
                context,
                pdfDetails.totalAmt!!.toDouble()
            )
        }*/
        txt_cust_address.text = pdfDetails.customer_address
        txt_cust_phone.text = pdfDetails.customer_phone
        // recyclerView.adapter = adapter

        return createBitmap(
            context,
            view,
            activity,
            pdfDetails.invoiceNo,
            pdfDetails.ItemDetailsList.size,
            recyclerView
        )

    }

    private fun createBitmap(
        context: Context,
        view: View,
        activity: Activity,
        invoiceNo: String?,
        size: Int,
        recyclerView: RecyclerView
    ): Bitmap {
        val displayMetrics = DisplayMetrics()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.getRealMetrics(displayMetrics)
            displayMetrics.densityDpi
        } else {
            activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
        }
        var height = 1560

        if (size > 2) {
            height = displayMetrics.heightPixels - 550
        } else {
            height = 1560
        }
        view.measure(
            View.MeasureSpec.makeMeasureSpec(
                displayMetrics.widthPixels, View.MeasureSpec.EXACTLY
            ),

            View.MeasureSpec.makeMeasureSpec(
                displayMetrics.heightPixels, View.MeasureSpec.UNSPECIFIED
            )
        )
        System.out.println("check-->" + displayMetrics.heightPixels)
        view.layout(0, 0, displayMetrics.widthPixels, displayMetrics.heightPixels)

        val bitmap = Bitmap.createBitmap(
            view.measuredWidth,
            view.measuredHeight, Bitmap.Config.ARGB_8888
        )
        System.out.println("pp--> " + view.measuredWidth + ", " + recyclerView.measuredHeight)
        val canvas = Canvas(bitmap)
        view.draw(canvas)
        // return Bitmap.createScaledBitmap(bitmap, view.measuredWidth/2.toInt(), view.measuredHeight/2, false)
        //return Bitmap.createScaledBitmap(bitmap, 595, 842, true)
        return Bitmap.createScaledBitmap(bitmap, view.measuredWidth, view.measuredHeight, false)
    }

    private fun splitBitmapByFixedHeight(bitmap: Bitmap, partHeight: Int): List<Bitmap> {
        val bitmapHeight = bitmap.height
        val bitmapWidth = bitmap.width
        val numberOfParts = (bitmapHeight + partHeight - 1) / partHeight // Ceiling division
        val bitmapParts = mutableListOf<Bitmap>()

        for (i in 0 until numberOfParts) {
            val y = i * partHeight
            val height = if (y + partHeight > bitmapHeight) {
                bitmapHeight - y  // Ensure the last part captures any remaining pixels
            } else {
                partHeight
            }
            val partBitmap = Bitmap.createBitmap(bitmap, 0, y, bitmapWidth, height)
            bitmapParts.add(partBitmap)
        }

        return bitmapParts
    }

    private fun convertBitmapToPdf(
        bitmap: Bitmap,
        context: Context,
        invoiceNo: String?,
        size: Int,
        bitmap_arrange: Int
    ) {
        val pdfDocument = PdfDocument()

        var pageNumber = 1
        val pageInfo =
            PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, bitmap_arrange).create()
        val page = pdfDocument.startPage(pageInfo)
        page.canvas.drawBitmap(bitmap, 0F, 0F, null)
        pdfDocument.finishPage(page)

        val filePath = File(context.getExternalFilesDir(null), invoiceNo + ".pdf")
        pdfDocument.writeTo(FileOutputStream(filePath))
        pdfDocument.close()
        renderPdf(context, filePath)
    }


    fun createPdf(
        context: Context,
        pdfDetails: PdfDetails,
        activity: Activity,
        rvList: RecyclerView,
    ) {
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.activity_pdf, null)

        val adapter = ItemPdfRecyclerAdapter(pdfDetails.ItemDetailsList, context)

        //
        var recylerview_currentHeight = 0
        var recylerview_currentHeight_remain = 0
        val bitmaps = mutableListOf<Bitmap>()
        var totalHeight = 680
        val bitmap_header = createBitmapFromView1(context, view, pdfDetails, activity)
        bitmaps.add(bitmap_header)
        for (i in 0 until pdfDetails.ItemDetailsList.size) {
            val holder = adapter.createViewHolder(rvList, adapter.getItemViewType(i))
            adapter.onBindViewHolder(holder, i)
            holder.itemView.measure(
                View.MeasureSpec.makeMeasureSpec(rvList.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            holder.itemView.layout(
                0,
                0,
                holder.itemView.measuredWidth,
                holder.itemView.measuredHeight
            )
            holder.itemView.isDrawingCacheEnabled = true
            holder.itemView.buildDrawingCache()

            val bitmap = Bitmap.createBitmap(holder.itemView.drawingCache)
            bitmaps.add(bitmap)
            totalHeight += holder.itemView.measuredHeight
            /*  recylerview_currentHeight+= holder.itemView.measuredHeight*/
            if (i < 9) {

                recylerview_currentHeight += holder.itemView.measuredHeight
                System.out.println("iff->"+recylerview_currentHeight)
            } else {

                recylerview_currentHeight_remain += holder.itemView.measuredHeight

            }
            holder.itemView.isDrawingCacheEnabled = false
        }
        val bitmap_footer = createBitmapFromView_footer(context, view, pdfDetails, activity)
        bitmaps.add(bitmap_footer)
        totalHeight += 1240
        val bigBitmap =
            Bitmap.createBitmap(rvList.measuredWidth, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bigBitmap)
        var currentHeight = 0

        for (bitmap in bitmaps) {
            canvas.drawBitmap(bitmap, 0f, currentHeight.toFloat(), null)
            currentHeight += bitmap.height
            bitmap.recycle()
        }
        //return bigBitmap

        val bitmap = createBitmapFromView(context, view, pdfDetails, adapter, activity)
        System.out.println("si--> " + totalHeight + " Re " + recylerview_currentHeight)
        System.out.println("remain--> " + recylerview_currentHeight_remain)
        var partHeight = 1780  // Height in pixels for each part
        // Split the bitmap into parts
        val itemsPerPage = 9
        val totalItems = pdfDetails.ItemDetailsList.size
        val totalPages = (totalItems + itemsPerPage - 1) / itemsPerPage


        if (pdfDetails.ItemDetailsList.size > 8) {
            //   partHeight = 1580
            partHeight = recylerview_currentHeight + 680

        } else {
            /*partHeight = recylerview_currentHeight_remain-700*/
            partHeight = totalHeight
            System.out.println("iffh->"+partHeight)
        }

        val bitmapParts = splitBitmapByFixedHeight(bigBitmap, partHeight)
        var pagenumber = 1

        val pdfDocument = PdfDocument()
        val pageWidth = bitmaps.maxOfOrNull { it.width } ?: 0
        var pageHeight = 0

        // Calculate the total height for the PDF page
        /* for (bitmap in bitmaps) {
             pageHeight += bitmap.height
         }*/
        for (bitmap in bitmapParts) {
            pageHeight += bitmap.height

            val pageInfo =
                PdfDocument.PageInfo.Builder(bitmap.width, partHeight + 60, pagenumber).create()
            val page = pdfDocument.startPage(pageInfo)
            page.canvas.drawBitmap(bitmap, 0F, 0F, null)
            pdfDocument.finishPage(page)

            pagenumber++
        }

        /*  val pageInfo =
              PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
          val page = pdfDocument.startPage(pageInfo)
          page.canvas.drawBitmap(bigBitmap, 0F, 0F, null)
          pdfDocument.finishPage(page)*/

        // Display each part in the LinearLayout
        /*  for (bitmap in bitmapParts) {
              val pageInfo =
                  PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, pagenumber).create()
              val page = pdfDocument.startPage(pageInfo)
              page.canvas.drawBitmap(bitmap, 0F, 0F, null)
              pdfDocument.finishPage(page)

              pagenumber++
          }
  */
        val filePath = File(context.getExternalFilesDir(null), pdfDetails.invoiceNo + ".pdf")
        pdfDocument.writeTo(FileOutputStream(filePath))
        pdfDocument.close()
        renderPdf(context, filePath)


    }


    private fun renderPdf(context: Context, filePath: File) {
        val uri = FileProvider.getUriForFile(
            context,
            context.applicationContext.packageName + ".provider",
            filePath
        )
        /* val intent = Intent(Intent.ACTION_VIEW)
         intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
         intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
         intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
         intent.setDataAndType(uri, "application/pdf")*/
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
        shareIntent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        shareIntent.type = "application/pdf"
        // startActivity(Intent.createChooser(shareIntent, "share.."))

        try {
            //context.startActivity(intent)
            context.startActivity(Intent.createChooser(shareIntent, "Invoice"))
        } catch (e: ActivityNotFoundException) {

        }
    }


    private fun generateQRCode(context: Context, data: String): Bitmap? {
        val bitMatrix: BitMatrix = try {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java)
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
            MultiFormatWriter().encode(
                data,
                BarcodeFormat.QR_CODE,
                250,
                250,
                hints
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

        val qrCodeWidth = bitMatrix.width
        val qrCodeHeight = bitMatrix.height
        val pixels = IntArray(qrCodeWidth * qrCodeHeight)

        for (y in 0 until qrCodeHeight) {
            val offset = y * qrCodeWidth
            for (x in 0 until qrCodeWidth) {
                pixels[offset + x] = if (bitMatrix[x, y]) {
                    context.resources.getColor(R.color.black, context.theme) // QR code color
                } else {
                    context.resources.getColor(
                        R.color.colorWhite,
                        context.theme
                    ) // Background color
                }
            }
        }

        val bitmap = Bitmap.createBitmap(qrCodeWidth, qrCodeHeight, Bitmap.Config.RGB_565)
        bitmap.setPixels(pixels, 0, qrCodeWidth, 0, 0, qrCodeWidth, qrCodeHeight)

        // Customize the QR code bitmap (e.g., add a logo)
        val logoBitmap = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
        val scaledLogoBitmap =
            Bitmap.createScaledBitmap(logoBitmap, qrCodeWidth / 4, qrCodeHeight / 4, false)

        return combineBitmaps(bitmap, scaledLogoBitmap)
    }

    private fun combineBitmaps(backgroundBitmap: Bitmap, overlayBitmap: Bitmap): Bitmap {
        val combinedBitmap = Bitmap.createBitmap(
            backgroundBitmap.width,
            backgroundBitmap.height,
            backgroundBitmap.config
        )
        val canvas = Canvas(combinedBitmap)
        canvas.drawBitmap(backgroundBitmap, 0f, 0f, null)
        val left = (backgroundBitmap.width - overlayBitmap.width) / 2
        val top = (backgroundBitmap.height - overlayBitmap.height) / 2
        //canvas.drawBitmap(overlayBitmap, left.toFloat(), top.toFloat(), null)
        return combinedBitmap
    }
}