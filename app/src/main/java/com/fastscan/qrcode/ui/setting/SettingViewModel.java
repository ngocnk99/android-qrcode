package com.fastscan.qrcode.ui.setting;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.List;
import android.content.Context;

import com.fastscan.qrcode.language.LanguageManager;
import com.fastscan.qrcode.language.Language;
import com.fastscan.qrcode.storage.GlobalVariables;
import android.util.Log;

public class SettingViewModel extends ViewModel {
    private final MutableLiveData<String> mText;
    private final MutableLiveData<List<Language>> languages;
    private Context context;

    public SettingViewModel() {
        mText = new MutableLiveData<>();
        languages = new MutableLiveData<>();
        languages.setValue(LanguageManager.getLanguages());
    }

    public void setContext(Context context) {
        this.context = context;
        updateText();
    }

    private void updateText() {
        String currentLangCode = GlobalVariables.getInstance().getLanguage();
        Language currentLang = LanguageManager.getLanguageByCode(currentLangCode);

        mText.setValue("Current Language: " + currentLang.getName());
    }

    public LiveData<String> getText() {
        return mText;
    }

    public LiveData<List<Language>> getLanguages() {
        return languages;
    }



    public void changeLanguage(String languageCode) {
        // Log.d("SettingViewModel changeLanguage",languageCode);
        updateText();
    }

}