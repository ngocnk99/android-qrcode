package com.fastscan.qrcode.storage;
import android.content.Context;

import com.fastscan.qrcode.storage.listenhook.LanguageChangeListener;
import android.util.Log;
import java.util.List;
import java.util.ArrayList;
import com.fastscan.qrcode.qrcode.QRCodeData;
import com.fastscan.qrcode.qrcode.QRCode;
import com.fastscan.qrcode.qrcode.CustomType;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
public class GlobalVariables {
    private static GlobalVariables instance;
    private StorageManager storage;
    private String language;


    // khai báo các listen nếu cần
    // đặt là mảng, để có nhiều class lắng nghe cùng 1 lúc
    private static List<LanguageChangeListener> languageChangeListeners = new ArrayList<>();
    private List<ScannedQRCodeResult> scannedList = new ArrayList<>();
    private List<CreatedQRCodeResult> createdList = new ArrayList<>();

    private GlobalVariables(Context context) {
        storage = StorageManager.getInstance(context);
    }
    
    // Hàm khởi tạo instance và load data từ storage
    public static void initialize(Context context) {
        if (instance == null) {
            instance = new GlobalVariables(context.getApplicationContext());
            instance.loadStoredValues();
        }
    }
    
    // Hàm load các giá trị từ storage
    private void loadStoredValues() {
        language = storage.getString("language", "en-us");
        Type listTypeScanned = new TypeToken<ArrayList<ScannedQRCodeResult>>() {}.getType();
        Type listTypeCreated = new TypeToken<ArrayList<CreatedQRCodeResult>>() {}.getType();

        scannedList = storage.getObject("scannedList", listTypeScanned);
        createdList = storage.getObject("createdList", listTypeCreated);

        if (scannedList == null) {
            scannedList = new ArrayList<>();
        }
        if (createdList == null) {
            createdList = new ArrayList<>();
        }
    
    }

    // Lưu danh sách quét
    public void saveScannedList() {
        storage.setObject("scannedList", scannedList);
    }

    public void saveCreatedList() {
        storage.setObject("createdList", createdList);
    }


      // Thêm QRCode vào danh sách da quet
    public void addScannedQRCode(QRCode qrCode) {
        long currentTime = System.currentTimeMillis();

        Log.d("scannedList","scannedList" + scannedList);

        // Kiểm tra xem QRCode cuối cùng đã quét có trùng với QRCode hiện tại không
        if (!scannedList.isEmpty() && scannedList.get(scannedList.size() - 1).getRawValue().equals(qrCode.getQrCodeData().getRawValue())) {
               // Nếu trùng thì không thêm vào danh sách
               return;
        }
     


        // Nếu danh sách đã có hơn 30 phần tử, xóa phần tử cũ nhất
        if (scannedList.size() >= 30) {
            scannedList.remove(0);  // Xóa phần tử đầu tiên (cũ nhất)
        }
        // Nếu không trùng, tạo một đối tượng ScannedQRCodeResult và thêm vào danh sách
        ScannedQRCodeResult scannedQRCode = new ScannedQRCodeResult(qrCode, currentTime);
        scannedList.add(scannedQRCode);

        // Lưu lại danh sách quét vào storage
        saveScannedList();
    }

    // Thêm QRCode vào danh sách da tao
    public void addCreatedQRCode(QRCode qrCode) {
        long currentTime = System.currentTimeMillis();

        Log.d("createdList","createdList" + createdList);

        // Kiểm tra xem QRCode cuối cùng đã quét có trùng với QRCode hiện tại không
             // Kiểm tra xem QRCode cuối cùng đã quét có trùng với QRCode hiện tại không
        if (!createdList.isEmpty() && createdList.get(createdList.size() - 1).getRawValue().equals(qrCode.getQrCodeData().getRawValue())) {
               // Nếu trùng thì không thêm vào danh sách
               return;
        }
     
        Log.d("1","1");


        // Nếu danh sách đã có hơn 30 phần tử, xóa phần tử cũ nhất
        if (createdList.size() >= 30) {
            createdList.remove(0);  // Xóa phần tử đầu tiên (cũ nhất)
        }
        Log.d("2","2");
        // Nếu không trùng, tạo một đối tượng ScannedQRCodeResult và thêm vào danh sách
        CreatedQRCodeResult createdQRCode = new CreatedQRCodeResult(qrCode, currentTime);
        Log.d("2","2");
        createdList.add(createdQRCode);

        // Lưu lại danh sách quét vào storage
        saveCreatedList();
    }

    public List<ScannedQRCodeResult> getScannedList() {
        return scannedList;
    }

    public List<CreatedQRCodeResult> getCreatedList() {
        return createdList;
    }
    
    // Method getInstance không cần context
    public static GlobalVariables getInstance() {
        if (instance == null) {
            throw new IllegalStateException("GlobalVariables must be initialized first");
        }
        return instance;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
        storage.setString("language", language);
        Log.d("setLanguage",language);


         // Thông báo cho tất cả các listener
        for (LanguageChangeListener listener : languageChangeListeners) {
            listener.onLanguageChanged(language);
        }
    }



    // thêm lắng nghe khi thay đổi language
    public static void addLanguageChangeListener(LanguageChangeListener listener) {
        if (!languageChangeListeners.contains(listener)) {
            languageChangeListeners.add(listener);
        }
    }

    // Xóa listener language
    public static void removeLanguageChangeListener(LanguageChangeListener listener) {
        languageChangeListeners.remove(listener);
    }

}