package com.elitesoft.salessystem.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Message;
import android.widget.Toast;

import com.elitesoft.salessystem.activity.PrinterActivity;
import com.elitesoft.salessystem.common.MyApplication;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.telpo.tps550.api.TelpoException;
import com.telpo.tps550.api.printer.UsbThermalPrinter;
import com.telpo.tps550.api.util.StringUtil;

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

    public void execute(String srequest, JSONArray jsonArray) {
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
                    } else {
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

                printContent = jsnData.getString("COMPANY") + "\n" + jsnData.getString("C_ADDRESS") + "\nTIN Number:" + jsnData.getString("C_TIN")
                        + "\nEmail:" + jsnData.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + jsnData.getString("CUSTOMER") + "\n" +
                        jsnData.getString("ADDRESS") + "\n" + "Phone No:" + jsnData.getString("PHONE") + "\n"
                        + "Route:" + jsnData.getString("ROUTE"));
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

                JSONArray jData = jsnData.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.getString(0);
                    String itemDescr = jArr.getString(1);
                    String qty = jArr.getString(3) + " " + jArr.getString(2);
                    String price = jArr.getString(4);
                    String total = jArr.getString(5);

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();
                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();

                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = jsnData.getString("totalGross");
                String mDiscount = jsnData.getString("totalDiscount");
                String vat = jsnData.getString("totalVat");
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

                mUsbThermalPrinter.addString("\nTotal Amount    " + jsnData.getString("totalGross"));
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
                mUsbThermalPrinter.addString("Gross Total    " + jsnData.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Order No: " + jsnData.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Order Date: " + jsnData.getString("OrderDate") + " " + jsnData.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Delivery Date: " + jsnData.getString("DeliveryDate"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + jsnData.getString("SALESMAN") + "\n\n");
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);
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
                mUsbThermalPrinter.start(0);
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(true);
                mUsbThermalPrinter.setTextSize(20);

                printContent = jsnData.getString("COMPANY") + "\n" + jsnData.getString("C_ADDRESS") + "\nTIN Number:" + jsnData.getString("C_TIN")
                        + "\nEmail:" + jsnData.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Salesman Name:" + jsnData.getString("SALESMAN") + "\n" + "Salesman No:" + jsnData.getString("SALESMANNo") + "\n"
                        + "Route:" + jsnData.getString("ROUTE"));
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

                JSONArray jData = jsnData.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.getString(0);
                    String itemDescr = jArr.getString(1);
                    String qty = jArr.getString(3) + " " + jArr.getString(2);
                    String price = jArr.getString(4);
                    String total = jArr.getString(5);

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();
                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();

                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = jsnData.getString("totalGross");
                String mDiscount = jsnData.getString("totalDiscount");
                String vat = jsnData.getString("totalVat");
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

                mUsbThermalPrinter.addString("\nTotal Amount    " + jsnData.getString("totalGross"));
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
                mUsbThermalPrinter.addString("Gross Total    " + jsnData.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Stock Request No: " + jsnData.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Request Date: " + jsnData.getString("OrderDate") + " " + jsnData.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);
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

                printContent = jsnData.getString("COMPANY") + "\n" + jsnData.getString("C_ADDRESS") + "\nTIN Number:" + jsnData.getString("C_TIN")
                        + "\nEmail:" + jsnData.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + jsnData.getString("CUSTOMER") + "\n" +
                        jsnData.getString("ADDRESS") + "\n" + "Phone No:" + jsnData.getString("PHONE") + "\n"
                        + "Route:" + jsnData.getString("ROUTE"));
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

                JSONArray jData = jsnData.getJSONArray("data");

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

                mUsbThermalPrinter.addString("\nTotal Paid Amount  " + jsnData.getString("totalPaidAmt"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Receipt No: " + jsnData.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Receipt Date: " + jsnData.getString("OrderDate") + " " + jsnData.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + jsnData.getString("SALESMAN") + "\n\n");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);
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

                printContent = jsnData.getString("COMPANY") + "\n" + jsnData.getString("C_ADDRESS") + "\nTIN Number:" + jsnData.getString("C_TIN")
                        + "\nEmail:" + jsnData.getString("C_EMAIL") + "\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + jsnData.getString("CUSTOMER") + "\n" +
                        jsnData.getString("ADDRESS") + "\n" + "Phone No:" + jsnData.getString("PHONE") + "\n"
                        + "Route:" + jsnData.getString("ROUTE"));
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

                JSONArray jData = jsnData.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.getString(0);
                    String itemDescr = jArr.getString(1);
                    String qty = jArr.getString(3) + " " + jArr.getString(2);
                    String price = jArr.getString(4);
                    String total = jArr.getString(5);

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();
                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();

                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = jsnData.getString("totalGross");
                String mDiscount = jsnData.getString("totalDiscount");
                String vat = jsnData.getString("totalVat");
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

                mUsbThermalPrinter.addString("\nTotal Amount    " + jsnData.getString("totalGross"));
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
                mUsbThermalPrinter.addString("Gross Total    " + jsnData.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Return No: " + jsnData.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Return Date: " + jsnData.getString("OrderDate") + " " + jsnData.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + jsnData.getString("SALESMAN") + "\n\n");
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);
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

                printContent = jsnData.getString("COMPANY") + "\n" + jsnData.getString("C_ADDRESS") + "\nTIN Number:" + jsnData.getString("C_TIN")
                        + "\nEmail:" + jsnData.getString("C_EMAIL") + "\n\n";
                //printContent = "Ssevdev SMC(U) Limited\nKayunga road, Mukono, Uganda\nTIN number:12345678\n\n";
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();

                mUsbThermalPrinter.addString("Customer:" + jsnData.getString("CUSTOMER") + "\n" +
                        jsnData.getString("ADDRESS") + "\n" + "Phone No:" + jsnData.getString("PHONE") + "\n"
                        + "Route:" + jsnData.getString("ROUTE"));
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

                JSONArray jData = jsnData.getJSONArray("data");

                for (int i = 0; i < jData.length(); i++) {
                    JSONArray jArr = jData.getJSONArray(i);

                    String srNo = jArr.getString(0);
                    String itemDescr = jArr.getString(1);
                    String qty = jArr.getString(3) + " " + jArr.getString(2);
                    String price = jArr.getString(4);
                    String total = jArr.getString(5);

                    mUsbThermalPrinter.setBold(false);
                    mUsbThermalPrinter.addString(srNo + ". " + itemDescr);
                    mUsbThermalPrinter.printString();
                    mUsbThermalPrinter.addString(qty + "      " + price + "      " + total);
                    mUsbThermalPrinter.printString();
                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_RIGHT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                String mTotal = jsnData.getString("totalGross");
                String mDiscount = jsnData.getString("totalDiscount");
                String vat = jsnData.getString("totalVat");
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

                mUsbThermalPrinter.addString("\nTotal Item    " + jData.length());
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("\nTotal Amount    " + jsnData.getString("totalGross"));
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
                mUsbThermalPrinter.addString("Gross Total    " + jsnData.getString("totalAmount"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(20);
                mUsbThermalPrinter.addString("\n--------------------------------");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(22);
                mUsbThermalPrinter.addString("Invoice No: " + jsnData.getString("DOCUMENT NO"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Invoice Date: " + jsnData.getString("OrderDate") + " " + jsnData.getString("TIME"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("Salesman: " + jsnData.getString("SALESMAN"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("FDN Number: " + jsnData.getString("FDN No"));
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.addString("QR Code: " + "\n");
                mUsbThermalPrinter.printString();
                int qrcodeSize = 256;
                Bitmap bitmap = CreateCode(jsnData.getString("QR"), BarcodeFormat.QR_CODE, /*256, 256*/qrcodeSize, qrcodeSize);
                if (bitmap != null) {
                    mUsbThermalPrinter.printLogo(bitmap, true);
                }
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_MIDDLE);
                mUsbThermalPrinter.addString("Thank You For Your Business");
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(10);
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
