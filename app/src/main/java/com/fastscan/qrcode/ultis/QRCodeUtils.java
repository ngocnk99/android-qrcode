package com.fastscan.qrcode.utils;

import android.graphics.Bitmap;
import android.graphics.Color;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.fastscan.qrcode.qrcode.CustomType;
import com.fastscan.qrcode.R;

public class QRCodeUtils {
    public static Bitmap generateQRCode(String content, int width, int height) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                content, 
                BarcodeFormat.QR_CODE, 
                width, 
                height,
                null
            );
            
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels[y * width + x] = bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
            
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static int getStringResourceForType(CustomType type) {
            switch (type) {
                case CONTACT:
                    return R.string.CONTACT;
                case WIFI:
                    return R.string.WIFI;
                case SMS:
                    return R.string.SMS;
                case CALENDAR:
                    return R.string.CALENDAR;
                case WEB:
                    return R.string.WEB;
                case YOUTUBE:
                    return R.string.YOUTUBE;
                case FACEBOOK:
                    return R.string.FACEBOOK;
                case WHATSAPP:
                    return R.string.WHATSAPP;
                case INSTAGRAM:
                    return R.string.INSTAGRAM;
                case VIBER:
                    return R.string.VIBER;
                case TWITTER:
                    return R.string.TWITTER;
                case SPOTIFY:
                    return R.string.SPOTIFY;
                case PAYPAL:
                    return R.string.PAYPAL;
                case PHONE:
                    return R.string.PHONE;
                case NOTE:
                    return R.string.NOTE;
                case CARD:
                    return R.string.CARD;
                default:
                    return R.string.OTHER;
            }
    }
}