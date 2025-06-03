package com.aisino.taxcode;


public class skm {

    /**
     * 生成发票号码
     * @param deviceNo 输入硬件设备号
     * @return 输出参数 20位发票号码
     */
    public static native String GetInvoiceNumber(String deviceNo);

    /**
     * 生成防伪码
     * @param invoiceNo 输入发票号码
     * @return 输出参数 20位防伪码
     */
    public static native String GetVerificationCode(String invoiceNo);

    public static native String GetInvoiceQRCode(String invoiceType, String date, String invoiceNo,
                  String totalCash, String totalTax, String mac, String tin, String customerTin,
                  String taxpayerName, String customerName, String productName);

    static {
       System.loadLibrary("FiscalInvoice");
    }
}
