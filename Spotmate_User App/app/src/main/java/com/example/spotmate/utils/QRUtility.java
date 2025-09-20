package com.example.spotmate.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class QRUtility {

    private String encryptData(String data) {
        try {
            return CryptoHelper.encrypt(data);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Bitmap generateQRCode(String data) {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        try {
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 200, 200);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bmp;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }
}
// Please note that the above encryption method uses
// the AES algorithm with CBC mode and PKCS7 padding.
// The Android Keystore system ensures that the
// encryption keys are stored securely. This method
// is suitable for most use cases, but you might
// want to consult with a security expert if you
// have specific requirements or concerns.
