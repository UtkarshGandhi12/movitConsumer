package com.elitesoft.salessystem.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Message;
import android.widget.Toast;

import com.elitesoft.salessystem.activity.CollectionListActivity;
import com.elitesoft.salessystem.activity.DirectPaymentDetailActivity;
import com.elitesoft.salessystem.activity.OrderConfirmActivity;
import com.elitesoft.salessystem.activity.PaymentDetailActivity;
import com.elitesoft.salessystem.common.MyApplication;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.telpo.tps550.api.printer.UsbThermalPrinter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Hashtable;

public class PrinterHelper {

    private final int NOPAPER = 3;
    private final int LOWBATTERY = 4;
    private final int PRINTVERSION = 5;
    private final int PRINTBARCODE = 6;
    private final int PRINTQRCODE = 7;
    private final int PRINTPAPERWALK = 8;
    private final int PRINTCONTENT = 9;
    private final int CANCELPROMPT = 10;
    private final int PRINTERR = 11;
    private final int OVERHEAT = 12;
    private final int MAKER = 13;
    private final int PRINTPICTURE = 14;
    private final int NOBLACKBLOCK = 15;
    private final int PRINTSHORTCONTENT = 16;
    private final int PRINTLONGPICTURE = 17;
    private final int PRINTLONGTEXT = 18;
    private final int PRINTBLACK = 19;

    private int PRINTNO = 20;

    private String Result;

    public static String printContent;

    private boolean isBold = false;

    private int leftDistance = 0;

    private int lineDistance = 0;
    private int wordFont;
    private int printGray;

    Context context;
    private Activity activity;
    private Boolean nopaper = false;

    private boolean LowBattery = false;

    MyHandler handler;

    private ProgressDialog progressDialog;
    UsbThermalPrinter mUsbThermalPrinter;
    private JSONArray jArr;
    private String requestType;

    private JSONObject jsnData;
    int deviceType;

    public PrinterHelper(Context context, Activity activity) {
        this.context = context;
        this.activity = activity;

        Intent intent = new Intent("PRT_TAG");
        intent.setPackage(this.activity.getPackageName());
        intent.setComponent(new ComponentName("com.print.service", "com.print.service.printservice"));

        handler = new MyHandler();
        mUsbThermalPrinter = new UsbThermalPrinter(this.activity);


    }

