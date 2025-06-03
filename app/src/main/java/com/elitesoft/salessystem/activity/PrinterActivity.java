package com.elitesoft.salessystem.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.elitesoft.salessystem.R;
import com.telpo.tps550.api.TelpoException;
import com.telpo.tps550.api.printer.UsbThermalPrinter;
import com.telpo.tps550.api.util.StringUtil;
import com.telpo.tps550.api.util.SystemUtil;

public class PrinterActivity extends AppCompatActivity {

    private String printVersion;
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

    int deviceType;
    public Toast mToast;
    final String PRT_TAG = "com.print.service.printservice";

    private ProgressDialog progressDialog;

    ProgressDialog dialog;
    UsbThermalPrinter mUsbThermalPrinter = new UsbThermalPrinter(PrinterActivity.this);
    MyHandler handler;

    private String Result;
    private Boolean nopaper = false;
    private boolean LowBattery = false;

    public static String printContent = "hello";
    private int leftDistance = 0;
    private int lineDistance;
    private int wordFont;
    private int printGray;
    public String shortContent;
    private int stringOffset;
    private int interval;

    private class MyHandler extends Handler {

        public void handleMessage(Message msg) {
            switch (msg.what) {
                case NOPAPER:
                    noPaperDlg();
                    break;
                case LOWBATTERY:

                    break;
                case NOBLACKBLOCK:

                    break;
                case PRINTVERSION:
                    dialog.dismiss();
//                    if (msg.obj.equals("1")) {
//                        textPrintVersion.setText(printVersion);
//                    } else {
//                        Toast.makeText(PrinterActivity.this, R.string.operation_fail, Toast.LENGTH_LONG).show();
//                    }
                    break;
                case PRINTCONTENT:
                    new contentPrintThread().start();
                    break;

                case CANCELPROMPT:
                    if (progressDialog != null && !PrinterActivity.this.isFinishing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                    break;
                default:
                    Toast.makeText(PrinterActivity.this, "Print Error!", Toast.LENGTH_LONG).show();
                    break;
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_printer);


        deviceType = SystemUtil.getDeviceType();

        //enlarge_width = (EditText) findViewById(R.id.enlarge_width);
        //enlarge_height = (EditText) findViewById(R.id.enlarge_height);

        mToast = Toast.makeText(this, "", Toast.LENGTH_SHORT);
        Intent intent = new Intent(PRT_TAG);
        intent.setPackage(getPackageName());
        intent.setComponent(new ComponentName("com.print.service", "com.print.service.printservice"));

        handler = new MyHandler();

        Button btnprint = (Button) findViewById(R.id.btnPrint);

        btnprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (LowBattery == true) {
                    handler.sendMessage(handler.obtainMessage(LOWBATTERY, 1, 0, null));
                } else {
                    if (!nopaper) {
                        progressDialog = ProgressDialog.show(PrinterActivity.this, "printing",
                                "Please wait");
                        handler.sendMessage(handler.obtainMessage(PRINTCONTENT, 1, 0, null));
                    } else {
                        Toast.makeText(PrinterActivity.this, "printnopappaer", Toast.LENGTH_LONG)
                                .show();
                    }
                }
            }
        });

    }

    private class contentPrintThread extends Thread {

        public void run() {
            super.run();
            try {
                mUsbThermalPrinter.reset();
                mUsbThermalPrinter.setAlgin(UsbThermalPrinter.ALGIN_LEFT);
                mUsbThermalPrinter.setLeftIndent(leftDistance);
                mUsbThermalPrinter.setLineSpace(lineDistance);
                mUsbThermalPrinter.setBold(false);
                mUsbThermalPrinter.setTextSize(wordFont);
				/*if (isSupportAutoBreak()) {
					mUsbThermalPrinter.autoBreakSet(button_auto_linefeed.isChecked());
				}*/
                mUsbThermalPrinter.setGray(printGray);
                //mUsbThermalPrinter.enlargeFontSize(enlargeWidth, enlargeHeight);

//                if(isOpeningItalic){
//                    mUsbThermalPrinter.setItalic(true);
//                }
//
//                if(isOpeningThreeHeight){
//                    mUsbThermalPrinter.setThripleHeight(true);
//                }
//
//                if(isOpeningTwoWidth){
//                    mUsbThermalPrinter.enlargeFontSize(2, 1);
//                }
                //mUsbThermalPrinter.enlargeFontSize(1, 2);
                //Log.e("contentprint----","print enlargeFontSize");
                mUsbThermalPrinter.addString(printContent);
                mUsbThermalPrinter.printString();
                mUsbThermalPrinter.walkPaper(20);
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

    private void noPaperDlg() {
        AlertDialog.Builder dlg = new AlertDialog.Builder(PrinterActivity.this);
        dlg.setTitle("No papwr");
        dlg.setMessage("No paper");
        dlg.setCancelable(false);
        dlg.setPositiveButton("ok", new DialogInterface.OnClickListener() {

            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        dlg.show();
    }

    private final BroadcastReceiver printReceive = new BroadcastReceiver() {

        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Intent.ACTION_BATTERY_CHANGED)) {
                int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS,
                        BatteryManager.BATTERY_STATUS_NOT_CHARGING);
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
                int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0);
                // TPS390 can not print,while in low battery,whether is charging or not charging
                if (deviceType == StringUtil.DeviceModelEnum.TPS390.ordinal()) {
                    if (level * 5 <= scale) {
                        LowBattery = true;
                    } else {
                        LowBattery = false;
                    }
                } else {
                    if (status != BatteryManager.BATTERY_STATUS_CHARGING) {
                        if (level * 5 <= scale) {
                            LowBattery = true;
                        } else {
                            LowBattery = false;
                        }
                    } else {
                        LowBattery = false;
                    }
                }
            }
            // Only use for TPS550MTK devices
            else if (action.equals("android.intent.action.BATTERY_CAPACITY_EVENT")) {
                int status = intent.getIntExtra("action", 0);
                int level = intent.getIntExtra("level", 0);
                if (status == 0) {
                    if (level < 1) {
                        LowBattery = true;
                    } else {
                        LowBattery = false;
                    }
                } else {
                    LowBattery = false;
                }
            }
        }
    };

    protected void onStart() {
        // TODO Auto-generated method stub

        IntentFilter pIntentFilter = new IntentFilter();
        pIntentFilter.addAction(Intent.ACTION_BATTERY_CHANGED);
        pIntentFilter.addAction("android.intent.action.BATTERY_CAPACITY_EVENT");
        registerReceiver(printReceive, pIntentFilter);

        dialog = new ProgressDialog(PrinterActivity.this);
        dialog.setTitle("Wait");
        dialog.setMessage("Pleasse wait");
        dialog.setCancelable(false);
        dialog.show();
        new Thread(new Runnable() {


            public void run() {
                try {
                    mUsbThermalPrinter.start(0);//低速
//					mUsbThermalPrinter.start(1);//高速
                    mUsbThermalPrinter.reset();
                    printVersion = mUsbThermalPrinter.getVersion();
                } catch (TelpoException e) {
                    e.printStackTrace();
                } finally {
                    if (printVersion != null) {
                        Message message = new Message();
                        message.what = PRINTVERSION;
                        message.obj = "1";
                        handler.sendMessage(message);
                    } else {
                        Message message = new Message();
                        message.what = PRINTVERSION;
                        message.obj = "0";
                        handler.sendMessage(message);
                    }
                }
            }
        }).start();
        super.onStart();
    }

    protected void onStop() {
        // TODO Auto-generated method stub
        if (progressDialog != null && !PrinterActivity.this.isFinishing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
        unregisterReceiver(printReceive);
        mUsbThermalPrinter.stop();
        super.onStop();
    }
}