// LocaleHelper.java

package com.fastscan.qrcode.language;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.preference.PreferenceManager;

import java.util.Locale;
import com.fastscan.qrcode.storage.GlobalVariables;
import android.util.Log;

public class LocaleHelper {
    private static final String SELECTED_LANGUAGE = "Locale.Helper.Selected.Language";

    // Khởi tạo ngôn ngữ mặc định
    public static Context onAttach(Context context) {
        String lang = GlobalVariables.getInstance().getLanguage();
        return setLocale(context, lang);
    }

    // Khởi tạo với ngôn ngữ đã chọn
    public static Context onAttach(Context context, String defaultLanguage) {
        String lang = GlobalVariables.getInstance().getLanguage();
        if (lang == null) {
            // Nếu chưa có language được lưu, set language mặc định
            GlobalVariables.getInstance().setLanguage(defaultLanguage);
            lang = defaultLanguage;
        }
        return setLocale(context, lang);
    }

    // Thay đổi ngôn ngữ


    public static Context setLocale(Context context, String language) {
        // Kiểm tra và cập nhật ngôn ngữ của hệ thống
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        Configuration config = context.getResources().getConfiguration();
        config.setLocale(locale);  // Cập nhật locale trong cấu hình

        // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
        //     config.setLayoutDirection(locale); // Cập nhật hướng layout cho ngôn ngữ RTL nếu cần
        // }

        // Tạo lại Context với cấu hình đã được cập nhật
        return context.createConfigurationContext(config);
    }
}