    public void execute1(String srequest, JSONArray jsonArray) {
        this.jArr = jsonArray;

        try {

            for (int j = 0; j < (this.jArr.length() > 1 ? 1 : this.jArr.length()); j++) {
                JSONArray jInner = this.jArr.getJSONArray(j);
                for (int i = 0; i < jInner.length(); i++) {
                    JSONObject jDict = jInner.getJSONObject(i);
                    requestType = jDict.getString(MyApplication.REQUEST);


                    if (!nopaper) {
                        System.out.println("nopaper--> " + PRINTCONTENT);
                        progressDialog = ProgressDialog.show(activity, "Print",
                                "Printing, Please wait..");
                        handler.sendMessage(handler.obtainMessage(PRINTCONTENT, 1, 0, null));
                    }

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void execute(String srequest, JSONArray jsonArray) {
        this.jArr = jsonArray;

        try {
            for (int j = 0; j < (this.jArr.length() > 1 ? 1 : this.jArr.length()); j++) {
                JSONArray jInner = this.jArr.getJSONArray(j);
                for (int i = 0; i < jInner.length(); i++) {
                    JSONObject jDict = jInner.getJSONObject(i);

                    // set jsnData so printing threads can read it
                    this.jsnData = jDict;

                    requestType = jDict.getString(MyApplication.REQUEST);

                    if (!nopaper) {
                        progressDialog = ProgressDialog.show(activity, "Print",
                                "Printing, Please wait..");
                        handler.sendMessage(handler.obtainMessage(PRINTCONTENT, 1, 0, null));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private class MyHandler extends Handler {

        public void handleMessage(Message msg) {
            switch (msg.what) {
                case NOPAPER:
                    noPaperDlg();
                    break;
                case PRINTCONTENT:
                    if (requestType.equals(MyApplication.ORDER_REQUEST)) {
                        new contentPrintThread().start();
                    } else if (requestType.equals(MyApplication.RETURN_REQUEST)) {
                        new contentPrintReturnThread().start();
                    } else if (requestType.equals(MyApplication.STOCK_REQUEST)) {
                        new contentPrintStockThread().start();
                    } else if (requestType.equals(MyApplication.COLLECTION_REQUEST)) {
                        new contentPrintPaymentThread().start();
                        PRINTNO = 21;
                        //break;
                    } else if (requestType.equals(MyApplication.SALES_SUMMERY_REQUEST)) {
                        new contentPrintSalesSummeryThread().start();
                    } else if (requestType.equals(MyApplication.DEPOSIT_SUMMERY_REQUEST)) {
                        new contentPrintDepositSummeryThread().start();
                    } else if (requestType.equals(MyApplication.EXPENSE_REQUEST)) {
                        new contentPrintExpenseSummeryThread().start();
                    }else if (requestType.equals(MyApplication.CLOSINGSTOCK_REQUEST)) {
                        new contentPrintClosingThread().start();
                    }else if (requestType.equals(MyApplication.CASH_DEPOSIT_SUMMERY_REQUEST)) {
                        new contentPrintCashDepositThread().start();
                    }

                    else {

                        new contentPrintInvoiceThread().start();
                        PRINTNO = 21;
                    }
                    break;
                case CANCELPROMPT:
                    if (progressDialog != null && !activity.isFinishing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                    break;
                default:
                    if (PRINTNO == 20) {
                        Toast.makeText(activity, "Print Error!", Toast.LENGTH_LONG).show();
                    }

                    break;
            }
        }
    }

    private void noPaperDlg() {
        AlertDialog.Builder dlg = new AlertDialog.Builder(activity);
        dlg.setTitle("No paper");
        dlg.setMessage("No paper, please put paper in and retry");
        dlg.setCancelable(false);
        dlg.setPositiveButton("Sure", new DialogInterface.OnClickListener() {

            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        dlg.show();
    }

    private class contentPrintThread extends Thread {

        public void run() {
            super.run();
            try {
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + mainArr.getString("CUSTOMER") + "\n" +
                        mainArr.getString("ADDRESS") + "\n" + "Phone No:" + mainArr.getString("PHONE") + "\n"
                        + "Route:" + mainArr.getString("ROUTE"));
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nSALES ORDER");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("--------------------------------\nProduct Description\nUnit       Unit Price      Total Amount\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();

                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();
                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = mainArr.getString("totalGross");
                String mDiscount = mainArr.getString("totalDiscount");
                String vat = mainArr.getString("totalVat");
                String finalDiscount = "";
                String finalVat = "";
                if (mDiscount.length() != mTotal.length()) {
                    int count = mTotal.length() - mDiscount.length();
                    finalDiscount = String.format("%1$" + (count + mDiscount.length()) + "s", mDiscount);
                }

                if (vat.length() != mTotal.length()) {
                    int count = mTotal.length() - vat.length();
                    finalVat = String.format("%1$" + (count + vat.length()) + "s", vat);
                }

                mUsbThermalPrinter.addString("\nTotal Amount    " + mainArr.getString("totalGross"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Discount        " + finalDiscount);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Vat     " + finalVat);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Gross Total    " + mainArr.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Order No: " + mainArr.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Order Date: " + mainArr.getString("OrderDate") + " " + mainArr.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Delivery Date: " + mainArr.getString("DeliveryDate"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + mainArr.getString("SALESMAN") + "\n\n");
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintStockThread extends Thread {

        public void run() {
            super.run();
            try {
                System.out.println("p->" + jsnData);
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + mainArr.getString("SALESMAN") + "\n" + "Salesman No:" + mainArr.getString("SALESMANNo") + "\n"
                        + "Route:" + mainArr.getString("ROUTE"));
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nSTOCK REQUEST");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("--------------------------------\nProduct Description\nUnit       Unit Price      Total Amount\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();


                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();
                }

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = mainArr.getString("totalGross");
                String mDiscount = mainArr.getString("totalDiscount");
                String vat = mainArr.getString("totalVat");
                String finalDiscount = "";
                String finalVat = "";
                if (mDiscount.length() != mTotal.length()) {
                    int count = mTotal.length() - mDiscount.length();
                    finalDiscount = String.format("%1$" + (count + mDiscount.length()) + "s", mDiscount);
                }

                if (vat.length() != mTotal.length()) {
                    int count = mTotal.length() - vat.length();
                    finalVat = String.format("%1$" + (count + vat.length()) + "s", vat);
                }

                mUsbThermalPrinter.addString("\nTotal Amount    " + mainArr.getString("totalGross"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Discount        " + finalDiscount);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Vat     " + finalVat);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Gross Total    " + mainArr.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Stock Request No: " + mainArr.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Request Date: " + mainArr.getString("OrderDate") + " " + mainArr.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintPaymentThread extends Thread {

        public void run() {
            super.run();
            try {
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);
                JSONObject mainArr = jsnData.getJSONObject("mainArr");

                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + mainArr.getString("CUSTOMER") + "\n" +
                        mainArr.getString("ADDRESS") + "\n" + "Phone No:" + mainArr.getString("PHONE") + "\n"
                        + "Route:" + mainArr.getString("ROUTE"));
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Receipt No: " + mainArr.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Receipt Date: " + mainArr.getString("OrderDate") + " " + mainArr.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + mainArr.getString("SALESMAN") + "\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nPAYMENT RECEIPT");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("--------------------------------\nInvoice#      Invoice Date      Due Amount     Amount Paid\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();

                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String invNo = jArr.getString(0);
                    String date = jArr.getString(1);
                    String due = jArr.getString(2);
                    String paid = jArr.getString(3);

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(invNo + "       " + date + "    " + due + "    " + paid);
                    mUsbThermalPrinter.printString();

                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);

                mUsbThermalPrinter.addString("\nTotal Paid Amount  " + mainArr.getString("totalPaidAmt"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
               /* mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Receipt No: " + mainArr.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Receipt Date: " + mainArr.getString("OrderDate") + " " + mainArr.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + mainArr.getString("SALESMAN") + "\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();*/
                mUsbThermalPrinter.addString("Salesman Signature Depot Signature\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof DirectPaymentDetailActivity) {
                    ((DirectPaymentDetailActivity) context).callbackFunctionExchange();
                }

                if (context instanceof PaymentDetailActivity) {
                    ((PaymentDetailActivity) context).callbackFunctionExchange();
                }


                if (context instanceof CollectionListActivity) {
                    ((CollectionListActivity) context).callbackFunctionExchange();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintReturnThread extends Thread {

        public void run() {
            super.run();
            try {
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);
                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + mainArr.getString("CUSTOMER") + "\n" +
                        mainArr.getString("ADDRESS") + "\n" + "Phone No:" + mainArr.getString("PHONE") + "\n"
                        + "Route:" + mainArr.getString("ROUTE"));
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nRETURN ORDER");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("--------------------------------\nProduct Description\nUnit       Unit Price      Total Amount\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();

                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();
                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = mainArr.getString("totalGross");
                String mDiscount = mainArr.getString("totalDiscount");
                String vat = mainArr.getString("totalVat");
                String finalDiscount = "";
                String finalVat = "";
                if (mDiscount.length() != mTotal.length()) {
                    int count = mTotal.length() - mDiscount.length();
                    finalDiscount = String.format("%1$" + (count + mDiscount.length()) + "s", mDiscount);
                }

                if (vat.length() != mTotal.length()) {
                    int count = mTotal.length() - vat.length();
                    finalVat = String.format("%1$" + (count + vat.length()) + "s", vat);
                }

                mUsbThermalPrinter.addString("\nTotal Amount    " + mainArr.getString("totalGross"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Discount        " + finalDiscount);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Vat     " + finalVat);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Gross Total    " + mainArr.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Return No: " + mainArr.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Return Date: " + mainArr.getString("OrderDate") + " " + mainArr.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + mainArr.getString("SALESMAN") + "\n\n");
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank you for purchasing products");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintInvoiceThread extends Thread {

        public void run() {
            super.run();
            try {
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);
                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                //printContent = "Ssevdev SMC(U) Limited\nKayunga road, Mukono, Uganda\nTIN number:12345678\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + mainArr.getString("CUSTOMER") + "\n" +
                        mainArr.getString("ADDRESS") + "\n" + "Phone No:" + mainArr.getString("PHONE") + "\n"
                        + "Route:" + mainArr.getString("ROUTE"));
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Invoice No: " + mainArr.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Invoice Date: " + mainArr.getString("OrderDate") + " " + mainArr.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + mainArr.getString("SALESMAN"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("FDN Number: " + mainArr.optString("FDN Number"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Verification: " + mainArr.optString("Verification"));
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nTax Invoice");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("--------------------------------\nProduct Description\nUnit       Unit Price      Total Amount\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();

                JSONArray jData = mainArr.getJSONArray("data");


                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();
                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = mainArr.getString("totalGross");
                String mDiscount = mainArr.getString("totalDiscount");
                String vat = mainArr.getString("totalVat");
                String finalDiscount = "";
                String finalVat = "";
                if (mDiscount.length() != mTotal.length()) {
                    int count = mTotal.length() - mDiscount.length();
                    finalDiscount = String.format("%1$" + (count + mDiscount.length()) + "s", mDiscount);
                }

                if (vat.length() != mTotal.length()) {
                    int count = mTotal.length() - vat.length();
                    finalVat = String.format("%1$" + (count + vat.length()) + "s", vat);
                }

               /* mUsbThermalPrinter.addString("\nTotal Item    " + jData.length());
                mUsbThermalPrinter.printString();*/
                mUsbThermalPrinter.addString("\nTotal Amount    " + mainArr.getString("totalGross"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Discount        " + finalDiscount);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Vat     " + finalVat);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Gross Total    " + mainArr.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("QR Code: " + "\n");
                mUsbThermalPrinter.printString();
                int qrcodeSize = 256;
                try {
                    Bitmap bitmap = CreateCode(mainArr.optString("QR"), BarcodeFormat.QR_CODE, /*256, 256*/qrcodeSize, qrcodeSize);
                    if (bitmap != null) {
                        mUsbThermalPrinter.printLogo(bitmap, true);
                    }
                } catch (Exception e) {

                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);

                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("SCAN TO BLOW THE WHISTLE: " + "\n");
                mUsbThermalPrinter.printString();
                Bitmap bitmap1 = CreateCode("https://faceup.com/c/whistleblowingform", BarcodeFormat.QR_CODE, /*256, 256*/qrcodeSize, qrcodeSize);
                if (bitmap1 != null) {
                    mUsbThermalPrinter.printLogo(bitmap1, true);
                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);

                mUsbThermalPrinter.addString("This is a system generated Invoice\n" +
                        "Thank you for purchasing Movit Products\n" +
                        "Any Inquiry, contact us on Toll free line:\n" +
                        "0800 203 011" + "\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callback();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }
    //Unload Print

    private class contentPrintSalesSummeryThread extends Thread {

        public void run() {
            super.run();
            try {
                System.out.println("p->" + jsnData);
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + mainArr.getString("SALESMAN") + "\n" + "Salesman No:" + mainArr.getString("SALESMANNo") + "\n"
                        + "Route:" + mainArr.getString("ROUTE") + "\n" + "Warehouse:" + mainArr.getString("Warehouse") + "\n" + "Trip No:" + mainArr.getString("TRIP") + "\nContact No:" + mainArr.getString("SALESMAN_CON") + "\n\n");

                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nSales Report");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                String column = "S/N; Description;Date;Customer;Amount";
                mUsbThermalPrinter.addString("--------------------------------\nDescription\nDate       Customer            Amount\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();


                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price + "          " + total);
                    mUsbThermalPrinter.printString();
                }


                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank you for purchasing  products\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintDepositSummeryThread extends Thread {

        public void run() {
            super.run();
            try {
                System.out.println("p->" + jsnData);
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + mainArr.getString("SALESMAN") + "\n" + "Salesman No:" + mainArr.getString("SALESMANNo") + "\n"
                        + "Route:" + mainArr.getString("ROUTE") + "\n" + "Warehouse:" + mainArr.getString("Warehouse") + "\n" + "Trip No:" + mainArr.getString("TRIP") + "\nContact No:" + mainArr.getString("SALESMAN_CON") + "\n\n");

                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nDeposit Summery Report");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                String column = "S/N; Collection No;Customer;Amount";
                mUsbThermalPrinter.addString("--------------------------------\nCollection No\nCustomer              Amount\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();


                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    //String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price);
                    mUsbThermalPrinter.printString();
                }


                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank you for purchasing  products\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintExpenseSummeryThread extends Thread {

        public void run() {
            super.run();
            try {
                System.out.println("p->" + jsnData);
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + mainArr.getString("SALESMAN") + "\n" + "Salesman No:" + mainArr.getString("SALESMANNo") + "\n"
                        + "Route:" + mainArr.getString("ROUTE") + "\n" + "Warehouse:" + mainArr.getString("Warehouse") + "\n" + "Trip No:" + mainArr.getString("TRIP") + "\nContact No:" + mainArr.getString("SALESMAN_CON") + "\n\n");

                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nExpense Report");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                //String column = "S/N; Collection No;Customer;Amount";
                String column = "S/N; Expense Code;Type;Date;Price";
                mUsbThermalPrinter.addString("--------------------------------\nExpense Code\nType       Date            Price\n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();


                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price + "          " + total);
                    mUsbThermalPrinter.printString();
                }


                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank you for purchasing  products\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintClosingThread extends Thread {

        public void run() {
            super.run();
            try {
                System.out.println("p->" + jsnData);
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + mainArr.getString("SALESMAN") + "\n" + "Salesman No:" + mainArr.getString("SALESMANNo") + "\n"
                        + "Route:" + mainArr.getString("ROUTE") + "\n" + "Warehouse:" + mainArr.getString("Warehouse") + "\n" + "Trip No:" + mainArr.getString("TRIP") + "\nContact No:" + mainArr.getString("SALESMAN_CON") + "\n\n");

                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(26);
                mUsbThermalPrinter.addString("\nClosing Stock Report");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                //String column = "S/N; Collection No;Customer;Amount";
                String column = "S/N; Expense Code;Type;Date;Price";
                mUsbThermalPrinter.addString("--------------------------------\nDescription\nType       Qty \n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();


                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                   // String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price);
                    mUsbThermalPrinter.printString();
                }


                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank you for purchasing  products\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    private class contentPrintCashDepositThread extends Thread {

        public void run() {
            super.run();
            try {
                System.out.println("p->" + jsnData);
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                JSONObject mainArr = jsnData.getJSONObject("mainArr");
                printContent = mainArr.getString("COMPANY") + "\n" + mainArr.getString("C_ADDRESS") + "\nTIN Number:" + mainArr.getString("C_TIN")
                        + "\nEmail:" + mainArr.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + mainArr.getString("SALESMAN") + "\n" + "Salesman No:" + mainArr.getString("SALESMANNo") + "\n"
                        + "Route:" + mainArr.getString("ROUTE") + "\n" + "Warehouse:" + mainArr.getString("Warehouse") + "\n" + "Trip No:" + mainArr.getString("TRIP") + "\nContact No:" + mainArr.getString("SALESMAN_CON") + "\n\n");

                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(24);
                mUsbThermalPrinter.addString("\nCash Deposit Summery Report");
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setTextSize(20);
                //String column = "S/N; Collection No;Customer;Amount";
                String column = "S/N; Bank Name;Date;Amount";
                mUsbThermalPrinter.addString("--------------------------------\n Bank Name\nDate            Amount \n" +
                        "--------------------------------");
                mUsbThermalPrinter.printString();


                JSONArray jData = mainArr.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.optString(0, "");
                    String itemDescr = jArr.optString(1, "");
                    String qty = jArr.optString(2, "");
                    String price = jArr.optString(3, "");
                    // String total = jArr.optString(4, "");

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();

                    mUsbThermalPrinter.addString(qty + "      " + price);
                    mUsbThermalPrinter.printString();
                }


                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank you for purchasing  products\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);

                if (context instanceof OrderConfirmActivity) {
                    ((OrderConfirmActivity) context).callbackFunction();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Result = e.toString();
                if (Result.equals("com.telpo.tps550.api.printer.NoPaperException")) {
                    nopaper = true;
                } else if (Result.equals("com.telpo.tps550.api.printer.OverHeatException")) {
                    handler.sendMessage(handler.obtainMessage(OVERHEAT, 1, 0, null));
                } else {
                    handler.sendMessage(handler.obtainMessage(PRINTERR, 1, 0, null));
                }
            } finally {
                handler.sendMessage(handler.obtainMessage(CANCELPROMPT, 1, 0, null));
                if (nopaper) {
                    handler.sendMessage(handler.obtainMessage(NOPAPER, 1, 0, null));
                    nopaper = false;
                    return;
                }
            }
        }
    }

    public Bitmap CreateCode(String str, com.google.zxing.BarcodeFormat type, int bmpWidth, int bmpHeight)
            throws WriterException {
        Hashtable<EncodeHintType, String> mHashtable = new Hashtable<EncodeHintType, String>();
        mHashtable.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        BitMatrix matrix = new MultiFormatWriter().encode(str, type, bmpWidth, bmpHeight, mHashtable);
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (matrix.get(x, y)) {
                    pixels[y * width + x] = 0xff000000;
                } else {
                    pixels[y * width + x] = 0xffffffff;
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }

}
