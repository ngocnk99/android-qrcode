package com.fastscan.qrcode.storage;

import com.fastscan.qrcode.qrcode.QRCodeData;
import com.fastscan.qrcode.qrcode.QRCode;
import com.fastscan.qrcode.qrcode.CustomType;

public class ScannedQRCodeResult {
    private QRCode qrCode;
    private long scanTime;

    public ScannedQRCodeResult(QRCode qrCode, long scanTime) {
        this.qrCode = qrCode;
        this.scanTime = scanTime;
    }

    public QRCode getQrCode() {
        return qrCode;
    }

    public long getScanTime() {
        return scanTime;
    }

    public String getRawValue() {
        return qrCode.getQrCodeData().getRawValue();
    }
}
